package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.droidnest.android_mvi.core.domain.DomainResult
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.presentation.text.toUiText
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.repository.ProductsRepository
import io.droidnest.android_mvi.feature.products.presentation.mapper.toUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer
import javax.inject.Inject

/**
 * Orbit owns the state and the side-effect channel: each intent is an `intent { }` block that
 * `reduce`s state and posts one-off messages with `postSideEffect`. The first load is the
 * container's `onCreate`, run the first time the screen reads the container.
 */
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val moneyTextFormatter: MoneyTextFormatter,
) : ViewModel(), OrbitContainerHost<ProductsUiState, ProductsUiState, ProductsSideEffect> {

    override val container = orbitContainer<ProductsUiState, ProductsSideEffect>(ProductsUiState()) { loadProducts() }

    private var loadJob: Job? = null

    fun onIntent(intent: ProductsUiIntent) {
        when (intent) {
            ProductsUiIntent.RetryClicked -> retry()
            ProductsUiIntent.RefreshPulled -> refresh()
        }
    }

    private fun retry() = relaunchLoad {
        reduce { state.copy(content = ProductsContentState.Loading) }
        loadProducts()
    }

    private fun refresh() = relaunchLoad {
        reduce {
            val content = state.content
            state.copy(content = if (content is ProductsContentState.Success) content.copy(isRefreshing = true) else ProductsContentState.Loading)
        }
        loadProducts()
    }

    /** A new load replaces the one in flight, so a slow earlier response cannot overwrite a newer one. */
    private fun relaunchLoad(block: suspend Syntax<ProductsUiState, ProductsSideEffect>.() -> Unit) {
        loadJob?.cancel()
        loadJob = intent(transformer = block)
    }

    private suspend fun Syntax<ProductsUiState, ProductsSideEffect>.loadProducts() {
        when (val result = productsRepository.fetchProducts()) {
            is DomainResult.Success -> reduce { state.copy(content = result.data.toContentState()) }
            is DomainResult.Failure -> onProductsFailed(result.error.toUiText())
        }
    }

    private fun List<Product>.toContentState(): ProductsContentState = if (isEmpty()) {
        ProductsContentState.Empty
    } else {
        ProductsContentState.Success(map { it.toUiModel(moneyTextFormatter) }.toImmutableList(), isRefreshing = false)
    }

    /** A failed refresh keeps the products on screen and reports the error as a side effect. */
    private suspend fun Syntax<ProductsUiState, ProductsSideEffect>.onProductsFailed(message: UiText) {
        val content = state.content
        if (content is ProductsContentState.Success) {
            reduce { state.copy(content = content.copy(isRefreshing = false)) }
            postSideEffect(ProductsSideEffect.ShowMessage(message))
        } else {
            reduce { state.copy(content = ProductsContentState.Error(message)) }
        }
    }
}
