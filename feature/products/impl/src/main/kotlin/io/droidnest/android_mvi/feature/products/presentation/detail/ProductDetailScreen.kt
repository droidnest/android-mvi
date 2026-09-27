package io.droidnest.android_mvi.feature.products.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.presentation.text.asString
import io.droidnest.android_mvi.core.presentation.theme.AndroidmviTheme
import io.droidnest.android_mvi.feature.products.R
import io.droidnest.android_mvi.feature.products.presentation.model.ProductDetailUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import io.droidnest.android_mvi.core.presentation.R as CoreR

@Composable
internal fun ProductDetailScreen(
    productId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = hiltViewModel<ProductDetailViewModel, ProductDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(productId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProductDetailContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductDetailContent(
    uiState: ProductDetailUiState,
    onIntent: (ProductDetailUiIntent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.products_detail_title)) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text(stringResource(CoreR.string.common_back))
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            ProductDetailUiState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is ProductDetailUiState.Success -> ProductDetailBody(uiState.product, contentModifier)
            is ProductDetailUiState.Error -> ProductDetailError(
                error = uiState,
                onRetryClick = { onIntent(ProductDetailUiIntent.RetryClicked) },
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ProductDetailBody(product: ProductDetailUiModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        ProductImages(title = product.title, imageUrls = product.imageUrls)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = product.title, style = MaterialTheme.typography.headlineSmall)
            Text(text = product.subtitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            PriceRow(price = product.price, discount = product.discount)
            Text(text = stringResource(R.string.products_rating, product.rating), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = product.stock.asString(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (product.isInStock) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            )
            Text(text = product.description, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ProductImages(title: String, imageUrls: ImmutableList<String>, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { imageUrls.size })
    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp),
    ) { page ->
        AsyncImage(
            model = imageUrls[page],
            contentDescription = stringResource(R.string.products_image_description, title, page + 1, imageUrls.size),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PriceRow(price: String, discount: UiText?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = price, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        if (discount != null) {
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.small) {
                Text(
                    text = discount.asString(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun ProductDetailError(error: ProductDetailUiState.Error, onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = error.message.asString(), textAlign = TextAlign.Center)
        if (error.canRetry) {
            Button(onClick = onRetryClick) {
                Text(stringResource(CoreR.string.common_retry))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailContentPreview() {
    AndroidmviTheme {
        ProductDetailContent(
            uiState = ProductDetailUiState.Success(
                ProductDetailUiModel(
                    id = 1,
                    title = "Essence Mascara Lash Princess",
                    subtitle = "Essence",
                    description = "A popular mascara known for its volumizing and lengthening effects.",
                    price = "$9.99",
                    discount = UiText(R.string.products_discount, listOf(10)),
                    rating = "2.6",
                    stock = UiText(R.string.products_in_stock, listOf(99)),
                    isInStock = true,
                    imageUrls = persistentListOf(""),
                ),
            ),
            onIntent = {},
            onBackClick = {},
        )
    }
}
