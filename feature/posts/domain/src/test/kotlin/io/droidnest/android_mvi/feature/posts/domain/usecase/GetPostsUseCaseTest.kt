package io.droidnest.android_mvi.feature.posts.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.feature.posts.domain.aPost
import io.droidnest.android_mvi.feature.posts.domain.repository.FakePostsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetPostsUseCaseTest {

    private val postsRepository = FakePostsRepository()
    private lateinit var sut: GetPostsUseCase

    @Before
    fun setUp() {
        sut = GetPostsUseCase(postsRepository = postsRepository)
    }

    @Test
    fun `given posts in any order, when invoked, then returns them newest first`() = runTest {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1), aPost(id = 3), aPost(id = 2)))

        // When
        val result = sut()

        // Then
        assertThat(result).isEqualTo(DomainResult.Success(listOf(aPost(id = 3), aPost(id = 2), aPost(id = 1))))
    }

    @Test
    fun `given posts with blank titles, when invoked, then hides them`() = runTest {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1), aPost(id = 2, title = "  ")))

        // When
        val result = sut()

        // Then
        assertThat(result).isEqualTo(DomainResult.Success(listOf(aPost(id = 1))))
    }

    @Test
    fun `given repository fails, when invoked, then returns the same error`() = runTest {
        // Given
        postsRepository.result = DomainResult.Failure(DataError.Server(500))

        // When
        val result = sut()

        // Then
        assertThat(result).isEqualTo(DomainResult.Failure(DataError.Server(500)))
    }
}
