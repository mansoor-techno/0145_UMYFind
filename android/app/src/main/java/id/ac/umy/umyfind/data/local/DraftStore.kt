package id.ac.umy.umyfind.data.local

import android.content.Context
import id.ac.umy.umyfind.data.remote.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File

/** An unfinished report form (FILE-2). Plain strings so it is easy to save as JSON. */
@Serializable
data class ReportDraft(
    val type: String = "LOST",
    val categoryId: Int? = null,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val eventDate: String = "",
    val storageLocation: String = "",
    val attributes: Map<String, String> = emptyMap(),
    val showContact: Boolean = false,
    /** Path of the compressed photo in filesDir/report_images, if one was chosen. */
    val photoPath: String? = null,
)

/**
 * Saves one draft per user in report_draft_<userId>.json in the app's
 * internal storage (FILE-2, FILE-3, FILE-4), written with kotlinx.serialization. No Room (Guideline D.8).
 */
class DraftStore(
    private val context: Context,
    private val sessionStore: SessionStore,
) {
    private suspend fun file(): File? {
        val userId = sessionStore.current()?.user?.id ?: return null
        return File(context.filesDir, "report_draft_$userId.json")
    }

    suspend fun save(draft: ReportDraft) = withContext(Dispatchers.IO) {
        file()?.writeText(AppJson.encodeToString(draft))
    }

    /** Returns the saved draft, or null when there is none or it cannot be read. */
    suspend fun load(): ReportDraft? = withContext(Dispatchers.IO) {
        val f = file() ?: return@withContext null
        if (!f.exists()) return@withContext null
        runCatching { AppJson.decodeFromString<ReportDraft>(f.readText()) }.getOrNull()
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        file()?.delete()
        Unit
    }
}
