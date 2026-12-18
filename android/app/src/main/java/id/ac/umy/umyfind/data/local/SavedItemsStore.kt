package id.ac.umy.umyfind.data.local

import android.content.Context
import id.ac.umy.umyfind.data.model.SavedItem
import id.ac.umy.umyfind.data.remote.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File

/**
 * Saved Items: the local entity with full CRUDS (SRS 3.7, Guideline D.6 and D.9).
 * Stored as a JSON array in saved_items_<userId>.json inside the app's
 * internal storage (filesDir), so accounts on the same phone stay separate (SAV-1).
 */
class SavedItemsStore(
    private val context: Context,
    private val sessionStore: SessionStore,
) {
    private val mutex = Mutex()

    private val _items = MutableStateFlow<List<SavedItem>>(emptyList())

    /** All saved items of the logged-in user, newest first (SAV-3). */
    val items: StateFlow<List<SavedItem>> = _items.asStateFlow()

    /** Set when the file was damaged and had to be reset (SAV-7). */
    var fileWasReset: Boolean = false
        private set

    private suspend fun file(): File? {
        val userId = sessionStore.current()?.user?.id ?: return null
        return File(context.filesDir, "saved_items_$userId.json")
    }

    /** Reads the file again, for example after login or when the Saved tab opens. */
    suspend fun reload() = mutex.withLock { _items.value = read() }

    // ---------- C: create (SAV-2) ----------
    suspend fun add(item: SavedItem) = change { list ->
        if (list.any { it.reportId == item.reportId }) list else listOf(item) + list
    }

    // ---------- R: read ----------
    fun isSaved(reportId: Int): Boolean = _items.value.any { it.reportId == reportId }

    // ---------- U: update the note (SAV-4) ----------
    suspend fun updateNote(reportId: Int, note: String) = change { list ->
        list.map { if (it.reportId == reportId) it.copy(note = note.take(MAX_NOTE)) else it }
    }

    // ---------- D: delete one / clear all (SAV-5) ----------
    suspend fun remove(reportId: Int) = change { list -> list.filterNot { it.reportId == reportId } }

    suspend fun clear() = change { emptyList() }

    // ---------- S: search (SAV-6) ----------
    fun search(query: String): List<SavedItem> {
        val q = query.trim()
        if (q.isEmpty()) return _items.value
        return _items.value.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.note.contains(q, ignoreCase = true) ||
                it.location.contains(q, ignoreCase = true)
        }
    }

    /** Reads the list, applies [transform] and writes it back, one change at a time. */
    private suspend fun change(transform: (List<SavedItem>) -> List<SavedItem>) = mutex.withLock {
        val updated = transform(read()).sortedByDescending { it.savedAt }
        write(updated)
        _items.value = updated
    }

    private suspend fun read(): List<SavedItem> = withContext(Dispatchers.IO) {
        val f = file() ?: return@withContext emptyList()
        if (!f.exists()) return@withContext emptyList()
        runCatching { AppJson.decodeFromString<List<SavedItem>>(f.readText()) }
            .getOrElse {
                // SAV-7: damaged file -> start again with an empty list instead of crashing.
                fileWasReset = true
                f.writeText("[]")
                emptyList()
            }
            .sortedByDescending { it.savedAt }
    }

    private suspend fun write(list: List<SavedItem>) = withContext(Dispatchers.IO) {
        file()?.writeText(AppJson.encodeToString(list))
    }

    fun consumeResetFlag(): Boolean = fileWasReset.also { fileWasReset = false }

    private companion object {
        const val MAX_NOTE = 200
    }
}
