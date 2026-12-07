package com.example.securediary.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KeystoreManager @Inject constructor() {

    private val androidKeystore = "AndroidKeyStore"
    private val keyAlias = "SecureDiaryMasterKey_v1"

    private var inMemoryFallbackKey: SecretKey? = null

    @Synchronized
    fun getOrCreateMasterKey(): SecretKey {
        try {
            val keyStore = KeyStore.getInstance(androidKeystore).apply { load(null) }
            if (keyStore.containsAlias(keyAlias)) {
                val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
                if (existingKey != null) {
                    return existingKey
                }
            }

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                androidKeystore
            )

            val keySpec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()

            keyGenerator.init(keySpec)
            return keyGenerator.generateKey()
        } catch (e: Exception) {
            return getFallbackKey()
        }
    }

    @Synchronized
    private fun getFallbackKey(): SecretKey {
        if (inMemoryFallbackKey == null) {
            val keyGen = KeyGenerator.getInstance("AES")
            keyGen.init(256)
            inMemoryFallbackKey = keyGen.generateKey()
        }
        return inMemoryFallbackKey!!
    }

    fun getCipher(): Cipher {
        return Cipher.getInstance("AES/GCM/NoPadding")
    }
}
