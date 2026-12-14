package com.digitalshield.app.filter

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Local website filter. It creates a VPN that only captures DNS questions (the "phone book lookups"
 * that apps do before opening a website). Blocked domains get "does not exist"; everything else is
 * forwarded to a normal DNS server. Nothing is sent to Digital Shield servers: there are none.
 * It does not read page content, messages or passwords.
 */
class WebFilterVpnService : VpnService() {

    private lateinit var settings: FilterSettings
    private var tunnel: ParcelFileDescriptor? = null
    private var loopThread: Thread? = null
    private var pool: ExecutorService? = null

    @Volatile private var filter: DomainFilter? = null
    @Volatile private var filterVersion = -1L
    private val listCache = HashMap<BlockCategory, Set<String>?>()

    override fun onCreate() {
        super.onCreate()
        settings = FilterSettings(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            stopSelf()
            return START_NOT_STICKY
        }
        if (!settings.enabled) {
            stopSelf()
            return START_NOT_STICKY
        }
        startVpn()
        return START_STICKY
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    /** Called by Android when the user switches this VPN off from the system settings. */
    override fun onRevoke() {
        settings.enabled = false
        stopVpn()
        super.onRevoke()
    }

    private fun startVpn() {
        if (isRunning) return
        val builder = Builder()
            .setSession("Digital Shield")
            .addAddress(VPN_ADDRESS, 32)
            .addDnsServer(VPN_DNS)
            .addRoute(VPN_DNS, 32)

        val descriptor = try {
            builder.establish()
        } catch (e: Exception) {
            null
        }
        if (descriptor == null) {
            stopSelf()
            return
        }

        tunnel = descriptor
        isRunning = true
        pool = Executors.newFixedThreadPool(WORKERS)
        loopThread = Thread({ readLoop(descriptor) }, "digital-shield-dns").also { it.start() }
    }

    private fun stopVpn() {
        isRunning = false
        try {
            tunnel?.close()
        } catch (e: IOException) {
            // already closed
        }
        tunnel = null
        pool?.shutdownNow()
        pool = null
    }

    private fun readLoop(descriptor: ParcelFileDescriptor) {
        val input = FileInputStream(descriptor.fileDescriptor)
        val output = FileOutputStream(descriptor.fileDescriptor)
        val buffer = ByteArray(32767)
        try {
            while (isRunning) {
                val length = input.read(buffer)
                if (length < 0) break
                if (length == 0) continue
                val packet = Ipv4Udp.parse(buffer, length) ?: continue
                if (packet.dstPort != DNS_PORT) continue
                try {
                    pool?.execute { answer(packet, output) }
                } catch (e: Exception) {
                    // pool is shutting down
                }
            }
        } catch (e: IOException) {
            // tunnel closed
        } finally {
            isRunning = false
        }
    }

    private fun answer(packet: UdpPacket, output: FileOutputStream) {
        val query = packet.payload
        val question = DnsMessage.parseQuestion(query)

        val response: ByteArray? =
            if (question != null && currentFilter().isBlocked(question.name)) {
                if (question.type == DnsMessage.TYPE_A || question.type == DnsMessage.TYPE_AAAA) {
                    settings.recordBlocked(question.name)
                }
                DnsMessage.blockedResponse(query, question)
            } else {
                forward(query)
            }

        if (response != null) {
            val reply = Ipv4Udp.build(packet.dstAddr, packet.srcAddr, packet.dstPort, packet.srcPort, response)
            synchronized(output) {
                try {
                    output.write(reply)
                } catch (e: IOException) {
                    // tunnel closed
                }
            }
        }
    }

    /** Sends the question to a real DNS server, outside the VPN, and returns its answer. */
    private fun forward(query: ByteArray): ByteArray? {
        for (server in UPSTREAM_DNS) {
            try {
                val socket = DatagramSocket()
                try {
                    protect(socket)
                    socket.soTimeout = UPSTREAM_TIMEOUT_MS
                    socket.connect(InetSocketAddress(InetAddress.getByName(server), DNS_PORT))
                    socket.send(DatagramPacket(query, query.size))
                    val buffer = ByteArray(4096)
                    val reply = DatagramPacket(buffer, buffer.size)
                    socket.receive(reply)
                    return buffer.copyOf(reply.length)
                } finally {
                    socket.close()
                }
            } catch (e: IOException) {
                // try the next server
            }
        }
        return null
    }

    private fun currentFilter(): DomainFilter {
        val version = settings.version
        val existing = filter
        if (existing != null && version == filterVersion) return existing
        synchronized(this) {
            val again = filter
            if (again != null && version == filterVersion) return again
            val built = FilterBuilder.build(
                settings.categories(),
                settings.customBlocked(),
                settings.customAllowed()
            ) { category -> loadList(category) }
            filter = built
            filterVersion = version
            return built
        }
    }

    /** Reads a downloaded blocklist from the app assets; null means "use the small built-in list". */
    private fun loadList(category: BlockCategory): Set<String>? {
        if (listCache.containsKey(category)) return listCache[category]
        val loaded: Set<String>? = try {
            assets.open("blocklists/" + category.assetName).bufferedReader().use {
                HostsParser.parse(it.lineSequence())
            }
        } catch (e: IOException) {
            null
        }
        val usable = loaded?.takeIf { it.size >= MIN_LIST_SIZE }
        listCache[category] = usable
        return usable
    }

    companion object {
        const val ACTION_START = "com.digitalshield.app.filter.START"
        const val ACTION_STOP = "com.digitalshield.app.filter.STOP"

        @Volatile
        var isRunning: Boolean = false

        private const val VPN_ADDRESS = "10.111.222.1"
        private const val VPN_DNS = "10.111.222.2"
        private val UPSTREAM_DNS = listOf("1.1.1.1", "8.8.8.8")
        private const val DNS_PORT = 53
        private const val UPSTREAM_TIMEOUT_MS = 3000
        private const val WORKERS = 8
        private const val MIN_LIST_SIZE = 100

        fun start(context: Context) {
            context.startService(Intent(context, WebFilterVpnService::class.java).setAction(ACTION_START))
        }

        fun stop(context: Context) {
            context.startService(Intent(context, WebFilterVpnService::class.java).setAction(ACTION_STOP))
        }
    }
}
