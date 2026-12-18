package id.ac.umy.umyfind.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import id.ac.umy.umyfind.data.model.User
import id.ac.umy.umyfind.data.remote.AppJson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val user: User,
)

/**
 * Keeps the logged-in session in Preferences DataStore (AUTH-6).
 * Room is not used anywhere in the app (Guideline D.8).
 */
class SessionStore(private val context: Context) {

    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val USER = stringPreferencesKey("user_json")
    }

    /** Emits the current session, or null when nobody is logged in. */
    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val access = prefs[Keys.ACCESS]
        val refresh = prefs[Keys.REFRESH]
        val userJson = prefs[Keys.USER]
        if (access == null || refresh == null || userJson == null) {
            null
        } else {
            runCatching { AppJson.decodeFromString<User>(userJson) }
                .getOrNull()
                ?.let { Session(access, refresh, it) }
        }
    }

    suspend fun current(): Session? = session.first()

    /** For OkHttp interceptors, which run on a background thread and are not suspend functions. */
    fun currentBlocking(): Session? = runBlocking { current() }

    suspend fun save(accessToken: String, refreshToken: String, user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS] = accessToken
            prefs[Keys.REFRESH] = refreshToken
            prefs[Keys.USER] = AppJson.encodeToString(user)
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
