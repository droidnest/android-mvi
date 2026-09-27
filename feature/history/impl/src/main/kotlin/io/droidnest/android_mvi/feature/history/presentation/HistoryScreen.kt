package io.droidnest.android_mvi.feature.history.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.droidnest.android_mvi.core.presentation.theme.AndroidmviTheme
import io.droidnest.android_mvi.feature.history.R
import io.droidnest.android_mvi.feature.history.presentation.model.ViewedProductUiModel
import kotlinx.collections.immutable.persistentListOf
import io.droidnest.android_mvi.core.presentation.R as CoreR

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
        onIntent = viewModel::onIntent,
        onProductClick = onNavigateToProductDetail,
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HistoryContent(
    uiState: HistoryUiState,
    onIntent: (HistoryUiIntent) -> Unit,
    onProductClick: (productId: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.history_title)) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text(stringResource(CoreR.string.common_back))
                    }
                },
                actions = {
                    if (uiState is HistoryUiState.Success) {
                        TextButton(onClick = { onIntent(HistoryUiIntent.ClearAllClicked) }) {
                            Text(stringResource(R.string.history_clear_all))
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            HistoryUiState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            HistoryUiState.Empty -> Box(contentModifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text(text = stringResource(R.string.history_empty), textAlign = TextAlign.Center)
            }
            is HistoryUiState.Success -> LazyColumn(
                modifier = contentModifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = uiState.viewedProducts, key = { it.productId }, contentType = { "viewed_product" }) { viewedProduct ->
                    ViewedProductItem(
                        viewedProduct = viewedProduct,
                        onClick = { onProductClick(viewedProduct.productId) },
                        onRemoveClick = { onIntent(HistoryUiIntent.RemoveClicked(viewedProduct.productId)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ViewedProductItem(
    viewedProduct: ViewedProductUiModel,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val removeDescription = stringResource(R.string.history_remove_description, viewedProduct.title)
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = viewedProduct.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = viewedProduct.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = viewedProduct.price, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = stringResource(R.string.history_viewed_at, viewedProduct.viewedAt),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            TextButton(
                onClick = onRemoveClick,
                modifier = Modifier.semantics { contentDescription = removeDescription },
            ) {
                Text(stringResource(R.string.history_remove))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryContentPreview() {
    AndroidmviTheme {
        HistoryContent(
            uiState = HistoryUiState.Success(
                persistentListOf(
                    ViewedProductUiModel(1, "Essence Mascara Lash Princess", "", "$9.99", "Sep 26, 2026, 3:40 PM"),
                    ViewedProductUiModel(6, "Calvin Klein CK One", "", "$49.99", "Sep 26, 2026, 3:38 PM"),
                ),
            ),
            onIntent = {},
            onProductClick = {},
            onBackClick = {},
        )
    }
}
