package com.example.securediary.di

import com.example.securediary.security.EncryptionManager
import com.example.securediary.security.KeystoreManager
import com.example.securediary.security.PassphraseHasher
import com.example.securediary.security.SecureSessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideKeystoreManager(): KeystoreManager = KeystoreManager()

    @Provides
    @Singleton
    fun provideEncryptionManager(keystoreManager: KeystoreManager): EncryptionManager {
        return EncryptionManager(keystoreManager)
    }

    @Provides
    @Singleton
    fun providePassphraseHasher(): PassphraseHasher = PassphraseHasher()

    @Provides
    @Singleton
    fun provideSecureSessionManager(): SecureSessionManager = SecureSessionManager()
}
