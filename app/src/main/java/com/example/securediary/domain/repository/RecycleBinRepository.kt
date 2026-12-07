package com.example.securediary.domain.repository

import com.example.securediary.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface RecycleBinRepository {
    fun getDeletedNormalNotes(): Flow<List<Note>>
    fun getDeletedPrivateNotes(): Flow<List<Note>>
    suspend fun restoreNote(id: String)
    suspend fun deletePermanently(id: String)
    suspend fun emptyRecycleBin(scope: String)
}
