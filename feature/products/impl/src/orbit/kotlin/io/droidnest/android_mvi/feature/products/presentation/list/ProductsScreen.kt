package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import io.droidnest.android_mvi.core.presentation.text.asString
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@Composable
internal fun ProductsScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val coroutineScope = rememberCoroutineScope()

    // Orbit collects side effects only while the screen is started. The snackbar is shown in its own
    // coroutine and the one on screen is dismissed first, so a newer message replaces it instead of
    // waiting behind it, as the state-held messages of the other flavors do.
    viewModel.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is ProductsSideEffect.ShowMessage -> {
                snackbarHostState.currentSnackbarData?.dismiss()
                coroutineScope.launch { snackbarHostState.showSnackbar(sideEffect.message.asString(resources)) }
            }
        }
    }

    ProductsContent(
        content = uiState.content,
        snackbarHostState = snackbarHostState,
        onRetryClick = { viewModel.onIntent(ProductsUiIntent.RetryClicked) },
        onRefresh = { viewModel.onIntent(ProductsUiIntent.RefreshPulled) },
        onProductClick = onNavigateToProductDetail,
        onHistoryClick = onNavigateToHistory,
        modifier = modifier,
    )
}
