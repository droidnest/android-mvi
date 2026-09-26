package io.droidnest.android_mvi.feature.notes.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.time.FakeTimeProvider
import io.droidnest.android_mvi.feature.notes.domain.aNote
import io.droidnest.android_mvi.feature.notes.domain.error.NoteValidationError
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import io.droidnest.android_mvi.feature.notes.domain.repository.FakeNotesRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AddNoteUseCaseTest {

    private val notesRepository = FakeNotesRepository()
    private val timeProvider = FakeTimeProvider(nowMillis = 5_000L)
    private lateinit var sut: AddNoteUseCase

    @Before
    fun setUp() {
        sut = AddNoteUseCase(notesRepository = notesRepository, timeProvider = timeProvider)
    }

    @Test
    fun `given valid title, when invoked, then stores the trimmed note with the current time`() = runTest {
        val result = sut("  Buy milk  ")

        assertThat(result).isEqualTo(DomainResult.Success(NoteId(1)))
        assertThat(notesRepository.storedNotes).containsExactly(aNote(id = 1, title = "Buy milk", createdAtMillis = 5_000L))
    }

    @Test
    fun `given empty title, when invoked, then fails with BlankTitle and stores nothing`() = runTest {
        val result = sut("")

        assertThat(result).isEqualTo(DomainResult.Failure(NoteValidationError.BlankTitle))
        assertThat(notesRepository.storedNotes).isEmpty()
    }

    @Test
    fun `given whitespace-only title, when invoked, then fails with BlankTitle`() = runTest {
        val result = sut(" \n\t ")

        assertThat(result).isEqualTo(DomainResult.Failure(NoteValidationError.BlankTitle))
    }

    @Test
    fun `given title longer than the limit, when invoked, then fails with TitleTooLong and stores nothing`() = runTest {
        val result = sut("a".repeat(AddNoteUseCase.MAX_TITLE_LENGTH + 1))

        assertThat(result).isEqualTo(DomainResult.Failure(NoteValidationError.TitleTooLong(AddNoteUseCase.MAX_TITLE_LENGTH)))
        assertThat(notesRepository.storedNotes).isEmpty()
    }

    @Test
    fun `given title exactly at the limit, when invoked, then stores it`() = runTest {
        val result = sut("a".repeat(AddNoteUseCase.MAX_TITLE_LENGTH))

        assertThat(result).isInstanceOf(DomainResult.Success::class.java)
    }
}
