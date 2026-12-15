package com.digitalshield.app.screentime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeProfilesTest {

    @Test
    fun everyProfileMapsToAValidDefaultPolicy() {
        AgeProfiles.all.forEach { profile ->
            val policy = DefaultPolicies.forAge(profile.representativeAge)
            assertTrue(policy.limits.isNotEmpty())
        }
    }

    @Test
    fun defaultIndexIsInRangeAndIsTeenProfile() {
        assertTrue(AgeProfiles.DEFAULT_INDEX in AgeProfiles.all.indices)
        assertEquals("13-17", AgeProfiles.all[AgeProfiles.DEFAULT_INDEX].label)
    }
}
