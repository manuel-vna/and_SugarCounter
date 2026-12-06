package com.jumparoundcreations.mva_sugarcounter.di

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.jumparoundcreations.mva_sugarcounter.R
import com.jumparoundcreations.mva_sugarcounter.api.useCases.GetDataFromApiUseCase
import com.jumparoundcreations.mva_sugarcounter.api.useCases.GetEntryFromApiUseCase
import com.jumparoundcreations.mva_sugarcounter.database.AppDatabase
import com.jumparoundcreations.mva_sugarcounter.features.entryCalendarFeature.EntryCalendarViewModel
import com.jumparoundcreations.mva_sugarcounter.features.entryCalendarFeature.GetGramSummaryPerDateUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entryGraphDisplayingFeature.EntryGraphDisplayingViewModel
import com.jumparoundcreations.mva_sugarcounter.features.entryListDisplayingFeature.EntryListDisplayingViewModel
import com.jumparoundcreations.mva_sugarcounter.features.entryListDisplayingFeature.useCases.DeleteEntryUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entryListDisplayingFeature.useCases.EditDatabaseEntryUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entryListDisplayingFeature.useCases.FilterEntriesBySearchFieldUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entryListDisplayingFeature.useCases.ReuseEntryForTodayUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.EntrySavingViewModel
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckDailyGramThresholdUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckForDefaultSavingValuesUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.CheckUserInputUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.DisplayAllCategoriesUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.GetEntryByCategoryUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.SaveCategoryInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.SaveEntryInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.entrySavingFeature.useCases.ScanBarcodeUseCase
import com.jumparoundcreations.mva_sugarcounter.features.productListDisplayingFeature.ProductVM
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.ProductSavingViewModel
import com.jumparoundcreations.mva_sugarcounter.features.productSavingFeature.SaveProductInDatabaseUseCase
import com.jumparoundcreations.mva_sugarcounter.features.settingsFeature.SettingsVM
import com.jumparoundcreations.mva_sugarcounter.features.settingsFeature.useCases.ExportEntriesUseCase
import com.jumparoundcreations.mva_sugarcounter.features.useCases.GetEntryGroupPerDayUseCase
import com.jumparoundcreations.mva_sugarcounter.viewModels.HistoryVM
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val appModule =
    module {
        single<AppDatabase> { AppDatabase.getInstance(androidApplication()) }
        viewModel {
            EntrySavingViewModel(
                context = androidApplication(),
                scanBarcodeUseCase = get(),
                getEntryByCategoryUseCase = get(),
                saveEntryInDatabaseUseCase = get(),
                saveCategoryInDatabaseUseCase = get(),
                checkUserInputUseCase = get(),
                checkForDefaultSavingValuesUseCase = get(),
                displayAllCategoriesUseCase = get(),
                checkDailyGramThresholdUseCase = get(),
                getEntryFromApiUseCase = get(),
            )
        }
        viewModel {
            EntryListDisplayingViewModel(
                getEntryGroupPerDayUseCase = get(),
                deleteEntryUseCase = get(),
                editDatabaseEntryUseCase = get(),
                reuseEntryForTodayUseCase = get(),
                filterEntriesBySearchFieldUseCase = get(),
            )
        }
        viewModel {
            EntryGraphDisplayingViewModel(
                getEntryGroupPerDayUseCase = get(),
            )
        }
        viewModel {
            EntryCalendarViewModel(get()
            )
        }
        viewModel {
            SettingsVM(
                exportEntriesUseCase = get(),
            )
        }
        viewModel { HistoryVM(get()) }
        viewModel { ProductSavingViewModel(get(), get()) }
        viewModel { ProductVM() }
        single { provideSharedPrefsMain(androidApplication()) }
        single(named("barcodeScanner")) { provideBarcodeScanner(androidApplication()) }
        single(named("termsAndConditions")) { provideHtmlContent(get(), R.raw.terms_and_conditions) }
        single(named("privacyPolicy")) { provideHtmlContent(get(), R.raw.privacy_policy) }
        single(named("imprint")) { provideHtmlContent(get(), R.raw.imprint) }
        single { ScanBarcodeUseCase() }
        single { GetEntryByCategoryUseCase(get()) }
        single { GetEntryFromApiUseCase(get()) }
        single { GetDataFromApiUseCase(get()) }
        single { SaveEntryInDatabaseUseCase(get()) }
        single { SaveCategoryInDatabaseUseCase(get()) }
        single { SaveProductInDatabaseUseCase(get()) }
        single { CheckUserInputUseCase() }
        single { CheckForDefaultSavingValuesUseCase() }
        single { DisplayAllCategoriesUseCase(get()) }
        single { CheckDailyGramThresholdUseCase(get()) }
        single { GetEntryGroupPerDayUseCase(get()) }
        single { DeleteEntryUseCase(get()) }
        single { EditDatabaseEntryUseCase(get()) }
        single { ReuseEntryForTodayUseCase(get()) }
        single { FilterEntriesBySearchFieldUseCase() }
        single { ExportEntriesUseCase() }
        single { GetGramSummaryPerDateUseCase( get() ) }
    }

fun provideSharedPrefsMain(application: Application): SharedPreferences =
    application.getSharedPreferences("SHARED_PREFS_MAIN", Context.MODE_PRIVATE)

fun provideBarcodeScanner(application: Application): GmsBarcodeScanner {
    val options =
        GmsBarcodeScannerOptions
            .Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
            ).enableAutoZoom()
            .build()
    val scanner = GmsBarcodeScanning.getClient(application, options)
    return scanner
}

private fun provideHtmlContent(
    context: Context,
    resourceId: Int,
): String =
    context.resources
        .openRawResource(resourceId)
        .bufferedReader()
        .use { it.readText() }
