package com.retail.labelprinter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single retail item / shelf-label record.
 *
 * [barcode] is uniquely indexed because CSV import upserts by barcode and the
 * scanner looks items up by barcode.
 */
@Entity(
    tableName = "items",
    indices = [Index(value = ["barcode"], unique = true)]
)
data class Item(
    @PrimaryKey(autoGenerate = true)
    val itemId: Long = 0,

    /** Barcode / UPC. The natural key used for scanning and CSV upsert. */
    val barcode: String,

    val description: String,

    /** Price stored in major currency units (e.g. dollars). */
    val price: Double,

    val department: String = "",

    val size: String = "",

    val brand: String = "",

    /** Epoch millis of the last create/update. */
    val lastUpdated: Long = System.currentTimeMillis()
)
