package org.forma.app

import android.content.Context

data class TextDraft(
    val title: String,
    val body: String,
    val heading: String,
    val saveLabel: String,
    val uri: String? = null
) {
    fun hasUserContent(): Boolean =
        body.isNotEmpty() || (title.isNotBlank() && title != "Untitled note")
}

/**
 * Keeps an editable text draft in app-private preferences for crash/process-death recovery.
 * Drafts remain on-device and are removed only after a successful save or explicit discard.
 */
object TextDraftStore {
    private const val PREFERENCES = "forma_text_draft"
    private const val TITLE = "title"
    private const val BODY = "body"
    private const val HEADING = "heading"
    private const val SAVE_LABEL = "save_label"
    private const val URI = "document_uri"

    fun load(context: Context): TextDraft? {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        if (!preferences.contains(BODY)) return null
        val draft = TextDraft(
            title = preferences.getString(TITLE, "Untitled note") ?: "Untitled note",
            body = preferences.getString(BODY, "") ?: "",
            heading = preferences.getString(HEADING, "New text note") ?: "New text note",
            saveLabel = preferences.getString(SAVE_LABEL, "Save note") ?: "Save note",
            uri = preferences.getString(URI, null)
        )
        return draft.takeIf { it.hasUserContent() }
    }

    fun save(context: Context, draft: TextDraft) {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        if (!draft.hasUserContent()) {
            clear(context)
            return
        }
        preferences.edit()
            .putString(TITLE, draft.title)
            .putString(BODY, draft.body)
            .putString(HEADING, draft.heading)
            .putString(SAVE_LABEL, draft.saveLabel)
            .putString(URI, draft.uri)
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
