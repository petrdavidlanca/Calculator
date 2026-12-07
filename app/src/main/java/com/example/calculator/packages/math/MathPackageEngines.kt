package com.example.calculator.packages.math

import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import java.math.BigInteger
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sqrt

// --- Geometry ---

data class GeometryOutput(
    val primaryLabel: String,
    val primaryValue: Double,
    val secondaryLabel: String,
    val secondaryValue: Double,
    val extra: List<Pair<String, String>> = emptyList()
)

// --- Equations ---

data class QuadraticSolution(
    val discriminant: Double,
    val rootSummary: String,
    val primaryNumeric: Double?,
    val vertexX: Double,
    val vertexY: Double
)

data class LinearSystem2x2(
    val x: Double,
    val y: Double,
    val determinant: Double
)

// --- Statistics ---

data class StatisticsSummary(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val mode: String,
    val min: Double,
    val max: Double,
    val range: Double,
    val sampleStdDev: Double,
    val populationStdDev: Double,
    val populationVariance: Double
)

// --- Fractions ---

data class Rational(val num: BigInteger, val den: BigInteger) {
    fun normalized(): Rational {
        require(den != BigInteger.ZERO) { "Denominator cannot be zero" }
        val sign = if (den < BigInteger.ZERO) BigInteger.valueOf(-1) else BigInteger.ONE
        val n = num.multiply(sign)
        val d = den.multiply(sign)
        val g = n.abs().gcd(d)
        return Rational(n.divide(g), d.divide(g))
    }

    operator fun plus(other: Rational) =
        Rational(num * other.den + other.num * den, den * other.den).normalized()

    operator fun minus(other: Rational) =
        Rational(num * other.den - other.num * den, den * other.den).normalized()

    operator fun times(other: Rational) =
        Rational(num * other.num, den * other.den).normalized()

    operator fun div(other: Rational): Rational {
        require(other.num != BigInteger.ZERO) { "Cannot divide by zero" }
        return Rational(num * other.den, den * other.num).normalized()
    }

    fun toDouble(): Double = num.toDouble() / den.toDouble()

    fun formatSimple(): String = if (den == BigInteger.ONE) num.toString() else "$num/$den"

    fun formatMixed(): String {
        val norm = normalized()
        if (norm.den == BigInteger.ONE || norm.num.abs() < norm.den) return norm.formatSimple()
        val whole = norm.num.divide(norm.den)
        val rem = norm.num.remainder(norm.den).abs()
        return "$whole $rem/${norm.den}"
    }
}

object MathPackageEngines {

    // ---------- GEOMETRY ----------

    fun circle(radius: Double): Result<GeometryOutput> {
        if (radius <= 0) return Result.failure(IllegalArgumentException("Radius must be > 0"))
        return Result.success(
            GeometryOutput(
                primaryLabel = "Area",
                primaryValue = PI * radius * radius,
                secondaryLabel = "Circumference",
                secondaryValue = 2 * PI * radius,
                extra = listOf("Diameter" to formatDouble(2 * radius, 4))
            )
        )
    }

    fun rectangle(width: Double, height: Double): Result<GeometryOutput> {
        if (width <= 0 || height <= 0) return Result.failure(IllegalArgumentException("Sides must be > 0"))
        return Result.success(
            GeometryOutput(
                primaryLabel = "Area",
                primaryValue = width * height,
                secondaryLabel = "Perimeter",
                secondaryValue = 2 * (width + height),
                extra = listOf("Diagonal" to formatDouble(hypot(width, height), 4))
            )
        )
    }

    fun rightTriangle(a: Double, b: Double): Result<GeometryOutput> {
        if (a <= 0 || b <= 0) return Result.failure(IllegalArgumentException("Legs must be > 0"))
        val c = hypot(a, b)
        return Result.success(
            GeometryOutput(
                primaryLabel = "Hypotenuse (c)",
                primaryValue = c,
                secondaryLabel = "Area",
                secondaryValue = 0.5 * a * b,
                extra = listOf("Perimeter" to formatDouble(a + b + c, 4))
            )
        )
    }

