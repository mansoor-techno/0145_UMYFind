package id.ac.umy.umyfind.data.remote.dto

// JSON shapes sent to and received from the UMYFind REST API (SRS 4.4).
// Every response uses the envelope { success, message, data, errors }.

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val errors: Map<String, String>? = null,
)

// ---------- Auth ----------

data class RegisterRequest(
    val fullName: String,
    val nim: String,
    val email: String,
    val phone: String?,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RefreshRequest(
    val refreshToken: String,
)

data class UserDto(
    val id: Int,
    val fullName: String,
    val nim: String?,
    val email: String,
    val phone: String?,
    val role: String,
    val isActive: Boolean = true,
)

data class AuthData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto,
)

data class UserData(
    val user: UserDto,
)

// ---------- Categories ----------

data class CustomFieldDto(
    val key: String,
    val label: String,
    val type: String,
    val required: Boolean = false,
)

data class CategoryDto(
    val id: Int,
    val name: String,
    val icon: String,
    val customFields: List<CustomFieldDto>? = emptyList(),
    val reportCount: Int = 0,
)

data class CategoriesData(
    val categories: List<CategoryDto>,
)
