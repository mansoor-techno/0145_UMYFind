package id.ac.umy.umyfind.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.DashboardStats
import id.ac.umy.umyfind.data.repository.ReportRepository
import id.ac.umy.umyfind.data.repository.UserRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val stats: DashboardStats? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

/** DSH-1, DSH-2: counters, pending claims shortcut and the five newest reports. */
class AdminDashboardViewModel(
    private val reports: ReportRepository,
    private val users: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        load()
        // Claims and reports both bump this counter, so the numbers stay current.
        viewModelScope.launch { reports.changes.drop(1).collect { load() } }
        // The student counter changes when an admin adds or deletes a student.
        viewModelScope.launch { users.changes.drop(1).collect { load() } }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            reports.getDashboardStats()
                .onSuccess { stats -> _uiState.update { it.copy(stats = stats, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
        }
    }

    companion object {
        val Factory = appViewModelFactory { AdminDashboardViewModel(it.reportRepository, it.userRepository) }
    }
}
