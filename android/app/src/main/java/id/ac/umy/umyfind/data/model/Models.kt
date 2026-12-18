package id.ac.umy.umyfind.data.model

import id.ac.umy.umyfind.data.remote.dto.CategoryDto
import id.ac.umy.umyfind.data.remote.dto.CustomFieldDto
import id.ac.umy.umyfind.data.remote.dto.ReportDto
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

private fun List<CustomFieldDto>.toFields() = map {
    CustomField(key = it.key, label = it.label, isNumber = it.type == "number", required = it.required)
}

fun CategoryDto.toCategory() = Category(
    id = id,
    name = name,
    icon = icon,
    customFields = customFields.toFields(),
    reportCount = reportCount,
)

// ---------- Item reports (SRS 3.3) ----------

@Serializable
enum class ReportType(val label: String) {
    LOST("Lost"),
    FOUND("Found"),
}

/** Report lifecycle (SRS 3.9 status table). */
enum class ReportStatus(val label: String) {
    OPEN("Open"),
    CLAIMED("Claimed"),
    RETURNED("Returned"),
    CLOSED("Closed"),
}

data class Report(
    val id: Int,
    val type: ReportType,
    val title: String,
    val description: String?,
    val location: String,
    /** "YYYY-MM-DD" */
    val eventDate: String,
    val storageLocation: String?,
    /** Server path such as "/uploads/abc.jpg", or null. */
    val photoUrl: String?,
    /** Values of the category's custom fields, by field key. */
    val attributes: Map<String, String>,
    val showContact: Boolean,
    val status: ReportStatus,
    val createdAt: String,
    val updatedAt: String,
    val category: Category,
    val reporterId: Int,
    val reporterName: String,
    /** Only filled when the reporter chose to show it (REP-7). */
    val reporterPhone: String?,
    val claimCount: Int,
    val approvedClaimCount: Int,
    val isOwner: Boolean,
)

data class ReportPage(
    val reports: List<Report>,
    val page: Int,
    val total: Int,
    val hasMore: Boolean,
)

/** Search filters (REP-10). Null means "any". */
data class ReportFilters(
    val query: String = "",
    val type: ReportType? = null,
    val categoryId: Int? = null,
    val status: ReportStatus? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
) {
    val activeCount: Int
        get() = listOfNotNull(type, categoryId, status, fromDate, toDate).size
}

/** What the user typed in the report form (REP-1). */
data class ReportForm(
    val type: ReportType,
    val categoryId: Int,
    val title: String,
    val description: String,
    val location: String,
    val eventDate: String,
    val storageLocation: String,
    val attributes: Map<String, String>,
    val showContact: Boolean,
)

fun ReportDto.toReport() = Report(
    id = id,
    type = if (type == "FOUND") ReportType.FOUND else ReportType.LOST,
    title = title,
    description = description,
    location = location,
    eventDate = eventDate,
    storageLocation = storageLocation,
    photoUrl = photoUrl,
    attributes = attributes,
    showContact = showContact,
    status = ReportStatus.entries.firstOrNull { it.name == status } ?: ReportStatus.OPEN,
    createdAt = createdAt,
    updatedAt = updatedAt,
    category = Category(
        id = category.id,
        name = category.name,
        icon = category.icon,
        customFields = category.customFields.toFields(),
        reportCount = 0,
    ),
    reporterId = reporter.id,
    reporterName = reporter.fullName,
    reporterPhone = reporter.phone,
    claimCount = claimCount,
    approvedClaimCount = approvedClaimCount,
    isOwner = isOwner,
)

// ---------- Saved items (SRS 3.7) ----------

/**
 * A bookmarked report, stored in a local JSON file on the phone (SAV-1, SAV-2).
 * It keeps a snapshot so the Saved list works without loading every report.
 */
@Serializable
data class SavedItem(
    val reportId: Int,
    val title: String,
    val type: ReportType,
    val categoryName: String,
    val location: String,
    val photoUrl: String?,
    val eventDate: String,
    val note: String = "",
    /** Milliseconds since 1970, used to sort newest first. */
    val savedAt: Long,
)

fun Report.toSavedItem(now: Long = System.currentTimeMillis()) = SavedItem(
    reportId = id,
    title = title,
    type = type,
    categoryName = category.name,
    location = location,
    photoUrl = photoUrl,
    eventDate = eventDate,
    note = "",
    savedAt = now,
)
