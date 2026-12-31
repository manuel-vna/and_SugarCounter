package com.jumparoundcreations.mva_sugarcounter.ui.components.settingsUI.introductionUI

import com.jumparoundcreations.mva_sugarcounter.R

internal data class ScreenshotHint(
    val x: Float,
    val y: Float,
    val description: Int,
)

// Marker centers as fractions of the uncropped English screenshot.
internal val counterHints =
    listOf(
        ScreenshotHint(0.105f, 0.082f, R.string.counter_hint_date),
        ScreenshotHint(0.573f, 0.082f, R.string.counter_hint_barcode),
        ScreenshotHint(0.091f, 0.187f, R.string.counter_hint_product),
        ScreenshotHint(0.500f, 0.270f, R.string.counter_hint_method),
        ScreenshotHint(0.261f, 0.374f, R.string.counter_hint_sugar),
        ScreenshotHint(0.739f, 0.374f, R.string.counter_hint_amount),
        ScreenshotHint(0.257f, 0.458f, R.string.counter_hint_save),
        ScreenshotHint(0.100f, 0.535f, R.string.counter_hint_entries),
    )

internal val historyHints =
    listOf(
        ScreenshotHint(0.116f, 0.074f, R.string.history_hint_cards),
        ScreenshotHint(0.562f, 0.074f, R.string.history_hint_calendar),
        ScreenshotHint(0.278f, 0.245f, R.string.history_hint_amount),
        ScreenshotHint(0.746f, 0.245f, R.string.history_hint_details),
        ScreenshotHint(0.687f, 0.305f, R.string.history_hint_total),
        ScreenshotHint(0.169f, 0.468f, R.string.history_hint_within_limit),
        ScreenshotHint(0.169f, 0.679f, R.string.history_hint_over_limit),
        ScreenshotHint(0.133f, 0.798f, R.string.history_hint_search),
    )

internal val productsHints =
    listOf(
        ScreenshotHint(0.187f, 0.078f, R.string.products_hint_letters),
        ScreenshotHint(0.714f, 0.078f, R.string.products_hint_count),
        ScreenshotHint(0.906f, 0.110f, R.string.products_hint_delete),
        ScreenshotHint(0.352f, 0.161f, R.string.products_hint_open),
        ScreenshotHint(0.403f, 0.587f, R.string.products_hint_close),
        ScreenshotHint(0.392f, 0.683f, R.string.products_hint_sugar),
        ScreenshotHint(0.392f, 0.723f, R.string.products_hint_barcode),
        ScreenshotHint(0.392f, 0.763f, R.string.products_hint_brand),
    )

internal val settingsHints =
    listOf(
        ScreenshotHint(0.817f, 0.123f, R.string.settings_hint_limit),
        ScreenshotHint(0.380f, 0.208f, R.string.settings_hint_save),
        ScreenshotHint(0.788f, 0.318f, R.string.export_entries_description),
        ScreenshotHint(0.788f, 0.372f, R.string.settings_hint_deletion),
        ScreenshotHint(0.788f, 0.425f, R.string.settings_hint_colors),
        ScreenshotHint(0.788f, 0.562f, R.string.settings_hint_faq),
        ScreenshotHint(0.788f, 0.615f, R.string.settings_hint_introduction),
        ScreenshotHint(0.203f, 0.693f, R.string.settings_hint_about),
    )