package io.droidnest.android_mvi.feature.products.presentation.detail

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import io.droidnest.android_mvi.core.presentation.R as CoreR

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()
    private val productViewRecorder = FakeProductViewRecorder()

    private fun createSut(productId: Int = 3) = ProductDetailViewModel(
        productId = productId,
        productsRepository = productsRepository,
        productViewRecorder = productViewRecorder,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
    )

    @Test
    fun `given request in flight, when created, then state stays Loading until the response`() = runTest {
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

        createSut().testWithInternalState(this) {
            runOnCreate()
            runCurrent()

            expectNoItems()
            gate.complete(Unit)
            awaitInternalState()
        }
    }

    @Test
    fun `when created, then fetches the product of the route argument`() = runTest {
        createSut(productId = 42).testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
        }

        assertThat(productsRepository.fetchedProductIds).containsExactly(ProductId(42))
    }

    @Test
    fun `given product exists, when created, then shows it and records the view`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3, title = "Lamp", price = Money(1_999), thumbnailUrl = "thumb"))

        createSut().testWithInternalState(this) {
            // When
            runOnCreate()

            // Then
            val state = awaitInternalState() as ProductDetailUiState.Success
            assertThat(state.product.title).isEqualTo("Lamp")
            assertThat(state.product.price).isEqualTo("$1999c")
        }
        assertThat(productViewRecorder.recordedProductViews).containsExactly(
            ProductView(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999)),
        )
    }

    @Test
    fun `given load fails, when created, then nothing is recorded`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
        }

        assertThat(productViewRecorder.recordedProductViews).isEmpty()
    }

    @Test
    fun `given product does not exist, when created, then shows not found without retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.NotFound)

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductDetailUiState.Error(UiText(CoreR.string.common_error_not_found), canRetry = false))
        }
    }

    @Test
    fun `given network failure, when created, then shows network error with retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true))
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Failure(DataError.Server(500))

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            productsRepository.productResult = DomainResult.Success(aProduct(id = 3))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductDetailUiIntent.RetryClicked)

            // Then
            expectInternalState(ProductDetailUiState.Loading)
            gate.complete(Unit)
            assertThat(awaitInternalState()).isInstanceOf(ProductDetailUiState.Success::class.java)
        }
    }
}
