package com.digitalshield.app.filter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainFilterTest {

    private val filter = DomainFilter(setOf("badsite.com", "casino.example.org"))

    @Test
    fun blocksExactDomainAndSubdomains() {
        assertTrue(filter.isBlocked("badsite.com"))
        assertTrue(filter.isBlocked("www.badsite.com"))
        assertTrue(filter.isBlocked("cdn.img.badsite.com"))
    }

    @Test
    fun doesNotBlockLookalikeOrParentDomains() {
        assertFalse(filter.isBlocked("notbadsite.com"))
        assertFalse(filter.isBlocked("badsite.com.evil-but-unlisted.net"))
        assertFalse(filter.isBlocked("example.org"))
        assertFalse(filter.isBlocked("com"))
    }

    @Test
    fun ignoresCaseAndTrailingDot() {
        assertTrue(filter.isBlocked("BadSite.COM."))
    }

    @Test
    fun allowListAlwaysWins() {
        val f = DomainFilter(setOf("badsite.com"), setOf("safe.badsite.com"))
        assertTrue(f.isBlocked("badsite.com"))
        assertFalse(f.isBlocked("safe.badsite.com"))
        assertFalse(f.isBlocked("a.safe.badsite.com"))
    }

    @Test
    fun parsesHostsFileAndPlainLists() {
        val lines = sequenceOf(
            "# comment",
            "127.0.0.1 localhost",
            "0.0.0.0 0.0.0.0",
            "0.0.0.0 www.Bad-One.com  # trailing comment",
            "0.0.0.0 bad-two.net",
            "plain-three.org",
            "",
            "::1 localhost"
        )
        val parsed = HostsParser.parse(lines)
        assertEquals(setOf("bad-one.com", "bad-two.net", "plain-three.org"), parsed)
    }

    @Test
    fun builderUsesOnlyEnabledCategories() {
        val lists = mapOf(
            BlockCategory.ADULT to setOf("adult-site.com"),
            BlockCategory.GAMBLING to setOf("bets.com")
        )
        val f = FilterBuilder.build(setOf(BlockCategory.ADULT), emptySet(), emptySet()) { lists[it] }
        assertTrue(f.isBlocked("adult-site.com"))
        assertFalse(f.isBlocked("bets.com"))
    }

    @Test
    fun builderAddsCustomBlockAndAllow() {
        val f = FilterBuilder.build(
            categories = setOf(BlockCategory.ADULT),
            customBlocked = setOf("MyBlocked.com"),
            customAllowed = setOf("adult-site.com")
        ) { setOf("adult-site.com") }
        assertTrue(f.isBlocked("myblocked.com"))
        assertFalse(f.isBlocked("adult-site.com"))
    }

    @Test
    fun builderFallsBackWhenListIsMissing() {
        val f = FilterBuilder.build(setOf(BlockCategory.ADULT, BlockCategory.GAMBLING), emptySet(), emptySet()) { null }
        assertTrue(f.isBlocked("pornhub.com"))
        assertTrue(f.isBlocked("bet365.com"))
        assertFalse(f.isBlocked("wikipedia.org"))
    }
}
