package io.droidnest.android_mvi.feature.notes.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.droidnest.android_mvi.core.presentation.text.UiText
import io.droidnest.android_mvi.core.presentation.text.asString
import io.droidnest.android_mvi.core.presentation.theme.AndroidmviTheme
import io.droidnest.android_mvi.feature.notes.presentation.R
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel
import kotlinx.collections.immutable.persistentListOf
import io.droidnest.android_mvi.core.presentation.R as CoreR

@Composable
fun NotesScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotesViewModel = hiltViewModel(),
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

    NotesContent(
        uiState = uiState,
        draftTitle = viewModel.draftTitle,
        snackbarHostState = snackbarHostState,
        onDraftTitleChange = viewModel::onDraftTitleChange,
        onAddNoteClick = viewModel::addNote,
        onDeleteNoteClick = viewModel::deleteNote,
        onBackClick = onNavigateBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesContent(
    uiState: NotesUiState,
    draftTitle: String,
    snackbarHostState: SnackbarHostState,
    onDraftTitleChange: (String) -> Unit,
    onAddNoteClick: () -> Unit,
    onDeleteNoteClick: (Long) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.notes_title)) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text(stringResource(CoreR.string.common_back))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NoteInput(
                draftTitle = draftTitle,
                draftError = uiState.draftError,
                onDraftTitleChange = onDraftTitleChange,
                onAddNoteClick = onAddNoteClick,
                modifier = Modifier.padding(16.dp),
            )
            NotesList(listState = uiState.notes, onDeleteNoteClick = onDeleteNoteClick, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun NoteInput(
    draftTitle: String,
    draftError: UiText?,
    onDraftTitleChange: (String) -> Unit,
    onAddNoteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        OutlinedTextField(
            value = draftTitle,
            onValueChange = onDraftTitleChange,
            label = { Text(stringResource(R.string.notes_input_label)) },
            isError = draftError != null,
            supportingText = draftError?.let { error -> { Text(error.asString()) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onAddNoteClick() }),
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = onAddNoteClick,
            enabled = draftTitle.isNotBlank(),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.notes_add))
        }
    }
}

@Composable
private fun NotesList(listState: NotesListState, onDeleteNoteClick: (Long) -> Unit, modifier: Modifier = Modifier) {
    when (listState) {
        NotesListState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        NotesListState.Empty -> Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(text = stringResource(R.string.notes_empty), textAlign = TextAlign.Center)
        }
        is NotesListState.Success -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = listState.notes, key = { it.id }, contentType = { "note" }) { note ->
                NoteItem(note = note, onDeleteClick = { onDeleteNoteClick(note.id) })
            }
        }
    }
}

@Composable
private fun NoteItem(note: NoteUiModel, onDeleteClick: () -> Unit, modifier: Modifier = Modifier) {
    val deleteDescription = stringResource(R.string.notes_delete_description, note.title)
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = note.title, style = MaterialTheme.typography.titleMedium)
                Text(text = note.createdAt, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(
                onClick = onDeleteClick,
                modifier = Modifier.semantics { contentDescription = deleteDescription },
            ) {
                Text(stringResource(R.string.notes_delete))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotesContentPreview() {
    AndroidmviTheme {
        NotesContent(
            uiState = NotesUiState(
                notes = NotesListState.Success(
                    persistentListOf(
                        NoteUiModel(id = 2, title = "Write UDF tests", createdAt = "Sep 26, 2026, 10:30"),
                        NoteUiModel(id = 1, title = "Read Clean Architecture", createdAt = "Sep 25, 2026, 18:02"),
                    ),
                ),
            ),
            draftTitle = "Buy milk",
            snackbarHostState = remember { SnackbarHostState() },
            onDraftTitleChange = {},
            onAddNoteClick = {},
            onDeleteNoteClick = {},
            onBackClick = {},
        )
    }
}
