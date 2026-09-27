package io.droidnest.android_mvi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.droidnest.android_mvi.feature.history.presentation.HistoryRoute
import io.droidnest.android_mvi.feature.history.presentation.HistoryScreen
import io.droidnest.android_mvi.feature.products.presentation.detail.ProductDetailRoute
import io.droidnest.android_mvi.feature.products.presentation.detail.ProductDetailScreen
import io.droidnest.android_mvi.feature.products.presentation.list.ProductsRoute
import io.droidnest.android_mvi.feature.products.presentation.list.ProductsScreen

/** Features never import each other's screens: every cross-feature hop is wired here. */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navigateToProductDetail = { productId: Int -> navController.navigate(ProductDetailRoute(productId)) }
    NavHost(navController = navController, startDestination = ProductsRoute, modifier = modifier) {
        composable<ProductsRoute> {
            ProductsScreen(
                onNavigateToProductDetail = navigateToProductDetail,
                onNavigateToHistory = { navController.navigate(HistoryRoute) },
            )
        }
        composable<ProductDetailRoute> { backStackEntry ->
            val route: ProductDetailRoute = backStackEntry.toRoute()
            ProductDetailScreen(productId = route.productId, onNavigateBack = { navController.popBackStack() })
        }
        composable<HistoryRoute> {
            HistoryScreen(
                onNavigateToProductDetail = navigateToProductDetail,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
