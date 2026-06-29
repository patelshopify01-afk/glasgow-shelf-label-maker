package com.retail.labelprinter.ui.screens.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.retail.labelprinter.data.local.entity.Item
import com.retail.labelprinter.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Editable form state for one item. */
data class EditFormState(
    val itemId: Long = -1L,
    val barcode: String = "",
    val description: String = "",
    val price: String = "",
    val department: String = "",
    val size: String = "",
    val brand: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
) {
    val isEditing: Boolean get() = itemId > 0
}

class EditItemViewModel(
    private val repository: ItemRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditFormState())
    val state: StateFlow<EditFormState> = _state.asStateFlow()

    private var loadedFor: Long? = null

    /** Load an existing item once, or prefill barcode for a new one. */
    fun load(itemId: Long, prefillBarcode: String) {
        if (loadedFor == itemId) return
        loadedFor = itemId

        if (itemId <= 0) {
            _state.value = EditFormState(barcode = prefillBarcode)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val item = repository.getById(itemId)
            if (item == null) {
                _state.update { it.copy(isLoading = false, error = "Item not found.") }
            } else {
                _state.value = EditFormState(
                    itemId = item.itemId,
                    barcode = item.barcode,
                    description = item.description,
                    price = item.price.toString(),
                    department = item.department,
                    size = item.size,
                    brand = item.brand
                )
            }
        }
    }

    fun onBarcode(v: String) = _state.update { it.copy(barcode = v, error = null) }
    fun onDescription(v: String) = _state.update { it.copy(description = v, error = null) }
    fun onPrice(v: String) = _state.update { it.copy(price = v, error = null) }
    fun onDepartment(v: String) = _state.update { it.copy(department = v) }
    fun onSize(v: String) = _state.update { it.copy(size = v) }
    fun onBrand(v: String) = _state.update { it.copy(brand = v) }

    fun save() {
        val s = _state.value
        val barcode = s.barcode.trim()
        val description = s.description.trim()
        val price = s.price.trim().toDoubleOrNull()

        when {
            barcode.isEmpty() -> return fail("Barcode is required.")
            description.isEmpty() -> return fail("Description is required.")
            price == null -> return fail("Enter a valid price.")
            price < 0 -> return fail("Price cannot be negative.")
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val item = Item(
                    itemId = if (s.itemId > 0) s.itemId else 0,
                    barcode = barcode,
                    description = description,
                    price = price!!,
                    department = s.department.trim(),
                    size = s.size.trim(),
                    brand = s.brand.trim()
                )
                if (s.itemId > 0) repository.update(item) else repository.add(item)
                _state.update { it.copy(isLoading = false, saved = true) }
            } catch (e: Exception) {
                // Most likely a duplicate barcode (unique index).
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Could not save — barcode may already exist."
                    )
                }
            }
        }
    }

    private fun fail(message: String) {
        _state.update { it.copy(error = message) }
    }
}
