package id.ac.umy.umyfind.ui.saved

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.SavedItem
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.EmptyView
import id.ac.umy.umyfind.ui.components.IconText
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.ReportPhoto
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.components.TypeBadge
import id.ac.umy.umyfind.util.Formatters

/** Saved items tab (SRS 3.7). Everything here is read from and written to a local JSON file. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedItemsScreen(
    onItemClick: (reportId: Int) -> Unit,
    viewModel: SavedItemsViewModel = viewModel(factory = SavedItemsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf<SavedItem?>(null) }
    var deleting by remember { mutableStateOf<SavedItem?>(null) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.reload() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    TabScaffold(
        title = "Saved items",
        snackbarHostState = snackbar,
        actions = {
            if (state.totalCount > 0) {
                IconButton(onClick = { confirmClear = true }) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear all")
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.totalCount > 0) {
                AppTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    label = "Search title, note or location",
                    leadingIcon = Icons.Filled.Search,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            when {
                state.isLoading -> LoadingView()
                state.totalCount == 0 -> EmptyView(
                    "Nothing saved yet",
                    "Tap the bookmark on a report to keep it here. Saved items stay on this phone.",
                )
                state.items.isEmpty() -> EmptyView("No matches", "Try other words.")
                // SRS 4.1: pull down to read the file again
                else -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { viewModel.reload(pulled = true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.items, key = { it.reportId }) { item ->
                            SavedItemCard(
                                item = item,
                                onClick = { onItemClick(item.reportId) },
                                onEditNote = { editing = item },
                                onDelete = { deleting = item },
                            )
                        }
                    }
                }
            }
        }
    }

    editing?.let { item ->
        NoteDialog(
            initial = item.note,
            onSave = {
                viewModel.updateNote(item.reportId, it)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
    deleting?.let { item ->
        ConfirmDialog(
            title = "Remove from saved?",
            message = "\"${item.title}\" and your note will be removed from this phone.",
            confirmLabel = "Remove",
            onConfirm = {
                viewModel.remove(item)
                deleting = null
            },
            onDismiss = { deleting = null },
        )
    }
    if (confirmClear) {
        ConfirmDialog(
            title = "Clear all saved items?",
            message = "All ${state.totalCount} saved items and notes will be removed from this phone.",
            confirmLabel = "Clear all",
            onConfirm = {
                viewModel.clearAll()
                confirmClear = false
            },
            onDismiss = { confirmClear = false },
        )
    }
}

@Composable
private fun SavedItemCard(item: SavedItem, onClick: () -> Unit, onEditNote: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp)) {
            ReportPhoto(
                photoUrl = item.photoUrl,
                categoryIcon = "other",
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TypeBadge(item.type)
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${item.categoryName} · ${Formatters.date(item.eventDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                IconText(Icons.Filled.Place, item.location)
                if (item.note.isNotBlank()) {
                    IconText(Icons.AutoMirrored.Filled.Notes, item.note)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onEditNote) { Icon(Icons.Filled.EditNote, contentDescription = "Edit note") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove") }
            }
        }
    }
}

@Composable
private fun NoteDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var note by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personal note") },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(200) },
                label = { Text("Note (only you can see it)") },
                supportingText = { Text("${note.length}/200") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onSave(note.trim()) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
