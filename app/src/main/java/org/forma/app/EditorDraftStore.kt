package org.forma.app

import android.content.Context
import java.util.Base64

/**
 * App-private, on-device recovery for in-progress CSV and slide editors.
 * No document content is sent to a network service.
 */
object EditorDraftStore {
    private const val PREFERENCES = "forma_editor_drafts"
    private const val PRESENTATION_KEY = "presentation"
    private const val LAST_CSV_URI_KEY = "last_csv_uri"

    fun loadCsv(context: Context, documentUri: String): String? =
        preferences(context).getString(csvKey(documentUri), null)

    fun saveCsv(context: Context, documentUri: String, content: String) {
        preferences(context).edit()
            .putString(csvKey(documentUri), content)
            .putString(LAST_CSV_URI_KEY, documentUri)
            .apply()
    }

    fun loadLatestCsvUri(context: Context): String? =
        preferences(context).getString(LAST_CSV_URI_KEY, null)

    fun clearCsv(context: Context, documentUri: String) {
        val editor = preferences(context).edit().remove(csvKey(documentUri))
        if (loadLatestCsvUri(context) == documentUri) editor.remove(LAST_CSV_URI_KEY)
        editor.apply()
    }

    fun loadPresentation(context: Context): String? =
        preferences(context).getString(PRESENTATION_KEY, null)

    fun savePresentation(context: Context, content: String) {
        preferences(context).edit().putString(PRESENTATION_KEY, content).apply()
    }

    fun clearPresentation(context: Context) {
        preferences(context).edit().remove(PRESENTATION_KEY).apply()
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    private fun csvKey(uri: String): String =
        "csv_" + Base64.getUrlEncoder().withoutPadding()
            .encodeToString(uri.toByteArray(Charsets.UTF_8))
}

/** Stable, delimiter-safe representation for recovering slide titles and bodies. */
internal object PresentationDraftCodec {
    fun encode(slides: List<Pair<String, String>>): String =
        slides.joinToString("\n") { (title, body) ->
            encodePart(title) + "." + encodePart(body)
        }

    fun decode(value: String): List<Pair<String, String>> {
        if (value.isBlank()) return emptyList()
        return value.lineSequence().map { line ->
            val separator = line.indexOf('.')
            require(separator >= 0) { "Invalid presentation recovery data." }
            decodePart(line.substring(0, separator)) to decodePart(line.substring(separator + 1))
        }.toList().takeIf { it.isNotEmpty() }
            ?: emptyList()
    }

    private fun encodePart(value: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(Charsets.UTF_8))

    private fun decodePart(value: String): String =
        String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)
}
