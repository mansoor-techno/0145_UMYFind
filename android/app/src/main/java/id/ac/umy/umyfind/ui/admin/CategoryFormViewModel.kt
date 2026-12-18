package id.ac.umy.umyfind.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.model.CustomField
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One editable row of the custom field editor. */
data class FieldRow(
    val label: String = "",
    val isNumber: Boolean = false,
    val required: Boolean = false,
)

data class CategoryFormUiState(
    val isEdit: Boolean = false,
    val isLoading: Boolean = false,
    val name: String = "",
    val icon: String = "other",
    val fields: List<FieldRow> = emptyList(),
    val reportCount: Int = 0,
    val nameError: String? = null,
    val fieldErrors: Map<Int, String> = emptyMap(),
    val isSaving: Boolean = false,
    val message: String? = null,
    /** Saved or deleted: the screen goes back to the list. */
    val done: Boolean = false,
)

/** CAT-1, CAT-3, CAT-4: create, edit and delete a category with up to 5 dynamic fields. */
class CategoryFormViewModel(
    private val categoryId: Int?,
    private val repository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryFormUiState(isEdit = categoryId != null, isLoading = categoryId != null))
    val uiState: StateFlow<CategoryFormUiState> = _uiState.asStateFlow()

    init {
        if (categoryId != null) load(categoryId)
    }

    private fun load(id: Int) {
        viewModelScope.launch {
            repository.getCategories()
                .onSuccess { list ->
                    val category = list.firstOrNull { it.id == id }
                    if (category == null) {
                        _uiState.update { it.copy(isLoading = false, message = "Category not found", done = true) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                name = category.name,
                                icon = category.icon,
                                reportCount = category.reportCount,
                                fields = category.customFields.map { f -> FieldRow(f.label, f.isNumber, f.required) },
                            )
                        }
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, message = e.message) } }
        }
    }

    fun setName(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun setIcon(value: String) = _uiState.update { it.copy(icon = value) }

    fun addField() = _uiState.update {
        if (it.fields.size >= MAX_FIELDS) it else it.copy(fields = it.fields + FieldRow())
    }

    fun updateField(index: Int, row: FieldRow) = _uiState.update {
        it.copy(fields = it.fields.toMutableList().also { list -> list[index] = row }, fieldErrors = it.fieldErrors - index)
    }

    fun removeField(index: Int) = _uiState.update {
        it.copy(fields = it.fields.filterIndexed { i, _ -> i != index }, fieldErrors = emptyMap())
    }

    fun save() {
        val s = _uiState.value
        val name = s.name.trim()
        val nameError = if (name.length !in 3..40) "Name must be 3 to 40 characters" else null
        val labels = s.fields.map { it.label.trim().lowercase() }
        val fieldErrors = s.fields.mapIndexedNotNull { i, row ->
            when {
                row.label.isBlank() -> i to "Label is required"
                labels.count { it == row.label.trim().lowercase() } > 1 -> i to "Labels must be different"
                else -> null
            }
        }.toMap()
        if (nameError != null || fieldErrors.isNotEmpty()) {
            _uiState.update { it.copy(nameError = nameError, fieldErrors = fieldErrors) }
            return
        }

        val fields = s.fields.map { CustomField(key = "", label = it.label, isNumber = it.isNumber, required = it.required) }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = if (categoryId == null) {
                repository.createCategory(name, s.icon, fields)
            } else {
                repository.updateCategory(categoryId, name, s.icon, fields)
            }
            result
                .onSuccess { _uiState.update { it.copy(isSaving = false, done = true) } }
                .onFailure { e ->
                    val nameMsg = (e as? ApiException)?.fieldErrors?.get("name")
                    _uiState.update { it.copy(isSaving = false, nameError = nameMsg, message = e.message) }
                }
        }
    }

    /** CAT-4: the server refuses when reports still use this category, and the message explains why. */
    fun delete() {
        val id = categoryId ?: return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.deleteCategory(id)
                .onSuccess { _uiState.update { it.copy(isSaving = false, done = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.message) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        const val MAX_FIELDS = 5

        /** Route "admin/category/{id}"; id 0 means a new category. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as UMYFindApp
                val id = createSavedStateHandle().get<String>("id")?.toIntOrNull()?.takeIf { it > 0 }
                CategoryFormViewModel(id, app.container.categoryRepository)
            }
        }
    }
}
