package org.forma.app

/**
 * Converts a one-based page number entered by the user to a zero-based index.
 * Only ASCII decimal digits are accepted so input filtering and parsing agree.
 */
internal fun parsePdfPageNumber(input: String, pageCount: Int): Int? {
    if (pageCount <= 0 || input.isEmpty() || input.length > 10) return null
    if (input.any { character -> character !in '0'..'9' }) return null

    val oneBasedPage = input.toLongOrNull() ?: return null
    if (oneBasedPage !in 1L..pageCount.toLong()) return null

    return (oneBasedPage - 1L).toInt()
}
