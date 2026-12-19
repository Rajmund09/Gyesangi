package com.calibre.calculator.domain.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.random.Random

data class HistoryEntry(
    val expression: String,
    val result: String,
    val rawResult: String,
    val dateGroup: String
)

data class CalculatorState(
    val tokens: List<Token> = listOf(Token.NumberToken("0")),
    val previousExpression: String = "",
    val isResultDisplayed: Boolean = false,
    val error: CalculatorError? = null,
    val memoryValue: BigDecimal = BigDecimal.ZERO,
    val hasMemory: Boolean = false,
    val useRadians: Boolean = false,
    val isSecondMode: Boolean = false
) {
    val activeOperator: Operator?
        get() = (tokens.lastOrNull() as? Token.OperatorToken)?.operator

    val displaySegments: List<DisplaySegment>
        get() = when {
            error != null -> emptyList()
            isResultDisplayed -> {
                val value = (tokens.firstOrNull() as? Token.NumberToken)?.raw ?: "0"
                listOf(DisplaySegment(NumberFormatter.formatRawNumber(value), isOperator = false))
            }
            else -> buildList {
                tokens.forEachIndexed { index, token ->
                    when (token) {
                        is Token.NumberToken -> add(
                            DisplaySegment(NumberFormatter.formatRawNumber(token.raw), isOperator = false)
                        )
                        is Token.ConstantToken -> add(
                            DisplaySegment(token.symbol, isOperator = false)
                        )
                        is Token.OperatorToken -> {
                            val sep = if (token.operator == Operator.POWER) "^" else token.operator.symbol
                            add(DisplaySegment(sep, isOperator = true))
                        }
                        is Token.LeftParen -> add(DisplaySegment("(", isOperator = false))
                        is Token.RightParen -> add(DisplaySegment(")", isOperator = false))
                        is Token.FunctionToken -> add(DisplaySegment(token.name, isOperator = true))
                        is Token.FactorialToken -> add(DisplaySegment("!", isOperator = true))
                    }
                    // No space around parens, power, or factorial; subtle tight spacing around binary ops
                    val next = tokens.getOrNull(index + 1)
                    if (next != null && token is Token.OperatorToken && token.operator != Operator.POWER) {
                        // tight visual spacing already applied via display
                    }
                }
            }
        }

    val displayExpression: String
        get() = displaySegments.joinToString(separator = "") { it.text }

    val livePreview: String
        get() {
            if (error != null || isResultDisplayed) return ""
            val hasComplexity = tokens.any {
                it is Token.OperatorToken || it is Token.FunctionToken ||
                    it is Token.FactorialToken || it is Token.ConstantToken
            }
            if (!hasComplexity) return ""
            return when (val result = ExpressionEvaluator.evaluate(tokens, useRadians)) {
                is EvaluationResult.Success -> NumberFormatter.formatBigDecimal(result.value)
                is EvaluationResult.Failure -> ""
            }
        }
}

data class DisplaySegment(
    val text: String,
    val isOperator: Boolean
)

/**
 * Pure, testable state machine for basic, memory, and scientific calculator interactions.
 */
class CalculatorEngine {

    // Standard flagship limit matching Samsung (15) and Vivo (15–16) calculators
    private val maxDigitsPerOperand = 15
    private val percentContext = MathContext(16, RoundingMode.HALF_UP)
    private val hundred = BigDecimal(100)
    private val piValue = BigDecimal("3.141592653589793")
    private val eValue = BigDecimal("2.718281828459045")

