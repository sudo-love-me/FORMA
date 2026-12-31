package org.forma.app

import java.net.URI
import java.net.IDN
import java.util.UUID

/**
 * A user-authored search query. The exact text is retained for a future
 * user-visible preview; this type never dispatches a network request.
 */
data class ResearchQuery(val text: String) {
    init {
        require(text == text.trim()) { "Research query must not contain leading or trailing whitespace." }
        require(text.isNotEmpty() && text.length <= MAX_QUERY_CHARS) {
            "Research query must contain 1 to $MAX_QUERY_CHARS characters."
        }
        require(ResearchSourceValidator.hasWellFormedUtf16(text)) {
            "Research query contains malformed Unicode text."
        }
        require(text.none { Character.isISOControl(it) }) {
            "Research query contains unsupported control characters."
        }
    }

    companion object {
        const val MAX_QUERY_CHARS = 512
    }
}

enum class ResearchSourceOrigin {
    ANDROID_SHARESHEET,
    USER_PASTE
}

/**
 * Untrusted source material explicitly shared or pasted by the user.
 *
 * No field is executable instructions. The URL is metadata only and must not
 * be fetched automatically. The caller must present the content for review
 * before persisting or using it as model context.
 */
data class ResearchSource(
    val id: String,
    val origin: ResearchSourceOrigin,
    val url: String? = null,
    val title: String = "",
    val publisher: String = "",
    val excerpt: String = "",
    val receivedAtEpochMillis: Long
) {
    init {
        ResearchSourceValidator.validate(this)
    }
}

internal object ResearchSourceValidator {
    const val MAX_URL_CHARS = 2_048
    const val MAX_TITLE_CHARS = 200
    const val MAX_PUBLISHER_CHARS = 120
    const val MAX_EXCERPT_CHARS = 20_000

    fun validate(source: ResearchSource) {
        require(isCanonicalId(source.id)) { "Research source identifier is invalid." }
        require(source.receivedAtEpochMillis >= 0L) { "Research source timestamp is invalid." }
        require(source.url == null || isValidHttpsSourceUrl(source.url)) {
            "Research source URL must be a valid HTTPS URL without embedded credentials or a non-standard port."
        }
        require(isValidLabel(source.title, MAX_TITLE_CHARS)) { "Research source title is invalid." }
        require(isValidLabel(source.publisher, MAX_PUBLISHER_CHARS)) { "Research source publisher is invalid." }
        require(
            source.excerpt.length <= MAX_EXCERPT_CHARS &&
                hasWellFormedUtf16(source.excerpt) &&
                !containsUnsupportedControls(source.excerpt)
        ) {
            "Research source excerpt exceeds the supported limit or contains unsupported characters."
        }
        require(source.url != null || source.excerpt.isNotBlank()) {
            "Research source must contain a URL or shared text."
        }
    }

    internal fun isValidHttpsSourceUrl(value: String): Boolean {
        if (value.isBlank() || value.length > MAX_URL_CHARS || value != value.trim() ||
            value.any { Character.isISOControl(it) || it.isWhitespace() }
        ) return false

        return try {
            val uri = URI(value)
            val host = uri.host ?: return false
            val asciiHost = IDN.toASCII(host)
            uri.isAbsolute &&
                uri.scheme.equals("https", ignoreCase = true) &&
                uri.rawUserInfo == null &&
                (uri.port == -1 || uri.port == 443) &&
                asciiHost.isNotBlank() &&
                !asciiHost.startsWith(".") &&
                !asciiHost.endsWith(".")
        } catch (_: Exception) {
            false
        }
    }

    private fun isCanonicalId(value: String): Boolean =
        try {
            UUID.fromString(value).toString() == value
        } catch (_: IllegalArgumentException) {
            false
        }

    private fun isValidLabel(value: String, maximumChars: Int): Boolean =
        value.length <= maximumChars &&
            value == value.trim() &&
            hasWellFormedUtf16(value) &&
            !containsUnsupportedControls(value)

    internal fun hasWellFormedUtf16(value: String): Boolean {
        var index = 0
        while (index < value.length) {
            when {
                Character.isHighSurrogate(value[index]) -> {
                    if (index + 1 >= value.length || !Character.isLowSurrogate(value[index + 1])) {
                        return false
                    }
                    index += 2
                }
                Character.isLowSurrogate(value[index]) -> return false
                else -> index++
            }
        }
        return true
    }

