package id.ac.umy.umyfind.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.UserRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import id.ac.umy.umyfind.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val fullName: String = "",
    val phone: String = "",
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val message: String? = null,
)

/** USR-6: edit your own name and phone. */
class EditProfileViewModel(
    private val users: UserRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = sessionStore.current()?.user
            _uiState.update { it.copy(fullName = user?.fullName.orEmpty(), phone = user?.phone.orEmpty()) }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(fullName = value, errors = it.errors - "fullName") }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value, errors = it.errors - "phone") }

    fun save() {
        val s = _uiState.value
        val errors = buildMap {
            Validators.fullName(s.fullName)?.let { put("fullName", it) }
            Validators.phone(s.phone)?.let { put("phone", it) }
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            users.updateProfile(s.fullName, s.phone)
                .onSuccess { _uiState.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errors = (e as? ApiException)?.fieldErrors.orEmpty(), message = e.message)
                    }
                }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        val Factory = appViewModelFactory { EditProfileViewModel(it.userRepository, it.sessionStore) }
    }
}

data class ChangePasswordUiState(
    val current: String = "",
    val new: String = "",
    val confirm: String = "",
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val message: String? = null,
)

/** USR-6: change the password by entering the current one. */
class ChangePasswordViewModel(private val users: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    fun onCurrentChange(v: String) = _uiState.update { it.copy(current = v, errors = it.errors - "currentPassword") }
    fun onNewChange(v: String) = _uiState.update { it.copy(new = v, errors = it.errors - "newPassword") }
    fun onConfirmChange(v: String) = _uiState.update { it.copy(confirm = v, errors = it.errors - "confirm") }

    fun save() {
        val s = _uiState.value
        val errors = buildMap {
            if (s.current.isEmpty()) put("currentPassword", "Current password is required")
            (Validators.password(s.new) ?: if (s.new == s.current) "New password must be different" else null)
                ?.let { put("newPassword", it) }
            Validators.confirmPassword(s.new, s.confirm)?.let { put("confirm", it) }
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            users.changePassword(s.current, s.new)
                .onSuccess { _uiState.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errors = (e as? ApiException)?.fieldErrors.orEmpty(), message = e.message)
                    }
                }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        val Factory = appViewModelFactory { ChangePasswordViewModel(it.userRepository) }
    }
}
