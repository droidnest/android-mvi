package io.droidnest.android_mvi.feature.products.presentation.list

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.droidnest.android_mvi.core.presentation.text.asString
import io.droidnest.android_mvi.core.presentation.theme.AndroidmviTheme
import io.droidnest.android_mvi.feature.products.R
import io.droidnest.android_mvi.feature.products.presentation.model.ProductUiModel
import kotlinx.collections.immutable.persistentListOf
import io.droidnest.android_mvi.core.presentation.R as CoreR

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
        onIntent = viewModel::onIntent,
        onProductClick = onNavigateToProductDetail,
        onHistoryClick = onNavigateToHistory,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductsContent(
    content: ProductsContentState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ProductsUiIntent) -> Unit,
    onProductClick: (productId: Int) -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.products_title)) },
                actions = {
                    TextButton(onClick = onHistoryClick) {
                        Text(stringResource(R.string.products_open_history))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (content) {
            ProductsContentState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            ProductsContentState.Empty -> MessageState(
                message = stringResource(R.string.products_empty),
                actionLabel = stringResource(R.string.products_refresh),
                onActionClick = { onIntent(ProductsUiIntent.RefreshPulled) },
                modifier = contentModifier,
            )
            is ProductsContentState.Error -> MessageState(
                message = content.message.asString(),
                actionLabel = stringResource(CoreR.string.common_retry),
                onActionClick = { onIntent(ProductsUiIntent.RetryClicked) },
                modifier = contentModifier,
            )
            is ProductsContentState.Success -> PullToRefreshBox(
                isRefreshing = content.isRefreshing,
                onRefresh = { onIntent(ProductsUiIntent.RefreshPulled) },
                modifier = contentModifier,
            ) {
                ProductList(products = content, onProductClick = onProductClick)
            }
        }
    }
}

@Composable
private fun ProductList(
    products: ProductsContentState.Success,
    onProductClick: (productId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = products.products, key = { it.id }, contentType = { "product" }) { product ->
            ProductItem(product = product, onClick = { onProductClick(product.id) })
        }
    }
}

@Composable
private fun ProductItem(product: ProductUiModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = product.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = product.subtitle, style = MaterialTheme.typography.bodySmall)
                Text(text = stringResource(R.string.products_rating, product.rating), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = product.price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun MessageState(
    message: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message, textAlign = TextAlign.Center)
        Button(onClick = onActionClick) {
            Text(actionLabel)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductsContentPreview() {
    AndroidmviTheme {
        ProductsContent(
            content = ProductsContentState.Success(
                products = persistentListOf(
                    ProductUiModel(1, "Essence Mascara Lash Princess", "Essence", "$9.99", "2.6", ""),
                    ProductUiModel(2, "Eyeshadow Palette with Mirror", "Glamour Beauty", "$19.99", "2.9", ""),
                ),
                isRefreshing = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
            onProductClick = {},
            onHistoryClick = {},
        )
    }
}
