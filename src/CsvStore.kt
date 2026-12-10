/**
 * Simple file-based storage for the MVP, used instead of a real database.
 *
 * Each feature gets its own CSV file in the data/ folder. The first line of
 * the file is the header (column names); every other line is one record.
 * Values containing commas, quotes or line breaks are quoted correctly, so
 * free text from forms is safe to store.
 */

import java.io.File

/**
 * Reads and writes records in one CSV file.
 *
 * Example:
 * ```
 * val store = CsvStore("data/rooms.csv", listOf("id", "name", "capacity"))
 * store.append(mapOf("id" to "1", "name" to "Bragg 2.05", "capacity" to "40"))
 * val rooms = store.readAll()   // List<Map<String, String>>
 * ```
 *
 * @param path Path of the CSV file. The file and its folder are created on
 *   first write if they don't exist.
 * @param columns Column names, in the order they are written to the file.
 */
class CsvStore(path: String, val columns: List<String>) {
    private val file = File(path)

    init {
        require(columns.isNotEmpty()) { "A CsvStore needs at least one column" }
    }

    /**
     * Returns every record in the file, in file order. Each record maps column
     * name to value; columns missing from a row are returned as "".
     * Returns an empty list if the file doesn't exist yet.
     */
    @Synchronized
    fun readAll(): List<Map<String, String>> {
        if (!file.exists()) return emptyList()
        val rows = parseCsv(file.readText())
        if (rows.isEmpty()) return emptyList()
        val header = rows.first()
        return rows.drop(1).map { row ->
            columns.associateWith { column ->
                val index = header.indexOf(column)
                if (index in row.indices) row[index] else ""
            }
        }
    }

    /** Returns the records for which [predicate] is true. */
    fun find(predicate: (Map<String, String>) -> Boolean): List<Map<String, String>> =
        readAll().filter(predicate)

    /**
     * Adds one record to the end of the file, writing the header first if the
     * file is new. Keys not in [columns] are rejected so typos are caught early.
     */
    @Synchronized
    fun append(record: Map<String, String>) {
        checkKeys(record)
        if (!file.exists() || file.length() == 0L) {
            file.parentFile?.mkdirs()
            file.writeText(toCsvLine(columns))
        } else if (!file.readText().endsWith("\n")) {
            // Files edited by hand often have no line break at the end; without
            // one, the new record would be joined onto the last line.
            file.appendText("\n")
        }
        file.appendText(toCsvLine(columns.map { record[it] ?: "" }))
    }

    /** Replaces the whole file with [records]. Use this for edits and deletes. */
    @Synchronized
    fun writeAll(records: List<Map<String, String>>) {
        records.forEach(::checkKeys)
        file.parentFile?.mkdirs()
        val text = buildString {
            append(toCsvLine(columns))
            records.forEach { record -> append(toCsvLine(columns.map { record[it] ?: "" })) }
        }
        file.writeText(text)
    }

    private fun checkKeys(record: Map<String, String>) {
        val unknown = record.keys - columns.toSet()
        require(unknown.isEmpty()) { "Unknown column(s) $unknown; expected $columns" }
    }
}

/** Turns a list of values into one CSV line, quoting values where needed. */
internal fun toCsvLine(values: List<String>): String =
    values.joinToString(",") { value ->
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    } + "\n"

/** Splits CSV text into rows of values, handling quoted values. */
internal fun parseCsv(text: String): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    var row = mutableListOf<String>()
    val value = StringBuilder()
    var inQuotes = false
    var index = 0

    while (index < text.length) {
        val char = text[index]
        when {
            inQuotes && char == '"' && index + 1 < text.length && text[index + 1] == '"' -> {
                value.append('"')
                index++
            }
            char == '"' -> inQuotes = !inQuotes
            !inQuotes && char == ',' -> {
                row.add(value.toString())
                value.clear()
            }
            !inQuotes && (char == '\n' || char == '\r') -> {
                if (char == '\r' && index + 1 < text.length && text[index + 1] == '\n') index++
                row.add(value.toString())
                value.clear()
                rows.add(row)
                row = mutableListOf()
            }
            else -> value.append(char)
        }
        index++
    }
    if (value.isNotEmpty() || row.isNotEmpty()) {
        row.add(value.toString())
        rows.add(row)
    }
    return rows
}
