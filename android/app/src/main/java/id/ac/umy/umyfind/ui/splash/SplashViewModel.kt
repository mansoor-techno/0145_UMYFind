package id.ac.umy.umyfind.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.Role
import id.ac.umy.umyfind.data.remote.ApiException
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.di.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SplashDestination { LOADING, LOGIN, STUDENT_HOME, ADMIN_HOME }

/**
 * Decides where the app starts (SRS 3.1.2, step 1):
 * no stored session -> Login; valid session -> the home screen for the user's role.
 */
class SplashViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _destination = MutableStateFlow(SplashDestination.LOADING)
    val destination: StateFlow<SplashDestination> = _destination.asStateFlow()

    init {
        viewModelScope.launch { checkSession() }
    }

    private suspend fun checkSession() {
        val session = authRepository.currentSession()
        if (session == null) {
            _destination.value = SplashDestination.LOGIN
            return
        }
        val result = authRepository.refreshProfile()
        val role = result.getOrNull()?.role
        val error = result.exceptionOrNull()
        _destination.value = when {
            role != null -> role.toDestination()
            // The server rejected the session (expired, deactivated or deleted): log in again.
            error is ApiException && error.code in listOf(401, 403, 404) -> {
                authRepository.clearSession()
                SplashDestination.LOGIN
            }
            // No internet: keep the stored session so the user is not logged out.
            else -> session.user.role.toDestination()
        }
    }

    private fun Role.toDestination() =
        if (this == Role.ADMIN) SplashDestination.ADMIN_HOME else SplashDestination.STUDENT_HOME

    companion object {
        val Factory = appViewModelFactory { SplashViewModel(it.authRepository) }
    }
}
