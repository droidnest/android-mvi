package io.droidnest.android_mvi.feature.posts.presentation

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.posts.domain.aPost
import io.droidnest.android_mvi.feature.posts.domain.repository.FakePostsRepository
import io.droidnest.android_mvi.feature.posts.domain.usecase.GetPostsUseCase
import io.droidnest.android_mvi.feature.posts.presentation.model.PostUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class PostsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val postsRepository = FakePostsRepository()

    /** The ViewModel loads in `init`, so each test configures the fake before creating it. */
    private fun createSut() = PostsViewModel(
        getPostsUseCase = GetPostsUseCase(postsRepository = postsRepository),
    )

    @Test
    fun `given request in flight, when created, then feed is Loading`() {
        // Given
        postsRepository.gate = CompletableDeferred()

        // When
        val sut = createSut()

        // Then
        assertThat(sut.uiState.value).isEqualTo(PostsUiState(feed = PostsFeedState.Loading))
    }

    @Test
    fun `given posts, when created, then shows them newest first as ui models`() {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1, title = "first"), aPost(id = 2, title = "second")))

        // When
        val sut = createSut()

        // Then
        val expected = PostsFeedState.Success(
            posts = persistentListOf(
                PostUiModel(id = 2, title = "Second", bodyPreview = "body 2"),
                PostUiModel(id = 1, title = "First", bodyPreview = "body 1"),
            ),
            isRefreshing = false,
        )
        assertThat(sut.uiState.value).isEqualTo(PostsUiState(feed = expected))
    }

    @Test
    fun `given no posts, when created, then feed is Empty`() {
        // Given
        postsRepository.result = DomainResult.Success(emptyList())

        // When
        val sut = createSut()

        // Then
        assertThat(sut.uiState.value.feed).isEqualTo(PostsFeedState.Empty)
    }

    @Test
    fun `given network failure, when created, then feed is Error with network message`() {
        // Given
        postsRepository.result = DomainResult.Failure(DataError.Network)

        // When
        val sut = createSut()

        // Then
        assertThat(sut.uiState.value.feed).isEqualTo(PostsFeedState.Error(UiText(CoreR.string.common_error_network)))
    }

    @Test
    fun `given error feed, when retry, then goes Loading then Success`() = runTest {
        // Given
        postsRepository.result = DomainResult.Failure(DataError.Network)
        val sut = createSut()
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val gate = CompletableDeferred<Unit>().also { postsRepository.gate = it }

        sut.uiState.test {
            assertThat(awaitItem().feed).isInstanceOf(PostsFeedState.Error::class.java)

            // When
            sut.retry()

            // Then
            assertThat(awaitItem().feed).isEqualTo(PostsFeedState.Loading)
            gate.complete(Unit)
            assertThat(awaitItem().feed).isInstanceOf(PostsFeedState.Success::class.java)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given posts shown, when refresh, then shows refreshing indicator while loading`() {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val sut = createSut()
        postsRepository.gate = CompletableDeferred()

        // When
        sut.refresh()

        // Then
        val feed = sut.uiState.value.feed as PostsFeedState.Success
        assertThat(feed.isRefreshing).isTrue()
        assertThat(postsRepository.fetchCount).isEqualTo(2)
    }

    @Test
    fun `given posts shown, when refresh fails, then keeps posts and sets a user message`() {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val sut = createSut()
        val feedBeforeRefresh = sut.uiState.value.feed
        postsRepository.result = DomainResult.Failure(DataError.Server(500))

        // When
        sut.refresh()

        // Then
        assertThat(sut.uiState.value).isEqualTo(
            PostsUiState(
                feed = feedBeforeRefresh,
                userMessage = UiText(CoreR.string.common_error_server, listOf(500)),
            ),
        )
    }

    @Test
    fun `given a user message, when userMessageShown, then clears it`() {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val sut = createSut()
        postsRepository.result = DomainResult.Failure(DataError.Network)
        sut.refresh()

        // When
        sut.userMessageShown()

        // Then
        assertThat(sut.uiState.value.userMessage).isNull()
    }
}
