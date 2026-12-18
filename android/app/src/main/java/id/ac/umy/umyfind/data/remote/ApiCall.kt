package id.ac.umy.umyfind.data.remote

import id.ac.umy.umyfind.data.remote.dto.ApiResponse
import id.ac.umy.umyfind.data.remote.dto.EmptyResponse
import kotlinx.serialization.decodeFromString
import retrofit2.Response
import java.io.IOException

/**
 * An error the UI can show. [fieldErrors] maps a form field (for example "email")
 * to the server's message for that field, so it can appear under the field.
 */
class ApiException(
    message: String,
    val code: Int = 0,
    val fieldErrors: Map<String, String> = emptyMap(),
) : Exception(message)

/**
 * Runs one API request and turns the result into a Kotlin [Result]:
 * success -> the "data" part of the envelope; failure -> [ApiException].
 */
suspend fun <T> apiCall(request: suspend () -> Response<ApiResponse<T>>): Result<T> {
    return try {
        val response = request()
        val body = response.body()
        if (response.isSuccessful && body != null && body.success) {
            @Suppress("UNCHECKED_CAST")
            Result.success(body.data as T)
        } else {
            val error = response.errorBody()?.string()?.let {
                runCatching { AppJson.decodeFromString<EmptyResponse>(it) }.getOrNull()
            }
            Result.failure(
                ApiException(
                    message = error?.message ?: body?.message ?: "Request failed (${response.code()})",
                    code = response.code(),
                    fieldErrors = error?.errors.orEmpty(),
                )
            )
        }
    } catch (e: IOException) {
        Result.failure(ApiException("Cannot reach the server. Check your internet connection and try again."))
    } catch (e: Exception) {
        Result.failure(ApiException(e.message ?: "Something went wrong"))
    }
}