    fun onDigit(state: CalculatorState, digit: Char): CalculatorState {
        require(digit in '0'..'9') { "Expected ASCII digit, got: $digit" }

        if (state.error != null || state.isResultDisplayed) {
            return state.copy(
                tokens = listOf(Token.NumberToken(digit.toString())),
                previousExpression = "",
                isResultDisplayed = false,
                error = null
            )
        }

        val last = state.tokens.lastOrNull()
        return when (last) {
            is Token.NumberToken -> {
                val digitCount = last.raw.count { it.isDigit() }
                if (digitCount >= maxDigitsPerOperand && !last.raw.contains('E', ignoreCase = true)) {
                    return state
                }
                val updatedRaw = when {
                    last.raw == "0" -> digit.toString()
                    last.raw == "-0" -> "-$digit"
                    else -> last.raw + digit
                }
                state.copy(tokens = state.tokens.dropLast(1) + Token.NumberToken(updatedRaw))
            }
            is Token.ConstantToken, is Token.RightParen, is Token.FactorialToken -> {
                // Implicit multiplication: `π2` -> `π × 2`
                state.copy(
                    tokens = state.tokens + Token.OperatorToken(Operator.MULTIPLY) + Token.NumberToken(digit.toString())
                )
            }
            else -> {
                state.copy(tokens = state.tokens + Token.NumberToken(digit.toString()))
            }
        }
    }

    fun onDecimal(state: CalculatorState): CalculatorState {
        if (state.error != null || state.isResultDisplayed) {
            return state.copy(
                tokens = listOf(Token.NumberToken("0.")),
                previousExpression = "",
                isResultDisplayed = false,
                error = null
            )
        }

        val last = state.tokens.lastOrNull()
        return when (last) {
            is Token.NumberToken -> {
                if (last.raw.contains('.') || last.raw.contains('E', ignoreCase = true)) return state
                state.copy(tokens = state.tokens.dropLast(1) + Token.NumberToken("${last.raw}."))
            }
            is Token.ConstantToken, is Token.RightParen, is Token.FactorialToken -> {
                state.copy(tokens = state.tokens + Token.OperatorToken(Operator.MULTIPLY) + Token.NumberToken("0."))
            }
            else -> state.copy(tokens = state.tokens + Token.NumberToken("0."))
        }
    }

    fun onOperator(state: CalculatorState, operator: Operator): CalculatorState {
        if (state.error != null) return state

        val tokens = state.tokens
        if (tokens.isEmpty()) {
            return state.copy(tokens = listOf(Token.NumberToken("0"), Token.OperatorToken(operator)))
        }

        val last = tokens.last()
        return when (last) {
            is Token.OperatorToken -> state.copy(
                tokens = tokens.dropLast(1) + Token.OperatorToken(operator),
                previousExpression = if (state.isResultDisplayed) "" else state.previousExpression,
                isResultDisplayed = false
            )
            is Token.NumberToken -> {
                val cleanedRaw = stripTrailingDecimalPoint(last.raw)
                val updatedTokens = tokens.dropLast(1) + Token.NumberToken(cleanedRaw)
                state.copy(
                    tokens = updatedTokens + Token.OperatorToken(operator),
                    previousExpression = if (state.isResultDisplayed) "" else state.previousExpression,
                    isResultDisplayed = false
                )
            }
            is Token.LeftParen, is Token.FunctionToken -> state
            else -> state.copy(
                tokens = tokens + Token.OperatorToken(operator),
                previousExpression = if (state.isResultDisplayed) "" else state.previousExpression,
                isResultDisplayed = false
            )
        }
    }

    fun onPercent(state: CalculatorState): CalculatorState {
        if (state.error != null) return state

        val tokens = state.tokens
        val last = tokens.lastOrNull() as? Token.NumberToken ?: return state
        val currentValue = last.raw.toBigDecimalOrNull() ?: return state

        val prevOperator = (tokens.getOrNull(tokens.lastIndex - 1) as? Token.OperatorToken)?.operator
        val percentValue = if (prevOperator == Operator.ADD || prevOperator == Operator.SUBTRACT) {
            val lhsTokens = tokens.dropLast(2)
            when (val lhsEval = ExpressionEvaluator.evaluate(lhsTokens, state.useRadians)) {
                is EvaluationResult.Success ->
                    lhsEval.value.multiply(currentValue, percentContext).divide(hundred, percentContext)
                is EvaluationResult.Failure -> return state.copy(error = lhsEval.error)
            }
        } else {
            currentValue.divide(hundred, percentContext)
        }

        return state.copy(
            tokens = tokens.dropLast(1) + Token.NumberToken(NumberFormatter.toPlainTokenString(percentValue)),
            previousExpression = if (state.isResultDisplayed) "" else state.previousExpression,
            isResultDisplayed = false
        )
    }

