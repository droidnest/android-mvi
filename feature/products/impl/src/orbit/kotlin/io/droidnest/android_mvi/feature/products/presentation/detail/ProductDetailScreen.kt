package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
internal fun ProductDetailScreen(
    productId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = hiltViewModel<ProductDetailViewModel, ProductDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(productId) },
    ),
) {
    val uiState by viewModel.collectAsState()

    ProductDetailContent(
        uiState = uiState,
        onRetryClick = { viewModel.onIntent(ProductDetailUiIntent.RetryClicked) },
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}
