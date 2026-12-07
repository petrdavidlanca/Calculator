package com.example.calculator.packages.converter

import com.example.calculator.domain.CalculatorEvaluator
import java.math.BigDecimal
import java.math.RoundingMode

enum class ConversionCategory(val label: String) {
    CURRENCY("Currency"),
    LENGTH("Length"),
    MASS("Mass"),
    TEMPERATURE("Temp"),
    AREA("Area"),
    VOLUME("Volume"),
    SPEED("Speed")
}

data class ConversionUnit(
    val id: String,
    val symbol: String,
    val name: String,
    val toBaseFactor: Double
)

object UnitConverter {

    private val unitsByCategory: Map<ConversionCategory, List<ConversionUnit>> = mapOf(
        // Approximate offline reference rates relative to 1 USD (base = USD)
        ConversionCategory.CURRENCY to listOf(
            ConversionUnit("USD", "USD", "US Dollar ($)", 1.0),
            ConversionUnit("EUR", "EUR", "Euro (€)", 1.08),
            ConversionUnit("GBP", "GBP", "British Pound (£)", 1.27),
            ConversionUnit("CZK", "CZK", "Czech Koruna (Kč)", 0.043),
            ConversionUnit("CHF", "CHF", "Swiss Franc (CHF)", 1.13),
            ConversionUnit("JPY", "JPY", "Japanese Yen (¥)", 0.0066),
            ConversionUnit("CAD", "CAD", "Canadian Dollar (CA$)", 0.72),
            ConversionUnit("AUD", "AUD", "Australian Dollar (A$)", 0.65),
            ConversionUnit("PLN", "PLN", "Polish Złoty (zł)", 0.25),
            ConversionUnit("CNY", "CNY", "Chinese Yuan (¥)", 0.14)
        ),
        // Base = meter
        ConversionCategory.LENGTH to listOf(
            ConversionUnit("mm", "mm", "Millimeter", 0.001),
            ConversionUnit("cm", "cm", "Centimeter", 0.01),
            ConversionUnit("m", "m", "Meter", 1.0),
            ConversionUnit("km", "km", "Kilometer", 1000.0),
            ConversionUnit("in", "in", "Inch", 0.0254),
            ConversionUnit("ft", "ft", "Foot", 0.3048),
            ConversionUnit("yd", "yd", "Yard", 0.9144),
            ConversionUnit("mi", "mi", "Mile", 1609.344)
        ),
        // Base = kilogram
        ConversionCategory.MASS to listOf(
            ConversionUnit("mg", "mg", "Milligram", 0.000001),
            ConversionUnit("g", "g", "Gram", 0.001),
            ConversionUnit("kg", "kg", "Kilogram", 1.0),
            ConversionUnit("t", "t", "Metric Ton", 1000.0),
            ConversionUnit("oz", "oz", "Ounce", 0.028349523125),
            ConversionUnit("lb", "lb", "Pound", 0.45359237)
        ),
        // Special non-linear conversion
        ConversionCategory.TEMPERATURE to listOf(
            ConversionUnit("C", "°C", "Celsius", 1.0),
            ConversionUnit("F", "°F", "Fahrenheit", 1.0),
            ConversionUnit("K", "K", "Kelvin", 1.0)
        ),
        // Base = square meter
        ConversionCategory.AREA to listOf(
            ConversionUnit("cm2", "cm²", "Square Centimeter", 0.0001),
            ConversionUnit("m2", "m²", "Square Meter", 1.0),
            ConversionUnit("ha", "ha", "Hectare", 10000.0),
            ConversionUnit("km2", "km²", "Square Kilometer", 1000000.0),
            ConversionUnit("ft2", "ft²", "Square Foot", 0.09290304),
            ConversionUnit("ac", "ac", "Acre", 4046.8564224)
        ),
        // Base = liter
        ConversionCategory.VOLUME to listOf(
            ConversionUnit("mL", "mL", "Milliliter", 0.001),
            ConversionUnit("L", "L", "Liter", 1.0),
            ConversionUnit("m3", "m³", "Cubic Meter", 1000.0),
            ConversionUnit("floz", "fl oz", "US Fluid Ounce", 0.0295735295625),
            ConversionUnit("cup", "cup", "US Cup", 0.2365882365),
            ConversionUnit("gal", "gal", "US Gallon", 3.785411784)
        ),
        // Base = meters per second
        ConversionCategory.SPEED to listOf(
            ConversionUnit("ms", "m/s", "Meters per second", 1.0),
            ConversionUnit("kmh", "km/h", "Kilometers per hour", 1.0 / 3.6),
            ConversionUnit("mph", "mph", "Miles per hour", 0.44704),
            ConversionUnit("kn", "kn", "Knot", 0.5144444444444445)
        )
    )

    fun unitsFor(
        category: ConversionCategory,
        usdToCurrencyRates: Map<String, Double> = emptyMap()
    ): List<ConversionUnit> {
        val defaults = unitsByCategory[category].orEmpty()
        if (category != ConversionCategory.CURRENCY || usdToCurrencyRates.isEmpty()) {
            return defaults
        }
        return defaults.map { unit ->
            val perUsd = usdToCurrencyRates[unit.id]
            if (perUsd != null && perUsd > 0.0) {
                unit.copy(toBaseFactor = 1.0 / perUsd)
            } else {
                unit
            }
        }
    }

    fun convert(
        amountStr: String,
        from: ConversionUnit,
        to: ConversionUnit,
        category: ConversionCategory
    ): Result<String> {
        val cleaned = amountStr.trim()
        if (cleaned.isEmpty() || cleaned == "-" || cleaned == ".") {
            return Result.success("0")
        }

        val value = cleaned.toDoubleOrNull()
            ?: return Result.failure(IllegalArgumentException("Invalid number"))

        val converted = if (category == ConversionCategory.TEMPERATURE) {
            convertTemperature(value, from.id, to.id)
        } else {
            if (from.id == to.id) {
                value
            } else {
                val baseValue = value * from.toBaseFactor
                baseValue / to.toBaseFactor
            }
        }

        if (converted.isNaN() || converted.isInfinite()) {
            return Result.failure(ArithmeticException("Overflow"))
        }

        val scale = if (category == ConversionCategory.CURRENCY) 4 else 6
        val bd = BigDecimal.valueOf(converted).setScale(scale, RoundingMode.HALF_UP)
        return Result.success(CalculatorEvaluator.format(bd))
    }

    private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
        if (fromId == toId) return value
        val celsius = when (fromId) {
            "C" -> value
            "F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }
        return when (toId) {
            "C" -> celsius
            "F" -> celsius * 9.0 / 5.0 + 32.0
            "K" -> celsius + 273.15
            else -> celsius
        }
    }
}