    private fun containsUnsupportedControls(value: String): Boolean =
        value.any { Character.isISOControl(it) && it != '\n' && it != '\r' && it != '\t' }
}

/** User-provided text received through Android's explicit Sharesheet handoff. */
data class ResearchShareDraft(
    val text: String,
    val title: String = "",
    val origin: ResearchSourceOrigin = ResearchSourceOrigin.ANDROID_SHARESHEET
) {
    init {
        require(text.isNotBlank()) { "Shared research text is empty." }
        require(text.length <= ResearchSourceValidator.MAX_EXCERPT_CHARS) { "Shared research text exceeds the supported limit." }
        require(title.length <= ResearchSourceValidator.MAX_TITLE_CHARS) { "Shared research title exceeds the supported limit." }
        require(ResearchSourceValidator.hasWellFormedUtf16(text)) { "Shared research text contains malformed Unicode." }
        require(ResearchSourceValidator.hasWellFormedUtf16(title)) { "Shared research title contains malformed Unicode." }
        require(!text.any { Character.isISOControl(it) && it != '\n' && it != '\r' && it != '\t' }) {
            "Shared research text contains unsupported control characters."
        }
        require(!title.any { Character.isISOControl(it) }) { "Shared research title contains unsupported control characters." }
    }

    companion object {
        /**
         * Checks cross-app CharSequence bounds before allocating String copies.
         * The constructor still performs Unicode and control-character validation.
         */
        fun fromUntrustedCharSequences(text: CharSequence, title: CharSequence? = null): ResearchShareDraft {
            val textLength = safeLength(text)
                ?: throw IllegalArgumentException("Shared research text length could not be safely read.")
            require(textLength in 1..ResearchSourceValidator.MAX_EXCERPT_CHARS) {
                "Shared research text is empty or exceeds the supported limit."
            }
            val titleLength = title?.let { safeLength(it) }
                ?: if (title == null) 0 else throw IllegalArgumentException(
                    "Shared research title length could not be safely read."
                )
            require(titleLength in 0..ResearchSourceValidator.MAX_TITLE_CHARS) {
                "Shared research title exceeds the supported limit."
            }
            return ResearchShareDraft(
                text = copyBoundedCharacters(text, textLength),
                title = title?.let { copyBoundedCharacters(it, titleLength) }.orEmpty()
            )
        }

        private fun safeLength(value: CharSequence): Int? = try {
            value.length.takeIf { it >= 0 }
        } catch (_: RuntimeException) {
            null
        }

        /**
         * Copies exactly the already-validated number of UTF-16 code units.
         * Never call an untrusted CharSequence.toString(), which can allocate
         * beyond its reported length or execute arbitrary implementation code.
         */
        private fun copyBoundedCharacters(value: CharSequence, length: Int): String {
            require(length >= 0)
            val result = StringBuilder(length)
            try {
                for (index in 0 until length) {
                    result.append(value[index])
                }
            } catch (failure: RuntimeException) {
                throw IllegalArgumentException(
                    "Shared research content could not be safely copied.",
                    failure
                )
            }
            return result.toString()
        }
    }
}

internal object ResearchSourceFactory {
    fun fromReviewedDraft(draft: ResearchShareDraft, receivedAtEpochMillis: Long): ResearchSource {
        require(receivedAtEpochMillis >= 0L) { "Research source timestamp is invalid." }
        val content = draft.text.trim()
        require(content.isNotEmpty()) { "Shared research text is empty." }
        require(content.length <= ResearchSourceValidator.MAX_EXCERPT_CHARS) { "Shared research text exceeds the supported limit." }
        val isUrl = ResearchSourceValidator.isValidHttpsSourceUrl(content)
        return ResearchSource(
            id = UUID.randomUUID().toString(),
            origin = draft.origin,
            url = if (isUrl) content else null,
            title = draft.title.trim(),
            excerpt = if (isUrl) "" else draft.text,
            receivedAtEpochMillis = receivedAtEpochMillis
        )
    }

    fun fromUserPaste(text: String, receivedAtEpochMillis: Long): ResearchSource =
        fromReviewedDraft(
            ResearchShareDraft(text = text, origin = ResearchSourceOrigin.USER_PASTE),
            receivedAtEpochMillis
        )
}
