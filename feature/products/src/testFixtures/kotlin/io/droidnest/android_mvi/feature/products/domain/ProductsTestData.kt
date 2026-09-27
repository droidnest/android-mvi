package io.droidnest.android_mvi.feature.products.domain

import io.droidnest.android_mvi.core.domain.Money
import io.droidnest.android_mvi.feature.products.domain.model.Product
import io.droidnest.android_mvi.feature.products.domain.model.ProductId

fun aProduct(
    id: Int = 1,
    title: String = "product $id",
    description: String = "description $id",
    category: String = "beauty",
    brand: String? = "Essence",
    price: Money = Money(999),
    discountPercentage: Double = 10.48,
    rating: Double = 4.56,
    stock: Int = 5,
    thumbnailUrl: String = "https://cdn.test/$id/thumbnail.webp",
    imageUrls: List<String> = listOf("https://cdn.test/$id/1.webp"),
) = Product(ProductId(id), title, description, category, brand, price, discountPercentage, rating, stock, thumbnailUrl, imageUrls)
