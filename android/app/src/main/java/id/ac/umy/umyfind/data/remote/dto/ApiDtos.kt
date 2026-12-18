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

@Serializable
data class CategoryData(
    val category: CategoryDto,
)

/** Body for creating or editing a category (CAT-1, CAT-3). */
@Serializable
data class CategoryRequest(
    val name: String,
    val icon: String,
    val customFields: List<CustomFieldRequest>,
)

@Serializable
data class CustomFieldRequest(
    val label: String,
    val type: String,
    val required: Boolean,
)

// ---------- Item reports ----------

@Serializable
data class ReportCategoryDto(
    val id: Int,
    val name: String,
    val icon: String,
    val customFields: List<CustomFieldDto> = emptyList(),
)

@Serializable
data class ReporterDto(
    val id: Int,
    val fullName: String,
    val phone: String? = null,
)

@Serializable
data class ReportDto(
    val id: Int,
    val type: String,
    val title: String,
    val description: String? = null,
    val location: String,
    val eventDate: String,
    val storageLocation: String? = null,
    val photoUrl: String? = null,
    val attributes: Map<String, String> = emptyMap(),
    val showContact: Boolean = false,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
    val category: ReportCategoryDto,
    val reporter: ReporterDto,
    val claimCount: Int = 0,
    val approvedClaimCount: Int = 0,
    val isOwner: Boolean = false,
)

@Serializable
data class ReportsPageData(
    val reports: List<ReportDto>,
    val page: Int,
    val total: Int,
    val hasMore: Boolean,
)

@Serializable
data class ReportData(
    val report: ReportDto,
)
