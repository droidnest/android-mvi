package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel

@Immutable
sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: ProductDetailUiModel) : ProductDetailUiState
    data class Error(val message: UiText, val canRetry: Boolean) : ProductDetailUiState
}

sealed interface ProductDetailUiIntent {
    data object RetryClicked : ProductDetailUiIntent
}
