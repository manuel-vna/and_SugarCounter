package com.jumparoundcreations.mva_sugarcounter.api.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// OFF = Open Food Facts API
@Serializable
data class ProductResponseOFF(
    @SerialName("product") val productOFF: ProductOFF? = null,
    @SerialName("status") val status: Int,
    @SerialName("status_verbose") val statusVerbose: String? = null,
)

@Serializable
data class ProductOFF(
    @SerialName("product_name") val productName: String? = null,
    @SerialName("serving_quantity") val servingQuantity: Double? = null,
    @SerialName("nutriments") val nutriments: Nutriments? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("brands_tags") val brandTags: List<String>? = null,
    @SerialName("countries_tags") val countriesTags: List<String>? = null,
) {
    val brands: String
        get() =
            brandTags?.takeIf { it.isNotEmpty() }?.joinToString(", ") {
                it
                    .removePrefix("en:")
                    .lowercase()
                    .replaceFirstChar { char -> char.uppercase() }
            } ?: ""

    val countriesAvailableIn: String
        get() =
            countriesTags?.takeIf { it.isNotEmpty() }?.joinToString(", ") {
                it
                    .removePrefix("en:")
                    .lowercase()
                    .replaceFirstChar { char -> char.uppercase() }
            } ?: ""
}

@Serializable
data class Nutriments(
    @SerialName("sugars_100g") val sugars100g: Double? = null,
    @SerialName("sugars_serving") val sugarsServing: Double? = null,
    @SerialName("sugars_unit") val sugarsUnit: String? = null,
)
