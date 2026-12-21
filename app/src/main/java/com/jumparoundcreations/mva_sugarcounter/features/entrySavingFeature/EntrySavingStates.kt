package com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature

import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.CheckThresholdResult
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.data.GramCountMode
import com.jumparoundcreations.mva_sugarcounter.util.NumberConstants

data class EntrySavingStates(
    val datePickerShown: Boolean = false,
    val dateOfEntryEpochSec: Long = System.currentTimeMillis() / 1000,
    val barcodeNumber: String = "",
    val showBarcodeNotFoundCard: Boolean = false,
    val barcodeInfoSheetShown: Boolean = false,
    val categoryInField: String = "",
    val categoryInDropdown: String = "",
    val categoryListInDropdown: List<String> = listOf(),
    val categoryDropdownExpanded: Boolean = false,
    val gramCountMode: GramCountMode = GramCountMode.PerHundred,
    val gramCountModeTabIndex: Int = 0,
    val entryFieldGramPerHundred: String = "",
    val entryFieldGramPerPiece: String = "",
    val entryFieldQuantity: String = "",
    val entryFieldAmount: String = "",
    val savingProduct: Boolean = false,
    val savingProcessMissingCategoryData: Boolean = false,
    val savingProcessProductNameConflict: Boolean = false,
    val savingProcessMissingSugarData: Boolean = false,
    val savingProcessDailyGramThreshold: CheckThresholdResult =
        CheckThresholdResult.WithinDailyThresholdBoundaries,
    val dataSourceBottomSheetShown: Boolean = false,
) {
    val isProductNameTooLong: Boolean
        get() = categoryInField.length > NumberConstants.CATEGORY_MAX_INPUT_CHARACTERS

    val entrySavingButtonDisabled: Boolean
        get() = savingProduct || isProductNameTooLong
}

