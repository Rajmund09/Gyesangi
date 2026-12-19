package com.calibre.calculator.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calibre.calculator.data.preferences.AppDesignStyle
import com.calibre.calculator.data.preferences.ButtonSoundStyle
import com.calibre.calculator.data.preferences.ThemePreferencesRepository
import com.calibre.calculator.ui.theme.CalcFontStyle
import com.calibre.calculator.domain.calculator.CalculatorEngine
import com.calibre.calculator.domain.calculator.CalculatorState
import com.calibre.calculator.domain.calculator.HistoryEntry
import com.calibre.calculator.domain.calculator.NumberFormatter
import com.calibre.calculator.domain.calculator.Operator
import com.calibre.calculator.domain.currency.CurrencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

class CalculatorViewModel(
    private val preferencesRepository: ThemePreferencesRepository,
    private val engine: CalculatorEngine = CalculatorEngine()
) : ViewModel() {

    private var internalState = CalculatorState()
    private var resultRevision = 0

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { current ->
                    current.copy(
                        isDarkTheme = prefs.isDarkTheme ?: current.isDarkTheme,
                        designStyle = AppDesignStyle.fromId(prefs.designStyleId),
                        buttonSoundsEnabled = prefs.buttonSoundsEnabled,
                        buttonSoundStyle = ButtonSoundStyle.fromId(prefs.buttonSoundStyle),
                        fontStyle = CalcFontStyle.fromId(prefs.fontStyleId),
                        hapticsEnabled = prefs.hapticsEnabled,
                        history = prefs.history
                    )
                }
            }
        }
    }

    // --- Core calculator actions ---

    fun onDigit(digit: Char) = updateCalculatorState(engine.onDigit(internalState, digit))
    fun onDecimal() = updateCalculatorState(engine.onDecimal(internalState))
    fun onOperator(operator: Operator) = updateCalculatorState(engine.onOperator(internalState, operator))
    fun onPercent() = updateCalculatorState(engine.onPercent(internalState))
    fun onToggleSign() = updateCalculatorState(engine.onToggleSign(internalState))
    fun onDelete() = updateCalculatorState(engine.onDelete(internalState))
    fun onClear() = updateCalculatorState(engine.onClear(internalState))

    fun onEquals() {
        val (next, historyEntry) = engine.onEquals(internalState)
        if (next.isResultDisplayed || next.error != null) {
            resultRevision++
        }
        updateCalculatorState(next)
        if (historyEntry != null) {
            addHistoryEntry(historyEntry)
        }
    }

    // --- Memory actions ---

    fun onMemoryClear() = updateCalculatorState(engine.onMemoryClear(internalState))
    fun onMemoryAdd() = updateCalculatorState(engine.onMemoryAdd(internalState))
    fun onMemorySubtract() = updateCalculatorState(engine.onMemorySubtract(internalState))
    fun onMemoryRecall() = updateCalculatorState(engine.onMemoryRecall(internalState))

    // --- Scientific actions ---

    fun onToggleSecond() = updateCalculatorState(engine.onToggleSecond(internalState))
    fun onToggleRadians() = updateCalculatorState(engine.onToggleRadians(internalState))
    fun onLeftParen() = updateCalculatorState(engine.onLeftParen(internalState))
    fun onRightParen() = updateCalculatorState(engine.onRightParen(internalState))
    fun onFunction(name: String) = updateCalculatorState(engine.onFunction(internalState, name))
    fun onConstant(symbol: String) = updateCalculatorState(engine.onConstant(internalState, symbol))
    fun onUnaryTransform(type: String) = updateCalculatorState(engine.onUnaryTransform(internalState, type))
    fun onFactorial() = updateCalculatorState(engine.onFactorial(internalState))
    fun onScientificNotation() = updateCalculatorState(engine.onScientificNotation(internalState))

    // --- Mode & panel toggles ---

    fun onToggleScientificMode() {
        _uiState.update {
            it.copy(
                isScientificExpanded = !it.isScientificExpanded,
                isHistoryOpen = false
            )
        }
    }

    fun onToggleHistory() {
        _uiState.update { it.copy(isHistoryOpen = !it.isHistoryOpen) }
    }

    fun onOpenCurrency() {
        _uiState.update { it.copy(screenMode = CalculatorScreenMode.CURRENCY, isHistoryOpen = false) }
        recomputeCurrency()
    }

    fun onOpenSettings() {
        _uiState.update { it.copy(screenMode = CalculatorScreenMode.SETTINGS, isHistoryOpen = false) }
    }

    fun onBackToCalculator() {
        _uiState.update { it.copy(screenMode = CalculatorScreenMode.CALCULATOR) }
    }

    fun onRecallHistoryEntry(entry: HistoryEntry) {
        updateCalculatorState(engine.onRecallValue(internalState, entry.rawResult))
        _uiState.update { it.copy(isHistoryOpen = false) }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
        viewModelScope.launch { preferencesRepository.saveHistory(emptyList()) }
    }

    // --- Settings toggles ---

    fun onSelectDesignStyle(style: AppDesignStyle) {
        _uiState.update { it.copy(designStyle = style) }
        viewModelScope.launch { preferencesRepository.setDesignStyle(style.id) }
    }

    fun onToggleTheme() {
        val targetDark = !_uiState.value.isDarkTheme
        _uiState.update { it.copy(isDarkTheme = targetDark) }
        viewModelScope.launch { preferencesRepository.setDarkTheme(targetDark) }
    }

    fun onToggleButtonSounds() {
        val target = !_uiState.value.buttonSoundsEnabled
        _uiState.update { it.copy(buttonSoundsEnabled = target) }
        viewModelScope.launch { preferencesRepository.setButtonSounds(target) }
    }

    fun onSelectSoundStyle(style: ButtonSoundStyle) {
        // Automatically enable sounds when the user picks a sound style
        _uiState.update { it.copy(buttonSoundStyle = style, buttonSoundsEnabled = true) }
        viewModelScope.launch {
            preferencesRepository.setButtonSoundStyle(style.id)
            preferencesRepository.setButtonSounds(true)
        }
    }

    fun onSelectFontStyle(style: CalcFontStyle) {
        _uiState.update { it.copy(fontStyle = style) }
        viewModelScope.launch { preferencesRepository.setFontStyle(style.id) }
    }

    fun onToggleHaptics() {
        val target = !_uiState.value.hapticsEnabled
        _uiState.update { it.copy(hapticsEnabled = target) }
        viewModelScope.launch { preferencesRepository.setHaptics(target) }
    }

    // --- Currency converter actions ---

    fun onCurrencyDigit(text: String) {
        val current = _uiState.value.currencyInput
        val next = when {
            text == "." -> if (current.contains('.')) current else "$current."
            current == "0" && (text == "0" || text == "00") -> "0"
            current == "0" -> text
            current.replace(".", "").length >= 14 -> current
            else -> current + text
        }
        _uiState.update { it.copy(currencyInput = next) }
        recomputeCurrency()
    }

    fun onCurrencyDelete() {
        val current = _uiState.value.currencyInput
        val next = current.dropLast(1).ifEmpty { "0" }
        _uiState.update { it.copy(currencyInput = next) }
        recomputeCurrency()
    }

    fun onCurrencyClear() {
        _uiState.update { it.copy(currencyInput = "0") }
        recomputeCurrency()
    }

    fun onSelectFromCurrency(code: String) {
        _uiState.update { it.copy(fromCurrencyCode = code) }
        recomputeCurrency()
    }

    fun onSelectToCurrency(code: String) {
        _uiState.update { it.copy(toCurrencyCode = code) }
        recomputeCurrency()
    }

    fun onSwapCurrencies() {
        _uiState.update {
            it.copy(
                fromCurrencyCode = it.toCurrencyCode,
                toCurrencyCode = it.fromCurrencyCode
            )
        }
        recomputeCurrency()
    }

    private fun recomputeCurrency() {
        val s = _uiState.value
        val amount = s.currencyInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val from = CurrencyRepository.byCode(s.fromCurrencyCode)
        val to = CurrencyRepository.byCode(s.toCurrencyCode)
        val converted = CurrencyRepository.convert(amount, from, to)
            .setScale(2, RoundingMode.HALF_UP)
        _uiState.update {
            it.copy(currencyResult = NumberFormatter.formatBigDecimal(converted))
        }
    }

    private fun addHistoryEntry(entry: HistoryEntry) {
        val updated = (listOf(entry) + _uiState.value.history).take(100)
        _uiState.update { it.copy(history = updated) }
        viewModelScope.launch { preferencesRepository.saveHistory(updated) }
    }

    private fun updateCalculatorState(next: CalculatorState) {
        internalState = next
        _uiState.update { current ->
            current.copy(
                displayText = next.displayExpression,
                displaySegments = next.displaySegments,
                previousExpression = next.previousExpression,
                livePreview = next.livePreview,
                activeOperator = next.activeOperator,
                isResultDisplayed = next.isResultDisplayed,
                error = next.error,
                hasMemory = next.hasMemory,
                useRadians = next.useRadians,
                isSecondMode = next.isSecondMode,
                resultRevision = resultRevision
            )
        }
    }
}
