package io.droidnest.android_mvi.feature.posts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.posts.domain.model.Post
import io.droidnest.android_mvi.feature.posts.domain.usecase.GetPostsUseCase
import io.droidnest.android_mvi.feature.posts.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostsUiState())
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadPosts()
    }

    fun retry() {
        _uiState.update { it.copy(feed = PostsFeedState.Loading) }
        loadPosts()
    }

    fun refresh() {
        val feed = _uiState.value.feed
        if (feed !is PostsFeedState.Success) return retry()
        _uiState.update { it.copy(feed = feed.copy(isRefreshing = true)) }
        loadPosts()
    }

    fun userMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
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
        val feed = if (posts.isEmpty()) {
            PostsFeedState.Empty
        } else {
            PostsFeedState.Success(posts.map { it.toUiModel() }.toImmutableList(), isRefreshing = false)
        }
        _uiState.update { it.copy(feed = feed) }
    }

    /** A failed refresh keeps the posts on screen and reports the error as a message. */
    private fun onPostsFailed(error: DataError) {
        val message = error.toUiText()
        _uiState.update { state ->
            val feed = state.feed
            if (feed is PostsFeedState.Success) {
                state.copy(feed = feed.copy(isRefreshing = false), userMessage = message)
            } else {
                state.copy(feed = PostsFeedState.Error(message))
            }
        }
    }
}
