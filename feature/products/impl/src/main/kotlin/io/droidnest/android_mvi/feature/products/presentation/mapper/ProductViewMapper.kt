package io.droidnest.android_mvi.feature.products.presentation.mapper

import io.droidnest.android_mvi.feature.history.api.ProductView
import io.droidnest.android_mvi.feature.products.domain.model.Product

fun Product.toProductView(): ProductView = ProductView(
    productId = id.value,
    title = title,
    thumbnailUrl = thumbnailUrl,
    price = price,
)
