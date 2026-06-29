package com.retail.labelprinter.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.repository.ItemRepository
import com.retail.labelprinter.data.settings.SettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val storeName: String = "",
    val itemCount: Int = 0,
    val departmentCount: Int = 0,
    val recentItems: List<Item> = emptyList(),
    val testMode: Boolean = false
)

class DashboardViewModel(
    repository: ItemRepository,
    settingsStore: SettingsStore
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeCount(),
        repository.observeDepartments(),
        repository.observeRecent(5),
        settingsStore.settings
    ) { count, departments, recent, settings ->
        DashboardUiState(
            storeName = settings.storeName,
            itemCount = count,
            departmentCount = departments.size,
            recentItems = recent,
            testMode = settings.testMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )
}
