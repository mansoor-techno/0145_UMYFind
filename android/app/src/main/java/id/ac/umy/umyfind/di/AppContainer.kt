package id.ac.umy.umyfind.di

import android.content.Context
import com.google.gson.Gson
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.remote.ApiClient
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.data.repository.CategoryRepository

/**
 * Creates the app's shared objects once (simple manual dependency injection).
 * ViewModels get their repositories from here.
 */
class AppContainer(context: Context) {
    private val gson = Gson()

    val sessionStore = SessionStore(context.applicationContext, gson)

    private val apiClient = ApiClient(sessionStore, gson)

    val authRepository = AuthRepository(apiClient.service, sessionStore)
    val categoryRepository = CategoryRepository(apiClient.service)
}
