package io.droidnest.android_mvi.feature.history.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import io.droidnest.android_mvi.feature.history.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer
import javax.inject.Inject

/**
 * The database is observed inside `repeatOnSubscription`, so it is collected only while the screen
 * collects state — Orbit's counterpart of `WhileSubscribed`. Removing or clearing only writes.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
    private val dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel(), OrbitContainerHost<HistoryUiState, HistoryUiState, Nothing> {

    override val container = orbitContainer<HistoryUiState, Nothing>(HistoryUiState.Loading) { observeViewedProducts() }

    fun onIntent(intent: HistoryUiIntent) {
        when (intent) {
            is HistoryUiIntent.RemoveClicked -> remove(intent.productId)
            HistoryUiIntent.ClearAllClicked -> clearAll()
        }
    }

    private fun remove(productId: Int) {
        intent { historyRepository.deleteViewedProduct(productId) }
    }

    private fun clearAll() {
        intent { historyRepository.deleteAll() }
    }

    private suspend fun Syntax<HistoryUiState, Nothing>.observeViewedProducts() = repeatOnSubscription {
        historyRepository.observeViewedProducts().collect { viewedProducts ->
            reduce { toUiState(viewedProducts) }
        }
    }

    private fun toUiState(viewedProducts: List<ViewedProduct>): HistoryUiState =
        if (viewedProducts.isEmpty()) {
            HistoryUiState.Empty
        } else {
            HistoryUiState.Success(viewedProducts.map { it.toUiModel(moneyTextFormatter, dateTimeTextFormatter) }.toImmutableList())
        }
}
