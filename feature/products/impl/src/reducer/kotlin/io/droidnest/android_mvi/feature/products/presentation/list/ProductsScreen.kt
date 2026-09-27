package io.droidnest.android_mvi.feature.products.presentation.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

    uiState.userMessage?.let { userMessage ->
        val text = userMessage.asString()
        LaunchedEffect(userMessage) {
            snackbarHostState.showSnackbar(text)
            viewModel.onIntent(ProductsUiIntent.UserMessageShown)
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
