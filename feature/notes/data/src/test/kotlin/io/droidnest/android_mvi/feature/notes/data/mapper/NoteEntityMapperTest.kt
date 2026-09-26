package io.droidnest.android_mvi.feature.notes.data.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.notes.data.aNoteEntity
import io.droidnest.android_mvi.feature.notes.domain.aNote
import org.junit.Test

class NoteEntityMapperTest {

    @Test
    fun `given entity, when mapped, then copies every field into the domain note`() {
        val entity = aNoteEntity(id = 9, title = "title", createdAtMillis = 42L)

        val note = entity.toDomain()

        assertThat(note).isEqualTo(aNote(id = 9, title = "title", createdAtMillis = 42L))
    }
}
