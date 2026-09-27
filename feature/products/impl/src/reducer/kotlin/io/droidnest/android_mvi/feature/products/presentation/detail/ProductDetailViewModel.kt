package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toDetailUiModel
import io.droidnest.android_mvi.feature.products.presentation.mapper.toProductView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State changes go through [ProductDetailReducer]; recording the view is a side effect, so it stays
 * here, after the `Loaded` mutation, and failed loads are never recorded.
 */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted private val productId: Int,
    private val productsRepository: ProductsRepository,
    private val productViewRecorder: ProductViewRecorder,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    fun onIntent(intent: ProductDetailUiIntent) {
        when (intent) {
            ProductDetailUiIntent.RetryClicked -> {
                dispatch(ProductDetailMutation.LoadStarted)
                loadProduct()
            }
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            when (val result = productsRepository.fetchProduct(ProductId(productId))) {
                is DomainResult.Success -> {
                    dispatch(ProductDetailMutation.Loaded(result.data.toDetailUiModel(moneyTextFormatter)))
                    productViewRecorder.recordView(result.data.toProductView())
                }
                is DomainResult.Failure -> dispatch(
                    ProductDetailMutation.LoadFailed(
                        message = result.error.toUiText(),
                        canRetry = result.error != DataError.NotFound,
                    ),
                )
            }
        }
    }

    private fun dispatch(mutation: ProductDetailMutation) {
        _uiState.update { state -> ProductDetailReducer.reduce(state, mutation) }
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
