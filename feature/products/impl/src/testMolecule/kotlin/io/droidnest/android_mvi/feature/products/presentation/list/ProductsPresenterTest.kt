package io.droidnest.android_mvi.feature.products.presentation.list

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.awaitItemMatching
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

/** Tests the presenter directly, without a ViewModel: Molecule turns it into a Flow of states. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProductsPresenterTest {

    private val productsRepository = FakeProductsRepository()
    private val moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" }
    private val intents = Channel<ProductsUiIntent>(Channel.UNLIMITED)
    private val intentFlow = intents.receiveAsFlow()

    private fun presenterStates() = moleculeFlow(RecompositionMode.Immediate) {
        productsPresenter(intentFlow, productsRepository, moneyTextFormatter)
    }

    @Test
    fun `given request in flight, when started, then content is Loading`() = runTest {
        productsRepository.gate = CompletableDeferred()

        presenterStates().test {
            assertThat(awaitItem()).isEqualTo(ProductsUiState(content = ProductsContentState.Loading))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given products, when started, then shows them as ui models in api order`() = runTest {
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

        presenterStates().test {
            // When / Then
            assertThat(awaitItemMatching { it.content is ProductsContentState.Success }).isEqualTo(ProductsUiState(content = expected))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given no products, when started, then content is Empty`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        presenterStates().test {
            awaitItemMatching { it.content == ProductsContentState.Empty }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given network failure, when started, then content is Error with network message`() = runTest {
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            val state = awaitItemMatching { it.content is ProductsContentState.Error }
            assertThat(state.content).isEqualTo(ProductsContentState.Error(UiText(CoreR.string.common_error_network)))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Error }
            productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            intents.send(ProductsUiIntent.RetryClicked)

            // Then
            awaitItemMatching { it.content == ProductsContentState.Loading }
            gate.complete(Unit)
            awaitItemMatching { it.content is ProductsContentState.Success }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given products shown, when RefreshPulled, then shows refreshing indicator while loading`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Success }
            val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

            // When
            intents.send(ProductsUiIntent.RefreshPulled)

            // Then
            awaitItemMatching { (it.content as? ProductsContentState.Success)?.isRefreshing == true }
            gate.complete(Unit)
            awaitItemMatching { (it.content as? ProductsContentState.Success)?.isRefreshing == false }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given empty content, when RefreshPulled, then reloads from Loading`() = runTest {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        presenterStates().test {
            awaitItemMatching { it.content == ProductsContentState.Empty }
            productsRepository.gate = CompletableDeferred()

            intents.send(ProductsUiIntent.RefreshPulled)

            awaitItemMatching { it.content == ProductsContentState.Loading }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given products shown, when refresh fails, then keeps products and sets a user message`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            val shown = awaitItemMatching { it.content is ProductsContentState.Success }
            productsRepository.productsResult = DomainResult.Failure(DataError.Server(503))

            // When
            intents.send(ProductsUiIntent.RefreshPulled)

            // Then
            val state = awaitItemMatching { it.userMessage != null }
            assertThat(state).isEqualTo(ProductsUiState(content = shown.content, userMessage = UiText(CoreR.string.common_error_server, listOf(503))))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given a user message, when UserMessageShown, then clears it`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Success }
            productsRepository.productsResult = DomainResult.Failure(DataError.Network)
            intents.send(ProductsUiIntent.RefreshPulled)
            awaitItemMatching { it.userMessage != null }

            // When
            intents.send(ProductsUiIntent.UserMessageShown)

            // Then
            val state = awaitItemMatching { it.userMessage == null }
            assertThat(state.content).isInstanceOf(ProductsContentState.Success::class.java)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given a refresh in flight, when RefreshPulled again, then the latest response wins`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))

        presenterStates().test {
            awaitItemMatching { it.content is ProductsContentState.Success }
            val firstRefresh = CompletableDeferred<DomainResult<List<Product>, DataError>>()
            val secondRefresh = CompletableDeferred<DomainResult<List<Product>, DataError>>()
            productsRepository.queuedProductsResults.addAll(listOf(firstRefresh, secondRefresh))
            intents.send(ProductsUiIntent.RefreshPulled)
            awaitItemMatching { (it.content as? ProductsContentState.Success)?.isRefreshing == true }
            runCurrent()
            intents.send(ProductsUiIntent.RefreshPulled)
            runCurrent()

            // When: the older response arrives last
            secondRefresh.complete(DomainResult.Success(listOf(aProduct(id = 2))))

            // Then
            val latest = awaitItemMatching { (it.content as? ProductsContentState.Success)?.isRefreshing == false }.content as ProductsContentState.Success
            assertThat(latest.products.map { it.id }).containsExactly(2)
            firstRefresh.complete(DomainResult.Success(listOf(aProduct(id = 3))))
            runCurrent()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
