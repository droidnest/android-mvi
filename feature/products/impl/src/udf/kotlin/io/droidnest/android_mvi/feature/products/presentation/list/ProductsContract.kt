package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText

@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
    val userMessage: UiText? = null,
)

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
    data object UserMessageShown : ProductsUiIntent
}
