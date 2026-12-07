package com.example.calculator

import com.example.calculator.packages.converter.ConversionCategory
import com.example.calculator.packages.converter.ExchangeRateService
import com.example.calculator.packages.converter.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConverterTest {

    @Test
    fun lengthConversion_convertsMetricAndImperialAccurately() {
        val units = UnitConverter.unitsFor(ConversionCategory.LENGTH)
        val meter = units.first { it.id == "m" }
        val kilometer = units.first { it.id == "km" }
        val inch = units.first { it.id == "in" }
        val cm = units.first { it.id == "cm" }

        assertEquals("1", UnitConverter.convert("1000", meter, kilometer, ConversionCategory.LENGTH).getOrThrow())
        assertEquals("2.54", UnitConverter.convert("1", inch, cm, ConversionCategory.LENGTH).getOrThrow())
    }

    @Test
    fun massConversion_convertsKilogramsToGrams() {
        val units = UnitConverter.unitsFor(ConversionCategory.MASS)
        val kg = units.first { it.id == "kg" }
        val g = units.first { it.id == "g" }

        assertEquals("2500", UnitConverter.convert("2.5", kg, g, ConversionCategory.MASS).getOrThrow())
    }

    @Test
    fun temperatureConversion_handlesCelsiusFahrenheitKelvin() {
        val units = UnitConverter.unitsFor(ConversionCategory.TEMPERATURE)
        val c = units.first { it.id == "C" }
        val f = units.first { it.id == "F" }
        val k = units.first { it.id == "K" }

        assertEquals("32", UnitConverter.convert("0", c, f, ConversionCategory.TEMPERATURE).getOrThrow())
        assertEquals("212", UnitConverter.convert("100", c, f, ConversionCategory.TEMPERATURE).getOrThrow())
        assertEquals("0", UnitConverter.convert("32", f, c, ConversionCategory.TEMPERATURE).getOrThrow())
        assertEquals("273.15", UnitConverter.convert("0", c, k, ConversionCategory.TEMPERATURE).getOrThrow())
    }

    @Test
    fun currencyConversion_convertsAndHandlesSameUnitIdentity() {
        val units = UnitConverter.unitsFor(ConversionCategory.CURRENCY)
        val usd = units.first { it.id == "USD" }
        val eur = units.first { it.id == "EUR" }

        assertEquals("50", UnitConverter.convert("50", usd, usd, ConversionCategory.CURRENCY).getOrThrow())
        assertEquals("108", UnitConverter.convert("100", eur, usd, ConversionCategory.CURRENCY).getOrThrow())
    }

    @Test
    fun invalidInput_returnsFailure() {
        val units = UnitConverter.unitsFor(ConversionCategory.LENGTH)
        val result = UnitConverter.convert("abc", units[0], units[1], ConversionCategory.LENGTH)
        assertTrue(result.isFailure)
    }

    @Test
    fun exchangeRateParser_parsesFrankfurterPayloadAndUpdatesCurrencyConversion() {
        val sampleJson = """
            {"amount":1.0,"base":"USD","date":"2026-12-07","rates":{"EUR":0.8,"CZK":20.0,"GBP":0.75}}
        """.trimIndent()

        val parsed = ExchangeRateService.parseRatesJson(sampleJson)
        assertTrue(parsed.isSuccess)
        val snapshot = parsed.getOrThrow()
        assertEquals("2026-12-07", snapshot.updatedLabel)
        assertEquals(0.8, snapshot.usdToCurrencyRates["EUR"]!!, 1e-6)
        assertEquals(20.0, snapshot.usdToCurrencyRates["CZK"]!!, 1e-6)

        val liveUnits = UnitConverter.unitsFor(ConversionCategory.CURRENCY, snapshot.usdToCurrencyRates)
        val usd = liveUnits.first { it.id == "USD" }
        val eur = liveUnits.first { it.id == "EUR" }
        val czk = liveUnits.first { it.id == "CZK" }

        // 100 USD -> 80 EUR
        assertEquals("80", UnitConverter.convert("100", usd, eur, ConversionCategory.CURRENCY).getOrThrow())
        // 80 EUR -> 2000 CZK
        assertEquals("2000", UnitConverter.convert("80", eur, czk, ConversionCategory.CURRENCY).getOrThrow())
    }

    @Test
    fun exchangeRateParser_rejectsMalformedPayload() {
        val result = ExchangeRateService.parseRatesJson("""{"error":"not found"}""")
        assertTrue(result.isFailure)
    }
}
