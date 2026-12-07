package com.example.securediary.security

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PassphraseHasher @Inject constructor() {

    private val iterations = 100_000
    private val keyLengthBits = 256
    private val saltByteLength = 16
    private val secureRandom = SecureRandom()

    fun hashPassphrase(passphrase: String): String {
        val salt = ByteArray(saltByteLength)
        secureRandom.nextBytes(salt)

        val hash = pbkdf2(passphrase.toCharArray(), salt, iterations, keyLengthBits)

        val saltBase64 = Base64Compat.encodeToString(salt)
        val hashBase64 = Base64Compat.encodeToString(hash)

        return "$iterations:$saltBase64:$hashBase64"
    }

    fun verifyPassphrase(passphrase: String, storedFormattedHash: String): Boolean {
        if (storedFormattedHash.isBlank()) return false
        return try {
            val parts = storedFormattedHash.split(":")
            if (parts.size != 3) return false

            val storedIterations = parts[0].toIntOrNull() ?: return false
            val salt = Base64Compat.decode(parts[1])
            val storedHash = Base64Compat.decode(parts[2])

            val testHash = pbkdf2(passphrase.toCharArray(), salt, storedIterations, storedHash.size * 8)

            slowEquals(storedHash, testHash)
        } catch (e: Exception) {
            false
        }
    }

    private fun pbkdf2(chars: CharArray, salt: ByteArray, iterations: Int, keyLengthBits: Int): ByteArray {
        val spec = PBEKeySpec(chars, salt, iterations, keyLengthBits)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    private fun slowEquals(a: ByteArray, b: ByteArray): Boolean {
        var diff = a.size xor b.size
        val minLen = minOf(a.size, b.size)
        for (i in 0 until minLen) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
        }
        return diff == 0
    }
}
