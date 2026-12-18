package id.ac.umy.umyfind.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// JSON shapes sent to and received from the UMYFind REST API (SRS 4.4),
// read and written with kotlinx.serialization (SRS 4.3).
// Every response uses the envelope { success, message, data, errors }.

/** For endpoints whose "data" is empty (null), such as delete and logout. */
typealias EmptyResponse = ApiResponse<JsonElement>

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val errors: Map<String, String>? = null,
)

// ---------- Auth ----------

@Serializable
data class RegisterRequest(
    val fullName: String,
    val nim: String,
    val email: String,
    val phone: String?,
    val password: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class RefreshRequest(
    val refreshToken: String,
)

@Serializable
data class UserDto(
    val id: Int,
    val fullName: String,
    val nim: String? = null,
    val email: String,
    val phone: String? = null,
    val role: String,
    val isActive: Boolean = true,
)

@Serializable
data class AuthData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto,
)

@Serializable
data class UserData(
    val user: UserDto,
)

// ---------- Categories ----------

@Serializable
data class CustomFieldDto(
    val key: String,
    val label: String,
    val type: String,
    val required: Boolean = false,
)

@Serializable
data class CategoryDto(
    val id: Int,
    val name: String,
    val icon: String,
    val customFields: List<CustomFieldDto> = emptyList(),
    val reportCount: Int = 0,
)

@Serializable
data class CategoriesData(
    val categories: List<CategoryDto>,
)
