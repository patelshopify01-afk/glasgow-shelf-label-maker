package com.retail.labelprinter.sunmi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private const val TAG = "SunmiScanner"

/**
 * Receives barcodes from the SUNMI L3 hardware scanner.
 *
 * SUNMI devices broadcast scan results from the built-in scan engine / scanner
 * trigger button. This is standard Android (a [BroadcastReceiver]) and needs NO
 * SUNMI SDK — it works on any SUNMI handheld out of the box. The several action
 * strings below cover the SUNMI scan-service variants across firmware versions.
 *
 * On non-SUNMI hardware nothing is broadcast; use manual barcode entry in the UI
 * (the Scan screen provides a text field for exactly this).
 */
class SunmiScannerManager(private val context: Context) {

    private companion object {
        // Known SUNMI scan-result broadcast actions across firmware/scan-service builds.
        val SCAN_ACTIONS = listOf(
            "com.sunmi.scanner.ACTION_DATA_CODE_RECEIVED",
            "com.sunmi.scanner.Result_CallBack",
            "com.summi.scan" // legacy typo'd action present on some older units
        )
        // Extra keys carrying the decoded payload.
        val DATA_KEYS = listOf("data", "code", "SCAN_BARCODE1", "barcode")
    }

    /**
     * Cold [Flow] of scanned barcode strings. Registers the receiver when collected
     * and unregisters automatically when the collector goes away.
     */
    fun scannedBarcodes(): Flow<String> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                val code = DATA_KEYS.firstNotNullOfOrNull { key ->
                    intent.getStringExtra(key)?.takeIf { it.isNotBlank() }
                }
                if (code != null) {
                    Log.i(TAG, "Scanned barcode: $code")
                    trySend(code.trim())
                }
            }
        }

        val filter = IntentFilter().apply { SCAN_ACTIONS.forEach { addAction(it) } }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, filter)
        }

        awaitClose { runCatching { context.unregisterReceiver(receiver) } }
    }
}
