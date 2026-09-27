package io.droidnest.android_mvi.feature.products.presentation.detail

/** Pure state transitions of the detail screen. */
internal object ProductDetailReducer {

    // Every mutation replaces the whole state, so the previous state is never read; the parameter
    // stays so all reducers share one shape.
    @Suppress("UNUSED_PARAMETER")
    fun reduce(state: ProductDetailUiState, mutation: ProductDetailMutation): ProductDetailUiState = when (mutation) {
        ProductDetailMutation.LoadStarted -> ProductDetailUiState.Loading
        is ProductDetailMutation.Loaded -> ProductDetailUiState.Success(mutation.product)
        is ProductDetailMutation.LoadFailed -> ProductDetailUiState.Error(mutation.message, mutation.canRetry)
    }
}
