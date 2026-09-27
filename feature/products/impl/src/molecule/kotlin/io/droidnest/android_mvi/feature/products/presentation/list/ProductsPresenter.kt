package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow

/**
 * The products screen as a composable function of its intents: state is local Compose state and
 * `LaunchedEffect` keys decide when loads start and cancel. Every recomposition returns the whole
 * [ProductsUiState]; Molecule turns those returns into a StateFlow.
 */
@Composable
internal fun productsPresenter(
    intents: Flow<ProductsUiIntent>,
    productsRepository: ProductsRepository,
    moneyTextFormatter: MoneyTextFormatter,
): ProductsUiState {
    var content by remember { mutableStateOf<ProductsContentState>(ProductsContentState.Loading) }
    var userMessage by remember { mutableStateOf<UiText?>(null) }
    // Bumping the key restarts the load effect, which cancels a load still in flight.
    var loadRequest by remember { mutableIntStateOf(0) }

    LaunchedEffect(intents) {
        intents.collect { intent ->
            when (intent) {
                ProductsUiIntent.RetryClicked -> {
                    content = ProductsContentState.Loading
                    loadRequest++
                }
                ProductsUiIntent.RefreshPulled -> {
                    content = (content as? ProductsContentState.Success)?.copy(isRefreshing = true) ?: ProductsContentState.Loading
                    loadRequest++
                }
                ProductsUiIntent.UserMessageShown -> userMessage = null
            }
        }
    }

    LaunchedEffect(loadRequest) {
        when (val result = productsRepository.fetchProducts()) {
            is DomainResult.Success -> content = if (result.data.isEmpty()) {
                ProductsContentState.Empty
            } else {
                ProductsContentState.Success(result.data.map { it.toUiModel(moneyTextFormatter) }.toImmutableList(), isRefreshing = false)
            }
            is DomainResult.Failure -> {
                val message = result.error.toUiText()
                val shown = content
                // A failed refresh keeps the products on screen and reports the error as a message.
                if (shown is ProductsContentState.Success) {
                    content = shown.copy(isRefreshing = false)
                    userMessage = message
                } else {
                    content = ProductsContentState.Error(message)
                }
            }
        }
    }

    return ProductsUiState(content = content, userMessage = userMessage)
}
