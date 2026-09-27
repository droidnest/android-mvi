package io.droidnest.android_mvi.feature.products.presentation.detail

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.awaitItemMatching
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductDetailPresenterTest {

    private val productsRepository = FakeProductsRepository()
    private val productViewRecorder = FakeProductViewRecorder()
    private val intents = Channel<ProductDetailUiIntent>(Channel.UNLIMITED)
    private val intentFlow = intents.receiveAsFlow()

    private fun presenterStates(productId: Int = 3) = moleculeFlow(RecompositionMode.Immediate) {
        productDetailPresenter(
            productId = productId,
            intents = intentFlow,
            productsRepository = productsRepository,
            productViewRecorder = productViewRecorder,
            moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
        )
    }

    @Test
    fun `given request in flight, when started, then state is Loading`() = runTest {
        productsRepository.gate = CompletableDeferred()

        presenterStates().test {
            assertThat(awaitItem()).isEqualTo(ProductDetailUiState.Loading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when started, then fetches the product of the route argument`() = runTest {
        presenterStates(productId = 42).test {
            awaitItemMatching { it is ProductDetailUiState.Error }
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(productsRepository.fetchedProductIds).containsExactly(ProductId(42))
    }

    @Test
    fun `given product exists, when started, then shows it and records the view`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3, title = "Lamp", price = Money(1_999), thumbnailUrl = "thumb"))

        presenterStates().test {
            // When / Then
            val state = awaitItemMatching { it is ProductDetailUiState.Success } as ProductDetailUiState.Success
            assertThat(state.product.title).isEqualTo("Lamp")
            assertThat(state.product.price).isEqualTo("$1999c")
            cancelAndIgnoreRemainingEvents()
        }
        assertThat(productViewRecorder.recordedProductViews).containsExactly(
            ProductView(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999)),
        )
    }

    @Test
    fun `given load fails, when started, then nothing is recorded`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            awaitItemMatching { it is ProductDetailUiState.Error }
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(productViewRecorder.recordedProductViews).isEmpty()
    }

    @Test
    fun `given product does not exist, when started, then shows not found without retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.NotFound)

        presenterStates().test {
            assertThat(awaitItemMatching { it is ProductDetailUiState.Error })
                .isEqualTo(ProductDetailUiState.Error(UiText(CoreR.string.common_error_not_found), canRetry = false))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given network failure, when started, then shows network error with retry`() = runTest {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            assertThat(awaitItemMatching { it is ProductDetailUiState.Error })
                .isEqualTo(ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Failure(DataError.Server(500))

        presenterStates().test {
            awaitItemMatching { it is ProductDetailUiState.Error }
            productsRepository.productResult = DomainResult.Success(aProduct(id = 3))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            intents.send(ProductDetailUiIntent.RetryClicked)

            // Then
            awaitItemMatching { it == ProductDetailUiState.Loading }
            gate.complete(Unit)
            awaitItemMatching { it is ProductDetailUiState.Success }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
