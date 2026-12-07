package com.example.calculator

import com.example.calculator.packages.common.MathExpressionParser
import com.example.calculator.packages.common.sanitizeNumberInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class MathExpressionParserTest {

    @Test
    fun arithmeticPrecedenceAndParentheses_evaluateAccurately() {
        assertEquals(14.0, MathExpressionParser.evaluate("2 + 3 * 4").getOrThrow(), 1e-9)
        assertEquals(20.0, MathExpressionParser.evaluate("(2 + 3) * 4").getOrThrow(), 1e-9)
        assertEquals(512.0, MathExpressionParser.evaluate("2^3^2").getOrThrow(), 1e-9)
        assertEquals(-9.0, MathExpressionParser.evaluate("-3^2").getOrThrow(), 1e-9)
    }

    @Test
    fun implicitMultiplicationVariablesAndFunctions_evaluateCorrectly() {
        assertEquals(10.0, MathExpressionParser.evaluate("2x + 4", mapOf("x" to 3.0)).getOrThrow(), 1e-9)
        assertEquals(12.0, MathExpressionParser.evaluate("sqrt(144)").getOrThrow(), 1e-9)
        assertEquals(1.0, MathExpressionParser.evaluate("sin(90)", useDegrees = true).getOrThrow(), 1e-9)
        assertEquals(20.0, MathExpressionParser.evaluate("2(3 + 7)").getOrThrow(), 1e-9)
    }

    @Test
    fun divisionByZeroAndBadSyntax_returnFailure() {
        assertTrue(MathExpressionParser.evaluate("5 / 0").isFailure)
        assertTrue(MathExpressionParser.evaluate("(2 + 3").isFailure)
        assertTrue(MathExpressionParser.evaluate("unknownVar + 1").isFailure)
    }

    @Test
    fun compiledExpressionAndNumberSanitizer_behaveCorrectly() {
        val compiled = MathExpressionParser.compile("x^2 + 2x + 1").getOrThrow()
        assertEquals(9.0, compiled.evaluate(mapOf("x" to 2.0)).getOrThrow(), 1e-9)
        assertEquals(16.0, compiled.evaluate(mapOf("x" to 3.0)).getOrThrow(), 1e-9)

        assertEquals("-123.45", sanitizeNumberInput("-12-3.4.5", allowNegative = true))
        assertEquals("123.45", sanitizeNumberInput("12-3.4.5", allowNegative = true))
        assertEquals("123.45", sanitizeNumberInput("-123.45", allowNegative = false))
    }

    @Test
    fun calculatorExtensions_factorialPercentSqrtAndAutoCloseParens() {
        assertEquals(120.0, MathExpressionParser.evaluate("5!").getOrThrow(), 1e-9)
        assertEquals(0.5, MathExpressionParser.evaluate("50%").getOrThrow(), 1e-9)
        assertEquals(30.0, MathExpressionParser.evaluate("200×15%").getOrThrow(), 1e-9)
        assertEquals(4.0, MathExpressionParser.evaluate("√(16", autoCloseParentheses = true).getOrThrow(), 1e-9)
        assertEquals(1.0, MathExpressionParser.evaluate("sin(90", useDegrees = true, autoCloseParentheses = true).getOrThrow(), 1e-9)
        assertEquals("0.3", MathExpressionParser.formatDouble(MathExpressionParser.evaluate("0.1+0.2").getOrThrow(), 10))
    }

    @Test
    fun periodicFractionDetection_identifiesRepeatingRationalsOnly() {
        assertEquals("1/3", MathExpressionParser.formatPeriodicFraction(1.0 / 3.0))
        assertEquals("2/3", MathExpressionParser.formatPeriodicFraction(2.0 / 3.0))
        assertEquals("-1/7", MathExpressionParser.formatPeriodicFraction(-1.0 / 7.0))
        assertEquals("1/6", MathExpressionParser.formatPeriodicFraction(1.0 / 6.0))
        assertEquals("4/3  (1 1/3)", MathExpressionParser.formatPeriodicFraction(4.0 / 3.0))

        // Terminating decimals, integers, and irrationals should NOT show periodic fractions
        assertNull(MathExpressionParser.formatPeriodicFraction(0.5))
        assertNull(MathExpressionParser.formatPeriodicFraction(0.25))
        assertNull(MathExpressionParser.formatPeriodicFraction(0.125))
        assertNull(MathExpressionParser.formatPeriodicFraction(5.0))
        assertNull(MathExpressionParser.formatPeriodicFraction(Math.PI))
        assertNull(MathExpressionParser.formatPeriodicFraction(sqrt(2.0)))
    }
}
