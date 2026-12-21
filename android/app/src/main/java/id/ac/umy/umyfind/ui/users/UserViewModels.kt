package id.ac.umy.umyfind.ui.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.model.Page
import id.ac.umy.umyfind.data.model.Student
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.UserRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import id.ac.umy.umyfind.ui.common.PagedListViewModel
import id.ac.umy.umyfind.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** USR-1, USR-5: students searched by name, NIM or email, filtered by active status. */
class StudentsViewModel(private val users: UserRepository) : PagedListViewModel<Student>({ it.id }) {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** null = all, true = active, false = inactive */
    private val _active = MutableStateFlow<Boolean?>(null)
    val active: StateFlow<Boolean?> = _active.asStateFlow()

    init {
        reload()
        refreshOnChanges(users.changes)
    }

    fun onQueryChange(value: String) {
        _query.value = value
        reloadAfterTyping()
    }

    fun selectActive(value: Boolean?) {
        _active.value = value
        reload()
    }

    override suspend fun fetchPage(page: Int): Result<Page<Student>> = users.getStudents(_query.value, _active.value, page)

    companion object {
        val Factory = appViewModelFactory { StudentsViewModel(it.userRepository) }
    }
}

data class StudentFormUiState(
    val isLoading: Boolean = false,
    val loadError: String? = null,
    val fullName: String = "",
    val nim: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val isActive: Boolean = true,
    val reportCount: Int = 0,
    val claimCount: Int = 0,
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val done: Boolean = false,
    val doneMessage: String? = null,
    val message: String? = null,
)

/** USR-2 (create, same rules as AUTH-2), USR-3 (edit, activate/deactivate), USR-4 (delete). Route "user/{id}", 0 = new. */
class StudentFormViewModel(private val studentId: Int, private val users: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentFormUiState(isLoading = studentId != 0))
    val uiState: StateFlow<StudentFormUiState> = _uiState.asStateFlow()

    val isEdit: Boolean get() = studentId != 0

    init {
        if (isEdit) load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            users.getStudent(studentId)
                .onSuccess { s ->
                    _uiState.update {
                        it.copy(
                            isLoading = false, fullName = s.fullName, nim = s.nim, email = s.email,
                            phone = s.phone.orEmpty(), isActive = s.isActive, reportCount = s.reportCount, claimCount = s.claimCount,
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, loadError = e.message) } }
        }
    }

    fun onFullName(v: String) = _uiState.update { it.copy(fullName = v, errors = it.errors - "fullName") }
    fun onNim(v: String) = _uiState.update { it.copy(nim = v, errors = it.errors - "nim") }
    fun onEmail(v: String) = _uiState.update { it.copy(email = v, errors = it.errors - "email") }
    fun onPhone(v: String) = _uiState.update { it.copy(phone = v, errors = it.errors - "phone") }
    fun onPassword(v: String) = _uiState.update { it.copy(password = v, errors = it.errors - "password") }
    fun onActive(v: Boolean) = _uiState.update { it.copy(isActive = v) }

    fun save() {
        val s = _uiState.value
        val errors = buildMap {
            Validators.fullName(s.fullName)?.let { put("fullName", it) }
            Validators.nim(s.nim)?.let { put("nim", it) }
            Validators.email(s.email)?.let { put("email", it) }
            Validators.phone(s.phone)?.let { put("phone", it) }
            if (!isEdit) Validators.password(s.password)?.let { put("password", it) }
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = if (isEdit) users.updateStudent(studentId, s.fullName, s.nim, s.email, s.phone, s.isActive)
            else users.createStudent(s.fullName, s.nim, s.email, s.phone, s.password)
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(isSaving = false, done = true, doneMessage = if (isEdit) "Student updated" else "Student account created")
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errors = (e as? ApiException)?.fieldErrors.orEmpty(), message = e.message)
                    }
                }
        }
    }

    /** USR-4: a student with reports or claims is deactivated instead of deleted. */
    fun deactivate() {
        _uiState.update { it.copy(isActive = false) }
        save()
    }

    /** USR-4: the server refuses (409) when the student has reports or claims. */
    fun delete() {
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            users.deleteStudent(studentId)
                .onSuccess { _uiState.update { it.copy(isSaving = false, done = true, doneMessage = "Student deleted") } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.message) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as UMYFindApp
                val id = createSavedStateHandle().get<String>("id")?.toIntOrNull() ?: 0
                StudentFormViewModel(id, app.container.userRepository)
            }
        }
    }
}
