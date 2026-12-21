package id.ac.umy.umyfind.util

import id.ac.umy.umyfind.BuildConfig
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Small helpers for showing dates and building photo URLs. */
object Formatters {
    private val displayDate = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    /** "2026-12-10" -> "10 Dec 2026". Returns the input when it is not a date. */
    fun date(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return ""
        return runCatching { LocalDate.parse(isoDate.take(10)).format(displayDate) }.getOrDefault(isoDate)
    }

    private val displayDateTime = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH)

    /** "2026-12-21 14:05:00" -> "21 Dec 2026, 14:05" (DSH-5: last-updated time). */
    fun dateTime(value: String?): String {
        if (value.isNullOrBlank()) return ""
        return runCatching {
            java.time.LocalDateTime.parse(value.take(19).replace(' ', 'T')).format(displayDateTime)
        }.getOrDefault(date(value))
    }

    fun today(): String = LocalDate.now().toString()

    /** The Material date picker works with UTC midnight in milliseconds. */
    fun millisToIsoDate(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

    fun isoDateToMillis(isoDate: String?): Long? = runCatching {
        LocalDate.parse(isoDate).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }.getOrNull()

    /**
     * The API returns photo paths like "/uploads/abc.jpg".
     * They are served from the same server as the API, without the "/api" part.
     */
    fun imageUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http")) return path
        val host = BuildConfig.BASE_URL.substringBefore("/api")
        return host + path
    }
}
