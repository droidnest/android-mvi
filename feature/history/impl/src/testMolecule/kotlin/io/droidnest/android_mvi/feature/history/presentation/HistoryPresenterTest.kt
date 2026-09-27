package io.droidnest.android_mvi.feature.history.presentation

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class HistoryPresenterTest {

    private val intents = Channel<HistoryUiIntent>(Channel.UNLIMITED)
    private val intentFlow = intents.receiveAsFlow()

    private fun presenterStates(historyRepository: FakeHistoryRepository) = moleculeFlow(RecompositionMode.Immediate) {
        historyPresenter(
            intents = intentFlow,
            historyRepository = historyRepository,
            moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
            dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" },
        )
    }

    private fun HistoryUiState.productIds(): List<Int> = (this as HistoryUiState.Success).viewedProducts.map { it.productId }

    @Test
    fun `given database has not emitted yet, when started, then state is Loading`() = runTest {
        presenterStates(FakeHistoryRepository(initial = null)).test {
            assertThat(awaitItem()).isEqualTo(HistoryUiState.Loading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given no viewed products, when started, then state is Empty`() = runTest {
        presenterStates(FakeHistoryRepository(initial = emptyList())).test {
            awaitItemMatching { it == HistoryUiState.Empty }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given viewed products, when started, then shows them most recent first`() = runTest {
        // Given
        val viewed = listOf(aViewedProduct(productId = 1, viewedAtMillis = 10L), aViewedProduct(productId = 2, viewedAtMillis = 20L))

        presenterStates(FakeHistoryRepository(initial = viewed)).test {
            // When / Then
            assertThat(awaitItemMatching { it is HistoryUiState.Success }.productIds()).containsExactly(2, 1).inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given viewed products, when RemoveClicked, then only that product disappears`() = runTest {
        presenterStates(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).test {
            // Given
            awaitItemMatching { it is HistoryUiState.Success }

            // When
            intents.send(HistoryUiIntent.RemoveClicked(productId = 1))

            // Then
            awaitItemMatching { it is HistoryUiState.Success && it.productIds() == listOf(2) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given an intent sent before the presenter starts, when started, then it is processed`() = runTest {
        // Given: the tap is queued before the presenter's collector exists
        val historyRepository = FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1)))
        intents.send(HistoryUiIntent.ClearAllClicked)

        presenterStates(historyRepository).test {
            // When / Then: a dropped intent would leave the product listed
            awaitItemMatching { it == HistoryUiState.Empty }
            cancelAndIgnoreRemainingEvents()
        }
        assertThat(historyRepository.storedViewedProducts).isEmpty()
    }

    @Test
    fun `given viewed products, when ClearAllClicked, then state is Empty`() = runTest {
        presenterStates(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).test {
            awaitItemMatching { it is HistoryUiState.Success }

            intents.send(HistoryUiIntent.ClearAllClicked)

            awaitItemMatching { it == HistoryUiState.Empty }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
