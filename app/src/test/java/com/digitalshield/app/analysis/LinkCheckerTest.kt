package com.digitalshield.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkCheckerTest {

    private fun level(url: String) = LinkChecker.check(url).level

    @Test
    fun officialSitesAreLow() {
        assertEquals(RiskLevel.LOW, level("https://www.instagram.com/p/abc"))
        assertEquals(RiskLevel.LOW, level("https://www.tiktok.com/@someone"))
        assertEquals(RiskLevel.LOW, level("https://wa.me/212600000000"))
    }

    @Test
    fun ordinarySitesAreLow() {
        assertEquals(RiskLevel.LOW, level("https://en.wikipedia.org/wiki/Cat"))
    }

    @Test
    fun lookalikeLoginPageIsHigh() {
        assertEquals(RiskLevel.HIGH, level("http://faceb00k-login.xyz/verify"))
    }

    @Test
    fun officialNameUsedAsDecoyPrefixIsHigh() {
        assertEquals(RiskLevel.HIGH, level("https://www.tiktok.com.video-verify.top/x"))
    }

    @Test
    fun freeGiftScamIsHigh() {
        assertEquals(RiskLevel.HIGH, level("https://free-robux.top"))
    }

    @Test
    fun shortenedLinkIsMedium() {
        assertEquals(RiskLevel.MEDIUM, level("https://bit.ly/3abc"))
    }

    @Test
    fun rawIpAddressIsMedium() {
        assertEquals(RiskLevel.MEDIUM, level("http://192.168.1.5/login"))
    }

    @Test
    fun extractsLinksAndTrimsPunctuation() {
        val urls = LinkChecker.extractUrls("see www.example.com, and https://bit.ly/abc. ok")
        assertTrue(urls.contains("www.example.com"))
        assertTrue(urls.contains("https://bit.ly/abc"))
        assertEquals(2, urls.size)
    }

    @Test
    fun hostIsParsedWithoutPortAndPath() {
        assertEquals("example.com", LinkChecker.hostOf("https://user@Example.com:8080/a/b?c=d"))
    }

    @Test
    fun explainsWhyItIsSuspicious() {
        val result = LinkChecker.check("https://bit.ly/3abc")
        assertTrue(result.reasons.isNotEmpty())
    }
}
