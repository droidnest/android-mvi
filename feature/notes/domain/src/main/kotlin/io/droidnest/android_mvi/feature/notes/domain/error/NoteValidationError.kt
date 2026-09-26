package io.droidnest.android_mvi.feature.notes.domain.error

sealed interface NoteValidationError {
    data object BlankTitle : NoteValidationError
    data class TitleTooLong(val maxLength: Int) : NoteValidationError
}
