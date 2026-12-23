package com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases

import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import kotlinx.coroutines.flow.Flow

class DisplayAllProductsUseCase(
    private val database: AppDatabase,
) {
    operator fun invoke(): Flow<List<Product>> = database.appDao().observeAllProducts()
}
