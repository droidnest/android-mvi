package io.droidnest.android_mvi.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.molecule.RecompositionMode
import app.cash.molecule.launchMolecule
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

/**
 * Hosts [historyPresenter]. Unlike the `WhileSubscribed` of the other flavors, the presenter runs for
 * the ViewModel's whole life, so the database is observed even while the screen is in the back stack.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    historyRepository: HistoryRepository,
    moneyTextFormatter: MoneyTextFormatter,
    dateTimeTextFormatter: DateTimeTextFormatter,
) : ViewModel() {

    private val intents = Channel<HistoryUiIntent>(Channel.UNLIMITED)
    private val intentFlow: Flow<HistoryUiIntent> = intents.receiveAsFlow()

    val uiState: StateFlow<HistoryUiState> = viewModelScope.launchMolecule(RecompositionMode.Immediate) {
        historyPresenter(intentFlow, historyRepository, moneyTextFormatter, dateTimeTextFormatter)
    }

    fun onIntent(intent: HistoryUiIntent) {
        intents.trySend(intent)
    }
}
