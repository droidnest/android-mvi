package io.droidnest.android_mvi.feature.products.presentation.detail

import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel

sealed interface ProductDetailUiIntent {
    data object RetryClicked : ProductDetailUiIntent
}

/** What happened, as input to [ProductDetailReducer]. */
internal sealed interface ProductDetailMutation {
    data object LoadStarted : ProductDetailMutation
    data class Loaded(val product: ProductDetailUiModel) : ProductDetailMutation
    data class LoadFailed(val message: UiText, val canRetry: Boolean) : ProductDetailMutation
}
