package io.droidnest.android_mvi.feature.notes.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class NotesUiState(
    val draftTitle: String = "",
    val draftError: UiText? = null,
    val notes: NotesListState = NotesListState.Loading,
) {
    val isAddEnabled: Boolean
        get() = draftTitle.isNotBlank()
}

@Immutable
sealed interface NotesListState {
    data object Loading : NotesListState
    data object Empty : NotesListState
    data class Content(val notes: ImmutableList<NoteUiModel>) : NotesListState
}

sealed interface NotesIntent {
    data class DraftTitleChanged(val title: String) : NotesIntent
    data object AddNoteClicked : NotesIntent
    data class DeleteNoteClicked(val id: Long) : NotesIntent
    data object BackClicked : NotesIntent
}

sealed interface NotesEffect {
    data object NavigateBack : NotesEffect
    data class ShowMessage(val message: UiText) : NotesEffect
}
