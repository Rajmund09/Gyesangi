package com.calibre.calculator.domain.calculator

import java.math.BigDecimal

sealed interface Token {
    data class NumberToken(val raw: String) : Token {
        fun toBigDecimal(): BigDecimal = raw.toBigDecimal()
    }

    data class OperatorToken(val operator: Operator) : Token
    data object LeftParen : Token
    data object RightParen : Token
    data class FunctionToken(val name: String) : Token
    data object FactorialToken : Token
    data class ConstantToken(val symbol: String, val value: BigDecimal) : Token
}
