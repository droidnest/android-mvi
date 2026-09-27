package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel

/** Identical in every MVI flavor: the detail screen has no one-off messages. */
@Immutable
sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: ProductDetailUiModel) : ProductDetailUiState
    data class Error(val message: UiText, val canRetry: Boolean) : ProductDetailUiState
}
