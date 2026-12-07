package com.example.securediary.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val notebookId: String,
    val encryptedTitle: String,
    val encryptedContent: String,
    val noteTheme: String,
    val isFavorite: Boolean,
    @ColumnInfo(defaultValue = "0") val isPinned: Boolean = false,
    val reminderTimeMillis: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "0") val timeSpentSeconds: Long = 0L,
    val deletedAt: Long?,
    val securityScope: String
)
