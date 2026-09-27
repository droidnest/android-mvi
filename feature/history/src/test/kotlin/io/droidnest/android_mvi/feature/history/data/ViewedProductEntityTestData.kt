package io.droidnest.android_mvi.feature.history.data

import io.droidnest.android_mvi.feature.history.data.local.entity.ViewedProductEntity

fun aViewedProductEntity(
    productId: Int = 1,
    title: String = "product $productId",
    thumbnailUrl: String = "https://cdn.test/$productId/thumbnail.webp",
    priceCents: Long = 999,
    viewedAtMillis: Long = 1_000L * productId,
) = ViewedProductEntity(productId, title, thumbnailUrl, priceCents, viewedAtMillis)
