package com.calibre.calculator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calibre.calculator.domain.calculator.Operator

@Composable
fun ScientificKeypad(
    isSecondMode: Boolean,
    useRadians: Boolean,
    onToggleSecond: () -> Unit,
    onToggleRadians: () -> Unit,
    onLeftParen: () -> Unit,
    onRightParen: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onOperator: (Operator) -> Unit,
    onUnaryTransform: (String) -> Unit,
    onFactorial: () -> Unit,
    onScientificNotation: () -> Unit,
    keyHeight: Dp,
    keySpacing: Dp,
    modifier: Modifier = Modifier
) {
    val cornerRadius = (keyHeight * 0.28f).coerceIn(8.dp, 14.dp)
    val labelSize = (keyHeight.value * 0.28f).coerceIn(11f, 15f).sp

    val sinLabel = if (isSecondMode) "sin⁻¹" else "sin"
    val cosLabel = if (isSecondMode) "cos⁻¹" else "cos"
    val tanLabel = if (isSecondMode) "tan⁻¹" else "tan"
    val sinFn = if (isSecondMode) "asin" else "sin"
    val cosFn = if (isSecondMode) "acos" else "cos"
    val tanFn = if (isSecondMode) "atan" else "tan"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        SciRow(keyHeight, keySpacing) {
            SciBtn("2nd", isSecondMode, cornerRadius, labelSize, onToggleSecond, Modifier.weight(1f))
            SciBtn("(", false, cornerRadius, labelSize, onLeftParen, Modifier.weight(1f))
            SciBtn(")", false, cornerRadius, labelSize, onRightParen, Modifier.weight(1f))
            SciBtn("10ˣ", false, cornerRadius, labelSize, { onFunction("10^") }, Modifier.weight(1f))
        }
        SciRow(keyHeight, keySpacing) {
            SciBtn("1/x", false, cornerRadius, labelSize, { onUnaryTransform("reciprocal") }, Modifier.weight(1f))
            SciBtn("x²", false, cornerRadius, labelSize, { onUnaryTransform("square") }, Modifier.weight(1f))
            SciBtn("x³", false, cornerRadius, labelSize, { onUnaryTransform("cube") }, Modifier.weight(1f))
            SciBtn("xʸ", false, cornerRadius, labelSize, { onOperator(Operator.POWER) }, Modifier.weight(1f))
        }
        SciRow(keyHeight, keySpacing) {
            SciBtn("x!", false, cornerRadius, labelSize, onFactorial, Modifier.weight(1f))
            SciBtn("√", false, cornerRadius, labelSize, { onFunction("√") }, Modifier.weight(1f))
            SciBtn("∛", false, cornerRadius, labelSize, { onFunction("∛") }, Modifier.weight(1f))
            SciBtn("lg", false, cornerRadius, labelSize, { onFunction("lg") }, Modifier.weight(1f))
        }
        SciRow(keyHeight, keySpacing) {
            SciBtn(sinLabel, false, cornerRadius, labelSize, { onFunction(sinFn) }, Modifier.weight(1f))
            SciBtn(cosLabel, false, cornerRadius, labelSize, { onFunction(cosFn) }, Modifier.weight(1f))
            SciBtn(tanLabel, false, cornerRadius, labelSize, { onFunction(tanFn) }, Modifier.weight(1f))
            SciBtn("ln", false, cornerRadius, labelSize, { onFunction("ln") }, Modifier.weight(1f))
        }
        SciRow(keyHeight, keySpacing) {
            SciBtn("sinh", false, cornerRadius, labelSize, { onFunction("sinh") }, Modifier.weight(1f))
            SciBtn("cosh", false, cornerRadius, labelSize, { onFunction("cosh") }, Modifier.weight(1f))
            SciBtn("tanh", false, cornerRadius, labelSize, { onFunction("tanh") }, Modifier.weight(1f))
            SciBtn("eˣ", false, cornerRadius, labelSize, { onFunction("e^") }, Modifier.weight(1f))
        }
        SciRow(keyHeight, keySpacing) {
            SciBtn(if (useRadians) "Rad" else "Deg", useRadians, cornerRadius, labelSize, onToggleRadians, Modifier.weight(1f))
            SciBtn("π", false, cornerRadius, labelSize, { onConstant("π") }, Modifier.weight(1f))
            SciBtn("EE", false, cornerRadius, labelSize, onScientificNotation, Modifier.weight(1f))
            SciBtn("Rand", false, cornerRadius, labelSize, { onConstant("Rand") }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SciRow(
    keyHeight: Dp,
    keySpacing: Dp,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(keyHeight),
        horizontalArrangement = Arrangement.spacedBy(keySpacing),
        content = content
    )
}

@Composable
private fun SciBtn(
    label: String,
    isActive: Boolean,
    cornerRadius: Dp,
    fontSize: androidx.compose.ui.unit.TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CalculatorButton(
        label = label,
        keyStyle = CalculatorKeyStyle.SCIENTIFIC,
        isActive = isActive,
        onClick = onClick,
        cornerRadius = cornerRadius,
        fontSize = fontSize,
        modifier = modifier
    )
}
