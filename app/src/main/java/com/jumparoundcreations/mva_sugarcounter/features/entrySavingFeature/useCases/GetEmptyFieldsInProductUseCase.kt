package com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases

import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase

class GetEmptyFieldsInProductUseCase(
    private val database: AppDatabase,
) {
    suspend operator fun invoke(productName: String) {
        val product = database.appDao().getProductByProductName(productName)
    }


}