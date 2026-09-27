package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.molecule.RecompositionMode
import app.cash.molecule.launchMolecule
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

/** Hosts [productsPresenter]: Molecule runs it in [viewModelScope]; this class holds no state logic. */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    productsRepository: ProductsRepository,
    moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    // Unlimited, so an intent sent before the presenter collects is queued, not dropped.
    private val intents = Channel<ProductsUiIntent>(Channel.UNLIMITED)

    // One Flow instance: the presenter keys its collector on it.
    private val intentFlow: Flow<ProductsUiIntent> = intents.receiveAsFlow()

    val uiState: StateFlow<ProductsUiState> = viewModelScope.launchMolecule(RecompositionMode.Immediate) {
        productsPresenter(intentFlow, productsRepository, moneyTextFormatter)
    }

    fun onIntent(intent: ProductsUiIntent) {
        intents.trySend(intent)
    }
}
