package com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature

import com.jumparoundcreations.mva_sugarcounter.api.FoodApiService
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase

class RefreshProductMetadataUseCase(
    private val database: AppDatabase,
    private val foodApiService: FoodApiService,
) {
    suspend operator fun invoke(barcode: String) {
        val dao = database.appDao()
        if (barcode.isBlank()) return

        // Keep this lookup out of the shared API state displayed on the counter.
        val response = foodApiService.getProductByBarcode(barcode).getOrNull() ?: return
        val product = response.productOFF ?: return
        if (response.status != 1 || (!product.code.isNullOrBlank() && product.code != barcode)) return

        val brand = product.brands.trim()
        val countries = product.countriesAvailableIn.trim()
        if (brand.isNotEmpty() || countries.isNotEmpty()) {
            dao.refreshProductMetadata(barcode, brand, countries)
        }
    }
}
