package io.droidnest.android_mvi.feature.history.domain.repository

import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory [HistoryRepository] with the Room implementation's behaviour: one entry per product,
 * most recent first, trimmed on save. Pass `initial = null` to simulate a query that has not emitted yet.
 */
class FakeHistoryRepository(initial: List<ViewedProduct>? = emptyList()) : HistoryRepository {

    private val viewedProducts = MutableStateFlow(initial)

    val storedViewedProducts: List<ViewedProduct>
        get() = viewedProducts.value.orEmpty().sortedByDescending { it.viewedAtMillis }

    override fun observeViewedProducts(): Flow<List<ViewedProduct>> =
        viewedProducts.filterNotNull().map { list -> list.sortedByDescending { it.viewedAtMillis } }

    override suspend fun saveViewedProduct(viewedProduct: ViewedProduct, keepLatest: Int) {
        viewedProducts.update { list ->
            (list.orEmpty().filterNot { it.productId == viewedProduct.productId } + viewedProduct)
                .sortedByDescending { it.viewedAtMillis }
                .take(keepLatest)
        }
    }

    override suspend fun deleteViewedProduct(productId: Int) {
        viewedProducts.update { list -> list.orEmpty().filterNot { it.productId == productId } }
    }

    override suspend fun deleteAll() {
        viewedProducts.value = emptyList()
    }
}
