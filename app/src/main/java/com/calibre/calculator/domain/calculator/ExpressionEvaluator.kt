package com.calibre.calculator.domain.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

sealed interface EvaluationResult {
    data class Success(val value: BigDecimal) : EvaluationResult
    data class Failure(val error: CalculatorError) : EvaluationResult
}

/**
 * Evaluates structured arithmetic & scientific expressions using Dijkstra's
 * Shunting-Yard algorithm with [BigDecimal] precision for core arithmetic and
 * [Double] fallback for transcendental scientific functions.
 */
object ExpressionEvaluator {

    private val mathContext = MathContext(16, RoundingMode.HALF_UP)
    private val maxMagnitude = BigDecimal("1E100")

    fun evaluate(tokens: List<Token>, useRadians: Boolean = false): EvaluationResult {
        if (tokens.isEmpty()) return EvaluationResult.Success(BigDecimal.ZERO)

        val cleaned = autoBalanceAndTrim(tokens)
        if (cleaned.isEmpty()) return EvaluationResult.Success(BigDecimal.ZERO)

        val postfix = toPostfix(cleaned)
            ?: return EvaluationResult.Failure(CalculatorError.InvalidExpression)
        return evaluatePostfix(postfix, useRadians)
    }

    private fun autoBalanceAndTrim(tokens: List<Token>): List<Token> {
        val result = tokens.toMutableList()
        while (result.isNotEmpty()) {
            val last = result.last()
            if (last is Token.OperatorToken || last is Token.FunctionToken || last is Token.LeftParen) {
                result.removeAt(result.lastIndex)
            } else {
                break
            }
        }
        var openCount = 0
        for (t in result) {
            when (t) {
                is Token.LeftParen -> openCount++
                is Token.RightParen -> if (openCount > 0) openCount--
                else -> Unit
            }
        }
        repeat(openCount) { result.add(Token.RightParen) }
        return result
    }

    private fun toPostfix(tokens: List<Token>): List<Token>? {
        val output = mutableListOf<Token>()
        val stack = ArrayDeque<Token>()

        for (token in tokens) {
            when (token) {
                is Token.NumberToken -> {
                    if (token.raw.toBigDecimalOrNull() == null) return null
                    output.add(token)
                }
                is Token.ConstantToken -> output.add(token)
                is Token.FactorialToken -> output.add(token)
                is Token.FunctionToken -> stack.addLast(token)
                is Token.LeftParen -> stack.addLast(token)
                is Token.RightParen -> {
                    while (stack.isNotEmpty() && stack.last() !is Token.LeftParen) {
                        output.add(stack.removeLast())
                    }
                    if (stack.isEmpty()) return null
                    stack.removeLast() // pop '('
                    if (stack.isNotEmpty() && stack.last() is Token.FunctionToken) {
                        output.add(stack.removeLast())
                    }
                }
                is Token.OperatorToken -> {
                    while (stack.isNotEmpty()) {
                        val top = stack.last()
                        if (top is Token.OperatorToken &&
                            ((!token.operator.isRightAssociative && top.operator.precedence >= token.operator.precedence) ||
                                (token.operator.isRightAssociative && top.operator.precedence > token.operator.precedence))
                        ) {
                            output.add(stack.removeLast())
                        } else if (top is Token.FunctionToken) {
                            output.add(stack.removeLast())
                        } else {
                            break
                        }
                    }
                    stack.addLast(token)
                }
            }
        }

        while (stack.isNotEmpty()) {
            val top = stack.removeLast()
            if (top is Token.LeftParen || top is Token.RightParen) return null
            output.add(top)
        }
        return output
    }

