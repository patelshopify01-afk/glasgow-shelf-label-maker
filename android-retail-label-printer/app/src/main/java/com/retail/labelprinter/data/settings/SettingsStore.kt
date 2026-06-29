package com.retail.labelprinter.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

/** App-wide configuration: store name, label width, default copies, test mode. */
data class AppSettings(
    val storeName: String = "My Retail Store",
    /** Label/paper width in millimetres. SUNMI 80mm printer = 80. 58mm models = 58. */
    val labelWidthMm: Int = 80,
    val defaultCopies: Int = 1,
    /**
     * When true, print jobs are logged instead of sent to hardware. Lets the app
     * be fully exercised on a non-SUNMI device / emulator.
     */
    val testMode: Boolean = false
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val STORE_NAME = stringPreferencesKey("store_name")
        val LABEL_WIDTH = intPreferencesKey("label_width_mm")
        val DEFAULT_COPIES = intPreferencesKey("default_copies")
        val TEST_MODE = booleanPreferencesKey("test_mode")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            storeName = p[Keys.STORE_NAME] ?: "My Retail Store",
            labelWidthMm = p[Keys.LABEL_WIDTH] ?: 80,
            defaultCopies = (p[Keys.DEFAULT_COPIES] ?: 1).coerceAtLeast(1),
            testMode = p[Keys.TEST_MODE] ?: false
        )
    }

    suspend fun setStoreName(value: String) = context.dataStore.edit { it[Keys.STORE_NAME] = value }

    suspend fun setLabelWidth(mm: Int) = context.dataStore.edit { it[Keys.LABEL_WIDTH] = mm }

    suspend fun setDefaultCopies(copies: Int) =
        context.dataStore.edit { it[Keys.DEFAULT_COPIES] = copies.coerceAtLeast(1) }

    suspend fun setTestMode(enabled: Boolean) =
        context.dataStore.edit { it[Keys.TEST_MODE] = enabled }
}
