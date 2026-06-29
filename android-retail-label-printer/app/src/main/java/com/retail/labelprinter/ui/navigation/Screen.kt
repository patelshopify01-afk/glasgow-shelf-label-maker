package com.retail.labelprinter.ui.navigation

/** Type-safe route definitions for the app's navigation graph. */
sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Items : Screen("items")
    data object Scan : Screen("scan")
    data object Csv : Screen("csv")
    data object Settings : Screen("settings")

    /** Add/Edit. [itemId] = -1 means "new item". */
    data object EditItem : Screen("edit?itemId={itemId}") {
        fun create(itemId: Long = -1L) = "edit?itemId=$itemId"
        const val ARG_ITEM_ID = "itemId"
    }

    /** Label preview + print for a single item. */
    data object Preview : Screen("preview/{itemId}") {
        fun create(itemId: Long) = "preview/$itemId"
        const val ARG_ITEM_ID = "itemId"
    }
}
