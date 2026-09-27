package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.ImmutableList

@Immutable
sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Empty : HistoryUiState
    data class Success(val viewedProducts: ImmutableList<ViewedProductUiModel>) : HistoryUiState
}

sealed interface HistoryUiIntent {
    data class RemoveClicked(val productId: Int) : HistoryUiIntent
    data object ClearAllClicked : HistoryUiIntent
}
