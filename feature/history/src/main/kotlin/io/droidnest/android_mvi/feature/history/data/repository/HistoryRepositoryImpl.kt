package io.droidnest.android_mvi.feature.history.data.repository

import io.droidnest.android_mvi.feature.history.data.local.HistoryDao
import io.droidnest.android_mvi.feature.history.data.mapper.toDomain
import io.droidnest.android_mvi.feature.history.data.mapper.toEntity
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room is main-safe: suspend DAO calls and Flow queries run on Room's own executors. */
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
) : HistoryRepository {

    override fun observeViewedProducts(): Flow<List<ViewedProduct>> =
        historyDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun saveViewedProduct(viewedProduct: ViewedProduct, keepLatest: Int) {
        historyDao.upsertAndTrim(viewedProduct.toEntity(), keepLatest)
    }

    override suspend fun deleteViewedProduct(productId: Int) {
        historyDao.deleteByProductId(productId)
    }

    override suspend fun deleteAll() {
        historyDao.deleteAll()
    }
}
