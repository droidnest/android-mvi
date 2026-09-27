package io.droidnest.android_mvi.feature.products.presentation.mapper

import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.presentation.R
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel
import kotlinx.collections.immutable.toImmutableList
import kotlin.math.roundToInt

fun Product.toDetailUiModel(moneyTextFormatter: MoneyTextFormatter): ProductDetailUiModel = ProductDetailUiModel(
    id = id.value,
    title = title,
    subtitle = subtitle(),
    description = description,
    price = moneyTextFormatter.format(price),
    discount = discountText(),
    rating = rating.toRatingText(),
    stock = if (isInStock) UiText(R.string.products_in_stock, listOf(stock)) else UiText(R.string.products_out_of_stock),
    isInStock = isInStock,
    imageUrls = imageUrls.ifEmpty { listOf(thumbnailUrl) }.toImmutableList(),
)

/** A discount that rounds to 0 % is not worth a badge. */
private fun Product.discountText(): UiText? {
    val percent = discountPercentage.roundToInt()
    return if (percent > 0) UiText(R.string.products_discount, listOf(percent)) else null
}
