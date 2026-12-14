package com.digitalshield.app.filter

class UdpPacket(
    val srcAddr: ByteArray,
    val dstAddr: ByteArray,
    val srcPort: Int,
    val dstPort: Int,
    val payload: ByteArray
)

/** Reads and writes the IPv4 + UDP wrapping that surrounds each DNS message on the VPN interface. */
object Ipv4Udp {
    private const val PROTOCOL_UDP = 17

    private fun u16(b: ByteArray, i: Int): Int = ((b[i].toInt() and 0xFF) shl 8) or (b[i + 1].toInt() and 0xFF)

    fun parse(buffer: ByteArray, length: Int): UdpPacket? {
        if (length < 28) return null
        if ((buffer[0].toInt() and 0xF0) shr 4 != 4) return null
        val headerLength = (buffer[0].toInt() and 0x0F) * 4
        if (headerLength < 20 || length < headerLength + 8) return null
        if ((buffer[9].toInt() and 0xFF) != PROTOCOL_UDP) return null
        if ((u16(buffer, 6) and 0x3FFF) != 0) return null // fragmented packets are not handled

        val end = minOf(length, u16(buffer, 2))
        val udpLength = u16(buffer, headerLength + 4)
        if (udpLength < 8 || headerLength + udpLength > end) return null

        return UdpPacket(
            srcAddr = buffer.copyOfRange(12, 16),
            dstAddr = buffer.copyOfRange(16, 20),
            srcPort = u16(buffer, headerLength),
            dstPort = u16(buffer, headerLength + 2),
            payload = buffer.copyOfRange(headerLength + 8, headerLength + udpLength)
        )
    }

    fun build(src: ByteArray, dst: ByteArray, srcPort: Int, dstPort: Int, payload: ByteArray): ByteArray {
        val total = 20 + 8 + payload.size
        val p = ByteArray(total)
        p[0] = 0x45
        p[2] = (total shr 8).toByte()
        p[3] = total.toByte()
        p[6] = 0x40 // don't fragment
        p[8] = 64
        p[9] = PROTOCOL_UDP.toByte()
        System.arraycopy(src, 0, p, 12, 4)
        System.arraycopy(dst, 0, p, 16, 4)
        val sum = checksum(p, 0, 20)
        p[10] = (sum shr 8).toByte()
        p[11] = sum.toByte()

        p[20] = (srcPort shr 8).toByte()
        p[21] = srcPort.toByte()
        p[22] = (dstPort shr 8).toByte()
        p[23] = dstPort.toByte()
        val udpLength = 8 + payload.size
        p[24] = (udpLength shr 8).toByte()
        p[25] = udpLength.toByte()
        // UDP checksum 0 = "not used", which IPv4 allows.
        System.arraycopy(payload, 0, p, 28, payload.size)
        return p
    }

    /** Standard internet checksum (RFC 1071). */
    fun checksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0L
        var i = offset
        val end = offset + length
        while (i + 1 < end) {
            sum += u16(data, i)
            i += 2
        }
        if (i < end) sum += (data[i].toInt() and 0xFF) shl 8
        while (sum shr 16 != 0L) sum = (sum and 0xFFFF) + (sum shr 16)
        return (sum.inv() and 0xFFFF).toInt()
    }
}
