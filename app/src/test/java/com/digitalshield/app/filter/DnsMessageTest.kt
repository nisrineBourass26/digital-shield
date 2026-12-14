package com.digitalshield.app.filter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class DnsMessageTest {

    private fun query(name: String, type: Int = 1, id: Int = 0x1234, extraBytes: Int = 0): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(id shr 8); out.write(id and 0xFF)
        out.write(0x01); out.write(0x00)
        out.write(0); out.write(1)
        out.write(0); out.write(0); out.write(0); out.write(0)
        out.write(0); out.write(if (extraBytes > 0) 1 else 0)
        for (label in name.split('.')) {
            out.write(label.length)
            out.write(label.toByteArray(Charsets.ISO_8859_1))
        }
        out.write(0)
        out.write(type shr 8); out.write(type and 0xFF)
        out.write(0); out.write(1)
        repeat(extraBytes) { out.write(0) }
        return out.toByteArray()
    }

    @Test
    fun readsDomainAndType() {
        val q = DnsMessage.parseQuestion(query("WWW.Example.com", type = 28))
        assertNotNull(q)
        assertEquals("www.example.com", q!!.name)
        assertEquals(DnsMessage.TYPE_AAAA, q.type)
    }

    @Test
    fun blockedResponseSaysDomainDoesNotExist() {
        val data = query("badsite.com")
        val q = DnsMessage.parseQuestion(data)!!
        val r = DnsMessage.blockedResponse(data, q)

        assertEquals(0x12, r[0].toInt() and 0xFF)
        assertEquals(0x34, r[1].toInt() and 0xFF)
        assertTrue((r[2].toInt() and 0x80) != 0)
        assertEquals(3, r[3].toInt() and 0x0F)
        assertEquals(0, r[7].toInt())
        assertEquals(q.endOffset, r.size)
    }

    @Test
    fun extraRecordsInQueryAreDroppedFromResponse() {
        val data = query("badsite.com", extraBytes = 11)
        val q = DnsMessage.parseQuestion(data)!!
        val r = DnsMessage.blockedResponse(data, q)
        assertTrue(r.size < data.size)
        assertEquals(0, r[11].toInt())
    }

    @Test
    fun rejectsBrokenOrNonQueryData() {
        assertNull(DnsMessage.parseQuestion(ByteArray(5)))
        val q = query("example.com")
        q[2] = (q[2].toInt() or 0x80).toByte()
        assertNull(DnsMessage.parseQuestion(q))
        assertNull(DnsMessage.parseQuestion(query("example.com").copyOfRange(0, 20)))
    }
}
