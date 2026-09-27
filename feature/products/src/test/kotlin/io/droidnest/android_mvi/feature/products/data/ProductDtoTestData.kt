package io.droidnest.android_mvi.feature.products.data

import io.droidnest.android_mvi.feature.products.data.remote.dto.ProductDto

fun aProductDto(
    id: Int = 1,
    title: String = "product $id",
    description: String = "description $id",
    category: String = "beauty",
    brand: String? = "Essence",
    price: Double = 9.99,
    discountPercentage: Double = 10.48,
    rating: Double = 4.56,
    stock: Int = 5,
    thumbnail: String = "https://cdn.test/$id/thumbnail.webp",
    images: List<String> = listOf("https://cdn.test/$id/1.webp"),
) = ProductDto(id, title, description, category, brand, price, discountPercentage, rating, stock, thumbnail, images)
