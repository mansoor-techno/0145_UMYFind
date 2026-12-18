package id.ac.umy.umyfind.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.Category
import id.ac.umy.umyfind.data.repository.CategoryRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoriesUiState(
    val query: String = "",
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

/** Loads categories from the API and searches them by name (CAT-2, CAT-5). */
class CategoriesViewModel(private val repository: CategoryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        load()
    }

    fun load() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch { fetch() }
    }

    /** Searches 400 ms after the user stops typing (same rule as REP-10). */
    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            fetch()
        }
    }

    private suspend fun fetch() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        repository.getCategories(_uiState.value.query)
            .onSuccess { list -> _uiState.update { it.copy(isLoading = false, categories = list) } }
            .onFailure { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
    }

    companion object {
        val Factory = appViewModelFactory { CategoriesViewModel(it.categoryRepository) }
    }
}
