package com.jumparoundcreations.mva_sugarcounter.api.useCases

import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRepository

class GetDataFromApiUseCase(
    private val foodApiRepository: FoodApiRepository,
) {

    suspend operator fun invoke(barcode: String) {
        foodApiRepository.fetchProductByBarcode(barcode)
    }

}
