package io.droidnest.android_mvi.feature.products.presentation.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.droidnest.android_mvi.core.presentation.navigation.dropUnlessResumed
import io.droidnest.android_mvi.feature.products.api.ProductDetailRoute
import io.droidnest.android_mvi.feature.products.api.ProductsRoute
import io.droidnest.android_mvi.feature.products.presentation.detail.ProductDetailScreen
import io.droidnest.android_mvi.feature.products.presentation.list.ProductsScreen

/** Graph entries for the routes declared in `:feature:products:api`; every exit is a callback the app wires. */
fun NavGraphBuilder.productsScreen(
    onProductClick: (productId: Int) -> Unit,
    onHistoryClick: () -> Unit,
) {
    composable<ProductsRoute> {
        ProductsScreen(
            onNavigateToProductDetail = dropUnlessResumed(onProductClick),
            onNavigateToHistory = dropUnlessResumed(block = onHistoryClick),
        )
    }
}

fun NavGraphBuilder.productDetailScreen(onBackClick: () -> Unit) {
    composable<ProductDetailRoute> { backStackEntry ->
        val route: ProductDetailRoute = backStackEntry.toRoute()
        ProductDetailScreen(productId = route.productId, onNavigateBack = dropUnlessResumed(block = onBackClick))
    }
}
