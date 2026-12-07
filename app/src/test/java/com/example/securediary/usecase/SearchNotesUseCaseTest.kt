package com.example.securediary.usecase

import com.example.securediary.domain.model.Note
import com.example.securediary.domain.model.Notebook
import com.example.securediary.domain.repository.DeleteNotebookAction
import com.example.securediary.domain.repository.NotebookRepository
import com.example.securediary.domain.repository.NormalNoteRepository
import com.example.securediary.domain.repository.PrivateNoteRepository
import com.example.securediary.domain.repository.SecurityRepository
import com.example.securediary.domain.usecase.SearchNotesUseCase
import com.example.securediary.domain.usecase.SearchResult
import com.example.securediary.security.SecureSessionManager
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SearchNotesUseCaseTest {

    private lateinit var searchNotesUseCase: SearchNotesUseCase
    private lateinit var sessionManager: SecureSessionManager

    private val secretKey = "MyVaultSecretKey"

    private val normalNotes = listOf(
        Note("1", "nb1", "Buy Groceries", "Apples, Milk, Bread", securityScope = "NORMAL"),
        Note("2", "nb1", "Work Todo", "Send email to client", securityScope = "NORMAL")
    )

    private val privateNotes = listOf(
        Note("3", "nb2", "Personal Secret", "My secret personal diary entry", securityScope = "PRIVATE")
    )

    @Before
    fun setUp() {
        sessionManager = SecureSessionManager()

        val mockSecurityRepository = object : SecurityRepository {
            override suspend fun hasSecretKey(): Boolean = true
            override suspend fun createSecretKey(passphrase: String): Boolean = true
            override suspend fun verifySecretKey(passphrase: String): Boolean = (passphrase == secretKey)
            override suspend fun changeSecretKey(oldPassphrase: String, newPassphrase: String): Boolean = true
        }

        val mockNormalRepo = object : NormalNoteRepository {
            override fun getNormalNotes() = flowOf(normalNotes)
            override fun getNormalNotesByNotebook(notebookId: String) = flowOf(normalNotes)
            override suspend fun getNoteById(id: String) = normalNotes.find { it.id == id }
            override suspend fun saveNote(note: Note) {}
            override suspend fun softDeleteNote(id: String) {}
        }

        val mockPrivateRepo = object : PrivateNoteRepository {
            override fun getPrivateNotes() = flowOf(privateNotes)
            override fun getPrivateNotesByNotebook(notebookId: String) = flowOf(privateNotes)
            override suspend fun getNoteById(id: String) = privateNotes.find { it.id == id }
            override suspend fun saveNote(note: Note) {}
            override suspend fun softDeleteNote(id: String) {}
        }

        val mockNotebookRepo = object : NotebookRepository {
            override fun getNotebooks(scope: String) = flowOf(emptyList<Notebook>())
            override suspend fun getNotebookById(id: String): Notebook? = null
            override suspend fun createNotebook(notebook: Notebook) {}
            override suspend fun updateNotebook(notebook: Notebook) {}
            override suspend fun deleteNotebook(id: String, action: DeleteNotebookAction) {}
            override suspend fun ensureDefaultNotebooksExist() {}
            override suspend fun getDefaultNotebook(scope: String): Notebook? = null
            override suspend fun setDefaultNotebook(id: String) {}
        }

        searchNotesUseCase = SearchNotesUseCase(
            securityRepository = mockSecurityRepository,
            normalNoteRepository = mockNormalRepo,
            privateNoteRepository = mockPrivateRepo,
            notebookRepository = mockNotebookRepo,
            sessionManager = sessionManager
        )
    }

    @Test
    fun `searching normal term returns normal matching notes and NEVER private notes`() = runBlocking {
        val result = searchNotesUseCase("Groceries")
        assertTrue(result is SearchResult.NormalResults)

        val normalResults = (result as SearchResult.NormalResults).notes
        assertEquals(1, normalResults.size)
        assertEquals("Buy Groceries", normalResults.first().title)
    }

    @Test
    fun `searching term present in private note while unauthenticated returns NO private notes`() = runBlocking {
        // "secret" is in privateNote "Personal Secret"
        val result = searchNotesUseCase("secret")
        assertTrue(result is SearchResult.NormalResults)

        val normalResults = (result as SearchResult.NormalResults).notes
        assertEquals(0, normalResults.size)
    }

    @Test
    fun `entering correct secret key unlocks private mode`() = runBlocking {
        val result = searchNotesUseCase(secretKey)
        assertTrue(result is SearchResult.UnlockedPrivateMode)
        assertTrue(sessionManager.isPrivateUnlocked.value)
    }

    @Test
    fun `entering wrong secret key treats query as normal search and returns no results without leaking`() = runBlocking {
        val result = searchNotesUseCase("WrongSecretKey123")
        assertTrue(result is SearchResult.NormalResults)

        val normalResults = (result as SearchResult.NormalResults).notes
        assertEquals(0, normalResults.size)
    }
}
