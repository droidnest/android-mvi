package io.droidnest.android_mvi.feature.history.presentation.mapper

import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.core.presentation.format.MoneyTextFormatter
import io.droidnest.android_mvi.feature.history.domain.model.ViewedProduct
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel

fun ViewedProduct.toUiModel(
    moneyTextFormatter: MoneyTextFormatter,
    dateTimeTextFormatter: DateTimeTextFormatter,
): ViewedProductUiModel = ViewedProductUiModel(
    productId = productId,
    title = title,
    thumbnailUrl = thumbnailUrl,
    price = moneyTextFormatter.format(price),
    viewedAt = dateTimeTextFormatter.format(viewedAtMillis),
)
