package id.ac.umy.umyfind.ui.claims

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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import id.ac.umy.umyfind.data.model.Claim
import id.ac.umy.umyfind.data.model.ClaimStatus
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.MessageView
import id.ac.umy.umyfind.ui.components.ReportPhoto
import id.ac.umy.umyfind.ui.components.StatusChip
import id.ac.umy.umyfind.util.Formatters
import id.ac.umy.umyfind.util.Validators

/** CLM-4: one claim with its report, proof, status and the admin's note. */
@Composable
fun ClaimDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpenReport: (Int) -> Unit,
    onCancelled: () -> Unit,
    viewModel: ClaimDetailViewModel = viewModel(factory = ClaimDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    var reviewDialog by rememberSaveable { mutableStateOf<Boolean?>(null) } // true = approve, false = reject

    LaunchedEffect(state.cancelled) { if (state.cancelled) onCancelled() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(
        title = "Claim details",
        onBack = onBack,
        snackbarHostState = snackbar,
        actions = {
            val claim = state.claim
            if (state.canEditOrCancel && claim != null) {
                IconButton(onClick = { onEdit(claim.id) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit claim") }
            }
        },
    ) { padding ->
        val claim = state.claim
        when {
            state.isLoading && claim == null -> LoadingView(Modifier.padding(padding))
            state.notFound -> MessageView(
                icon = Icons.Filled.Inventory2,
                title = "This claim is no longer available",
                message = "It was cancelled or its report was deleted.",
                modifier = Modifier.padding(padding),
            )
            claim == null -> ErrorView(state.errorMessage ?: "Could not load the claim", viewModel::load, Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ClaimContent(claim, isAdmin = state.isAdmin, onOpenReport = onOpenReport)

                if (state.canReview) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { reviewDialog = false },
                            enabled = !state.isWorking,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) { Text("Reject") }
                        Button(onClick = { reviewDialog = true }, enabled = !state.isWorking, modifier = Modifier.weight(1f)) {
                            Text("Approve")
                        }
                    }
                }
                if (state.canEditOrCancel) {
                    OutlinedButton(
                        onClick = { confirmCancel = true },
                        enabled = !state.isWorking,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text("Cancel claim") }
                }
                Spacer(Modifier.size(8.dp))
            }
        }
    }

    if (confirmCancel) {
        ConfirmDialog(
            title = "Cancel this claim?",
            message = "Your claim and its proof will be deleted. You can submit a new claim later while the item is open.",
            confirmLabel = "Cancel claim",
            onConfirm = {
                confirmCancel = false
                viewModel.cancel()
            },
            onDismiss = { confirmCancel = false },
        )
    }
    reviewDialog?.let { approve ->
        ReviewDialog(
            approve = approve,
            onConfirm = { note ->
                reviewDialog = null
                viewModel.review(approve, note)
            },
            onDismiss = { reviewDialog = null },
        )
    }
}

@Composable
private fun ClaimContent(claim: Claim, isAdmin: Boolean, onOpenReport: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ClaimStatusChip(claim.status)
        Text(
            "Updated ${Formatters.dateTime(claim.updatedAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // CLM-11: pickup instructions after approval
    if (claim.status == ClaimStatus.APPROVED && !claim.pickupLocation.isNullOrBlank()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Pickup instructions", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (isAdmin) "The item is kept at ${claim.pickupLocation}. Mark the report Returned after the handover."
                    else "Your claim was approved. Collect the item at ${claim.pickupLocation}. Bring your student ID card (KTM).",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Item", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReportPhoto(
                    photoUrl = claim.reportPhotoUrl,
                    categoryIcon = "other",
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(claim.reportTitle, style = MaterialTheme.typography.titleMedium)
                    StatusChip(claim.reportStatus)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                InfoRow(Icons.Filled.Category, "Category", claim.reportCategoryName, Modifier.weight(1f))
                InfoRow(Icons.Filled.Place, "Found at", claim.reportLocation, Modifier.weight(1f))
            }
            OutlinedButton(onClick = { onOpenReport(claim.reportId) }, modifier = Modifier.fillMaxWidth()) {
                Text("View report")
            }
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (isAdmin) "Claimant's proof" else "Your proof", style = MaterialTheme.typography.titleMedium)
            if (isAdmin) {
                InfoRow(Icons.Filled.Person, "Student", claim.claimantName)
                InfoRow(Icons.Filled.Badge, "NIM", claim.claimantNim.orEmpty())
            }
            Text(claim.proofDescription, style = MaterialTheme.typography.bodyLarge)
            if (!claim.proofPhotoUrl.isNullOrBlank()) {
                ReportPhoto(
                    photoUrl = claim.proofPhotoUrl,
                    categoryIcon = "other",
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(12.dp)),
                )
            }
            InfoRow(Icons.Filled.Phone, "Contact phone", claim.contactPhone)
            InfoRow(Icons.Filled.Schedule, "Submitted", Formatters.dateTime(claim.createdAt))
        }
    }

    if (claim.status != ClaimStatus.PENDING) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Admin review", style = MaterialTheme.typography.titleMedium)
                Text(
                    claim.adminNote?.takeIf { it.isNotBlank() } ?: "No note was added.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    listOfNotNull(claim.reviewerName, Formatters.dateTime(claim.reviewedAt).ifBlank { null }).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else if (!isAdmin) {
        Text(
            "An admin will compare your proof with the item. You can edit or cancel the claim while it is pending.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** CLM-8: approve (optional note) or reject (note required). */
@Composable
private fun ReviewDialog(approve: Boolean, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var note by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (approve) "Approve this claim?" else "Reject this claim?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (approve) "The report becomes Claimed and other pending claims on it are rejected."
                    else "The student will see your note.",
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                        error = null
                    },
                    label = { Text(if (approve) "Note (optional)" else "Reason for rejecting") },
                    isError = error != null,
                    supportingText = { Text(error ?: "${note.length}/255") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val problem = if (approve) null else Validators.rejectNote(note)
                if (problem != null) error = problem else onConfirm(note)
            }) { Text(if (approve) "Approve" else "Reject") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
