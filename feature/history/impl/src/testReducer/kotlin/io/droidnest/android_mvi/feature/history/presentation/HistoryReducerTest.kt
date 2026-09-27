package io.droidnest.android_mvi.feature.history.presentation

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test

class HistoryReducerTest {

    private val viewedProduct = ViewedProductUiModel(1, "Essence Mascara Lash Princess", "", "$9.99", "Sep 26, 2026, 3:40 PM")

    @Test
    fun `given Loading, when ViewedProductsChanged with products, then shows them`() {
        val result = HistoryReducer.reduce(HistoryUiState.Loading, HistoryMutation.ViewedProductsChanged(persistentListOf(viewedProduct)))

        assertThat(result).isEqualTo(HistoryUiState.Success(persistentListOf(viewedProduct)))
    }

    @Test
    fun `given products shown, when ViewedProductsChanged with none, then state is Empty`() {
        val shown = HistoryUiState.Success(persistentListOf(viewedProduct))

        val result = HistoryReducer.reduce(shown, HistoryMutation.ViewedProductsChanged(persistentListOf()))

        assertThat(result).isEqualTo(HistoryUiState.Empty)
    }
}
