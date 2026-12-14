package com.digitalshield.app.analysis

/**
 * Rule-based risk engine (v1, runs fully on the device, no internet, no cost).
 * Combines indicators into LOW / MEDIUM / HIGH and always explains why.
 * A single weak signal never produces HIGH: it needs a serious phrase or several signals together.
 */
object RiskAnalyzer {
    private const val MEDIUM_THRESHOLD = 3
    private const val HIGH_THRESHOLD = 7
    private const val JOKE_THREAT_WEIGHT = 3
    private const val DANGEROUS_LINK_EXTRA = 4

    private val laughEmojis = listOf("\uD83D\uDE02", "\uD83E\uDD23", "\uD83D\uDE06")
    private val jokeWords = Regex(
        "(?<![\\p{L}\\p{N}])(?:lol|lmao|mdr|ptdr|(?:ha){2,}|(?:hi){2,}|(?:he){2,}|jk|kidding|je rigole|mzah)(?![\\p{L}\\p{N}])"
    )

    fun analyze(text: String): AnalysisResult {
        val segments = TextNormalizer.segments(text)
        val language = LanguageDetector.detect(text)
        val found = linkedSetOf<Indicator>()
        var flaggedSegments = 0

        for (segment in segments) {
            var flagged = false
            for ((indicator, rules) in Rules.byIndicator) {
                if (rules.any { it.containsMatchIn(segment) }) {
                    found += indicator
                    flagged = true
                }
            }
            if (flagged) flaggedSegments++
        }

        // Links are read from the raw text, before sentence splitting breaks them apart.
        val worstLink = LinkChecker.analyzeText(text)
            .filter { it.level != RiskLevel.LOW }
            .maxByOrNull { it.score }
        if (worstLink != null) found += Indicator.SUSPICIOUS_LINK

        val joking = looksLikeJoke(text)
        val reasons = mutableListOf<String>()
        var score = 0

        for (indicator in found) {
            val softened = joking &&
                (indicator == Indicator.THREAT || indicator == Indicator.SELF_HARM_INCITEMENT)
            score += if (softened) JOKE_THREAT_WEIGHT else indicator.weight
            reasons += if (softened) {
                indicator.label + " (laughter markers found: it may be a joke, but please check the context)"
            } else {
                indicator.label
            }
        }

        if (worstLink != null) {
            reasons += "Link ${worstLink.host}: " + worstLink.reasons.joinToString("; ")
            if (worstLink.level == RiskLevel.HIGH) score += DANGEROUS_LINK_EXTRA
        }
        if (flaggedSegments >= 3) {
            score += 2
            reasons += "Several separate messages contain warning signs (repeated behavior)"
        }
        if (Indicator.SECRECY in found &&
            (Indicator.PERSONAL_INFO_REQUEST in found || Indicator.SEXUAL_REQUEST in found)
        ) {
            score += 2
            reasons += "Asking for secrecy together with personal or intimate requests is a known warning sign"
        }

        val level = when {
            score >= HIGH_THRESHOLD -> RiskLevel.HIGH
            score >= MEDIUM_THRESHOLD -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        val needsReview = level == RiskLevel.HIGH ||
            found.any {
                it == Indicator.THREAT ||
                    it == Indicator.SELF_HARM_INCITEMENT ||
                    it == Indicator.SEXUAL_REQUEST
            }

        return AnalysisResult(
            level = level,
            score = score,
            indicators = found,
            language = language,
            reasons = reasons,
            recommendedAction = actionFor(level),
            requiresHumanReview = needsReview
        )
    }

    private fun looksLikeJoke(text: String): Boolean {
        if (laughEmojis.any { text.contains(it) }) return true
        if (text.contains("\u0647\u0647\u0647")) return true
        return jokeWords.containsMatchIn(TextNormalizer.normalize(text))
    }

    private fun actionFor(level: RiskLevel): String = when (level) {
        RiskLevel.LOW ->
            "No significant risk detected. If something still feels wrong, talk to a trusted adult."
        RiskLevel.MEDIUM ->
            "Do not reply yet. Save the evidence and talk to a parent or another trusted adult."
        RiskLevel.HIGH ->
            "Serious warning signs. Stop the conversation, save the evidence, and tell a trusted adult now."
    }
}
