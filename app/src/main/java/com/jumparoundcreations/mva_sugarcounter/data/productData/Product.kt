package com.jumparoundcreations.mva_sugarcounter.data.productData

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "product_table",
    indices = [
        Index(value = ["productName"], unique = true),
        Index(value = ["barcodeNumber"], unique = true),
    ],
)
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "barcodeNumber") val barcodeNumber: String? = null,
    @ColumnInfo(name = "productName") val productName: String,
    @ColumnInfo(name = "brand") val brand: String = "",
    @ColumnInfo(name = "countriesAvailableIn") var countriesAvailableIn: String = "",
    @ColumnInfo(name = "deletionCheckbox") var deletionCheckbox: Boolean = false,
)
