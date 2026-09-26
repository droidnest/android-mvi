package io.droidnest.android_mvi.feature.posts.data.mapper

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.posts.data.aPostDto
import io.droidnest.android_mvi.feature.posts.domain.aPost
import org.junit.Test

class PostDtoMapperTest {

    @Test
    fun `given dto, when mapped, then copies every field into the domain post`() {
        val dto = aPostDto(id = 7, userId = 3, title = "hello", body = "world")

        val post = dto.toDomain()

        assertThat(post).isEqualTo(aPost(id = 7, authorId = 3, title = "hello", body = "world"))
    }

    @Test
    fun `given padded title and body, when mapped, then trims them`() {
        val dto = aPostDto(title = "  hello \n", body = "\n world  ")

        val post = dto.toDomain()

        assertThat(post.title).isEqualTo("hello")
        assertThat(post.body).isEqualTo("world")
    }
}
