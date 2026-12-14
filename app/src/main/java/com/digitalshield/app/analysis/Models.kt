package com.digitalshield.app.analysis

enum class RiskLevel { LOW, MEDIUM, HIGH }

enum class Indicator(val weight: Int, val label: String) {
    THREAT(7, "Threatening language"),
    SELF_HARM_INCITEMENT(7, "Encouraging self-harm"),
    SEXUAL_REQUEST(7, "Sexual or nude-photo request"),
    PERSONAL_INFO_REQUEST(3, "Request for personal information"),
    SECRECY(3, "Request to keep a secret from parents or adults"),
    SUSPICIOUS_LINK(3, "Suspicious or dangerous link"),
    MOVE_PLATFORM(2, "Attempt to move the conversation to another app"),
    INSULT(2, "Insulting language"),
    EXCLUSION(2, "Humiliation or exclusion")
}

enum class Language { ARABIC, DARIJA_LATIN, FRENCH, ENGLISH, UNKNOWN }

data class AnalysisResult(
    val level: RiskLevel,
    val score: Int,
    val indicators: Set<Indicator>,
    val language: Language,
    val reasons: List<String>,
    val recommendedAction: String,
    val requiresHumanReview: Boolean
)
