package com.municipal.msmp.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic password hashing utility for local identity verification.
 *
 * Uses PBKDF2WithHmacSHA256 with a per-user random 16-byte salt and constant-time
 * hash verification. Plaintext passwords are never stored or returned.
 */
class PasswordHasher {

    fun hashPassword(password: CharArray): String {
        val salt = ByteArray(SALT_LENGTH_BYTES).apply {
            SecureRandom().nextBytes(this)
        }
        val derivedKey = deriveKey(password = password, salt = salt, iterations = ITERATIONS)
        val saltEncoded = Base64.getEncoder().encodeToString(salt)
        val hashEncoded = Base64.getEncoder().encodeToString(derivedKey)
        return "$ALGORITHM_PREFIX$$ITERATIONS$$saltEncoded$$hashEncoded"
    }

    fun verifyPassword(password: CharArray, storedHash: String): Boolean {
        val parts = storedHash.split("$")
        if (parts.size != 4 || parts[0] != ALGORITHM_PREFIX) {
            return false
        }

        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { Base64.getDecoder().decode(parts[2]) }.getOrNull() ?: return false
        val expectedHash = runCatching { Base64.getDecoder().decode(parts[3]) }.getOrNull() ?: return false

        val candidateHash = deriveKey(password = password, salt = salt, iterations = iterations)
        return MessageDigest.isEqual(expectedHash, candidateHash)
    }

    private fun deriveKey(
        password: CharArray,
        salt: ByteArray,
        iterations: Int
    ): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private companion object {
        const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        const val ALGORITHM_PREFIX = "pbkdf2_sha256"
        const val ITERATIONS = 65_536
        const val SALT_LENGTH_BYTES = 16
        const val KEY_LENGTH_BITS = 256
    }
}
