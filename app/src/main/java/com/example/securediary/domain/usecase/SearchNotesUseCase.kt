package com.example.securediary.domain.usecase

import com.example.securediary.domain.model.Note
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.domain.repository.NormalNoteRepository
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.domain.repository.SecurityRepository
import com.example.securediary.security.SecureSessionManager
import kotlinx.coroutines.flow.first
import javax.inject.Inject

sealed class SearchResult {
    data object UnlockedPrivateMode : SearchResult()
    data class NormalResults(val notes: List<Note>) : SearchResult()
    data class PrivateResults(val notes: List<Note>) : SearchResult()
}

class SearchNotesUseCase @Inject constructor(
    private val securityRepository: SecurityRepository,
    private val normalNoteRepository: NormalNoteRepository,
    private val privateNoteRepository: PrivateNoteRepository,
    private val notebookRepository: NotebookRepository,
    private val sessionManager: SecureSessionManager
) {

    suspend operator fun invoke(query: String): SearchResult {
        val trimmedQuery = query.trim()
        val archiveNormal = notebookRepository.getNotebooks("NORMAL").first()
            .find { it.name.equals("Archive Notes", ignoreCase = true) }
        val archivePrivate = notebookRepository.getNotebooks("PRIVATE").first()
            .find { it.name.equals("Archive Notes", ignoreCase = true) }

        if (trimmedQuery.isEmpty()) {
            return if (sessionManager.isPrivateUnlocked.value) {
                val allPrivate = privateNoteRepository.getPrivateNotes().first()
                    .filter { note -> note.notebookId != archivePrivate?.id }
                SearchResult.PrivateResults(allPrivate)
            } else {
                val allNormal = normalNoteRepository.getNormalNotes().first()
                    .filter { note -> note.notebookId != archiveNormal?.id }
                SearchResult.NormalResults(allNormal)
            }
        }

        // Check if query is the Secret Key!
        if (securityRepository.hasSecretKey() && securityRepository.verifySecretKey(trimmedQuery)) {
            sessionManager.unlockPrivateMode()
            return SearchResult.UnlockedPrivateMode
        }

        // If explicitly searching in unlocked private mode:
        if (sessionManager.isPrivateUnlocked.value) {
            val allPrivate = privateNoteRepository.getPrivateNotes().first()
            val filtered = allPrivate.filter { note ->
                note.notebookId != archivePrivate?.id &&
                (note.title.contains(trimmedQuery, ignoreCase = true) ||
                 note.content.contains(trimmedQuery, ignoreCase = true))
            }
            return SearchResult.PrivateResults(filtered)
        }

        // Otherwise: NORMAL SEARCH ONLY!
        // Private notes must NEVER appear in normal search results.
        val allNormal = normalNoteRepository.getNormalNotes().first()
        val filteredNormal = allNormal.filter { note ->
            note.notebookId != archiveNormal?.id &&
            (note.title.contains(trimmedQuery, ignoreCase = true) ||
             note.content.contains(trimmedQuery, ignoreCase = true))
        }
        return SearchResult.NormalResults(filteredNormal)
    }
}
