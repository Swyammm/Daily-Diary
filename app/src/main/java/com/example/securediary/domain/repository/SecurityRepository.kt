package com.example.securediary.domain.repository

interface SecurityRepository {
    suspend fun hasSecretKey(): Boolean
    suspend fun createSecretKey(passphrase: String): Boolean
    suspend fun verifySecretKey(passphrase: String): Boolean
    suspend fun changeSecretKey(oldPassphrase: String, newPassphrase: String): Boolean
}
