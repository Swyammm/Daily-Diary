package com.example.securediary.presentation.notebooks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.domain.model.Notebook
import com.example.securediary.domain.repository.DeleteNotebookAction
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class NotebooksUiState(
    val notebooks: List<Notebook> = emptyList(),
    val isPrivateScope: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotebooksViewModel @Inject constructor(
    private val notebookRepository: NotebookRepository,
    private val sessionManager: SecureSessionManager
) : ViewModel() {

    val uiState: StateFlow<NotebooksUiState> = sessionManager.isPrivateUnlocked
        .flatMapLatest { isPrivate ->
            val scope = if (isPrivate) "PRIVATE" else "NORMAL"
            notebookRepository.getNotebooks(scope).flatMapLatest { list ->
                MutableStateFlow(NotebooksUiState(notebooks = list, isPrivateScope = isPrivate))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NotebooksUiState()
        )

    init {
        viewModelScope.launch {
            notebookRepository.ensureDefaultNotebooksExist()
        }
    }

    fun createNotebook(name: String, colorHex: String = "#8C6D46") {
        if (name.isBlank()) return
        viewModelScope.launch {
            val isPrivate = sessionManager.isPrivateUnlocked.value
            val scope = if (isPrivate) "PRIVATE" else "NORMAL"

            val newNotebook = Notebook(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                iconName = if (isPrivate) "lock" else "book",
                colorHex = colorHex,
                isDefault = false,
                securityScope = scope
            )
            notebookRepository.createNotebook(newNotebook)
        }
    }

    fun renameNotebook(notebook: Notebook, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            val updated = notebook.copy(name = newName.trim(), updatedAt = System.currentTimeMillis())
            notebookRepository.updateNotebook(updated)
        }
    }

    fun deleteNotebook(notebookId: String, action: DeleteNotebookAction) {
        viewModelScope.launch {
            notebookRepository.deleteNotebook(notebookId, action)
        }
    }

    fun setDefaultNotebook(notebookId: String) {
        viewModelScope.launch {
            notebookRepository.setDefaultNotebook(notebookId)
        }
    }
}
