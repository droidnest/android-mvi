package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Turns intents into [ProductsMutation]s and does the async work between them; every state change
 * goes through [ProductsReducer], so this class holds no state rules of its own.
 */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadProducts()
    }

    fun onIntent(intent: ProductsUiIntent) {
        when (intent) {
            ProductsUiIntent.RetryClicked -> {
                dispatch(ProductsMutation.LoadStarted)
                loadProducts()
            }
            ProductsUiIntent.RefreshPulled -> {
                dispatch(ProductsMutation.RefreshStarted)
                loadProducts()
            }
            ProductsUiIntent.UserMessageShown -> dispatch(ProductsMutation.MessageShown)
        }
    }

    private fun loadProducts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val mutation = when (val result = productsRepository.fetchProducts()) {
                is DomainResult.Success -> ProductsMutation.ProductsLoaded(
                    result.data.map { it.toUiModel(moneyTextFormatter) }.toImmutableList(),
                )
                is DomainResult.Failure -> ProductsMutation.LoadFailed(result.error.toUiText())
            }
            dispatch(mutation)
        }
    }

    private fun dispatch(mutation: ProductsMutation) {
        _uiState.update { state -> ProductsReducer.reduce(state, mutation) }
    }
}
