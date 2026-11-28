package com.municipal.msmp.core.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    private val hasher = PasswordHasher()

    @Test
    fun hashAndVerify_validInput_returnsTrue() {
        val secretInput = "MunicipalSample#2026".toCharArray()
        val hash = hasher.hashPassword(secretInput)

        assertTrue(hash.startsWith("pbkdf2_sha256$"))
        assertTrue(hasher.verifyPassword("MunicipalSample#2026".toCharArray(), hash))
        assertFalse(hasher.verifyPassword("WrongInput#2026".toCharArray(), hash))
    }

    @Test
    fun hashPassword_sameInputTwice_producesDistinctSaltedHashes() {
        val firstHash = hasher.hashPassword("SampleInput#1".toCharArray())
        val secondHash = hasher.hashPassword("SampleInput#1".toCharArray())

        assertNotEquals(firstHash, secondHash)
    }

    @Test
    fun verifyPassword_malformedHash_returnsFalse() {
        assertFalse(hasher.verifyPassword("anything".toCharArray(), "invalid-format"))
    }
}
