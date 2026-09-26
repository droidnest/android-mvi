package io.droidnest.android_mvi.feature.posts.presentation

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.mvi.MviViewModel
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.domain.usecase.GetPostsUseCase
import io.droidnest.android_mvi.feature.posts.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
) : MviViewModel<PostsUiState, PostsIntent, PostsEffect>(PostsUiState.Loading) {

    private var loadJob: Job? = null

    init {
        loadPosts()
    }

    override fun onIntent(intent: PostsIntent) {
        when (intent) {
            PostsIntent.RetryClicked -> retry()
            PostsIntent.RefreshPulled -> refresh()
            PostsIntent.OpenNotesClicked -> sendEffect(PostsEffect.NavigateToNotes)
        }
    }

    private fun retry() {
        setState { PostsUiState.Loading }
        loadPosts()
    }

    private fun refresh() {
        val state = currentState
        if (state !is PostsUiState.Content) return retry()
        setState { state.copy(isRefreshing = true) }
        loadPosts()
    }

    private fun loadPosts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = getPostsUseCase()) {
                is DomainResult.Success -> onPostsLoaded(result.data)
                is DomainResult.Failure -> onPostsFailed(result.error)
            }
        }
    }

    private fun onPostsLoaded(posts: List<Post>) {
        setState {
            if (posts.isEmpty()) {
                PostsUiState.Empty
            } else {
                PostsUiState.Content(posts.map { it.toUiModel() }.toImmutableList(), isRefreshing = false)
            }
        }
    }

    /** A failed refresh keeps the posts on screen and reports the error as a message. */
    private fun onPostsFailed(error: DataError) {
        val message = error.toUiText()
        val state = currentState
        if (state is PostsUiState.Content) {
            setState { state.copy(isRefreshing = false) }
            sendEffect(PostsEffect.ShowMessage(message))
        } else {
            setState { PostsUiState.Error(message) }
        }
    }
}
