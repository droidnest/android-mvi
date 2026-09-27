package io.droidnest.android_mvi.feature.products.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class ProductUiModel(
    val id: Int,
    val title: String,
    val subtitle: String,
    val price: String,
    val rating: String,
    val thumbnailUrl: String,
)