    private fun evaluatePostfix(postfix: List<Token>, useRadians: Boolean): EvaluationResult {
        val stack = ArrayDeque<BigDecimal>()

        for (token in postfix) {
            when (token) {
                is Token.NumberToken -> stack.addLast(token.toBigDecimal())
                is Token.ConstantToken -> stack.addLast(token.value)
                is Token.FactorialToken -> {
                    if (stack.isEmpty()) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                    val operand = stack.removeLast()
                    val fact = computeFactorial(operand) ?: return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                    if (fact.abs() > maxMagnitude) return EvaluationResult.Failure(CalculatorError.Overflow)
                    stack.addLast(fact)
                }
                is Token.FunctionToken -> {
                    if (stack.isEmpty()) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                    val operand = stack.removeLast()
                    val applied = applyFunction(token.name, operand, useRadians)
                    if (applied is EvaluationResult.Failure) return applied
                    val value = (applied as EvaluationResult.Success).value
                    if (value.abs() > maxMagnitude) return EvaluationResult.Failure(CalculatorError.Overflow)
                    stack.addLast(value)
                }
                is Token.OperatorToken -> {
                    if (stack.size < 2) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                    val right = stack.removeLast()
                    val left = stack.removeLast()
                    val result = applyOperator(left, right, token.operator)
                    if (result is EvaluationResult.Failure) return result
                    val value = (result as EvaluationResult.Success).value
                    if (value.abs() > maxMagnitude) return EvaluationResult.Failure(CalculatorError.Overflow)
                    stack.addLast(value)
                }
                Token.LeftParen, Token.RightParen -> return EvaluationResult.Failure(CalculatorError.InvalidExpression)
            }
        }

        if (stack.size != 1) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
        return EvaluationResult.Success(normalizeZero(stack.last()))
    }

    private fun applyOperator(
        left: BigDecimal,
        right: BigDecimal,
        operator: Operator
    ): EvaluationResult {
        return try {
            val result = when (operator) {
                Operator.ADD -> left.add(right, mathContext)
                Operator.SUBTRACT -> left.subtract(right, mathContext)
                Operator.MULTIPLY -> left.multiply(right, mathContext)
                Operator.DIVIDE -> {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        return EvaluationResult.Failure(CalculatorError.DivisionByZero)
                    }
                    left.divide(right, mathContext)
                }
                Operator.POWER -> {
                    val d = left.toDouble().pow(right.toDouble())
                    if (d.isNaN() || d.isInfinite()) {
                        return EvaluationResult.Failure(CalculatorError.Overflow)
                    }
                    BigDecimal(d, mathContext)
                }
            }
            EvaluationResult.Success(normalizeZero(result))
        } catch (_: ArithmeticException) {
            EvaluationResult.Failure(CalculatorError.Overflow)
        }
    }

    private fun applyFunction(name: String, value: BigDecimal, useRadians: Boolean): EvaluationResult {
        val x = value.toDouble()
        val angle = if (useRadians) x else Math.toRadians(x)
        val rawResult = when (name) {
            "sin" -> cleanTrig(sin(angle))
            "cos" -> cleanTrig(cos(angle))
            "tan" -> {
                val c = cos(angle)
                if (abs(c) < 1e-12) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                cleanTrig(sin(angle) / c)
            }
            "asin" -> {
                if (x < -1.0 || x > 1.0) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                val r = asin(x)
                if (useRadians) r else Math.toDegrees(r)
            }
            "acos" -> {
                if (x < -1.0 || x > 1.0) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                val r = acos(x)
                if (useRadians) r else Math.toDegrees(r)
            }
            "atan" -> {
                val r = atan(x)
                if (useRadians) r else Math.toDegrees(r)
            }
            "sinh" -> sinh(x)
            "cosh" -> cosh(x)
            "tanh" -> tanh(x)
            "ln" -> {
                if (x <= 0.0) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                ln(x)
            }
            "lg" -> {
                if (x <= 0.0) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                log10(x)
            }
            "√" -> {
                if (x < 0.0) return EvaluationResult.Failure(CalculatorError.InvalidExpression)
                sqrt(x)
            }
            "∛" -> cbrt(x)
            "e^" -> exp(x)
            "10^" -> 10.0.pow(x)
            else -> return EvaluationResult.Failure(CalculatorError.InvalidExpression)
        }
        if (rawResult.isNaN() || rawResult.isInfinite()) {
            return EvaluationResult.Failure(CalculatorError.Overflow)
        }
        return EvaluationResult.Success(normalizeZero(BigDecimal(rawResult, mathContext)))
    }

    private fun cleanTrig(v: Double): Double = if (abs(v) < 1e-12) 0.0 else v

    private fun computeFactorial(value: BigDecimal): BigDecimal? {
        val stripped = normalizeZero(value)
        if (stripped.scale() > 0 || stripped < BigDecimal.ZERO) return null
        val n = try {
            stripped.intValueExact()
        } catch (_: ArithmeticException) {
            return null
        }
        if (n > 69) return null
        var acc = BigDecimal.ONE
        for (i in 2..n) {
            acc = acc.multiply(BigDecimal(i), mathContext)
        }
        return acc
    }

    fun normalizeZero(value: BigDecimal): BigDecimal {
        if (value.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO
        return value.stripTrailingZeros()
    }
}
