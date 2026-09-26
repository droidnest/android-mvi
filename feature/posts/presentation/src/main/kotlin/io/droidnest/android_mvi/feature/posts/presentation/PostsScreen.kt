package io.droidnest.android_mvi.feature.posts.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.droidnest.android_mvi.core.presentation.text.asString
import io.droidnest.android_mvi.core.presentation.theme.AndroidmviTheme
import io.droidnest.android_mvi.feature.posts.presentation.R
import io.droidnest.android_mvi.feature.posts.presentation.model.PostUiModel
import kotlinx.collections.immutable.persistentListOf
import io.droidnest.android_mvi.core.presentation.R as CoreR

@Composable
fun PostsScreen(
    onNavigateToNotes: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    uiState.userMessage?.let { userMessage ->
        val text = userMessage.asString()
        LaunchedEffect(userMessage) {
            snackbarHostState.showSnackbar(text)
            viewModel.userMessageShown()
        }
    }

    PostsContent(
        feed = uiState.feed,
        snackbarHostState = snackbarHostState,
        onRetryClick = viewModel::retry,
        onRefresh = viewModel::refresh,
        onNotesClick = onNavigateToNotes,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsContent(
    feed: PostsFeedState,
    snackbarHostState: SnackbarHostState,
    onRetryClick: () -> Unit,
    onRefresh: () -> Unit,
    onNotesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.posts_title)) },
                actions = {
                    TextButton(onClick = onNotesClick) {
                        Text(stringResource(R.string.posts_open_notes))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (feed) {
            PostsFeedState.Loading -> LoadingState(contentModifier)
            PostsFeedState.Empty -> MessageState(stringResource(R.string.posts_empty), contentModifier)
            is PostsFeedState.Error -> ErrorState(
                message = feed.message.asString(),
                onRetryClick = onRetryClick,
                modifier = contentModifier,
            )
            is PostsFeedState.Success -> PullToRefreshBox(
                isRefreshing = feed.isRefreshing,
                onRefresh = onRefresh,
                modifier = contentModifier,
            ) {
                PostList(feed)
            }
        }
    }
}

@Composable
private fun PostList(feed: PostsFeedState.Success, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = feed.posts, key = { it.id }, contentType = { "post" }) { post ->
            PostItem(post)
        }
    }
}

@Composable
private fun PostItem(post: PostUiModel, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = post.title, style = MaterialTheme.typography.titleMedium)
            Text(text = post.bodyPreview, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MessageState(message: String, modifier: Modifier = Modifier) {
    Box(modifier.padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text = message, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ErrorState(message: String, onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message, textAlign = TextAlign.Center)
        Button(onClick = onRetryClick) {
            Text(stringResource(CoreR.string.common_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PostsContentPreview() {
    AndroidmviTheme {
        PostsContent(
            feed = PostsFeedState.Success(
                posts = persistentListOf(
                    PostUiModel(id = 1, title = "Hello UDF", bodyPreview = "Events up, state down"),
                    PostUiModel(id = 2, title = "Clean Architecture", bodyPreview = "Domain has no Android imports"),
                ),
                isRefreshing = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onRetryClick = {},
            onRefresh = {},
            onNotesClick = {},
        )
    }
}
