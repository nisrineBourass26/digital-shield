package com.digitalshield.app.parent

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.math.ceil

object Hex {
    fun encode(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    fun decode(text: String): ByteArray =
        ByteArray(text.length / 2) { text.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}

/** A PIN is 4 to 6 plain digits (0-9 only). */
object PinPolicy {
    fun isValid(pin: String): Boolean = pin.length in 4..6 && pin.all { it in '0'..'9' }
}

/** The PIN itself is never stored: only a salted, slow hash of it. */
object PinHasher {
    private const val ITERATIONS = 100_000

    fun newSalt(): ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }

    fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    fun matches(pin: String, salt: ByteArray, expected: ByteArray): Boolean =
        MessageDigest.isEqual(hash(pin, salt), expected)
}

/** Where the lock keeps its data. On the phone this is SharedPreferences; in tests, plain memory. */
interface PinStore {
    var saltHex: String?
    var hashHex: String?
    var failures: Int
    var lockouts: Int
    var lockedUntil: Long
}

sealed class PinResult {
    object Correct : PinResult()
    data class Wrong(val attemptsLeft: Int) : PinResult()
    data class Locked(val secondsLeft: Int) : PinResult()
}

/**
 * Parent PIN with protection against guessing: 5 wrong tries lock the PIN for 30 seconds,
 * then 1 minute, 2 minutes... up to 15 minutes. The counters are saved, so closing the app does not reset them.
 */
class ParentLock(
    private val store: PinStore,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    fun hasPin(): Boolean = store.hashHex != null

    fun setPin(pin: String): Boolean {
        if (!PinPolicy.isValid(pin)) return false
        val salt = PinHasher.newSalt()
        store.saltHex = Hex.encode(salt)
        store.hashHex = Hex.encode(PinHasher.hash(pin, salt))
        store.failures = 0
        store.lockouts = 0
        store.lockedUntil = 0L
        return true
    }

    fun check(pin: String): PinResult {
        val now = clock()
        val remaining = store.lockedUntil - now
        if (remaining > 0) return PinResult.Locked(ceil(remaining / 1000.0).toInt())

        val salt = store.saltHex
        val expected = store.hashHex
        val correct = salt != null && expected != null &&
            PinHasher.matches(pin, Hex.decode(salt), Hex.decode(expected))

        if (correct) {
            store.failures = 0
            store.lockouts = 0
            return PinResult.Correct
        }

        store.failures += 1
        if (store.failures >= MAX_ATTEMPTS) {
            store.failures = 0
            val duration = minOf(BASE_LOCK_MS shl minOf(store.lockouts, 10), MAX_LOCK_MS)
            store.lockouts += 1
            store.lockedUntil = now + duration
            return PinResult.Locked(ceil(duration / 1000.0).toInt())
        }
        return PinResult.Wrong(MAX_ATTEMPTS - store.failures)
    }

    companion object {
        const val MAX_ATTEMPTS = 5
        const val BASE_LOCK_MS = 30_000L
        const val MAX_LOCK_MS = 15 * 60_000L
    }
}
