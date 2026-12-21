package id.ac.umy.umyfind.data

import android.content.Context
import id.ac.umy.umyfind.data.local.DraftStore
import id.ac.umy.umyfind.data.local.PhotoStorage
import id.ac.umy.umyfind.data.local.SavedItemsStore
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.remote.ApiClient
import id.ac.umy.umyfind.data.repository.AuthRepository
import id.ac.umy.umyfind.data.repository.CategoryRepository
import id.ac.umy.umyfind.data.repository.ClaimRepository
import id.ac.umy.umyfind.data.repository.ReportRepository
import id.ac.umy.umyfind.data.repository.UserRepository

/**
 * Creates the app's shared objects once (simple manual dependency injection).
 * ViewModels get their repositories from here.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val sessionStore = SessionStore(appContext)

    private val apiClient = ApiClient(sessionStore)

    // Data from the REST API
    val authRepository = AuthRepository(apiClient.service, sessionStore)
    val categoryRepository = CategoryRepository(apiClient.service)
    val reportRepository = ReportRepository(apiClient.service)
    val claimRepository = ClaimRepository(apiClient.service, reportRepository)
    val userRepository = UserRepository(apiClient.service, sessionStore)

    // Local files on the phone (Guideline D.9)
    val photoStorage = PhotoStorage(appContext)
    val draftStore = DraftStore(appContext, sessionStore)
    val savedItemsStore = SavedItemsStore(appContext, sessionStore)
}
