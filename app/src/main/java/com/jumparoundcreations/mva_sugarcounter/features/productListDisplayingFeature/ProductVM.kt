package com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature

import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jumparoundcreations.mva_sugarcounter.data.SugarEntry
import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import com.jumparoundcreations.mva_sugarcounter.util.DatabaseConstants
import com.jumparoundcreations.mva_sugarcounter.util.TestData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ProductVM :
    ViewModel(),
    KoinComponent {
    private val database by inject<AppDatabase>()

    // SateFlows: START
    private val _productListState = MutableStateFlow(ProductListState())
    val productListState = _productListState.asStateFlow()

    private val _productListScrollState =
        MutableStateFlow(LazyListState())
    val productListScrollState = _productListScrollState.asStateFlow()

    private val _scrollSearchMenuExpanded = MutableStateFlow(false)
    val scrollSearchMenuExpanded = _scrollSearchMenuExpanded.asStateFlow()

    private val _deletionCheckboxes = MutableStateFlow(ProductStates())
    val deletionCheckboxes = _deletionCheckboxes.asStateFlow()

    private val _productBottomSheetShown = MutableStateFlow(false)
    val productBottomSheetShown = _productBottomSheetShown.asStateFlow()

    private val _clickedProduct =
        MutableStateFlow(Product(productName = "", deletionCheckbox = false))
    val clickedProduct = _clickedProduct.asStateFlow()

    private val _entrySugarForClickedProduct =
        MutableStateFlow(
            SugarEntry(
                id = DatabaseConstants.DEFAULT_DATABASE_INT,
                currentTimestamp = DatabaseConstants.DEFAULT_DATABASE_TIMESTAMP,
                date = DatabaseConstants.DEFAULT_DATABASE_STRING,
                category = DatabaseConstants.DEFAULT_DATABASE_STRING,
                entryType = DatabaseConstants.DEFAULT_GRAM_COUNT_MODE,
                gramPerHundred = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                gramPerPiece = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                quantity = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                amount = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                gramTotal = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
            ),
        )
    val entrySugarForClickedProduct = _entrySugarForClickedProduct.asStateFlow()

    // SateFlows: END

    // Observer _products: START
    // Observer that is used to observe Dao of RoomDB
    private val productObserver =
        Observer<List<Product>> { listOfProducts ->
            val sortedProducts =
                listOfProducts
                    .filter { it.productName.isNotBlank() }
                    .groupBy { it.productName.uppercase().first() }
                    .mapValues { (_, products) -> products.sortedBy { it.productName } }
                    .toSortedMap()
            _productListState.value = ProductListState(firstLetterProductMap = sortedProducts)
        }

    init {
        database
            .appDao()
            .getAllProducts()
            .observeForever(productObserver)
    }

    override fun onCleared() {
        super.onCleared()
        // Stop observing at Dao of RoomDB when this ViewModel is cleared
        database
            .appDao()
            .getAllProducts()
            .removeObserver(productObserver)
    }
    // Observer _products: END

    // Actions: START
    fun actionHandleProductScrollState(
        index: Int,
        scrollState: LazyListState,
    ) {
        viewModelScope.launch {
            scrollState.scrollToItem(index)
        }
        _productListScrollState.value = scrollState
    }

    fun actionChangeScrollSearchMenuExpanded(expanded: Boolean) {
        _scrollSearchMenuExpanded.value = expanded
    }

    fun actionShowDeletionCheckboxes() {
        _deletionCheckboxes.value =
            ProductStates(
                deletionCheckboxesDisplayed = true,
                deletionButtonsDisplayed = true,
            )
    }

    fun actionHideDeletionCheckboxes() {
        _deletionCheckboxes.value =
            ProductStates(
                deletionCheckboxesDisplayed = false,
                deletionButtonsDisplayed = false,
            )
    }

    fun actionChangeDeleteCheckbox(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            database.appDao().setProductDeletionChecked(product.id, !product.deletionCheckbox)
        }
    }

    fun actionDeleteCheckedProducts() {
        viewModelScope.launch(Dispatchers.IO) {
            database.appDao().deleteCheckedProducts()
        }
    }

    fun actionChangeProductBottomSheetShown(
        productBottomSheet: Boolean,
        clickedProduct: Product?,
    ) {
        _productBottomSheetShown.value = productBottomSheet
        clickedProduct?.let {
            _clickedProduct.value = it
            retrieveLastEntriesForClickedProduct(clickedProduct = it)
        }
    }
    // Actions: END

    private fun retrieveLastEntriesForClickedProduct(clickedProduct: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            val lastEntrySugar: SugarEntry? =
                database.appDao().checkIfEntryExistsForCategory(clickedProduct.productName)
            _entrySugarForClickedProduct.value = lastEntrySugar ?: SugarEntry(
                id = DatabaseConstants.DEFAULT_DATABASE_INT,
                currentTimestamp = DatabaseConstants.DEFAULT_DATABASE_TIMESTAMP,
                date = DatabaseConstants.DEFAULT_DATABASE_STRING,
                category = DatabaseConstants.DEFAULT_DATABASE_STRING,
                entryType = DatabaseConstants.DEFAULT_GRAM_COUNT_MODE,
                gramPerHundred = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                gramPerPiece = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                quantity = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                amount = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
                gramTotal = DatabaseConstants.DEFAULT_DATABASE_DOUBLE,
            )
        }
    }

    // Testing Purposes: START
    // Call to this method has to be added somewhere
    fun addProductTestData() {
        viewModelScope.launch(Dispatchers.IO) {
            repeat(150) {
                val randomWord = List(3) { ('A'..'Z').random() }.joinToString("")

                database.appDao().insertProduct(
                    Product(
                        productName = randomWord.trim(),
                        barcodeNumber = TestData.TEST_BARCODE_NUMBER + it,
                    ),
                )
            }
        }
    }
    // Testing Purposes: END
}
