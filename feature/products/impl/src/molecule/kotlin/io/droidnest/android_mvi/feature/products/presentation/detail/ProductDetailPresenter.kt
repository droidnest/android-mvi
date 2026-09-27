package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.droidnest.android_mvi.core.domain.DataError
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.history.api.ProductViewRecorder
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toDetailUiModel
import io.droidnest.android_mvi.feature.products.presentation.mapper.toProductView
import kotlinx.coroutines.flow.Flow

/** A product counts as viewed once it has loaded, so failed loads are never recorded. */
@Composable
internal fun productDetailPresenter(
    productId: Int,
    intents: Flow<ProductDetailUiIntent>,
    productsRepository: ProductsRepository,
    productViewRecorder: ProductViewRecorder,
    moneyTextFormatter: MoneyTextFormatter,
): ProductDetailUiState {
    var uiState by remember { mutableStateOf<ProductDetailUiState>(ProductDetailUiState.Loading) }
    var loadRequest by remember { mutableIntStateOf(0) }

    LaunchedEffect(intents) {
        intents.collect { intent ->
            when (intent) {
                ProductDetailUiIntent.RetryClicked -> {
                    uiState = ProductDetailUiState.Loading
                    loadRequest++
                }
            }
        }
    }

    LaunchedEffect(loadRequest) {
        when (val result = productsRepository.fetchProduct(ProductId(productId))) {
            is DomainResult.Success -> {
                uiState = ProductDetailUiState.Success(result.data.toDetailUiModel(moneyTextFormatter))
                productViewRecorder.recordView(result.data.toProductView())
            }
            is DomainResult.Failure -> uiState = ProductDetailUiState.Error(
                message = result.error.toUiText(),
                canRetry = result.error != DataError.NotFound,
            )
        }
    }

    return uiState
}
