package org.forma.app

import java.net.URI
import java.nio.charset.StandardCharsets

/**
 * Validates plain-text research material deliberately shared by another Android app.
 *
 * This class never performs network access, opens a URI, or treats imported text as trusted.
 */
internal object FormaResearchImportPolicy {
    const val MAX_TEXT_BYTES = 40 * 1024
    const val MAX_TEXT_CHARS = 16_000
    const val MAX_TITLE_CHARS = 160
    const val MAX_URL_CHARS = 2_048
    const val MAX_CLIP_ITEMS = 4

    data class ImportedSource(
        val title: String?,
        val httpsUrl: String?,
        val text: String,
        val isUrlOnly: Boolean
    )

    enum class Rejection {
        UNSUPPORTED_ACTION,
        UNSUPPORTED_MIME_TYPE,
        UNSUPPORTED_PAYLOAD,
        MISSING_TEXT,
        OVERSIZED_TEXT,
        INVALID_UNICODE,
        INVALID_TEXT
    }

    sealed interface Result {
        data class Accepted(val source: ImportedSource) : Result
        data class Rejected(val reason: Rejection) : Result
    }

    fun validate(
        action: String?,
        mimeType: String?,
        text: CharSequence?,
        subject: CharSequence?,
        hasStream: Boolean,
        hasDataUri: Boolean,
        clipDataText: List<CharSequence?>? = null,
        clipDataHasUri: Boolean = false,
        clipDataHasIntent: Boolean = false,
        clipDataInvalid: Boolean = false
    ): Result {
        if (action != "android.intent.action.SEND") {
            return Result.Rejected(Rejection.UNSUPPORTED_ACTION)
        }
        if (mimeType != "text/plain") {
            return Result.Rejected(Rejection.UNSUPPORTED_MIME_TYPE)
        }
        if (hasStream || hasDataUri || clipDataHasUri || clipDataHasIntent || clipDataInvalid) {
            return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
        }

        val rawText = if (clipDataText != null) {
            if (clipDataText.isEmpty() || clipDataText.size > MAX_CLIP_ITEMS) {
                return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
            }
            val combined = StringBuilder()
            for (itemText in clipDataText) {
                if (itemText == null) {
                    return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                }
                val itemLength = safeLength(itemText)
                    ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                val separatorLength = if (combined.isEmpty()) 0 else 1
                if (itemLength > MAX_TEXT_CHARS - combined.length - separatorLength) {
                    return Result.Rejected(Rejection.OVERSIZED_TEXT)
                }
                val copiedItem = copyCharacters(itemText, itemLength)
                    ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                if (separatorLength == 1) combined.append('\n')
                combined.append(copiedItem)
            }
            val clipText = combined.toString()
            if (text != null) {
                val extraLength = safeLength(text)
                    ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                if (extraLength > MAX_TEXT_CHARS) {
                    return Result.Rejected(Rejection.OVERSIZED_TEXT)
                }
                val copiedExtra = copyCharacters(text, extraLength)
                    ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                if (copiedExtra != clipText) {
                    return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                }
            }
            clipText
        } else {
            val incomingText = text ?: return Result.Rejected(Rejection.MISSING_TEXT)
            val incomingLength = safeLength(incomingText)
                ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
            if (incomingLength > MAX_TEXT_CHARS) {
                return Result.Rejected(Rejection.OVERSIZED_TEXT)
            }
            copyCharacters(incomingText, incomingLength)
                ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
        }
        if (rawText.length > MAX_TEXT_CHARS) {
            return Result.Rejected(Rejection.OVERSIZED_TEXT)
        }
        if (rawText.isBlank()) {
            return Result.Rejected(Rejection.MISSING_TEXT)
        }
        if (!hasWellFormedUtf16(rawText)) {
            return Result.Rejected(Rejection.INVALID_UNICODE)
        }
        val encodedBytes = rawText.toByteArray(StandardCharsets.UTF_8)
        if (encodedBytes.size > MAX_TEXT_BYTES) {
            return Result.Rejected(Rejection.OVERSIZED_TEXT)
        }
        if (rawText.any { character ->
                character == '\u0000' ||
                    (Character.isISOControl(character) &&
                        character != '\n' && character != '\r' && character != '\t')
            }
        ) {
            return Result.Rejected(Rejection.INVALID_TEXT)
        }

        val cleanedTitle = subject
            ?.let { value ->
                val length = safeLength(value) ?: return Result.Rejected(Rejection.UNSUPPORTED_PAYLOAD)
                copyCharacters(value, minOf(length, MAX_TITLE_CHARS))
            }
            ?.filterNot { Character.isISOControl(it) }
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val lines = rawText.lines()
        val urlLineIndex = lines.indexOfFirst { line ->
            line.trim().let { candidate -> candidate.startsWith("https://", ignoreCase = true) }
        }
        val candidateUrl = if (urlLineIndex >= 0) lines[urlLineIndex].trim() else null
        val validUrl = candidateUrl?.let(::validateHttpsUrl)

        val body = if (urlLineIndex >= 0 && validUrl != null) {
            lines.filterIndexed { index, _ -> index != urlLineIndex }.joinToString("\n").trim()
        } else {
            rawText.trim()
        }

        if (body.isEmpty() && validUrl == null) {
            return Result.Rejected(Rejection.INVALID_TEXT)
        }

        return Result.Accepted(
            ImportedSource(
                title = cleanedTitle,
                httpsUrl = validUrl,
                text = body,
                isUrlOnly = body.isEmpty() && validUrl != null
            )
        )
    }

    private fun safeLength(value: CharSequence): Int? = try {
        value.length.takeIf { it >= 0 }
    } catch (_: RuntimeException) {
        null
    }

    /**
     * Copies only the declared, already-bounded number of UTF-16 code units.
     * Do not call an untrusted CharSequence.toString(), which may allocate beyond its
     * reported length or execute arbitrary implementation code.
     */
    private fun copyCharacters(value: CharSequence, length: Int): String? {
        if (length < 0 || length > MAX_TEXT_CHARS) return null
        return try {
            val result = StringBuilder(length)
            for (index in 0 until length) {
                result.append(value[index])
            }
            result.toString()
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun validateHttpsUrl(value: String): String? {
        if (value.length > MAX_URL_CHARS) return null
        return try {
            val uri = URI(value)
            val host = uri.host ?: return null
            if (!uri.isAbsolute ||
                !uri.scheme.equals("https", ignoreCase = true) ||
                uri.rawUserInfo != null ||
                uri.port !in listOf(-1, 443) ||
                host.isBlank() ||
                host.any { it.isWhitespace() || Character.isISOControl(it) }
            ) {
                null
            } else {
                uri.normalize().toASCIIString()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun hasWellFormedUtf16(value: String): Boolean {
        var index = 0
        while (index < value.length) {
            val character = value[index]
            when {
                Character.isHighSurrogate(character) -> {
                    if (index + 1 >= value.length || !Character.isLowSurrogate(value[index + 1])) {
                        return false
                    }
                    index += 2
                }
                Character.isLowSurrogate(character) -> return false
                else -> index += 1
            }
        }
        return true
    }
}
