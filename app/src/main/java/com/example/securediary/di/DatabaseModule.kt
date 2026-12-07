package com.example.securediary.di

import android.content.Context
import androidx.room.Room
import com.example.securediary.data.local.dao.NoteDao
import com.example.securediary.data.local.dao.NotebookDao
import com.example.securediary.data.local.dao.SecurityDao
import com.example.securediary.data.local.database.DiaryDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDiaryDatabase(@ApplicationContext context: Context): DiaryDatabase {
        return Room.databaseBuilder(
            context,
            DiaryDatabase::class.java,
            "secure_diary_db.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideNoteDao(database: DiaryDatabase): NoteDao = database.noteDao()

    @Provides
    fun provideNotebookDao(database: DiaryDatabase): NotebookDao = database.notebookDao()

    @Provides
    fun provideSecurityDao(database: DiaryDatabase): SecurityDao = database.securityDao()
}
