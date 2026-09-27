package io.droidnest.android_mvi.feature.products.presentation.list

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

/** The reducer is a pure function: plain calls, no coroutines, no fakes. */
class ProductsReducerTest {

    private val products = persistentListOf(
        ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$1", rating = "4.6", thumbnailUrl = "a"),
    )
    private val shown = ProductsUiState(content = ProductsContentState.Success(products, isRefreshing = false))
    private val networkMessage = UiText(CoreR.string.common_error_network)
    private val serverMessage = UiText(CoreR.string.common_error_server, listOf(503))

    @Test
    fun `given an error, when LoadStarted, then content is Loading`() {
        val state = ProductsUiState(content = ProductsContentState.Error(networkMessage))

        val result = ProductsReducer.reduce(state, ProductsMutation.LoadStarted)

        assertThat(result).isEqualTo(ProductsUiState(content = ProductsContentState.Loading))
    }

    @Test
    fun `given products shown, when RefreshStarted, then keeps them and shows the refreshing indicator`() {
        val result = ProductsReducer.reduce(shown, ProductsMutation.RefreshStarted)

        assertThat(result).isEqualTo(ProductsUiState(content = ProductsContentState.Success(products, isRefreshing = true)))
    }

    @Test
    fun `given no products shown, when RefreshStarted, then content is Loading`() {
        val result = ProductsReducer.reduce(ProductsUiState(content = ProductsContentState.Empty), ProductsMutation.RefreshStarted)

        assertThat(result.content).isEqualTo(ProductsContentState.Loading)
    }

    @Test
    fun `given a refresh in flight, when ProductsLoaded, then shows the products and stops refreshing`() {
        // Given
        val refreshing = ProductsUiState(content = ProductsContentState.Success(persistentListOf(), isRefreshing = true))

        // When
        val result = ProductsReducer.reduce(refreshing, ProductsMutation.ProductsLoaded(products))

        // Then
        assertThat(result).isEqualTo(shown)
    }

    @Test
    fun `when ProductsLoaded with no products, then content is Empty`() {
        val result = ProductsReducer.reduce(ProductsUiState(), ProductsMutation.ProductsLoaded(persistentListOf()))

        assertThat(result.content).isEqualTo(ProductsContentState.Empty)
    }

    @Test
    fun `given products shown, when LoadFailed, then keeps them, stops refreshing and sets the message`() {
        // Given
        val refreshing = ProductsUiState(content = ProductsContentState.Success(products, isRefreshing = true))

        // When
        val result = ProductsReducer.reduce(refreshing, ProductsMutation.LoadFailed(serverMessage))

        // Then
        assertThat(result).isEqualTo(shown.copy(userMessage = serverMessage))
    }

    @Test
    fun `given no products shown, when LoadFailed, then content is Error`() {
        val result = ProductsReducer.reduce(ProductsUiState(), ProductsMutation.LoadFailed(networkMessage))

        assertThat(result).isEqualTo(ProductsUiState(content = ProductsContentState.Error(networkMessage)))
    }

    @Test
    fun `given a user message, when LoadFailed again, then replaces the message`() {
        // Given
        val withMessage = shown.copy(userMessage = networkMessage)

        // When
        val result = ProductsReducer.reduce(withMessage, ProductsMutation.LoadFailed(serverMessage))

        // Then
        assertThat(result.userMessage).isEqualTo(serverMessage)
    }

    @Test
    fun `given a user message, when MessageShown, then clears it and keeps the content`() {
        val result = ProductsReducer.reduce(shown.copy(userMessage = networkMessage), ProductsMutation.MessageShown)

        assertThat(result).isEqualTo(shown)
    }
}
