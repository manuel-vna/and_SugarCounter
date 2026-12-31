package com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jumparoundcreations.mva_sugarcounter.api.FoodApiRepository
import com.jumparoundcreations.mva_sugarcounter.api.data.GetEntryByApiResult
import com.jumparoundcreations.mva_sugarcounter.api.useCases.GetDataFromApiUseCase
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckThresholdResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckUserInputResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GetEntryByCategoryResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GramCountMode
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.ScanResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.UserThresholdBreachReaction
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
import com.jumparoundcreations.mva_sugarcounter.ui.events.ScanUiEvents
import com.jumparoundcreations.mva_sugarcounter.util.EntrySavingConstants
import com.jumparoundcreations.mva_sugarcounter.util.extensions.hasInternetAccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class EntrySavingViewModel(
    private val context: Context,
    private val foodApiRepository: FoodApiRepository,
    private val scanBarcodeUseCase: ScanBarcodeUseCase,
    private val getEntryByCategoryUseCase: GetEntryByCategoryUseCase,
    private val getDataFromApiUseCase: GetDataFromApiUseCase,
    private val saveEntryInDatabaseUseCase: SaveEntryInDatabaseUseCase,
    private val saveProductInDatabaseUseCase: SaveProductInDatabaseUseCase,
    private val refreshProductMetadataUseCase: RefreshProductMetadataUseCase,
    private val checkUserInputUseCase: CheckUserInputUseCase,
    private val checkForDefaultSavingValuesUseCase: CheckForDefaultSavingValuesUseCase,
    private val displayAllProductsUseCase: DisplayAllProductsUseCase,
    private val checkDailyGramThresholdUseCase: CheckDailyGramThresholdUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    KoinComponent {
    val database by inject<AppDatabase>()

    private val _scanUiEvents = MutableSharedFlow<ScanUiEvents>()
    val scanUiEvents = _scanUiEvents.asSharedFlow()

    private val _entrySavingStates = MutableStateFlow(EntrySavingStates())
    val entrySavingStates = _entrySavingStates.asStateFlow()

    fun onAction(action: EntrySavingIntents) {
        when (action) {
            is EntrySavingIntents.OpenAndCloseDatePicker ->
                actionChangeDatePickerVisibility()

            is EntrySavingIntents.ChangeSelectedDate ->
                actionChangeSelectedDate(action.epochTime)

            is EntrySavingIntents.ScanBarcode ->
                actionScanBarcode()

            is EntrySavingIntents.ClearBarcodeData ->
                actionClearBarcodeData()

            is EntrySavingIntents.ChangeBarcodeInfoSheetShown ->
                actionChangeBarcodeInfoSheetShown()

            is EntrySavingIntents.EditOfCategoryField ->
                actionEditOfCategoryField(action.categoryInField, action.categoryDropdownExpanded)

            is EntrySavingIntents.ExpandOrCollapseCategoryDropdown ->
                actionExpandOrCollapseCategoryDropdown(action.categoryDropdownExpanded)

            is EntrySavingIntents.EditOfCategoryWithinDropdown ->
                actionEditOfCategoryWithinDropdown(
                    action.categoryInDropdown,
                    action.categoryDropdownExpanded,
                )

            is EntrySavingIntents.ChangeGramCountMode ->
                actionChangeGramCountMode(action.gramCountMode)

            is EntrySavingIntents.ChangeGramCountModeTabIndex ->
                actionChangeGramCountModeTabIndex(action.tabIndex)

            is EntrySavingIntents.ChangeEntryFieldGramPerHundred ->
                actionChangeEntryFieldGramPerHundred(action.entryFieldGramPerHundred)

            is EntrySavingIntents.ChangeEntryFieldGramPerPiece ->
                actionChangeEntryFieldGramPerPiece(action.entryFieldGramPerPiece)

            is EntrySavingIntents.ChangeEntryFieldQuantity ->
                actionChangeEntryFieldQuantity(action.entryFieldQuantity)

            is EntrySavingIntents.ChangeEntryFieldAmount ->
                actionChangeEntryFieldAmount(action.entryFieldAmount)

            is EntrySavingIntents.SaveData ->
                actionSaveData()

            is EntrySavingIntents.DismissNoCategoryDataEnteredAlert ->
                actionDismissNoCategoryDataEnteredAlert()

            is EntrySavingIntents.DismissProductNameConflictAlert ->
                actionDismissProductNameConflictAlert()

            is EntrySavingIntents.DismissNoSugarDataEnteredAlert ->
                actionDismissNoSugarDataEnteredAlert()

            is EntrySavingIntents.ClearInputFields ->
                actionClearInputFields()

            is EntrySavingIntents.UserThresholdReaction ->
                actionHandleUserThresholdBreachReaction(
                    action.userThresholdBreachReaction,
                )

            is EntrySavingIntents.ShowDataSourceBottomSheet ->
                actionChangeDataSourceBottomSheetVisibility(action.isShown)
        }
    }

    init {
        observeAllCategories()
    }

    private fun observeAllCategories() {
        viewModelScope.launch {
            displayAllProductsUseCase().collect { list ->
                val stringList = list.map { it.productName }
                _entrySavingStates.update { old ->
                    old.copy(categoryListInDropdown = stringList)
                }
            }
        }
    }

    private fun actionChangeDatePickerVisibility() {
        _entrySavingStates.update {
            it.copy(
                datePickerShown = it.datePickerShown.not(),
            )
        }
    }

    private fun actionChangeSelectedDate(epochSec: Long) {
        _entrySavingStates.update { current ->
            current.copy(
                dateOfEntryEpochSec = epochSec,
            )
        }
    }

    private fun actionScanBarcode() {
        viewModelScope.launch {
            when (val result = scanBarcodeUseCase()) {
                is ScanResult.FoundProductForBarcode -> {
                    foodApiRepository.clearState()
                    actionSetBarcodeState(result.barcode)
                    actionSetCategoryForBarcode(result.productName)
                    getEntryByCategory(result.productName)
                    println("FoundProductForBarcode")
                }

                is ScanResult.ScanResultNoEntryInDbForBarcode -> {
                    println("ScanResultNoEntryInDbForBarcode")
                    actionSetBarcodeState(result.barcode)

                    if (context.hasInternetAccess()) {
                        val apiResult =
                            getDataFromApiUseCase(
                                barcode = result.barcode,
                            )

                        if (entrySavingStates.value.barcodeNumber != result.barcode) return@launch
                        when (apiResult) {
                            is GetEntryByApiResult.ProductFound -> {
                                actionSetCategoryForBarcode(apiResult.category)
                                _entrySavingStates.update { current ->
                                    current.copy(
                                        entryFieldGramPerHundred =
                                            apiResult.gramPerHundred?.toString() ?: "",
                                        entryFieldGramPerPiece =
                                            apiResult.gramPerPiece?.toString() ?: "",
                                        entryFieldQuantity = "",
                                        entryFieldAmount = "",
                                        gramCountModeTabIndex =
                                            if (apiResult.entryType == GramCountMode.PerHundred) 0 else 1,
                                    )
                                }
                                _scanUiEvents.emit(value = ScanUiEvents.ScanResultNoEntryInDbForBarcode)
                            }

                            is GetEntryByApiResult.ProductNotFound -> {
                                actionBarcodeNotFound()
                                _scanUiEvents.emit(value = ScanUiEvents.ScanResultNoProductFoundViaApi)
                            }
                        }
                    } else {
                        actionBarcodeNotFound()
                        _scanUiEvents.emit(value = ScanUiEvents.ScanResultNoInternet)
                    }
                }

                is ScanResult.Failed -> {
                    _scanUiEvents.emit(value = ScanUiEvents.ScanResultFailed)
                }

                is ScanResult.UserCancelled -> {
                    println("User cancelled the scan")
                    // In this case nothing is emitted since no UI-reaction is needed
                }
            }
        }
    }

    private fun actionSetBarcodeState(barcodeNumber: String) {
        _entrySavingStates.update { current ->
            current.copy(
                barcodeNumber = barcodeNumber,
                showBarcodeNotFoundCard = false,
                barcodeInfoSheetShown = false,
            )
        }
    }

    private fun actionSetCategoryForBarcode(category: String) {
        _entrySavingStates.update { current ->
            current.copy(
                categoryInField = category,
            )
        }
    }

    private fun getEntryByCategory(category: String) {
        viewModelScope.launch {
            val result = getEntryByCategoryUseCase(category)
            // The following check prevents a potential race condition when clearing the barcode
            // card or changing the selected category while a database lookup is still running.
            if (entrySavingStates.value.categoryInField != category) return@launch
            when (result) {
                is GetEntryByCategoryResult.NoEntryFound -> {
                    _scanUiEvents.emit(value = ScanUiEvents.CategoryEditNoDataForChosenCategory)
                    _entrySavingStates.update { current ->
                        current.copy(
                            entryFieldGramPerHundred = "",
                            entryFieldGramPerPiece = "",
                            entryFieldQuantity = "",
                            entryFieldAmount = "",
                        )
                    }
                }

                is GetEntryByCategoryResult.EntryFound -> {
                    val entry = result.entry
                    _entrySavingStates.update { current ->
                        current.copy(
                            entryFieldGramPerHundred = entry.gramPerHundred?.toString() ?: "",
                            entryFieldGramPerPiece = entry.gramPerPiece?.toString() ?: "",
                            entryFieldQuantity = entry.quantity?.toString() ?: "",
                            entryFieldAmount = entry.amount?.toString() ?: "",
                            gramCountModeTabIndex =
                                if (entry.entryType == GramCountMode.PerHundred) 0 else 1,
                        )
                    }
                }
            }
        }
    }

    private fun actionBarcodeNotFound() {
        _entrySavingStates.update { current ->
            current.copy(
                showBarcodeNotFoundCard = true,
            )
        }
    }

    fun actionClearBarcodeData() {
        _entrySavingStates.update { current ->
            current.copy(
                barcodeNumber = "",
                showBarcodeNotFoundCard = false,
                barcodeInfoSheetShown = false,
            )
        }
    }

    fun actionChangeBarcodeInfoSheetShown() {
        _entrySavingStates.update { current ->
            current.copy(
                barcodeInfoSheetShown = _entrySavingStates.value.barcodeInfoSheetShown.not(),
            )
        }
    }

    private fun actionEditOfCategoryField(
        categoryInField: String,
        categoryDropdownExpanded: Boolean,
    ) {
        _entrySavingStates.update { current ->
            current.copy(
                categoryInField = categoryInField,
                categoryDropdownExpanded = categoryDropdownExpanded,
            )
        }
    }

    private fun actionExpandOrCollapseCategoryDropdown(categoryDropdownExpanded: Boolean) {
        _entrySavingStates.update { current ->
            current.copy(
                categoryDropdownExpanded = categoryDropdownExpanded,
            )
        }
    }

    private fun actionEditOfCategoryWithinDropdown(
        categoryInDropdown: String,
        categoryDropdownExpanded: Boolean,
    ) {
        _entrySavingStates.update { current ->
            current.copy(
                categoryInField = categoryInDropdown,
                categoryDropdownExpanded = categoryDropdownExpanded,
            )
        }
        getEntryByCategory(categoryInDropdown)
    }

    private fun actionChangeGramCountMode(gramCountMode: GramCountMode) {
        _entrySavingStates.update { current ->
            current.copy(
                gramCountMode = gramCountMode,
            )
        }
    }

    private fun actionChangeGramCountModeTabIndex(tabIndex: Int) {
        _entrySavingStates.update { current ->
            current.copy(
                gramCountModeTabIndex = tabIndex,
            )
        }
    }

    private fun actionChangeEntryFieldGramPerHundred(entryFieldGram: String) {
        _entrySavingStates.update { current ->
            current.copy(
                entryFieldGramPerHundred = entryFieldGram,
            )
        }
    }

    private fun actionChangeEntryFieldGramPerPiece(entryFieldGram: String) {
        _entrySavingStates.update { current ->
            current.copy(
                entryFieldGramPerPiece = entryFieldGram,
            )
        }
    }

    private fun actionChangeEntryFieldQuantity(entryFieldQuantity: String) {
        _entrySavingStates.update { current ->
            current.copy(
                entryFieldQuantity = entryFieldQuantity,
            )
        }
    }

    private fun actionChangeEntryFieldAmount(entryFieldAmount: String) {
        _entrySavingStates.update { current ->
            current.copy(
                entryFieldAmount = entryFieldAmount,
            )
        }
    }

    private fun actionSaveData() {
        val entrySavingStates = entrySavingStates.value
        // Return if there's already precedent saving process in motion
        if (entrySavingStates.savingProduct) return

        // Default to one piece for saving without changing the amount shown in the entrySavingStates.
        val entry =
            if (checkForDefaultSavingValuesUseCase(entrySavingStates)) {
                entrySavingStates.copy(entryFieldAmount = EntrySavingConstants.DEFAULT_PER_PIECE_VALUE)
            } else {
                entrySavingStates
            }
        val input = checkUserInputUseCase(entry)
        if (input == CheckUserInputResult.NoCategoryGiven) {
            _entrySavingStates.update { it.copy(savingProcessMissingCategoryData = true) }
            return
        }

        _entrySavingStates.update { it.copy(savingProduct = true) }

        val apiRetrievalState = foodApiRepository.apiRetrievalState.value
        viewModelScope.launch {
            try {
                when (saveProductInDatabaseUseCase(entry, apiRetrievalState)) {
                    SaveResult.NameConflict -> {
                        _entrySavingStates.update { it.copy(savingProcessProductNameConflict = true) }
                        return@launch
                    }
                    SaveResult.Skipped -> return@launch
                    SaveResult.Rescanned -> launch { refreshProductMetadataUseCase(entry.barcodeNumber.trim()) }
                    SaveResult.Saved -> Unit
                }

                actionClearInputFields()
                _entrySavingStates.update {
                    it.copy(
                        categoryDropdownExpanded = false,
                        savingProcessMissingSugarData = input == CheckUserInputResult.NoGramDataGivenButCategoryGiven,
                    )
                }
                if (input == CheckUserInputResult.InputDataComplete) {
                    val threshold =
                        withContext(ioDispatcher) {
                            saveEntryInDatabaseUseCase(entry)
                            checkDailyGramThresholdUseCase(entry)
                        }
                    if (threshold == CheckThresholdResult.DailyThresholdBreached) {
                        _entrySavingStates.update { it.copy(savingProcessDailyGramThreshold = threshold) }
                    }
                }
            } finally {
                _entrySavingStates.update { it.copy(savingProduct = false) }
            }
        }
    }

    private fun actionDismissNoCategoryDataEnteredAlert() {
        _entrySavingStates.update { current ->
            current.copy(
                savingProcessMissingCategoryData = false,
            )
        }
    }

    private fun actionDismissProductNameConflictAlert() {
        _entrySavingStates.update { it.copy(savingProcessProductNameConflict = false) }
    }

    private fun actionDismissNoSugarDataEnteredAlert() {
        _entrySavingStates.update { current ->
            current.copy(
                savingProcessMissingSugarData = false,
            )
        }
    }

    private fun actionClearInputFields() {
        foodApiRepository.clearState()
        _entrySavingStates.update { current ->
            current.copy(
                barcodeNumber = "",
                showBarcodeNotFoundCard = false,
                barcodeInfoSheetShown = false,
                categoryInField = "",
                entryFieldGramPerHundred = "",
                entryFieldGramPerPiece = "",
                entryFieldQuantity = "",
                entryFieldAmount = "",
                gramCountModeTabIndex = 0,
            )
        }
    }

    private fun actionHandleUserThresholdBreachReaction(userThresholdBreachReaction: UserThresholdBreachReaction) {
        when (userThresholdBreachReaction) {
            is UserThresholdBreachReaction.DeleteLastEnteredEntry -> {
                _entrySavingStates.update { current ->
                    current.copy(
                        savingProcessDailyGramThreshold = CheckThresholdResult.WithinDailyThresholdBoundaries,
                    )
                }
                viewModelScope.launch(ioDispatcher) {
                    database.appDao().deleteLastEntry()
                }
            }

            is UserThresholdBreachReaction.KeepLastEnteredEntry -> {
                _entrySavingStates.update { current ->
                    current.copy(
                        savingProcessDailyGramThreshold = CheckThresholdResult.WithinDailyThresholdBoundaries,
                    )
                }
            }
        }
    }

    private fun actionChangeDataSourceBottomSheetVisibility(isShown: Boolean) {
        _entrySavingStates.update { current ->
            current.copy(
                dataSourceBottomSheetShown = isShown,
            )
        }
    }
}
