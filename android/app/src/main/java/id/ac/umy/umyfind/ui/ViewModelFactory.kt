package id.ac.umy.umyfind.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.umy.umyfind.UMYFindApp
import id.ac.umy.umyfind.data.AppContainer

/**
 * Creates a ViewModel factory that can reach the [AppContainer].
 * Usage inside a ViewModel:
 *   companion object { val Factory = appViewModelFactory { LoginViewModel(it.authRepository) } }
 */
inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline create: (AppContainer) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as UMYFindApp
        create(app.container)
    }
}
