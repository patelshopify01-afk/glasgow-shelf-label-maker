package com.retail.labelprinter.sunmi

/** Result of a print attempt or a status query, surfaced to the UI. */
sealed interface PrinterResult {
    data object Success : PrinterResult
    data class Error(val reason: PrinterError, val message: String) : PrinterResult
}

/** Categories of printer problems the UI handles explicitly. */
enum class PrinterError {
    SERVICE_NOT_BOUND,   // SUNMI printer service not connected/installed
    PRINTER_NOT_CONNECTED,
    OUT_OF_PAPER,
    OVERHEATED,
    UNKNOWN
}