    fun onToggleSign(state: CalculatorState): CalculatorState {
        if (state.error != null) return state

        val last = state.tokens.lastOrNull() as? Token.NumberToken ?: return state
        if (last.raw == "0" || last.raw == "0.") return state

        val toggled = if (last.raw.startsWith("-")) last.raw.substring(1) else "-${last.raw}"
        return state.copy(
            tokens = state.tokens.dropLast(1) + Token.NumberToken(toggled),
            isResultDisplayed = false
        )
    }

    fun onDelete(state: CalculatorState): CalculatorState {
        if (state.error != null || state.isResultDisplayed) {
            return state.copy(
                tokens = listOf(Token.NumberToken("0")),
                previousExpression = "",
                isResultDisplayed = false,
                error = null
            )
        }

        val last = state.tokens.lastOrNull() ?: return state.copy(tokens = listOf(Token.NumberToken("0")))
        return when (last) {
            is Token.NumberToken -> {
                val shortened = last.raw.dropLast(1)
                val updated = if (shortened.isEmpty() || shortened == "-") {
                    state.tokens.dropLast(1).ifEmpty { listOf(Token.NumberToken("0")) }
                } else {
                    state.tokens.dropLast(1) + Token.NumberToken(shortened)
                }
                state.copy(tokens = updated)
            }
            else -> {
                val remaining = state.tokens.dropLast(1)
                state.copy(tokens = remaining.ifEmpty { listOf(Token.NumberToken("0")) })
            }
        }
    }

    fun onClear(state: CalculatorState): CalculatorState = state.copy(
        tokens = listOf(Token.NumberToken("0")),
        previousExpression = "",
        isResultDisplayed = false,
        error = null
    )

    // --- Scientific operations ---

    fun onToggleSecond(state: CalculatorState): CalculatorState =
        state.copy(isSecondMode = !state.isSecondMode)

    fun onToggleRadians(state: CalculatorState): CalculatorState =
        state.copy(useRadians = !state.useRadians)

    fun onLeftParen(state: CalculatorState): CalculatorState {
        if (state.error != null || state.isResultDisplayed) {
            return state.copy(
                tokens = listOf(Token.LeftParen),
                previousExpression = "",
                isResultDisplayed = false,
                error = null
            )
        }
        val last = state.tokens.lastOrNull()
        val updated = when {
            last is Token.NumberToken && last.raw == "0" && state.tokens.size == 1 ->
                listOf(Token.LeftParen)
            last is Token.NumberToken || last is Token.ConstantToken ||
                last is Token.RightParen || last is Token.FactorialToken ->
                state.tokens + Token.OperatorToken(Operator.MULTIPLY) + Token.LeftParen
            else -> state.tokens + Token.LeftParen
        }
        return state.copy(tokens = updated)
    }

    fun onRightParen(state: CalculatorState): CalculatorState {
        if (state.error != null) return state
        val openCount = state.tokens.count { it is Token.LeftParen }
        val closeCount = state.tokens.count { it is Token.RightParen }
        if (openCount <= closeCount) return state
        val last = state.tokens.lastOrNull()
        if (last is Token.OperatorToken || last is Token.LeftParen || last is Token.FunctionToken) return state
        return state.copy(tokens = state.tokens + Token.RightParen)
    }

