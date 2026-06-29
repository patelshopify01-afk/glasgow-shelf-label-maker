package com.retail.labelprinter

import android.content.Context
import com.retail.labelprinter.data.csv.CsvManager
import com.retail.labelprinter.data.local.AppDatabase
import com.retail.labelprinter.data.repository.ItemRepository
import com.retail.labelprinter.data.settings.SettingsStore
import com.retail.labelprinter.sunmi.PrinterFactory
import com.retail.labelprinter.sunmi.SunmiPrinterManager
import com.retail.labelprinter.sunmi.SunmiScannerManager

/**
 * Manual dependency container (lightweight DI without a framework). Built once in
 * [LabelPrinterApp] and shared by all ViewModels via [ViewModelFactory]. Keeping
 * this explicit avoids kapt/Hilt build complexity while preserving MVVM layering.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.get(context)

    val itemRepository: ItemRepository = ItemRepository(database.itemDao())

    val settingsStore: SettingsStore = SettingsStore(context)

    val csvManager: CsvManager = CsvManager(context, itemRepository)

    val scannerManager: SunmiScannerManager = SunmiScannerManager(context)

    /**
     * Defaults to the mock printer so the app runs anywhere. Swap inside
     * [PrinterFactory.create] to use real SUNMI hardware.
     */
    val printerManager: SunmiPrinterManager = PrinterFactory.create(context)
}
