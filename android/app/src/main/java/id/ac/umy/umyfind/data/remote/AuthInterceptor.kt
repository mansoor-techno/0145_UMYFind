package id.ac.umy.umyfind.data.remote

import id.ac.umy.umyfind.data.local.SessionStore
import okhttp3.Interceptor
import okhttp3.Response

/** Adds "Authorization: Bearer <access token>" to every request (AUTH-6). */
class AuthInterceptor(private val sessionStore: SessionStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = sessionStore.currentBlocking()?.accessToken
        if (token == null || request.header("Authorization") != null) {
            return chain.proceed(request)
        }
        return chain.proceed(
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        )
    }
}
