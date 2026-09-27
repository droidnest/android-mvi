package io.droidnest.android_mvi.feature.history.presentation

import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.ImmutableList

sealed interface HistoryUiIntent {
    data class RemoveClicked(val productId: Int) : HistoryUiIntent
    data object ClearAllClicked : HistoryUiIntent
}

/** What happened, as input to [HistoryReducer]. The database is the only source of change. */
internal sealed interface HistoryMutation {
    data class ViewedProductsChanged(val viewedProducts: ImmutableList<ViewedProductUiModel>) : HistoryMutation
}
