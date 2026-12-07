package com.example.securediary.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PassphraseHasherTest {

    private lateinit var passphraseHasher: PassphraseHasher

    @Before
    fun setUp() {
        passphraseHasher = PassphraseHasher()
    }

    @Test
    fun `hashPassphrase produces different hashes for same passphrase due to random salt`() {
        val passphrase = "MySecretPassphrase123"
        val hash1 = passphraseHasher.hashPassphrase(passphrase)
        val hash2 = passphraseHasher.hashPassphrase(passphrase)

        assertNotEquals(hash1, hash2)
    }

    @Test
    fun `verifyPassphrase returns true for correct passphrase`() {
        val passphrase = "MySecretPassphrase123"
        val storedHash = passphraseHasher.hashPassphrase(passphrase)

        val result = passphraseHasher.verifyPassphrase(passphrase, storedHash)
        assertTrue(result)
    }

    @Test
    fun `verifyPassphrase returns false for incorrect passphrase`() {
        val passphrase = "MySecretPassphrase123"
        val storedHash = passphraseHasher.hashPassphrase(passphrase)

        val result = passphraseHasher.verifyPassphrase("WrongPassphrase", storedHash)
        assertFalse(result)
    }
}
