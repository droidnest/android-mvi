package io.droidnest.android_mvi.feature.products.data.mapper

import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.products.data.remote.dto.ProductDto
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.model.ProductId
import java.math.BigDecimal
import java.math.RoundingMode

fun ProductDto.toDomain(): Product = Product(
    id = ProductId(id),
    title = title.trim(),
    description = description.trim(),
    category = category,
    brand = brand?.takeIf { it.isNotBlank() },
    price = price.toMoney(),
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    thumbnailUrl = thumbnail,
    imageUrls = images,
)

/** The API sends dollars as a JSON number; BigDecimal avoids binary rounding (9.99 → 999 cents, not 998). */
internal fun Double.toMoney(): Money =
    Money(BigDecimal.valueOf(this).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact())
