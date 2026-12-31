package com.jumparoundcreations.mva_sugarcounter.ui.components.settingsUI.introductionUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ScreenshotGuide(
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