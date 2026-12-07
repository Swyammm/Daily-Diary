package com.example.securediary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.securediary.data.local.entities.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE securityScope = :scope AND deletedAt IS NULL ORDER BY isPinned DESC, updatedAt DESC")
    fun getNotesByScope(scope: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE securityScope = :scope AND notebookId = :notebookId AND deletedAt IS NULL ORDER BY isPinned DESC, updatedAt DESC")
    fun getNotesByNotebookAndScope(notebookId: String, scope: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE securityScope = :scope AND deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun getDeletedNotesByScope(scope: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: String): NoteEntity?

    @Query("SELECT * FROM notes WHERE securityScope = :scope AND deletedAt IS NULL")
    suspend fun getAllActiveNotesByScopeList(scope: String): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE securityScope = :scope AND deletedAt IS NOT NOT NULL")
    suspend fun getAllDeletedNotesByScopeList(scope: String): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deletePermanently(id: String)

    @Query("DELETE FROM notes WHERE securityScope = :scope AND deletedAt IS NOT NULL")
    suspend fun emptyRecycleBinByScope(scope: String)

    @Query("UPDATE notes SET notebookId = :newNotebookId WHERE notebookId = :oldNotebookId")
    suspend fun moveNotesToNotebook(oldNotebookId: String, newNotebookId: String)

    @Query("UPDATE notes SET deletedAt = :deletedAt WHERE notebookId = :notebookId AND deletedAt IS NULL")
    suspend fun softDeleteNotesByNotebook(notebookId: String, deletedAt: Long)
}
