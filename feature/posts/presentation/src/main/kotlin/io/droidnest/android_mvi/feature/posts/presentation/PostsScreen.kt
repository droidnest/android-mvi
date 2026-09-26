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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.droidnest.android_mvi.core.presentation.mvi.CollectEffects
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
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            PostsEffect.NavigateToNotes -> onNavigateToNotes()
            is PostsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
        }
    }

    PostsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsContent(
    state: PostsUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (PostsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.posts_title)) },
                actions = {
                    TextButton(onClick = { onIntent(PostsIntent.OpenNotesClicked) }) {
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
        when (state) {
            PostsUiState.Loading -> LoadingState(contentModifier)
            PostsUiState.Empty -> MessageState(stringResource(R.string.posts_empty), contentModifier)
            is PostsUiState.Error -> ErrorState(
                message = state.message.asString(),
                onRetryClick = { onIntent(PostsIntent.RetryClicked) },
                modifier = contentModifier,
            )
            is PostsUiState.Content -> PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onIntent(PostsIntent.RefreshPulled) },
                modifier = contentModifier,
            ) {
                PostList(state)
            }
        }
    }
}

@Composable
private fun PostList(state: PostsUiState.Content, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = state.posts, key = { it.id }, contentType = { "post" }) { post ->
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
            state = PostsUiState.Content(
                posts = persistentListOf(
                    PostUiModel(id = 1, title = "Hello MVI", bodyPreview = "Intent → State → Effect"),
                    PostUiModel(id = 2, title = "Clean Architecture", bodyPreview = "Domain has no Android imports"),
                ),
                isRefreshing = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
