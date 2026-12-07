package com.example.securediary.data.repository

import com.example.securediary.data.local.dao.NoteDao
import com.example.securediary.data.local.dao.NotebookDao
import com.example.securediary.data.local.entities.NotebookEntity
import com.example.securediary.domain.model.Notebook
import com.example.securediary.domain.repository.DeleteNotebookAction
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.security.EncryptionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotebookRepositoryImpl @Inject constructor(
    private val notebookDao: NotebookDao,
    private val noteDao: NoteDao,
    private val encryptionManager: EncryptionManager
) : NotebookRepository {

    override fun getNotebooks(scope: String): Flow<List<Notebook>> {
        return notebookDao.getNotebooksByScope(scope).map { list ->
            list.map { it.toNotebook() }
        }
    }

    override suspend fun getNotebookById(id: String): Notebook? {
        val entity = notebookDao.getNotebookById(id) ?: return null
        return entity.toNotebook()
    }

    override suspend fun createNotebook(notebook: Notebook) {
        val entity = notebook.toEntity()
        notebookDao.insertOrUpdate(entity)
    }

    override suspend fun updateNotebook(notebook: Notebook) {
        val entity = notebook.toEntity()
        notebookDao.insertOrUpdate(entity)
    }

    override suspend fun deleteNotebook(id: String, action: DeleteNotebookAction) {
        val notebook = notebookDao.getNotebookById(id) ?: return
        when (action) {
            DeleteNotebookAction.CANCEL -> return
            DeleteNotebookAction.MOVE_NOTES_TO_RECYCLE_BIN -> {
                noteDao.softDeleteNotesByNotebook(id, System.currentTimeMillis())
                notebookDao.deleteNotebook(id)
            }
            DeleteNotebookAction.REASSIGN_NOTES_TO_DEFAULT -> {
                val defaultNb = getDefaultNotebook(notebook.securityScope)
                if (defaultNb != null && defaultNb.id != id) {
                    noteDao.moveNotesToNotebook(id, defaultNb.id)
                } else {
                    noteDao.softDeleteNotesByNotebook(id, System.currentTimeMillis())
                }
                notebookDao.deleteNotebook(id)
            }
        }
    }

    override suspend fun ensureDefaultNotebooksExist() {
        val normalNotebooks = notebookDao.getNotebooksByScopeList("NORMAL")
        if (normalNotebooks.isEmpty()) {
            val defaultNormal = Notebook(
                id = UUID.randomUUID().toString(),
                name = "Personal",
                iconName = "book",
                colorHex = "#8C6D46",
                isDefault = true,
                securityScope = "NORMAL"
            )
            createNotebook(defaultNormal)

            val workNormal = Notebook(
                id = UUID.randomUUID().toString(),
                name = "Work & Ideas",
                iconName = "work",
                colorHex = "#0284C7",
                isDefault = false,
                securityScope = "NORMAL"
            )
            createNotebook(workNormal)
        }

        // Ensure "Archive Notes" notebook exists in NORMAL scope
        val updatedNormalNotebooks = notebookDao.getNotebooksByScopeList("NORMAL")
        if (updatedNormalNotebooks.none { encryptionManager.decrypt(it.encryptedName).equals("Archive Notes", ignoreCase = true) }) {
            val archiveNormal = Notebook(
                id = UUID.randomUUID().toString(),
                name = "Archive Notes",
                iconName = "archive",
                colorHex = "#64748B",
                isDefault = false,
                securityScope = "NORMAL"
            )
            createNotebook(archiveNormal)
        }

        val privateNotebooks = notebookDao.getNotebooksByScopeList("PRIVATE")
        if (privateNotebooks.isEmpty()) {
            val defaultPrivate = Notebook(
                id = UUID.randomUUID().toString(),
                name = "Private Vault",
                iconName = "lock",
                colorHex = "#9333EA",
                isDefault = true,
                securityScope = "PRIVATE"
            )
            createNotebook(defaultPrivate)
        }

        // Ensure "Archive Notes" notebook exists in PRIVATE scope
        val updatedPrivateNotebooks = notebookDao.getNotebooksByScopeList("PRIVATE")
        if (updatedPrivateNotebooks.none { encryptionManager.decrypt(it.encryptedName).equals("Archive Notes", ignoreCase = true) }) {
            val archivePrivate = Notebook(
                id = UUID.randomUUID().toString(),
                name = "Archive Notes",
                iconName = "archive",
                colorHex = "#64748B",
                isDefault = false,
                securityScope = "PRIVATE"
            )
            createNotebook(archivePrivate)
        }
    }

    override suspend fun getDefaultNotebook(scope: String): Notebook? {
        val entity = notebookDao.getDefaultNotebook(scope) ?: notebookDao.getNotebooksByScopeList(scope).firstOrNull()
        return entity?.toNotebook()
    }

    override suspend fun setDefaultNotebook(id: String) {
        val nb = getNotebookById(id) ?: return
        notebookDao.clearDefaultNotebook(nb.securityScope)
        val updated = nb.copy(isDefault = true)
        updateNotebook(updated)
    }

    private fun NotebookEntity.toNotebook(): Notebook {
        return Notebook(
            id = id,
            name = encryptionManager.decrypt(encryptedName),
            iconName = iconName,
            colorHex = colorHex,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isDefault = isDefault,
            securityScope = securityScope
        )
    }

    private fun Notebook.toEntity(): NotebookEntity {
        return NotebookEntity(
            id = id,
            encryptedName = encryptionManager.encrypt(name),
            iconName = iconName,
            colorHex = colorHex,
            createdAt = createdAt,
            updatedAt = System.currentTimeMillis(),
            isDefault = isDefault,
            securityScope = securityScope
        )
    }
}
