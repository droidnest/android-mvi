package io.droidnest.android_mvi.feature.history.api

import io.droidnest.android_mvi.core.domain.Money

/** What another feature reports when a product is opened; history keeps it as an offline snapshot. */
data class ProductView(
    val productId: Int,
    val title: String,
    val thumbnailUrl: String,
    val price: Money,
)
