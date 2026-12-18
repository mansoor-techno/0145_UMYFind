package id.ac.umy.umyfind.data.remote

import id.ac.umy.umyfind.BuildConfig
import id.ac.umy.umyfind.data.local.SessionStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Builds the Retrofit clients used by the repositories. */
class ApiClient(sessionStore: SessionStore) {

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        redactHeader("Authorization")
    }

    private fun baseClient() = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(logging)

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        // JSON <-> Kotlin classes with kotlinx.serialization (SRS 4.3)
        .addConverterFactory(AppJson.asConverterFactory("application/json".toMediaType()))
        .build()

    /** Client without token handling, used only to refresh tokens. */
    private val refreshService: ApiService by lazy {
        retrofit(baseClient().build()).create(ApiService::class.java)
    }

    /** Main client: adds the access token and refreshes it on 401. */
    val service: ApiService = retrofit(
        baseClient()
            .addInterceptor(AuthInterceptor(sessionStore))
            .authenticator(TokenAuthenticator(sessionStore) { refreshService })
            .build(),
    ).create(ApiService::class.java)
}
