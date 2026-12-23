package com.jumparoundcreations.mva_sugarcounter.ui.components.settingsUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jumparoundcreations.mva_sugarcounter.R
import com.jumparoundcreations.mva_sugarcounter.data.AppLanguage
import de.sldw.composeonboarding.OnboardingPage

class OnboardingPage1(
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

class OnboardingPage2(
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

@Composable
private fun ScreenshotGuide(
    paddingValues: PaddingValues,
    title: String,
    titleColor: Color,
    screenshotId: Int,
    screenshotDescription: String,
    hints: List<ScreenshotHint>,
) {
    Column(
        modifier =
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(
                        MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(8.dp),
                    ).border(
                        BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.secondary,
                        ),
                        shape = RoundedCornerShape(8.dp),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                color = titleColor,
            )
        }
        AnnotatedScreenshot(screenshotId, screenshotDescription, hints)
        hints.forEachIndexed { index, hint ->
            Row(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(12.dp),
            ) {
                ScreenshotMarker(index + 1, 24.dp)
                Text(
                    text = stringResource(hint.description),
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
    }
}

private data class ScreenshotHint(
    val x: Float,
    val y: Float,
    val description: Int,
)

// Marker centers as fractions of the uncropped English screenshot.
private val counterHints =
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

private val historyHints =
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

@Composable
private fun AnnotatedScreenshot(
    screenshotId: Int,
    screenshotDescription: String,
    hints: List<ScreenshotHint>,
) {
    val screenshot = painterResource(screenshotId)
    BoxWithConstraints(
        modifier =
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(12.dp)
                .aspectRatio(screenshot.intrinsicSize.width / screenshot.intrinsicSize.height)
                .clip(RoundedCornerShape(8.dp)),
    ) {
        Image(
            painter = screenshot,
            contentDescription = screenshotDescription,
            modifier = Modifier.matchParentSize(),
        )
        val diameter = maxWidth * 0.08f
        hints.forEachIndexed { index, hint ->
            ScreenshotMarker(
                number = index + 1,
                diameter = diameter,
                modifier =
                    Modifier.absoluteOffset(
                        x = maxWidth * hint.x - diameter / 2,
                        y = maxHeight * hint.y - diameter / 2,
                    ),
            )
        }
    }
}

@Composable
private fun ScreenshotMarker(
    number: Int,
    diameter: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(diameter)
                .background(Color(0xFF493596), CircleShape)
                .border(1.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val labelSize = with(LocalDensity.current) { (diameter * 0.55f).toSp() }
        Text(
            text = number.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = labelSize,
            lineHeight = labelSize,
        )
    }
}

class OnboardingPage3(
    private val appLanguage: AppLanguage,
    private val fontColorOnBackground: Color,
) : OnboardingPage() {
    @Composable
    override fun Content(paddingValues: PaddingValues) {
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(
                            MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(8.dp),
                        ).border(
                            BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.secondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.settings_introduction_category_title),
                    fontSize = 20.sp,
                    color = fontColorOnBackground,
                )
            }
            Spacer(modifier = Modifier.padding(vertical = 12.dp))
            Box(
                modifier =
                    Modifier
                        .padding(8.dp)
                        .border(
                            BorderStroke(
                                1.5.dp,
                                MaterialTheme.colorScheme.secondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ).clip(RoundedCornerShape(8.dp)),
            ) {
                Image(
                    painter =
                        when (appLanguage) {
                            AppLanguage.GERMAN -> {
                                painterResource(id = R.drawable.introduction_category_top_de)
                            }

                            AppLanguage.SPANISH -> {
                                painterResource(id = R.drawable.introduction_category_top_en)
                            }

                            else -> {
                                painterResource(id = R.drawable.introduction_category_top_en)
                            }
                        },
                    contentDescription = stringResource(R.string.categoryPlural),
                )
            }
            Text(
                modifier = Modifier.padding(12.dp),
                textAlign = TextAlign.Justify,
                text = stringResource(R.string.settings_introduction_category_top),
            )
            Spacer(modifier = Modifier.padding(vertical = 12.dp))
            Box(
                modifier =
                    Modifier
                        .padding(8.dp)
                        .border(
                            BorderStroke(
                                1.5.dp,
                                MaterialTheme.colorScheme.secondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ).clip(RoundedCornerShape(8.dp)),
            ) {
                Image(
                    painter =
                        when (appLanguage) {
                            AppLanguage.GERMAN -> {
                                painterResource(id = R.drawable.introduction_category_bottom_de)
                            }

                            AppLanguage.SPANISH -> {
                                painterResource(id = R.drawable.introduction_category_bottom_en)
                            }

                            else -> {
                                painterResource(id = R.drawable.introduction_category_bottom_en)
                            }
                        },
                    contentDescription = stringResource(R.string.categoryPlural),
                )
            }
            Text(
                modifier = Modifier.padding(12.dp),
                textAlign = TextAlign.Justify,
                text = stringResource(R.string.settings_introduction_category_bottom),
            )
        }
    }
}

class OnboardingPage4(
    private val appLanguage: AppLanguage,
    private val fontColorOnBackground: Color,
) : OnboardingPage() {
    @Composable
    override fun Content(paddingValues: PaddingValues) {
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(
                            MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(8.dp),
                        ).border(
                            BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.secondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.settings_introduction_settings_title),
                    fontSize = 20.sp,
                    color = fontColorOnBackground,
                )
            }
            Spacer(modifier = Modifier.padding(vertical = 12.dp))
            Box(
                modifier =
                    Modifier
                        .padding(8.dp)
                        .border(
                            BorderStroke(
                                1.5.dp,
                                MaterialTheme.colorScheme.secondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ).clip(RoundedCornerShape(8.dp)),
            ) {
                Image(
                    painter =
                        when (appLanguage) {
                            AppLanguage.GERMAN -> {
                                painterResource(id = R.drawable.introduction_settings_top_de)
                            }

                            AppLanguage.SPANISH -> {
                                painterResource(id = R.drawable.introduction_settings_top_en)
                            }

                            else -> {
                                painterResource(id = R.drawable.introduction_settings_top_en)
                            }
                        },
                    contentDescription = stringResource(R.string.settingsTitle),
                )
            }
            Text(
                modifier = Modifier.padding(12.dp),
                textAlign = TextAlign.Justify,
                text = stringResource(R.string.settings_introduction_settings_top),
            )
            Spacer(modifier = Modifier.padding(vertical = 12.dp))
        }
    }
}
