package io.droidnest.android_mvi.feature.posts.presentation.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.posts.domain.aPost
import io.droidnest.android_mvi.feature.posts.presentation.model.PostUiModel
import org.junit.Test

class PostUiModelMapperTest {

    @Test
    fun `given post, when mapped, then capitalizes the title`() {
        val uiModel = aPost(id = 4, title = "hello mvi", body = "short").toUiModel()

        assertThat(uiModel).isEqualTo(PostUiModel(id = 4, title = "Hello mvi", bodyPreview = "short"))
    }

    @Test
    fun `given multi-line body, when mapped, then preview is a single line`() {
        val uiModel = aPost(body = "line one\nline two").toUiModel()

        assertThat(uiModel.bodyPreview).isEqualTo("line one line two")
    }

    @Test
    fun `given body longer than 120 chars, when mapped, then preview is truncated with an ellipsis`() {
        val uiModel = aPost(body = "a".repeat(200)).toUiModel()

        assertThat(uiModel.bodyPreview).isEqualTo("a".repeat(120) + "…")
    }

    @Test
    fun `given body of exactly 120 chars, when mapped, then preview is not truncated`() {
        val uiModel = aPost(body = "a".repeat(120)).toUiModel()

        assertThat(uiModel.bodyPreview).isEqualTo("a".repeat(120))
    }
}
