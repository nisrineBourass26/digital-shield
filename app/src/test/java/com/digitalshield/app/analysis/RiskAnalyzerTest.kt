package com.digitalshield.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskAnalyzerTest {

    @Test
    fun allSampleCasesBehaveAsExpected() {
        val failures = SampleCases.all.mapNotNull { case ->
            val result = RiskAnalyzer.analyze(case.text)
            val levelOk = result.level == case.expectedLevel
            val includeOk = result.indicators.containsAll(case.mustInclude)
            val quietOk = !case.expectNoIndicators || result.indicators.isEmpty()
            if (levelOk && includeOk && quietOk) null
            else "FAIL [${case.name}] expected ${case.expectedLevel} ${case.mustInclude} " +
                "but got ${result.level} (score ${result.score}) ${result.indicators}"
        }
        assertTrue("\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun emptyTextIsLowRisk() {
        val result = RiskAnalyzer.analyze("")
        assertEquals(RiskLevel.LOW, result.level)
        assertTrue(result.indicators.isEmpty())
        assertEquals(Language.UNKNOWN, result.language)
    }

    @Test
    fun highRiskAlwaysRequiresHumanReview() {
        val result = RiskAnalyzer.analyze("Send me nudes")
        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.requiresHumanReview)
        assertTrue(result.reasons.isNotEmpty())
    }

    @Test
    fun dangerousLinkInsideMessageIsHigh() {
        val result = RiskAnalyzer.analyze("Look at this http://faceb00k-login.xyz/verify")
        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(Indicator.SUSPICIOUS_LINK in result.indicators)
    }

    @Test
    fun officialLinkStaysQuiet() {
        val result = RiskAnalyzer.analyze("Look at this https://www.instagram.com/p/abc")
        assertEquals(RiskLevel.LOW, result.level)
        assertTrue(result.indicators.isEmpty())
    }

    @Test
    fun shortenedLinkIsMedium() {
        val result = RiskAnalyzer.analyze("click here https://bit.ly/3abc")
        assertEquals(RiskLevel.MEDIUM, result.level)
        assertTrue(Indicator.SUSPICIOUS_LINK in result.indicators)
    }
}
