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
import io.droidnest.android_mvi.feature.history.domain.usecase.RecordProductViewUseCase
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toDetailUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The route argument arrives through assisted injection, so tests build the ViewModel with a plain
 * `productId`. A product counts as viewed once it has loaded, so failed loads never reach history.
 */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted private val productId: Int,
    private val productsRepository: ProductsRepository,
    private val recordProductViewUseCase: RecordProductViewUseCase,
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
                _uiState.value = ProductDetailUiState.Loading
                loadProduct()
            }
        }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            when (val result = productsRepository.fetchProduct(ProductId(productId))) {
                is DomainResult.Success -> onProductLoaded(result.data)
                is DomainResult.Failure -> _uiState.value = ProductDetailUiState.Error(
                    message = result.error.toUiText(),
                    canRetry = result.error != DataError.NotFound,
                )
            }
        }
    }

    private suspend fun onProductLoaded(product: Product) {
        _uiState.value = ProductDetailUiState.Success(product.toDetailUiModel(moneyTextFormatter))
        recordProductViewUseCase(
            productId = product.id.value,
            title = product.title,
            thumbnailUrl = product.thumbnailUrl,
            price = product.price,
        )
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
