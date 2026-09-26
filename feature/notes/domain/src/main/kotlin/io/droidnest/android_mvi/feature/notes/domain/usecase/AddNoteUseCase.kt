package io.droidnest.android_mvi.feature.notes.domain.usecase

import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.time.TimeProvider
import io.droidnest.android_mvi.feature.notes.domain.error.NoteValidationError
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId
import io.droidnest.android_mvi.feature.notes.domain.repository.NotesRepository
import javax.inject.Inject

/** Validates and stores a note: the title is trimmed, must not be blank and is capped at [MAX_TITLE_LENGTH]. */
class AddNoteUseCase @Inject constructor(
    private val notesRepository: NotesRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(rawTitle: String): DomainResult<NoteId, NoteValidationError> {
        val title = rawTitle.trim()
        return when {
            title.isEmpty() -> DomainResult.Failure(NoteValidationError.BlankTitle)
            title.length > MAX_TITLE_LENGTH -> DomainResult.Failure(NoteValidationError.TitleTooLong(MAX_TITLE_LENGTH))
            else -> DomainResult.Success(notesRepository.addNote(title, timeProvider.nowMillis()))
        }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 80
    }
}
