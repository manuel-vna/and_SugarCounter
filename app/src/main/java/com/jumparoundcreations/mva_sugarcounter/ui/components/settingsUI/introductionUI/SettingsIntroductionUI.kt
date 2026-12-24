package com.jumparoundcreations.mva_sugarcounter.ui.components.settingsUI.introductionUI

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.jumparoundcreations.mva_sugarcounter.R
import com.jumparoundcreations.mva_sugarcounter.ui.components.SharedTopAppBar
import com.jumparoundcreations.mva_sugarcounter.ui.components.entryListUI.EmptyDataInfo
import de.sldw.composeonboarding.ComposeOnboarding
import de.sldw.composeonboarding.indicator.TextIndicator

@Composable
fun IntroductionUI(navController: NavController) {
    var fontColorOnBackground: Color = Color.White
    val darkTheme: Boolean = isSystemInDarkTheme()
    if (darkTheme) {
        fontColorOnBackground = Color.Black
    }

    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column {
        SharedTopAppBar(
            appBarTitle = stringResource(R.string.settings_introduction_title),
            onBackClickAction = {
                navController.popBackStack()
            },
        )

        if (isLandscape) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmptyDataInfo(stringResource(id = R.string.landscape_mode_no_graph_description))
            }
        } else {
            ComposeOnboarding(
                modifier = Modifier.consumeWindowInsets(WindowInsets.systemBars),
                pages =
                    listOf(
                        IntroductionPage1(fontColorOnBackground),
                        IntroductionPage2(fontColorOnBackground),
                        IntroductionPage3(fontColorOnBackground),
                        IntroductionPage4(fontColorOnBackground),
                    ),
                indicatorType = TextIndicator(),
                onFinishPressed = { navController.popBackStack() },
            )
        }
    }
}
