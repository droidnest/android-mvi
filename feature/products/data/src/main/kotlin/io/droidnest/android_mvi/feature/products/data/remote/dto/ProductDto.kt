package io.droidnest.android_mvi.feature.products.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Only the fields the app uses; `brand` is absent on some products (e.g. groceries). */
@Serializable
data class ProductDto(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String = "",
    @SerialName("category") val category: String = "",
    @SerialName("brand") val brand: String? = null,
    @SerialName("price") val price: Double,
    @SerialName("discountPercentage") val discountPercentage: Double = 0.0,
    @SerialName("rating") val rating: Double = 0.0,
    @SerialName("stock") val stock: Int = 0,
    @SerialName("thumbnail") val thumbnail: String = "",
    @SerialName("images") val images: List<String> = emptyList(),
)
