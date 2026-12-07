package com.example.securediary.domain.repository

import com.example.securediary.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NormalNoteRepository {
    fun getNormalNotes(): Flow<List<Note>>
    fun getNormalNotesByNotebook(notebookId: String): Flow<List<Note>>
    suspend fun getNoteById(id: String): Note?
    suspend fun saveNote(note: Note)
    suspend fun softDeleteNote(id: String)
}
