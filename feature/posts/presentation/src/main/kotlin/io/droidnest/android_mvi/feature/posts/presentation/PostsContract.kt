package io.droidnest.android_mvi.feature.posts.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.posts.presentation.model.PostUiModel
import kotlinx.collections.immutable.ImmutableList

@Immutable
sealed interface PostsUiState {
    data object Loading : PostsUiState
    data object Empty : PostsUiState
    data class Content(val posts: ImmutableList<PostUiModel>, val isRefreshing: Boolean) : PostsUiState
    data class Error(val message: UiText) : PostsUiState
}

sealed interface PostsIntent {
    data object RetryClicked : PostsIntent
    data object RefreshPulled : PostsIntent
    data object OpenNotesClicked : PostsIntent
}

sealed interface PostsEffect {
    data object NavigateToNotes : PostsEffect
    data class ShowMessage(val message: UiText) : PostsEffect
}
