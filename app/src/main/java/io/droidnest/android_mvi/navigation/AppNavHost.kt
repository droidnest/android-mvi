package io.droidnest.android_mvi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import io.droidnest.android_mvi.feature.history.api.navigateToHistory
import io.droidnest.android_mvi.feature.history.presentation.navigation.historyScreen
import io.droidnest.android_mvi.feature.products.api.ProductsRoute
import io.droidnest.android_mvi.feature.products.api.navigateToProductDetail
import io.droidnest.android_mvi.feature.products.presentation.navigation.productDetailScreen
import io.droidnest.android_mvi.feature.products.presentation.navigation.productsScreen

/**
 * Routes and `navigateTo…` come from each feature's `:api`, graph entries from its `:impl`; every
 * cross-feature hop is wired here. Back uses `navigateUp`, which never pops the start destination into an empty host.
 */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ProductsRoute, modifier = modifier) {
        productsScreen(
            onProductClick = { productId -> navController.navigateToProductDetail(productId) },
            onHistoryClick = { navController.navigateToHistory() },
        )
        productDetailScreen(onBackClick = { navController.navigateUp() })
        historyScreen(
            onProductClick = { productId -> navController.navigateToProductDetail(productId) },
            onBackClick = { navController.navigateUp() },
        )
    }
}
