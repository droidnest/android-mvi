package io.droidnest.android_mvi.feature.notes.presentation

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.time.FakeTimeProvider
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.notes.domain.aNote
import io.droidnest.android_mvi.feature.notes.domain.repository.FakeNotesRepository
import io.droidnest.android_mvi.feature.notes.domain.usecase.AddNoteUseCase
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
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

    /** `uiState` is `stateIn(WhileSubscribed)`: it only reflects upstream flows while collected, like on screen. */
    private fun TestScope.subscribe(sut: NotesViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { sut.uiState.collect {} }
    }

    @Test
    fun `given database has not emitted yet, when observed, then notes are Loading`() = runTest {
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = null))

        subscribe(sut)

        assertThat(sut.uiState.value.notes).isEqualTo(NotesListState.Loading)
    }

    @Test
    fun `given no notes, when observed, then notes are Empty`() = runTest {
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = emptyList()))

        subscribe(sut)

        assertThat(sut.uiState.value.notes).isEqualTo(NotesListState.Empty)
    }

    @Test
    fun `given stored notes, when observed, then shows them newest first as ui models`() = runTest {
        // Given
        val notesRepository = FakeNotesRepository(initialNotes = listOf(aNote(id = 1, createdAtMillis = 10L), aNote(id = 2, createdAtMillis = 20L)))
        val sut = createSut(notesRepository = notesRepository)

        // When
        subscribe(sut)

        // Then
        val expected = NotesListState.Success(
            persistentListOf(
                NoteUiModel(id = 2, title = "note 2", createdAt = "at 20"),
                NoteUiModel(id = 1, title = "note 1", createdAt = "at 10"),
            ),
        )
        assertThat(sut.uiState.value.notes).isEqualTo(expected)
    }

    @Test
    fun `when onDraftTitleChange, then updates the draft title`() {
        val sut = createSut()

        sut.onDraftTitleChange("Buy milk")

        assertThat(sut.draftTitle).isEqualTo("Buy milk")
    }

    @Test
    fun `given draft typed, when ViewModel is recreated after process death, then draft is restored`() {
        // Given
        val savedStateHandle = SavedStateHandle()
        createSut(savedStateHandle = savedStateHandle).onDraftTitleChange("unsaved")

        // When
        val recreated = createSut(savedStateHandle = savedStateHandle)

        // Then
        assertThat(recreated.draftTitle).isEqualTo("unsaved")
    }

    @Test
    fun `given blank draft, when addNote, then shows blank error and stores nothing`() = runTest {
        // Given
        val notesRepository = FakeNotesRepository()
        val sut = createSut(notesRepository = notesRepository)
        subscribe(sut)
        sut.onDraftTitleChange("   ")

        // When
        sut.addNote()

        // Then
        assertThat(sut.uiState.value.draftError).isEqualTo(UiText(R.string.notes_error_title_blank))
        assertThat(notesRepository.storedNotes).isEmpty()
    }

    @Test
    fun `given draft error, when onDraftTitleChange, then clears the error`() = runTest {
        // Given
        val sut = createSut()
        subscribe(sut)
        sut.addNote()

        // When
        sut.onDraftTitleChange("B")

        // Then
        assertThat(sut.uiState.value.draftError).isNull()
    }

    @Test
    fun `given valid draft, when addNote, then saves note, clears draft and sets confirmation message`() = runTest {
        // Given
        val sut = createSut()
        subscribe(sut)
        sut.onDraftTitleChange("Buy milk")

        // When
        sut.addNote()

        // Then
        assertThat(sut.draftTitle).isEmpty()
        assertThat(sut.uiState.value).isEqualTo(
            NotesUiState(
                notes = NotesListState.Success(persistentListOf(NoteUiModel(id = 1, title = "Buy milk", createdAt = "at 3000"))),
                draftError = null,
                userMessage = UiText(R.string.notes_message_added),
            ),
        )
    }

    @Test
    fun `given a note, when deleteNote, then removes it and sets confirmation message`() = runTest {
        // Given
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = listOf(aNote(id = 1))))
        subscribe(sut)

        // When
        sut.deleteNote(id = 1)

        // Then
        assertThat(sut.uiState.value).isEqualTo(
            NotesUiState(notes = NotesListState.Empty, userMessage = UiText(R.string.notes_message_deleted)),
        )
    }

    @Test
    fun `given a user message, when userMessageShown, then clears it`() = runTest {
        // Given
        val sut = createSut(notesRepository = FakeNotesRepository(initialNotes = listOf(aNote(id = 1))))
        subscribe(sut)
        sut.deleteNote(id = 1)

        // When
        sut.userMessageShown()

        // Then
        assertThat(sut.uiState.value.userMessage).isNull()
    }
}
