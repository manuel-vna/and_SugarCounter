package com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature

import com.jumparoundcreations.mva_sugarcounter.data.productData.Product

data class ProductListState(
    val firstLetterProductMap: Map<Char, List<Product>> = emptyMap(),
) {
    val firstLetters: List<Char> = firstLetterProductMap.keys.toList()
}