    fun onFunction(state: CalculatorState, name: String): CalculatorState {
        val base = if (state.error != null) onClear(state) else state
        val tokens = if (base.isResultDisplayed) {
            // Apply function directly to displayed result: e.g., sin(result)
            val resultToken = base.tokens.firstOrNull() ?: Token.NumberToken("0")
            listOf(Token.FunctionToken(name), Token.LeftParen, resultToken, Token.RightParen)
        } else {
            val last = base.tokens.lastOrNull()
            when {
                last is Token.NumberToken && last.raw == "0" && base.tokens.size == 1 ->
                    listOf(Token.FunctionToken(name), Token.LeftParen)
                last is Token.NumberToken || last is Token.ConstantToken ||
                    last is Token.RightParen || last is Token.FactorialToken ->
                    base.tokens + Token.OperatorToken(Operator.MULTIPLY) + Token.FunctionToken(name) + Token.LeftParen
                else -> base.tokens + Token.FunctionToken(name) + Token.LeftParen
            }
        }
        return base.copy(tokens = tokens, isResultDisplayed = false, error = null)
    }

    fun onConstant(state: CalculatorState, symbol: String): CalculatorState {
        val value = when (symbol) {
            "π" -> piValue
            "e" -> eValue
            else -> BigDecimal.valueOf(Random.nextDouble())
        }
        val token = if (symbol == "Rand") {
            Token.NumberToken(NumberFormatter.toPlainTokenString(value.round(MathContext(8, RoundingMode.HALF_UP))))
        } else {
            Token.ConstantToken(symbol, value)
        }
        if (state.error != null || state.isResultDisplayed) {
            return state.copy(
                tokens = listOf(token),
                previousExpression = "",
                isResultDisplayed = false,
                error = null
            )
        }
        val last = state.tokens.lastOrNull()
        val updated = when {
            last is Token.NumberToken && last.raw == "0" && state.tokens.size == 1 -> listOf(token)
            last is Token.NumberToken || last is Token.ConstantToken ||
                last is Token.RightParen || last is Token.FactorialToken ->
                state.tokens + Token.OperatorToken(Operator.MULTIPLY) + token
            else -> state.tokens + token
        }
        return state.copy(tokens = updated)
    }

    fun onUnaryTransform(state: CalculatorState, type: String): CalculatorState {
        if (state.error != null) return state
        val evaluated = ExpressionEvaluator.evaluate(state.tokens, state.useRadians)
        if (evaluated !is EvaluationResult.Success) return state
        val v = evaluated.value
        val result = try {
            when (type) {
                "square" -> v.multiply(v, percentContext)
                "cube" -> v.multiply(v, percentContext).multiply(v, percentContext)
                "reciprocal" -> {
                    if (v.compareTo(BigDecimal.ZERO) == 0) {
                        return state.copy(error = CalculatorError.DivisionByZero)
                    }
                    BigDecimal.ONE.divide(v, percentContext)
                }
                else -> v
            }
        } catch (_: ArithmeticException) {
            return state.copy(error = CalculatorError.Overflow)
        }
        return state.copy(
            tokens = listOf(Token.NumberToken(NumberFormatter.toPlainTokenString(result))),
            previousExpression = "${state.displayExpression} →",
            isResultDisplayed = true,
            error = null
        )
    }

    fun onFactorial(state: CalculatorState): CalculatorState {
        if (state.error != null) return state
        val last = state.tokens.lastOrNull() ?: return state
        if (last is Token.OperatorToken || last is Token.LeftParen || last is Token.FunctionToken) return state
        return state.copy(
            tokens = state.tokens + Token.FactorialToken,
            isResultDisplayed = false
        )
    }

    fun onScientificNotation(state: CalculatorState): CalculatorState {
        if (state.error != null || state.isResultDisplayed) return state
        val last = state.tokens.lastOrNull() as? Token.NumberToken ?: return state
        if (last.raw.contains('E', ignoreCase = true)) return state
        return state.copy(
            tokens = state.tokens.dropLast(1) + Token.NumberToken("${last.raw}E")
        )
    }

    // --- Memory operations ---

    fun onMemoryClear(state: CalculatorState): CalculatorState =
        state.copy(memoryValue = BigDecimal.ZERO, hasMemory = false)

