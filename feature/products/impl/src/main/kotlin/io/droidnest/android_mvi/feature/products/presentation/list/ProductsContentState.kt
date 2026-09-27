package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.ImmutableList

/** What the list area shows. Shared by every MVI flavor; only how it is produced differs. */
@Immutable
sealed interface ProductsContentState {
    data object Loading : ProductsContentState
    data object Empty : ProductsContentState
    data class Success(val products: ImmutableList<ProductUiModel>, val isRefreshing: Boolean) : ProductsContentState
    data class Error(val message: UiText) : ProductsContentState
}
