package id.ac.umy.umyfind.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.MessageView
import id.ac.umy.umyfind.ui.components.ReportPhoto
import id.ac.umy.umyfind.ui.components.StatusChip
import id.ac.umy.umyfind.ui.components.TypeBadge
import id.ac.umy.umyfind.util.Formatters

/** REP-7: every field of a report and the actions this user is allowed to take. */
@Composable
fun ReportDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    onClaim: (Int) -> Unit,
    viewModel: ReportDetailViewModel = viewModel(factory = ReportDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var pendingStatus by rememberSaveable { mutableStateOf<ReportStatus?>(null) }

    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(
        title = "Report details",
        onBack = onBack,
        snackbarHostState = snackbar,
        actions = {
            val report = state.report
            if (report != null && !state.isAdmin) {
                IconButton(onClick = viewModel::toggleSaved) {
                    Icon(
                        if (state.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (state.isSaved) "Remove from saved" else "Save",
                    )
                }
            }
            if (state.canEdit && report != null) {
                IconButton(onClick = { onEdit(report.id) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
            }
            if (state.canDelete) {
                IconButton(onClick = { confirmDelete = true }, enabled = !state.isDeleting) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
            }
        },
    ) { padding ->
        val report = state.report
        when {
            state.isLoading && report == null -> LoadingView(Modifier.padding(padding))
            state.notFound -> Column(Modifier.padding(padding)) {
                MessageView(
                    icon = Icons.Filled.Inventory2,
                    title = "This report is no longer available",
                    message = "It may have been deleted by its owner or an admin.",
                    actionLabel = if (state.isSaved) "Remove from saved" else null,
                    onAction = viewModel::removeFromSaved,
                )
            }
            report == null -> ErrorView(state.errorMessage ?: "Could not load the report", viewModel::load, Modifier.padding(padding))
            else -> ReportContent(
                report,
                isAdmin = state.isAdmin,
                onClaim = onClaim,
                statusChanges = state.statusChanges,
                statusEnabled = !state.isChangingStatus,
                onChangeStatus = { pendingStatus = it },
                modifier = Modifier.padding(padding),
            )
        }
    }

    pendingStatus?.let { status ->
        ConfirmDialog(
            title = statusActionLabel(status) + "?",
            message = when (status) {
                ReportStatus.RETURNED -> "Confirm the item was handed over to its owner. This finishes the case."
                ReportStatus.CLOSED -> "The report is hidden from students and stops receiving claims."
                else -> "The report becomes visible and searchable again."
            },
            confirmLabel = statusActionLabel(status),
            onConfirm = {
                pendingStatus = null
                viewModel.changeStatus(status)
            },
            onDismiss = { pendingStatus = null },
        )
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete this report?",
            message = "The report and its photo will be removed for everyone. This cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                confirmDelete = false
                viewModel.delete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun ReportContent(
    report: Report,
    isAdmin: Boolean,
    onClaim: (Int) -> Unit,
    statusChanges: List<ReportStatus>,
    statusEnabled: Boolean,
    onChangeStatus: (ReportStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ReportPhoto(
            photoUrl = report.photoUrl,
            categoryIcon = report.category.icon,
            iconSize = 64.dp,
            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(16.dp)),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TypeBadge(report.type)
                StatusChip(report.status)
            }
            Text(report.title, style = MaterialTheme.typography.headlineSmall)
            if (!report.description.isNullOrBlank()) {
                Text(report.description, style = MaterialTheme.typography.bodyLarge)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow(Icons.Filled.Category, "Category", report.category.name)
                DetailRow(
                    Icons.Filled.Place,
                    if (report.type == ReportType.LOST) "Last seen at" else "Found at",
                    report.location,
                )
                DetailRow(
                    Icons.Filled.CalendarMonth,
                    if (report.type == ReportType.LOST) "Date lost" else "Date found",
                    Formatters.date(report.eventDate),
                )
                if (report.type == ReportType.FOUND && !report.storageLocation.isNullOrBlank()) {
                    DetailRow(Icons.Filled.Inventory2, "Kept at", report.storageLocation)
                }
                DetailRow(Icons.Filled.Schedule, "Posted", Formatters.date(report.createdAt))
                // DSH-5: current status and last-updated time
                DetailRow(Icons.Filled.Update, "Last updated", Formatters.dateTime(report.updatedAt))
            }
        }

        // REP-3: the category's dynamic fields
        val filled = report.category.customFields.filter { !report.attributes[it.key].isNullOrBlank() }
        if (filled.isNotEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Item details", style = MaterialTheme.typography.titleMedium)
                    filled.forEachIndexed { index, field ->
                        if (index > 0) HorizontalDivider()
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                field.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(report.attributes[field.key].orEmpty(), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Reported by", style = MaterialTheme.typography.titleMedium)
                DetailRow(Icons.Filled.Person, "Name", if (report.isOwner) "${report.reporterName} (you)" else report.reporterName)
                if (!report.reporterPhone.isNullOrBlank()) {
                    DetailRow(Icons.Filled.Phone, "Phone", report.reporterPhone)
                }
                if (report.isOwner && report.claimCount > 0) {
                    DetailRow(Icons.Filled.TaskAlt, "Ownership claims", report.claimCount.toString())
                }
            }
        }

        // DSH-4: admin status lifecycle
        if (isAdmin) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Report status", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when (report.status) {
                            ReportStatus.OPEN -> "Open. A report becomes Claimed when you approve a claim."
                            ReportStatus.CLAIMED -> "Claimed. Mark it Returned after the owner collects the item."
                            ReportStatus.RETURNED -> "Returned. The case is finished."
                            ReportStatus.CLOSED -> "Closed. Students cannot see or claim it."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    statusChanges.forEach { status ->
                        OutlinedButton(onClick = { onChangeStatus(status) }, enabled = statusEnabled, modifier = Modifier.fillMaxWidth()) {
                            Text(statusActionLabel(status))
                        }
                    }
                }
            }
        }

        // CLM-1: claims only on an OPEN FOUND report that is not the student's own
        if (!isAdmin && report.type == ReportType.FOUND && report.status == ReportStatus.OPEN && !report.isOwner) {
            Button(onClick = { onClaim(report.id) }, modifier = Modifier.fillMaxWidth()) {
                Text("This is mine")
            }
        }
        if (!isAdmin && report.isOwner && report.status != ReportStatus.OPEN) {
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                Text("Only open reports can be edited")
            }
        }
        Spacer(Modifier.size(8.dp))
    }
}

private fun statusActionLabel(status: ReportStatus) = when (status) {
    ReportStatus.CLOSED -> "Close report"
    ReportStatus.OPEN -> "Reopen report"
    ReportStatus.RETURNED -> "Mark as returned"
    ReportStatus.CLAIMED -> "Mark as claimed"
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
