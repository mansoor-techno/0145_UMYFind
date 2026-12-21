package id.ac.umy.umyfind.data.repository

import id.ac.umy.umyfind.data.model.DashboardStats
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportFilters
import id.ac.umy.umyfind.data.model.ReportForm
import id.ac.umy.umyfind.data.model.ReportPage
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.data.model.toReport
import id.ac.umy.umyfind.data.model.toStats
import id.ac.umy.umyfind.data.remote.ApiService
import id.ac.umy.umyfind.data.remote.AppJson
import id.ac.umy.umyfind.data.remote.apiCall
import id.ac.umy.umyfind.data.remote.dto.ReportsPageData
import id.ac.umy.umyfind.data.remote.dto.StatusRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/** Item reports from the API (SRS 3.3). */
class ReportRepository(private val api: ApiService) {
    private val _changes = MutableStateFlow(0)

    /** Goes up after every create, edit or delete, so open lists know to refresh. */
    val changes: StateFlow<Int> = _changes.asStateFlow()

    private fun <T> Result<T>.notifyChange(): Result<T> = onSuccess { _changes.value += 1 }

    /** REP-6 and REP-10. [page] starts at 1. */
    suspend fun getReports(filters: ReportFilters, page: Int): Result<ReportPage> = apiCall {
        api.getReports(
            query = filters.query.trim().ifBlank { null },
            type = filters.type?.name,
            categoryId = filters.categoryId,
            status = filters.status?.name,
            from = filters.fromDate,
            to = filters.toDate,
            page = page,
        )
    }.map { it.toPage() }

    /** REP-11: the student's own reports. */
    suspend fun getMyReports(query: String, status: ReportStatus?, page: Int): Result<ReportPage> = apiCall {
        api.getMyReports(query.trim().ifBlank { null }, status?.name, page)
    }.map { it.toPage() }

    suspend fun getReport(id: Int): Result<Report> =
        apiCall { api.getReport(id) }.map { it.report.toReport() }

    /** REP-1: sends the form as multipart/form-data with an optional photo file. */
    suspend fun createReport(form: ReportForm, photo: File?): Result<Report> =
        apiCall { api.createReport(form.toParts(), photo?.toPart()) }.map { it.report.toReport() }.notifyChange()

    /** REP-8: a null [photo] keeps the current photo. */
    suspend fun updateReport(id: Int, form: ReportForm, photo: File?): Result<Report> =
        apiCall { api.updateReport(id, form.toParts(), photo?.toPart()) }.map { it.report.toReport() }.notifyChange()

    /** REP-9 */
    suspend fun deleteReport(id: Int): Result<Unit> =
        apiCall { api.deleteReport(id) }.map { }.notifyChange()

    /** DSH-4: admin status change (OPEN <-> CLOSED, CLAIMED -> RETURNED). */
    suspend fun changeStatus(id: Int, status: ReportStatus): Result<Report> =
        apiCall { api.changeReportStatus(id, StatusRequest(status.name)) }.map { it.report.toReport() }.notifyChange()

    /** DSH-1, DSH-2: admin dashboard counters and newest reports. */
    suspend fun getDashboardStats(): Result<DashboardStats> = apiCall { api.getStats() }.map { it.toStats() }

    /** Called when something else changed reports, for example a claim was approved. */
    fun markChanged() {
        _changes.value += 1
    }

    private fun ReportsPageData.toPage() = ReportPage(
        reports = reports.map { it.toReport() },
        page = page,
        total = total,
        hasMore = hasMore,
    )

    private fun ReportForm.toParts(): Map<String, RequestBody> {
        val text = "text/plain".toMediaType()
        fun String.part() = toRequestBody(text)
        return mapOf(
            "type" to type.name.part(),
            "categoryId" to categoryId.toString().part(),
            "title" to title.trim().part(),
            "description" to description.trim().part(),
            "location" to location.trim().part(),
            "eventDate" to eventDate.part(),
            "storageLocation" to storageLocation.trim().part(),
            "attributes" to AppJson.encodeToString(attributes).part(),
            "showContact" to showContact.toString().part(),
        )
    }

    private fun File.toPart(): MultipartBody.Part =
        MultipartBody.Part.createFormData("photo", name, asRequestBody("image/jpeg".toMediaType()))
}
