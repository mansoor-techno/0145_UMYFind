package id.ac.umy.umyfind.data.remote

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

/**
 * The one JSON setup of the app (SRS 4.3: kotlinx.serialization).
 * Used for API responses and for the local JSON files (session, saved items, draft).
 */
@OptIn(ExperimentalSerializationApi::class)
val AppJson: Json = Json {
    // The server may add fields later: ignore the ones the app does not know.
    ignoreUnknownKeys = true
    // A missing or null value uses the default written in the data class.
    explicitNulls = false
    coerceInputValues = true
}
