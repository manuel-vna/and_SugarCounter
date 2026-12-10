package com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRepository
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRetrievalState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductSavingViewModel(
    private val foodApiRepository: FoodApiRepository,
    private val saveProductInDatabaseUseCase: SaveProductInDatabaseUseCase
) : ViewModel() {

    val apiRetrievalState: StateFlow<FoodApiRetrievalState> = foodApiRepository.apiRetrievalState

    fun actionSaveProduct(productName: String, barcode: String) {
        viewModelScope.launch {
            saveProductInDatabaseUseCase(
                foodApiRepository,
                apiRetrievalState.value,
                productName,
                barcode
            )
        }

    }
}
