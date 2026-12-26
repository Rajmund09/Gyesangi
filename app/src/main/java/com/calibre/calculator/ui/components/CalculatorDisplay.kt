package com.calibre.calculator.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calibre.calculator.R
import com.calibre.calculator.domain.calculator.CalculatorError
import com.calibre.calculator.domain.calculator.DisplaySegment
import com.calibre.calculator.ui.theme.CalibreTheme

/**
 * Display surface that adapts cleanly between the inverted Retro 3D LCD bezel
 * and the borderless Classic Minimal readout. Uses instant font sizing on
 * keystrokes so numbers appear synchronously with each tap (zero lag).
 */
@Composable
fun CalculatorDisplay(
    displayText: String,
    displaySegments: List<DisplaySegment>,
    previousExpression: String,
    livePreview: String,
    isResultDisplayed: Boolean,
    error: CalculatorError?,
    resultRevision: Int,
    isCompactHeight: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = CalibreTheme.colors
    val calcFont = CalibreTheme.calcFont

    val errorText = when (error) {
        CalculatorError.DivisionByZero -> stringResource(R.string.error_division_by_zero)
        CalculatorError.InvalidExpression -> stringResource(R.string.error_invalid_expression)
        CalculatorError.Overflow -> stringResource(R.string.error_overflow)
        null -> null
    }

    val primaryText = errorText ?: displayText
    val scrollState = rememberScrollState()

    // Instant end-pinning with reverseScrolling = true keeps the latest digit locked to the right
    LaunchedEffect(displayText, isResultDisplayed) {
        if (scrollState.value != 0) scrollState.scrollTo(0)
    }

    // Direct (non-animated) font size while typing eliminates frame-lag behind clicks
    val displayFontSizeSp = computeTargetFontSize(
        length = primaryText.length,
        isError = errorText != null,
        isCompactHeight = isCompactHeight
    )

    val annotatedExpression = buildAnnotatedString {
        if (errorText != null) {
            append(errorText)
        } else {
            displaySegments.forEach { segment ->
                if (segment.isOperator) {
                    withStyle(SpanStyle(color = colors.lcdOperator)) {
                        append(segment.text)
                    }
                } else {
                    append(segment.text)
                }
            }
        }
    }

    val fadeWidthDp = 28.dp
    val showLeftFade = scrollState.maxValue > 0 && scrollState.value < scrollState.maxValue
    val lcdShape = RoundedCornerShape(if (colors.isRetro3D) 18.dp else 0.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (colors.isRetro3D) {
                    Modifier
                        .clip(lcdShape)
                        .background(colors.lcdBackground)
                        .border(width = 2.dp, color = colors.lcdBorder, shape = lcdShape)
                        .padding(horizontal = 18.dp, vertical = if (isCompactHeight) 10.dp else 18.dp)
                } else {
                    Modifier.padding(horizontal = 6.dp, vertical = if (isCompactHeight) 6.dp else 12.dp)
                }
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 20.dp else 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = previousExpression,
                    style = TextStyle(
                        fontFamily = calcFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = if (isCompactHeight) 13.sp else 15.sp,
                        letterSpacing = 0.4.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.lcdTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        if (showLeftFade) {
                            val fadeWidthPx = fadeWidthDp.toPx()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(colors.lcdBackground, Color.Transparent),
                                    startX = 0f,
                                    endX = fadeWidthPx
                                ),
                                topLeft = Offset.Zero,
                                size = Size(fadeWidthPx, size.height)
                            )
                        }
                    },
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState, reverseScrolling = true),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (isResultDisplayed || errorText != null) {
                        AnimatedContent(
                            targetState = "$resultRevision-$primaryText",
                            transitionSpec = {
                                (fadeIn(tween(120)) + slideInVertically(tween(150)) { it / 4 })
                                    .togetherWith(fadeOut(tween(60)) + slideOutVertically(tween(60)) { -it / 5 })
                            },
                            contentAlignment = Alignment.CenterEnd,
                            label = "resultTransition"
                        ) { _ ->
                            Text(
                                text = annotatedExpression,
                                style = TextStyle(
                                    fontFamily = calcFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = displayFontSizeSp.sp,
                                    lineHeight = (displayFontSizeSp * 1.14f).sp,
                                    letterSpacing = if (errorText != null) 0.sp else 0.4.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (errorText != null) colors.lcdError else colors.lcdTextPrimary,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.End
                            )
                        }
                    } else {
                        // Zero-latency synchronous rendering on every key tap
                        Text(
                            text = annotatedExpression,
                            style = TextStyle(
                                fontFamily = calcFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = displayFontSizeSp.sp,
                                lineHeight = (displayFontSizeSp * 1.14f).sp,
                                letterSpacing = 0.4.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.lcdTextPrimary,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactHeight) 20.dp else 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (livePreview.isNotEmpty()) {
                    Text(
                        text = livePreview,
                        style = TextStyle(
                            fontFamily = calcFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = if (isCompactHeight) 14.sp else 17.sp,
                            letterSpacing = 0.4.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.lcdTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

private fun computeTargetFontSize(
    length: Int,
    isError: Boolean,
    isCompactHeight: Boolean
): Float {
    if (isError) return if (isCompactHeight) 20f else 23f
    val base = if (isCompactHeight) 36f else 48f
    val min = if (isCompactHeight) 20f else 24f
    if (length <= 7) return base
    val extraChars = (length - 7).coerceAtMost(14)
    val factor = 1f - (extraChars * 0.042f)
    return (base * factor).coerceAtLeast(min)
}
