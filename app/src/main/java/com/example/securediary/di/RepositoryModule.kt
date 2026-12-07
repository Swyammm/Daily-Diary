package com.example.securediary.di

import com.example.securediary.data.repository.NormalNoteRepositoryImpl
import com.example.securediary.data.repository.NotebookRepositoryImpl
import com.example.securediary.data.repository.PrivateNoteRepositoryImpl
import com.example.securediary.data.repository.RecycleBinRepositoryImpl
import com.example.securediary.data.repository.SecurityRepositoryImpl
import com.example.securediary.domain.repository.NormalNoteRepository
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.domain.repository.RecycleBinRepository
import com.example.securediary.domain.repository.SecurityRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNormalNoteRepository(
        impl: NormalNoteRepositoryImpl
    ): NormalNoteRepository

    @Binds
    @Singleton
    abstract fun bindPrivateNoteRepository(
        impl: PrivateNoteRepositoryImpl
    ): PrivateNoteRepository

    @Binds
    @Singleton
    abstract fun bindRecycleBinRepository(
        impl: RecycleBinRepositoryImpl
    ): RecycleBinRepository

    @Binds
    @Singleton
    abstract fun bindNotebookRepository(
        impl: NotebookRepositoryImpl
    ): NotebookRepository

    @Binds
    @Singleton
    abstract fun bindSecurityRepository(
        impl: SecurityRepositoryImpl
    ): SecurityRepository
}
