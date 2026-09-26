package io.droidnest.android_mvi.feature.notes.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import io.droidnest.android_mvi.feature.notes.domain.repository.NotesRepository
import io.droidnest.android_mvi.feature.notes.domain.usecase.AddNoteUseCase
import io.droidnest.android_mvi.feature.notes.presentation.mapper.toUiModel
import io.droidnest.android_mvi.feature.notes.presentation.mapper.toUiText
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Reads and deletes go straight to [NotesRepository] (no pass-through use cases);
 * adding goes through [AddNoteUseCase] because it owns the validation rules.
 */
@HiltViewModel
class NotesViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val notesRepository: NotesRepository,
    private val addNoteUseCase: AddNoteUseCase,
    private val dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel() {

    /** Updated synchronously as Compose state so the TextField never lags behind typing. */
    var draftTitle by mutableStateOf(savedStateHandle[KEY_DRAFT_TITLE] ?: "")
        private set

    private val draftError = MutableStateFlow<UiText?>(null)
    private val userMessage = MutableStateFlow<UiText?>(null)

    val uiState: StateFlow<NotesUiState> = combine(
        notesRepository.observeNotes().map(::toListState),
        draftError,
        userMessage,
    ) { notes, draftError, userMessage ->
        NotesUiState(notes = notes, draftError = draftError, userMessage = userMessage)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = NotesUiState(),
    )

    fun onDraftTitleChange(title: String) {
        draftTitle = title
        savedStateHandle[KEY_DRAFT_TITLE] = title
        draftError.value = null
    }

    fun addNote() {
        viewModelScope.launch {
            when (val result = addNoteUseCase(draftTitle)) {
                is DomainResult.Success -> {
                    onDraftTitleChange("")
                    userMessage.value = UiText(R.string.notes_message_added)
                }
                is DomainResult.Failure -> draftError.value = result.error.toUiText()
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            notesRepository.deleteNote(NoteId(id))
            userMessage.value = UiText(R.string.notes_message_deleted)
        }
    }

    fun userMessageShown() {
        userMessage.value = null
    }

    private fun toListState(notes: List<Note>): NotesListState =
        if (notes.isEmpty()) {
            NotesListState.Empty
        } else {
            NotesListState.Success(notes.map { it.toUiModel(dateTimeTextFormatter) }.toImmutableList())
        }

    private companion object {
        const val KEY_DRAFT_TITLE = "draft_title"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
