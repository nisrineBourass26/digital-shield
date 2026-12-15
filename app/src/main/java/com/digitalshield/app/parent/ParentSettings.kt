package com.digitalshield.app.parent

import android.content.Context
import android.content.SharedPreferences
import com.digitalshield.app.screentime.AgeProfiles

/** Parent-side settings saved on the phone: the PIN (as a hash), the age profile and the first-run disclosure. */
class ParentSettings(context: Context) : PinStore {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("digital_shield_parent", Context.MODE_PRIVATE)

    override var saltHex: String?
        get() = prefs.getString(KEY_SALT, null)
        set(value) {
            prefs.edit().putString(KEY_SALT, value).apply()
        }

    override var hashHex: String?
        get() = prefs.getString(KEY_HASH, null)
        set(value) {
            prefs.edit().putString(KEY_HASH, value).apply()
        }

    override var failures: Int
        get() = prefs.getInt(KEY_FAILURES, 0)
        set(value) {
            prefs.edit().putInt(KEY_FAILURES, value).apply()
        }

    override var lockouts: Int
        get() = prefs.getInt(KEY_LOCKOUTS, 0)
        set(value) {
            prefs.edit().putInt(KEY_LOCKOUTS, value).apply()
        }

    override var lockedUntil: Long
        get() = prefs.getLong(KEY_LOCKED_UNTIL, 0L)
        set(value) {
            prefs.edit().putLong(KEY_LOCKED_UNTIL, value).apply()
        }

    var ageProfileIndex: Int
        get() = prefs.getInt(KEY_AGE_PROFILE, AgeProfiles.DEFAULT_INDEX)
            .coerceIn(0, AgeProfiles.all.lastIndex)
        set(value) {
            prefs.edit().putInt(KEY_AGE_PROFILE, value).apply()
        }

    var disclosureAccepted: Boolean
        get() = prefs.getBoolean(KEY_DISCLOSURE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_DISCLOSURE, value).apply()
        }

    private companion object {
        const val KEY_SALT = "pin_salt"
        const val KEY_HASH = "pin_hash"
        const val KEY_FAILURES = "pin_failures"
        const val KEY_LOCKOUTS = "pin_lockouts"
        const val KEY_LOCKED_UNTIL = "pin_locked_until"
        const val KEY_AGE_PROFILE = "age_profile_index"
        const val KEY_DISCLOSURE = "disclosure_accepted"
    }
}
