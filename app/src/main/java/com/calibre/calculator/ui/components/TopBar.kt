package com.calibre.calculator.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.calibre.calculator.R
import com.calibre.calculator.ui.theme.CalibreTheme

@Composable
fun CalibreTopBar(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalibreTheme.colors
    val haptics = LocalHapticFeedback.current
    val toggleCd = stringResource(R.string.toggle_theme)
    val rotation by animateFloatAsState(
        targetValue = if (isDarkTheme) 0f else 180f,
        animationSpec = tween(durationMillis = 360),
        label = "themeIconRotation"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CalibreLogoMark(modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(9.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(10.dp)
                    .background(colors.hairline)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            // Minimal theme toggle
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                    .semantics { contentDescription = toggleCd }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Switch
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleTheme()
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(15.dp)
                        .rotate(rotation)
                ) {
                    val radius = size.minDimension / 2f
                    drawCircle(
                        color = colors.textSecondary,
                        radius = radius,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawArc(
                        color = colors.equalsKey,
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = true
                    )
                }
            }

            // Hex settings icon matching Vivo V30 aesthetic
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                    .semantics { contentDescription = "Settings" }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSettings()
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.44f
                    val path = androidx.compose.ui.graphics.Path().apply {
                        for (i in 0 until 6) {
                            val angle = Math.toRadians((60 * i - 30).toDouble())
                            val x = cx + (r * kotlin.math.cos(angle)).toFloat()
                            val y = cy + (r * kotlin.math.sin(angle)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(path, color = colors.textSecondary, style = stroke)
                    drawCircle(color = colors.textSecondary, radius = r * 0.34f, style = stroke)
                }
            }
        }
    }
}

@Composable
private fun CalibreLogoMark(modifier: Modifier = Modifier) {
    val colors = CalibreTheme.colors
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(colors.textPrimary, Offset(w * 0.12f, h * 0.28f), Offset(w * 0.44f, h * 0.28f), stroke, StrokeCap.Round)
        drawLine(colors.textPrimary, Offset(w * 0.28f, h * 0.12f), Offset(w * 0.28f, h * 0.44f), stroke, StrokeCap.Round)
        drawLine(colors.textPrimary, Offset(w * 0.58f, h * 0.28f), Offset(w * 0.88f, h * 0.28f), stroke, StrokeCap.Round)
        drawLine(colors.textPrimary, Offset(w * 0.15f, h * 0.60f), Offset(w * 0.41f, h * 0.86f), stroke, StrokeCap.Round)
        drawLine(colors.textPrimary, Offset(w * 0.41f, h * 0.60f), Offset(w * 0.15f, h * 0.86f), stroke, StrokeCap.Round)
        drawLine(colors.equalsKey, Offset(w * 0.58f, h * 0.65f), Offset(w * 0.88f, h * 0.65f), stroke, StrokeCap.Round)
        drawLine(colors.equalsKey, Offset(w * 0.58f, h * 0.82f), Offset(w * 0.88f, h * 0.82f), stroke, StrokeCap.Round)
    }
}
