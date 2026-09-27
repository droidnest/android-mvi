package io.droidnest.android_mvi.feature.products.presentation.mapper

import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import java.math.BigDecimal
import java.math.RoundingMode

fun Product.toUiModel(moneyTextFormatter: MoneyTextFormatter): ProductUiModel = ProductUiModel(
    id = id.value,
    title = title,
    subtitle = subtitle(),
    price = moneyTextFormatter.format(price),
    rating = rating.toRatingText(),
    thumbnailUrl = thumbnailUrl,
)

/** The brand when there is one (groceries have none), otherwise the category. */
internal fun Product.subtitle(): String = brand ?: category.replaceFirstChar { it.uppercaseChar() }

/** One decimal, locale-independent, e.g. 4.56 → "4.6". */
internal fun Double.toRatingText(): String = BigDecimal.valueOf(this).setScale(1, RoundingMode.HALF_UP).toPlainString()
