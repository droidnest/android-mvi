package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.model.Product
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
            ProductsUiIntent.RetryClicked -> retry()
            ProductsUiIntent.RefreshPulled -> refresh()
            ProductsUiIntent.UserMessageShown -> _uiState.update { it.copy(userMessage = null) }
        }
    }

    private fun retry() {
        _uiState.update { it.copy(content = ProductsContentState.Loading) }
        loadProducts()
    }

    private fun refresh() {
        val content = _uiState.value.content
        if (content !is ProductsContentState.Success) return retry()
        _uiState.update { it.copy(content = content.copy(isRefreshing = true)) }
        loadProducts()
    }

    private fun loadProducts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = productsRepository.fetchProducts()) {
                is DomainResult.Success -> onProductsLoaded(result.data)
                is DomainResult.Failure -> onProductsFailed(result.error)
            }
        }
    }

    private fun onProductsLoaded(products: List<Product>) {
        val content = if (products.isEmpty()) {
            ProductsContentState.Empty
        } else {
            ProductsContentState.Success(products.map { it.toUiModel(moneyTextFormatter) }.toImmutableList(), isRefreshing = false)
        }
        _uiState.update { it.copy(content = content) }
    }

    /** A failed refresh keeps the products on screen and reports the error as a message. */
    private fun onProductsFailed(error: DataError) {
        val message = error.toUiText()
        _uiState.update { state ->
            val content = state.content
            if (content is ProductsContentState.Success) {
                state.copy(content = content.copy(isRefreshing = false), userMessage = message)
            } else {
                state.copy(content = ProductsContentState.Error(message))
            }
        }
    }
}
