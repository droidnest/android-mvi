package io.droidnest.android_mvi.feature.notes.presentation.mapper

import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.notes.domain.error.NoteValidationError
import io.droidnest.android_mvi.feature.notes.presentation.R

fun NoteValidationError.toUiText(): UiText = when (this) {
    NoteValidationError.BlankTitle -> UiText(R.string.notes_error_title_blank)
    is NoteValidationError.TitleTooLong -> UiText(R.string.notes_error_title_too_long, listOf(maxLength))
}
