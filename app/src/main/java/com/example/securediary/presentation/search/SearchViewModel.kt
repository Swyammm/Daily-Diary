package com.example.securediary.presentation.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securediary.domain.model.Note
import com.example.securediary.domain.usecase.SearchNotesUseCase
import com.example.securediary.domain.usecase.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val notes: List<Note> = emptyList(),
    val isPrivateResults: Boolean = false,
    val unlockedPrivateMode: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchNotesUseCase: SearchNotesUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        val initialQuery = savedStateHandle.get<String>("query") ?: ""
        if (initialQuery.isNotBlank()) {
            performSearch(initialQuery)
        }
    }

    fun performSearch(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(query = query, isLoading = true)
            val result = searchNotesUseCase(query)
            when (result) {
                is SearchResult.UnlockedPrivateMode -> {
                    _uiState.value = _uiState.value.copy(
                        unlockedPrivateMode = true,
                        isLoading = false
                    )
                }
                is SearchResult.NormalResults -> {
                    _uiState.value = _uiState.value.copy(
                        notes = result.notes,
                        isPrivateResults = false,
                        isLoading = false
                    )
                }
                is SearchResult.PrivateResults -> {
                    _uiState.value = _uiState.value.copy(
                        notes = result.notes,
                        isPrivateResults = true,
                        isLoading = false
                    )
                }
            }
        }
    }
}
