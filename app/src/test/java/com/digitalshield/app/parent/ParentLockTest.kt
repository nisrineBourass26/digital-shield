package com.digitalshield.app.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentLockTest {

    private class MemoryStore : PinStore {
        override var saltHex: String? = null
        override var hashHex: String? = null
        override var failures: Int = 0
        override var lockouts: Int = 0
        override var lockedUntil: Long = 0L
    }

    private var now = 1_000_000L
    private val store = MemoryStore()
    private val lock = ParentLock(store) { now }

    @Test
    fun pinPolicyAcceptsOnlyFourToSixAsciiDigits() {
        assertTrue(PinPolicy.isValid("1234"))
        assertTrue(PinPolicy.isValid("123456"))
        assertFalse(PinPolicy.isValid("123"))
        assertFalse(PinPolicy.isValid("1234567"))
        assertFalse(PinPolicy.isValid("12a4"))
        assertFalse(PinPolicy.isValid("\u0661\u0662\u0663\u0664")) // Arabic-Indic digits are rejected
        assertFalse(PinPolicy.isValid(""))
    }

    @Test
    fun hexRoundTrips() {
        val bytes = byteArrayOf(0, 1, 127, -128, -1, 42)
        assertEquals(bytes.toList(), Hex.decode(Hex.encode(bytes)).toList())
    }

    @Test
    fun storedDataNeverContainsThePin() {
        assertTrue(lock.setPin("4821"))
        assertFalse(store.hashHex!!.contains("4821"))
        assertEquals(64, store.hashHex!!.length)
        assertEquals(32, store.saltHex!!.length)
    }

    @Test
    fun sameWrongPinGivesDifferentHashesBecauseOfSalt() {
        val other = MemoryStore()
        ParentLock(other) { now }.setPin("4821")
        lock.setPin("4821")
        assertTrue(other.hashHex != store.hashHex)
    }

    @Test
    fun correctPinUnlocksAndWrongPinDoesNot() {
        lock.setPin("4821")
        assertEquals(PinResult.Correct, lock.check("4821"))
        assertEquals(PinResult.Wrong(4), lock.check("0000"))
        assertEquals(PinResult.Wrong(3), lock.check("1111"))
    }

    @Test
    fun successResetsTheFailureCount() {
        lock.setPin("4821")
        lock.check("0000")
        lock.check("0000")
        assertEquals(PinResult.Correct, lock.check("4821"))
        assertEquals(PinResult.Wrong(4), lock.check("0000"))
    }

    @Test
    fun fiveWrongTriesLockForThirtySeconds() {
        lock.setPin("4821")
        repeat(4) { lock.check("0000") }
        assertEquals(PinResult.Locked(30), lock.check("0000"))
        // Even the right PIN is refused while locked.
        assertEquals(PinResult.Locked(30), lock.check("4821"))
        now += 10_000
        assertEquals(PinResult.Locked(20), lock.check("4821"))
        now += 20_000
        assertEquals(PinResult.Correct, lock.check("4821"))
    }

    @Test
    fun lockGetsLongerEachTime() {
        lock.setPin("4821")
        repeat(4) { lock.check("0000") }
        assertEquals(PinResult.Locked(30), lock.check("0000"))
        now += 31_000
        repeat(4) { lock.check("0000") }
        assertEquals(PinResult.Locked(60), lock.check("0000"))
    }

    @Test
    fun lockNeverExceedsFifteenMinutes() {
        lock.setPin("4821")
        var last = 0
        repeat(12) {
            repeat(4) { lock.check("0000") }
            val r = lock.check("0000") as PinResult.Locked
            last = r.secondsLeft
            now += 16 * 60_000L
        }
        assertEquals(900, last)
    }

    @Test
    fun lockoutSurvivesRestartBecauseItIsInTheStore() {
        lock.setPin("4821")
        repeat(5) { lock.check("0000") }
        val restarted = ParentLock(store) { now }
        assertTrue(restarted.check("4821") is PinResult.Locked)
    }

    @Test
    fun invalidNewPinIsRejected() {
        assertFalse(lock.setPin("12"))
        assertFalse(lock.hasPin())
        assertTrue(lock.setPin("1234"))
        assertTrue(lock.hasPin())
    }
}
