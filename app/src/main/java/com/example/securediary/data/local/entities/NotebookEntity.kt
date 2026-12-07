package com.example.securediary.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notebooks")
data class NotebookEntity(
    @PrimaryKey val id: String,
    val encryptedName: String,
    val iconName: String,
    val colorHex: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isDefault: Boolean,
    val securityScope: String
)
