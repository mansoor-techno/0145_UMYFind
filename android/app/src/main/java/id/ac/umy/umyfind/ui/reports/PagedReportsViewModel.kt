package id.ac.umy.umyfind.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportPage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What a report list screen shows: the items plus loading, error and paging state. */
data class ReportListState(
    val reports: List<Report> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val page: Int = 0,
    val hasMore: Boolean = false,
)

/**
 * Shared logic for every list of reports (Home feed, Search, My Reports, admin Reports):
 * first page, pull to refresh, "load more" pages of 20 (REP-6) and search with a
 * 400 ms pause after typing (REP-10). Subclasses only say how to fetch one page.
 */
abstract class PagedReportsViewModel : ViewModel() {

    private val _list = MutableStateFlow(ReportListState())
    val list: StateFlow<ReportListState> = _list.asStateFlow()

    private var job: Job? = null

    protected abstract suspend fun fetchPage(page: Int): Result<ReportPage>

    /** Loads page 1 again, for example after a filter changed. */
    fun reload() {
        job?.cancel()
        job = viewModelScope.launch { loadFirstPage(refreshing = false) }
    }

    /** Pull to refresh: keep the current items on screen while loading. */
    fun refresh() {
        job?.cancel()
        job = viewModelScope.launch { loadFirstPage(refreshing = true) }
    }

    /** Waits until the user stops typing for 400 ms, then reloads (REP-10). */
    protected fun reloadAfterTyping() {
        job?.cancel()
        job = viewModelScope.launch {
            delay(SEARCH_DELAY_MS)
            loadFirstPage(refreshing = false)
        }
    }

    fun loadMore() {
        val state = _list.value
        if (!state.hasMore || state.isLoading || state.isLoadingMore || state.isRefreshing) return
        _list.update { it.copy(isLoadingMore = true) }
        job = viewModelScope.launch {
            fetchPage(state.page + 1)
                .onSuccess { page ->
                    _list.update {
                        it.copy(
                            reports = (it.reports + page.reports).distinctBy { r -> r.id },
                            page = page.page,
                            hasMore = page.hasMore,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { e -> _list.update { it.copy(isLoadingMore = false, errorMessage = e.message) } }
        }
    }

    fun errorShown() = _list.update { it.copy(errorMessage = null) }

    /** Refreshes the list whenever a report is created, edited or deleted elsewhere in the app. */
    protected fun refreshOnChanges(changes: StateFlow<Int>) {
        viewModelScope.launch {
            changes.drop(1).collect { refresh() }
        }
    }

    private suspend fun loadFirstPage(refreshing: Boolean) {
        _list.update {
            it.copy(isLoading = !refreshing, isRefreshing = refreshing, errorMessage = null)
        }
        fetchPage(1)
            .onSuccess { page ->
                _list.value = ReportListState(
                    reports = page.reports,
                    isLoading = false,
                    page = page.page,
                    hasMore = page.hasMore,
                )
            }
            .onFailure { e ->
                _list.update { it.copy(isLoading = false, isRefreshing = false, errorMessage = e.message) }
            }
    }

    private companion object {
        const val SEARCH_DELAY_MS = 400L
    }
}
