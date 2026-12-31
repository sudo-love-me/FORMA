package org.forma.app

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

/**
 * Small, dependency-free CSV reader and writer for FORMA's first table workflow.
 * Supports quoted fields, escaped quotes, commas and newlines inside quotes.
 */
object CsvDocument {
    const val MAX_CSV_BYTES = 1_048_576
    const val MAX_CSV_CHARACTERS = 1_048_576
    const val MAX_CELL_CHARACTERS = 32_767

    /**
     * Decodes a UTF-8 CSV payload strictly before parsing it.
     *
     * Malformed or unmappable byte sequences are rejected instead of being
     * silently replaced with U+FFFD, which would corrupt imported cell values.
     */
    fun parseUtf8(
        source: ByteArray,
        maxRows: Int = 5000,
        maxColumns: Int = 100,
        delimiter: Char = ','
    ): List<List<String>> {
        require(source.size <= MAX_CSV_BYTES) {
            "This CSV or clipboard table exceeds the 1 MB byte limit."
        }
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val decoded = try {
            decoder.decode(ByteBuffer.wrap(source)).toString()
        } catch (failure: CharacterCodingException) {
            throw IllegalArgumentException("This CSV is not valid UTF-8.", failure)
        }
        return parse(decoded, maxRows, maxColumns, delimiter)
    }

    fun parse(
        source: String,
        maxRows: Int = 5000,
        maxColumns: Int = 100,
        delimiter: Char = ','
    ): List<List<String>> {
        require(maxRows > 0 && maxColumns > 0) { "CSV limits must be positive." }
        require(source.length <= MAX_CSV_CHARACTERS) { "This CSV or clipboard table exceeds the 1 MB character limit." }
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var closedQuote = false
        var i = 0

        fun finishField() {
            require(field.length <= MAX_CELL_CHARACTERS) { "A CSV cell exceeds the 32,767 character limit." }
            require(row.size < maxColumns) { "This CSV has more than $maxColumns columns." }
            row.add(field.toString())
            field.setLength(0)
            closedQuote = false
        }
        fun finishRow() {
            finishField()
            require(rows.size < maxRows) { "This CSV has more than $maxRows rows." }
            rows.add(row.toList())
            row.clear()
        }

        while (i < source.length) {
            val ch = source[i]
            if (quoted) {
                when {
                    ch == '"' && i + 1 < source.length && source[i + 1] == '"' -> {
                        field.append('"')
                        i += 2
                        continue
                    }
                    ch == '"' -> {
                        quoted = false
                        closedQuote = true
                    }
                    else -> field.append(ch)
                }
            } else {
                when {
                    ch == delimiter -> finishField()
                    ch == '\n' -> finishRow()
                    ch == '\r' -> {
                        finishRow()
                        if (i + 1 < source.length && source[i + 1] == '\n') i++
                    }
                    ch == '"' -> {
                        require(field.isEmpty() && !closedQuote) {
                            "This CSV contains a quote inside an unquoted field or after a closed quoted field."
                        }
                        quoted = true
                    }
                    closedQuote && ch != delimiter && ch != '\r' && ch != '\n' && ch != ' ' && ch != '\t' ->
                        throw IllegalArgumentException("This CSV contains unexpected text after a quoted field.")
                    else -> if (!closedQuote) field.append(ch)
                }
            }
            i++
        }
        require(!quoted) { "This CSV contains an unclosed quoted field." }
        if (field.isNotEmpty() || row.isNotEmpty() || closedQuote || (source.isNotEmpty() && source.last() == delimiter)) {
            finishRow()
        }
        return rows
    }

    /**
     * Serializes a CSV copy with spreadsheet formula injection mitigation.
     * Values whose first non-whitespace character is a formula trigger are
     * prefixed with an apostrophe so spreadsheet apps treat them as text.
     */
    fun serializeForSpreadsheet(rows: List<List<String>>): String =
        serialize(rows.map { row -> row.map(::protectSpreadsheetValue) })

    private fun protectSpreadsheetValue(value: String): String {
        val firstMeaningful = value.indexOfFirst { !it.isWhitespace() }
        if (firstMeaningful < 0) return value
        val trigger = value[firstMeaningful]
        val remainder = value.substring(firstMeaningful + 1).trim()
        val numericSign = trigger in listOf('+', '-') && remainder.toDoubleOrNull() != null
        return if (trigger in listOf('=', '@') || (trigger in listOf('+', '-') && !numericSign)) {
            "'" + value
        } else value
    }


    /** Parses tab-separated clipboard text using the same quoting rules as CSV. */
    fun parseClipboardTable(source: String): List<List<String>> =
        parse(source, delimiter = '\t')

