package io.droidnest.android_mvi.feature.products.presentation.list

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import io.droidnest.android_mvi.core.presentation.R as CoreR

/**
 * Orbit's test DSL: `runOnCreate()` starts the first load, each `expectInternalState` consumes one
 * state emission, and the initial state is asserted automatically. Any intermediate state that a
 * test asserts is held open with the repository gate, so no emission is conflated away.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()

    private fun createSut() = ProductsViewModel(
        productsRepository = productsRepository,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
    )

    private val serverError503 = UiText(CoreR.string.common_error_server, listOf(503))

    @Test
    fun `given request in flight, when created, then content stays Loading until the response`() = runTest {
        // Given
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            // When
            runOnCreate()
            runCurrent()

            // Then
            expectNoItems()
            gate.complete(Unit)
            assertThat(awaitInternalState().content).isInstanceOf(ProductsContentState.Success::class.java)
        }
    }

    @Test
    fun `given products, when created, then shows them as ui models in api order`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(
            listOf(aProduct(id = 2, title = "B", price = Money(250), thumbnailUrl = "b"), aProduct(id = 1, title = "A", price = Money(100), thumbnailUrl = "a")),
        )
        val expected = ProductsContentState.Success(
            products = persistentListOf(
                ProductUiModel(id = 2, title = "B", subtitle = "Essence", price = "$250c", rating = "4.6", thumbnailUrl = "b"),
                ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$100c", rating = "4.6", thumbnailUrl = "a"),
            ),
            isRefreshing = false,
        )

        createSut().testWithInternalState(this) {
            // When
            runOnCreate()

            // Then
            expectInternalState(ProductsUiState(content = expected))
        }
    }

    @Test
    fun `given products, when created, then fetches once`() = runTest {
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
        }

        assertThat(productsRepository.fetchProductsCount).isEqualTo(1)
    }

    @Test
    fun `given no products, when created, then content is Empty`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductsUiState(content = ProductsContentState.Empty))
        }
    }

    @Test
    fun `given network failure, when created, then content is Error with network message`() = runTest {
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            expectInternalState(ProductsUiState(content = ProductsContentState.Error(UiText(CoreR.string.common_error_network))))
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductsUiIntent.RetryClicked)

            // Then
            expectInternalState(ProductsUiState(content = ProductsContentState.Loading))
            gate.complete(Unit)
            assertThat(awaitInternalState().content).isInstanceOf(ProductsContentState.Success::class.java)
        }
    }

    @Test
    fun `given products shown, when RefreshPulled, then shows refreshing indicator while loading`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            val shown = awaitInternalState()
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductsUiIntent.RefreshPulled)

            // Then
            expectInternalState { copy(content = (content as ProductsContentState.Success).copy(isRefreshing = true)) }
            gate.complete(Unit)
            expectInternalState(shown)
        }
    }

    @Test
    fun `given empty content, when RefreshPulled, then reloads from Loading`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            containerHost.onIntent(ProductsUiIntent.RefreshPulled)

            expectInternalState(ProductsUiState(content = ProductsContentState.Loading))
            gate.complete(Unit)
            expectInternalState(ProductsUiState(content = ProductsContentState.Empty))
        }
    }

    @Test
    fun `given products shown, when refresh fails, then keeps products and posts one ShowMessage side effect`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            val shown = awaitInternalState()
            productsRepository.productsResult = DomainResult.Failure(DataError.Server(503))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            containerHost.onIntent(ProductsUiIntent.RefreshPulled)

            // Then
            expectInternalState { copy(content = (content as ProductsContentState.Success).copy(isRefreshing = true)) }
            gate.complete(Unit)
            expectInternalState(shown)
            expectSideEffect(ProductsSideEffect.ShowMessage(serverError503))
            expectNoItems()
        }
    }

    @Test
    fun `given a refresh in flight, when RefreshPulled again, then the latest response wins`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        createSut().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState()
            val firstRefresh = CompletableDeferred<DomainResult<List<Product>, DataError>>()
            val secondRefresh = CompletableDeferred<DomainResult<List<Product>, DataError>>()
            productsRepository.queuedProductsResults.addAll(listOf(firstRefresh, secondRefresh))
            containerHost.onIntent(ProductsUiIntent.RefreshPulled)
            expectInternalState { copy(content = (content as ProductsContentState.Success).copy(isRefreshing = true)) }
            runCurrent()
            containerHost.onIntent(ProductsUiIntent.RefreshPulled)
            runCurrent()

            // When: the older response arrives last
            secondRefresh.complete(DomainResult.Success(listOf(aProduct(id = 2))))

            // Then
            val latest = awaitInternalState().content as ProductsContentState.Success
            assertThat(latest.products.map { it.id }).containsExactly(2)
            assertThat(latest.isRefreshing).isFalse()
            firstRefresh.complete(DomainResult.Success(listOf(aProduct(id = 3))))
            runCurrent()
            expectNoItems()
        }
    }
}
