package io.droidnest.android_mvi.feature.history.presentation

/** Pure state transitions of the history screen. */
internal object HistoryReducer {

    // The database emits the full list each time, so the previous state is never read; the
    // parameter stays so all reducers share one shape.
    @Suppress("UNUSED_PARAMETER")
    fun reduce(state: HistoryUiState, mutation: HistoryMutation): HistoryUiState = when (mutation) {
        is HistoryMutation.ViewedProductsChanged ->
            if (mutation.viewedProducts.isEmpty()) HistoryUiState.Empty else HistoryUiState.Success(mutation.viewedProducts)
    }
}
