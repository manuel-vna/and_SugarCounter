package com.jumparoundcreations.mva_sugarcounter.api

data class FoodApiRetrievalState(
    val productName: String = "",
    val servingQuantity: Double = 0.0,
    val nutriments: Nutriments = Nutriments(),
    val code: String = "",
    val brands: String = "",
    val countriesAvailableIn: String = "",
) {
    data class Nutriments(
        val sugars100g: Double = 0.0,
        val sugarsServing: Double = 0.0,
        val sugarsUnit: String = "",
    )
}
