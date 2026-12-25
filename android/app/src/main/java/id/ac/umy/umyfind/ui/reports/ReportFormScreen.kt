package id.ac.umy.umyfind.ui.reports

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.DateField
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.DropdownField
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.LocalLeaveGuard
import id.ac.umy.umyfind.ui.components.PrimaryButton
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.util.Formatters
import java.io.File

/**
 * Report form (SRS 3.3). With no report id it creates a report (Report tab);
 * with an id it edits one (REP-8). On the Report tab there is no back arrow
 * ([showBackArrow] = false); [onLeave] runs when the user leaves the form.
 */
@Composable
fun ReportFormScreen(
    onSaved: (reportId: Int) -> Unit,
    onLeave: () -> Unit,
    showBackArrow: Boolean,
    viewModel: ReportFormViewModel = viewModel(factory = ReportFormViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var askLeave by rememberSaveable { mutableStateOf(false) }
    // The bottom tab the user tapped, opened after the dialog is answered.
    var openTab by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(state.savedReportId) {
        state.savedReportId?.let {
            onSaved(it)
            viewModel.onSavedHandled()
        }
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    // FILE-2: leaving with unsaved input asks to save a draft or discard it.
    val mustAsk = state.dirty && !state.isSubmitting
    BackHandler(enabled = mustAsk) { askLeave = true }
    val leaveGuard = LocalLeaveGuard.current
    DisposableEffect(leaveGuard, mustAsk) {
        if (mustAsk) {
            leaveGuard.onLeave = { target ->
                openTab = target
                askLeave = true
            }
        }
        onDispose { leaveGuard.onLeave = null }
    }
    val leave: () -> Unit = {
        askLeave = false
        val target = openTab ?: onLeave
        openTab = null
        target()
    }
    val goBack: () -> Unit = { if (state.dirty) askLeave = true else onLeave() }

    val title = if (state.isEdit) "Edit report" else "Report an item"
    val body: @Composable (PaddingValues) -> Unit = { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.loadError != null -> ErrorView(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> FormContent(state, viewModel, Modifier.padding(padding))
        }
    }
    if (showBackArrow) {
        DetailScaffold(title = title, onBack = goBack, snackbarHostState = snackbar, content = body)
    } else {
        TabScaffold(title = title, snackbarHostState = snackbar, content = body)
    }

    if (askLeave) {
        LeaveDialog(
            isEdit = state.isEdit,
            onSaveDraft = {
                viewModel.saveDraft()
                leave()
            },
            onDiscard = {
                viewModel.discard()
                leave()
            },
            onDismiss = {
                askLeave = false
                openTab = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormContent(state: ReportFormUiState, vm: ReportFormViewModel, modifier: Modifier) {
    val enabled = !state.isSubmitting
    val err = state.errors

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // REP-1: Lost or Found
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ReportType.entries.forEachIndexed { index, type ->
                SegmentedButton(
                    selected = state.type == type,
                    onClick = { vm.setType(type) },
                    shape = SegmentedButtonDefaults.itemShape(index, ReportType.entries.size),
                    enabled = enabled,
                ) { Text(if (type == ReportType.LOST) "I lost something" else "I found something") }
            }
        }

        PhotoPicker(state, vm, enabled)

        AppTextField(
            value = state.title,
            onValueChange = vm::setTitle,
            label = "Title (e.g. Black leather wallet)",
            error = err[FormKeys.TITLE],
            leadingIcon = Icons.Filled.Title,
            enabled = enabled,
        )

        DropdownField(
            label = "Category",
            options = state.categories,
            selected = state.selectedCategory,
            optionLabel = { it.name },
            onSelect = vm::setCategory,
            error = err[FormKeys.CATEGORY],
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )

        // REP-3: one input per custom field of the chosen category
        state.selectedCategory?.customFields?.forEach { field ->
            AppTextField(
                value = state.attributes[field.key].orEmpty(),
                onValueChange = { vm.setAttribute(field.key, it) },
                label = field.label + if (field.required) " *" else " (optional)",
                error = err[FormKeys.attr(field.key)],
                keyboardType = if (field.isNumber) KeyboardType.Number else KeyboardType.Text,
                enabled = enabled,
            )
        }

        OutlinedTextField(
            value = state.description,
            onValueChange = vm::setDescription,
            label = { Text("Description (optional)") },
            supportingText = { Text(err[FormKeys.DESCRIPTION] ?: "${state.description.length}/500") },
            isError = err[FormKeys.DESCRIPTION] != null,
            minLines = 3,
            enabled = enabled,
            keyboardOptions = KeyboardOptions.Default,
            modifier = Modifier.fillMaxWidth(),
        )

        AppTextField(
            value = state.location,
            onValueChange = vm::setLocation,
            label = if (state.type == ReportType.LOST) "Where did you lose it?" else "Where did you find it?",
            error = err[FormKeys.LOCATION],
            leadingIcon = Icons.Filled.Place,
            enabled = enabled,
        )

        DateField(
            isoDate = state.eventDate,
            onDateChange = vm::setEventDate,
            label = if (state.type == ReportType.LOST) "Date lost" else "Date found",
            error = err[FormKeys.DATE],
            enabled = enabled,
        )

        // REP-2: found items say where they are kept now
        if (state.type == ReportType.FOUND) {
            AppTextField(
                value = state.storageLocation,
                onValueChange = vm::setStorageLocation,
                label = "Where is it kept now? (e.g. Security post)",
                error = err[FormKeys.STORAGE],
                leadingIcon = Icons.Filled.Inventory2,
                enabled = enabled,
            )
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Show my phone number", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Other students can contact you directly",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.showContact, onCheckedChange = vm::setShowContact, enabled = enabled)
        }

        PrimaryButton(
            text = if (state.isEdit) "Save changes" else "Post report",
            onClick = vm::submit,
            loading = state.isSubmitting,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (!state.isEdit) {
            TextButton(
                onClick = vm::saveDraft,
                enabled = enabled && state.dirty,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) { Text("Save as draft") }
        }
    }
}

@Composable
private fun PhotoPicker(state: ReportFormUiState, vm: ReportFormViewModel, enabled: Boolean) {
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        vm.onGalleryResult(uri)
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        vm.onCameraResult(success)
    }
    val error = state.errors[FormKeys.PHOTO]

    OutlinedCard(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            // Local file first (new photo), otherwise the photo already on the server.
            val model: Any? = state.localPhotoPath?.let(::File) ?: Formatters.imageUrl(state.existingPhotoUrl)
            when {
                state.isProcessingPhoto -> CircularProgressIndicator()
                model != null -> AsyncImage(
                    model = model,
                    contentDescription = "Selected photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(40.dp))
                    Text(
                        if (state.type == ReportType.FOUND) "Photo (required for found items)" else "Photo (optional)",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = { camera.launch(vm.newCameraUri()) }, enabled = enabled, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.AddAPhoto, contentDescription = null)
                Text(" Camera")
            }
            OutlinedButton(
                onClick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Text(" Gallery")
            }
            if (state.localPhotoPath != null) {
                OutlinedButton(onClick = vm::removeLocalPhoto, enabled = enabled) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove photo")
                }
            }
        }
    }
    if (error != null) {
        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun LeaveDialog(isEdit: Boolean, onSaveDraft: () -> Unit, onDiscard: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Discard your changes?" else "Save this report as a draft?") },
        text = {
            Text(
                if (isEdit) "Your changes have not been saved."
                else "You can finish it later. The draft stays on this phone.",
            )
        },
        confirmButton = {
            if (isEdit) {
                TextButton(onClick = onDiscard) { Text("Discard") }
            } else {
                TextButton(onClick = onSaveDraft) { Text("Save draft") }
            }
        },
        dismissButton = {
            Row {
                if (!isEdit) TextButton(onClick = onDiscard) { Text("Discard") }
                TextButton(onClick = onDismiss) { Text("Keep editing") }
            }
        },
    )
}
