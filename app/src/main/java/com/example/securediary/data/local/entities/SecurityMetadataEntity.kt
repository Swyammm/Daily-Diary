package com.example.securediary.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "security_metadata")
data class SecurityMetadataEntity(
    @PrimaryKey val key: String,
    val value: String
)
