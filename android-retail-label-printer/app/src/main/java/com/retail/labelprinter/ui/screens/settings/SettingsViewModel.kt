package com.retail.labelprinter.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.settings.AppSettings
import com.retail.labelprinter.data.settings.SettingsStore
import com.retail.labelprinter.sunmi.PrinterResult
import com.retail.labelprinter.sunmi.SunmiPrinterManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One-shot message shown after a printer test. */
sealed interface TestResult {
    data object None : TestResult
    data object Running : TestResult
    data class Ok(val message: String) : TestResult
    data class Error(val message: String) : TestResult
}

class SettingsViewModel(
    private val settingsStore: SettingsStore,
    private val printerManager: SunmiPrinterManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsStore.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    private val _testResult = MutableStateFlow<TestResult>(TestResult.None)
    val testResult: StateFlow<TestResult> = _testResult.asStateFlow()

    fun setStoreName(value: String) = viewModelScope.launch { settingsStore.setStoreName(value) }
    fun setLabelWidth(mm: Int) = viewModelScope.launch { settingsStore.setLabelWidth(mm) }
    fun setDefaultCopies(copies: Int) = viewModelScope.launch { settingsStore.setDefaultCopies(copies) }
    fun setTestMode(enabled: Boolean) = viewModelScope.launch { settingsStore.setTestMode(enabled) }

    /** Print the built-in sample shelf label to verify the printer works. */
    fun runPrinterTest() {
        _testResult.value = TestResult.Running
        viewModelScope.launch {
            val current = settingsStore.settings.first()
            when (val result = printerManager.printTestLabel(current)) {
                is PrinterResult.Success ->
                    _testResult.value = TestResult.Ok(
                        if (current.testMode) "Sample label logged (test mode)."
                        else "Sample label sent to printer."
                    )
                is PrinterResult.Error ->
                    _testResult.value = TestResult.Error(result.message)
            }
        }
    }

    fun clearTestResult() {
        _testResult.value = TestResult.None
    }
}
