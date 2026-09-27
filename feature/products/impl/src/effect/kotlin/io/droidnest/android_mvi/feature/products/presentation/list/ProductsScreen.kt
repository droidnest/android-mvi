package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.collectLatest
import io.droidnest.android_mvi.core.presentation.text.asString

@Composable
internal fun ProductsScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Effects are collected only while started; one sent while stopped waits in the channel buffer.
    // collectLatest cancels the snackbar on screen when a newer message arrives, so messages replace
    // each other instead of queueing, as the state-held messages of the other flavors do.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collectLatest { effect ->
                when (effect) {
                    is ProductsUiEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
                }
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
