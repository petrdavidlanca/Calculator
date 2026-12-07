package com.example.calculator

import com.example.calculator.packages.PackageRegistry
import com.example.calculator.packages.common.MathExpressionParser
import com.example.calculator.packages.developer.BitWidth
import com.example.calculator.packages.developer.BitwiseOp
import com.example.calculator.packages.developer.DeveloperEngines
import com.example.calculator.packages.developer.NumberBase
import com.example.calculator.packages.developer.ResistorColor
import com.example.calculator.packages.input.InputEngines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeveloperAndInputEnginesTest {

    @Test
    fun programmerMode_baseConversionsAndBitwiseOps() {
        assertEquals("FF", DeveloperEngines.formatInBase(255L, NumberBase.HEX, BitWidth.BIT8))
        assertEquals("11111111", DeveloperEngines.formatInBase(255L, NumberBase.BIN, BitWidth.BIT8))
        assertEquals(0x0FL, DeveloperEngines.applyBitwise(0xFFL, 0x0FL, BitwiseOp.AND, BitWidth.BIT8))
        assertEquals(0xF0L, DeveloperEngines.bitwiseNot(0x0FL, BitWidth.BIT8))
    }

    @Test
    fun dataBandwidthColorAndElectronics_computeCorrectly() {
        val gb = DeveloperEngines.dataUnits.first { it.id == "GB" }
        val mb = DeveloperEngines.dataUnits.first { it.id == "MB" }
        assertEquals(1000.0, DeveloperEngines.convertData(1.0, gb, mb), 1e-6)

        val secs = DeveloperEngines.estimateTransferSeconds(100_000_000.0, 100.0).getOrThrow()
        assertEquals(8.0, secs, 1e-6)

        assertEquals("#FF0000", DeveloperEngines.rgbToHex(255, 0, 0))
        assertEquals(Triple(255, 0, 0), DeveloperEngines.hexToRgb("#FF0000"))
        assertEquals(21.0, DeveloperEngines.contrastRatio(Triple(255, 255, 255), Triple(0, 0, 0)), 0.01)

        val ratio = DeveloperEngines.aspectRatio(1920, 1080, 1280.0).getOrThrow()
        assertEquals(16L, ratio.ratioW)
        assertEquals(9L, ratio.ratioH)
        assertEquals(720.0, ratio.scaledOther, 1e-6)

        val ohm = DeveloperEngines.solveOhmsLaw(v = 12.0, i = null, r = 240.0, p = null).getOrThrow()
        assertEquals(0.05, ohm.current, 1e-6)
        assertEquals(0.6, ohm.power, 1e-6)

        val (resOhms, tol) = DeveloperEngines.decodeResistor4Band(
            ResistorColor.RED, ResistorColor.VIOLET, ResistorColor.ORANGE, ResistorColor.GOLD
        )
        assertEquals(27_000.0, resOhms, 1e-6)
        assertEquals(5.0, tol, 1e-6)
    }

    @Test
    fun notepadAndSpokenMath_evaluateEndToEnd() {
        val note = """
            # Test
            A = 100
            B = A * 2 + 50
            B / 5
        """.trimIndent()
        val eval = InputEngines.evaluateNotepad(note)
        assertEquals(3, eval.lines.size)
        assertEquals(50.0, eval.lastValue!!, 1e-9)

        val expr1 = InputEngines.parseSpokenMath("twenty five plus three times four")
        assertEquals(37.0, MathExpressionParser.evaluate(expr1).getOrThrow(), 1e-9)

        val expr2 = InputEngines.parseSpokenMath("square root of 144")
        assertEquals(12.0, MathExpressionParser.evaluate(expr2).getOrThrow(), 1e-9)

        val expr3 = InputEngines.parseSpokenMath("two to the power of eight")
        assertEquals(256.0, MathExpressionParser.evaluate(expr3).getOrThrow(), 1e-9)
    }

    @Test
    fun packageRegistry_all23PackagesAreImplementedAndOnlyConverterInstalledByDefault() {
        assertEquals(23, PackageRegistry.allPackages.size)
        assertTrue(PackageRegistry.allPackages.all { it.isImplemented })
        val defaultInstalled = PackageRegistry.allPackages.filter { it.defaultInstalled }
        assertEquals(1, defaultInstalled.size)
        assertEquals("metric_currency_converter", defaultInstalled.first().id)
    }
}
