package com.digitalshield.app.filter

data class DnsQuestion(val name: String, val type: Int, val endOffset: Int)

/** Just enough of the DNS protocol to read a question and answer "this domain does not exist". */
object DnsMessage {
    const val TYPE_A = 1
    const val TYPE_AAAA = 28

    fun parseQuestion(data: ByteArray): DnsQuestion? {
        if (data.size < 17) return null
        if (data[2].toInt() and 0x80 != 0) return null // a response, not a query
        val questionCount = ((data[4].toInt() and 0xFF) shl 8) or (data[5].toInt() and 0xFF)
        if (questionCount < 1) return null

        var pos = 12
        val labels = ArrayList<String>()
        while (true) {
            if (pos >= data.size) return null
            val length = data[pos].toInt() and 0xFF
            if (length == 0) {
                pos++
                break
            }
            if (length and 0xC0 != 0) return null
            if (pos + 1 + length > data.size) return null
            labels.add(String(data, pos + 1, length, Charsets.ISO_8859_1))
            pos += 1 + length
        }
        if (pos + 4 > data.size) return null
        val type = ((data[pos].toInt() and 0xFF) shl 8) or (data[pos + 1].toInt() and 0xFF)
        return DnsQuestion(labels.joinToString(".").lowercase(), type, pos + 4)
    }

    /** Same id and question, flagged as an answer with RCODE 3 (NXDOMAIN: the domain does not exist). */
    fun blockedResponse(query: ByteArray, question: DnsQuestion): ByteArray {
        val response = query.copyOfRange(0, question.endOffset)
        response[2] = (0x80 or (query[2].toInt() and 0x79)).toByte()
        response[3] = (0x80 or 0x03).toByte()
        response[4] = 0
        response[5] = 1
        for (i in 6..11) response[i] = 0
        return response
    }
}
