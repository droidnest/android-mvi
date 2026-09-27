package io.droidnest.android_mvi.feature.history.presentation

sealed interface HistoryUiIntent {
    data class RemoveClicked(val productId: Int) : HistoryUiIntent
    data object ClearAllClicked : HistoryUiIntent
}
