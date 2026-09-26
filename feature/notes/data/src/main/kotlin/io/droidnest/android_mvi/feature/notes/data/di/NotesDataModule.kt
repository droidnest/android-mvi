package io.droidnest.android_mvi.feature.notes.data.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.droidnest.android_mvi.feature.notes.data.local.NoteDao
import io.droidnest.android_mvi.feature.notes.data.local.NotesDatabase
import io.droidnest.android_mvi.feature.notes.data.repository.NotesRepositoryImpl
import io.droidnest.android_mvi.feature.notes.domain.repository.NotesRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotesDataModule {

    @Binds
    abstract fun bindNotesRepository(impl: NotesRepositoryImpl): NotesRepository

    companion object {
        @Provides
        @Singleton
        fun provideNotesDatabase(@ApplicationContext context: Context): NotesDatabase =
            Room.databaseBuilder(context, NotesDatabase::class.java, NotesDatabase.NAME).build()

        @Provides
        fun provideNoteDao(notesDatabase: NotesDatabase): NoteDao = notesDatabase.noteDao()
    }
}
