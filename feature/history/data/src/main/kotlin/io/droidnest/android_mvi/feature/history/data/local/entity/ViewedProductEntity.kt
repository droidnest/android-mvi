package io.droidnest.android_mvi.feature.history.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Keyed by product id, so viewing a product again replaces its row instead of adding one. */
@Entity(
    tableName = "viewed_products",
    indices = [Index(value = ["viewed_at"])],
)
data class ViewedProductEntity(
    @PrimaryKey @ColumnInfo(name = "product_id") val productId: Int,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "thumbnail_url") val thumbnailUrl: String,
    @ColumnInfo(name = "price_cents") val priceCents: Long,
    @ColumnInfo(name = "viewed_at") val viewedAtMillis: Long,
)
