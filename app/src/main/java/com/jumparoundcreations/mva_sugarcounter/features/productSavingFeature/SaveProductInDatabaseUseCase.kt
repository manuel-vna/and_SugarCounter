package com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature

import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRepository
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRetrievalState
import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase

class SaveProductInDatabaseUseCase(
    private val database: AppDatabase,
) {
    suspend operator fun invoke(
        foodApiRepository: FoodApiRepository,
        foodApiRetrievalState: FoodApiRetrievalState,
        productName: String,
        barcode: String,
    ) {
        val trimmedName = productName.trim()
        if (trimmedName.isEmpty()) return

        val hasApiData = foodApiRetrievalState != FoodApiRetrievalState()
        val existingProduct: Product? = database.appDao().getProductByProductName(trimmedName)

        if (existingProduct != null) {
            // Product exists in database: Update the existing product
            val updatedProduct = if (hasApiData) {
                existingProduct.copy(
                    productName = trimmedName,
                    brand = foodApiRetrievalState.brands,
                    barcodeNumber = barcode.ifEmpty { existingProduct.barcodeNumber },
                    countriesAvailableIn = foodApiRetrievalState.countriesAvailableIn,
                )
            } else {
                existingProduct.copy(
                    productName = trimmedName,
                    barcodeNumber = barcode.ifEmpty { existingProduct.barcodeNumber },
                )
            }
            database.appDao().updateProduct(updatedProduct)
        } else {
            // Product does not exist in database: Insert a new product
            val newProduct = if (hasApiData) {
                Product(
                    productName = trimmedName,
                    brand = foodApiRetrievalState.brands,
                    barcodeNumber = barcode,
                    countriesAvailableIn = foodApiRetrievalState.countriesAvailableIn,
                )
            } else {
                Product(
                    productName = trimmedName,
                    barcodeNumber = barcode,
                )
            }
            database.appDao().insertProduct(newProduct)
        }

        foodApiRepository.clearState()
    }
}
