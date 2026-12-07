package com.example.calculator.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object CalculatorEvaluator {

    private const val MAX_DECIMAL_PLACES = 10
    private const val MAX_DISPLAY_DIGITS = 12
    private const val TRIG_EPSILON = 1e-12
    private const val MAX_FACTORIAL = 100

    fun calculate(
        firstNumberStr: String,
        operation: CalculatorOperation,
        secondNumberStr: String
    ): Result<String> {
        return try {
            val num1 = BigDecimal(firstNumberStr)
            val num2 = BigDecimal(secondNumberStr)

            when (operation) {
                is CalculatorOperation.Add -> Result.success(format(num1.add(num2)))
                is CalculatorOperation.Subtract -> Result.success(format(num1.subtract(num2)))
                is CalculatorOperation.Multiply -> Result.success(format(num1.multiply(num2)))
                is CalculatorOperation.Divide -> {
                    if (num2.compareTo(BigDecimal.ZERO) == 0) {
                        return Result.failure(ArithmeticException("Cannot divide by 0"))
                    }
                    Result.success(format(num1.divide(num2, MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)))
                }
                is CalculatorOperation.Power -> {
                    val result = num1.toDouble().pow(num2.toDouble())
                    formatDouble(result)
                }
            }
        } catch (e: NumberFormatException) {
            Result.failure(IllegalArgumentException("Invalid number format"))
        } catch (e: ArithmeticException) {
            Result.failure(e)
        }
    }

    fun evaluateScientific(
        numberStr: String,
        function: ScientificFunction,
        isDegreeMode: Boolean = true
    ): Result<String> {
        return try {
            val target = numberStr.ifBlank { "0" }
            val bd = BigDecimal(target)
            val value = bd.toDouble()

            when (function) {
                ScientificFunction.Sin -> {
                    val radians = if (isDegreeMode) Math.toRadians(value) else value
                    val res = sin(radians)
                    formatDouble(if (abs(res) < TRIG_EPSILON) 0.0 else res)
                }
                ScientificFunction.Cos -> {
                    val radians = if (isDegreeMode) Math.toRadians(value) else value
                    val res = cos(radians)
                    formatDouble(if (abs(res) < TRIG_EPSILON) 0.0 else res)
                }
                ScientificFunction.Tan -> {
                    val radians = if (isDegreeMode) Math.toRadians(value) else value
                    if (abs(cos(radians)) < TRIG_EPSILON) {
                        return Result.failure(ArithmeticException("Undefined"))
                    }
                    val res = tan(radians)
                    formatDouble(if (abs(res) < TRIG_EPSILON) 0.0 else res)
                }
                ScientificFunction.Sqrt -> {
                    if (value < 0.0) {
                        return Result.failure(ArithmeticException("Invalid input"))
                    }
                    formatDouble(sqrt(value))
                }
                ScientificFunction.Square -> {
                    Result.success(format(bd.multiply(bd)))
                }
                ScientificFunction.Reciprocal -> {
                    if (bd.compareTo(BigDecimal.ZERO) == 0) {
                        return Result.failure(ArithmeticException("Cannot divide by 0"))
                    }
                    Result.success(format(BigDecimal.ONE.divide(bd, MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)))
                }
                ScientificFunction.Ln -> {
                    if (value <= 0.0) {
                        return Result.failure(ArithmeticException("Invalid input"))
                    }
                    formatDouble(ln(value))
                }
                ScientificFunction.Log10 -> {
                    if (value <= 0.0) {
                        return Result.failure(ArithmeticException("Invalid input"))
                    }
                    formatDouble(log10(value))
                }
                ScientificFunction.Factorial -> {
                    val stripped = bd.stripTrailingZeros()
                    if (stripped < BigDecimal.ZERO || stripped.scale() > 0) {
                        return Result.failure(ArithmeticException("Invalid input"))
                    }
                    if (stripped > BigDecimal.valueOf(MAX_FACTORIAL.toLong())) {
                        return Result.failure(ArithmeticException("Overflow"))
                    }
                    val n = stripped.intValueExact()
                    var acc = BigDecimal.ONE
                    for (i in 2..n) {
                        acc = acc.multiply(BigDecimal.valueOf(i.toLong()))
                    }
                    Result.success(format(acc))
                }
            }
        } catch (e: NumberFormatException) {
            Result.failure(IllegalArgumentException("Invalid number format"))
        } catch (e: ArithmeticException) {
            Result.failure(e)
        }
    }

    fun formatConstant(constant: ScientificConstant): String {
        return formatDouble(constant.value).getOrDefault(constant.value.toString())
    }

    fun calculatePercent(
        firstNumberStr: String,
        operation: CalculatorOperation?,
        secondNumberStr: String
    ): Result<String> {
        return try {
            if (operation != null && secondNumberStr.isNotBlank()) {
                val base = BigDecimal(firstNumberStr)
                val percent = BigDecimal(secondNumberStr)
                val fraction = percent.divide(BigDecimal(100), MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)

                val result = when (operation) {
                    is CalculatorOperation.Add, is CalculatorOperation.Subtract -> {
                        base.multiply(fraction)
                    }
                    is CalculatorOperation.Multiply,
                    is CalculatorOperation.Divide,
                    is CalculatorOperation.Power -> {
                        fraction
                    }
                }
                Result.success(format(result))
            } else {
                val target = if (firstNumberStr.isNotBlank()) firstNumberStr else "0"
                val num = BigDecimal(target)
                val result = num.divide(BigDecimal(100), MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)
                Result.success(format(result))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun toggleSign(numberStr: String): String {
        if (numberStr.isBlank() || numberStr == "0" || numberStr == "-0") return "0"
        return if (numberStr.startsWith("-")) {
            numberStr.substring(1)
        } else {
            "-$numberStr"
        }
    }

    private fun formatDouble(value: Double): Result<String> {
        if (value.isNaN()) {
            return Result.failure(ArithmeticException("Invalid input"))
        }
        if (value.isInfinite()) {
            return Result.failure(ArithmeticException("Overflow"))
        }
        if (value == 0.0) {
            return Result.success("0")
        }
        val bd = BigDecimal.valueOf(value).setScale(MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)
        return Result.success(format(bd))
    }

    fun format(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return "0"
        }
        val stripped = value.stripTrailingZeros()
        val plainString = stripped.toPlainString()

        return if (plainString.length > MAX_DISPLAY_DIGITS &&
            (stripped.abs() >= BigDecimal("10000000000") || stripped.abs() < BigDecimal("0.000001"))
        ) {
            String.format(Locale.US, "%.4e", stripped).replace("e+", "e")
        } else {
            plainString
        }
    }
}
