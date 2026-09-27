package io.droidnest.android_mvi.feature.history.presentation

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createSut(historyRepository: FakeHistoryRepository) = HistoryViewModel(
        historyRepository = historyRepository,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
        dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" },
    )

    /** `uiState` is `stateIn(WhileSubscribed)`: it only reflects the database while collected, like on screen. */
    private fun TestScope.subscribe(sut: HistoryViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { sut.uiState.collect {} }
    }

    private fun HistoryViewModel.shownProductIds(): List<Int> =
        (uiState.value as HistoryUiState.Success).viewedProducts.map { it.productId }

    @Test
    fun `given database has not emitted yet, when observed, then state is Loading`() = runTest {
        val sut = createSut(FakeHistoryRepository(initial = null))

        subscribe(sut)

        assertThat(sut.uiState.value).isEqualTo(HistoryUiState.Loading)
    }

    @Test
    fun `given no viewed products, when observed, then state is Empty`() = runTest {
        val sut = createSut(FakeHistoryRepository(initial = emptyList()))

        subscribe(sut)

        assertThat(sut.uiState.value).isEqualTo(HistoryUiState.Empty)
    }

    @Test
    fun `given viewed products, when observed, then shows them most recent first`() = runTest {
        // Given
        val viewed: List<ViewedProduct> = listOf(aViewedProduct(productId = 1, viewedAtMillis = 10L), aViewedProduct(productId = 2, viewedAtMillis = 20L))
        val sut = createSut(FakeHistoryRepository(initial = viewed))

        // When
        subscribe(sut)

        // Then
        assertThat(sut.shownProductIds()).containsExactly(2, 1).inOrder()
    }

    @Test
    fun `given viewed products, when RemoveClicked, then only that product disappears`() = runTest {
        // Given
        val sut = createSut(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2))))
        subscribe(sut)

        // When
        sut.onIntent(HistoryUiIntent.RemoveClicked(productId = 1))

        // Then
        assertThat(sut.shownProductIds()).containsExactly(2)
    }

    @Test
    fun `given viewed products, when ClearAllClicked, then state is Empty`() = runTest {
        // Given
        val sut = createSut(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2))))
        subscribe(sut)

        // When
        sut.onIntent(HistoryUiIntent.ClearAllClicked)

        // Then
        assertThat(sut.uiState.value).isEqualTo(HistoryUiState.Empty)
    }
}
