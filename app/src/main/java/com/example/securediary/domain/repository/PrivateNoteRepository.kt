package com.example.securediary.domain.repository

import com.example.securediary.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface PrivateNoteRepository {
    fun getPrivateNotes(): Flow<List<Note>>
    fun getPrivateNotesByNotebook(notebookId: String): Flow<List<Note>>
    suspend fun getNoteById(id: String): Note?
    suspend fun saveNote(note: Note)
    suspend fun softDeleteNote(id: String)
}
