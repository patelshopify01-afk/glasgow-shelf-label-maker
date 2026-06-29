package com.retail.labelprinter.ui.screens.csv

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.csv.CsvManager
import com.retail.labelprinter.data.csv.ImportSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CsvUiState(
    val isBusy: Boolean = false,
    val summary: ImportSummary? = null,
    val exportedCount: Int? = null,
    val error: String? = null
)

class CsvViewModel(
    private val csvManager: CsvManager
) : ViewModel() {

    private val _state = MutableStateFlow(CsvUiState())
    val state: StateFlow<CsvUiState> = _state.asStateFlow()

    fun import(uri: Uri) {
        viewModelScope.launch {
            _state.value = CsvUiState(isBusy = true)
            try {
                val summary = csvManager.import(uri)
                _state.update { it.copy(isBusy = false, summary = summary) }
            } catch (e: Exception) {
                _state.update { it.copy(isBusy = false, error = e.message ?: "Import failed.") }
            }
        }
    }

    fun export(uri: Uri) {
        viewModelScope.launch {
            _state.value = CsvUiState(isBusy = true)
            try {
                val count = csvManager.export(uri)
                _state.update { it.copy(isBusy = false, exportedCount = count) }
            } catch (e: Exception) {
                _state.update { it.copy(isBusy = false, error = e.message ?: "Export failed.") }
            }
        }
    }

    fun clear() {
        _state.value = CsvUiState()
    }
}