    fun triangleHeron(a: Double, b: Double, c: Double): Result<GeometryOutput> {
        if (a <= 0 || b <= 0 || c <= 0 || a + b <= c || a + c <= b || b + c <= a) {
            return Result.failure(IllegalArgumentException("Sides do not form a valid triangle"))
        }
        val s = (a + b + c) / 2.0
        val area = sqrt(s * (s - a) * (s - b) * (s - c))
        return Result.success(
            GeometryOutput(
                primaryLabel = "Area",
                primaryValue = area,
                secondaryLabel = "Perimeter",
                secondaryValue = a + b + c
            )
        )
    }

    fun trapezoid(baseA: Double, baseB: Double, height: Double): Result<GeometryOutput> {
        if (baseA <= 0 || baseB <= 0 || height <= 0) {
            return Result.failure(IllegalArgumentException("Dimensions must be > 0"))
        }
        val area = 0.5 * (baseA + baseB) * height
        return Result.success(
            GeometryOutput(
                primaryLabel = "Area",
                primaryValue = area,
                secondaryLabel = "Midsegment",
                secondaryValue = (baseA + baseB) / 2.0
            )
        )
    }

    fun sphere(radius: Double): Result<GeometryOutput> {
        if (radius <= 0) return Result.failure(IllegalArgumentException("Radius must be > 0"))
        return Result.success(
            GeometryOutput(
                primaryLabel = "Volume",
                primaryValue = (4.0 / 3.0) * PI * radius.pow(3),
                secondaryLabel = "Surface area",
                secondaryValue = 4.0 * PI * radius * radius
            )
        )
    }

    fun cylinder(radius: Double, height: Double): Result<GeometryOutput> {
        if (radius <= 0 || height <= 0) return Result.failure(IllegalArgumentException("Values must be > 0"))
        val vol = PI * radius * radius * height
        val sa = 2 * PI * radius * (radius + height)
        return Result.success(
            GeometryOutput(
                primaryLabel = "Volume",
                primaryValue = vol,
                secondaryLabel = "Surface area",
                secondaryValue = sa
            )
        )
    }

    fun cone(radius: Double, height: Double): Result<GeometryOutput> {
        if (radius <= 0 || height <= 0) return Result.failure(IllegalArgumentException("Values must be > 0"))
        val slant = hypot(radius, height)
        return Result.success(
            GeometryOutput(
                primaryLabel = "Volume",
                primaryValue = (1.0 / 3.0) * PI * radius * radius * height,
                secondaryLabel = "Surface area",
                secondaryValue = PI * radius * (radius + slant),
                extra = listOf("Slant height" to formatDouble(slant, 4))
            )
        )
    }

    fun box(length: Double, width: Double, height: Double): Result<GeometryOutput> {
        if (length <= 0 || width <= 0 || height <= 0) {
            return Result.failure(IllegalArgumentException("Dimensions must be > 0"))
        }
        return Result.success(
            GeometryOutput(
                primaryLabel = "Volume",
                primaryValue = length * width * height,
                secondaryLabel = "Surface area",
                secondaryValue = 2 * (length * width + width * height + height * length)
            )
        )
    }

    // ---------- EQUATION SOLVER ----------

    fun solveLinear(a: Double, b: Double): Result<Double> {
        if (abs(a) < 1e-12) {
            return Result.failure(IllegalArgumentException("Coefficient a cannot be 0"))
        }
        return Result.success(-b / a)
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): Result<QuadraticSolution> {
        if (abs(a) < 1e-12) {
            return Result.failure(IllegalArgumentException("Coefficient a cannot be 0 for quadratic"))
        }
        val d = b * b - 4.0 * a * c
        val vx = -b / (2.0 * a)
        val vy = a * vx * vx + b * vx + c
        return when {
            d > 1e-12 -> {
                val sqrtD = sqrt(d)
                val x1 = (-b + sqrtD) / (2.0 * a)
                val x2 = (-b - sqrtD) / (2.0 * a)
                Result.success(
                    QuadraticSolution(
                        discriminant = d,
                        rootSummary = "x₁ = ${formatDouble(x1, 5)},  x₂ = ${formatDouble(x2, 5)}",
                        primaryNumeric = x1,
                        vertexX = vx,
                        vertexY = vy
                    )
                )
            }
            abs(d) <= 1e-12 -> {
                val x = -b / (2.0 * a)
                Result.success(
                    QuadraticSolution(
                        discriminant = 0.0,
                        rootSummary = "x = ${formatDouble(x, 5)} (double root)",
                        primaryNumeric = x,
                        vertexX = vx,
                        vertexY = vy
                    )
                )
            }
            else -> {
                val real = -b / (2.0 * a)
                val imag = sqrt(-d) / (2.0 * a)
                Result.success(
                    QuadraticSolution(
                        discriminant = d,
                        rootSummary = "x = ${formatDouble(real, 4)} ± ${formatDouble(abs(imag), 4)}i",
                        primaryNumeric = null,
                        vertexX = vx,
                        vertexY = vy
                    )
                )
            }
        }
    }

