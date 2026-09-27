package io.droidnest.android_mvi.feature.products.api

import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import kotlinx.serialization.Serializable

@Serializable
data object ProductsRoute

@Serializable
data class ProductDetailRoute(val productId: Int)

fun NavController.navigateToProductDetail(productId: Int, builder: NavOptionsBuilder.() -> Unit = {}) =
    navigate(ProductDetailRoute(productId), builder)
