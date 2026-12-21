package id.ac.umy.umyfind.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.Page
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What a paged list shows: items plus loading, error and paging state. */
data class PagedState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val page: Int = 0,
    val hasMore: Boolean = false,
)

/**
 * Shared logic for the claim and student lists: first page, pull to refresh,
 * "Load more" pages of 20 and search 400 ms after the user stops typing (same as reports).
 */
abstract class PagedListViewModel<T>(private val keyOf: (T) -> Any) : ViewModel() {

    private val _list = MutableStateFlow(PagedState<T>())
    val list: StateFlow<PagedState<T>> = _list.asStateFlow()

    private var job: Job? = null

    protected abstract suspend fun fetchPage(page: Int): Result<Page<T>>

    fun reload() {
        job?.cancel()
        job = viewModelScope.launch { loadFirstPage(refreshing = false) }
    }

    fun refresh() {
        job?.cancel()
        job = viewModelScope.launch { loadFirstPage(refreshing = true) }
    }

    protected fun reloadAfterTyping() {
        job?.cancel()
        job = viewModelScope.launch {
            delay(400)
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
                            items = (it.items + page.items).distinctBy(keyOf),
                            page = page.page,
                            hasMore = page.hasMore,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { e -> _list.update { it.copy(isLoadingMore = false, errorMessage = e.message) } }
        }
    }

    /** Refreshes when data changes elsewhere in the app (a claim reviewed, a student edited...). */
    protected fun refreshOnChanges(changes: StateFlow<Int>) {
        viewModelScope.launch { changes.drop(1).collect { refresh() } }
    }

    private suspend fun loadFirstPage(refreshing: Boolean) {
        _list.update { it.copy(isLoading = !refreshing, isRefreshing = refreshing, errorMessage = null) }
        fetchPage(1)
            .onSuccess { page ->
                _list.value = PagedState(items = page.items, isLoading = false, page = page.page, hasMore = page.hasMore)
            }
            .onFailure { e ->
                _list.update { it.copy(isLoading = false, isRefreshing = false, errorMessage = e.message) }
            }
    }
}
