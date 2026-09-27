package io.droidnest.android_mvi.feature.history.domain.repository

import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    /** Emits the viewed products, most recent first, and again on every change. */
    fun observeViewedProducts(): Flow<List<ViewedProduct>>

    /** Stores [viewedProduct], replacing an earlier view of the same product, then keeps only the [keepLatest] most recent. */
    suspend fun saveViewedProduct(viewedProduct: ViewedProduct, keepLatest: Int)

    suspend fun deleteViewedProduct(productId: Int)

    suspend fun deleteAll()
}
