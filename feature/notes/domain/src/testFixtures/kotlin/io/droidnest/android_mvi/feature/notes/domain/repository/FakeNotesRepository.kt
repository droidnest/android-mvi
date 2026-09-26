package io.droidnest.android_mvi.feature.notes.domain.repository

import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory [NotesRepository] that behaves like the Room one: newest first, re-emits on change.
 * Pass `initialNotes = null` to simulate a query that has not emitted yet.
 */
class FakeNotesRepository(initialNotes: List<Note>? = emptyList()) : NotesRepository {

    private val notes = MutableStateFlow(initialNotes)
    private var nextId = (initialNotes?.maxOfOrNull { it.id.value } ?: 0L) + 1

    val storedNotes: List<Note>
        get() = notes.value.orEmpty()

    override fun observeNotes(): Flow<List<Note>> = notes
        .filterNotNull()
        .map { list -> list.sortedWith(compareByDescending<Note> { it.createdAtMillis }.thenByDescending { it.id.value }) }

    override suspend fun addNote(title: String, createdAtMillis: Long): NoteId {
        val id = NoteId(nextId++)
        notes.update { it.orEmpty() + Note(id = id, title = title, createdAtMillis = createdAtMillis) }
        return id
    }

    override suspend fun deleteNote(id: NoteId) {
        notes.update { list -> list.orEmpty().filterNot { it.id == id } }
    }
}
