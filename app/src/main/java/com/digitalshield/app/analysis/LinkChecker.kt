package com.digitalshield.app.analysis

data class LinkResult(
    val url: String,
    val host: String,
    val level: RiskLevel,
    val score: Int,
    val reasons: List<String>
)

/**
 * Offline link checker: looks at the shape of a URL, with no internet and no paid service.
 * It cannot know what is behind a link, so it flags warning signs and explains them.
 */
object LinkChecker {
    private const val MEDIUM_THRESHOLD = 2
    private const val HIGH_THRESHOLD = 5

    private val urlRegex = Regex("(?i)(?:https?://|www\\.)[^\\s<>\"'\\u0600-\\u06FF]+")
    private val bareShortenerRegex = Regex(
        "(?i)(?<![\\w.@/-])(?:bit\\.ly|tinyurl\\.com|t\\.co|cutt\\.ly|is\\.gd|rb\\.gy|shorturl\\.at|ow\\.ly|goo\\.gl|tiny\\.cc)/[^\\s<>\"'\\u0600-\\u06FF]+"
    )
    private val ipRegex = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")

    private val shorteners = setOf(
        "bit.ly", "tinyurl.com", "t.co", "cutt.ly", "is.gd", "rb.gy", "shorturl.at", "ow.ly", "goo.gl", "tiny.cc", "rebrand.ly"
    )
    private val suspiciousTlds = setOf(
        "xyz", "top", "click", "work", "tk", "ml", "ga", "cf", "gq", "zip", "mov", "icu", "loan", "win", "bid", "monster", "buzz"
    )
    private val scamPhrases = listOf(
        "freerobux", "free-robux", "robux-free", "vbucks", "v-bucks", "giftcard", "gift-card",
        "free-followers", "freefollowers", "claim-prize", "you-won", "youwon", "giveaway-winner",
        "account-verify", "verify-account", "verify-your"
    )

    /** brand name -> its official domains */
    private val brands = mapOf(
        "whatsapp" to listOf("whatsapp.com", "whatsapp.net", "wa.me"),
        "instagram" to listOf("instagram.com", "cdninstagram.com"),
        "tiktok" to listOf("tiktok.com", "tiktokv.com", "tiktokcdn.com"),
        "facebook" to listOf("facebook.com", "fb.com", "fb.me", "messenger.com"),
        "snapchat" to listOf("snapchat.com", "snap.com"),
        "paypal" to listOf("paypal.com"),
        "netflix" to listOf("netflix.com"),
        "roblox" to listOf("roblox.com"),
        "discord" to listOf("discord.com", "discord.gg", "discordapp.com"),
        "youtube" to listOf("youtube.com", "youtu.be")
    )
    private val lookalikeChars = mapOf('0' to 'o', '1' to 'l', '3' to 'e', '5' to 's', '4' to 'a')

    fun extractUrls(text: String): List<String> {
        val all = urlRegex.findAll(text).map { it.value } + bareShortenerRegex.findAll(text).map { it.value }
        return all.map { it.trimEnd('.', ',', ')', '!', '?', ';', ':') }.filter { it.isNotEmpty() }.distinct().toList()
    }

    fun analyzeText(text: String): List<LinkResult> = extractUrls(text).map { check(it) }

    fun hostOf(url: String): String {
        var s = url.trim().lowercase()
        s = s.removePrefix("https://").removePrefix("http://")
        s = s.substringBefore('/').substringBefore('?').substringBefore('#')
        s = s.substringAfterLast('@')
        s = s.substringBefore(':')
        return s.trimEnd('.')
    }

    private fun isOfficial(host: String): Boolean =
        brands.values.flatten().any { host == it || host.endsWith(".$it") }

    fun check(url: String): LinkResult {
        val host = hostOf(url)
        val lower = url.lowercase()
        if (host.isEmpty() || isOfficial(host)) {
            return LinkResult(url, host, RiskLevel.LOW, 0, emptyList())
        }

        val reasons = mutableListOf<String>()
        var score = 0

        val skeleton = host.map { lookalikeChars[it] ?: it }.joinToString("").replace("rn", "m").replace("vv", "w")
        val brand = brands.keys.firstOrNull { skeleton.contains(it) }
        if (brand != null) {
            score += 4
            reasons += "Pretends to be $brand but is not its official website"
        }
        if (ipRegex.matches(host)) {
            score += 3
            reasons += "Uses a raw IP address instead of a website name"
        }
        if (host.split('.').any { it.startsWith("xn--") }) {
            score += 3
            reasons += "Uses disguised (punycode) characters"
        }
        if (host in shorteners || shorteners.any { host.endsWith(".$it") }) {
            score += 2
            reasons += "Shortened link: the real destination is hidden"
        }
        if (host.substringAfterLast('.') in suspiciousTlds) {
            score += 2
            reasons += "Uses an ending (.${host.substringAfterLast('.')}) often seen in scam websites"
        }
        if (scamPhrases.any { lower.contains(it) }) {
            score += 3
            reasons += "Contains wording typical of free-gift or account-verification scams"
        }
        if (host.split('.').size - 2 >= 3 || host.count { it == '-' } >= 3) {
            score += 1
            reasons += "Unusually long or complicated address"
        }
        if (lower.startsWith("http://")) {
            score += 1
            reasons += "Not encrypted (http instead of https)"
        }

        val level = when {
            score >= HIGH_THRESHOLD -> RiskLevel.HIGH
            score >= MEDIUM_THRESHOLD -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
        return LinkResult(url, host, level, score, reasons)
    }
}
