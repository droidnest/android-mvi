package io.droidnest.android_mvi.feature.posts.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.posts.presentation.model.PostUiModel
import kotlinx.collections.immutable.ImmutableList

/**
 * Google UDF: one immutable state per screen. Transient messages are part of the state
 * ([userMessage]) and are cleared by the UI through `PostsViewModel.userMessageShown()`.
 */
@Immutable
data class PostsUiState(
    val feed: PostsFeedState = PostsFeedState.Loading,
    val userMessage: UiText? = null,
)

@Immutable
sealed interface PostsFeedState {
    data object Loading : PostsFeedState
    data object Empty : PostsFeedState
    data class Success(val posts: ImmutableList<PostUiModel>, val isRefreshing: Boolean) : PostsFeedState
    data class Error(val message: UiText) : PostsFeedState
}
