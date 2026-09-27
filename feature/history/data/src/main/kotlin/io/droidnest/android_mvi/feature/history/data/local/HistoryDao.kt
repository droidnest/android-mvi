package io.droidnest.android_mvi.feature.history.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import io.droidnest.android_mvi.feature.history.data.local.entity.ViewedProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class HistoryDao {

    @Query("SELECT * FROM viewed_products ORDER BY viewed_at DESC")
    abstract fun observeAll(): Flow<List<ViewedProductEntity>>

    @Upsert
    abstract suspend fun upsert(viewedProduct: ViewedProductEntity)

    @Query(
        "DELETE FROM viewed_products WHERE product_id NOT IN " +
            "(SELECT product_id FROM viewed_products ORDER BY viewed_at DESC LIMIT :keepLatest)",
    )
    abstract suspend fun deleteAllButLatest(keepLatest: Int)

    @Query("DELETE FROM viewed_products WHERE product_id = :productId")
    abstract suspend fun deleteByProductId(productId: Int)

    @Query("DELETE FROM viewed_products")
    abstract suspend fun deleteAll()

    /** Saves and trims atomically, so observers never see more than [keepLatest] rows. */
    @Transaction
    open suspend fun upsertAndTrim(viewedProduct: ViewedProductEntity, keepLatest: Int) {
        upsert(viewedProduct)
        deleteAllButLatest(keepLatest)
    }
}
