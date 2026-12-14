package com.digitalshield.app.screentime

import java.time.LocalTime

object KnownApps {
    const val TIKTOK = "com.zhiliaoapp.musically"
    const val INSTAGRAM = "com.instagram.android"
    const val WHATSAPP = "com.whatsapp"
    const val FACEBOOK = "com.facebook.katana"

    private val displayNames = mapOf(
        TIKTOK to "TikTok",
        INSTAGRAM to "Instagram",
        WHATSAPP to "WhatsApp",
        FACEBOOK to "Facebook"
    )

    fun nameOf(packageName: String): String = displayNames[packageName] ?: packageName
}

data class AppLimit(val packageName: String, val dailyLimitMinutes: Int)

data class Bedtime(val enabled: Boolean, val start: LocalTime, val end: LocalTime)

data class ScreenTimePolicy(
    val limits: List<AppLimit> = emptyList(),
    val bedtime: Bedtime = Bedtime(false, LocalTime.of(21, 30), LocalTime.of(7, 0)),
    val warningPercent: Int = 80,
    val exemptPackages: Set<String> = emptySet()
)

enum class AppStatus { OK, WARNING, LIMIT_REACHED, BEDTIME }

data class AppDecision(
    val packageName: String,
    val usedMinutes: Int,
    val limitMinutes: Int?,
    val remainingMinutes: Int?,
    val status: AppStatus,
    val message: String
)

/** Pure decision logic: given a policy, today's usage and the current time, what should happen to each app. */
object ScreenTimeEngine {

    /** Bedtime can cross midnight (21:30 to 07:00). Start is included, end is excluded. */
    fun isBedtime(now: LocalTime, bedtime: Bedtime): Boolean {
        if (!bedtime.enabled) return false
        val start = bedtime.start
        val end = bedtime.end
        return when {
            start == end -> false
            start.isBefore(end) -> !now.isBefore(start) && now.isBefore(end)
            else -> !now.isBefore(start) || now.isBefore(end)
        }
    }

    fun evaluateApp(
        policy: ScreenTimePolicy,
        packageName: String,
        usageSeconds: Long,
        now: LocalTime
    ): AppDecision {
        val name = KnownApps.nameOf(packageName)
        val usedMinutes = (usageSeconds / 60).toInt()
        val limit = policy.limits.firstOrNull { it.packageName == packageName }?.dailyLimitMinutes

        if (packageName in policy.exemptPackages) {
            return AppDecision(packageName, usedMinutes, null, null, AppStatus.OK, "$name is always allowed.")
        }
        if (isBedtime(now, policy.bedtime)) {
            return AppDecision(
                packageName, usedMinutes, limit, null, AppStatus.BEDTIME,
                "Bedtime: $name is not available until ${policy.bedtime.end}."
            )
        }
        if (limit == null) {
            return AppDecision(packageName, usedMinutes, null, null, AppStatus.OK, "No limit set for $name.")
        }

        val limitSeconds = limit * 60L
        val remaining = ((limitSeconds - usageSeconds + 59) / 60).toInt().coerceAtLeast(0)

        return when {
            usageSeconds >= limitSeconds -> AppDecision(
                packageName, usedMinutes, limit, 0, AppStatus.LIMIT_REACHED,
                "Daily limit reached for $name."
            )
            usageSeconds * 100 >= limitSeconds * policy.warningPercent -> AppDecision(
                packageName, usedMinutes, limit, remaining, AppStatus.WARNING,
                "$remaining minute(s) left for $name today."
            )
            else -> AppDecision(
                packageName, usedMinutes, limit, remaining, AppStatus.OK,
                "$remaining minute(s) left for $name today."
            )
        }
    }

    fun evaluate(
        policy: ScreenTimePolicy,
        usageSecondsByPackage: Map<String, Long>,
        now: LocalTime
    ): List<AppDecision> {
        val packages = (policy.limits.map { it.packageName } + usageSecondsByPackage.keys).distinct()
        return packages.map { evaluateApp(policy, it, usageSecondsByPackage[it] ?: 0L, now) }
    }
}

/**
 * Starting points that a parent can edit. The four social apps set their own minimum age
 * (generally 13), so younger profiles start with those apps closed.
 */
object DefaultPolicies {
    fun forAge(age: Int): ScreenTimePolicy {
        require(age in 3..17) { "Age must be between 3 and 17" }
        val allClosed = listOf(
            AppLimit(KnownApps.TIKTOK, 0),
            AppLimit(KnownApps.INSTAGRAM, 0),
            AppLimit(KnownApps.FACEBOOK, 0),
            AppLimit(KnownApps.WHATSAPP, 0)
        )
        return when {
            age <= 5 -> ScreenTimePolicy(
                limits = allClosed,
                bedtime = Bedtime(true, LocalTime.of(19, 30), LocalTime.of(7, 0))
            )
            age <= 9 -> ScreenTimePolicy(
                limits = allClosed,
                bedtime = Bedtime(true, LocalTime.of(20, 30), LocalTime.of(7, 0))
            )
            age <= 12 -> ScreenTimePolicy(
                limits = listOf(
                    AppLimit(KnownApps.TIKTOK, 0),
                    AppLimit(KnownApps.INSTAGRAM, 0),
                    AppLimit(KnownApps.FACEBOOK, 0),
                    AppLimit(KnownApps.WHATSAPP, 30)
                ),
                bedtime = Bedtime(true, LocalTime.of(21, 0), LocalTime.of(7, 0))
            )
            else -> ScreenTimePolicy(
                limits = listOf(
                    AppLimit(KnownApps.TIKTOK, 60),
                    AppLimit(KnownApps.INSTAGRAM, 60),
                    AppLimit(KnownApps.FACEBOOK, 30),
                    AppLimit(KnownApps.WHATSAPP, 90)
                ),
                bedtime = Bedtime(true, LocalTime.of(22, 0), LocalTime.of(7, 0))
            )
        }
    }
}
