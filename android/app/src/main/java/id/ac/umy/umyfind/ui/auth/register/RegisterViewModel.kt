package id.ac.umy.umyfind.ui.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.di.appViewModelFactory
import id.ac.umy.umyfind.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Form fields of the Register screen. */
enum class RegisterField { FULL_NAME, NIM, EMAIL, PHONE, PASSWORD, CONFIRM_PASSWORD }

data class RegisterUiState(
    val values: Map<RegisterField, String> = RegisterField.entries.associateWith { "" },
    val errors: Map<RegisterField, String> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registered: Boolean = false,
) {
    fun value(field: RegisterField) = values[field].orEmpty()
    fun error(field: RegisterField) = errors[field]
}

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onChange(field: RegisterField, value: String) = _uiState.update {
        it.copy(values = it.values + (field to value), errors = it.errors - field, errorMessage = null)
    }

    /** AUTH-2: check every field, then call the API (AUTH-1). */
    fun register() {
        val s = _uiState.value
        val errors = buildMap {
            Validators.fullName(s.value(RegisterField.FULL_NAME))?.let { put(RegisterField.FULL_NAME, it) }
            Validators.nim(s.value(RegisterField.NIM))?.let { put(RegisterField.NIM, it) }
            Validators.email(s.value(RegisterField.EMAIL))?.let { put(RegisterField.EMAIL, it) }
            Validators.phone(s.value(RegisterField.PHONE))?.let { put(RegisterField.PHONE, it) }
            Validators.password(s.value(RegisterField.PASSWORD))?.let { put(RegisterField.PASSWORD, it) }
            Validators.confirmPassword(s.value(RegisterField.PASSWORD), s.value(RegisterField.CONFIRM_PASSWORD))
                ?.let { put(RegisterField.CONFIRM_PASSWORD, it) }
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            authRepository.register(
                fullName = s.value(RegisterField.FULL_NAME).trim(),
                nim = s.value(RegisterField.NIM).trim(),
                email = s.value(RegisterField.EMAIL).trim().lowercase(),
                phone = s.value(RegisterField.PHONE).trim().ifBlank { null },
                password = s.value(RegisterField.PASSWORD),
            ).onSuccess {
                _uiState.update { it.copy(isLoading = false, registered = true) }
            }.onFailure { e ->
                // AUTH-3: e.g. "This email is already registered" appears under the email field.
                val serverErrors = (e as? ApiException)?.fieldErrors.orEmpty().mapNotNull { (key, message) ->
                    serverKeyToField(key)?.let { it to message }
                }.toMap()
                _uiState.update { it.copy(isLoading = false, errors = serverErrors, errorMessage = e.message) }
            }
        }
    }

    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }

    private fun serverKeyToField(key: String) = when (key) {
        "fullName" -> RegisterField.FULL_NAME
        "nim" -> RegisterField.NIM
        "email" -> RegisterField.EMAIL
        "phone" -> RegisterField.PHONE
        "password" -> RegisterField.PASSWORD
        else -> null
    }

    companion object {
        val Factory = appViewModelFactory { RegisterViewModel(it.authRepository) }
    }
}
