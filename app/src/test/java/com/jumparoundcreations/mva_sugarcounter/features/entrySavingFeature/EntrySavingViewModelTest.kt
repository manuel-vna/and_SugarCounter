package com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature

import android.content.Context
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRepository
import com.jumparoundcreations.mva_sugarcounter.api.data.GetEntryByApiResult
import com.jumparoundcreations.mva_sugarcounter.api.useCases.GetDataFromApiUseCase
import com.jumparoundcreations.mva_sugarcounter.data.SugarEntry
import com.jumparoundcreations.mva_sugarcounter.data.productData.Product
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckThresholdResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckUserInputResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GetEntryByCategoryResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GramCountMode
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.ScanResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckDailyGramThresholdUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckForDefaultSavingValuesUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckUserInputUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.DisplayAllProductsUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.GetEntryByCategoryUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.SaveEntryInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.ScanBarcodeUseCase
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.RefreshProductMetadataUseCase
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.SaveProductInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.SaveProductInDatabaseUseCase.SaveResult
import com.jumparoundcreations.mva_sugarcounter.util.extensions.hasInternetAccess
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class EntrySavingViewModelTest {
    private val mockContext = mockk<Context>(relaxed = true)
    private val mockScanBarcodeUseCase = mockk<ScanBarcodeUseCase>()
    private val getEntryByCategoryUseCase = mockk<GetEntryByCategoryUseCase>()
    private val saveEntryInDatabaseUseCase = mockk<SaveEntryInDatabaseUseCase>()

    private val getDataFromApiUseCase = mockk<GetDataFromApiUseCase>()
    private val saveProductInDatabaseUseCase = mockk<SaveProductInDatabaseUseCase>()
    private val checkUserInputUseCase = mockk<CheckUserInputUseCase>()
    private val checkForDefaultSavingValuesUseCase = mockk<CheckForDefaultSavingValuesUseCase>()
    private val displayAllProductsUseCase = mockk<DisplayAllProductsUseCase>(relaxed = true)
    private val checkDailyGramThresholdUseCase = mockk<CheckDailyGramThresholdUseCase>()

    private val product = Product(productName = "Apple", barcodeNumber = "123")
    private val mockDatabase = mockk<AppDatabase>(relaxed = true)
    private lateinit var viewModel: EntrySavingViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        startKoin {
            modules(
                module {
                    single { mockDatabase }
                },
            )
        }

        viewModel =
            EntrySavingViewModel(
                mockContext,
                FoodApiRepository(mockk()),
                mockScanBarcodeUseCase,
                getEntryByCategoryUseCase,
                getDataFromApiUseCase,
                saveEntryInDatabaseUseCase,
                saveProductInDatabaseUseCase,
                mockk<RefreshProductMetadataUseCase>(relaxed = true),
                checkUserInputUseCase,
                checkForDefaultSavingValuesUseCase,
                displayAllProductsUseCase,
                checkDailyGramThresholdUseCase,
                testDispatcher,
            )

        every { displayAllProductsUseCase() } returns flowOf(listOf(product))
        coJustRun { saveEntryInDatabaseUseCase(any()) }
        coEvery { saveProductInDatabaseUseCase(any(), any()) } returns SaveProductInDatabaseUseCase.SaveResult.Saved
    }

    @After
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun testEntrySavingIntentsOpenAndCloseDatePickerandChangeSelectedDate() =
        runTest {
            viewModel.onAction(EntrySavingIntents.OpenAndCloseDatePicker)
            // advanceUntilIdle() here acts as a "synchronization point" that guarantees the ViewModel
            // has finished processing the intent before the outcome is verified with e.g. assertEquals()
            assertEquals(true, viewModel.entrySavingStates.value.datePickerShown)

            viewModel.onAction(EntrySavingIntents.OpenAndCloseDatePicker)
            advanceUntilIdle()
            assertEquals(false, viewModel.entrySavingStates.value.datePickerShown)

            // Arrange
            val newDate = 123456789L
            // Test
            viewModel.onAction(EntrySavingIntents.ChangeSelectedDate(newDate))
            advanceUntilIdle()
            assertEquals(
                newDate,
                viewModel.entrySavingStates.value.dateOfEntryEpochSec,
            )
        }

    @Test
    fun testEntrySavingIntentsEditOfCategoryField() =
        runTest {
            val categoryInField = "Chocolate"
            val categoryDropdownExpanded = true

            viewModel.onAction(
                EntrySavingIntents.EditOfCategoryField(
                    categoryInField = categoryInField,
                    categoryDropdownExpanded = categoryDropdownExpanded,
                ),
            )
            advanceUntilIdle()
            assertEquals(
                expected = categoryInField,
                actual = viewModel.entrySavingStates.value.categoryInField,
            )
            assertEquals(
                expected = categoryDropdownExpanded,
                actual = viewModel.entrySavingStates.value.categoryDropdownExpanded,
            )

            viewModel.onAction(
                EntrySavingIntents.ExpandOrCollapseCategoryDropdown(
                    categoryDropdownExpanded = categoryDropdownExpanded,
                ),
            )
            advanceUntilIdle()
            assertEquals(
                expected = categoryDropdownExpanded,
                actual = viewModel.entrySavingStates.value.categoryDropdownExpanded,
            )
        }

    @Test
    fun testEntrySavingIntentsEditOfCategoryWithinDropdownwithEntryFound() =
        runTest {
            // Arrange
            val categoryInDropdown = "Chocolate"
            val gramPerPiece = 8.0
            val amount = 2.0
            val gramTotal = gramPerPiece * amount
            val foundEntry =
                GetEntryByCategoryResult.EntryFound(
                    entry =
                        SugarEntry(
                            id = 0,
                            currentTimestamp = 123456789L,
                            date = "2025-12-15",
                            category = "Chocolate",
                            entryType = GramCountMode.PerPiece,
                            gramPerHundred = 0.0,
                            gramPerPiece = gramPerPiece,
                            quantity = 1.0,
                            amount = amount,
                            gramTotal = gramTotal,
                        ),
                )
            coEvery { getEntryByCategoryUseCase(categoryInDropdown) } returns foundEntry

            // Act
            viewModel.onAction(
                EntrySavingIntents.EditOfCategoryWithinDropdown(
                    categoryInDropdown = categoryInDropdown,
                    categoryDropdownExpanded = false,
                ),
            )
            advanceUntilIdle()

            // Assert
            assertEquals(categoryInDropdown, viewModel.entrySavingStates.value.categoryInField)
            assertEquals(false, viewModel.entrySavingStates.value.categoryDropdownExpanded)
            assertEquals(
                gramPerPiece,
                viewModel.entrySavingStates.value.entryFieldGramPerPiece
                    .toDouble(),
            )
            assertEquals(
                amount,
                viewModel.entrySavingStates.value.entryFieldAmount
                    .toDouble(),
            )
        }

    @Test
    fun testEntrySavingIntentsEditOfCategoryWithinDropdownwithNoEntryFound() =
        runTest {
            // Arrange
            val categoryInDropdown = "Chocolate"
            val categoryDropdownExpanded = true
            coEvery { getEntryByCategoryUseCase(any()) } returns GetEntryByCategoryResult.NoEntryFound

            // Act
            viewModel.onAction(
                EntrySavingIntents.EditOfCategoryWithinDropdown(
                    categoryInDropdown = categoryInDropdown,
                    categoryDropdownExpanded = categoryDropdownExpanded,
                ),
            )
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = categoryInDropdown,
                actual = viewModel.entrySavingStates.value.categoryInField,
            )
            assertEquals(
                expected = categoryDropdownExpanded,
                actual = viewModel.entrySavingStates.value.categoryDropdownExpanded,
            )
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.entryFieldGramPerHundred,
            )
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.entryFieldQuantity,
            )
        }

    @Test
    fun testforaddingaperPieceentry() =
        runTest {
            // Arrange
            val perPieceTabIndex = 1
            val perPiece = GramCountMode.PerPiece
            val entryFieldGram = "45"
            val entryFieldAmount = "25"

            // Act
            viewModel.onAction(
                EntrySavingIntents.ChangeGramCountModeTabIndex(
                    tabIndex = perPieceTabIndex,
                ),
            )
            viewModel.onAction(
                EntrySavingIntents.ChangeGramCountMode(
                    gramCountMode = perPiece,
                ),
            )
            viewModel.onAction(
                EntrySavingIntents.ChangeEntryFieldGramPerPiece(
                    entryFieldGramPerPiece = entryFieldGram,
                ),
            )
            viewModel.onAction(
                EntrySavingIntents.ChangeEntryFieldAmount(
                    entryFieldAmount = entryFieldAmount,
                ),
            )
            advanceUntilIdle()

            // Assert

            assertEquals(
                expected = perPieceTabIndex,
                actual = viewModel.entrySavingStates.value.gramCountModeTabIndex,
            )

            assertEquals(
                expected = perPiece,
                actual = viewModel.entrySavingStates.value.gramCountMode,
            )
            assertEquals(
                expected = entryFieldGram,
                actual = viewModel.entrySavingStates.value.entryFieldGramPerPiece,
            )
            assertEquals(
                expected = entryFieldAmount,
                actual = viewModel.entrySavingStates.value.entryFieldAmount,
            )
        }

    @Test
    fun testEntrySavingIntentsSaveSugarEntrywithNoCategoryGivenandDismissNoCategoryDataEnteredAlert() =
        runTest {
            // Arrange
            every { checkForDefaultSavingValuesUseCase(any()) } returns false
            every { checkUserInputUseCase(any()) } returns CheckUserInputResult.NoCategoryGiven

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.SaveData,
            )
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = true,
                actual = viewModel.entrySavingStates.value.savingProcessMissingCategoryData,
            )

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.DismissNoCategoryDataEnteredAlert,
            )
            advanceUntilIdle()

            // Arrange
            assertEquals(
                expected = false,
                actual = viewModel.entrySavingStates.value.savingProcessMissingCategoryData,
            )
        }

    @Test
    fun testEntrySavingIntentsSaveSugarEntrywithNoGramDataGivenButCategoryGivenandDismissNoSugarDataEnteredAlert() =
        runTest {
            // Arrange
            every { checkForDefaultSavingValuesUseCase(any()) } returns true
            every { checkUserInputUseCase(any()) } returns
                CheckUserInputResult.NoGramDataGivenButCategoryGiven

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.SaveData,
            )
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )
            assertEquals(
                expected = true,
                actual = viewModel.entrySavingStates.value.savingProcessMissingSugarData,
            )

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.DismissNoSugarDataEnteredAlert,
            )
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = false,
                actual = viewModel.entrySavingStates.value.savingProcessMissingSugarData,
            )
        }

    @Test
    fun testEntrySavingIntentsSaveSugarEntrywithInputDataComplete() =
        runTest {
            // Arrange
            every { checkForDefaultSavingValuesUseCase(any()) } returns false
            every { checkUserInputUseCase(any()) } returns
                CheckUserInputResult.InputDataComplete
            coEvery { checkDailyGramThresholdUseCase(any()) } returns
                CheckThresholdResult.WithinDailyThresholdBoundaries

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.SaveData,
            )
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )
            assertEquals(
                expected = CheckThresholdResult.WithinDailyThresholdBoundaries,
                actual = viewModel.entrySavingStates.value.savingProcessDailyGramThreshold,
            )
        }

    @Test
    fun testEntrySavingIntentsSaveSugarEntrywithInputDataCompleteandUserThresholdReaction() =
        runTest {
            // Arrange
            every { checkForDefaultSavingValuesUseCase(any()) } returns false
            every { checkUserInputUseCase(any()) } returns
                CheckUserInputResult.InputDataComplete
            coEvery { checkDailyGramThresholdUseCase(any()) } returns
                CheckThresholdResult.WithinDailyThresholdBoundaries

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.SaveData,
            )
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )
            assertEquals(
                expected = CheckThresholdResult.WithinDailyThresholdBoundaries,
                actual = viewModel.entrySavingStates.value.savingProcessDailyGramThreshold,
            )
        }

    @Test
    fun nameConflictStaysVisibleUntilDismissedAndPreservesTheForm() =
        runTest {
            every { checkForDefaultSavingValuesUseCase(any()) } returns false
            every { checkUserInputUseCase(any()) } returns CheckUserInputResult.InputDataComplete
            coEvery { saveProductInDatabaseUseCase(any(), any()) } returns SaveResult.NameConflict
            viewModel.onAction(EntrySavingIntents.EditOfCategoryField("Smarties", false))
            viewModel.onAction(EntrySavingIntents.ChangeEntryFieldGramPerHundred("20"))
            viewModel.onAction(EntrySavingIntents.ChangeEntryFieldQuantity("50"))
            advanceUntilIdle()
            val before = viewModel.entrySavingStates.value

            viewModel.onAction(EntrySavingIntents.SaveData)
            advanceUntilIdle()

            assertEquals(before.copy(savingProcessProductNameConflict = true), viewModel.entrySavingStates.value)

            viewModel.onAction(EntrySavingIntents.DismissProductNameConflictAlert)
            advanceUntilIdle()
            assertEquals(before, viewModel.entrySavingStates.value)
            coVerify(exactly = 0) { saveEntryInDatabaseUseCase(any()) }
        }

    @Test
    fun repeatedUnknownScansKeepCardVisibleUntilLocalOrApiMatch() =
        runTest {
            mockkStatic(Context::hasInternetAccess)
            try {
                every { mockContext.hasInternetAccess() } returns true
                coEvery { getDataFromApiUseCase("123") } returns GetEntryByApiResult.ProductNotFound
                coEvery { mockScanBarcodeUseCase() } returns ScanResult.ScanResultNoEntryInDbForBarcode("123")

                repeat(2) {
                    viewModel.onAction(EntrySavingIntents.ScanBarcode)
                    advanceUntilIdle()
                    assertEquals("123", viewModel.entrySavingStates.value.barcodeNumber)
                    assertEquals(true, viewModel.entrySavingStates.value.showBarcodeNotFoundCard)
                }

                coEvery { getDataFromApiUseCase("123") } returns
                    GetEntryByApiResult.ProductFound(GramCountMode.PerHundred, "Apple", 10.0, null)
                viewModel.onAction(EntrySavingIntents.ScanBarcode)
                advanceUntilIdle()
                assertEquals("123", viewModel.entrySavingStates.value.barcodeNumber)
                assertEquals(false, viewModel.entrySavingStates.value.showBarcodeNotFoundCard)

                every { mockContext.hasInternetAccess() } returns false
                viewModel.onAction(EntrySavingIntents.ScanBarcode)
                advanceUntilIdle()
                assertEquals("123", viewModel.entrySavingStates.value.barcodeNumber)
                assertEquals(true, viewModel.entrySavingStates.value.showBarcodeNotFoundCard)

                coEvery { mockScanBarcodeUseCase() } returns ScanResult.FoundProductForBarcode("Pear", "456")
                coEvery { getEntryByCategoryUseCase("Pear") } returns GetEntryByCategoryResult.NoEntryFound
                viewModel.onAction(EntrySavingIntents.ScanBarcode)
                advanceUntilIdle()
                assertEquals("456", viewModel.entrySavingStates.value.barcodeNumber)
                assertEquals(false, viewModel.entrySavingStates.value.showBarcodeNotFoundCard)
            } finally {
                unmockkStatic(Context::hasInternetAccess)
            }
        }

    @Test
    fun knownBarcodeIsSavedWithoutGramDataOnlyWhenSaveIsPressed() =
        runTest {
            coEvery { mockScanBarcodeUseCase() } returns ScanResult.FoundProductForBarcode("Apple", "00123")
            coEvery { getEntryByCategoryUseCase("Apple") } returns GetEntryByCategoryResult.NoEntryFound
            every { checkForDefaultSavingValuesUseCase(any()) } returns false
            every { checkUserInputUseCase(any()) } returns CheckUserInputResult.NoGramDataGivenButCategoryGiven

            viewModel.onAction(EntrySavingIntents.ScanBarcode)
            advanceUntilIdle()
            coVerify(exactly = 0) { saveProductInDatabaseUseCase(any(), any()) }

            viewModel.onAction(EntrySavingIntents.SaveData)
            advanceUntilIdle()
            coVerify(exactly = 0) { saveEntryInDatabaseUseCase(any()) }
            coVerify(exactly = 1) {
                saveProductInDatabaseUseCase(match { it.barcodeNumber == "00123" }, any())
            }
        }

    @Test
    fun testEntrySavingIntentsClearInputFields() =
        runTest {
            // Arrange
            coEvery { mockScanBarcodeUseCase() } returns
                ScanResult.FoundProductForBarcode(productName = "Apple", barcode = "1234567890123")
            coEvery { getEntryByCategoryUseCase("Apple") } returns GetEntryByCategoryResult.NoEntryFound

            viewModel.onAction(EntrySavingIntents.ScanBarcode)
            advanceUntilIdle()
            assertEquals(
                expected = "1234567890123",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )

            // Act
            viewModel.onAction(
                action = EntrySavingIntents.ClearInputFields,
            )
            advanceUntilIdle()
            // Assert
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.categoryInField,
            )
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.entryFieldGramPerHundred,
            )
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.entryFieldQuantity,
            )
            assertEquals(
                expected = 0,
                actual = viewModel.entrySavingStates.value.gramCountModeTabIndex,
            )
        }

    @Test
    fun testEntrySavingIntentsClearBarcodeDataClearsBarcodeNumber() =
        runTest {
            // Arrange
            coEvery { mockScanBarcodeUseCase() } returns
                ScanResult.FoundProductForBarcode(productName = "Apple", barcode = "1234567890123")
            coEvery { getEntryByCategoryUseCase("Apple") } returns GetEntryByCategoryResult.NoEntryFound

            viewModel.onAction(EntrySavingIntents.ScanBarcode)
            advanceUntilIdle()
            assertEquals(
                expected = "1234567890123",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )

            // Act
            viewModel.onAction(EntrySavingIntents.ClearBarcodeData)
            advanceUntilIdle()

            // Assert
            assertEquals(
                expected = "",
                actual = viewModel.entrySavingStates.value.barcodeNumber,
            )
            assertEquals(
                expected = false,
                actual = viewModel.entrySavingStates.value.showBarcodeNotFoundCard,
            )
            assertEquals(
                expected = false,
                actual = viewModel.entrySavingStates.value.barcodeInfoSheetShown,
            )
        }
}