    fun onMemoryAdd(state: CalculatorState): CalculatorState {
        val current = ExpressionEvaluator.evaluate(state.tokens, state.useRadians)
        if (current !is EvaluationResult.Success) return state
        val updated = state.memoryValue.add(current.value, percentContext)
        return state.copy(memoryValue = updated, hasMemory = updated.compareTo(BigDecimal.ZERO) != 0)
    }

    fun onMemorySubtract(state: CalculatorState): CalculatorState {
        val current = ExpressionEvaluator.evaluate(state.tokens, state.useRadians)
        if (current !is EvaluationResult.Success) return state
        val updated = state.memoryValue.subtract(current.value, percentContext)
        return state.copy(memoryValue = updated, hasMemory = updated.compareTo(BigDecimal.ZERO) != 0)
    }

    fun onMemoryRecall(state: CalculatorState): CalculatorState {
        if (!state.hasMemory) return state
        val memStr = NumberFormatter.toPlainTokenString(state.memoryValue)
        if (state.error != null || state.isResultDisplayed) {
            return state.copy(
                tokens = listOf(Token.NumberToken(memStr)),
                previousExpression = "",
                isResultDisplayed = false,
                error = null
            )
        }
        val last = state.tokens.lastOrNull()
        val updated = if (last is Token.NumberToken && last.raw == "0" && state.tokens.size == 1) {
            listOf(Token.NumberToken(memStr))
        } else if (last is Token.OperatorToken || last is Token.LeftParen) {
            state.tokens + Token.NumberToken(memStr)
        } else {
            state.tokens.dropLast(1) + Token.NumberToken(memStr)
        }
        return state.copy(tokens = updated, isResultDisplayed = false)
    }

    fun onRecallValue(state: CalculatorState, rawValue: String): CalculatorState {
        val sanitized = rawValue.replace(",", "").replace("−", "-")
        if (sanitized.toBigDecimalOrNull() == null) return state
        return state.copy(
            tokens = listOf(Token.NumberToken(sanitized)),
            previousExpression = "",
            isResultDisplayed = false,
            error = null
        )
    }

    fun onEquals(state: CalculatorState): Pair<CalculatorState, HistoryEntry?> {
        if (state.error != null || state.tokens.isEmpty()) return state to null

        val cleanedTokens = state.tokens.map { token ->
            if (token is Token.NumberToken) Token.NumberToken(stripTrailingDecimalPoint(token.raw)) else token
        }
        val expressionSummary = state.displayExpression

        return when (val result = ExpressionEvaluator.evaluate(cleanedTokens, state.useRadians)) {
            is EvaluationResult.Success -> {
                val plain = NumberFormatter.toPlainTokenString(result.value)
                val formatted = NumberFormatter.formatBigDecimal(result.value)
                val hasMeaningfulExpr = cleanedTokens.size > 1
                val nextState = state.copy(
                    tokens = listOf(Token.NumberToken(plain)),
                    previousExpression = if (hasMeaningfulExpr) "$expressionSummary =" else "",
                    isResultDisplayed = true,
                    error = null
                )
                val historyEntry = if (hasMeaningfulExpr) {
                    HistoryEntry(
                        expression = expressionSummary,
                        result = formatted,
                        rawResult = plain,
                        dateGroup = todayDateGroup()
                    )
                } else {
                    null
                }
                nextState to historyEntry
            }
            is EvaluationResult.Failure -> {
                state.copy(
                    tokens = listOf(Token.NumberToken("0")),
                    previousExpression = expressionSummary,
                    isResultDisplayed = false,
                    error = result.error
                ) to null
            }
        }
    }

    private fun stripTrailingDecimalPoint(raw: String): String =
        if (raw.endsWith('.')) raw.dropLast(1).ifEmpty { "0" } else raw

    private fun todayDateGroup(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d.%02d.%02d".format(y, m, d)
    }
}
