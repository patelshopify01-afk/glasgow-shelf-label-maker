package com.retail.labelprinter.data.csv

import android.content.Context
import android.net.Uri
import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.repository.ItemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/** Outcome of a CSV import run, surfaced to the UI as a summary. */
data class ImportSummary(
    val added: Int = 0,
    val updated: Int = 0,
    val failed: Int = 0,
    val failedRows: List<String> = emptyList()
) {
    val total: Int get() = added + updated + failed
}

/**
 * Reads/writes the item database to CSV.
 *
 * Expected columns (header optional, matched case-insensitively):
 * barcode, description, price, department, size, brand
 */
class CsvManager(
    private val context: Context,
    private val repository: ItemRepository
) {

    companion object {
        private val HEADER = listOf("barcode", "description", "price", "department", "size", "brand")
    }

    /** Import (upsert by barcode) from a SAF document [uri]. */
    suspend fun import(uri: Uri): ImportSummary = withContext(Dispatchers.IO) {
        var added = 0
        var updated = 0
        var failed = 0
        val failedRows = mutableListOf<String>()

        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).use { reader ->
                var lineNumber = 0
                reader.forEachLine { rawLine ->
                    lineNumber++
                    val line = rawLine.trim()
                    if (line.isEmpty()) return@forEachLine

                    val cols = parseCsvLine(line)

                    // Skip a header row if present.
                    if (lineNumber == 1 && cols.firstOrNull()?.equalsHeader(HEADER[0]) == true) {
                        return@forEachLine
                    }

                    try {
                        val item = rowToItem(cols)
                        when (repository.upsertByBarcode(item)) {
                            ItemRepository.UpsertResult.ADDED -> added++
                            ItemRepository.UpsertResult.UPDATED -> updated++
                        }
                    } catch (e: Exception) {
                        failed++
                        failedRows.add("Line $lineNumber: $line  (${e.message})")
                    }
                }
            }
        } ?: throw IllegalStateException("Could not open the selected file.")

        ImportSummary(added, updated, failed, failedRows)
    }

    /** Export every item to the SAF document [uri]. Returns the row count written. */
    suspend fun export(uri: Uri): Int = withContext(Dispatchers.IO) {
        val items = repository.getAllOnce()
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            OutputStreamWriter(stream).use { writer ->
                writer.appendLine(HEADER.joinToString(","))
                items.forEach { item ->
                    writer.appendLine(
                        listOf(
                            item.barcode,
                            item.description,
                            item.price.toString(),
                            item.department,
                            item.size,
                            item.brand
                        ).joinToString(",") { escape(it) }
                    )
                }
            }
        } ?: throw IllegalStateException("Could not write to the selected file.")
        items.size
    }

    private fun rowToItem(cols: List<String>): Item {
        val barcode = cols.getOrNull(0)?.trim().orEmpty()
        require(barcode.isNotEmpty()) { "Missing barcode" }
        val description = cols.getOrNull(1)?.trim().orEmpty()
        require(description.isNotEmpty()) { "Missing description" }
        val price = cols.getOrNull(2)?.trim()?.toDoubleOrNull()
            ?: throw IllegalArgumentException("Invalid price")
        return Item(
            barcode = barcode,
            description = description,
            price = price,
            department = cols.getOrNull(3)?.trim().orEmpty(),
            size = cols.getOrNull(4)?.trim().orEmpty(),
            brand = cols.getOrNull(5)?.trim().orEmpty()
        )
    }

    /** Minimal RFC-4180-ish parser handling quoted fields and escaped quotes. */
    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"'); i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(sb.toString()); sb.setLength(0)
                }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }

    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else value
}

/** Case-insensitive equality helper for header detection. */
private fun String.equalsHeader(other: String): Boolean = this.trim().equals(other, ignoreCase = true)
