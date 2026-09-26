package io.droidnest.android_mvi.feature.notes.domain.repository

import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    /** Emits the notes newest first, and again on every change. */
    fun observeNotes(): Flow<List<Note>>

    suspend fun addNote(title: String, createdAtMillis: Long): NoteId

    suspend fun deleteNote(id: NoteId)
}
