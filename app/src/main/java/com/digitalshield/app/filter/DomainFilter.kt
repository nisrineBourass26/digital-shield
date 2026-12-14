package com.digitalshield.app.filter

enum class BlockCategory(val label: String, val assetName: String) {
    ADULT("Adult content", "adult.txt"),
    GAMBLING("Gambling", "gambling.txt")
}

/** Decides if a domain is blocked. A blocked domain also blocks all its subdomains. The allow list always wins. */
class DomainFilter(
    private val blocked: Set<String>,
    private val allowed: Set<String> = emptySet()
) {
    fun isBlocked(domain: String): Boolean {
        val d = normalize(domain)
        if (d.isEmpty()) return false
        if (matches(allowed, d)) return false
        return matches(blocked, d)
    }

    private fun matches(set: Set<String>, domain: String): Boolean {
        if (set.isEmpty()) return false
        var current = domain
        while (true) {
            if (current in set) return true
            val dot = current.indexOf('.')
            if (dot < 0) return false
            current = current.substring(dot + 1)
        }
    }

    companion object {
        fun normalize(domain: String): String =
            domain.trim().lowercase().trimEnd('.').removePrefix("www.")
    }
}

/** Reads "hosts" files (0.0.0.0 example.com) or plain one-domain-per-line lists. */
object HostsParser {
    private val whitespace = Regex("\\s+")
    private val ipAddress = Regex("^[0-9.]+$")
    private val ignored = setOf(
        "localhost", "localhost.localdomain", "local", "broadcasthost", "ip6-localhost", "ip6-loopback"
    )

    fun parse(lines: Sequence<String>): Set<String> {
        val result = HashSet<String>()
        for (raw in lines) {
            val line = raw.substringBefore('#').trim()
            if (line.isEmpty()) continue
            val parts = line.split(whitespace)
            val candidate = when {
                parts.size >= 2 && (parts[0] == "0.0.0.0" || parts[0] == "127.0.0.1") -> parts[1]
                parts.size == 1 -> parts[0]
                else -> continue
            }
            val domain = DomainFilter.normalize(candidate)
            if (domain.contains('.') && domain !in ignored && !ipAddress.matches(domain)) result.add(domain)
        }
        return result
    }
}

object FilterBuilder {
    /** Small built-in lists, used only if the big downloaded list is missing. */
    private val fallback: Map<BlockCategory, Set<String>> = mapOf(
        BlockCategory.ADULT to setOf("pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "redtube.com", "youporn.com"),
        BlockCategory.GAMBLING to setOf("bet365.com", "1xbet.com", "betway.com", "pokerstars.com", "888casino.com", "unibet.com")
    )

    fun build(
        categories: Set<BlockCategory>,
        customBlocked: Set<String>,
        customAllowed: Set<String>,
        loadList: (BlockCategory) -> Set<String>?
    ): DomainFilter {
        val blocked = HashSet<String>()
        for (category in categories) {
            blocked += loadList(category) ?: fallback.getValue(category)
        }
        blocked += customBlocked.map { DomainFilter.normalize(it) }.filter { it.isNotEmpty() }
        val allowed = customAllowed.map { DomainFilter.normalize(it) }.filter { it.isNotEmpty() }.toSet()
        return DomainFilter(blocked, allowed)
    }
}
