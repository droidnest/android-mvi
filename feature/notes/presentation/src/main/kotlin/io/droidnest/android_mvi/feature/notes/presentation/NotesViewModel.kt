package io.droidnest.android_mvi.feature.notes.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.mvi.MviViewModel
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import io.droidnest.android_mvi.feature.notes.domain.repository.NotesRepository
import io.droidnest.android_mvi.feature.notes.domain.usecase.AddNoteUseCase
import io.droidnest.android_mvi.feature.notes.presentation.R
import io.droidnest.android_mvi.feature.notes.presentation.mapper.toUiModel
import io.droidnest.android_mvi.feature.notes.presentation.mapper.toUiText
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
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
) : MviViewModel<NotesUiState, NotesIntent, NotesEffect>(
    NotesUiState(draftTitle = savedStateHandle[KEY_DRAFT_TITLE] ?: ""),
) {

    init {
        notesRepository.observeNotes()
            .onEach(::onNotesChanged)
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: NotesIntent) {
        when (intent) {
            is NotesIntent.DraftTitleChanged -> updateDraft(intent.title)
            NotesIntent.AddNoteClicked -> addNote()
            is NotesIntent.DeleteNoteClicked -> deleteNote(NoteId(intent.id))
            NotesIntent.BackClicked -> sendEffect(NotesEffect.NavigateBack)
        }
    }

    private fun onNotesChanged(notes: List<Note>) {
        val listState = if (notes.isEmpty()) {
            NotesListState.Empty
        } else {
            NotesListState.Content(notes.map { it.toUiModel(dateTimeTextFormatter) }.toImmutableList())
        }
        setState { copy(notes = listState) }
    }

    private fun updateDraft(title: String) {
        savedStateHandle[KEY_DRAFT_TITLE] = title
        setState { copy(draftTitle = title, draftError = null) }
    }

    private fun addNote() {
        viewModelScope.launch {
            when (val result = addNoteUseCase(currentState.draftTitle)) {
                is DomainResult.Success -> {
                    updateDraft("")
                    sendEffect(NotesEffect.ShowMessage(UiText(R.string.notes_message_added)))
                }
                is DomainResult.Failure -> setState { copy(draftError = result.error.toUiText()) }
            }
        }
    }

    private fun deleteNote(id: NoteId) {
        viewModelScope.launch {
            notesRepository.deleteNote(id)
            sendEffect(NotesEffect.ShowMessage(UiText(R.string.notes_message_deleted)))
        }
    }

    private companion object {
        const val KEY_DRAFT_TITLE = "draft_title"
    }
}
