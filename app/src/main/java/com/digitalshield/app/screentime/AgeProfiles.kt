package com.digitalshield.app.screentime

data class AgeProfile(val label: String, val representativeAge: Int)

object AgeProfiles {
    val all = listOf(
        AgeProfile("3-5", 4),
        AgeProfile("6-9", 8),
        AgeProfile("10-12", 11),
        AgeProfile("13-17", 15)
    )
    const val DEFAULT_INDEX = 3
}
