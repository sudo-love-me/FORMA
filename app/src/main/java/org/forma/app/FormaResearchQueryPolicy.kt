package org.forma.app

/**
 * Bounds and validates user-entered text before it is handed to an external search app.
 * This policy performs no network access and never reads local document or study context.
 */
internal object FormaResearchQueryPolicy {
    const val MAX_QUERY_CHARS = 256

    fun limitInput(value: String): String {
        val bounded = value.take(MAX_QUERY_CHARS)
        return if (bounded.isNotEmpty() && Character.isHighSurrogate(bounded.last())) {
            bounded.dropLast(1)
        } else {
            bounded
        }
    }

    fun validate(value: String): String? {
        val query = value.trim()
        if (query.isEmpty() || query.length > MAX_QUERY_CHARS) return null

        var index = 0
        while (index < query.length) {
            val character = query[index]
            when {
                character == '\u0000' -> return null
                Character.isISOControl(character) -> return null
                Character.isHighSurrogate(character) -> {
                    if (index + 1 >= query.length || !Character.isLowSurrogate(query[index + 1])) {
                        return null
                    }
                    index += 2
                }
                Character.isLowSurrogate(character) -> return null
                else -> index += 1
            }
        }
        return query
    }
}
