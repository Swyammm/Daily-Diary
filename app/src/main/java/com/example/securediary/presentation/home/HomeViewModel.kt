package com.example.securediary.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.data.local.preferences.UserPreferencesManager
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.model.NoteLayoutOption
import com.example.securediary.domain.model.Notebook
import com.example.securediary.domain.repository.NormalNoteRepository
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.domain.usecase.SearchNotesUseCase
import com.example.securediary.domain.usecase.SearchResult
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class HomeUiState(
    val notes: List<Note> = emptyList(),
    val favoriteNotes: List<Note> = emptyList(),
    val notebooks: List<Notebook> = emptyList(),
    val selectedNotebookId: String? = null,
    val searchQuery: String = "",
    val isPrivateUnlocked: Boolean = false,
    val selectedNoteIds: Set<String> = emptySet(),
    val noteLayout: NoteLayoutOption = NoteLayoutOption.LIST,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val normalNoteRepository: NormalNoteRepository,
    private val privateNoteRepository: PrivateNoteRepository,
    private val notebookRepository: NotebookRepository,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val preferencesManager: UserPreferencesManager,
    private val sessionManager: SecureSessionManager
) : ViewModel() {

    private val _selectedNotebookId = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedNoteIds = MutableStateFlow<Set<String>>(emptySet())

    val uiState: StateFlow<HomeUiState> = combine(
        sessionManager.isPrivateUnlocked,
        _selectedNotebookId,
        _selectedNoteIds,
        preferencesManager.noteLayout
    ) { isPrivateUnlocked, selectedNbId, selectedIds, layout ->
        Tuple4(isPrivateUnlocked, selectedNbId, selectedIds, layout)
    }.flatMapLatest { (isPrivateUnlocked, selectedNbId, selectedIds, layout) ->
        val scope = if (isPrivateUnlocked) "PRIVATE" else "NORMAL"
        val notesFlow = if (isPrivateUnlocked) {
            if (selectedNbId != null) privateNoteRepository.getPrivateNotesByNotebook(selectedNbId)
            else privateNoteRepository.getPrivateNotes()
        } else {
            if (selectedNbId != null) normalNoteRepository.getNormalNotesByNotebook(selectedNbId)
            else normalNoteRepository.getNormalNotes()
        }

        val notebooksFlow = notebookRepository.getNotebooks(scope)

        combine(notesFlow, notebooksFlow, _searchQuery) { notesList, notebooksList, query ->
            HomeUiState(
                notes = notesList,
                favoriteNotes = notesList.filter { it.isFavorite },
                notebooks = notebooksList,
                selectedNotebookId = selectedNbId,
                searchQuery = query,
                isPrivateUnlocked = isPrivateUnlocked,
                selectedNoteIds = selectedIds,
                noteLayout = layout
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    private data class Tuple4(
        val isPrivateUnlocked: Boolean,
        val selectedNbId: String?,
        val selectedIds: Set<String>,
        val layout: NoteLayoutOption
    )

    init {
        viewModelScope.launch {
            notebookRepository.ensureDefaultNotebooksExist()
        }
    }

    fun selectNotebook(notebookId: String?) {
        _selectedNotebookId.value = if (_selectedNotebookId.value == notebookId) null else notebookId
    }

    fun createNotebook(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val scope = if (sessionManager.isPrivateUnlocked.value) "PRIVATE" else "NORMAL"
            val newNotebook = Notebook(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                securityScope = scope
            )
            notebookRepository.createNotebook(newNotebook)
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun performSearch(query: String, onResult: (SearchResult) -> Unit) {
        viewModelScope.launch {
            val result = searchNotesUseCase(query)
            onResult(result)
        }
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isFavorite = !note.isFavorite)
            if (note.isPrivate) {
                privateNoteRepository.saveNote(updated)
            } else {
                normalNoteRepository.saveNote(updated)
            }
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isPinned = !note.isPinned)
            if (note.isPrivate) {
                privateNoteRepository.saveNote(updated)
            } else {
                normalNoteRepository.saveNote(updated)
            }
        }
    }

    fun setNoteReminder(note: Note, reminderTimeMillis: Long?) {
        viewModelScope.launch {
            val updated = note.copy(reminderTimeMillis = reminderTimeMillis)
            if (note.isPrivate) {
                privateNoteRepository.saveNote(updated)
            } else {
                normalNoteRepository.saveNote(updated)
            }
        }
    }

    // Selection & Batch Action Methods
    fun toggleNoteSelection(noteId: String) {
        val current = _selectedNoteIds.value
        _selectedNoteIds.value = if (current.contains(noteId)) current - noteId else current + noteId
    }

    fun clearSelection() {
        _selectedNoteIds.value = emptySet()
    }

    fun batchFavoriteSelectedNotes() {
        viewModelScope.launch {
            val ids = _selectedNoteIds.value
            val currentNotes = uiState.value.notes.filter { ids.contains(it.id) }
            val isPrivate = sessionManager.isPrivateUnlocked.value

            currentNotes.forEach { note ->
                val updated = note.copy(isFavorite = true)
                if (isPrivate) privateNoteRepository.saveNote(updated)
                else normalNoteRepository.saveNote(updated)
            }
            clearSelection()
        }
    }

    fun batchPinSelectedNotes() {
        viewModelScope.launch {
            val ids = _selectedNoteIds.value
            val currentNotes = uiState.value.notes.filter { ids.contains(it.id) }
            val isPrivate = sessionManager.isPrivateUnlocked.value

            val allPinned = currentNotes.all { it.isPinned }
            val targetPinState = !allPinned

            currentNotes.forEach { note ->
                val updated = note.copy(isPinned = targetPinState)
                if (isPrivate) privateNoteRepository.saveNote(updated)
                else normalNoteRepository.saveNote(updated)
            }
            clearSelection()
        }
    }

    fun batchMoveSelectedNotes(targetNotebookId: String) {
        viewModelScope.launch {
            val ids = _selectedNoteIds.value
            val currentNotes = uiState.value.notes.filter { ids.contains(it.id) }
            val isPrivate = sessionManager.isPrivateUnlocked.value

            currentNotes.forEach { note ->
                val updated = note.copy(notebookId = targetNotebookId)
                if (isPrivate) privateNoteRepository.saveNote(updated)
                else normalNoteRepository.saveNote(updated)
            }
            clearSelection()
        }
    }

    fun batchArchiveSelectedNotes() {
        viewModelScope.launch {
            val ids = _selectedNoteIds.value
            val currentNotes = uiState.value.notes.filter { ids.contains(it.id) }
            val isPrivate = sessionManager.isPrivateUnlocked.value
            val scope = if (isPrivate) "PRIVATE" else "NORMAL"

            var archiveNotebook = uiState.value.notebooks.find { it.name.equals("Archive Notes", ignoreCase = true) }
            if (archiveNotebook == null) {
                archiveNotebook = Notebook(
                    id = UUID.randomUUID().toString(),
                    name = "Archive Notes",
                    iconName = "archive",
                    colorHex = "#64748B",
                    securityScope = scope
                )
                notebookRepository.createNotebook(archiveNotebook)
            }

            currentNotes.forEach { note ->
                val updated = note.copy(notebookId = archiveNotebook.id)
                if (isPrivate) privateNoteRepository.saveNote(updated)
                else normalNoteRepository.saveNote(updated)
            }
            clearSelection()
        }
    }

    fun batchDeleteSelectedNotes() {
        viewModelScope.launch {
            val ids = _selectedNoteIds.value
            val isPrivate = sessionManager.isPrivateUnlocked.value

            ids.forEach { noteId ->
                if (isPrivate) privateNoteRepository.softDeleteNote(noteId)
                else normalNoteRepository.softDeleteNote(noteId)
            }
            clearSelection()
        }
    }

    fun unarchiveNote(note: Note) {
        viewModelScope.launch {
            val scope = if (note.isPrivate) "PRIVATE" else "NORMAL"
            val defaultNotebook = uiState.value.notebooks.find { it.isDefault && it.securityScope == scope }
                ?: uiState.value.notebooks.find { it.isDefault }
            if (defaultNotebook != null) {
                val updated = note.copy(notebookId = defaultNotebook.id)
                if (note.isPrivate) privateNoteRepository.saveNote(updated)
                else normalNoteRepository.saveNote(updated)
            }
        }
    }

    fun lockPrivateMode() {
        sessionManager.lockPrivateMode()
        clearSelection()
    }

    fun toggleNoteLayout() {
        viewModelScope.launch {
            val current = uiState.value.noteLayout
            val next = if (current == NoteLayoutOption.LIST) NoteLayoutOption.GRID else NoteLayoutOption.LIST
            preferencesManager.setNoteLayout(next)
        }
    }
}
