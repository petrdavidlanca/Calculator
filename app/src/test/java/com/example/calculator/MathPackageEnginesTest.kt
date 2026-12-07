package com.example.calculator

import com.example.calculator.packages.math.MathPackageEngines
import com.example.calculator.packages.math.Rational
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger

class MathPackageEnginesTest {

    @Test
    fun geometry_2dAnd3dShapes_calculateAccurately() {
        val rect = MathPackageEngines.rectangle(3.0, 4.0).getOrThrow()
        assertEquals(12.0, rect.primaryValue, 1e-6)
        assertEquals(14.0, rect.secondaryValue, 1e-6)

        val tri = MathPackageEngines.rightTriangle(3.0, 4.0).getOrThrow()
        assertEquals(5.0, tri.primaryValue, 1e-6)
        assertEquals(6.0, tri.secondaryValue, 1e-6)

        val box = MathPackageEngines.box(2.0, 3.0, 4.0).getOrThrow()
        assertEquals(24.0, box.primaryValue, 1e-6)
        assertEquals(52.0, box.secondaryValue, 1e-6)
    }

    @Test
    fun equationSolver_linearQuadraticAndSystem2x2() {
        assertEquals(4.0, MathPackageEngines.solveLinear(2.0, -8.0).getOrThrow(), 1e-9)

        val realQuad = MathPackageEngines.solveQuadratic(1.0, -5.0, 6.0).getOrThrow()
        assertEquals(1.0, realQuad.discriminant, 1e-9)
        assertEquals(3.0, realQuad.primaryNumeric!!, 1e-9)

        val complexQuad = MathPackageEngines.solveQuadratic(1.0, 0.0, 4.0).getOrThrow()
        assertNull(complexQuad.primaryNumeric)
        assertTrue(complexQuad.rootSummary.contains("i"))

        val sys = MathPackageEngines.solveSystem2x2(2.0, 1.0, 7.0, 1.0, -1.0, 2.0).getOrThrow()
        assertEquals(3.0, sys.x, 1e-9)
        assertEquals(1.0, sys.y, 1e-9)
    }

    @Test
    fun matricesAndVectors_computeDeterminantInverseDotCross() {
        val m = arrayOf(doubleArrayOf(4.0, 7.0), doubleArrayOf(2.0, 6.0))
        assertEquals(10.0, MathPackageEngines.matrixDeterminant(m), 1e-9)
        val inv = MathPackageEngines.matrixInverse(m).getOrThrow()
        val prod = MathPackageEngines.matrixMul(m, inv)
        assertEquals(1.0, prod[0][0], 1e-9)
        assertEquals(0.0, prod[0][1], 1e-9)
        assertEquals(1.0, prod[1][1], 1e-9)

        // 3x3 inverse verification: A * A^-1 = I
        val m3 = arrayOf(
            doubleArrayOf(2.0, 1.0, 1.0),
            doubleArrayOf(1.0, 3.0, 2.0),
            doubleArrayOf(1.0, 0.0, 0.0)
        )
        val inv3 = MathPackageEngines.matrixInverse(m3).getOrThrow()
        val prod3 = MathPackageEngines.matrixMul(m3, inv3)
        for (r in 0..2) {
            for (c in 0..2) {
                assertEquals(if (r == c) 1.0 else 0.0, prod3[r][c], 1e-9)
            }
        }

        val u = doubleArrayOf(1.0, 0.0, 0.0)
        val v = doubleArrayOf(0.0, 1.0, 0.0)
        assertEquals(0.0, MathPackageEngines.vectorDot(u, v), 1e-9)
        assertEquals(90.0, MathPackageEngines.vectorAngleDegrees(u, v).getOrThrow(), 1e-6)
        val cross = MathPackageEngines.vectorCross(u, v)
        assertEquals(1.0, cross[2], 1e-9)
    }

    @Test
    fun statisticsCombinatoricsAndFractions_computeCorrectly() {
        val stats = MathPackageEngines.computeStatistics(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0)).getOrThrow()
        assertEquals(5.0, stats.mean, 1e-9)
        assertEquals(4.5, stats.median, 1e-9)
        assertEquals(2.0, stats.populationStdDev, 1e-9)

        assertEquals(BigInteger.valueOf(120), MathPackageEngines.combinations(10, 3).getOrThrow())
        assertEquals(BigInteger.valueOf(720), MathPackageEngines.permutations(10, 3).getOrThrow())

        val sum = Rational(BigInteger.valueOf(3), BigInteger.valueOf(4)) +
            Rational(BigInteger.valueOf(2), BigInteger.valueOf(3))
        assertEquals("17/12", sum.formatSimple())
        assertEquals("1 5/12", sum.formatMixed())

        assertEquals("3/8", MathPackageEngines.decimalToFraction(0.375).formatSimple())
        assertEquals(1080.0, MathPackageEngines.solveRatio(16.0, 9.0, 1920.0).getOrThrow(), 1e-9)
    }
}
