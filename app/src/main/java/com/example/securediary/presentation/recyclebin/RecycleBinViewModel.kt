package com.example.securediary.presentation.recyclebin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.repository.RecycleBinRepository
import com.example.securediary.domain.usecase.SearchRecycleBinUseCase
import com.example.securediary.security.SecureSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecycleBinUiState(
    val deletedNotes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val isPrivateUnlocked: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RecycleBinViewModel @Inject constructor(
    private val recycleBinRepository: RecycleBinRepository,
    private val searchRecycleBinUseCase: SearchRecycleBinUseCase,
    private val sessionManager: SecureSessionManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<RecycleBinUiState> = sessionManager.isPrivateUnlocked
        .flatMapLatest { isPrivateUnlocked ->
            val notesFlow = if (isPrivateUnlocked) {
                combine(
                    recycleBinRepository.getDeletedNormalNotes(),
                    recycleBinRepository.getDeletedPrivateNotes()
                ) { normal, private -> normal + private }
            } else {
                recycleBinRepository.getDeletedNormalNotes()
            }

            combine(notesFlow, _searchQuery) { list, query ->
                val filtered = if (query.isBlank()) list else {
                    list.filter {
                        it.title.contains(query, ignoreCase = true) ||
                                it.content.contains(query, ignoreCase = true)
                    }
                }
                RecycleBinUiState(
                    deletedNotes = filtered,
                    searchQuery = query,
                    isPrivateUnlocked = isPrivateUnlocked
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RecycleBinUiState()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            searchRecycleBinUseCase(query)
        }
    }

    fun restoreNote(noteId: String) {
        viewModelScope.launch {
            recycleBinRepository.restoreNote(noteId)
        }
    }

    fun deletePermanently(noteId: String) {
        viewModelScope.launch {
            recycleBinRepository.deletePermanently(noteId)
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            recycleBinRepository.emptyRecycleBin("NORMAL")
            if (sessionManager.isPrivateUnlocked.value) {
                recycleBinRepository.emptyRecycleBin("PRIVATE")
            }
        }
    }
}
