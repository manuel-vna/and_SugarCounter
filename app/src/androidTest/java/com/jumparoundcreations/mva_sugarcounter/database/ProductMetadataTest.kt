package com.jumparoundcreations.mva_sugarcounter.database

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRetrievalState
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiService
import com.jumparoundcreations.mva_sugarcounter.api.data.ProductOFF
import com.jumparoundcreations.mva_sugarcounter.api.data.ProductResponseOFF
import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.EntrySavingStates
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.RefreshProductMetadataUseCase
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.SaveProductInDatabaseUseCase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductMetadataTest {
    private val database =
        Room
            .inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                AppDatabase::class.java,
            ).build()
    private val dao = database.appDao()
    private val calls = mutableListOf<String>()
    private var response =
        Result.success(
            ProductResponseOFF(
                status = 1,
                productOFF =
                    ProductOFF(
                        productName = "API name",
                        brandTags = listOf("brand"),
                        countriesTags = listOf("en:germany"),
                    ),
            ),
        )
    private val service =
        object : FoodApiService {
            override suspend fun getProductByBarcode(barcode: String): Result<ProductResponseOFF> {
                calls.add(barcode)
                return response
            }
        }

    private val refresh = RefreshProductMetadataUseCase(database, service)
    private val save = SaveProductInDatabaseUseCase(database)

    @After
    fun closeDatabase() = database.close()

    private val product =
        Product(
            id = 1,
            productName = "My name",
            barcodeNumber = "00123",
            deletionCheckbox = true,
        )

    @Test
    fun occupiedNameLeavesBothProductsUnchanged() =
        runBlocking {
            val other = product.copy(id = 2, productName = "Other", barcodeNumber = "123")
            dao.insertProduct(product, other)

            val result =
                save(
                    EntrySavingStates(categoryInField = "Other", barcodeNumber = "00123"),
                    FoodApiRetrievalState(),
                )

            assertEquals(SaveProductInDatabaseUseCase.SaveResult.NameConflict, result)
            assertEquals(product, dao.getProductByBarcode("00123"))
            assertEquals(other, dao.getProductByBarcode("123"))
            assertEquals(emptyList<String>(), calls)
        }

    @Test
    fun manualProductCanAcquireABarcode() =
        runBlocking {
            val state = EntrySavingStates(categoryInField = "Apple")
            save(state, FoodApiRetrievalState())
            val original = requireNotNull(dao.getProductByProductName("Apple"))
            assertEquals(null, original.barcodeNumber)
            save(state.copy(barcodeNumber = "00123"), FoodApiRetrievalState(code = "00123", brands = "Brand"))
            assertEquals(original.copy(barcodeNumber = "00123", brand = "Brand"), dao.getProductByBarcode("00123"))
        }

    @Test
    fun changingDeletionCheckboxKeepsBarcodeAndMetadata() =
        runBlocking {
            val original = product.copy(brand = "Local", countriesAvailableIn = "Spain")
            dao.insertProduct(original)
            dao.setProductDeletionChecked(original.id, false)
            assertEquals(original.copy(deletionCheckbox = false), dao.getProductByProductName("My name"))
        }

    @Test
    fun rescanRefreshesOnlyTheMatchingBarcode() =
        runBlocking {
            val original = product.copy(brand = "Old", countriesAvailableIn = "France")
            val other = original.copy(id = 2, productName = "Other", barcodeNumber = "123")
            dao.insertProduct(original, other)

            val result =
                save(
                    EntrySavingStates(categoryInField = "My name", barcodeNumber = "00123"),
                    FoodApiRetrievalState(),
                )
            assertEquals(SaveProductInDatabaseUseCase.SaveResult.Rescanned, result)
            refresh("00123")

            assertEquals(listOf("00123"), calls)
            assertEquals(
                original.copy(brand = "Brand", countriesAvailableIn = "Germany"),
                dao.getProductByProductName("My name"),
            )
            assertEquals(other, dao.getProductByProductName("Other"))
        }

    @Test
    fun renamePreservesRowAndMetadataEvenIfRefreshFails() =
        runBlocking {
            val original = product.copy(brand = "Stored", countriesAvailableIn = "Spain")
            dao.insertProduct(original)
            response = Result.failure(java.io.IOException())

            val result =
                save(
                    EntrySavingStates(categoryInField = "New name", barcodeNumber = "00123"),
                    FoodApiRetrievalState(),
                )
            assertEquals(SaveProductInDatabaseUseCase.SaveResult.Rescanned, result)
            refresh("00123")

            assertEquals(null, dao.getProductByProductName("My name"))
            assertEquals(original.copy(productName = "New name"), dao.getProductByBarcode("00123"))
            assertEquals(1, dao.getProductTableRowCount())
        }

    @Test
    fun failedLookupLeavesProductEligibleForRetry() =
        runBlocking {
            dao.insertProduct(product)
            val success = response
            response = Result.failure(java.io.IOException())
            refresh("00123")
            assertEquals(product, dao.getProductByProductName("My name"))

            response = success
            refresh("00123")
            assertEquals(
                product.copy(brand = "Brand", countriesAvailableIn = "Germany"),
                dao.getProductByProductName("My name"),
            )
        }

    @Test
    fun firstScanUsesEditedNameAndMetadataFromTheMatchingApiResponse() =
        runBlocking {
            val state = EntrySavingStates(categoryInField = "My name", barcodeNumber = "00123")
            val response =
                FoodApiRetrievalState(
                    productName = "API name",
                    code = "00123",
                    brands = "First, Second",
                    countriesAvailableIn = "France, Germany",
                )

            save(state, response)

            assertEquals(
                product.copy(brand = "First, Second", countriesAvailableIn = "France, Germany", deletionCheckbox = false),
                dao.getProductByProductName("My name"),
            )
            assertEquals(null, dao.getProductByProductName("API name"))
            assertEquals(emptyList<String>(), calls)
        }

    @Test
    fun repeatedSavesWithEditedNamesRenameTheSameRow() =
        runBlocking {
            val state = EntrySavingStates(categoryInField = "My name", barcodeNumber = "00123")
            save(state, FoodApiRetrievalState(code = "00123"))
            val original = requireNotNull(dao.getProductByBarcode("00123"))
            save(state.copy(categoryInField = "Other"), FoodApiRetrievalState())
            save(state.copy(categoryInField = "Final"), FoodApiRetrievalState())
            refresh("00123")

            assertEquals(1, dao.getProductTableRowCount())
            assertEquals(
                original.copy(productName = "Final", brand = "Brand", countriesAvailableIn = "Germany"),
                dao.getProductByBarcode("00123"),
            )
        }

    @Test
    fun missingSugarDataStillAllowsMetadataLookup() =
        runBlocking {
            dao.insertProduct(product.copy(countriesAvailableIn = "Local"))
            val state = EntrySavingStates(categoryInField = "My name", barcodeNumber = "00123")
            assertEquals(SaveProductInDatabaseUseCase.SaveResult.Rescanned, save(state, FoodApiRetrievalState()))
            refresh("00123")

            assertEquals(listOf("00123"), calls)
            assertEquals(product.copy(brand = "Brand", countriesAvailableIn = "Germany"), dao.getProductByProductName("My name"))
        }

    @Test
    fun manualProductsAreIndependentWithoutABarcode() =
        runBlocking {
            save(EntrySavingStates(categoryInField = "Apple"), FoodApiRetrievalState())
            save(EntrySavingStates(categoryInField = "Pear"), FoodApiRetrievalState())
            assertEquals(2, dao.getProductTableRowCount())
            assertEquals(emptyList<String>(), calls)
        }

    @Test
    fun newBarcodeCannotReuseANameUntilTheOriginalProductIsDeleted() =
        runBlocking {
            val original = product.copy(brand = "Old", countriesAvailableIn = "Local")
            dao.insertProduct(original)
            val state = EntrySavingStates(categoryInField = "My name", barcodeNumber = "456")
            val api = FoodApiRetrievalState(code = "456", brands = "New")

            assertEquals(SaveProductInDatabaseUseCase.SaveResult.NameConflict, save(state, api))
            assertEquals(original, dao.getProductByProductName("My name"))
            assertEquals(null, dao.getProductByBarcode("456"))
            assertEquals(1, dao.getProductTableRowCount())

            dao.deleteSpecificProductByName("My name")
            assertEquals(SaveProductInDatabaseUseCase.SaveResult.Saved, save(state, api))
            assertEquals("456", dao.getProductByProductName("My name")?.barcodeNumber)
            assertEquals("New", dao.getProductByBarcode("456")?.brand)
        }

    @Test
    fun rescanIgnoresUnrelatedApiStateAndMismatchedResponses() =
        runBlocking {
            dao.insertProduct(product)
            val state = EntrySavingStates(categoryInField = "My name", barcodeNumber = "00123")
            response =
                Result.success(
                    ProductResponseOFF(status = 1, productOFF = ProductOFF(code = "123", brandTags = listOf("other"))),
                )
            save(state, FoodApiRetrievalState(code = "123", brands = "Other"))
            refresh("00123")

            assertEquals(listOf("00123"), calls)
            assertEquals(product, dao.getProductByProductName("My name"))
        }

    @Test
    fun manualSaveLeavesStoredBarcodeAndMetadataAlone() =
        runBlocking {
            val existing = product.copy(brand = "Local")
            dao.insertProduct(existing)
            save(
                EntrySavingStates(categoryInField = "My name"),
                FoodApiRetrievalState(code = "00123", brands = "Other"),
            )

            assertEquals(emptyList<String>(), calls)
            assertEquals(existing, dao.getProductByProductName("My name"))
        }

    @Test
    fun partialResponseRefreshesOnlyReturnedFields() =
        runBlocking {
            dao.insertProduct(product.copy(brand = "Old", countriesAvailableIn = "Spain"))
            response = Result.success(ProductResponseOFF(productOFF = ProductOFF(brandTags = listOf("first")), status = 1))
            refresh("00123")
            assertEquals(product.copy(brand = "First", countriesAvailableIn = "Spain"), dao.getProductByProductName("My name"))
            response =
                Result.success(
                    ProductResponseOFF(
                        productOFF = ProductOFF(brandTags = listOf("second"), countriesTags = listOf("en:italy")),
                        status = 1,
                    ),
                )
            refresh("00123")
            assertEquals(
                product.copy(brand = "Second", countriesAvailableIn = "Italy"),
                dao.getProductByProductName("My name"),
            )
        }
}
