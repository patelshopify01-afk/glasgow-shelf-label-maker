package com.retail.labelprinter.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.retail.labelprinter.ui.ViewModelFactory
import com.retail.labelprinter.ui.screens.csv.CsvScreen
import com.retail.labelprinter.ui.screens.dashboard.DashboardScreen
import com.retail.labelprinter.ui.screens.edit.EditItemScreen
import com.retail.labelprinter.ui.screens.items.ItemListScreen
import com.retail.labelprinter.ui.screens.preview.LabelPreviewScreen
import com.retail.labelprinter.ui.screens.scan.ScanScreen
import com.retail.labelprinter.ui.screens.settings.SettingsScreen

/** Central navigation graph wiring every screen together. */
@Composable
fun AppNavGraph(viewModelFactory: ViewModelFactory) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = viewModel(factory = viewModelFactory),
                onOpenItems = { navController.navigate(Screen.Items.route) },
                onOpenScan = { navController.navigate(Screen.Scan.route) },
                onOpenCsv = { navController.navigate(Screen.Csv.route) },
                onOpenSettings = { navController.navigate(Screen.Settings.route) },
                onAddItem = { navController.navigate(Screen.EditItem.create()) },
                onOpenItem = { id -> navController.navigate(Screen.Preview.create(id)) }
            )
        }

        composable(Screen.Items.route) {
            ItemListScreen(
                viewModel = viewModel(factory = viewModelFactory),
                onBack = { navController.popBackStack() },
                onAddItem = { navController.navigate(Screen.EditItem.create()) },
                onEditItem = { id -> navController.navigate(Screen.EditItem.create(id)) },
                onPrintItem = { id -> navController.navigate(Screen.Preview.create(id)) }
            )
        }

        composable(Screen.Scan.route) {
            ScanScreen(
                viewModel = viewModel(factory = viewModelFactory),
                onBack = { navController.popBackStack() },
                onItemFound = { id -> navController.navigate(Screen.Preview.create(id)) },
                onCreateItem = { barcode ->
                    navController.navigate(Screen.EditItem.create() + "&barcode=$barcode")
                }
            )
        }

        composable(Screen.Csv.route) {
            CsvScreen(
                viewModel = viewModel(factory = viewModelFactory),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel(factory = viewModelFactory),
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditItem.route + "&barcode={barcode}",
            arguments = listOf(
                navArgument(Screen.EditItem.ARG_ITEM_ID) {
                    type = NavType.LongType; defaultValue = -1L
                },
                navArgument("barcode") {
                    type = NavType.StringType; defaultValue = ""
                }
            )
        ) { backStackEntry ->
            EditItemScreen(
                viewModel = viewModel(factory = viewModelFactory),
                itemId = backStackEntry.arguments?.getLong(Screen.EditItem.ARG_ITEM_ID) ?: -1L,
                prefillBarcode = backStackEntry.arguments?.getString("barcode").orEmpty(),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Preview.route,
            arguments = listOf(
                navArgument(Screen.Preview.ARG_ITEM_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            LabelPreviewScreen(
                viewModel = viewModel(factory = viewModelFactory),
                itemId = backStackEntry.arguments?.getLong(Screen.Preview.ARG_ITEM_ID) ?: -1L,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
