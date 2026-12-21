package id.ac.umy.umyfind.ui.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.Student
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.IconText
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.PagedList
import id.ac.umy.umyfind.ui.components.PasswordField
import id.ac.umy.umyfind.ui.components.Pill
import id.ac.umy.umyfind.ui.components.PrimaryButton
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.theme.StatusClosed
import id.ac.umy.umyfind.ui.theme.StatusReturned

/** Admin Users tab (USR-1, USR-5): search, active filter, "+" to add (USR-2), tap to edit (USR-3, USR-4). */
@Composable
fun AdminUsersScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    message: String?,
    onMessageShown: () -> Unit,
    viewModel: StudentsViewModel = viewModel(factory = StudentsViewModel.Factory),
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val active by viewModel.active.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            onMessageShown()
        }
    }

    TabScaffold(
        title = "Students",
        snackbarHostState = snackbar,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Filled.PersonAdd, contentDescription = "Add student") }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            AppTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = "Name, NIM or email",
                leadingIcon = Icons.Filled.Search,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(null to "All", true to "Active", false to "Inactive").forEach { (value, label) ->
                    FilterChip(selected = active == value, onClick = { viewModel.selectActive(value) }, label = { Text(label) })
                }
            }
            PagedList(
                state = state,
                key = { it.id },
                onRetry = viewModel::reload,
                onRefresh = viewModel::refresh,
                onLoadMore = viewModel::loadMore,
                emptyTitle = "No students found",
                emptyMessage = "Try another name, NIM or email.",
            ) { student -> StudentCard(student, onClick = { onEdit(student.id) }) }
        }
    }
}

/** USR-1: name, NIM, email, number of reports and active status. */
@Composable
private fun StudentCard(student: Student, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    student.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (student.isActive) Pill("Active", StatusReturned) else Pill("Inactive", StatusClosed)
            }
            IconText(Icons.Filled.Badge, student.nim)
            IconText(Icons.Filled.Email, student.email)
            Text(
                "${plural(student.reportCount, "report")} · ${plural(student.claimCount, "claim")}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun plural(count: Int, word: String) = if (count == 1) "1 $word" else "$count ${word}s"

/** Add or edit a student account. */
@Composable
fun StudentFormScreen(
    onDone: (message: String) -> Unit,
    onBack: () -> Unit,
    viewModel: StudentFormViewModel = viewModel(factory = StudentFormViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.done) { if (state.done) onDone(state.doneMessage.orEmpty()) }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(
        title = if (viewModel.isEdit) "Edit student" else "Add student",
        onBack = onBack,
        snackbarHostState = snackbar,
        actions = {
            if (viewModel.isEdit && !state.isLoading) {
                IconButton(onClick = { confirmDelete = true }, enabled = !state.isSaving) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete student")
                }
            }
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.loadError != null -> ErrorView(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val enabled = !state.isSaving
                AppTextField(state.fullName, viewModel::onFullName, "Full name", leadingIcon = Icons.Filled.Person, error = state.errors["fullName"], enabled = enabled)
                AppTextField(state.nim, viewModel::onNim, "NIM", leadingIcon = Icons.Filled.Badge, keyboardType = KeyboardType.Number, error = state.errors["nim"], enabled = enabled)
                AppTextField(state.email, viewModel::onEmail, "Email", leadingIcon = Icons.Filled.Email, keyboardType = KeyboardType.Email, error = state.errors["email"], enabled = enabled)
                AppTextField(state.phone, viewModel::onPhone, "Phone (optional)", leadingIcon = Icons.Filled.Phone, keyboardType = KeyboardType.Phone, error = state.errors["phone"], enabled = enabled)
                if (viewModel.isEdit) {
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Account active", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (state.isActive) "The student can log in." else "The student cannot log in.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = state.isActive, onCheckedChange = viewModel::onActive, enabled = enabled)
                        }
                    }
                    Text(
                        "${plural(state.reportCount, "report")} · ${plural(state.claimCount, "claim")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    PasswordField(state.password, viewModel::onPassword, "Password", error = state.errors["password"], enabled = enabled)
                }
                PrimaryButton(
                    text = if (viewModel.isEdit) "Save changes" else "Create account",
                    onClick = viewModel::save,
                    loading = state.isSaving,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }

    if (confirmDelete) {
        val hasActivity = state.reportCount > 0 || state.claimCount > 0
        ConfirmDialog(
            title = if (hasActivity) "This student cannot be deleted" else "Delete this student?",
            message = if (hasActivity) {
                "This student has reports or claims, so the account cannot be deleted. Deactivate it instead: the student will not be able to log in."
            } else {
                "The account will be removed permanently. This cannot be undone."
            },
            confirmLabel = if (hasActivity) "Deactivate" else "Delete",
            onConfirm = {
                confirmDelete = false
                if (hasActivity) viewModel.deactivate() else viewModel.delete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
