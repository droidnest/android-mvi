package io.droidnest.android_mvi.feature.notes.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.notes.domain.error.NoteValidationError
import io.droidnest.android_mvi.feature.notes.presentation.R
import org.junit.Test

class NoteValidationErrorUiTextMapperTest {

    @Test
    fun `given BlankTitle, when mapped, then uses blank message`() {
        assertThat(NoteValidationError.BlankTitle.toUiText()).isEqualTo(UiText(R.string.notes_error_title_blank))
    }

    @Test
    fun `given TitleTooLong, when mapped, then uses too long message with the limit`() {
        assertThat(NoteValidationError.TitleTooLong(80).toUiText())
            .isEqualTo(UiText(R.string.notes_error_title_too_long, listOf(80)))
    }
}
