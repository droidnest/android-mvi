package io.droidnest.android_mvi.feature.products.presentation.detail

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.core.domain.time.FakeTimeProvider
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import io.droidnest.android_mvi.feature.history.domain.usecase.RecordProductViewUseCase
import io.droidnest.android_mvi.feature.products.domain.aProduct
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.FakeProductsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import io.droidnest.android_mvi.core.presentation.R as CoreR

class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val productsRepository = FakeProductsRepository()
    private val historyRepository = FakeHistoryRepository()
    private val timeProvider = FakeTimeProvider(nowMillis = 7_000L)

    private fun createSut(productId: Int = 3) = ProductDetailViewModel(
        productId = productId,
        productsRepository = productsRepository,
        recordProductViewUseCase = RecordProductViewUseCase(historyRepository = historyRepository, timeProvider = timeProvider),
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
    )

    @Test
    fun `given request in flight, when created, then state is Loading`() {
        productsRepository.gate = CompletableDeferred()

        val sut = createSut()

        assertThat(sut.uiState.value).isEqualTo(ProductDetailUiState.Loading)
    }

    @Test
    fun `when created, then fetches the product of the route argument`() {
        createSut(productId = 42)

        assertThat(productsRepository.fetchedProductIds).containsExactly(ProductId(42))
    }

    @Test
    fun `given product exists, when created, then shows it`() {
        // Given
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3, title = "Lamp", price = Money(1_999)))

        // When
        val sut = createSut()

        // Then
        val state = sut.uiState.value as ProductDetailUiState.Success
        assertThat(state.product.title).isEqualTo("Lamp")
        assertThat(state.product.price).isEqualTo("$1999c")
    }

    @Test
    fun `given product exists, when loaded, then records the view in history`() {
        // Given
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3, title = "Lamp", price = Money(1_999), thumbnailUrl = "thumb"))

        // When
        createSut()

        // Then
        assertThat(historyRepository.storedViewedProducts).containsExactly(
            aViewedProduct(productId = 3, title = "Lamp", thumbnailUrl = "thumb", price = Money(1_999), viewedAtMillis = 7_000L),
        )
    }

    @Test
    fun `given load fails, when created, then nothing is recorded in history`() {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        createSut()

        assertThat(historyRepository.storedViewedProducts).isEmpty()
    }

    @Test
    fun `given product does not exist, when created, then shows not found without retry`() {
        productsRepository.productResult = DomainResult.Failure(DataError.NotFound)

        val sut = createSut()

        assertThat(sut.uiState.value).isEqualTo(ProductDetailUiState.Error(UiText(CoreR.string.common_error_not_found), canRetry = false))
    }

    @Test
    fun `given network failure, when created, then shows network error with retry`() {
        productsRepository.productResult = DomainResult.Failure(DataError.Network)

        val sut = createSut()

        assertThat(sut.uiState.value).isEqualTo(ProductDetailUiState.Error(UiText(CoreR.string.common_error_network), canRetry = true))
    }

    @Test
    fun `given error, when RetryClicked, then goes Loading then Success`() = runTest {
        // Given
        productsRepository.productResult = DomainResult.Failure(DataError.Server(500))
        val sut = createSut()
        productsRepository.productResult = DomainResult.Success(aProduct(id = 3))
        val gate = CompletableDeferred<Unit>().also { productsRepository.gate = it }

        sut.uiState.test {
            assertThat(awaitItem()).isInstanceOf(ProductDetailUiState.Error::class.java)

            // When
            sut.onIntent(ProductDetailUiIntent.RetryClicked)

            // Then
            assertThat(awaitItem()).isEqualTo(ProductDetailUiState.Loading)
            gate.complete(Unit)
            assertThat(awaitItem()).isInstanceOf(ProductDetailUiState.Success::class.java)
        }
    }
}
