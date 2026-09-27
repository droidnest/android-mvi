package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
    val userMessage: UiText? = null,
)

@Immutable
sealed interface ProductsContentState {
    data object Loading : ProductsContentState
    data object Empty : ProductsContentState
    data class Success(val products: ImmutableList<ProductUiModel>, val isRefreshing: Boolean) : ProductsContentState
    data class Error(val message: UiText) : ProductsContentState
}

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
    data object UserMessageShown : ProductsUiIntent
}
