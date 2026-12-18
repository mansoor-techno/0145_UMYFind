package id.ac.umy.umyfind.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.Role
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.ui.appViewModelFactory
import id.ac.umy.umyfind.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the Login screen shows. The screen only draws this state (MVVM). */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** Set after a successful login; the screen then navigates by role (AUTHZ-2). */
    val loggedInRole: Role? = null,
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    fun login() {
        val state = _uiState.value
        val emailError = Validators.email(state.email)
        val passwordError = Validators.required(state.password, "Password")
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            authRepository.login(state.email.trim().lowercase(), state.password)
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, loggedInRole = user.role) }
                }
                .onFailure { e ->
                    val fields = (e as? ApiException)?.fieldErrors.orEmpty()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message,
                            emailError = fields["email"],
                            passwordError = fields["password"],
                        )
                    }
                }
        }
    }

    fun errorShown() = _uiState.update { it.copy(errorMessage = null) }

    companion object {
        val Factory = appViewModelFactory { LoginViewModel(it.authRepository) }
    }
}
