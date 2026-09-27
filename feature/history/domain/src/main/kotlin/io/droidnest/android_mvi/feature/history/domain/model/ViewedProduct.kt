package io.droidnest.android_mvi.feature.history.domain.model

import io.droidnest.android_mvi.core.domain.Money

/** A snapshot of a product at the time it was viewed, so history renders offline. */
data class ViewedProduct(
    val productId: Int,
    val title: String,
    val thumbnailUrl: String,
    val price: Money,
    val viewedAtMillis: Long,
)
