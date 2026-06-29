package com.retail.labelprinter.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.retail.labelprinter.data.local.entity.Item
import kotlinx.coroutines.flow.Flow

/** Data-access object for [Item]. All writes are suspend; reads expose Flow. */
@Dao
interface ItemDao {

    @Query("SELECT * FROM items ORDER BY description COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<Item>>

    /**
     * Free-text search across description, barcode and department.
     * Pass an empty/blank [query] to return everything.
     */
    @Query(
        """
        SELECT * FROM items
        WHERE (:query = ''
            OR description LIKE '%' || :query || '%'
            OR barcode LIKE '%' || :query || '%'
            OR department LIKE '%' || :query || '%')
        ORDER BY description COLLATE NOCASE ASC
        """
    )
    fun search(query: String): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE itemId = :id LIMIT 1")
    suspend fun getById(id: Long): Item?

    @Query("SELECT * FROM items WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): Item?

    @Query("SELECT COUNT(*) FROM items")
    fun observeCount(): Flow<Int>

    @Query("SELECT DISTINCT department FROM items WHERE department != '' ORDER BY department COLLATE NOCASE ASC")
    fun observeDepartments(): Flow<List<String>>

    @Query("SELECT * FROM items ORDER BY lastUpdated DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<Item>>

    @Query("SELECT * FROM items ORDER BY description COLLATE NOCASE ASC")
    suspend fun getAllOnce(): List<Item>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: Item): Long

    @Update
    suspend fun update(item: Item)

    @Delete
    suspend fun delete(item: Item)

    @Query("DELETE FROM items WHERE itemId = :id")
    suspend fun deleteById(id: Long)
}
