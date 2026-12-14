package com.digitalshield.app.screentime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalTime

class ScreenTimeEngineTest {

    private val bedtime = Bedtime(true, LocalTime.of(21, 30), LocalTime.of(7, 0))
    private val noon = LocalTime.of(12, 0)

    private fun policy(
        limitMinutes: Int = 30,
        bedtime: Bedtime = Bedtime(false, LocalTime.of(21, 30), LocalTime.of(7, 0)),
        exempt: Set<String> = emptySet()
    ) = ScreenTimePolicy(
        limits = listOf(AppLimit(KnownApps.TIKTOK, limitMinutes)),
        bedtime = bedtime,
        exemptPackages = exempt
    )

    @Test
    fun overnightBedtimeIsDetected() {
        assertTrue(ScreenTimeEngine.isBedtime(LocalTime.of(22, 0), bedtime))
        assertTrue(ScreenTimeEngine.isBedtime(LocalTime.of(21, 30), bedtime))
        assertTrue(ScreenTimeEngine.isBedtime(LocalTime.of(3, 0), bedtime))
        assertFalse(ScreenTimeEngine.isBedtime(LocalTime.of(7, 0), bedtime))
        assertFalse(ScreenTimeEngine.isBedtime(noon, bedtime))
    }

    @Test
    fun disabledBedtimeNeverApplies() {
        assertFalse(ScreenTimeEngine.isBedtime(LocalTime.of(23, 0), bedtime.copy(enabled = false)))
    }

    @Test
    fun sameDayBedtimeWindowWorks() {
        val nap = Bedtime(true, LocalTime.of(13, 0), LocalTime.of(15, 0))
        assertTrue(ScreenTimeEngine.isBedtime(LocalTime.of(14, 0), nap))
        assertFalse(ScreenTimeEngine.isBedtime(LocalTime.of(16, 0), nap))
    }

    @Test
    fun belowWarningIsOk() {
        val d = ScreenTimeEngine.evaluateApp(policy(), KnownApps.TIKTOK, 600, noon)
        assertEquals(AppStatus.OK, d.status)
        assertEquals(20, d.remainingMinutes)
    }

    @Test
    fun at80PercentWarns() {
        val d = ScreenTimeEngine.evaluateApp(policy(), KnownApps.TIKTOK, 1440, noon)
        assertEquals(AppStatus.WARNING, d.status)
        assertEquals(6, d.remainingMinutes)
    }

    @Test
    fun reachingTheLimitBlocks() {
        val d = ScreenTimeEngine.evaluateApp(policy(), KnownApps.TIKTOK, 1800, noon)
        assertEquals(AppStatus.LIMIT_REACHED, d.status)
        assertEquals(0, d.remainingMinutes)
    }

    @Test
    fun zeroLimitMeansAppIsClosed() {
        val d = ScreenTimeEngine.evaluateApp(policy(limitMinutes = 0), KnownApps.TIKTOK, 0, noon)
        assertEquals(AppStatus.LIMIT_REACHED, d.status)
    }

    @Test
    fun bedtimeOverridesEverything() {
        val d = ScreenTimeEngine.evaluateApp(policy(bedtime = bedtime), KnownApps.TIKTOK, 0, LocalTime.of(22, 0))
        assertEquals(AppStatus.BEDTIME, d.status)
    }

    @Test
    fun exemptAppsIgnoreLimitsAndBedtime() {
        val p = policy(limitMinutes = 0, bedtime = bedtime, exempt = setOf(KnownApps.TIKTOK))
        val d = ScreenTimeEngine.evaluateApp(p, KnownApps.TIKTOK, 99999, LocalTime.of(22, 0))
        assertEquals(AppStatus.OK, d.status)
    }

    @Test
    fun appWithoutLimitIsOk() {
        val d = ScreenTimeEngine.evaluateApp(policy(), "com.example.notes", 5000, noon)
        assertEquals(AppStatus.OK, d.status)
        assertEquals(null, d.limitMinutes)
    }

    @Test
    fun evaluateCoversLimitedAndUsedApps() {
        val decisions = ScreenTimeEngine.evaluate(
            policy(),
            mapOf(KnownApps.WHATSAPP to 120L),
            noon
        )
        assertEquals(2, decisions.size)
        assertTrue(decisions.any { it.packageName == KnownApps.TIKTOK && it.usedMinutes == 0 })
        assertTrue(decisions.any { it.packageName == KnownApps.WHATSAPP && it.usedMinutes == 2 })
    }

    @Test
    fun defaultsForYoungChildCloseSocialApps() {
        val p = DefaultPolicies.forAge(4)
        assertTrue(p.limits.all { it.dailyLimitMinutes == 0 })
        assertTrue(p.bedtime.enabled)
    }

    @Test
    fun defaultsForTeenAllowLimitedUse() {
        val p = DefaultPolicies.forAge(15)
        assertEquals(60, p.limits.first { it.packageName == KnownApps.TIKTOK }.dailyLimitMinutes)
        assertEquals(90, p.limits.first { it.packageName == KnownApps.WHATSAPP }.dailyLimitMinutes)
    }

    @Test
    fun agesOutsideSupportedRangeAreRejected() {
        try {
            DefaultPolicies.forAge(2)
            fail("Age 2 should be rejected")
        } catch (expected: IllegalArgumentException) {
            // expected
        }
        try {
            DefaultPolicies.forAge(18)
            fail("Age 18 should be rejected")
        } catch (expected: IllegalArgumentException) {
            // expected
        }
    }
}
