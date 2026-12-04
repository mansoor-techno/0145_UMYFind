package id.ac.umy.umyfind.data.repository

import id.ac.umy.umyfind.data.local.Session
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.User
import id.ac.umy.umyfind.data.model.toUser
import id.ac.umy.umyfind.data.remote.ApiService
import id.ac.umy.umyfind.data.remote.apiCall
import id.ac.umy.umyfind.data.remote.dto.LoginRequest
import id.ac.umy.umyfind.data.remote.dto.RefreshRequest
import id.ac.umy.umyfind.data.remote.dto.RegisterRequest
import kotlinx.coroutines.flow.Flow

/** Everything about logging in and out (SRS 3.1). ViewModels talk to this, never to Retrofit directly. */
class AuthRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) {
    val session: Flow<Session?> = sessionStore.session

    suspend fun currentSession(): Session? = sessionStore.current()

    suspend fun register(
        fullName: String,
        nim: String,
        email: String,
        phone: String?,
        password: String,
    ): Result<User> = apiCall {
        api.register(RegisterRequest(fullName, nim, email, phone, password))
    }.map { it.user.toUser() }

    /** Logs in and stores the tokens (AUTH-5, AUTH-6). */
    suspend fun login(email: String, password: String): Result<User> {
        return apiCall { api.login(LoginRequest(email, password)) }.map { data ->
            val user = data.user.toUser()
            sessionStore.save(data.accessToken, data.refreshToken, user)
            user
        }
    }

    /** Checks the stored session with the server. The token is refreshed automatically if needed. */
    suspend fun refreshProfile(): Result<User> {
        return apiCall { api.me() }.map { data ->
            val user = data.user.toUser()
            sessionStore.current()?.let { sessionStore.save(it.accessToken, it.refreshToken, user) }
            user
        }
    }

    /** AUTH-8: revoke the refresh token on the server, then clear local tokens. */
    suspend fun logout() {
        val session = sessionStore.current()
        if (session != null) {
            apiCall { api.logout(RefreshRequest(session.refreshToken)) }
        }
        sessionStore.clear()
    }

    suspend fun clearSession() = sessionStore.clear()
}
