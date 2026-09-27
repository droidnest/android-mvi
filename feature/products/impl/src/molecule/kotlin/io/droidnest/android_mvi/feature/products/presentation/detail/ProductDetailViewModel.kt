package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.molecule.RecompositionMode
import app.cash.molecule.launchMolecule
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow

/** Hosts [productDetailPresenter]; the route argument arrives through assisted injection. */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted productId: Int,
    productsRepository: ProductsRepository,
    productViewRecorder: ProductViewRecorder,
    moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val intents = Channel<ProductDetailUiIntent>(Channel.UNLIMITED)
    private val intentFlow: Flow<ProductDetailUiIntent> = intents.receiveAsFlow()

    val uiState: StateFlow<ProductDetailUiState> = viewModelScope.launchMolecule(RecompositionMode.Immediate) {
        productDetailPresenter(productId, intentFlow, productsRepository, productViewRecorder, moneyTextFormatter)
    }

    fun onIntent(intent: ProductDetailUiIntent) {
        intents.trySend(intent)
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
