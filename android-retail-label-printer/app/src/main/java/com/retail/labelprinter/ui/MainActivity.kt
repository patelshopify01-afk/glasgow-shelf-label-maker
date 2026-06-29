package com.retail.labelprinter.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.retail.labelprinter.LabelPrinterApp
import com.retail.labelprinter.ui.navigation.AppNavGraph
import com.retail.labelprinter.ui.theme.RetailLabelPrinterTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as LabelPrinterApp).container
        val factory = ViewModelFactory(container)

        setContent {
            RetailLabelPrinterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(viewModelFactory = factory)
                }
            }
        }
    }
}
