package io.droidnest.android_mvi.feature.history.data.local

import io.droidnest.android_mvi.feature.history.data.local.entity.ViewedProductEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Implements the DAO's queries in memory; the real `upsertAndTrim` composes them as in Room. */
class FakeHistoryDao : HistoryDao() {

    private val rows = MutableStateFlow<List<ViewedProductEntity>>(emptyList())

    val storedRows: List<ViewedProductEntity>
        get() = rows.value.sortedByDescending { it.viewedAtMillis }

    override fun observeAll(): Flow<List<ViewedProductEntity>> =
        rows.map { list -> list.sortedByDescending { it.viewedAtMillis } }

    override suspend fun upsert(viewedProduct: ViewedProductEntity) {
        rows.update { list -> list.filterNot { it.productId == viewedProduct.productId } + viewedProduct }
    }

    override suspend fun deleteAllButLatest(keepLatest: Int) {
        rows.update { list -> list.sortedByDescending { it.viewedAtMillis }.take(keepLatest) }
    }

    override suspend fun deleteByProductId(productId: Int) {
        rows.update { list -> list.filterNot { it.productId == productId } }
    }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}
