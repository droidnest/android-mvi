package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText

/** No message field: one-off messages are [ProductsUiEffect]s, never state. */
@Immutable
data class ProductsUiState(
    val content: ProductsContentState = ProductsContentState.Loading,
)

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
}

/** One-off events for the screen, delivered once through a channel. */
sealed interface ProductsUiEffect {
    data class ShowMessage(val message: UiText) : ProductsUiEffect
}
