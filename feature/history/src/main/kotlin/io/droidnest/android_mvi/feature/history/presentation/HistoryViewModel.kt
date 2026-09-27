package io.droidnest.android_mvi.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import io.droidnest.android_mvi.feature.history.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The state is the database, observed: removing or clearing only writes, and Room re-emits.
 * Reads and deletes go straight to [HistoryRepository]; a use case would only pass them through.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
    private val dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = historyRepository.observeViewedProducts()
        .map(::toUiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HistoryUiState.Loading,
        )

    fun onIntent(intent: HistoryUiIntent) {
        when (intent) {
            is HistoryUiIntent.RemoveClicked -> viewModelScope.launch { historyRepository.deleteViewedProduct(intent.productId) }
            HistoryUiIntent.ClearAllClicked -> viewModelScope.launch { historyRepository.deleteAll() }
        }
    }

    private fun toUiState(viewedProducts: List<ViewedProduct>): HistoryUiState =
        if (viewedProducts.isEmpty()) {
            HistoryUiState.Empty
        } else {
            HistoryUiState.Success(
                viewedProducts.map { it.toUiModel(moneyTextFormatter, dateTimeTextFormatter) }.toImmutableList(),
            )
        }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
