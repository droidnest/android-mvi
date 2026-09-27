package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import io.droidnest.android_mvi.feature.history.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** The database, collected as Compose state; removing or clearing only writes, and Room re-emits. */
@Composable
internal fun historyPresenter(
    intents: Flow<HistoryUiIntent>,
    historyRepository: HistoryRepository,
    moneyTextFormatter: MoneyTextFormatter,
    dateTimeTextFormatter: DateTimeTextFormatter,
): HistoryUiState {
    val viewedProducts by remember(historyRepository) { historyRepository.observeViewedProducts() }.collectAsState(initial = null)

    LaunchedEffect(intents) {
        intents.collect { intent ->
            when (intent) {
                is HistoryUiIntent.RemoveClicked -> launch { historyRepository.deleteViewedProduct(intent.productId) }
                HistoryUiIntent.ClearAllClicked -> launch { historyRepository.deleteAll() }
            }
        }
    }

    return remember(viewedProducts) {
        val current = viewedProducts
        when {
            current == null -> HistoryUiState.Loading
            current.isEmpty() -> HistoryUiState.Empty
            else -> HistoryUiState.Success(current.map { it.toUiModel(moneyTextFormatter, dateTimeTextFormatter) }.toImmutableList())
        }
    }
}
