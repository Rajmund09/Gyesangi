package com.calibre.calculator.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calibre.calculator.data.preferences.ButtonSoundStyle
import com.calibre.calculator.ui.theme.CalibreTheme

data class FeedbackSettings(
    val soundsEnabled: Boolean = false,
    val soundStyle: ButtonSoundStyle = ButtonSoundStyle.APPLE,
    val hapticsEnabled: Boolean = true
)

val LocalFeedbackSettings = staticCompositionLocalOf { FeedbackSettings() }

enum class CalculatorKeyStyle {
    NUMBER,
    UTILITY,
    MEMORY,
    SCIENTIFIC,
    OPERATOR,
    EQUALS
}

/**
 * Dual-mode keycap supporting both tactile 3D Retro hardware keys (with
 * vertical press into a shadow lip) and flat Classic Minimal editorial keys.
 */
@Composable
fun CalculatorButton(
    label: String,
    keyStyle: CalculatorKeyStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    enabled: Boolean = true,
    contentDescriptionText: String? = null,
    cornerRadius: Dp = 999.dp,
    fontSize: TextUnit? = null
) {
    val colors = CalibreTheme.colors
    val calcFont = CalibreTheme.calcFont
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val feedback = LocalFeedbackSettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isRaisedKey = colors.isRetro3D && (
        keyStyle == CalculatorKeyStyle.NUMBER ||
            keyStyle == CalculatorKeyStyle.UTILITY ||
            keyStyle == CalculatorKeyStyle.OPERATOR ||
            keyStyle == CalculatorKeyStyle.EQUALS
        )

    val maxLip = if (isRaisedKey) 4.dp else 0.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) maxLip else 0.dp,
        animationSpec = tween(durationMillis = if (isPressed) 25 else 85),
        label = "keyPressOffset"
    )
    val classicScale by animateFloatAsState(
        targetValue = if (!colors.isRetro3D && isPressed && enabled) 0.94f else 1f,
        animationSpec = tween(durationMillis = if (isPressed) 30 else 100),
        label = "classicScale"
    )

    val topColor = when (keyStyle) {
        CalculatorKeyStyle.NUMBER -> if (isPressed) colors.numberKeyPressed else colors.numberKey
        CalculatorKeyStyle.UTILITY -> if (isPressed) colors.utilityKeyPressed else colors.utilityKey
        CalculatorKeyStyle.MEMORY -> if (isPressed) colors.hairline else colors.surface
        CalculatorKeyStyle.SCIENTIFIC -> when {
            isActive -> colors.accent.copy(alpha = 0.22f)
            isPressed -> colors.hairline
            else -> colors.surface
        }
        CalculatorKeyStyle.OPERATOR -> when {
            isActive -> colors.operatorActiveBg
            isPressed -> colors.operatorKeyPressed
            else -> colors.operatorKey
        }
        CalculatorKeyStyle.EQUALS -> if (isPressed) colors.equalsKeyPressed else colors.equalsKey
    }

    val lipColor = when (keyStyle) {
        CalculatorKeyStyle.NUMBER -> colors.numberKeyLip
        CalculatorKeyStyle.UTILITY -> colors.utilityKeyLip
        CalculatorKeyStyle.OPERATOR -> if (isActive) colors.lcdBorder else colors.operatorKeyLip
        CalculatorKeyStyle.EQUALS -> colors.equalsKeyLip
        else -> Color.Transparent
    }

    val highlightColor = when (keyStyle) {
        CalculatorKeyStyle.NUMBER -> colors.numberKeyHighlight
        CalculatorKeyStyle.UTILITY -> colors.utilityKeyHighlight
        CalculatorKeyStyle.OPERATOR -> if (isActive) Color.White.copy(alpha = 0.22f) else colors.operatorKeyHighlight
        CalculatorKeyStyle.EQUALS -> colors.equalsKeyHighlight
        else -> Color.Transparent
    }

    val contentColor = when (keyStyle) {
        CalculatorKeyStyle.NUMBER -> colors.numberKeyText
        CalculatorKeyStyle.UTILITY -> colors.utilityContent
        CalculatorKeyStyle.MEMORY -> if (isActive) colors.accent else colors.textSecondary
        CalculatorKeyStyle.SCIENTIFIC -> if (isActive) colors.accent else colors.textPrimary
        CalculatorKeyStyle.OPERATOR -> if (isActive) colors.operatorActiveContent else colors.operatorContent
        CalculatorKeyStyle.EQUALS -> colors.equalsContent
    }

    val animatedTop by animateColorAsState(
        targetValue = topColor.copy(alpha = if (enabled) 1f else 0.45f),
        animationSpec = tween(durationMillis = if (isPressed) 25 else 110),
        label = "keyTopColor"
    )
    val animatedContent by animateColorAsState(
        targetValue = contentColor.copy(alpha = if (enabled) 1f else 0.45f),
        animationSpec = tween(durationMillis = 80),
        label = "keyContentColor"
    )

    val effectiveCorner = if (colors.isRetro3D) cornerRadius else 16.dp
    val shape = RoundedCornerShape(effectiveCorner)
    val resolvedFontSize = fontSize ?: when (keyStyle) {
        CalculatorKeyStyle.NUMBER -> 22.sp
        CalculatorKeyStyle.UTILITY -> 16.sp
        CalculatorKeyStyle.MEMORY -> 13.sp
        CalculatorKeyStyle.SCIENTIFIC -> 13.sp
        CalculatorKeyStyle.OPERATOR -> 24.sp
        CalculatorKeyStyle.EQUALS -> 24.sp
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = classicScale
                scaleY = classicScale
            }
            .semantics {
                if (contentDescriptionText != null) contentDescription = contentDescriptionText
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                if (feedback.soundsEnabled) {
                    ButtonSoundPlayer.play(view, feedback.soundStyle)
                }
                if (feedback.hapticsEnabled) {
                    val hType = if (keyStyle == CalculatorKeyStyle.EQUALS) {
                        HapticFeedbackType.LongPress
                    } else {
                        HapticFeedbackType.TextHandleMove
                    }
                    haptics.performHapticFeedback(hType)
                }
                onClick()
            }
    ) {
        if (isRaisedKey) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = maxLip)
                    .clip(shape)
                    .background(lipColor)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = maxLip)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            animatedTop.copy(alpha = 0.97f),
                            animatedTop
                        )
                    )
                )
                .then(
                    if (isRaisedKey) {
                        Modifier.border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(highlightColor.copy(alpha = 0.65f), Color.Transparent)
                            ),
                            shape = shape
                        )
                    } else if (keyStyle == CalculatorKeyStyle.NUMBER && colors.numberKeyBorder != Color.Transparent) {
                        Modifier.border(1.dp, colors.numberKeyBorder, shape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = calcFont,
                    fontWeight = when (keyStyle) {
                        CalculatorKeyStyle.NUMBER -> FontWeight.Medium
                        CalculatorKeyStyle.OPERATOR, CalculatorKeyStyle.EQUALS -> FontWeight.SemiBold
                        else -> FontWeight.Medium
                    },
                    fontSize = resolvedFontSize,
                    letterSpacing = 0.3.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = animatedContent,
                maxLines = 1
            )
        }
    }
}
