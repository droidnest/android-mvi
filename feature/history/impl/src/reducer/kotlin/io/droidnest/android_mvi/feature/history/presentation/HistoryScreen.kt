package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun HistoryScreen(
    onNavigateToProductDetail: (productId: Int) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryContent(
        uiState = uiState,
        onRemoveClick = { productId -> viewModel.onIntent(HistoryUiIntent.RemoveClicked(productId)) },
        onClearAllClick = { viewModel.onIntent(HistoryUiIntent.ClearAllClicked) },
        onProductClick = onNavigateToProductDetail,
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}
