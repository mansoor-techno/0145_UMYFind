package id.ac.umy.umyfind.ui.reports

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.local.DraftStore
import id.ac.umy.umyfind.data.local.PhotoStorage
import id.ac.umy.umyfind.data.local.ReportDraft
import id.ac.umy.umyfind.data.model.Category
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportForm
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.CategoryRepository
import id.ac.umy.umyfind.data.repository.ReportRepository
import id.ac.umy.umyfind.util.Formatters
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/** Keys of [ReportFormUiState.errors]. Custom fields use "attr.<key>". */
object FormKeys {
    const val TITLE = "title"
    const val CATEGORY = "categoryId"
    const val DESCRIPTION = "description"
    const val LOCATION = "location"
    const val DATE = "eventDate"
    const val STORAGE = "storageLocation"
    const val PHOTO = "photo"
    fun attr(key: String) = "attr.$key"
}

data class ReportFormUiState(
    val isEdit: Boolean = false,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val categories: List<Category> = emptyList(),
    val type: ReportType = ReportType.LOST,
    val categoryId: Int? = null,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val eventDate: String = Formatters.today(),
    val storageLocation: String = "",
    val attributes: Map<String, String> = emptyMap(),
    val showContact: Boolean = false,
    /** New photo chosen on this phone, already compressed (FILE-1). */
    val localPhotoPath: String? = null,
    /** Photo already on the server (edit mode). */
    val existingPhotoUrl: String? = null,
    val isProcessingPhoto: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val message: String? = null,
    /** Set after a successful save; the screen then opens the report. */
    val savedReportId: Int? = null,
    /** True when the user changed something that is not saved yet. */
    val dirty: Boolean = false,
) {
    val selectedCategory: Category? get() = categories.firstOrNull { it.id == categoryId }
    val hasPhoto: Boolean get() = localPhotoPath != null || existingPhotoUrl != null
}

/**
 * Create or edit a report (REP-1 to REP-5, REP-8) with category-specific fields (REP-3),
 * a compressed local photo (FILE-1) and a local draft (FILE-2 to FILE-4).
 */
