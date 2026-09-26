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
import io.droidnest.android_mvi.feature.posts.presentation.R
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
    fun `given request in flight, when created, then state is Loading`() {
        // Given
        postsRepository.gate = CompletableDeferred()

        // When
        val sut = createSut()

        // Then
        assertThat(sut.state.value).isEqualTo(PostsUiState.Loading)
    }

    @Test
    fun `given posts, when created, then shows them newest first as ui models`() {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1, title = "first"), aPost(id = 2, title = "second")))

        // When
        val sut = createSut()

        // Then
        val expected = PostsUiState.Content(
            posts = persistentListOf(
                PostUiModel(id = 2, title = "Second", bodyPreview = "body 2"),
                PostUiModel(id = 1, title = "First", bodyPreview = "body 1"),
            ),
            isRefreshing = false,
        )
        assertThat(sut.state.value).isEqualTo(expected)
    }

    @Test
    fun `given no posts, when created, then state is Empty`() {
        // Given
        postsRepository.result = DomainResult.Success(emptyList())

        // When
        val sut = createSut()

        // Then
        assertThat(sut.state.value).isEqualTo(PostsUiState.Empty)
    }

    @Test
    fun `given network failure, when created, then state is Error with network message`() {
        // Given
        postsRepository.result = DomainResult.Failure(DataError.Network)

        // When
        val sut = createSut()

        // Then
        assertThat(sut.state.value).isEqualTo(PostsUiState.Error(UiText(CoreR.string.common_error_network)))
    }

    @Test
    fun `given error state, when RetryClicked, then goes Loading then Content`() = runTest {
        // Given
        postsRepository.result = DomainResult.Failure(DataError.Network)
        val sut = createSut()
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val gate = CompletableDeferred<Unit>().also { postsRepository.gate = it }

        sut.state.test {
            assertThat(awaitItem()).isInstanceOf(PostsUiState.Error::class.java)

            // When
            sut.onIntent(PostsIntent.RetryClicked)

            // Then
            assertThat(awaitItem()).isEqualTo(PostsUiState.Loading)
            gate.complete(Unit)
            assertThat(awaitItem()).isInstanceOf(PostsUiState.Content::class.java)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given content, when RefreshPulled, then shows refreshing indicator while loading`() {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val sut = createSut()
        postsRepository.gate = CompletableDeferred()

        // When
        sut.onIntent(PostsIntent.RefreshPulled)

        // Then
        val state = sut.state.value as PostsUiState.Content
        assertThat(state.isRefreshing).isTrue()
        assertThat(postsRepository.fetchCount).isEqualTo(2)
    }

    @Test
    fun `given content, when refresh fails, then keeps posts and emits error message`() = runTest {
        // Given
        postsRepository.result = DomainResult.Success(listOf(aPost(id = 1)))
        val sut = createSut()
        val contentBeforeRefresh = sut.state.value
        postsRepository.result = DomainResult.Failure(DataError.Server(500))

        sut.effects.test {
            // When
            sut.onIntent(PostsIntent.RefreshPulled)

            // Then
            assertThat(awaitItem()).isEqualTo(PostsEffect.ShowMessage(UiText(CoreR.string.common_error_server, listOf(500))))
            assertThat(sut.state.value).isEqualTo(contentBeforeRefresh)
        }
    }

    @Test
    fun `when OpenNotesClicked, then emits NavigateToNotes`() = runTest {
        val sut = createSut()

        sut.effects.test {
            sut.onIntent(PostsIntent.OpenNotesClicked)

            assertThat(awaitItem()).isEqualTo(PostsEffect.NavigateToNotes)
        }
    }
}
