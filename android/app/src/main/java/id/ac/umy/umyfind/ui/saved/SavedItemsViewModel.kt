package id.ac.umy.umyfind.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.local.SavedItemsStore
import id.ac.umy.umyfind.data.model.SavedItem
import id.ac.umy.umyfind.ui.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavedItemsUiState(
    val query: String = "",
    val items: List<SavedItem> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
)

/**
 * Saved Items screen (SRS 3.7): create happens on the report detail (bookmark),
 * this screen reads, searches, edits notes and deletes. All data is in a local JSON file.
 */
class SavedItemsViewModel(private val store: SavedItemsStore) : ViewModel() {

    private val query = MutableStateFlow("")
    private val loading = MutableStateFlow(true)
    private val refreshing = MutableStateFlow(false)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val uiState: StateFlow<SavedItemsUiState> = combine(store.items, query, loading, refreshing) { items, q, isLoading, isRefreshing ->
        SavedItemsUiState(
            query = q,
            items = store.search(q),
            totalCount = items.size,
            isLoading = isLoading,
            isRefreshing = isRefreshing,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedItemsUiState())

    init {
        reload()
    }

    /** SAV-3: read the file again (it may have changed from the report screens). */
    fun reload(pulled: Boolean = false) {
        viewModelScope.launch {
            refreshing.value = pulled
            store.reload()
            loading.value = false
            refreshing.value = false
            if (store.consumeResetFlag()) {
                _message.value = "Your saved items file was damaged and has been reset."
            }
        }
    }

    /** SAV-6 */
    fun onQueryChange(value: String) {
        query.value = value
    }

    /** SAV-4 */
    fun updateNote(reportId: Int, note: String) {
        viewModelScope.launch {
            store.updateNote(reportId, note)
            _message.value = "Note saved"
        }
    }

    /** SAV-5 */
    fun remove(item: SavedItem) {
        viewModelScope.launch {
            store.remove(item.reportId)
            _message.value = "Removed \"${item.title}\""
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            store.clear()
            _message.value = "All saved items removed"
        }
    }

    fun messageShown() = _message.update { null }

    companion object {
        val Factory = appViewModelFactory { SavedItemsViewModel(it.savedItemsStore) }
    }
}
