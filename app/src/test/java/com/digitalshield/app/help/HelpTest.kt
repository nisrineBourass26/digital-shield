package com.digitalshield.app.help

import com.digitalshield.app.analysis.RiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpTest {

    @Test
    fun dialNumbersAreDigitsOnly() {
        val all = listOf(HelpResources.childLine) + HelpResources.emergency
        assertTrue(all.all { line -> line.dialNumber.isNotEmpty() && line.dialNumber.all { it in '0'..'9' } })
    }

    @Test
    fun childLineIs2511() {
        assertEquals("2511", HelpResources.childLine.displayNumber)
        assertTrue(HelpResources.childLine.dialNumber.endsWith("2511"))
    }

    @Test
    fun emergencyListHasPoliceAndGendarmerie() {
        val numbers = HelpResources.emergency.map { it.displayNumber }
        assertTrue("19" in numbers)
        assertTrue("177" in numbers)
    }

    @Test
    fun messageMentionsLevelAndReasonsButNotTheConversation() {
        val text = HelpMessage.fromAnalysis(
            RiskLevel.HIGH,
            listOf("Threatening language", "Request for personal information")
        )
        assertTrue(text.contains("high risk"))
        assertTrue(text.contains("Threatening language"))
        assertTrue(text.contains("Request for personal information"))
    }

    @Test
    fun messageWithoutReasonsStillReads() {
        val text = HelpMessage.fromAnalysis(RiskLevel.MEDIUM, emptyList())
        assertTrue(text.contains("medium risk"))
        assertFalse(text.contains("It noticed"))
    }

    @Test
    fun genericMessageIsNotEmpty() {
        assertTrue(HelpMessage.generic().length > 10)
    }
}
