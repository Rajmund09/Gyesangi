package com.calibre.calculator.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calibre.calculator.R
import com.calibre.calculator.domain.calculator.Operator

@Composable
fun CalculatorKeypad(
    activeOperator: Operator?,
    hasMemory: Boolean,
    showMemoryRow: Boolean,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Operator) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryRecall: () -> Unit,
    keyHeight: Dp,
    keySpacing: Dp,
    modifier: Modifier = Modifier
) {
    val cornerRadius = 999.dp
    val numFontSize: TextUnit = (keyHeight.value * 0.34f).coerceIn(17f, 25f).sp
    val utilFontSize: TextUnit = (keyHeight.value * 0.25f).coerceIn(12f, 18f).sp
    val memFontSize: TextUnit = (keyHeight.value * 0.24f).coerceIn(11f, 15f).sp
    val opFontSize: TextUnit = (keyHeight.value * 0.36f).coerceIn(17f, 27f).sp
    val memoryHeight = (keyHeight * 0.68f).coerceIn(34.dp, 46.dp)

    val cdClear = stringResource(R.string.cd_clear)
    val cdToggleSign = stringResource(R.string.cd_toggle_sign)
    val cdPercent = stringResource(R.string.cd_percent)
    val cdDelete = stringResource(R.string.cd_delete)
    val cdEquals = stringResource(R.string.cd_equals)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        if (showMemoryRow) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(memoryHeight),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                CalculatorButton(
                    label = "mc",
                    keyStyle = CalculatorKeyStyle.MEMORY,
                    onClick = onMemoryClear,
                    cornerRadius = memoryHeight * 0.32f,
                    fontSize = memFontSize,
                    modifier = Modifier.weight(1f)
                )
                CalculatorButton(
                    label = "m+",
                    keyStyle = CalculatorKeyStyle.MEMORY,
                    onClick = onMemoryAdd,
                    cornerRadius = memoryHeight * 0.32f,
                    fontSize = memFontSize,
                    modifier = Modifier.weight(1f)
                )
                CalculatorButton(
                    label = "m−",
                    keyStyle = CalculatorKeyStyle.MEMORY,
                    onClick = onMemorySubtract,
                    cornerRadius = memoryHeight * 0.32f,
                    fontSize = memFontSize,
                    modifier = Modifier.weight(1f)
                )
                CalculatorButton(
                    label = "mr",
                    keyStyle = CalculatorKeyStyle.MEMORY,
                    isActive = hasMemory,
                    onClick = onMemoryRecall,
                    cornerRadius = memoryHeight * 0.32f,
                    fontSize = memFontSize,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 1: AC | ⌫ | ± | ÷ (clean Vivo V30 inspired flow, with % at bottom-left)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(keyHeight),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            CalculatorButton(
                label = "AC",
                keyStyle = CalculatorKeyStyle.UTILITY,
                onClick = onClear,
                contentDescriptionText = cdClear,
                cornerRadius = cornerRadius,
                fontSize = utilFontSize,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                label = "⌫",
                keyStyle = CalculatorKeyStyle.UTILITY,
                onClick = onDelete,
                contentDescriptionText = cdDelete,
                cornerRadius = cornerRadius,
                fontSize = utilFontSize,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                label = "±",
                keyStyle = CalculatorKeyStyle.UTILITY,
                onClick = onToggleSign,
                contentDescriptionText = cdToggleSign,
                cornerRadius = cornerRadius,
                fontSize = opFontSize * 0.86f,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                label = Operator.DIVIDE.symbol,
                keyStyle = CalculatorKeyStyle.OPERATOR,
                isActive = activeOperator == Operator.DIVIDE,
                onClick = { onOperator(Operator.DIVIDE) },
                cornerRadius = cornerRadius,
                fontSize = opFontSize,
                modifier = Modifier.weight(1f)
            )
        }

        KeypadDigitRow(listOf('7', '8', '9'), Operator.MULTIPLY, activeOperator, onDigit, onOperator, keyHeight, keySpacing, cornerRadius, numFontSize, opFontSize)
        KeypadDigitRow(listOf('4', '5', '6'), Operator.SUBTRACT, activeOperator, onDigit, onOperator, keyHeight, keySpacing, cornerRadius, numFontSize, opFontSize)
        KeypadDigitRow(listOf('1', '2', '3'), Operator.ADD, activeOperator, onDigit, onOperator, keyHeight, keySpacing, cornerRadius, numFontSize, opFontSize)

        // Row 5: % | 0 | . | =
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(keyHeight),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            CalculatorButton(
                label = "%",
                keyStyle = CalculatorKeyStyle.UTILITY,
                onClick = onPercent,
                contentDescriptionText = cdPercent,
                cornerRadius = cornerRadius,
                fontSize = utilFontSize,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                label = "0",
                keyStyle = CalculatorKeyStyle.NUMBER,
                onClick = { onDigit('0') },
                cornerRadius = cornerRadius,
                fontSize = numFontSize,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                label = ".",
                keyStyle = CalculatorKeyStyle.NUMBER,
                onClick = onDecimal,
                cornerRadius = cornerRadius,
                fontSize = numFontSize,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                label = "=",
                keyStyle = CalculatorKeyStyle.EQUALS,
                onClick = onEquals,
                contentDescriptionText = cdEquals,
                cornerRadius = cornerRadius,
                fontSize = opFontSize,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KeypadDigitRow(
    digits: List<Char>,
    operator: Operator,
    activeOperator: Operator?,
    onDigit: (Char) -> Unit,
    onOperator: (Operator) -> Unit,
    keyHeight: Dp,
    keySpacing: Dp,
    cornerRadius: Dp,
    numFontSize: TextUnit,
    opFontSize: TextUnit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(keyHeight),
        horizontalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        digits.forEach { digit ->
            CalculatorButton(
                label = digit.toString(),
                keyStyle = CalculatorKeyStyle.NUMBER,
                onClick = { onDigit(digit) },
                cornerRadius = cornerRadius,
                fontSize = numFontSize,
                modifier = Modifier.weight(1f)
            )
        }
        CalculatorButton(
            label = operator.symbol,
            keyStyle = CalculatorKeyStyle.OPERATOR,
            isActive = activeOperator == operator,
            onClick = { onOperator(operator) },
            cornerRadius = cornerRadius,
            fontSize = opFontSize,
            modifier = Modifier.weight(1f)
        )
    }
}
