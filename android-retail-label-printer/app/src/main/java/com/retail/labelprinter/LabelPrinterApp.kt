package com.retail.labelprinter

import android.app.Application

/** Application entry point. Owns the singleton [AppContainer]. */
class LabelPrinterApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Eagerly bind the printer service so the first print is fast.
        container.printerManager.connect()
    }
}
