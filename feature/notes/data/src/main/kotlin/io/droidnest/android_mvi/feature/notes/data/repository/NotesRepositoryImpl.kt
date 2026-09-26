package io.droidnest.android_mvi.feature.notes.data.repository

import io.droidnest.android_mvi.feature.notes.data.local.NoteDao
import io.droidnest.android_mvi.feature.notes.data.local.entity.NoteEntity
import io.droidnest.android_mvi.feature.notes.data.mapper.toDomain
import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import io.droidnest.android_mvi.feature.notes.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room is main-safe: suspend DAO calls and Flow queries run on Room's own executors. */
class NotesRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
) : NotesRepository {

    override fun observeNotes(): Flow<List<Note>> =
        noteDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addNote(title: String, createdAtMillis: Long): NoteId =
        NoteId(noteDao.insert(NoteEntity(title = title, createdAtMillis = createdAtMillis)))

    override suspend fun deleteNote(id: NoteId) {
        noteDao.deleteById(id.value)
    }
}
