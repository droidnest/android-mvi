package io.droidnest.android_mvi.feature.notes.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel
import kotlinx.collections.immutable.ImmutableList

/**
 * Google UDF: everything the screen renders except the text field, whose value lives in
 * `NotesViewModel.draftTitle` as synchronous Compose state.
 */
@Immutable
data class NotesUiState(
    val notes: NotesListState = NotesListState.Loading,
    val draftError: UiText? = null,
    val userMessage: UiText? = null,
)

@Immutable
sealed interface NotesListState {
    data object Loading : NotesListState
    data object Empty : NotesListState
    data class Success(val notes: ImmutableList<NoteUiModel>) : NotesListState
}
