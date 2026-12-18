package id.ac.umy.umyfind.ui.reports

import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.Category
import id.ac.umy.umyfind.data.model.ReportFilters
import id.ac.umy.umyfind.data.model.ReportPage
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.data.repository.CategoryRepository
import id.ac.umy.umyfind.data.repository.ReportRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Home feed (REP-6): newest reports, with All / Lost / Found tabs. */
class HomeFeedViewModel(private val reports: ReportRepository) : PagedReportsViewModel() {

    private val _type = MutableStateFlow<ReportType?>(null)
    val type: StateFlow<ReportType?> = _type.asStateFlow()

    init {
        reload()
        refreshOnChanges(reports.changes)
    }

    fun selectType(type: ReportType?) {
        if (_type.value == type) return
        _type.value = type
        reload()
    }

    override suspend fun fetchPage(page: Int): Result<ReportPage> =
        reports.getReports(ReportFilters(type = _type.value), page)

    companion object {
        val Factory = appViewModelFactory { HomeFeedViewModel(it.reportRepository) }
    }
}

/**
 * Search with filters (REP-10). Students and admins share this screen;
 * admins also see CLOSED reports (the server decides that by role).
 */
class SearchViewModel(
    private val reports: ReportRepository,
    private val categoryRepository: CategoryRepository,
) : PagedReportsViewModel() {

    private val _filters = MutableStateFlow(ReportFilters())
    val filters: StateFlow<ReportFilters> = _filters.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    init {
        reload()
        refreshOnChanges(reports.changes)
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { _categories.value = it }
        }
    }

    fun onQueryChange(query: String) {
        _filters.update { it.copy(query = query) }
        reloadAfterTyping()
    }

    /** Applies the filters chosen in the filter sheet. */
    fun applyFilters(filters: ReportFilters) {
        _filters.value = filters.copy(query = _filters.value.query)
        reload()
    }

    fun clearFilters() = applyFilters(ReportFilters())

    override suspend fun fetchPage(page: Int): Result<ReportPage> =
        reports.getReports(_filters.value, page)

    companion object {
        val Factory = appViewModelFactory { SearchViewModel(it.reportRepository, it.categoryRepository) }
    }
}

/** My Reports (REP-11): the student's own reports and their status. */
class MyReportsViewModel(private val reports: ReportRepository) : PagedReportsViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _status = MutableStateFlow<ReportStatus?>(null)
    val status: StateFlow<ReportStatus?> = _status.asStateFlow()

    init {
        reload()
        refreshOnChanges(reports.changes)
    }

    fun onQueryChange(value: String) {
        _query.value = value
        reloadAfterTyping()
    }

    fun selectStatus(status: ReportStatus?) {
        _status.value = status
        reload()
    }

    override suspend fun fetchPage(page: Int): Result<ReportPage> =
        reports.getMyReports(_query.value, _status.value, page)

    companion object {
        val Factory = appViewModelFactory { MyReportsViewModel(it.reportRepository) }
    }
}
