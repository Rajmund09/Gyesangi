package com.calibre.calculator.viewmodel

import com.calibre.calculator.data.preferences.AppDesignStyle
import com.calibre.calculator.data.preferences.ButtonSoundStyle
import com.calibre.calculator.domain.calculator.CalculatorError
import com.calibre.calculator.domain.calculator.DisplaySegment
import com.calibre.calculator.domain.calculator.HistoryEntry
import com.calibre.calculator.domain.calculator.Operator
import com.calibre.calculator.ui.theme.CalcFontStyle

enum class CalculatorScreenMode {
    CALCULATOR,
    CURRENCY,
    SETTINGS
}

data class CalculatorUiState(
    val displayText: String = "0",
    val displaySegments: List<DisplaySegment> = listOf(DisplaySegment("0", false)),
    val previousExpression: String = "",
    val livePreview: String = "",
    val activeOperator: Operator? = null,
    val isResultDisplayed: Boolean = false,
    val error: CalculatorError? = null,
    val hasMemory: Boolean = false,
    val useRadians: Boolean = false,
    val isSecondMode: Boolean = false,
    val isScientificExpanded: Boolean = false,
    val isHistoryOpen: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val screenMode: CalculatorScreenMode = CalculatorScreenMode.CALCULATOR,
    val isDarkTheme: Boolean = false,
    val designStyle: AppDesignStyle = AppDesignStyle.RETRO_3D,
    val buttonSoundsEnabled: Boolean = false,
    val buttonSoundStyle: ButtonSoundStyle = ButtonSoundStyle.APPLE,
    val fontStyle: CalcFontStyle = CalcFontStyle.RETRO_TECH,
    val hapticsEnabled: Boolean = true,
    val resultRevision: Int = 0,
    // Currency converter state
    val fromCurrencyCode: String = "USD",
    val toCurrencyCode: String = "INR",
    val currencyInput: String = "1",
    val currencyResult: String = "92.36"
)
