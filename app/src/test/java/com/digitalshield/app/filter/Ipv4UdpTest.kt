package com.digitalshield.app.filter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class Ipv4UdpTest {

    private val src = byteArrayOf(10, 111.toByte(), 222.toByte(), 1)
    private val dst = byteArrayOf(10, 111.toByte(), 222.toByte(), 2)

    @Test
    fun checksumMatchesKnownExample() {
        // Classic IPv4 header example: checksum field zeroed, expected B861.
        val header = byteArrayOf(
            0x45, 0x00, 0x00, 0x73, 0x00, 0x00, 0x40, 0x00,
            0x40, 0x11, 0x00, 0x00, 0xc0.toByte(), 0xa8.toByte(), 0x00, 0x01,
            0xc0.toByte(), 0xa8.toByte(), 0x00, 0xc7.toByte()
        )
        assertEquals(0xB861, Ipv4Udp.checksum(header, 0, 20))
    }

    @Test
    fun builtHeaderHasValidChecksum() {
        val packet = Ipv4Udp.build(src, dst, 5353, 53, byteArrayOf(1, 2, 3))
        assertEquals(0, Ipv4Udp.checksum(packet, 0, 20))
    }

    @Test
    fun buildThenParseRoundTrips() {
        val payload = ByteArray(40) { it.toByte() }
        val packet = Ipv4Udp.build(src, dst, 40000, 53, payload)
        val parsed = Ipv4Udp.parse(packet, packet.size)
        assertNotNull(parsed)
        assertEquals(40000, parsed!!.srcPort)
        assertEquals(53, parsed.dstPort)
        assertEquals(payload.toList(), parsed.payload.toList())
        assertEquals(src.toList(), parsed.srcAddr.toList())
        assertEquals(dst.toList(), parsed.dstAddr.toList())
    }

    @Test
    fun ignoresNonUdpIpv6AndShortPackets() {
        val packet = Ipv4Udp.build(src, dst, 1, 53, byteArrayOf(1))
        val tcp = packet.copyOf()
        tcp[9] = 6
        assertNull(Ipv4Udp.parse(tcp, tcp.size))

        val v6 = packet.copyOf()
        v6[0] = 0x60
        assertNull(Ipv4Udp.parse(v6, v6.size))

        assertNull(Ipv4Udp.parse(packet, 10))
    }
}
