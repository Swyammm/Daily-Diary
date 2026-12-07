package com.example.securediary.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.securediary.data.local.dao.NoteDao
import com.example.securediary.data.local.dao.NotebookDao
import com.example.securediary.data.local.dao.SecurityDao
import com.example.securediary.data.local.entities.NoteEntity
import com.example.securediary.data.local.entities.NotebookEntity
import com.example.securediary.data.local.entities.SecurityMetadataEntity

@Database(
    entities = [
        NoteEntity::class,
        NotebookEntity::class,
        SecurityMetadataEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class DiaryDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun notebookDao(): NotebookDao
    abstract fun securityDao(): SecurityDao
}
