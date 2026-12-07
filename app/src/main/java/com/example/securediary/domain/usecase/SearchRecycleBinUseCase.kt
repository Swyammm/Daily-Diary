package com.example.securediary.domain.usecase

import com.example.securediary.domain.model.Note
import com.example.securediary.domain.repository.RecycleBinRepository
import com.example.securediary.domain.repository.SecurityRepository
import com.example.securediary.security.SecureSessionManager
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SearchRecycleBinUseCase @Inject constructor(
    private val securityRepository: SecurityRepository,
    private val recycleBinRepository: RecycleBinRepository,
    private val sessionManager: SecureSessionManager
) {

    suspend operator fun invoke(query: String): List<Note> {
        val trimmedQuery = query.trim()

        // Check if query is Secret Key in Recycle Bin
        if (trimmedQuery.isNotEmpty() && securityRepository.hasSecretKey() && securityRepository.verifySecretKey(trimmedQuery)) {
            sessionManager.unlockPrivateMode()
            return recycleBinRepository.getDeletedPrivateNotes().first()
        }

        val notesToSearch = if (sessionManager.isPrivateUnlocked.value) {
            recycleBinRepository.getDeletedPrivateNotes().first() + recycleBinRepository.getDeletedNormalNotes().first()
        } else {
            recycleBinRepository.getDeletedNormalNotes().first()
        }

        if (trimmedQuery.isEmpty()) return notesToSearch

        return notesToSearch.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                    it.content.contains(trimmedQuery, ignoreCase = true)
        }
    }
}
