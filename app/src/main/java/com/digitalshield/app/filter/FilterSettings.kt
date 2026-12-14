package com.digitalshield.app.filter

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Everything the web filter remembers: on/off, categories, custom lists and today's blocked count. */
class FilterSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("digital_shield_filter", Context.MODE_PRIVATE)

    private val lock = Any()
    private var lastDomain = ""
    private var lastTime = 0L

    /** True when the user wants website protection running. */
    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_ENABLED, value).apply()
        }

    /** Changes whenever a filter setting changes, so the running service knows to rebuild its filter. */
    val version: Long
        get() = prefs.getLong(KEY_VERSION, 0L)

    fun categories(): Set<BlockCategory> {
        val names = prefs.getStringSet(KEY_CATEGORIES, null) ?: return BlockCategory.values().toSet()
        return BlockCategory.values().filter { it.name in names }.toSet()
    }

    fun setCategory(category: BlockCategory, on: Boolean) {
        val names = categories().map { it.name }.toMutableSet()
        if (on) names.add(category.name) else names.remove(category.name)
        prefs.edit()
            .putStringSet(KEY_CATEGORIES, names)
            .putLong(KEY_VERSION, version + 1)
            .apply()
    }

    fun customBlocked(): Set<String> = readSet(KEY_BLOCKED)

    fun customAllowed(): Set<String> = readSet(KEY_ALLOWED)

    fun addCustomBlocked(domain: String): Boolean = addTo(KEY_BLOCKED, domain)

    fun addCustomAllowed(domain: String): Boolean = addTo(KEY_ALLOWED, domain)

    fun removeCustomBlocked(domain: String) = removeFrom(KEY_BLOCKED, domain)

    fun removeCustomAllowed(domain: String) = removeFrom(KEY_ALLOWED, domain)

    /** Counts a blocked website. Repeated lookups of the same domain within 10 seconds count once. */
    fun recordBlocked(domain: String) {
        synchronized(lock) {
            val now = System.currentTimeMillis()
            if (domain == lastDomain && now - lastTime < DEDUPE_MS) {
                lastTime = now
                return
            }
            lastDomain = domain
            lastTime = now

            val today = LocalDate.now().toString()
            val sameDay = prefs.getString(KEY_STATS_DAY, "") == today
            val count = if (sameDay) prefs.getInt(KEY_STATS_COUNT, 0) else 0
            val entry = LocalTime.now().format(TIME_FORMAT) + " " + domain
            val recent = (listOf(entry) + (if (sameDay) recentRaw() else emptyList())).take(MAX_RECENT)

            prefs.edit()
                .putString(KEY_STATS_DAY, today)
                .putInt(KEY_STATS_COUNT, count + 1)
                .putString(KEY_RECENT, recent.joinToString("\n"))
                .apply()
        }
    }

    fun blockedToday(): Int =
        if (prefs.getString(KEY_STATS_DAY, "") == LocalDate.now().toString()) prefs.getInt(KEY_STATS_COUNT, 0) else 0

    fun recentBlocked(): List<String> =
        if (prefs.getString(KEY_STATS_DAY, "") == LocalDate.now().toString()) recentRaw() else emptyList()

    private fun recentRaw(): List<String> =
        (prefs.getString(KEY_RECENT, "") ?: "").split("\n").filter { it.isNotEmpty() }

    private fun readSet(key: String): Set<String> =
        HashSet(prefs.getStringSet(key, emptySet()) ?: emptySet<String>())

    private fun addTo(key: String, domain: String): Boolean {
        val normalized = DomainFilter.normalize(domain)
        if (!normalized.contains('.') || normalized.contains(' ')) return false
        writeSet(key, readSet(key) + normalized)
        return true
    }

    private fun removeFrom(key: String, domain: String) {
        writeSet(key, readSet(key) - domain)
    }

    private fun writeSet(key: String, values: Set<String>) {
        prefs.edit()
            .putStringSet(key, HashSet(values))
            .putLong(KEY_VERSION, version + 1)
            .apply()
    }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_VERSION = "version"
        const val KEY_CATEGORIES = "categories"
        const val KEY_BLOCKED = "custom_blocked"
        const val KEY_ALLOWED = "custom_allowed"
        const val KEY_STATS_DAY = "stats_day"
        const val KEY_STATS_COUNT = "stats_count"
        const val KEY_RECENT = "recent_blocked"
        const val MAX_RECENT = 20
        const val DEDUPE_MS = 10_000L
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
