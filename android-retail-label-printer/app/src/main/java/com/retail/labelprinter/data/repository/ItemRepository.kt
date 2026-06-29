package com.retail.labelprinter.data.repository

import com.retail.labelprinter.data.local.ItemDao
import com.retail.labelprinter.data.local.entity.Item
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for item data. ViewModels talk to this, never to the DAO
 * directly, keeping persistence details out of the UI layer (MVVM).
 */
class ItemRepository(private val dao: ItemDao) {

    fun observeAll(): Flow<List<Item>> = dao.observeAll()

    fun search(query: String): Flow<List<Item>> = dao.search(query.trim())

    fun observeCount(): Flow<Int> = dao.observeCount()

    fun observeDepartments(): Flow<List<String>> = dao.observeDepartments()

    fun observeRecent(limit: Int = 5): Flow<List<Item>> = dao.observeRecent(limit)

    suspend fun getById(id: Long): Item? = dao.getById(id)

    suspend fun getByBarcode(barcode: String): Item? = dao.getByBarcode(barcode.trim())

    suspend fun getAllOnce(): List<Item> = dao.getAllOnce()

    /** Insert a new item, returning the generated row id. */
    suspend fun add(item: Item): Long = dao.insert(item.copy(lastUpdated = now()))

    suspend fun update(item: Item) = dao.update(item.copy(lastUpdated = now()))

    suspend fun delete(item: Item) = dao.delete(item)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    /**
     * Upsert by barcode — used by CSV import. Returns whether the row was
     * [UpsertResult.ADDED] or [UpsertResult.UPDATED].
     */
    suspend fun upsertByBarcode(item: Item): UpsertResult {
        val existing = dao.getByBarcode(item.barcode)
        return if (existing == null) {
            dao.insert(item.copy(lastUpdated = now()))
            UpsertResult.ADDED
        } else {
            dao.update(
                existing.copy(
                    description = item.description,
                    price = item.price,
                    department = item.department,
                    size = item.size,
                    brand = item.brand,
                    lastUpdated = now()
                )
            )
            UpsertResult.UPDATED
        }
    }

    private fun now() = System.currentTimeMillis()

    enum class UpsertResult { ADDED, UPDATED }
}
