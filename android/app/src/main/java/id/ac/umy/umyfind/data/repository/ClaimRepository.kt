package id.ac.umy.umyfind.data.repository

import id.ac.umy.umyfind.data.model.Claim
import id.ac.umy.umyfind.data.model.ClaimForm
import id.ac.umy.umyfind.data.model.ClaimStatus
import id.ac.umy.umyfind.data.model.Page
import id.ac.umy.umyfind.data.model.toClaim
import id.ac.umy.umyfind.data.remote.ApiService
import id.ac.umy.umyfind.data.remote.apiCall
import id.ac.umy.umyfind.data.remote.dto.ClaimsPageData
import id.ac.umy.umyfind.data.remote.dto.ReviewRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * Ownership claims from the API (SRS 3.4). A claim also changes its report
 * (claim count, CLAIMED after approval), so report lists are told to refresh too.
 */
class ClaimRepository(
    private val api: ApiService,
    private val reports: ReportRepository,
) {
    private val _changes = MutableStateFlow(0)

    /** Goes up after every submit, edit, cancel or review, so open lists refresh. */
    val changes: StateFlow<Int> = _changes.asStateFlow()

    private fun <T> Result<T>.notifyChange(): Result<T> = onSuccess {
        _changes.value += 1
        reports.markChanged()
    }

    /** CLM-1 to CLM-3: multipart with an optional proof photo. */
    suspend fun submitClaim(reportId: Int, form: ClaimForm, photo: File?): Result<Claim> =
        apiCall { api.createClaim(reportId, form.toParts(), photo?.toPart()) }.map { it.claim.toClaim() }.notifyChange()

    /** CLM-4, CLM-7: the student's own claims. */
    suspend fun getMyClaims(query: String, status: ClaimStatus?, page: Int): Result<Page<Claim>> =
        apiCall { api.getMyClaims(query.trim().ifBlank { null }, status?.name, page) }.map { it.toPage() }

    /** CLM-7: all claims for the admin. */
    suspend fun getAllClaims(query: String, status: ClaimStatus?, page: Int): Result<Page<Claim>> =
        apiCall { api.getClaims(query.trim().ifBlank { null }, status?.name, page) }.map { it.toPage() }

    suspend fun getClaim(id: Int): Result<Claim> = apiCall { api.getClaim(id) }.map { it.claim.toClaim() }

    /** CLM-5: a null [photo] keeps the current proof photo unless [ClaimForm.removePhoto]. */
    suspend fun updateClaim(id: Int, form: ClaimForm, photo: File?): Result<Claim> =
        apiCall { api.updateClaim(id, form.toParts(), photo?.toPart()) }.map { it.claim.toClaim() }.notifyChange()

    /** CLM-6 */
    suspend fun cancelClaim(id: Int): Result<Unit> = apiCall { api.deleteClaim(id) }.map { }.notifyChange()

    /** CLM-8, CLM-9 */
    suspend fun reviewClaim(id: Int, approve: Boolean, note: String): Result<Claim> = apiCall {
        api.reviewClaim(id, ReviewRequest(if (approve) "APPROVED" else "REJECTED", note.trim().ifBlank { null }))
    }.map { it.claim.toClaim() }.notifyChange()

    private fun ClaimsPageData.toPage() = Page(claims.map { it.toClaim() }, page, hasMore)

    private fun ClaimForm.toParts(): Map<String, RequestBody> {
        val text = "text/plain".toMediaType()
        return mapOf(
            "proofDescription" to proofDescription.trim().toRequestBody(text),
            "contactPhone" to contactPhone.trim().toRequestBody(text),
            "removePhoto" to removePhoto.toString().toRequestBody(text),
        )
    }

    private fun File.toPart(): MultipartBody.Part =
        MultipartBody.Part.createFormData("photo", name, asRequestBody("image/jpeg".toMediaType()))
}
