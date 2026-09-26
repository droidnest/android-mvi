package io.droidnest.android_mvi.feature.posts.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class PostUiModel(
    val id: Int,
    val title: String,
    val bodyPreview: String,
)
