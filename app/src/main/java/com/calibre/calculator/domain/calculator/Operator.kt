package com.calibre.calculator.domain.calculator

enum class Operator(
    val symbol: String,
    val precedence: Int,
    val isRightAssociative: Boolean = false
) {
    ADD(symbol = "+", precedence = 1),
    SUBTRACT(symbol = "−", precedence = 1),
    MULTIPLY(symbol = "×", precedence = 2),
    DIVIDE(symbol = "÷", precedence = 2),
    POWER(symbol = "^", precedence = 3, isRightAssociative = true);

    companion object {
        fun fromSymbol(symbol: String): Operator? = entries.firstOrNull { it.symbol == symbol }
    }
}
