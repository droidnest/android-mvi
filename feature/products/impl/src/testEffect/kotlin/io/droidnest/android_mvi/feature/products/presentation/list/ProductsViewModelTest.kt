package io.droidnest.android_mvi.feature.products.presentation.list

import app.cash.turbine.test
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
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()
    private val moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" }

    /** The ViewModel loads in `init`, so each test configures the fake before creating it. */
    private fun createSut() = ProductsViewModel(productsRepository = productsRepository, moneyTextFormatter = moneyTextFormatter)

    @Test
    fun `given request in flight, when created, then content is Loading`() {
        productsRepository.gate = CompletableDeferred()

        val sut = createSut()

        assertThat(sut.uiState.value).isEqualTo(ProductsUiState(content = ProductsContentState.Loading))
    }

    @Test
    fun `given products, when created, then shows them as ui models in api order`() {
        // Given
        productsRepository.productsResult = DomainResult.Success(
            listOf(aProduct(id = 2, title = "B", price = Money(250), thumbnailUrl = "b"), aProduct(id = 1, title = "A", price = Money(100), thumbnailUrl = "a")),
        )

        // When
        val sut = createSut()

        // Then
        val expected = ProductsContentState.Success(
            products = persistentListOf(
                ProductUiModel(id = 2, title = "B", subtitle = "Essence", price = "$250c", rating = "4.6", thumbnailUrl = "b"),
                ProductUiModel(id = 1, title = "A", subtitle = "Essence", price = "$100c", rating = "4.6", thumbnailUrl = "a"),
            ),
            isRefreshing = false,
        )
        assertThat(sut.uiState.value).isEqualTo(ProductsUiState(content = expected))
    }

    @Test
    fun `given no products, when created, then content is Empty`() {
        productsRepository.productsResult = DomainResult.Success(emptyList())

        val sut = createSut()

        assertThat(sut.uiState.value.content).isEqualTo(ProductsContentState.Empty)
    }

    @Test
    fun `given network failure, when created, then content is Error and no effect is sent`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)

        // When
        val sut = createSut()

        // Then
        assertThat(sut.uiState.value.content).isEqualTo(ProductsContentState.Error(UiText(CoreR.string.common_error_network)))
        sut.effects.test { expectNoEvents() }
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)
        val sut = createSut()
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

        sut.uiState.test {
            assertThat(awaitItem().content).isInstanceOf(ProductsContentState.Error::class.java)

            // When
            sut.onIntent(ProductsUiIntent.RetryClicked)

            // Then
            assertThat(awaitItem().content).isEqualTo(ProductsContentState.Loading)
            gate.complete(Unit)
            assertThat(awaitItem().content).isInstanceOf(ProductsContentState.Success::class.java)
        }
    }

    @Test
    fun `given products shown, when RefreshPulled, then shows refreshing indicator while loading`() {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        productsRepository.gate = CompletableDeferred()

        // When
        sut.onIntent(ProductsUiIntent.RefreshPulled)

        // Then
        assertThat((sut.uiState.value.content as ProductsContentState.Success).isRefreshing).isTrue()
        assertThat(productsRepository.fetchProductsCount).isEqualTo(2)
    }

    @Test
    fun `given empty content, when RefreshPulled, then reloads from Loading`() {
        productsRepository.productsResult = DomainResult.Success(emptyList())
        val sut = createSut()
        productsRepository.gate = CompletableDeferred()

        sut.onIntent(ProductsUiIntent.RefreshPulled)

        assertThat(sut.uiState.value.content).isEqualTo(ProductsContentState.Loading)
    }

    @Test
    fun `given products shown, when refresh fails, then keeps products and sends a ShowMessage effect`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        val contentBeforeRefresh = sut.uiState.value.content
        productsRepository.productsResult = DomainResult.Failure(DataError.Server(503))

        // When: the effect is sent before anyone collects, like a screen that is stopped
        sut.onIntent(ProductsUiIntent.RefreshPulled)

        // Then: the buffered effect reaches the first collector, and state never holds the message
        sut.effects.test {
            assertThat(awaitItem()).isEqualTo(ProductsUiEffect.ShowMessage(UiText(CoreR.string.common_error_server, listOf(503))))
        }
        assertThat(sut.uiState.value).isEqualTo(ProductsUiState(content = contentBeforeRefresh))
    }

    @Test
    fun `given a message was delivered, when collected again, then it is not delivered twice`() = runTest {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        productsRepository.productsResult = DomainResult.Failure(DataError.Network)
        sut.onIntent(ProductsUiIntent.RefreshPulled)
        sut.effects.test { awaitItem() }

        // When / Then
        sut.effects.test { expectNoEvents() }
    }

    @Test
    fun `given a refresh in flight, when RefreshPulled again, then the latest response wins`() {
        // Given
        productsRepository.productsResult = DomainResult.Success(listOf(aProduct(id = 1)))
        val sut = createSut()
        val firstRefresh = CompletableDeferred<DomainResult<List<Product>, DataError>>()
        val secondRefresh = CompletableDeferred<DomainResult<List<Product>, DataError>>()
        productsRepository.queuedProductsResults.addAll(listOf(firstRefresh, secondRefresh))
        sut.onIntent(ProductsUiIntent.RefreshPulled)
        sut.onIntent(ProductsUiIntent.RefreshPulled)

        // When: the older response arrives last
        secondRefresh.complete(DomainResult.Success(listOf(aProduct(id = 2))))
        firstRefresh.complete(DomainResult.Success(listOf(aProduct(id = 3))))

        // Then
        val content = sut.uiState.value.content as ProductsContentState.Success
        assertThat(content.products.map { it.id }).containsExactly(2)
        assertThat(content.isRefreshing).isFalse()
    }
}
