package com.example.securediary.data.repository

import com.example.securediary.data.local.dao.SecurityDao
import com.example.securediary.data.local.entities.SecurityMetadataEntity
import com.example.securediary.domain.repository.SecurityRepository
import com.example.securediary.security.PassphraseHasher
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepositoryImpl @Inject constructor(
    private val securityDao: SecurityDao,
    private val passphraseHasher: PassphraseHasher
) : SecurityRepository {

    private val KEY_SECRET_HASH = "secret_key_passphrase_hash"

    override suspend fun hasSecretKey(): Boolean {
        val entry = securityDao.getMetadata(KEY_SECRET_HASH)
        return entry != null && entry.value.isNotBlank()
    }

    override suspend fun createSecretKey(passphrase: String): Boolean {
        if (passphrase.isBlank()) return false
        val hashed = passphraseHasher.hashPassphrase(passphrase)
        securityDao.setMetadata(SecurityMetadataEntity(KEY_SECRET_HASH, hashed))
        return true
    }

    override suspend fun verifySecretKey(passphrase: String): Boolean {
        val entry = securityDao.getMetadata(KEY_SECRET_HASH) ?: return false
        return passphraseHasher.verifyPassphrase(passphrase, entry.value)
    }

    override suspend fun changeSecretKey(oldPassphrase: String, newPassphrase: String): Boolean {
        if (!verifySecretKey(oldPassphrase)) return false
        return createSecretKey(newPassphrase)
    }
}
