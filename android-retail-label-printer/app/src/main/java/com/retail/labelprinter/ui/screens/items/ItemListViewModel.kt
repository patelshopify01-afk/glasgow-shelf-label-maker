package com.retail.labelprinter.ui.screens.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.repository.ItemRepository
import com.retail.labelprinter.data.settings.SettingsStore
import com.retail.labelprinter.sunmi.PrinterResult
import com.retail.labelprinter.sunmi.SunmiPrinterManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Result of a batch print run, surfaced to the UI as a transient banner. */
sealed interface BatchPrintState {
    data object Idle : BatchPrintState
    data object Running : BatchPrintState
    data class Done(val printed: Int, val failed: Int) : BatchPrintState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ItemListViewModel(
    private val repository: ItemRepository,
    private val settingsStore: SettingsStore,
    private val printerManager: SunmiPrinterManager
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Live, reactive list that re-queries whenever the search text changes. */
    val items: StateFlow<List<Item>> = _query
        .flatMapLatest { q -> repository.search(q) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // --- Batch selection state ---
    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    private val _batchState = MutableStateFlow<BatchPrintState>(BatchPrintState.Idle)
    val batchState: StateFlow<BatchPrintState> = _batchState.asStateFlow()

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch { repository.delete(item) }
    }

    fun enterSelectionMode(initialId: Long) {
        _selectionMode.value = true
        _selectedIds.update { it + initialId }
    }

    fun exitSelectionMode() {
        _selectionMode.value = false
        _selectedIds.value = emptySet()
    }

    fun toggleSelection(id: Long) {
        _selectedIds.update { current ->
            if (id in current) current - id else current + id
        }
        if (_selectedIds.value.isEmpty()) _selectionMode.value = false
    }

    fun selectAll() {
        _selectedIds.value = items.value.map { it.itemId }.toSet()
    }

    /** Print one label (default copies) for every selected item, aggregating failures. */
    fun printSelected() {
        val ids = _selectedIds.value
        if (ids.isEmpty()) return
        _batchState.value = BatchPrintState.Running
        viewModelScope.launch {
            val settings = settingsStore.settings.first()
            var printed = 0
            var failed = 0
            // Print in the on-screen order for predictability.
            val ordered = items.value.filter { it.itemId in ids }
            for (item in ordered) {
                val result = printerManager.printLabel(item, settings.defaultCopies, settings)
                if (result is PrinterResult.Success) printed++ else failed++
            }
            _batchState.value = BatchPrintState.Done(printed = printed, failed = failed)
            exitSelectionMode()
        }
    }

    fun clearBatchState() {
        _batchState.value = BatchPrintState.Idle
    }
}
