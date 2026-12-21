package com.jumparoundcreations.mva_sugarcounter.api

import com.jumparoundcreations.mva_sugarcounter.BuildConfig
import com.jumparoundcreations.mva_sugarcounter.api.data.ProductResponseOFF
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders

interface FoodApiService {
    suspend fun getProductByBarcode(barcode: String): Result<ProductResponseOFF>
}

class FoodApiServiceImpl(
    private val client: HttpClient,
) : FoodApiService {
    override suspend fun getProductByBarcode(barcode: String): Result<ProductResponseOFF> =
        try {
            val response: ProductResponseOFF =
                client
                    .get("https://world.openfoodfacts.net/api/v2/product/$barcode") {
                        header(
                            HttpHeaders.UserAgent,
                            "SugarCounter/${BuildConfig.VERSION_NAME} (jumparoundcreations@gmail.com)",
                        )
                    }.body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
}
