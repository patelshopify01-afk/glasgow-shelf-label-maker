package com.retail.labelprinter.sunmi

import android.content.Context
import android.util.Log
import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.settings.AppSettings

private const val TAG = "SunmiPrinter"

/**
 * Abstraction over the SUNMI printer. The app talks only to this interface so the
 * real SDK can be swapped in without touching ViewModels or UI.
 *
 * The default binding ([MockSunmiPrinterManager]) logs every command and is used:
 *  - on non-SUNMI hardware / emulators, and
 *  - whenever "Test mode" is enabled in Settings.
 *
 * To drive real hardware, implement [SunmiPrinterController] (see
 * SunmiPrinterController.kt.template) and select it in [AppContainer].
 */
interface SunmiPrinterManager {

    /** Bind to the underlying printer service. Safe to call repeatedly. */
    fun connect()

    /** Release the printer service. */
    fun disconnect()

    /** Query current hardware state without printing. */
    suspend fun checkStatus(): PrinterResult

    /**
     * Render and print one shelf label for [item], [copies] times.
     * [settings] supplies store name, paper width and test-mode flag.
     */
    suspend fun printLabel(item: Item, copies: Int, settings: AppSettings): PrinterResult

    /** Print a fixed sample shelf label — used by the "Printer test" button. */
    suspend fun printTestLabel(settings: AppSettings): PrinterResult
}

/**
 * Fully functional simulation. Renders the exact same label text the real printer
 * would receive and writes it to Logcat, so the whole flow can be verified without
 * a SUNMI device. Returns [PrinterResult.Success] for valid jobs.
 */
class MockSunmiPrinterManager(
    private val renderer: LabelTemplateRenderer = LabelTemplateRenderer()
) : SunmiPrinterManager {

    private var connected = false

    override fun connect() {
        connected = true
        Log.i(TAG, "[MOCK] Printer service bound.")
    }

    override fun disconnect() {
        connected = false
        Log.i(TAG, "[MOCK] Printer service unbound.")
    }

    override suspend fun checkStatus(): PrinterResult {
        if (!connected) connect()
        Log.i(TAG, "[MOCK] Status OK — paper loaded, printer ready.")
        return PrinterResult.Success
    }

    override suspend fun printLabel(item: Item, copies: Int, settings: AppSettings): PrinterResult {
        if (!connected) connect()
        val safeCopies = copies.coerceAtLeast(1)
        val preview = renderer.renderPlainText(item, settings)
        repeat(safeCopies) { index ->
            Log.i(TAG, "[MOCK] ----- Label ${index + 1}/$safeCopies -----\n$preview")
        }
        Log.i(TAG, "[MOCK] Feed + cut. Printed $safeCopies copy(ies) for '${item.description}'.")
        return PrinterResult.Success
    }

    override suspend fun printTestLabel(settings: AppSettings): PrinterResult {
        val sample = Item(
            barcode = "0123456789012",
            description = "Sample Shelf Label",
            price = 4.99,
            department = "Grocery",
            size = "500g",
            brand = "Acme"
        )
        Log.i(TAG, "[MOCK] Printing sample shelf label…")
        return printLabel(sample, copies = 1, settings = settings)
    }
}

/**
 * Convenience factory. Swap the returned implementation for your real
 * [SunmiPrinterController] once the SUNMI SDK is wired in.
 */
object PrinterFactory {
    fun create(context: Context): SunmiPrinterManager {
        // return SunmiPrinterController(context)   // <-- real hardware (needs SDK)
        return MockSunmiPrinterManager()
    }
}
