package com.calibre.calculator.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.calibre.calculator.ui.theme.CalibreTheme

@Composable
fun QuickActionBar(
    isHistoryOpen: Boolean,
    isScientificOpen: Boolean,
    onToggleHistory: () -> Unit,
    onToggleScientific: () -> Unit,
    onOpenCurrency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalibreTheme.colors
    val haptics = LocalHapticFeedback.current
    val feedback = LocalFeedbackSettings.current

    fun trigger(action: () -> Unit) {
        if (feedback.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        action()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionIconButton(
            description = "History",
            isActive = isHistoryOpen,
            onClick = { trigger(onToggleHistory) }
        ) { tint ->
            Canvas(modifier = Modifier.size(19.dp)) {
                val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(color = tint, radius = size.minDimension * 0.42f, style = stroke)
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawLine(tint, Offset(cx, cy), Offset(cx, cy - size.height * 0.24f), 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(cx, cy), Offset(cx + size.width * 0.20f, cy + size.height * 0.08f), 1.6.dp.toPx(), StrokeCap.Round)
            }
        }

        ActionIconButton(
            description = "Scientific mode",
            isActive = isScientificOpen,
            onClick = { trigger(onToggleScientific) }
        ) { tint ->
            Canvas(modifier = Modifier.size(19.dp)) {
                val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.08f),
                    size = Size(size.width * 0.84f, size.height * 0.84f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = stroke
                )
                // Subtle √x / ÷ grid strokes
                drawLine(tint, Offset(size.width * 0.24f, size.height * 0.34f), Offset(size.width * 0.44f, size.height * 0.34f), 1.3.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.56f, size.height * 0.34f), Offset(size.width * 0.76f, size.height * 0.34f), 1.3.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.66f, size.height * 0.24f), Offset(size.width * 0.66f, size.height * 0.44f), 1.3.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.24f, size.height * 0.66f), Offset(size.width * 0.44f, size.height * 0.66f), 1.3.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.56f, size.height * 0.62f), Offset(size.width * 0.76f, size.height * 0.62f), 1.3.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(size.width * 0.56f, size.height * 0.74f), Offset(size.width * 0.76f, size.height * 0.74f), 1.3.dp.toPx(), StrokeCap.Round)
            }
        }

        ActionIconButton(
            description = "Exchange rate",
            isActive = false,
            onClick = { trigger(onOpenCurrency) }
        ) { tint ->
            Canvas(modifier = Modifier.size(19.dp)) {
                val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = tint,
                    startAngle = -140f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = tint,
                    startAngle = 40f,
                    sweepAngle = 140f,
                    useCenter = false,
                    style = stroke
                )
                // Center '$' vertical stem
                val cx = size.width / 2f
                drawLine(tint, Offset(cx, size.height * 0.24f), Offset(cx, size.height * 0.76f), 1.5.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(cx - 3.dp.toPx(), size.height * 0.36f), Offset(cx + 3.dp.toPx(), size.height * 0.36f), 1.3.dp.toPx(), StrokeCap.Round)
                drawLine(tint, Offset(cx - 3.dp.toPx(), size.height * 0.64f), Offset(cx + 3.dp.toPx(), size.height * 0.64f), 1.3.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun ActionIconButton(
    description: String,
    isActive: Boolean,
    onClick: () -> Unit,
    icon: @Composable (androidx.compose.ui.graphics.Color) -> Unit
) {
    val colors = CalibreTheme.colors
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) colors.operatorActiveBg.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent)
            .semantics { contentDescription = description }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        icon(if (isActive) colors.numberKey else colors.textSecondary)
    }
}
