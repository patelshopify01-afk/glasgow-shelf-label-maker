package com.retail.labelprinter.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.retail.labelprinter.AppContainer
import com.retail.labelprinter.ui.screens.csv.CsvViewModel
import com.retail.labelprinter.ui.screens.dashboard.DashboardViewModel
import com.retail.labelprinter.ui.screens.edit.EditItemViewModel
import com.retail.labelprinter.ui.screens.items.ItemListViewModel
import com.retail.labelprinter.ui.screens.preview.LabelPreviewViewModel
import com.retail.labelprinter.ui.screens.scan.ScanViewModel
import com.retail.labelprinter.ui.screens.settings.SettingsViewModel

/**
 * Builds ViewModels with their dependencies from [AppContainer]. Manual factory
 * keeps the project framework-free while still injecting the repository/managers.
 */
class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(container.itemRepository, container.settingsStore)

            modelClass.isAssignableFrom(ItemListViewModel::class.java) ->
                ItemListViewModel(
                    container.itemRepository,
                    container.settingsStore,
                    container.printerManager
                )

            modelClass.isAssignableFrom(EditItemViewModel::class.java) ->
                EditItemViewModel(container.itemRepository)

            modelClass.isAssignableFrom(ScanViewModel::class.java) ->
                ScanViewModel(container.itemRepository, container.scannerManager)

            modelClass.isAssignableFrom(LabelPreviewViewModel::class.java) ->
                LabelPreviewViewModel(
                    container.itemRepository,
                    container.settingsStore,
                    container.printerManager
                )

            modelClass.isAssignableFrom(CsvViewModel::class.java) ->
                CsvViewModel(container.csvManager)

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(container.settingsStore, container.printerManager)

            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        } as T
    }
}
