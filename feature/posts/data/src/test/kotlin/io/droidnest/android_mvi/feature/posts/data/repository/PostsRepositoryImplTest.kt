package io.droidnest.android_mvi.feature.posts.data.repository

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.posts.data.aPostDto
import io.droidnest.android_mvi.feature.posts.data.remote.FakePostsApiService
import io.droidnest.android_mvi.feature.posts.domain.aPost
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class PostsRepositoryImplTest {

    private val postsApiService = FakePostsApiService()

    private fun TestScope.createSut() = PostsRepositoryImpl(
        postsApiService = postsApiService,
        ioDispatcher = StandardTestDispatcher(testScheduler),
    )

    @Test
    fun `given api returns posts, when fetching, then returns them mapped to domain`() = runTest {
        // Given
        postsApiService.posts = listOf(aPostDto(id = 1), aPostDto(id = 2))

        // When
        val result = createSut().fetchPosts()

        // Then
        assertThat(result).isEqualTo(DomainResult.Success(listOf(aPost(id = 1), aPost(id = 2))))
    }

    @Test
    fun `given api is unreachable, when fetching, then returns network error`() = runTest {
        // Given
        postsApiService.error = IOException("offline")

        // When
        val result = createSut().fetchPosts()

        // Then
        assertThat(result).isEqualTo(DomainResult.Failure(DataError.Network))
    }
}
