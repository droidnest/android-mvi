package io.droidnest.android_mvi.feature.notes.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.notes.data.local.NotesDatabase
import io.droidnest.android_mvi.feature.notes.data.local.entity.NoteEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NoteDaoTest {

    private lateinit var notesDatabase: NotesDatabase
    private lateinit var sut: NoteDao

    @Before
    fun setUp() {
        notesDatabase = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), NotesDatabase::class.java).build()
        sut = notesDatabase.noteDao()
    }

    @After
    fun tearDown() {
        notesDatabase.close()
    }

    @Test
    fun givenNotesInsertedOutOfOrder_whenObservingAll_thenEmitsNewestFirst() = runTest {
        // Given
        sut.insert(NoteEntity(title = "old", createdAtMillis = 1L))
        sut.insert(NoteEntity(title = "new", createdAtMillis = 2L))

        sut.observeAll().test {
            // Then
            assertThat(awaitItem().map { it.title }).containsExactly("new", "old").inOrder()
        }
    }

    @Test
    fun givenInsertedNote_whenDeletedById_thenEmitsEmptyList() = runTest {
        // Given
        val id = sut.insert(NoteEntity(title = "to delete", createdAtMillis = 1L))

        sut.observeAll().test {
            assertThat(awaitItem()).hasSize(1)

            // When
            sut.deleteById(id)

            // Then
            assertThat(awaitItem()).isEmpty()
        }
    }
}
