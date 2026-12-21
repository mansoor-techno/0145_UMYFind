package id.ac.umy.umyfind.ui.claims

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.local.PhotoStorage
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.ClaimForm
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.ClaimRepository
import id.ac.umy.umyfind.data.repository.ReportRepository
import id.ac.umy.umyfind.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ClaimFormUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val reportTitle: String = "",
    val reportPhotoUrl: String? = null,
    val proofDescription: String = "",
    val contactPhone: String = "",
    /** New proof photo saved on the phone (FILE-1), not uploaded yet. */
    val localPhotoPath: String? = null,
    /** Proof photo already on the server (edit mode). */
    val existingPhotoUrl: String? = null,
    val removeExistingPhoto: Boolean = false,
    val isProcessingPhoto: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val dirty: Boolean = false,
    val savedClaimId: Int? = null,
    val message: String? = null,
)

/**
 * Submit a claim on a FOUND report (CLM-1 to CLM-3) or edit a PENDING one (CLM-5).
 * Route "report/{reportId}/claim" creates; "claim/{id}/edit" edits.
 */
class ClaimFormViewModel(
    private val reportId: Int?,
    private val claimId: Int?,
    private val claims: ClaimRepository,
    private val reports: ReportRepository,
    private val photoStorage: PhotoStorage,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimFormUiState())
    val uiState: StateFlow<ClaimFormUiState> = _uiState.asStateFlow()

    val isEdit: Boolean get() = claimId != null

    private var pendingCameraFile: File? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            if (claimId != null) {
                claims.getClaim(claimId)
                    .onSuccess { c ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                reportTitle = c.reportTitle,
                                reportPhotoUrl = c.reportPhotoUrl,
                                proofDescription = c.proofDescription,
                                contactPhone = c.contactPhone,
                                existingPhotoUrl = c.proofPhotoUrl,
                            )
                        }
                    }
                    .onFailure { e -> _uiState.update { it.copy(isLoading = false, loadError = e.message) } }
            } else {
                val phone = sessionStore.current()?.user?.phone.orEmpty()
                reports.getReport(reportId ?: 0)
                    .onSuccess { r ->
                        _uiState.update {
                            it.copy(isLoading = false, reportTitle = r.title, reportPhotoUrl = r.photoUrl, contactPhone = phone)
                        }
                    }
                    .onFailure { e -> _uiState.update { it.copy(isLoading = false, loadError = e.message) } }
            }
        }
    }

    fun onProofChange(value: String) =
        _uiState.update { it.copy(proofDescription = value.take(500), errors = it.errors - "proofDescription", dirty = true) }

    fun onPhoneChange(value: String) =
        _uiState.update { it.copy(contactPhone = value, errors = it.errors - "contactPhone", dirty = true) }

    // ---------- Optional proof photo (FILE-1) ----------

    fun newCameraUri(): Uri {
        val (file, uri) = photoStorage.newCameraTarget()
        pendingCameraFile = file
        return uri
    }

    fun onCameraResult(success: Boolean) {
        val raw = pendingCameraFile ?: return
        pendingCameraFile = null
        if (success) processPhoto(Uri.fromFile(raw)) { photoStorage.delete(raw.path) } else photoStorage.delete(raw.path)
    }

    fun onGalleryResult(uri: Uri?) {
        if (uri != null) processPhoto(uri) {}
    }

    private fun processPhoto(uri: Uri, afterwards: () -> Unit) {
        _uiState.update { it.copy(isProcessingPhoto = true) }
        viewModelScope.launch {
            runCatching { photoStorage.saveCompressed(uri) }
                .onSuccess { file ->
                    val old = _uiState.value.localPhotoPath
                    _uiState.update { it.copy(localPhotoPath = file.absolutePath, isProcessingPhoto = false, dirty = true) }
                    photoStorage.delete(old)
                }
                .onFailure {
                    _uiState.update { it.copy(isProcessingPhoto = false, message = "Could not use this photo. Try another one.") }
                }
            afterwards()
        }
    }

    /** Removes the new local photo, or else marks the server photo for removal. */
    fun removePhoto() {
        val s = _uiState.value
        if (s.localPhotoPath != null) {
            photoStorage.delete(s.localPhotoPath)
            _uiState.update { it.copy(localPhotoPath = null, dirty = true) }
        } else if (s.existingPhotoUrl != null) {
            _uiState.update { it.copy(removeExistingPhoto = true, dirty = true) }
        }
    }

    fun submit() {
        val s = _uiState.value
        val errors = buildMap {
            Validators.proof(s.proofDescription)?.let { put("proofDescription", it) }
            Validators.requiredPhone(s.contactPhone)?.let { put("contactPhone", it) }
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val form = ClaimForm(s.proofDescription, s.contactPhone, removePhoto = s.removeExistingPhoto && s.localPhotoPath == null)
            val photo = s.localPhotoPath?.let(::File)
            val result = if (claimId != null) claims.updateClaim(claimId, form, photo) else claims.submitClaim(reportId ?: 0, form, photo)
            result
                .onSuccess { claim ->
                    photoStorage.delete(s.localPhotoPath) // FILE-4: uploaded, so the local copy can go
                    _uiState.update { it.copy(isSubmitting = false, localPhotoPath = null, dirty = false, savedClaimId = claim.id) }
                }
                .onFailure { e ->
                    val fieldErrors = (e as? ApiException)?.fieldErrors.orEmpty()
                    _uiState.update { it.copy(isSubmitting = false, errors = fieldErrors, message = e.message) }
                }
        }
    }

    /** Leaving without saving: the local photo is not needed any more. */
    fun discard() {
        photoStorage.delete(_uiState.value.localPhotoPath)
        _uiState.update { it.copy(localPhotoPath = null, dirty = false) }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as UMYFindApp
                val handle = createSavedStateHandle()
                ClaimFormViewModel(
                    reportId = handle.get<String>("reportId")?.toIntOrNull(),
                    claimId = handle.get<String>("id")?.toIntOrNull(),
                    claims = app.container.claimRepository,
                    reports = app.container.reportRepository,
                    photoStorage = app.container.photoStorage,
                    sessionStore = app.container.sessionStore,
                )
            }
        }
    }
}
