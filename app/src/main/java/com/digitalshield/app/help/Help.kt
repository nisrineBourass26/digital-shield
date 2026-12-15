package com.digitalshield.app.help

import com.digitalshield.app.analysis.RiskLevel

data class HelpLine(
    val name: String,
    val displayNumber: String,
    val dialNumber: String,
    val description: String
)

/**
 * Morocco numbers, checked against several sources in December 2026.
 * Ambulance and fire numbers are left out on purpose: sources disagree (15 or 150).
 */
object HelpResources {
    val childLine = HelpLine(
        name = "Child helpline (ONDE)",
        displayNumber = "2511",
        dialNumber = "0800002511",
        description = "Free and anonymous. Opening hours can be limited."
    )
    const val CHILD_LINE_WEBSITE = "https://2511.ma"

    val emergency = listOf(
        HelpLine("Police", "19", "19", "If you are in danger right now."),
        HelpLine("Gendarmerie Royale", "177", "177", "Police outside the cities.")
    )
}

/** The text a child can send to a trusted adult. It never contains the conversation itself. */
object HelpMessage {
    fun generic(): String =
        "Hi, something happened online and I need help. Can we talk, please?"

    fun fromAnalysis(level: RiskLevel, indicatorLabels: List<String>): String {
        val levelText = when (level) {
            RiskLevel.LOW -> "low"
            RiskLevel.MEDIUM -> "medium"
            RiskLevel.HIGH -> "high"
        }
        val details = if (indicatorLabels.isEmpty()) "" else " It noticed: " + indicatorLabels.joinToString("; ") + "."
        return "Hi, I used the Digital Shield app on my phone and it marked a message I received as $levelText risk.$details " +
            "I would like to talk about it with you. Can we talk, please?"
    }
}
