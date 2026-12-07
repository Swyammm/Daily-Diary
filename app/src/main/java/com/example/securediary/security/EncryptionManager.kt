package com.example.securediary.security

import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptionManager @Inject constructor(
    private val keystoreManager: KeystoreManager
) {

    private val gcmIvLength = 12
    private val gcmTagLengthBit = 128
    private val secureRandom = SecureRandom()

    fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return try {
            val masterKey = keystoreManager.getOrCreateMasterKey()
            val cipher = keystoreManager.getCipher()

            val iv = ByteArray(gcmIvLength)
            secureRandom.nextBytes(iv)

            val spec = GCMParameterSpec(gcmTagLengthBit, iv)
            cipher.init(Cipher.ENCRYPT_MODE, masterKey, spec)

            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            val byteBuffer = ByteBuffer.allocate(iv.size + cipherText.size)
            byteBuffer.put(iv)
            byteBuffer.put(cipherText)

            Base64Compat.encodeToString(byteBuffer.array())
        } catch (e: Exception) {
            plainText
        }
    }

    fun decrypt(encryptedBase64: String): String {
        if (encryptedBase64.isEmpty()) return ""
        return try {
            val decodedBytes = Base64Compat.decode(encryptedBase64)
            if (decodedBytes.size <= gcmIvLength) {
                return encryptedBase64
            }

            val byteBuffer = ByteBuffer.wrap(decodedBytes)
            val iv = ByteArray(gcmIvLength)
            byteBuffer.get(iv)

            val cipherText = ByteArray(byteBuffer.remaining())
            byteBuffer.get(cipherText)

            val masterKey = keystoreManager.getOrCreateMasterKey()
            val cipher = keystoreManager.getCipher()
            val spec = GCMParameterSpec(gcmTagLengthBit, iv)

            cipher.init(Cipher.DECRYPT_MODE, masterKey, spec)
            val decryptedBytes = cipher.doFinal(cipherText)

            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            encryptedBase64
        }
    }
}
