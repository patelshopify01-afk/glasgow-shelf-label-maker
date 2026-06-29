package com.retail.labelprinter.ui.screens.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.repository.ItemRepository
import com.retail.labelprinter.sunmi.SunmiScannerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Result of a lookup after a scan or manual barcode entry. */
sealed interface ScanLookup {
    data object Idle : ScanLookup
    data object Searching : ScanLookup
    data class Found(val itemId: Long, val description: String) : ScanLookup
    data class NotFound(val barcode: String) : ScanLookup
}

data class ScanUiState(
    val lastBarcode: String = "",
    val manualEntry: String = "",
    val lookup: ScanLookup = ScanLookup.Idle
)

class ScanViewModel(
    private val repository: ItemRepository,
    private val scannerManager: SunmiScannerManager
) : ViewModel() {

    private val _state = MutableStateFlow(ScanUiState())
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    init {
        // Listen for hardware-scanner broadcasts from the SUNMI device.
        viewModelScope.launch {
            scannerManager.scannedBarcodes().collect { barcode ->
                lookup(barcode)
            }
        }
    }

    fun onManualEntryChange(value: String) {
        _state.update { it.copy(manualEntry = value) }
    }

    fun submitManualEntry() {
        val code = _state.value.manualEntry.trim()
        if (code.isNotEmpty()) lookup(code)
    }

    fun lookup(barcode: String) {
        val code = barcode.trim()
        if (code.isEmpty()) return
        _state.update { it.copy(lastBarcode = code, lookup = ScanLookup.Searching) }
        viewModelScope.launch {
            val item = repository.getByBarcode(code)
            _state.update {
                it.copy(
                    lookup = if (item != null) {
                        ScanLookup.Found(item.itemId, item.description)
                    } else {
                        ScanLookup.NotFound(code)
                    }
                )
            }
        }
    }

    fun reset() {
        _state.update { it.copy(lookup = ScanLookup.Idle, manualEntry = "") }
    }
}