    /**
     * Pastes a rectangular or ragged block at the selected cell, expanding the
     * table as needed while enforcing the editor's row and column limits.
     */
    fun paste(
        rows: List<List<String>>,
        startRow: Int,
        startColumn: Int,
        pastedRows: List<List<String>>
    ): List<List<String>> {
        require(startRow >= 0 && startColumn >= 0) { "Select a valid cell before pasting." }
        require(pastedRows.isNotEmpty() && pastedRows.any { it.isNotEmpty() }) {
            "The clipboard does not contain a table to paste."
        }
        require(pastedRows.all { row -> row.all { it.length <= MAX_CELL_CHARACTERS } }) {
            "A pasted cell exceeds the 32,767 character limit."
        }
        val pastedHeight = pastedRows.size
        val pastedWidth = pastedRows.maxOfOrNull { it.size } ?: 0
        val requiredRows = startRow + pastedHeight
        val requiredColumns = startColumn + pastedWidth
        require(requiredRows <= 5000) { "Pasting would exceed the 5,000 row limit." }
        require(requiredColumns <= 100) { "Pasting would exceed the 100 column limit." }

        val existingWidth = rows.maxOfOrNull { it.size } ?: 0
        val width = maxOf(existingWidth, requiredColumns)
        val result = MutableList(maxOf(rows.size, requiredRows)) { rowIndex ->
            rows.getOrNull(rowIndex)?.toMutableList() ?: mutableListOf()
        }
        result.forEach { row ->
            while (row.size < width) row.add("")
        }
        pastedRows.forEachIndexed { pastedRowIndex, pastedCells ->
            pastedCells.forEachIndexed { pastedColumnIndex, value ->
                result[startRow + pastedRowIndex][startColumn + pastedColumnIndex] = value
            }
        }
        return result.map { it.toList() }
    }

    /** Clears one selected cell without mutating the original table. */
    fun clearCell(rows: List<List<String>>, rowIndex: Int, columnIndex: Int): List<List<String>> {
        require(rowIndex in rows.indices && columnIndex in rows[rowIndex].indices) {
            "Select a valid cell before clearing."
        }
        return rows.mapIndexed { index, row ->
            if (index != rowIndex) row
            else row.toMutableList().also { it[columnIndex] = "" }
        }
    }

    /** Inserts a blank row immediately before the selected row. */
    fun insertRow(rows: List<List<String>>, rowIndex: Int): List<List<String>> {
        require(rowIndex in rows.indices) { "Select a valid row before inserting." }
        require(rows.size < 5000) { "This table has reached the 5,000 row limit." }
        val width = rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
        return rows.toMutableList().also { it.add(rowIndex, List(width) { "" }) }
    }

    /** Inserts a blank column immediately before the selected column. */
    fun insertColumn(rows: List<List<String>>, columnIndex: Int): List<List<String>> {
        val width = rows.maxOfOrNull { it.size } ?: 0
        require(columnIndex in 0..width) { "Select a valid column before inserting." }
        require(width < 100) { "This table has reached the 100 column limit." }
        return rows.map { row ->
            val padded = row.toMutableList()
            while (padded.size < columnIndex) padded.add("")
            padded.add(columnIndex, "")
            padded
        }
    }

    /** Removes one selected row without mutating the original table. */
    fun removeRow(rows: List<List<String>>, rowIndex: Int): List<List<String>> {
        require(rowIndex in rows.indices) { "Select a valid row to delete." }
        return rows.filterIndexed { index, _ -> index != rowIndex }
    }

    /** Removes one selected column from every row, including ragged rows. */
    fun removeColumn(rows: List<List<String>>, columnIndex: Int): List<List<String>> {
        require(columnIndex >= 0 && rows.any { columnIndex < it.size }) {
            "Select a valid column to delete."
        }
        return rows.map { row ->
            row.filterIndexed { index, _ -> index != columnIndex }
        }
    }

    fun serialize(rows: List<List<String>>): String {
        if (rows.isEmpty()) return ""
        var estimatedCharacters = 0L
        rows.forEach { row ->
            estimatedCharacters += row.size.toLong() + 1L
            row.forEach { value ->
                require(value.length <= MAX_CELL_CHARACTERS) {
                    "A CSV cell exceeds the 32,767 character limit."
                }
                val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
                estimatedCharacters += value.length.toLong()
                estimatedCharacters += value.count { it == '"' }.toLong()
                if (needsQuotes) estimatedCharacters += 2L
                require(estimatedCharacters <= MAX_CSV_CHARACTERS.toLong()) {
                    "This CSV exceeds the 1 MB export limit."
                }
            }
        }
        val serialized = rows.joinToString("\n") { row ->
            row.joinToString(",") { value ->
                if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
                    "\"" + value.replace("\"", "\"\"") + "\""
                } else value
            }
        } + "\n"
        require(serialized.toByteArray(Charsets.UTF_8).size <= MAX_CSV_BYTES) {
            "This CSV exceeds the 1 MB UTF-8 export limit."
        }
        return serialized
    }
}
