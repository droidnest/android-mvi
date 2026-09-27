package io.droidnest.android_mvi.feature.history.presentation

import com.google.common.truth.Truth.assertThat
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.testing.MainDispatcherRule
import io.droidnest.android_mvi.feature.history.domain.aViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.FakeHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState

/**
 * `onCreate` collects the database forever, and Orbit's test waits for every intent to finish, so
 * each test cancels the job returned by `runOnCreate()` once it has checked what it needs.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createSut(historyRepository: FakeHistoryRepository) = HistoryViewModel(
        historyRepository = historyRepository,
        moneyTextFormatter = MoneyTextFormatter { money -> "$${money.cents}c" },
        dateTimeTextFormatter = DateTimeTextFormatter { millis -> "at $millis" },
    )

    private fun HistoryUiState.productIds(): List<Int> = (this as HistoryUiState.Success).viewedProducts.map { it.productId }

    @Test
    fun `given database has not emitted yet, when observed, then state stays Loading`() = runTest {
        createSut(FakeHistoryRepository(initial = null)).testWithInternalState(this) {
            val observation = runOnCreate()
            runCurrent()

            expectNoItems()
            observation.cancel()
        }
    }

    @Test
    fun `given no viewed products, when observed, then state is Empty`() = runTest {
        createSut(FakeHistoryRepository(initial = emptyList())).testWithInternalState(this) {
            val observation = runOnCreate()

            expectInternalState(HistoryUiState.Empty)
            observation.cancel()
        }
    }

    @Test
    fun `given viewed products, when observed, then shows them most recent first`() = runTest {
        // Given
        val viewed = listOf(aViewedProduct(productId = 1, viewedAtMillis = 10L), aViewedProduct(productId = 2, viewedAtMillis = 20L))

        createSut(FakeHistoryRepository(initial = viewed)).testWithInternalState(this) {
            // When
            val observation = runOnCreate()

            // Then
            assertThat(awaitInternalState().productIds()).containsExactly(2, 1).inOrder()
            observation.cancel()
        }
    }

    @Test
    fun `given viewed products, when RemoveClicked, then only that product disappears`() = runTest {
        createSut(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).testWithInternalState(this) {
            // Given
            val observation = runOnCreate()
            awaitInternalState()

            // When
            containerHost.onIntent(HistoryUiIntent.RemoveClicked(productId = 1))

            // Then
            assertThat(awaitInternalState().productIds()).containsExactly(2)
            observation.cancel()
        }
    }

    @Test
    fun `given viewed products, when ClearAllClicked, then state is Empty`() = runTest {
        createSut(FakeHistoryRepository(initial = listOf(aViewedProduct(productId = 1), aViewedProduct(productId = 2)))).testWithInternalState(this) {
            // Given
            val observation = runOnCreate()
            awaitInternalState()

            // When
            containerHost.onIntent(HistoryUiIntent.ClearAllClicked)

            // Then
            expectInternalState(HistoryUiState.Empty)
            observation.cancel()
        }
    }
}
