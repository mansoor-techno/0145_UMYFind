package id.ac.umy.umyfind.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.umy.umyfind.data.model.User
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.di.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The logged-in user and logout (AUTH-8). Used by the student Profile tab and the admin top bar. */
class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val user: StateFlow<User?> = authRepository.session
        .map { it?.user }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /**
     * Clears the session. The app's NavHost watches the session and
     * returns to the Login screen when it becomes empty.
     */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        val Factory = appViewModelFactory { ProfileViewModel(it.authRepository) }
    }
}
