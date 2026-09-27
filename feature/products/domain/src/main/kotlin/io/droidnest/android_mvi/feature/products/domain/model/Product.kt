package io.droidnest.android_mvi.feature.products.domain.model

import io.droidnest.android_mvi.core.domain.Money

data class Product(
    val id: ProductId,
    val title: String,
    val description: String,
    val category: String,
    val brand: String?,
    val price: Money,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val thumbnailUrl: String,
    val imageUrls: List<String>,
) {
    val isInStock: Boolean
        get() = stock > 0
}
