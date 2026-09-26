package io.droidnest.android_mvi.feature.notes.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.time.FakeTimeProvider
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.notes.domain.aNote
import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.repository.FakeNotesRepository
import io.droidnest.android_mvi.feature.notes.domain.usecase.AddNoteUseCase
import io.droidnest.android_mvi.feature.notes.presentation.R
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class NotesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val timeProvider = FakeTimeProvider(nowMillis = 3_000L)
    private val dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" }

    private fun createSut(
        notesRepository: FakeNotesRepository = FakeNotesRepository(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ) = NotesViewModel(
        savedStateHandle = savedStateHandle,
        notesRepository = notesRepository,
        addNoteUseCase = AddNoteUseCase(notesRepository = notesRepository, timeProvider = timeProvider),
        dateTimeTextFormatter = dateTimeTextFormatter,
    )

    @Test
    fun `given database has not emitted yet, when created, then notes are Loading`() {
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = null))

        assertThat(sut.state.value.notes).isEqualTo(NotesListState.Loading)
    }

    @Test
    fun `given no notes, when created, then notes are Empty`() {
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = emptyList()))

        assertThat(sut.state.value.notes).isEqualTo(NotesListState.Empty)
    }

    @Test
    fun `given stored notes, when created, then shows them newest first as ui models`() {
        // Given
        val notes: List<Note> = listOf(aNote(id = 1, createdAtMillis = 10L), aNote(id = 2, createdAtMillis = 20L))

        // When
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = notes))

        // Then
        val expected = NotesListState.Content(
            persistentListOf(
                NoteUiModel(id = 2, title = "note 2", createdAt = "at 20"),
                NoteUiModel(id = 1, title = "note 1", createdAt = "at 10"),
            ),
        )
        assertThat(sut.state.value.notes).isEqualTo(expected)
    }

    @Test
    fun `when DraftTitleChanged, then updates draft and enables add`() {
        val sut = createSut()

        sut.onIntent(NotesIntent.DraftTitleChanged("Buy milk"))

        assertThat(sut.state.value.draftTitle).isEqualTo("Buy milk")
        assertThat(sut.state.value.isAddEnabled).isTrue()
    }

    @Test
    fun `given draft typed, when ViewModel is recreated after process death, then draft is restored`() {
        // Given
        val savedStateHandle = SavedStateHandle()
        createSut(savedStateHandle = savedStateHandle).onIntent(NotesIntent.DraftTitleChanged("unsaved"))

        // When
        val recreated = createSut(savedStateHandle = savedStateHandle)

        // Then
        assertThat(recreated.state.value.draftTitle).isEqualTo("unsaved")
    }

    @Test
    fun `given blank draft, when AddNoteClicked, then shows blank error and stores nothing`() {
        // Given
        val notesRepository = FakeNotesRepository()
        val sut = createSut(notesRepository = notesRepository)
        sut.onIntent(NotesIntent.DraftTitleChanged("   "))

        // When
        sut.onIntent(NotesIntent.AddNoteClicked)

        // Then
        assertThat(sut.state.value.draftError).isEqualTo(UiText(R.string.notes_error_title_blank))
        assertThat(notesRepository.storedNotes).isEmpty()
    }

    @Test
    fun `given draft error, when DraftTitleChanged, then clears the error`() {
        // Given
        val sut = createSut()
        sut.onIntent(NotesIntent.AddNoteClicked)

        // When
        sut.onIntent(NotesIntent.DraftTitleChanged("B"))

        // Then
        assertThat(sut.state.value.draftError).isNull()
    }

    @Test
    fun `given valid draft, when AddNoteClicked, then saves note, clears draft and confirms`() = runTest {
        // Given
        val sut = createSut()
        sut.onIntent(NotesIntent.DraftTitleChanged("Buy milk"))

        sut.effects.test {
            // When
            sut.onIntent(NotesIntent.AddNoteClicked)

            // Then
            assertThat(awaitItem()).isEqualTo(NotesEffect.ShowMessage(UiText(R.string.notes_message_added)))
            assertThat(sut.state.value).isEqualTo(
                NotesUiState(
                    draftTitle = "",
                    draftError = null,
                    notes = NotesListState.Content(persistentListOf(NoteUiModel(id = 1, title = "Buy milk", createdAt = "at 3000"))),
                ),
            )
        }
    }

    @Test
    fun `given a note, when DeleteNoteClicked, then removes it and confirms`() = runTest {
        // Given
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = listOf(aNote(id = 1))))

        sut.effects.test {
            // When
            sut.onIntent(NotesIntent.DeleteNoteClicked(id = 1))

            // Then
            assertThat(awaitItem()).isEqualTo(NotesEffect.ShowMessage(UiText(R.string.notes_message_deleted)))
            assertThat(sut.state.value.notes).isEqualTo(NotesListState.Empty)
        }
    }

    @Test
    fun `when BackClicked, then emits NavigateBack`() = runTest {
        val sut = createSut()

        sut.effects.test {
            sut.onIntent(NotesIntent.BackClicked)

            assertThat(awaitItem()).isEqualTo(NotesEffect.NavigateBack)
        }
    }
}
