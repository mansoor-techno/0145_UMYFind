package id.ac.umy.umyfind.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.local.SavedItemsStore
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.data.model.Role
import id.ac.umy.umyfind.data.model.toSavedItem
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportDetailUiState(
    val report: Report? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    /** The report was deleted or never existed (SAV-3: "no longer available"). */
    val notFound: Boolean = false,
    val isAdmin: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleting: Boolean = false,
    val isChangingStatus: Boolean = false,
    val deleted: Boolean = false,
    val message: String? = null,
) {
    /** REP-8: owner while OPEN, or any admin. */
    val canEdit: Boolean
        get() = report != null && (isAdmin || (report.isOwner && report.status == ReportStatus.OPEN))

    /**
     * DSH-4: the status changes an admin may make. CLAIMED is only reached
     * by approving a claim (CLM-9), and RETURNED is final.
     */
    val statusChanges: List<ReportStatus>
        get() = if (!isAdmin || report == null) emptyList() else when (report.status) {
            ReportStatus.OPEN -> listOf(ReportStatus.CLOSED)
            ReportStatus.CLOSED -> listOf(ReportStatus.OPEN)
            ReportStatus.CLAIMED -> listOf(ReportStatus.RETURNED)
            ReportStatus.RETURNED -> emptyList()
        }

    /** REP-9: owner without an approved claim, or any admin. */
    val canDelete: Boolean
        get() = report != null && (isAdmin || (report.isOwner && report.approvedClaimCount == 0))
}

/** Report detail (REP-7) with bookmark (SAV-2, SAV-5) and delete (REP-9). */
class ReportDetailViewModel(
    private val reportId: Int,
    private val reports: ReportRepository,
    private val savedItems: SavedItemsStore,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportDetailUiState())
    val uiState: StateFlow<ReportDetailUiState> = _uiState.asStateFlow()

    init {
        load()
        // Reload after this report is edited on the form screen.
        viewModelScope.launch {
            var first = true
            reports.changes.collect {
                if (!first && !_uiState.value.deleted) load()
                first = false
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            savedItems.reload()
            val isAdmin = sessionStore.current()?.user?.role == Role.ADMIN
            reports.getReport(reportId)
                .onSuccess { report ->
                    _uiState.update {
                        it.copy(
                            report = report,
                            isLoading = false,
                            isAdmin = isAdmin,
                            isSaved = savedItems.isSaved(report.id),
                        )
                    }
                }
                .onFailure { e ->
                    val notFound = (e as? ApiException)?.code == 404
                    _uiState.update {
                        it.copy(isLoading = false, notFound = notFound, errorMessage = e.message, isAdmin = isAdmin)
                    }
                }
        }
    }

    /** Bookmark on / off. Saved items live in a local file (SRS 3.7). */
    fun toggleSaved() {
        val report = _uiState.value.report ?: return
        viewModelScope.launch {
            if (savedItems.isSaved(report.id)) {
                savedItems.remove(report.id)
                _uiState.update { it.copy(isSaved = false, message = "Removed from saved items") }
            } else {
                savedItems.add(report.toSavedItem())
                _uiState.update { it.copy(isSaved = true, message = "Saved. Find it in the Saved tab.") }
            }
        }
    }

    fun delete() {
        _uiState.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            reports.deleteReport(reportId)
                .onSuccess {
                    savedItems.remove(reportId)
                    _uiState.update { it.copy(isDeleting = false, deleted = true) }
                }
                .onFailure { e -> _uiState.update { it.copy(isDeleting = false, message = e.message) } }
        }
    }

    /** DSH-4: admin status change. */
    fun changeStatus(status: ReportStatus) {
        _uiState.update { it.copy(isChangingStatus = true) }
        viewModelScope.launch {
            reports.changeStatus(reportId, status)
                .onSuccess { report ->
                    _uiState.update {
                        it.copy(report = report, isChangingStatus = false, message = "Status changed to ${status.label}")
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isChangingStatus = false, message = e.message) } }
        }
    }

    /** SAV-3: a saved report that was deleted on the server can be removed from Saved here. */
    fun removeFromSaved() {
        viewModelScope.launch {
            savedItems.remove(reportId)
            _uiState.update { it.copy(isSaved = false, message = "Removed from saved items") }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        /** The report id comes from the navigation route "report/{id}". */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as UMYFindApp
                val id = createSavedStateHandle().get<String>("id")?.toIntOrNull() ?: 0
                ReportDetailViewModel(
                    reportId = id,
                    reports = app.container.reportRepository,
                    savedItems = app.container.savedItemsStore,
                    sessionStore = app.container.sessionStore,
                )
            }
        }
    }
}
