package id.ac.umy.umyfind.data.model

import id.ac.umy.umyfind.data.remote.dto.CategoryDto
import id.ac.umy.umyfind.data.remote.dto.UserDto
import kotlinx.serialization.Serializable

// App models used by ViewModels and screens. They are built from the DTOs
// so the UI does not depend on the exact JSON shape.

enum class Role { STUDENT, ADMIN }

/** Saved in DataStore as JSON with kotlinx.serialization, so it is @Serializable. */
@Serializable
data class User(
    val id: Int,
    val fullName: String,
    val nim: String?,
    val email: String,
    val phone: String?,
    val role: Role,
)

data class CustomField(
    val key: String,
    val label: String,
    val isNumber: Boolean,
    val required: Boolean,
)

data class Category(
    val id: Int,
    val name: String,
    val icon: String,
    val customFields: List<CustomField>,
    val reportCount: Int,
)

fun UserDto.toUser() = User(
    id = id,
    fullName = fullName,
    nim = nim,
    email = email,
    phone = phone,
    role = if (role == "ADMIN") Role.ADMIN else Role.STUDENT,
)

fun CategoryDto.toCategory() = Category(
    id = id,
    name = name,
    icon = icon,
    customFields = customFields.orEmpty().map {
        CustomField(key = it.key, label = it.label, isNumber = it.type == "number", required = it.required)
    },
    reportCount = reportCount,
)
