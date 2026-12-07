package com.example.securediary.presentation.privatediary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.model.Notebook
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PrivateDiaryUiState(
    val notes: List<Note> = emptyList(),
    val notebooks: List<Notebook> = emptyList(),
    val selectedNotebookId: String? = null,
    val isUnlocked: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PrivateDiaryViewModel @Inject constructor(
    private val privateNoteRepository: PrivateNoteRepository,
    private val notebookRepository: NotebookRepository,
    private val sessionManager: SecureSessionManager
) : ViewModel() {

    private val _selectedNotebookId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PrivateDiaryUiState> = combine(
        sessionManager.isPrivateUnlocked,
        _selectedNotebookId
    ) { isUnlocked, selectedNbId ->
        Pair(isUnlocked, selectedNbId)
    }.flatMapLatest { (isUnlocked, selectedNbId) ->
        if (!isUnlocked) {
            flowOf(PrivateDiaryUiState(isUnlocked = false))
        } else {
            val notesFlow = if (selectedNbId != null) {
                privateNoteRepository.getPrivateNotesByNotebook(selectedNbId)
            } else {
                privateNoteRepository.getPrivateNotes()
            }

            val notebooksFlow = notebookRepository.getNotebooks("PRIVATE")

            combine(notesFlow, notebooksFlow) { notesList, notebooksList ->
                PrivateDiaryUiState(
                    notes = notesList,
                    notebooks = notebooksList,
                    selectedNotebookId = selectedNbId,
                    isUnlocked = true
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrivateDiaryUiState()
    )

    fun selectNotebook(notebookId: String?) {
        _selectedNotebookId.value = if (_selectedNotebookId.value == notebookId) null else notebookId
    }

    fun lockPrivateMode() {
        sessionManager.lockPrivateMode()
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isFavorite = !note.isFavorite)
            privateNoteRepository.saveNote(updated)
        }
    }
}
