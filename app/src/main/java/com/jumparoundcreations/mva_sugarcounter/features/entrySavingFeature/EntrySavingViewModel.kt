package com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckThresholdResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckUserInputResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GetEntryByApiResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GetEntryByCategoryResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GramCountMode
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.ScanResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.UserThresholdBreachReaction
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckDailyGramThresholdUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckForDefaultSavingValuesUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckUserInputUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.DisplayAllCategoriesUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.GetEntryByCategoryUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.GetEntryFromApiUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.SaveCategoryInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.SaveEntryInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.ScanBarcodeUseCase
import com.jumparoundcreations.mva_sugarcounter.ui.events.ScanUiEvents
import com.jumparoundcreations.mva_sugarcounter.util.EntrySavingConstants
import com.jumparoundcreations.mva_sugarcounter.util.extensions.hasInternetAccess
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
    private val scanBarcodeUseCase: ScanBarcodeUseCase,
    private val getEntryByCategoryUseCase: GetEntryByCategoryUseCase,
    private val getEntryFromApiUseCase: GetEntryFromApiUseCase,
    private val saveEntryInDatabaseUseCase: SaveEntryInDatabaseUseCase,
    private val saveCategoryInDatabaseUseCase: SaveCategoryInDatabaseUseCase,
    private val checkUserInputUseCase: CheckUserInputUseCase,
    private val checkForDefaultSavingValuesUseCase: CheckForDefaultSavingValuesUseCase,
    private val displayAllCategoriesUseCase: DisplayAllCategoriesUseCase,
    private val checkDailyGramThresholdUseCase: CheckDailyGramThresholdUseCase,
) : ViewModel(),
    KoinComponent {
    val database by inject<AppDatabase>()

    private val _scanUiEvents = MutableSharedFlow<ScanUiEvents>()
    val scanUiEvents = _scanUiEvents.asSharedFlow()

    private val _entrySavingStates = MutableStateFlow(EntrySavingStates() )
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

            is EntrySavingIntents.SaveSugarEntry ->
                actionSaveEntry()

            is EntrySavingIntents.DismissNoCategoryDataEnteredAlert ->
                actionDismissNoCategoryDataEnteredAlert()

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
            displayAllCategoriesUseCase().collect { list ->
                val stringList = list.map { it.category }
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
                is ScanResult.FoundCategoryForBarcode -> {
                    actionSetBarcodeState(result.barcode)
                    actionSetCategoryForBarcode(result.category)
                    getEntryByCategory(result.category)
                    println("FoundCategoryForBarcode")
                }

                is ScanResult.ScanResultNoEntryInDbForBarcode -> {
                    println("ScanResultNoEntryInDbForBarcode")
                    actionSetBarcodeState(result.barcode)

                    if (context.hasInternetAccess()) {
                        val apiResult = getEntryFromApiUseCase(
                            barcode = result.barcode
                        )

                        when (apiResult) {
                            is GetEntryByApiResult.ProductFound -> {
                                actionSetBarcodeState(result.barcode)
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
                                _scanUiEvents.emit(value = ScanUiEvents.ScanResultNoProductFoundViaApi)
                                actionBarcodeNotFound()
                            }
                        }
                    } else {
                        _scanUiEvents.emit(value = ScanUiEvents.ScanResultNoInternet)
                        actionBarcodeNotFound()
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
            when (val result = getEntryByCategoryUseCase(category)) {
                is GetEntryByCategoryResult.NoEntryFound -> {
                    _scanUiEvents.emit(value = ScanUiEvents.CategoryEditNoDataForChosenCategory)
                    _entrySavingStates.update { current ->
                        current.copy(
                            entryFieldGramPerHundred = "",
                            entryFieldGramPerPiece = "",
                            entryFieldQuantity = "",
                            entryFieldAmount = ""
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
                barcodeNotPresentInDb = current.barcodeNotPresentInDb.not(),
            )
        }
    }

    fun actionClearBarcodeData() {
        _entrySavingStates.update { current ->
            current.copy(
                barcodeNumber = "",
                barcodeNotPresentInDb = false,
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

    private fun actionSaveEntry() {
        if (checkForDefaultSavingValuesUseCase(entrySavingStates.value)) {
            _entrySavingStates.update { current ->
                current.copy(
                    entryFieldAmount = EntrySavingConstants.DEFAULT_PER_PIECE_VALUE,
                )
            }
        }

        val checkUserInputResult = checkUserInputUseCase(entrySavingStates.value)

        when (checkUserInputResult) {
            CheckUserInputResult.NoCategoryGiven -> {
                _entrySavingStates.update { current ->
                    current.copy(
                        savingProcessMissingCategoryData = true,
                    )
                }
            }

            CheckUserInputResult.NoGramDataGivenButCategoryGiven -> {
                viewModelScope.launch {
                    val currentState = entrySavingStates.value
                    withContext(Dispatchers.IO) {
                        saveCategoryInDatabaseUseCase(state = currentState)
                    }
                }
                actionSetBarcodeState(barcodeNumber = "")
                _entrySavingStates.update { current ->
                    current.copy(
                        savingProcessMissingSugarData = true,
                    )
                }
            }

            CheckUserInputResult.InputDataComplete -> {
                viewModelScope.launch {
                    // Reading the state on the main thread
                    val currentState = entrySavingStates.value
                    // Switching to IO AFTER capturing the correct state
                    // Otherwise timing issues concerning state updates might appear
                    withContext(Dispatchers.IO) {
                        saveEntryInDatabaseUseCase(currentState)
                        saveCategoryInDatabaseUseCase(currentState)
                        val result = checkDailyGramThresholdUseCase(currentState)
                        if (result is CheckThresholdResult.DailyThresholdBreached) {
                            _entrySavingStates.update { current ->
                                current.copy(
                                    savingProcessDailyGramThreshold =
                                        CheckThresholdResult.DailyThresholdBreached,
                                )
                            }
                        }
                    }
                }
                _entrySavingStates.update { current ->
                    current.copy(
                        barcodeNotPresentInDb = false,
                        categoryDropdownExpanded = false,
                    )
                }
                actionSetBarcodeState(barcodeNumber = "")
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

    private fun actionDismissNoSugarDataEnteredAlert() {
        _entrySavingStates.update { current ->
            current.copy(
                savingProcessMissingSugarData = false,
            )
        }
    }

    private fun actionClearInputFields() {
        _entrySavingStates.update { current ->
            current.copy(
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
                viewModelScope.launch(Dispatchers.IO) {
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