class ReportFormViewModel(
    private val reportId: Int?,
    private val reports: ReportRepository,
    private val categoryRepository: CategoryRepository,
    private val photoStorage: PhotoStorage,
    private val draftStore: DraftStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportFormUiState(isEdit = reportId != null))
    val uiState: StateFlow<ReportFormUiState> = _uiState.asStateFlow()

    /** File the camera app writes into, before it is compressed. */
    private var pendingCameraFile: File? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            val categories = categoryRepository.getCategories().getOrElse { e ->
                _uiState.update { it.copy(isLoading = false, loadError = e.message) }
                return@launch
            }
            _uiState.update { it.copy(categories = categories) }

            if (reportId != null) {
                reports.getReport(reportId)
                    .onSuccess { fillFrom(it) }
                    .onFailure { e -> _uiState.update { it.copy(isLoading = false, loadError = e.message) } }
            } else {
                // FILE-3: continue an unfinished report
                val draft = draftStore.load()
                if (draft != null) {
                    fillFrom(draft)
                    _uiState.update { it.copy(message = "Your saved draft was restored") }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    // ---------- Field changes ----------

    private fun edit(change: (ReportFormUiState) -> ReportFormUiState, vararg clearErrors: String) =
        _uiState.update { change(it).copy(errors = it.errors - clearErrors.toSet(), dirty = true) }

    fun setType(type: ReportType) = edit({ it.copy(type = type) }, FormKeys.STORAGE, FormKeys.PHOTO)
    fun setTitle(value: String) = edit({ it.copy(title = value) }, FormKeys.TITLE)
    fun setDescription(value: String) = edit({ it.copy(description = value.take(500)) }, FormKeys.DESCRIPTION)
    fun setLocation(value: String) = edit({ it.copy(location = value) }, FormKeys.LOCATION)
    fun setEventDate(value: String) = edit({ it.copy(eventDate = value) }, FormKeys.DATE)
    fun setStorageLocation(value: String) = edit({ it.copy(storageLocation = value) }, FormKeys.STORAGE)
    fun setShowContact(value: Boolean) = edit({ it.copy(showContact = value) })
    fun setAttribute(key: String, value: String) =
        edit({ it.copy(attributes = it.attributes + (key to value)) }, FormKeys.attr(key))

    /** Changing the category keeps only the values of fields the new category also has. */
    fun setCategory(category: Category) = edit({ state ->
        val keys = category.customFields.map { it.key }.toSet()
        state.copy(categoryId = category.id, attributes = state.attributes.filterKeys { it in keys })
    }, FormKeys.CATEGORY)

    // ---------- Photo (FILE-1) ----------

    /** Uri for the camera app to save into. Call [onCameraResult] when it returns. */
    fun newCameraUri(): Uri {
        val (file, uri) = photoStorage.newCameraTarget()
        pendingCameraFile = file
        return uri
    }

    fun onCameraResult(success: Boolean) {
        val raw = pendingCameraFile ?: return
        pendingCameraFile = null
        if (success) {
            processPhoto(Uri.fromFile(raw)) { photoStorage.delete(raw.path) }
        } else {
            photoStorage.delete(raw.path)
        }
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
                    _uiState.update {
                        it.copy(
                            localPhotoPath = file.absolutePath,
                            isProcessingPhoto = false,
                            errors = it.errors - FormKeys.PHOTO,
                            dirty = true,
                        )
                    }
                    photoStorage.delete(old)
                }
                .onFailure {
                    _uiState.update { s -> s.copy(isProcessingPhoto = false, message = "Could not use this photo. Try another one.") }
                }
            afterwards()
        }
    }

    fun removeLocalPhoto() {
        photoStorage.delete(_uiState.value.localPhotoPath)
        _uiState.update { it.copy(localPhotoPath = null, dirty = true) }
    }

    // ---------- Validation and saving ----------

    /** Same rules as the server (REP-4) so errors show before sending. */
    private fun validate(s: ReportFormUiState): Map<String, String> = buildMap {
        val title = s.title.trim()
        if (title.length !in 5..100) put(FormKeys.TITLE, "Title must be 5 to 100 characters")
        if (s.selectedCategory == null) put(FormKeys.CATEGORY, "Choose a category")
        if (s.location.isBlank()) put(FormKeys.LOCATION, "Location is required")
        if (s.eventDate.isBlank()) put(FormKeys.DATE, "Choose the date")
        else if (s.eventDate > Formatters.today()) put(FormKeys.DATE, "Date cannot be in the future")
        if (s.type == ReportType.FOUND) {
            if (s.storageLocation.isBlank()) put(FormKeys.STORAGE, "Say where the item is kept now")
            if (!s.hasPhoto) put(FormKeys.PHOTO, "A photo is required for found items")
        }
        s.selectedCategory?.customFields?.forEach { field ->
            val value = s.attributes[field.key].orEmpty().trim()
            when {
                value.isEmpty() && field.required -> put(FormKeys.attr(field.key), "${field.label} is required")
                value.isNotEmpty() && field.isNumber && value.toDoubleOrNull() == null ->
                    put(FormKeys.attr(field.key), "${field.label} must be a number")
            }
        }
    }

    fun submit() {
        val s = _uiState.value
        val errors = validate(s)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors, message = "Please check the highlighted fields") }
            return
        }
        val form = ReportForm(
            type = s.type,
            categoryId = s.categoryId ?: return,
            title = s.title,
            description = s.description,
            location = s.location,
            eventDate = s.eventDate,
            storageLocation = s.storageLocation,
            attributes = s.attributes.mapValues { it.value.trim() }.filterValues { it.isNotEmpty() },
            showContact = s.showContact,
        )
        val photo = s.localPhotoPath?.let(::File)

        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val result = if (reportId == null) reports.createReport(form, photo) else reports.updateReport(reportId, form, photo)
            result
                .onSuccess { saved ->
                    // FILE-4: the photo is on the server now, so the local copy and the draft can go.
                    photoStorage.delete(s.localPhotoPath)
                    if (reportId == null) draftStore.clear()
                    _uiState.update { it.copy(isSubmitting = false, savedReportId = saved.id, dirty = false) }
                }
                .onFailure { e ->
                    val serverErrors = (e as? ApiException)?.fieldErrors.orEmpty()
                        .mapKeys { (key, _) -> if (key.startsWith("attributes.")) FormKeys.attr(key.removePrefix("attributes.")) else key }
                    _uiState.update { it.copy(isSubmitting = false, errors = serverErrors, message = e.message) }
                }
        }
    }

    /** After the screen opened the saved report: start a fresh, empty form. */
    fun onSavedHandled() {
        if (reportId == null) {
            _uiState.value = ReportFormUiState(isLoading = false, categories = _uiState.value.categories)
        } else {
            _uiState.update { it.copy(savedReportId = null) }
        }
    }

    /** FILE-2: keep the unfinished form (and its photo) for later. */
    fun saveDraft() {
        val s = _uiState.value
        // NonCancellable: the screen may close right after this call, but the file must still be written.
        viewModelScope.launch(NonCancellable) {
            draftStore.save(
                ReportDraft(
                    type = s.type.name,
                    categoryId = s.categoryId,
                    title = s.title,
                    description = s.description,
                    location = s.location,
                    eventDate = s.eventDate,
                    storageLocation = s.storageLocation,
                    attributes = s.attributes,
                    showContact = s.showContact,
                    photoPath = s.localPhotoPath,
                )
            )
            _uiState.update { it.copy(dirty = false, message = "Draft saved on this phone") }
        }
    }

    /** Throws the form away, together with its draft file and local photo. */
    fun discard() {
        val s = _uiState.value
        viewModelScope.launch(NonCancellable) {
            if (reportId == null) {
                draftStore.clear()
                photoStorage.delete(s.localPhotoPath)
                _uiState.value = ReportFormUiState(isLoading = false, categories = s.categories)
            } else {
                photoStorage.delete(s.localPhotoPath)
                _uiState.update { it.copy(localPhotoPath = null, dirty = false) }
            }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun fillFrom(report: Report) = _uiState.update {
        it.copy(
            isLoading = false,
            type = report.type,
            categoryId = report.category.id,
            title = report.title,
            description = report.description.orEmpty(),
            location = report.location,
            eventDate = report.eventDate,
            storageLocation = report.storageLocation.orEmpty(),
            attributes = report.attributes,
            showContact = report.showContact,
            existingPhotoUrl = report.photoUrl,
            dirty = false,
        )
    }

    private fun fillFrom(draft: ReportDraft) = _uiState.update {
        it.copy(
            isLoading = false,
            type = if (draft.type == ReportType.FOUND.name) ReportType.FOUND else ReportType.LOST,
            categoryId = draft.categoryId,
            title = draft.title.orEmpty(),
            description = draft.description.orEmpty(),
            location = draft.location.orEmpty(),
            eventDate = draft.eventDate.orEmpty().ifBlank { Formatters.today() },
            storageLocation = draft.storageLocation.orEmpty(),
            attributes = draft.attributes.orEmpty(),
            showContact = draft.showContact,
            // The photo file may have been removed by the system: only keep it if it still exists.
            localPhotoPath = draft.photoPath?.takeIf { path -> File(path).exists() },
            dirty = false,
        )
    }

    companion object {
        /** Route "report/new" creates; "report/{id}/edit" edits. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as UMYFindApp
                val id = createSavedStateHandle().get<String>("id")?.toIntOrNull()
                ReportFormViewModel(
                    reportId = id,
                    reports = app.container.reportRepository,
                    categoryRepository = app.container.categoryRepository,
                    photoStorage = app.container.photoStorage,
                    draftStore = app.container.draftStore,
                )
            }
        }
    }
}
