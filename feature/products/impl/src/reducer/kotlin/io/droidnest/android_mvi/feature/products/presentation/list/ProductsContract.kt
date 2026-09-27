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

/** What the user did on the screen. Navigation is not an intent: the UI navigates directly. */
sealed interface ProductsUiIntent {
    data object RetryClicked : ProductsUiIntent
    data object RefreshPulled : ProductsUiIntent
    data object UserMessageShown : ProductsUiIntent
}

/** What happened, as input to [ProductsReducer]. Intents say what the user did; mutations say how state changes. */
internal sealed interface ProductsMutation {
    data object LoadStarted : ProductsMutation
    data object RefreshStarted : ProductsMutation
    data class ProductsLoaded(val products: ImmutableList<ProductUiModel>) : ProductsMutation
    data class LoadFailed(val message: UiText) : ProductsMutation
    data object MessageShown : ProductsMutation
}
