package io.droidnest.android_mvi.feature.notes.data.local

import io.droidnest.android_mvi.feature.notes.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeNoteDao : NoteDao {

    private val entities = MutableStateFlow<List<NoteEntity>>(emptyList())
    private var nextId = 1L

    val storedEntities: List<NoteEntity>
        get() = entities.value

    override fun observeAll(): Flow<List<NoteEntity>> = entities.map { list ->
        list.sortedWith(compareByDescending<NoteEntity> { it.createdAtMillis }.thenByDescending { it.id })
    }

    override suspend fun insert(note: NoteEntity): Long {
        val id = nextId++
        entities.update { it + note.copy(id = id) }
        return id
    }

    override suspend fun deleteById(id: Long) {
        entities.update { list -> list.filterNot { it.id == id } }
    }
}
