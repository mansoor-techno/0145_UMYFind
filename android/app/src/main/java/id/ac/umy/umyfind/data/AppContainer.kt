package id.ac.umy.umyfind.data

import android.content.Context
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.remote.ApiClient
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.data.repository.CategoryRepository

/**
 * Creates the app's shared objects once (simple manual dependency injection).
 * ViewModels get their repositories from here.
 */
class AppContainer(context: Context) {
    val sessionStore = SessionStore(context.applicationContext)

    private val apiClient = ApiClient(sessionStore)

    val authRepository = AuthRepository(apiClient.service, sessionStore)
    val categoryRepository = CategoryRepository(apiClient.service)
}
