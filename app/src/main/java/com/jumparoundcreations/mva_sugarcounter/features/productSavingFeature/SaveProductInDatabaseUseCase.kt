package com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature

import androidx.room.withTransaction
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRetrievalState
import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.EntrySavingStates

class SaveProductInDatabaseUseCase(
    private val database: AppDatabase,
) {
    // For this class a dedicated documentation-md-file exists
    enum class SaveResult { Saved, Rescanned, NameConflict, Skipped }

    suspend operator fun invoke(
        state: EntrySavingStates,
        apiState: FoodApiRetrievalState,
    ): SaveResult {
        val productName = state.categoryInField.trim()
        if (productName.isEmpty()) return SaveResult.Skipped

        val barcode = state.barcodeNumber.trim()
        val dao = database.appDao()
        return database.withTransaction {
            val scanned = barcode.takeIf { it.isNotEmpty() }?.let { dao.getProductByBarcode(it) }
            if (scanned != null) {
                if (scanned.productName != productName) {
                    if (dao.getProductByProductName(productName) != null) return@withTransaction SaveResult.NameConflict
                    dao.updateProductOnEdit(scanned.productName, productName)
                }
                return@withTransaction SaveResult.Rescanned
            }

            val existing = dao.getProductByProductName(productName)
            val api = apiState.takeIf { barcode.isNotEmpty() && it.code == barcode }
            val brand = api?.brands.orEmpty()
            val countries = api?.countriesAvailableIn.orEmpty()
            if (existing == null) {
                dao.insertProduct(
                    Product(
                        productName = productName,
                        barcodeNumber = barcode.ifEmpty { null },
                        brand = brand,
                        countriesAvailableIn = countries,
                    ),
                )
            } else if (barcode.isNotEmpty()) {
                if (!existing.barcodeNumber.isNullOrBlank()) return@withTransaction SaveResult.NameConflict
                dao.linkFirstBarcode(existing.id, barcode, brand, countries)
            }
            SaveResult.Saved
        }
    }
}
