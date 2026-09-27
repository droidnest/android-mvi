package io.droidnest.android_mvi.feature.history.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class ViewedProductUiModel(
    val productId: Int,
    val title: String,
    val thumbnailUrl: String,
    val price: String,
    val viewedAt: String,
)
