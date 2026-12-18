package id.ac.umy.umyfind.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.PrimaryButton
import id.ac.umy.umyfind.ui.components.categoryIcon

/** Icon keys the server accepts (CAT-1). */
private val ICON_KEYS = listOf("electronics", "wallet", "key", "bag", "book", "clothing", "document", "other")

/** Admin: create or edit a category and its custom fields (CAT-1, CAT-3, CAT-4). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryFormScreen(
    onDone: () -> Unit,
    viewModel: CategoryFormViewModel = viewModel(factory = CategoryFormViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isSaving

    LaunchedEffect(state.done) { if (state.done) onDone() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(
        title = if (state.isEdit) "Edit category" else "New category",
        onBack = onDone,
        snackbarHostState = snackbar,
        actions = {
            if (state.isEdit) {
                IconButton(onClick = { confirmDelete = true }, enabled = enabled) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete category")
                }
            }
        },
    ) { padding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(padding))
            return@DetailScaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppTextField(
                value = state.name,
                onValueChange = viewModel::setName,
                label = "Category name",
                error = state.nameError,
                enabled = enabled,
            )

            Text("Icon", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ICON_KEYS.forEach { key ->
                    FilterChip(
                        selected = state.icon == key,
                        onClick = { viewModel.setIcon(key) },
                        label = { Text(key.replaceFirstChar { it.uppercase() }) },
                        leadingIcon = { Icon(categoryIcon(key), contentDescription = null) },
                        enabled = enabled,
                    )
                }
            }

            Text("Extra form fields (${state.fields.size}/${CategoryFormViewModel.MAX_FIELDS})", style = MaterialTheme.typography.labelLarge)
            Text(
                "Students fill these in when they report an item in this category (dynamic fields).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.fields.forEachIndexed { index, row ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppTextField(
                                value = row.label,
                                onValueChange = { viewModel.updateField(index, row.copy(label = it)) },
                                label = "Field label (e.g. Brand)",
                                error = state.fieldErrors[index],
                                enabled = enabled,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { viewModel.removeField(index) }, enabled = enabled) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove field")
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !row.isNumber,
                                onClick = { viewModel.updateField(index, row.copy(isNumber = false)) },
                                label = { Text("Text") },
                                enabled = enabled,
                            )
                            FilterChip(
                                selected = row.isNumber,
                                onClick = { viewModel.updateField(index, row.copy(isNumber = true)) },
                                label = { Text("Number") },
                                enabled = enabled,
                            )
                            Checkbox(
                                checked = row.required,
                                onCheckedChange = { viewModel.updateField(index, row.copy(required = it)) },
                                enabled = enabled,
                            )
                            Text("Required", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            if (state.fields.size < CategoryFormViewModel.MAX_FIELDS) {
                OutlinedButton(onClick = viewModel::addField, enabled = enabled) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(" Add field")
                }
            }
            if (state.isEdit && state.reportCount > 0) {
                Text(
                    "${state.reportCount} report(s) use this category. They keep the values they already have.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PrimaryButton(
                text = if (state.isEdit) "Save changes" else "Create category",
                onClick = viewModel::save,
                loading = state.isSaving,
            )
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete \"${state.name}\"?",
            message = if (state.reportCount > 0) {
                "This category is used by ${state.reportCount} report(s), so the server will refuse to delete it."
            } else {
                "Students will no longer be able to choose it."
            },
            confirmLabel = "Delete",
            onConfirm = {
                confirmDelete = false
                viewModel.delete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
