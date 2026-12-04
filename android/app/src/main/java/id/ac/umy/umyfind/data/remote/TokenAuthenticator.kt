package id.ac.umy.umyfind.data.remote

import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.toUser
import id.ac.umy.umyfind.data.remote.dto.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * AUTH-7: when the API answers 401 because the access token expired,
 * OkHttp calls this class. It asks the server for a new token pair once,
 * saves it and repeats the original request. If refreshing fails, the
 * session is cleared and the app returns to the Login screen.
 *
 * [refreshApi] is a separate Retrofit client without this authenticator,
 * so the refresh call itself can never loop.
 */
class TokenAuthenticator(
    private val sessionStore: SessionStore,
    private val refreshApi: () -> ApiService,
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        // Wrong password on login is also a 401: never try to refresh for auth endpoints.
        if (path.endsWith("/auth/login") || path.endsWith("/auth/refresh") || path.endsWith("/auth/register")) {
            return null
        }
        // Already retried once with a fresh token: give up.
        if (response.priorResponse != null) return null

        synchronized(lock) {
            val session = sessionStore.currentBlocking() ?: return null
            val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")

            // Another request refreshed the token while this one waited: just retry with it.
            if (sentToken != null && sentToken != session.accessToken) {
                return response.request.withToken(session.accessToken)
            }

            val result = runCatching {
                refreshApi().refresh(RefreshRequest(session.refreshToken)).execute()
            }.getOrNull()
            val data = result?.body()?.data

            return if (result != null && result.isSuccessful && data != null) {
                runBlocking { sessionStore.save(data.accessToken, data.refreshToken, data.user.toUser()) }
                response.request.withToken(data.accessToken)
            } else {
                // Only log out when the server rejected the refresh token, not on a network error.
                if (result != null) runBlocking { sessionStore.clear() }
                null
            }
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
