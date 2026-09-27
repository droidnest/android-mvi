package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.lifecycle.ViewModel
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
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** No one-off messages on this screen, so the side-effect type is `Nothing`. */
@HiltViewModel(assistedFactory = ProductDetailViewModel.Factory::class)
class ProductDetailViewModel @AssistedInject constructor(
    @Assisted private val productId: Int,
    private val productsRepository: ProductsRepository,
    private val productViewRecorder: ProductViewRecorder,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel(), OrbitContainerHost<ProductDetailUiState, ProductDetailUiState, Nothing> {

    override val container = orbitContainer<ProductDetailUiState, Nothing>(ProductDetailUiState.Loading) { loadProduct() }

    fun onIntent(intent: ProductDetailUiIntent) {
        when (intent) {
            ProductDetailUiIntent.RetryClicked -> retry()
        }
    }

    private fun retry() {
        intent {
            reduce { ProductDetailUiState.Loading }
            loadProduct()
        }
    }

    private suspend fun Syntax<ProductDetailUiState, Nothing>.loadProduct() {
        when (val result = productsRepository.fetchProduct(ProductId(productId))) {
            is DomainResult.Success -> {
                reduce { ProductDetailUiState.Success(result.data.toDetailUiModel(moneyTextFormatter)) }
                productViewRecorder.recordView(result.data.toProductView())
            }
            is DomainResult.Failure -> reduce {
                ProductDetailUiState.Error(message = result.error.toUiText(), canRetry = result.error != DataError.NotFound)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(productId: Int): ProductDetailViewModel
    }
}
