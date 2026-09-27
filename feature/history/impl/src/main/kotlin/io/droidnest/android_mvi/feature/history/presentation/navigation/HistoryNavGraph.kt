package io.droidnest.android_mvi.feature.history.presentation.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.droidnest.android_mvi.core.presentation.navigation.dropUnlessResumed
import io.droidnest.android_mvi.feature.history.api.HistoryRoute
import io.droidnest.android_mvi.feature.history.presentation.HistoryScreen

/** Graph entry for [HistoryRoute]; opening a product is a callback the app wires. */
fun NavGraphBuilder.historyScreen(
    onProductClick: (productId: Int) -> Unit,
    onBackClick: () -> Unit,
) {
    composable<HistoryRoute> {
        HistoryScreen(
            onNavigateToProductDetail = dropUnlessResumed(onProductClick),
            onNavigateBack = dropUnlessResumed(block = onBackClick),
        )
    }
}
