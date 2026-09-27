package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Immutable
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.ImmutableList

/** Identical in every MVI flavor: the history screen has no one-off messages. */
@Immutable
sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Empty : HistoryUiState
    data class Success(val viewedProducts: ImmutableList<ViewedProductUiModel>) : HistoryUiState
}
