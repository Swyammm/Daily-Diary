package com.example.securediary.domain.repository

import com.example.securediary.domain.model.Notebook
import kotlinx.coroutines.flow.Flow

interface NotebookRepository {
    fun getNotebooks(scope: String): Flow<List<Notebook>>
    suspend fun getNotebookById(id: String): Notebook?
    suspend fun createNotebook(notebook: Notebook)
    suspend fun updateNotebook(notebook: Notebook)
    suspend fun deleteNotebook(id: String, action: DeleteNotebookAction)
    suspend fun ensureDefaultNotebooksExist()
    suspend fun getDefaultNotebook(scope: String): Notebook?
    suspend fun setDefaultNotebook(id: String)
}

enum class DeleteNotebookAction {
    MOVE_NOTES_TO_RECYCLE_BIN,
    REASSIGN_NOTES_TO_DEFAULT,
    CANCEL
}
