package com.example.securediary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.securediary.data.local.entities.NotebookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {

    @Query("SELECT * FROM notebooks WHERE securityScope = :scope ORDER BY createdAt ASC")
    fun getNotebooksByScope(scope: String): Flow<List<NotebookEntity>>

    @Query("SELECT * FROM notebooks WHERE securityScope = :scope ORDER BY createdAt ASC")
    suspend fun getNotebooksByScopeList(scope: String): List<NotebookEntity>

    @Query("SELECT * FROM notebooks WHERE id = :id")
    suspend fun getNotebookById(id: String): NotebookEntity?

    @Query("SELECT * FROM notebooks WHERE securityScope = :scope AND isDefault = 1 LIMIT 1")
    suspend fun getDefaultNotebook(scope: String): NotebookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(notebook: NotebookEntity)

    @Query("DELETE FROM notebooks WHERE id = :id")
    suspend fun deleteNotebook(id: String)

    @Query("UPDATE notebooks SET isDefault = 0 WHERE securityScope = :scope")
    suspend fun clearDefaultNotebook(scope: String)
}
