package com.jumparoundcreations.mva_sugarcounter.ui.components.settingsUI.introductionUI

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.jumparoundcreations.mva_sugarcounter.R
import de.sldw.composeonboarding.OnboardingPage

class IntroductionPage1(
    private val fontColorOnBackground: Color,
) : OnboardingPage() {
    @Composable
    override fun Content(paddingValues: PaddingValues) {
        ScreenshotGuide(
            paddingValues = paddingValues,
            title = stringResource(R.string.settings_intoduction_counter_title),
            titleColor = fontColorOnBackground,
            screenshotId = R.drawable.introduction_counter_screen_en,
            screenshotDescription = stringResource(R.string.counterTitle),
            hints = counterHints,
        )
    }
}

class IntroductionPage2(
    private val fontColorOnBackground: Color,
) : OnboardingPage() {
    @Composable
    override fun Content(paddingValues: PaddingValues) {
        ScreenshotGuide(
            paddingValues = paddingValues,
            title = stringResource(R.string.settings_introduction_history_title),
            titleColor = fontColorOnBackground,
            screenshotId = R.drawable.introduction_history_cards_screen_en,
            screenshotDescription = stringResource(R.string.historyTitle),
            hints = historyHints,
        )
    }
}

class IntroductionPage3(
    private val fontColorOnBackground: Color,
) : OnboardingPage() {
    @Composable
    override fun Content(paddingValues: PaddingValues) {
        ScreenshotGuide(
            paddingValues = paddingValues,
            title = stringResource(R.string.settings_introduction_products_title),
            titleColor = fontColorOnBackground,
            screenshotId = R.drawable.introduction_products_screen_en,
            screenshotDescription = stringResource(R.string.productPlural),
            hints = productsHints,
        )
    }
}

class IntroductionPage4(
    private val fontColorOnBackground: Color,
) : OnboardingPage() {
    @Composable
    override fun Content(paddingValues: PaddingValues) {
        ScreenshotGuide(
            paddingValues = paddingValues,
            title = stringResource(R.string.settings_introduction_settings_title),
            titleColor = fontColorOnBackground,
            screenshotId = R.drawable.introduction_settings_screen_en,
            screenshotDescription = stringResource(R.string.settingsTitle),
            hints = settingsHints,
        )
    }
}