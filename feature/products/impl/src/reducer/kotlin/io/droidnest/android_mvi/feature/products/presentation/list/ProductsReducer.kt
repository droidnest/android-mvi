package io.droidnest.android_mvi.feature.products.presentation.list

/** Every state rule of the products screen, as one pure function: no coroutines, no I/O, no Android. */
internal object ProductsReducer {

    fun reduce(state: ProductsUiState, mutation: ProductsMutation): ProductsUiState = when (mutation) {
        ProductsMutation.LoadStarted -> state.copy(content = ProductsContentState.Loading)
        ProductsMutation.RefreshStarted -> when (val content = state.content) {
            is ProductsContentState.Success -> state.copy(content = content.copy(isRefreshing = true))
            else -> state.copy(content = ProductsContentState.Loading)
        }
        is ProductsMutation.ProductsLoaded -> state.copy(
            content = if (mutation.products.isEmpty()) {
                ProductsContentState.Empty
            } else {
                ProductsContentState.Success(mutation.products, isRefreshing = false)
            },
        )
        is ProductsMutation.LoadFailed -> when (val content = state.content) {
            // A failed refresh keeps the products on screen and reports the error as a message.
            is ProductsContentState.Success -> state.copy(
                content = content.copy(isRefreshing = false),
                userMessage = mutation.message,
            )
            else -> state.copy(content = ProductsContentState.Error(mutation.message))
        }
        ProductsMutation.MessageShown -> state.copy(userMessage = null)
    }
}
