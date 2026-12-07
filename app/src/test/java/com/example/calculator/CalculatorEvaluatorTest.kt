package com.example.calculator

import com.example.calculator.domain.CalculatorEvaluator
import com.example.calculator.domain.CalculatorOperation
import com.example.calculator.domain.ScientificFunction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEvaluatorTest {

    @Test
    fun addition_withIntegers_calculatesCorrectly() {
        val result = CalculatorEvaluator.calculate("15", CalculatorOperation.Add, "27")
        assertTrue(result.isSuccess)
        assertEquals("42", result.getOrThrow())
    }

    @Test
    fun addition_withDecimals_preservesPrecisionWithoutFloatingPointErrors() {
        // 0.1 + 0.2 in standard IEEE-754 float gives 0.30000000000000004
        val result = CalculatorEvaluator.calculate("0.1", CalculatorOperation.Add, "0.2")
        assertTrue(result.isSuccess)
        assertEquals("0.3", result.getOrThrow())
    }

    @Test
    fun subtraction_producesPositiveAndNegativeResults() {
        val positive = CalculatorEvaluator.calculate("10", CalculatorOperation.Subtract, "3")
        assertEquals("7", positive.getOrThrow())

        val negative = CalculatorEvaluator.calculate("3", CalculatorOperation.Subtract, "10")
        assertEquals("-7", negative.getOrThrow())
    }

    @Test
    fun multiplication_formatsWithoutTrailingZeros() {
        val result = CalculatorEvaluator.calculate("2.5", CalculatorOperation.Multiply, "4")
        assertTrue(result.isSuccess)
        assertEquals("10", result.getOrThrow())
    }

    @Test
    fun division_normalCases_calculatesAccurately() {
        val result = CalculatorEvaluator.calculate("20", CalculatorOperation.Divide, "4")
        assertTrue(result.isSuccess)
        assertEquals("5", result.getOrThrow())

        val fractional = CalculatorEvaluator.calculate("1", CalculatorOperation.Divide, "3")
        assertTrue(fractional.isSuccess)
        assertEquals("0.3333333333", fractional.getOrThrow())
    }

    @Test
    fun division_byZero_returnsFailureWithDescriptiveMessage() {
        val result = CalculatorEvaluator.calculate("42", CalculatorOperation.Divide, "0")
        assertTrue(result.isFailure)
        assertEquals("Cannot divide by 0", result.exceptionOrNull()?.message)
    }

    @Test
    fun toggleSign_invertsNumbersCorrectly() {
        assertEquals("-15", CalculatorEvaluator.toggleSign("15"))
        assertEquals("15", CalculatorEvaluator.toggleSign("-15"))
        assertEquals("0", CalculatorEvaluator.toggleSign("0"))
    }

    @Test
    fun calculatePercent_standalone_dividesByHundred() {
        val result = CalculatorEvaluator.calculatePercent("50", null, "")
        assertTrue(result.isSuccess)
        assertEquals("0.5", result.getOrThrow())
    }

    @Test
    fun calculatePercent_withAdditiveBase_scalesRelativeToBase() {
        // In 200 + 15%, 15% of 200 is 30
        val result = CalculatorEvaluator.calculatePercent("200", CalculatorOperation.Add, "15")
        assertTrue(result.isSuccess)
        assertEquals("30", result.getOrThrow())
    }

    @Test
    fun power_calculatesExponentCorrectly() {
        val result = CalculatorEvaluator.calculate("2", CalculatorOperation.Power, "8")
        assertTrue(result.isSuccess)
        assertEquals("256", result.getOrThrow())
    }

    @Test
    fun scientificFunctions_trigInDegrees_handlesExactAngles() {
        assertEquals("1", CalculatorEvaluator.evaluateScientific("90", ScientificFunction.Sin, isDegreeMode = true).getOrThrow())
        assertEquals("0", CalculatorEvaluator.evaluateScientific("90", ScientificFunction.Cos, isDegreeMode = true).getOrThrow())
        assertTrue(CalculatorEvaluator.evaluateScientific("90", ScientificFunction.Tan, isDegreeMode = true).isFailure)
    }

    @Test
    fun scientificFunctions_sqrtSquareLogFactorialReciprocal_calculateAccurately() {
        assertEquals("4", CalculatorEvaluator.evaluateScientific("16", ScientificFunction.Sqrt).getOrThrow())
        assertTrue(CalculatorEvaluator.evaluateScientific("-4", ScientificFunction.Sqrt).isFailure)
        assertEquals("25", CalculatorEvaluator.evaluateScientific("5", ScientificFunction.Square).getOrThrow())
        assertEquals("0.25", CalculatorEvaluator.evaluateScientific("4", ScientificFunction.Reciprocal).getOrThrow())
        assertEquals("2", CalculatorEvaluator.evaluateScientific("100", ScientificFunction.Log10).getOrThrow())
        assertEquals("0", CalculatorEvaluator.evaluateScientific("1", ScientificFunction.Ln).getOrThrow())
        assertEquals("120", CalculatorEvaluator.evaluateScientific("5", ScientificFunction.Factorial).getOrThrow())
        assertTrue(CalculatorEvaluator.evaluateScientific("1000000000000", ScientificFunction.Factorial).isFailure)
        assertEquals("0", CalculatorEvaluator.toggleSign("-0"))
    }
}
