package io.droidnest.android_mvi.feature.products.presentation.detail

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel
import kotlinx.collections.immutable.persistentListOf
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductDetailReducerTest {

    private val networkError = ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true)

    // Built directly, not through the mapper: the reducer test must not depend on mapping.
    // `stock` reuses a core string only because the reducer never reads it.
    private val product = ProductDetailUiModel(
        id = 3,
        title = "Lamp",
        subtitle = "Essence",
        description = "A lamp",
        price = "$19.99",
        discount = null,
        rating = "4.6",
        stock = UiText(CoreR.string.common_retry),
        isInStock = true,
        imageUrls = persistentListOf("https://cdn.test/3/1.webp"),
    )

    @Test
    fun `given an error, when LoadStarted, then state is Loading`() {
        val result = ProductDetailReducer.reduce(networkError, ProductDetailMutation.LoadStarted)

        assertThat(result).isEqualTo(ProductDetailUiState.Loading)
    }

    @Test
    fun `when Loaded, then shows the product`() {
        val result = ProductDetailReducer.reduce(ProductDetailUiState.Loading, ProductDetailMutation.Loaded(product))

        assertThat(result).isEqualTo(ProductDetailUiState.Success(product))
    }

    @Test
    fun `when LoadFailed without retry, then state is an Error that cannot be retried`() {
        // Given
        val message = UiText(CoreR.string.common_error_not_found)

        // When
        val result = ProductDetailReducer.reduce(ProductDetailUiState.Loading, ProductDetailMutation.LoadFailed(message, canRetry = false))

        // Then
        assertThat(result).isEqualTo(ProductDetailUiState.Error(message, canRetry = false))
    }
}
