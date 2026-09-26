package io.droidnest.android_mvi.feature.notes.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.feature.notes.domain.aNote
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel
import org.junit.Test

class NoteUiModelMapperTest {

    private val dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" }

    @Test
    fun `given note, when mapped, then formats creation time with the formatter`() {
        val uiModel = aNote(id = 3, title = "title", createdAtMillis = 99L).toUiModel(dateTimeTextFormatter)

        assertThat(uiModel).isEqualTo(NoteUiModel(id = 3, title = "title", createdAt = "at 99"))
    }
}