    fun solveSystem2x2(
        a1: Double, b1: Double, c1: Double,
        a2: Double, b2: Double, c2: Double
    ): Result<LinearSystem2x2> {
        val det = a1 * b2 - a2 * b1
        if (abs(det) < 1e-12) {
            return Result.failure(ArithmeticException("No unique solution (det = 0)"))
        }
        val x = (c1 * b2 - c2 * b1) / det
        val y = (a1 * c2 - a2 * c1) / det
        return Result.success(LinearSystem2x2(x = x, y = y, determinant = det))
    }

    // ---------- MATRICES & VECTORS ----------

    fun matrixAdd(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> =
        Array(a.size) { r -> DoubleArray(a[r].size) { c -> a[r][c] + b[r][c] } }

    fun matrixSub(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> =
        Array(a.size) { r -> DoubleArray(a[r].size) { c -> a[r][c] - b[r][c] } }

    fun matrixMul(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        return Array(n) { r ->
            DoubleArray(n) { c ->
                var sum = 0.0
                for (k in 0 until n) sum += a[r][k] * b[k][c]
                sum
            }
        }
    }

    fun matrixTranspose(a: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        return Array(n) { r -> DoubleArray(n) { c -> a[c][r] } }
    }

    fun matrixDeterminant(a: Array<DoubleArray>): Double = when (a.size) {
        2 -> a[0][0] * a[1][1] - a[0][1] * a[1][0]
        3 -> a[0][0] * (a[1][1] * a[2][2] - a[1][2] * a[2][1]) -
            a[0][1] * (a[1][0] * a[2][2] - a[1][2] * a[2][0]) +
            a[0][2] * (a[1][0] * a[2][1] - a[1][1] * a[2][0])
        else -> 0.0
    }

    fun matrixInverse(a: Array<DoubleArray>): Result<Array<DoubleArray>> {
        val det = matrixDeterminant(a)
        if (abs(det) < 1e-12) return Result.failure(ArithmeticException("Singular matrix (det = 0)"))
        return when (a.size) {
            2 -> Result.success(
                arrayOf(
                    doubleArrayOf(a[1][1] / det, -a[0][1] / det),
                    doubleArrayOf(-a[1][0] / det, a[0][0] / det)
                )
            )
            3 -> {
                val inv = Array(3) { DoubleArray(3) }
                for (r in 0..2) {
                    for (c in 0..2) {
                        val r1 = (r + 1) % 3
                        val r2 = (r + 2) % 3
                        val c1 = (c + 1) % 3
                        val c2 = (c + 2) % 3
                        val cofactor = a[r1][c1] * a[r2][c2] - a[r1][c2] * a[r2][c1]
                        inv[c][r] = cofactor / det
                    }
                }
                Result.success(inv)
            }
            else -> Result.failure(IllegalArgumentException("Unsupported matrix size"))
        }
    }

    fun vectorDot(u: DoubleArray, v: DoubleArray): Double =
        u[0] * v[0] + u[1] * v[1] + u[2] * v[2]

    fun vectorCross(u: DoubleArray, v: DoubleArray): DoubleArray = doubleArrayOf(
        u[1] * v[2] - u[2] * v[1],
        u[2] * v[0] - u[0] * v[2],
        u[0] * v[1] - u[1] * v[0]
    )

    fun vectorMagnitude(u: DoubleArray): Double = sqrt(u[0] * u[0] + u[1] * u[1] + u[2] * u[2])

    fun vectorAngleDegrees(u: DoubleArray, v: DoubleArray): Result<Double> {
        val mag = vectorMagnitude(u) * vectorMagnitude(v)
        if (mag < 1e-12) return Result.failure(ArithmeticException("Zero-length vector"))
        val cosTheta = (vectorDot(u, v) / mag).coerceIn(-1.0, 1.0)
        return Result.success(Math.toDegrees(acos(cosTheta)))
    }

    // ---------- STATISTICS & COMBINATORICS ----------

    fun parseNumberList(raw: String): List<Double> =
        raw.split(Regex("[,;\\s]+"))
            .mapNotNull { it.trim().takeIf { s -> s.isNotEmpty() }?.toDoubleOrNull() }

    fun computeStatistics(values: List<Double>): Result<StatisticsSummary> {
        if (values.isEmpty()) return Result.failure(IllegalArgumentException("Enter at least one number"))
        val sorted = values.sorted()
        val n = sorted.size
        val sum = sorted.sum()
        val mean = sum / n
        val median = if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        val popVariance = sorted.sumOf { (it - mean).pow(2) } / n
        val sampleVariance = if (n > 1) sorted.sumOf { (it - mean).pow(2) } / (n - 1) else 0.0

        val freq = sorted.groupingBy { it }.eachCount()
        val maxFreq = freq.values.maxOrNull() ?: 1
        val modeStr = if (maxFreq <= 1) {
            "None"
        } else {
            freq.filterValues { it == maxFreq }.keys.take(3).joinToString(", ") { formatDouble(it, 4) }
        }

        return Result.success(
            StatisticsSummary(
                count = n,
                sum = sum,
                mean = mean,
                median = median,
                mode = modeStr,
                min = sorted.first(),
                max = sorted.last(),
                range = sorted.last() - sorted.first(),
                sampleStdDev = sqrt(sampleVariance),
                populationStdDev = sqrt(popVariance),
                populationVariance = popVariance
            )
        )
    }

    fun permutations(n: Int, r: Int): Result<BigInteger> {
        if (n < 0 || r < 0 || r > n || n > 100) {
            return Result.failure(IllegalArgumentException("Require 0 ≤ r ≤ n ≤ 100"))
        }
        var acc = BigInteger.ONE
        for (i in (n - r + 1)..n) acc = acc.multiply(BigInteger.valueOf(i.toLong()))
        return Result.success(acc)
    }

    fun combinations(n: Int, r: Int): Result<BigInteger> {
        if (n < 0 || r < 0 || r > n || n > 100) {
            return Result.failure(IllegalArgumentException("Require 0 ≤ r ≤ n ≤ 100"))
        }
        val k = minOf(r, n - r)
        var acc = BigInteger.ONE
        for (i in 1..k) {
            acc = acc.multiply(BigInteger.valueOf((n - k + i).toLong()))
                .divide(BigInteger.valueOf(i.toLong()))
        }
        return Result.success(acc)
    }

    fun binomialProbability(n: Int, k: Int, p: Double): Result<Double> {
        if (p !in 0.0..1.0) return Result.failure(IllegalArgumentException("Probability p must be in [0, 1]"))
        val nCr = combinations(n, k).getOrElse { return Result.failure(it) }.toDouble()
        return Result.success(nCr * p.pow(k) * (1.0 - p).pow(n - k))
    }

    // ---------- FRACTIONS & RATIOS ----------

    fun decimalToFraction(value: Double, maxDenom: Long = 10_000L): Rational {
        if (value == 0.0) return Rational(BigInteger.ZERO, BigInteger.ONE)
        val sign = if (value < 0) -1L else 1L
        val x = abs(value)
        var bestNum = (x).roundToLong()
        var bestDen = 1L
        var bestErr = abs(x - bestNum)

        // Continued fraction approximation
        var h1 = 1L; var h2 = 0L
        var k1 = 0L; var k2 = 1L
        var b = x
        repeat(20) {
            val a = b.toLong()
            val h = a * h1 + h2
            val k = a * k1 + k2
            if (k > maxDenom || k <= 0) return@repeat
            val err = abs(x - h.toDouble() / k.toDouble())
            if (err < bestErr) {
                bestErr = err
                bestNum = h
                bestDen = k
            }
            if (err < 1e-10) return@repeat
            val rem = b - a
            if (rem < 1e-12) return@repeat
            b = 1.0 / rem
            h2 = h1; h1 = h
            k2 = k1; k1 = k
        }
        return Rational(BigInteger.valueOf(sign * bestNum), BigInteger.valueOf(bestDen)).normalized()
    }

    fun solveRatio(a: Double, b: Double, c: Double): Result<Double> {
        if (abs(a) < 1e-12) return Result.failure(IllegalArgumentException("A cannot be 0"))
        return Result.success((b * c) / a)
    }
}
