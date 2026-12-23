package com.jumparoundcreations.mva_sugarcounter.api

import com.jumparoundcreations.mva_sugarcounter.api.data.ProductResponseOFF
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FoodApiRepository(
    private val foodApiService: FoodApiService,
) {
    private val _apiRetrievalState = MutableStateFlow(FoodApiRetrievalState())
    val apiRetrievalState: StateFlow<FoodApiRetrievalState> = _apiRetrievalState.asStateFlow()

    suspend fun fetchProductByBarcode(barcode: String): Result<ProductResponseOFF> {
        val result = foodApiService.getProductByBarcode(barcode)
        result
            .onSuccess { response ->
                val product = response.productOFF
                if (product != null) {
                    _apiRetrievalState.update {
                        FoodApiRetrievalState(
                            productName = product.productName ?: "",
                            servingQuantity = product.servingQuantity ?: 0.0,
                            nutriments =
                                FoodApiRetrievalState.Nutriments(
                                    sugars100g = product.nutriments?.sugars100g ?: 0.0,
                                    sugarsServing = product.nutriments?.sugarsServing ?: 0.0,
                                    sugarsUnit = product.nutriments?.sugarsUnit ?: "",
                                ),
                            code = product.code ?: barcode,
                            brands = product.brands,
                            countriesAvailableIn = product.countriesAvailableIn,
                        )
                    }
                } else {
                    clearState()
                }
            }.onFailure {
                clearState()
            }
        return result
    }

    fun clearState() {
        _apiRetrievalState.value = FoodApiRetrievalState()
    }
}
