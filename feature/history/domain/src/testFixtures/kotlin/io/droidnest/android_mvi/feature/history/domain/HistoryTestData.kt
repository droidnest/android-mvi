package io.droidnest.android_mvi.feature.history.domain

import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct

fun aViewedProduct(
    productId: Int = 1,
    title: String = "product $productId",
    thumbnailUrl: String = "https://cdn.test/$productId/thumbnail.webp",
    price: Money = Money(999),
    viewedAtMillis: Long = 1_000L * productId,
) = ViewedProduct(productId, title, thumbnailUrl, price, viewedAtMillis)
