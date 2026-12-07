package com.example.securediary.data.repository

import com.example.securediary.data.local.dao.NoteDao
import com.example.securediary.data.local.entities.NoteEntity
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.repository.RecycleBinRepository
import com.example.securediary.security.EncryptionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecycleBinRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
    private val encryptionManager: EncryptionManager
) : RecycleBinRepository {

    override fun getDeletedNormalNotes(): Flow<List<Note>> {
        return noteDao.getDeletedNotesByScope("NORMAL").map { list ->
            list.map { it.toNote() }
        }
    }

    override fun getDeletedPrivateNotes(): Flow<List<Note>> {
        return noteDao.getDeletedNotesByScope("PRIVATE").map { list ->
            list.map { it.toNote() }
        }
    }

    override suspend fun restoreNote(id: String) {
        val entity = noteDao.getNoteById(id) ?: return
        val restored = entity.copy(deletedAt = null)
        noteDao.insertOrUpdate(restored)
    }

    override suspend fun deletePermanently(id: String) {
        noteDao.deletePermanently(id)
    }

    override suspend fun emptyRecycleBin(scope: String) {
        noteDao.emptyRecycleBinByScope(scope)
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
}
