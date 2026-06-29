package com.retail.labelprinter.sunmi

import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.settings.AppSettings
import java.text.NumberFormat
import java.util.Locale

/**
 * Builds the 80mm shelf-label layout.
 *
 * Two outputs are provided from one definition so the on-screen preview and the
 * real print always match:
 *  - [renderPlainText] — a monospaced text approximation (preview + mock printer).
 *  - [buildCommands] — an ordered list of [LabelCommand]s the real
 *    [SunmiPrinterController] translates into SunmiPrinterService calls.
 *
 * Label contents: store name, item description, large price, barcode/UPC, and an
 * optional size/brand line.
 */
class LabelTemplateRenderer {

    /** A printer-agnostic instruction. The real controller maps these to SUNMI calls. */
    sealed interface LabelCommand {
        data class Text(
            val value: String,
            val align: Align = Align.LEFT,
            val sizeSp: Float = 24f,
            val bold: Boolean = false
        ) : LabelCommand

        data class Barcode(val value: String, val heightDots: Int = 100) : LabelCommand
        data class Divider(val char: Char = '-') : LabelCommand
        data class Feed(val lines: Int = 1) : LabelCommand
        data object Cut : LabelCommand
    }

    enum class Align { LEFT, CENTER, RIGHT }

    /** Characters that fit across the paper, used for the text preview/mock output. */
    private fun columnsFor(widthMm: Int): Int = if (widthMm >= 80) 32 else 24

    private fun money(price: Double): String =
        NumberFormat.getCurrencyInstance(Locale.getDefault()).format(price)

    /** The ordered command stream the real SUNMI printer consumes. */
    fun buildCommands(item: Item, settings: AppSettings): List<LabelCommand> {
        val cmds = mutableListOf<LabelCommand>()
        cmds += LabelCommand.Text(settings.storeName, Align.CENTER, sizeSp = 26f, bold = true)
        cmds += LabelCommand.Divider()
        cmds += LabelCommand.Text(item.description, Align.LEFT, sizeSp = 28f, bold = true)

        val sizeBrand = listOf(item.brand, item.size).filter { it.isNotBlank() }.joinToString(" • ")
        if (sizeBrand.isNotBlank()) {
            cmds += LabelCommand.Text(sizeBrand, Align.LEFT, sizeSp = 22f)
        }
        if (item.department.isNotBlank()) {
            cmds += LabelCommand.Text(item.department, Align.LEFT, sizeSp = 20f)
        }

        // Large, prominent price.
        cmds += LabelCommand.Text(money(item.price), Align.CENTER, sizeSp = 56f, bold = true)
        cmds += LabelCommand.Barcode(item.barcode)
        cmds += LabelCommand.Text(item.barcode, Align.CENTER, sizeSp = 20f)
        cmds += LabelCommand.Feed(2)
        cmds += LabelCommand.Cut
        return cmds
    }

    /** Monospaced text rendering for the preview screen and the mock printer. */
    fun renderPlainText(item: Item, settings: AppSettings): String {
        val cols = columnsFor(settings.labelWidthMm)
        val sb = StringBuilder()

        sb.appendLine(center(settings.storeName, cols))
        sb.appendLine("-".repeat(cols))
        sb.appendLine(item.description)

        val sizeBrand = listOf(item.brand, item.size).filter { it.isNotBlank() }.joinToString(" • ")
        if (sizeBrand.isNotBlank()) sb.appendLine(sizeBrand)
        if (item.department.isNotBlank()) sb.appendLine(item.department)

        sb.appendLine()
        sb.appendLine(center(money(item.price), cols))
        sb.appendLine()
        sb.appendLine(center("[ ${item.barcode} ]", cols))
        sb.appendLine(center(item.barcode, cols))
        return sb.toString().trimEnd()
    }

    private fun center(text: String, cols: Int): String {
        if (text.length >= cols) return text
        val pad = (cols - text.length) / 2
        return " ".repeat(pad) + text
    }
}
