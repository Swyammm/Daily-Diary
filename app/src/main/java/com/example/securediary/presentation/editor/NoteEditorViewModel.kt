package com.example.securediary.presentation.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.data.local.preferences.UserPreferencesManager
import com.example.securediary.domain.model.FontFamilyOption
import com.example.securediary.domain.model.FormattingStyle
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.model.NoteTheme
import com.example.securediary.domain.model.Notebook
import com.example.securediary.domain.repository.NormalNoteRepository
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class NoteEditorUiState(
    val noteId: String = "",
    val title: String = "",
    val content: String = "",
    val notebookId: String = "",
    val isPrivate: Boolean = false,
    val noteThemeId: String = NoteTheme.CLASSIC_PAPER.id,
    val isFavorite: Boolean = false,
    val formattingStyle: FormattingStyle = FormattingStyle(),
    val notebooks: List<Notebook> = emptyList(),
    val isSaving: Boolean = false,
    val isLoaded: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val timeSpentSeconds: Long = 0L,
    val fontFamilyOption: FontFamilyOption = FontFamilyOption.SYSTEM_DEFAULT,
    val fontSizeSp: Float = 18f
)

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    private val normalNoteRepository: NormalNoteRepository,
    private val privateNoteRepository: PrivateNoteRepository,
    private val notebookRepository: NotebookRepository,
    private val preferencesManager: UserPreferencesManager,
    private val sessionManager: SecureSessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteEditorUiState())
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    private var autoSaveJob: Job? = null
    private var initialTimeSpentSeconds: Long = 0L
    private var editorOpenTimestamp: Long = System.currentTimeMillis()
    private var targetCreationDateMillis: Long = System.currentTimeMillis()

    init {
        val noteId = savedStateHandle.get<String>("noteId")?.takeIf { it.isNotBlank() }
        val notebookIdParam = savedStateHandle.get<String>("notebookId")?.takeIf { it.isNotBlank() }
        val isPrivateParam = savedStateHandle.get<String>("isPrivate")?.toBooleanStrictOrNull() ?: false
        val targetDateParam = savedStateHandle.get<String>("targetDateMillis")?.toLongOrNull() ?: 0L

        // Observe Font Family preference changes continuously
        viewModelScope.launch {
            preferencesManager.fontFamily.collect { fontOption ->
                _uiState.value = _uiState.value.copy(fontFamilyOption = fontOption)
            }
        }

        viewModelScope.launch {
            val scope = if (isPrivateParam) "PRIVATE" else "NORMAL"
            val availableNotebooks = notebookRepository.getNotebooks(scope).first()
            val defaultNb = notebookRepository.getDefaultNotebook(scope)
            val configuredDefaultNoteTheme = preferencesManager.defaultNoteTheme.first()
            val userFontFamily = preferencesManager.fontFamily.first()

            val initialNotebookId = notebookIdParam ?: defaultNb?.id ?: availableNotebooks.firstOrNull()?.id ?: ""

            if (noteId != null) {
                val existingNote = if (isPrivateParam) {
                    privateNoteRepository.getNoteById(noteId)
                } else {
                    normalNoteRepository.getNoteById(noteId)
                }

                if (existingNote != null) {
                    initialTimeSpentSeconds = existingNote.timeSpentSeconds
                    editorOpenTimestamp = System.currentTimeMillis()
                    targetCreationDateMillis = existingNote.updatedAt

                    _uiState.value = _uiState.value.copy(
                        noteId = existingNote.id,
                        title = existingNote.title,
                        content = existingNote.content,
                        notebookId = existingNote.notebookId,
                        isPrivate = existingNote.isPrivate,
                        noteThemeId = existingNote.noteTheme,
                        isFavorite = existingNote.isFavorite,
                        notebooks = availableNotebooks,
                        isLoaded = true,
                        updatedAt = existingNote.updatedAt,
                        timeSpentSeconds = existingNote.timeSpentSeconds,
                        fontFamilyOption = userFontFamily
                    )
                    return@launch
                }
            }

            // Creating new note
            editorOpenTimestamp = System.currentTimeMillis()
            targetCreationDateMillis = if (targetDateParam > 0L) targetDateParam else System.currentTimeMillis()

            _uiState.value = _uiState.value.copy(
                noteId = UUID.randomUUID().toString(),
                title = "",
                content = "",
                notebookId = initialNotebookId,
                isPrivate = isPrivateParam,
                noteThemeId = configuredDefaultNoteTheme,
                notebooks = availableNotebooks,
                isLoaded = true,
                updatedAt = targetCreationDateMillis,
                timeSpentSeconds = 0L,
                fontFamilyOption = userFontFamily
            )
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.value = _uiState.value.copy(title = newTitle)
        triggerAutoSaveDebounced()
    }

    fun onContentChange(newContent: String) {
        _uiState.value = _uiState.value.copy(content = newContent)
        triggerAutoSaveDebounced()
    }

    fun onNotebookSelect(notebookId: String) {
        _uiState.value = _uiState.value.copy(notebookId = notebookId)
        saveNoteNow()
    }

    fun onThemeSelect(themeId: String) {
        _uiState.value = _uiState.value.copy(noteThemeId = themeId)
        saveNoteNow()
    }

    fun onFontFamilySelect(fontOption: FontFamilyOption) {
        _uiState.value = _uiState.value.copy(fontFamilyOption = fontOption)
        viewModelScope.launch {
            preferencesManager.setFontFamily(fontOption)
        }
    }

    fun onFontSizeIncrease() {
        val current = _uiState.value.fontSizeSp
        val newSize = (current + 2f).coerceAtMost(36f)
        _uiState.value = _uiState.value.copy(fontSizeSp = newSize)
    }

    fun onFontSizeDecrease() {
        val current = _uiState.value.fontSizeSp
        val newSize = (current - 2f).coerceAtLeast(12f)
        _uiState.value = _uiState.value.copy(fontSizeSp = newSize)
    }

    fun onFontSizeChange(size: Float) {
        _uiState.value = _uiState.value.copy(fontSizeSp = size.coerceIn(12f, 36f))
    }

    fun onFormattingStyleChange(newStyle: FormattingStyle) {
        _uiState.value = _uiState.value.copy(formattingStyle = newStyle)
    }

    fun toggleFavorite() {
        _uiState.value = _uiState.value.copy(isFavorite = !_uiState.value.isFavorite)
        saveNoteNow()
    }

    private fun triggerAutoSaveDebounced() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(600)
            saveNoteNow()
        }
    }

    fun saveNoteNow() {
        val state = _uiState.value
        if (!state.isLoaded) return
        if (state.title.isBlank() && state.content.isBlank()) return

        val now = System.currentTimeMillis()
        val elapsedSeconds = (now - editorOpenTimestamp) / 1000
        val currentTotalTimeSpent = initialTimeSpentSeconds + elapsedSeconds

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)

            val note = Note(
                id = state.noteId,
                notebookId = state.notebookId,
                title = state.title,
                content = state.content,
                noteTheme = state.noteThemeId,
                isFavorite = state.isFavorite,
                securityScope = if (state.isPrivate) "PRIVATE" else "NORMAL",
                createdAt = targetCreationDateMillis,
                updatedAt = targetCreationDateMillis,
                timeSpentSeconds = currentTotalTimeSpent
            )

            if (state.isPrivate) {
                privateNoteRepository.saveNote(note)
            } else {
                normalNoteRepository.saveNote(note)
            }

            _uiState.value = _uiState.value.copy(isSaving = false)
        }
    }

    fun deleteNote(onDeleted: () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            if (state.isPrivate) {
                privateNoteRepository.softDeleteNote(state.noteId)
            } else {
                normalNoteRepository.softDeleteNote(state.noteId)
            }
            onDeleted()
        }
    }
}
