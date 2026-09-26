package io.droidnest.android_mvi.feature.notes.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.notes.data.aNoteEntity
import io.droidnest.android_mvi.feature.notes.data.local.FakeNoteDao
import io.droidnest.android_mvi.feature.notes.domain.aNote
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class NotesRepositoryImplTest {

    private val noteDao = FakeNoteDao()
    private lateinit var sut: NotesRepositoryImpl

    @Before
    fun setUp() {
        sut = NotesRepositoryImpl(noteDao = noteDao)
    }

    @Test
    fun `when adding a note, then inserts an entity and returns its id`() = runTest {
        val id = sut.addNote(title = "Buy milk", createdAtMillis = 7L)

        assertThat(id).isEqualTo(NoteId(1))
        assertThat(noteDao.storedEntities).containsExactly(aNoteEntity(id = 1, title = "Buy milk", createdAtMillis = 7L))
    }

    @Test
    fun `given stored notes, when observing, then emits them as domain notes newest first`() = runTest {
        // Given
        sut.addNote(title = "old", createdAtMillis = 1L)
        sut.addNote(title = "new", createdAtMillis = 2L)

        sut.observeNotes().test {
            // Then
            assertThat(awaitItem()).containsExactly(
                aNote(id = 2, title = "new", createdAtMillis = 2L),
                aNote(id = 1, title = "old", createdAtMillis = 1L),
            ).inOrder()
        }
    }

    @Test
    fun `given observed notes, when one is deleted, then emits the list without it`() = runTest {
        // Given
        val id = sut.addNote(title = "to delete", createdAtMillis = 1L)

        sut.observeNotes().test {
            assertThat(awaitItem()).hasSize(1)

            // When
            sut.deleteNote(id)

            // Then
            assertThat(awaitItem()).isEmpty()
        }
    }
}
