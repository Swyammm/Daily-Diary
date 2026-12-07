package com.example.securediary.data.repository

import com.example.securediary.data.local.dao.NoteDao
import com.example.securediary.data.local.entities.NoteEntity
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.security.EncryptionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrivateNoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
    private val encryptionManager: EncryptionManager
) : PrivateNoteRepository {

    private val scope = "PRIVATE"

    override fun getPrivateNotes(): Flow<List<Note>> {
        return noteDao.getNotesByScope(scope).map { entities ->
            entities.map { it.toNote() }
        }
    }

    override fun getPrivateNotesByNotebook(notebookId: String): Flow<List<Note>> {
        return noteDao.getNotesByNotebookAndScope(notebookId, scope).map { entities ->
            entities.map { it.toNote() }
        }
    }

    override suspend fun getNoteById(id: String): Note? {
        val entity = noteDao.getNoteById(id) ?: return null
        if (entity.securityScope != scope) return null
        return entity.toNote()
    }

    override suspend fun saveNote(note: Note) {
        val entity = note.toEntity(scope)
        noteDao.insertOrUpdate(entity)
    }

    override suspend fun softDeleteNote(id: String) {
        val entity = noteDao.getNoteById(id) ?: return
        if (entity.securityScope == scope) {
            val updated = entity.copy(deletedAt = System.currentTimeMillis())
            noteDao.insertOrUpdate(updated)
        }
    }

    private fun NoteEntity.toNote(): Note {
        return Note(
            id = id,
            notebookId = notebookId,
            title = encryptionManager.decrypt(encryptedTitle),
            content = encryptionManager.decrypt(encryptedContent),
            noteTheme = noteTheme,
            isFavorite = isFavorite,
            isPinned = isPinned,
            reminderTimeMillis = reminderTimeMillis,
            createdAt = createdAt,
            updatedAt = updatedAt,
            timeSpentSeconds = timeSpentSeconds,
            deletedAt = deletedAt,
            securityScope = securityScope
        )
    }

    private fun Note.toEntity(scope: String): NoteEntity {
        return NoteEntity(
            id = id,
            notebookId = notebookId,
            encryptedTitle = encryptionManager.encrypt(title),
            encryptedContent = encryptionManager.encrypt(content),
            noteTheme = noteTheme,
            isFavorite = isFavorite,
            isPinned = isPinned,
            reminderTimeMillis = reminderTimeMillis,
            createdAt = if (createdAt > 0L) createdAt else System.currentTimeMillis(),
            updatedAt = if (updatedAt > 0L) updatedAt else System.currentTimeMillis(),
            timeSpentSeconds = timeSpentSeconds,
            deletedAt = deletedAt,
            securityScope = scope
        )
    }
}
