package io.droidnest.android_mvi.feature.history.data.mapper

import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.history.data.local.entity.ViewedProductEntity
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct

fun ViewedProductEntity.toDomain(): ViewedProduct = ViewedProduct(
    productId = productId,
    title = title,
    thumbnailUrl = thumbnailUrl,
    price = Money(priceCents),
    viewedAtMillis = viewedAtMillis,
)

fun ViewedProduct.toEntity(): ViewedProductEntity = ViewedProductEntity(
    productId = productId,
    title = title,
    thumbnailUrl = thumbnailUrl,
    priceCents = price.cents,
    viewedAtMillis = viewedAtMillis,
)
