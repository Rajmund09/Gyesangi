package com.calibre.calculator.domain.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private val engine = CalculatorEngine()

    private fun CalculatorState.enterDigits(text: String): CalculatorState {
        var state = this
        for (ch in text) {
            state = if (ch == '.') engine.onDecimal(state) else engine.onDigit(state, ch)
        }
        return state
    }

    @Test
    fun operatorPrecedenceIsRespected() {
        var s = CalculatorState()
        s = s.enterDigits("2")
        s = engine.onOperator(s, Operator.ADD)
        s = s.enterDigits("3")
        s = engine.onOperator(s, Operator.MULTIPLY)
        s = s.enterDigits("4")
        val (next, entry) = engine.onEquals(s)

        assertEquals("14", next.displayExpression)
        assertEquals("2+3×4 =", next.previousExpression)
        assertNotNull(entry)
        assertNull(next.error)
    }

    @Test
    fun decimalAdditionAvoidsFloatingPointError() {
        var s = CalculatorState()
        s = s.enterDigits("0.1")
        s = engine.onOperator(s, Operator.ADD)
        s = s.enterDigits("0.2")
        val (next, _) = engine.onEquals(s)

        assertEquals("0.3", next.displayExpression)
    }

    @Test
    fun preventsLeadingZerosAndDuplicateDecimals() {
        var s = CalculatorState()
        s = s.enterDigits("007.2.5")
        assertEquals("7.25", s.displayExpression)
    }

    @Test
    fun replacesConsecutiveOperators() {
        var s = CalculatorState()
        s = s.enterDigits("8")
        s = engine.onOperator(s, Operator.ADD)
        s = engine.onOperator(s, Operator.MULTIPLY)
        s = s.enterDigits("5")
        val (next, _) = engine.onEquals(s)

        assertEquals("40", next.displayExpression)
    }

    @Test
    fun divisionByZeroReturnsGracefulError() {
        var s = CalculatorState()
        s = s.enterDigits("9")
        s = engine.onOperator(s, Operator.DIVIDE)
        s = s.enterDigits("0")
        val (errState, _) = engine.onEquals(s)

        assertEquals(CalculatorError.DivisionByZero, errState.error)

        val recovered = engine.onDigit(errState, '5')
        assertNull(recovered.error)
        assertEquals("5", recovered.displayExpression)
    }

    @Test
    fun percentAfterAddComputesPercentageOfLeftOperand() {
        var s = CalculatorState()
        s = s.enterDigits("200")
        s = engine.onOperator(s, Operator.ADD)
        s = s.enterDigits("10")
        s = engine.onPercent(s)
        val (next, _) = engine.onEquals(s)

        assertEquals("220", next.displayExpression)
    }

    @Test
    fun chainedCalculationsContinueFromPreviousResult() {
        var s = CalculatorState()
        s = s.enterDigits("5")
        s = engine.onOperator(s, Operator.ADD)
        s = s.enterDigits("3")
        s = engine.onEquals(s).first
        assertEquals("8", s.displayExpression)

        s = engine.onOperator(s, Operator.MULTIPLY)
        s = s.enterDigits("4")
        s = engine.onEquals(s).first
        assertEquals("32", s.displayExpression)
    }

    @Test
    fun toggleSignDeleteAndClearWorkCleanly() {
        var s = CalculatorState()
        s = s.enterDigits("42")
        s = engine.onToggleSign(s)
        assertEquals("−42", s.displayExpression)

        s = engine.onDelete(s)
        assertEquals("−4", s.displayExpression)

        s = engine.onDelete(s)
        assertEquals("0", s.displayExpression)

        s = engine.onClear(s)
        assertEquals("0", s.displayExpression)
        assertEquals("", s.previousExpression)
    }

    @Test
    fun memoryOperationsWorkProperly() {
        var s = CalculatorState().enterDigits("25")
        s = engine.onMemoryAdd(s)
        assertTrue(s.hasMemory)

        s = engine.onClear(s).enterDigits("5")
        s = engine.onMemorySubtract(s)
        s = engine.onClear(s)
        s = engine.onMemoryRecall(s)
        assertEquals("20", s.displayExpression)

        s = engine.onMemoryClear(s)
        assertTrue(!s.hasMemory)
    }

    @Test
    fun scientificFunctionsAndParenthesesEvaluateAccurately() {
        // (2 + 3)^2 = 25
        var s = CalculatorState()
        s = engine.onLeftParen(s)
        s = s.enterDigits("2")
        s = engine.onOperator(s, Operator.ADD)
        s = s.enterDigits("3")
        s = engine.onRightParen(s)
        s = engine.onOperator(s, Operator.POWER)
        s = s.enterDigits("2")
        assertEquals("25", engine.onEquals(s).first.displayExpression)

        // 5! = 120
        var f = CalculatorState().enterDigits("5")
        f = engine.onFactorial(f)
        assertEquals("120", engine.onEquals(f).first.displayExpression)

        // √(81) = 9
        var r = CalculatorState()
        r = engine.onFunction(r, "√")
        r = r.enterDigits("81")
        r = engine.onRightParen(r)
        assertEquals("9", engine.onEquals(r).first.displayExpression)
    }

    @Test
    fun largeNumberFormatsWithGroupingOrScientificNotation() {
        var s = CalculatorState().enterDigits("1000000")
        assertEquals("1,000,000", s.displayExpression)

        s = engine.onOperator(s, Operator.MULTIPLY)
        s = s.enterDigits("1000000")
        assertEquals("1e12", engine.onEquals(s).first.displayExpression)
    }
}
