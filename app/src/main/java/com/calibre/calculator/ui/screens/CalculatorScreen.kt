package com.calibre.calculator.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.calibre.calculator.domain.calculator.HistoryEntry
import com.calibre.calculator.domain.calculator.Operator
import com.calibre.calculator.ui.components.CalculatorDisplay
import com.calibre.calculator.ui.components.CalculatorKeypad
import com.calibre.calculator.ui.components.CalibreTopBar
import com.calibre.calculator.ui.components.HistoryPanel
import com.calibre.calculator.ui.components.QuickActionBar
import com.calibre.calculator.ui.components.ScientificKeypad
import com.calibre.calculator.ui.theme.CalibreTheme
import com.calibre.calculator.viewmodel.CalculatorUiState

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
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
    onToggleSecond: () -> Unit,
    onToggleRadians: () -> Unit,
    onLeftParen: () -> Unit,
    onRightParen: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onUnaryTransform: (String) -> Unit,
    onFactorial: () -> Unit,
    onScientificNotation: () -> Unit,
    onToggleScientificMode: () -> Unit,
    onToggleHistory: () -> Unit,
    onRecallHistoryEntry: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onOpenCurrency: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalibreTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            val isLandscape = maxWidth > maxHeight
            val isCompactHeight = maxHeight < 640.dp

            if (isLandscape) {
                val spacing = 6.dp
                val sciKeyHeight = ((maxHeight - 130.dp - spacing * 5) / 6f).coerceIn(32.dp, 48.dp)
                val basicKeyHeight = ((maxHeight - 130.dp - spacing * 4) / 5f).coerceIn(36.dp, 54.dp)

                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickActionBar(
                            isHistoryOpen = state.isHistoryOpen,
                            isScientificOpen = true,
                            onToggleHistory = onToggleHistory,
                            onToggleScientific = {},
                            onOpenCurrency = onOpenCurrency,
                            modifier = Modifier.weight(0.45f)
                        )
                        CalculatorDisplay(
                            displayText = state.displayText,
                            displaySegments = state.displaySegments,
                            previousExpression = state.previousExpression,
                            livePreview = state.livePreview,
                            isResultDisplayed = state.isResultDisplayed,
                            error = state.error,
                            resultRevision = state.resultRevision,
                            isCompactHeight = true,
                            modifier = Modifier.weight(0.55f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    AnimatedContent(
                        targetState = state.isHistoryOpen,
                        transitionSpec = { fadeIn(tween(150)).togetherWith(fadeOut(tween(120))) },
                        label = "landscapeBody",
                        modifier = Modifier.weight(1f)
                    ) { showHistory ->
                        if (showHistory) {
                            HistoryPanel(
                                history = state.history,
                                onSelectEntry = onRecallHistoryEntry,
                                onClearHistory = onClearHistory
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                ScientificKeypad(
                                    isSecondMode = state.isSecondMode,
                                    useRadians = state.useRadians,
                                    onToggleSecond = onToggleSecond,
                                    onToggleRadians = onToggleRadians,
                                    onLeftParen = onLeftParen,
                                    onRightParen = onRightParen,
                                    onFunction = onFunction,
                                    onConstant = onConstant,
                                    onOperator = onOperator,
                                    onUnaryTransform = onUnaryTransform,
                                    onFactorial = onFactorial,
                                    onScientificNotation = onScientificNotation,
                                    keyHeight = sciKeyHeight,
                                    keySpacing = spacing,
                                    modifier = Modifier.weight(1f)
                                )
                                CalculatorKeypad(
                                    activeOperator = state.activeOperator,
                                    hasMemory = state.hasMemory,
                                    showMemoryRow = true,
                                    onDigit = onDigit,
                                    onDecimal = onDecimal,
                                    onOperator = onOperator,
                                    onPercent = onPercent,
                                    onToggleSign = onToggleSign,
                                    onDelete = onDelete,
                                    onClear = onClear,
                                    onEquals = onEquals,
                                    onMemoryClear = onMemoryClear,
                                    onMemoryAdd = onMemoryAdd,
                                    onMemorySubtract = onMemorySubtract,
                                    onMemoryRecall = onMemoryRecall,
                                    keyHeight = basicKeyHeight,
                                    keySpacing = spacing,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else {
                // Portrait layout with smooth transitions between standard, scientific, and history
                val keySpacing = if (state.isScientificExpanded || isCompactHeight) 7.dp else 9.dp
                val sciKeyHeight = if (state.isScientificExpanded) 38.dp else 0.dp
                val basicKeyHeight = when {
                    state.isScientificExpanded -> 50.dp
                    isCompactHeight -> 54.dp
                    else -> ((maxHeight - 360.dp) / 5.4f).coerceIn(58.dp, 76.dp)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (isCompactHeight) 4.dp else 8.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    CalibreTopBar(
                        isDarkTheme = state.isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenSettings = onOpenSettings
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    CalculatorDisplay(
                        displayText = state.displayText,
                        displaySegments = state.displaySegments,
                        previousExpression = state.previousExpression,
                        livePreview = state.livePreview,
                        isResultDisplayed = state.isResultDisplayed,
                        error = state.error,
                        resultRevision = state.resultRevision,
                        isCompactHeight = isCompactHeight || state.isScientificExpanded
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    QuickActionBar(
                        isHistoryOpen = state.isHistoryOpen,
                        isScientificOpen = state.isScientificExpanded,
                        onToggleHistory = onToggleHistory,
                        onToggleScientific = onToggleScientificMode,
                        onOpenCurrency = onOpenCurrency
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.hairline)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedContent(
                        targetState = state.isHistoryOpen,
                        transitionSpec = {
                            (fadeIn(tween(180)) + expandVertically(tween(220)))
                                .togetherWith(fadeOut(tween(120)) + shrinkVertically(tween(180)))
                        },
                        label = "portraitKeypadOrHistory"
                    ) { showHistory ->
                        if (showHistory) {
                            HistoryPanel(
                                history = state.history,
                                onSelectEntry = onRecallHistoryEntry,
                                onClearHistory = onClearHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(basicKeyHeight * 5 + keySpacing * 5 + 42.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(keySpacing)) {
                                AnimatedVisibility(
                                    visible = state.isScientificExpanded,
                                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                                    exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
                                ) {
                                    ScientificKeypad(
                                        isSecondMode = state.isSecondMode,
                                        useRadians = state.useRadians,
                                        onToggleSecond = onToggleSecond,
                                        onToggleRadians = onToggleRadians,
                                        onLeftParen = onLeftParen,
                                        onRightParen = onRightParen,
                                        onFunction = onFunction,
                                        onConstant = onConstant,
                                        onOperator = onOperator,
                                        onUnaryTransform = onUnaryTransform,
                                        onFactorial = onFactorial,
                                        onScientificNotation = onScientificNotation,
                                        keyHeight = sciKeyHeight,
                                        keySpacing = 6.dp
                                    )
                                }

                                CalculatorKeypad(
                                    activeOperator = state.activeOperator,
                                    hasMemory = state.hasMemory,
                                    showMemoryRow = !state.isScientificExpanded,
                                    onDigit = onDigit,
                                    onDecimal = onDecimal,
                                    onOperator = onOperator,
                                    onPercent = onPercent,
                                    onToggleSign = onToggleSign,
                                    onDelete = onDelete,
                                    onClear = onClear,
                                    onEquals = onEquals,
                                    onMemoryClear = onMemoryClear,
                                    onMemoryAdd = onMemoryAdd,
                                    onMemorySubtract = onMemorySubtract,
                                    onMemoryRecall = onMemoryRecall,
                                    keyHeight = basicKeyHeight,
                                    keySpacing = keySpacing
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
