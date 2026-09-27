package io.droidnest.android_mvi.feature.products.presentation.detail

sealed interface ProductDetailUiIntent {
    data object RetryClicked : ProductDetailUiIntent
}
