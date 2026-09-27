package io.droidnest.android_mvi.feature.products.presentation.model

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class ProductDetailUiModel(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val price: String,
    val discount: UiText?,
    val rating: String,
    val stock: UiText,
    val isInStock: Boolean,
    val imageUrls: ImmutableList<String>,
)
