package id.ac.umy.umyfind.ui.claims

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.Claim
import id.ac.umy.umyfind.data.model.ClaimStatus
import id.ac.umy.umyfind.data.model.Role
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.ClaimRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClaimDetailUiState(
    val claim: Claim? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val notFound: Boolean = false,
    val isAdmin: Boolean = false,
    val isWorking: Boolean = false,
    val cancelled: Boolean = false,
    val message: String? = null,
) {
    /** CLM-5, CLM-6: the claimant can edit or cancel while PENDING. */
    val canEditOrCancel: Boolean
        get() = claim != null && !isAdmin && claim.isOwner && claim.status == ClaimStatus.PENDING

    /** CLM-8: the admin reviews PENDING claims. */
    val canReview: Boolean
        get() = claim != null && isAdmin && claim.status == ClaimStatus.PENDING
}

/** Claim detail (CLM-4) with cancel (CLM-6) and admin approve or reject (CLM-8, CLM-9). */
class ClaimDetailViewModel(
    private val claimId: Int,
    private val claims: ClaimRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimDetailUiState())
    val uiState: StateFlow<ClaimDetailUiState> = _uiState.asStateFlow()

    init {
        load()
        // Reload after the claim is edited on the form screen.
        viewModelScope.launch {
            claims.changes.drop(1).collect { if (!_uiState.value.cancelled) load() }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val isAdmin = sessionStore.current()?.user?.role == Role.ADMIN
            claims.getClaim(claimId)
                .onSuccess { claim -> _uiState.update { it.copy(claim = claim, isLoading = false, isAdmin = isAdmin) } }
                .onFailure { e ->
                    val notFound = (e as? ApiException)?.code == 404
                    _uiState.update { it.copy(isLoading = false, notFound = notFound, errorMessage = e.message, isAdmin = isAdmin) }
                }
        }
    }

    fun cancel() {
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            claims.cancelClaim(claimId)
                .onSuccess { _uiState.update { it.copy(isWorking = false, cancelled = true) } }
                .onFailure { e -> _uiState.update { it.copy(isWorking = false, message = e.message) } }
        }
    }

    fun review(approve: Boolean, note: String) {
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            claims.reviewClaim(claimId, approve, note)
                .onSuccess { claim ->
                    _uiState.update {
                        it.copy(
                            claim = claim,
                            isWorking = false,
                            message = if (approve) "Claim approved. The report is now Claimed." else "Claim rejected.",
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isWorking = false, message = e.message) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as UMYFindApp
                val id = createSavedStateHandle().get<String>("id")?.toIntOrNull() ?: 0
                ClaimDetailViewModel(id, app.container.claimRepository, app.container.sessionStore)
            }
        }
    }
}
