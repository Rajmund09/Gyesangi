package com.calibre.calculator.domain.calculator

sealed class CalculatorError {
    data object DivisionByZero : CalculatorError()
    data object InvalidExpression : CalculatorError()
    data object Overflow : CalculatorError()
}
