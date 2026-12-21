package id.ac.umy.umyfind.ui.claims

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.PrimaryButton
import id.ac.umy.umyfind.ui.components.ReportPhoto
import id.ac.umy.umyfind.util.Formatters
import java.io.File

/** "This is mine": proof of ownership, optional proof photo and contact phone (CLM-3). */
@Composable
fun ClaimFormScreen(
    onSaved: (claimId: Int) -> Unit,
    onLeave: () -> Unit,
    viewModel: ClaimFormViewModel = viewModel(factory = ClaimFormViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmLeave by rememberSaveable { mutableStateOf(false) }

    val leave = { if (state.dirty) confirmLeave = true else onLeave() }
    BackHandler(enabled = state.dirty && !state.isSubmitting) { confirmLeave = true }

    LaunchedEffect(state.savedClaimId) { state.savedClaimId?.let(onSaved) }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(
        title = if (viewModel.isEdit) "Edit claim" else "Claim this item",
        onBack = leave,
        snackbarHostState = snackbar,
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.loadError != null -> ErrorView(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val enabled = !state.isSubmitting
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ReportPhoto(
                            photoUrl = state.reportPhotoUrl,
                            categoryIcon = "other",
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Claiming", style = MaterialTheme.typography.labelMedium)
                            Text(state.reportTitle, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                Text(
                    "Describe something only the owner would know: what is inside, unique marks, scratches or stickers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val proofError = state.errors["proofDescription"]
                OutlinedTextField(
                    value = state.proofDescription,
                    onValueChange = viewModel::onProofChange,
                    label = { Text("Proof of ownership") },
                    supportingText = { Text(proofError ?: "${state.proofDescription.length}/500 (at least 20)") },
                    isError = proofError != null,
                    minLines = 4,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )

                ProofPhoto(state, viewModel, enabled)

                AppTextField(
                    value = state.contactPhone,
                    onValueChange = viewModel::onPhoneChange,
                    label = "Contact phone",
                    leadingIcon = Icons.Filled.Phone,
                    keyboardType = KeyboardType.Phone,
                    error = state.errors["contactPhone"],
                    supportingText = "The admin may call you to check your claim",
                    enabled = enabled,
                )

                PrimaryButton(
                    text = if (viewModel.isEdit) "Save changes" else "Submit claim",
                    onClick = viewModel::submit,
                    loading = state.isSubmitting,
                )
            }
        }
    }

    if (confirmLeave) {
        ConfirmDialog(
            title = "Discard this claim?",
            message = "What you typed will not be saved.",
            confirmLabel = "Discard",
            onConfirm = {
                confirmLeave = false
                viewModel.discard()
                onLeave()
            },
            onDismiss = { confirmLeave = false },
        )
    }
}

@Composable
private fun ProofPhoto(state: ClaimFormUiState, vm: ClaimFormViewModel, enabled: Boolean) {
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { vm.onGalleryResult(it) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { vm.onCameraResult(it) }

    OutlinedCard(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val serverPhoto = if (state.removeExistingPhoto) null else Formatters.imageUrl(state.existingPhotoUrl)
            val model: Any? = state.localPhotoPath?.let(::File) ?: serverPhoto
            when {
                state.isProcessingPhoto -> CircularProgressIndicator()
                model != null -> AsyncImage(
                    model = model,
                    contentDescription = "Proof photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(40.dp))
                    Text("Proof photo (optional)", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            val hasPhoto = state.localPhotoPath != null || (state.existingPhotoUrl != null && !state.removeExistingPhoto)
            if (hasPhoto) {
                OutlinedButton(onClick = vm::removePhoto, enabled = enabled) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove photo")
                }
            }
        }
    }
}
