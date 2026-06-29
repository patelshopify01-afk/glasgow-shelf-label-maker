package com.retail.labelprinter.ui.screens.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.repository.ItemRepository
import com.retail.labelprinter.data.settings.AppSettings
import com.retail.labelprinter.data.settings.SettingsStore
import com.retail.labelprinter.sunmi.LabelTemplateRenderer
import com.retail.labelprinter.sunmi.PrinterResult
import com.retail.labelprinter.sunmi.SunmiPrinterManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Transient feedback after a print attempt. */
sealed interface PrintFeedback {
    data object None : PrintFeedback
    data object Printing : PrintFeedback
    data class Done(val message: String) : PrintFeedback
    data class Failed(val message: String) : PrintFeedback
}

data class PreviewUiState(
    val item: Item? = null,
    val settings: AppSettings = AppSettings(),
    val previewText: String = "",
    val copies: Int = 1,
    val feedback: PrintFeedback = PrintFeedback.None,
    val notFound: Boolean = false
)

class LabelPreviewViewModel(
    private val repository: ItemRepository,
    private val settingsStore: SettingsStore,
    private val printerManager: SunmiPrinterManager
) : ViewModel() {

    private val renderer = LabelTemplateRenderer()
    private val _state = MutableStateFlow(PreviewUiState())
    val state: StateFlow<PreviewUiState> = _state.asStateFlow()

    private var loaded = false

    fun load(itemId: Long) {
        if (loaded) return
        loaded = true
        viewModelScope.launch {
            val item = repository.getById(itemId)
            val settings = settingsStore.settings.first()
            if (item == null) {
                _state.update { it.copy(notFound = true) }
                return@launch
            }
            _state.update {
                it.copy(
                    item = item,
                    settings = settings,
                    copies = settings.defaultCopies,
                    previewText = renderer.renderPlainText(item, settings)
                )
            }
        }
    }

    fun setCopies(copies: Int) {
        _state.update { it.copy(copies = copies.coerceIn(1, 99)) }
    }

    fun print() {
        val s = _state.value
        val item = s.item ?: return
        _state.update { it.copy(feedback = PrintFeedback.Printing) }
        viewModelScope.launch {
            when (val result = printerManager.printLabel(item, s.copies, s.settings)) {
                is PrinterResult.Success -> _state.update {
                    it.copy(
                        feedback = PrintFeedback.Done(
                            "Printed ${s.copies} label${if (s.copies > 1) "s" else ""}."
                        )
                    )
                }
                is PrinterResult.Error -> _state.update {
                    it.copy(feedback = PrintFeedback.Failed(result.message))
                }
            }
        }
    }

    fun clearFeedback() {
        _state.update { it.copy(feedback = PrintFeedback.None) }
    }
}
