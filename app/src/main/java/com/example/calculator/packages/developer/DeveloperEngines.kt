package com.example.calculator.packages.developer

import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

// --- Programmer ---

enum class BitWidth(val bits: Int, val label: String) {
    BIT8(8, "8-bit"),
    BIT16(16, "16-bit"),
    BIT32(32, "32-bit"),
    BIT64(64, "64-bit")
}

enum class NumberBase(val radix: Int, val label: String) {
    HEX(16, "HEX"),
    DEC(10, "DEC"),
    OCT(8, "OCT"),
    BIN(2, "BIN")
}

enum class BitwiseOp(val label: String) {
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    SHL("<<"),
    SHR(">>")
}

// --- Data & Bandwidth ---

data class DataUnit(val id: String, val label: String, val bytesPerUnit: Double)

// --- Color & Aspect Ratio ---

data class HslColor(val h: Double, val s: Double, val l: Double)

data class AspectRatioResult(val ratioW: Long, val ratioH: Long, val scaledOther: Double)

// --- Electronics ---

data class OhmsLawResult(val voltage: Double, val current: Double, val resistance: Double, val power: Double)

enum class ResistorColor(
    val label: String,
    val digit: Int?,
    val multiplier: Double,
    val tolerancePercent: Double?,
    val colorHex: Long
) {
    BLACK("Black", 0, 1.0, null, 0xFF1C1C1E),
    BROWN("Brown", 1, 10.0, 1.0, 0xFF795548),
    RED("Red", 2, 100.0, 2.0, 0xFFD32F2F),
    ORANGE("Orange", 3, 1_000.0, null, 0xFFF57C00),
    YELLOW("Yellow", 4, 10_000.0, null, 0xFFFBC02D),
    GREEN("Green", 5, 100_000.0, 0.5, 0xFF388E3C),
    BLUE("Blue", 6, 1_000_000.0, 0.25, 0xFF1976D2),
    VIOLET("Violet", 7, 10_000_000.0, 0.1, 0xFF7B1FA2),
    GREY("Grey", 8, 100_000_000.0, 0.05, 0xFF757575),
    WHITE("White", 9, 1_000_000_000.0, null, 0xFFF5F5F5),
    GOLD("Gold", null, 0.1, 5.0, 0xFFD4AF37),
    SILVER("Silver", null, 0.01, 10.0, 0xFFC0C0C0)
}

object DeveloperEngines {

    // ---------- PROGRAMMER ----------

    fun maskForWidth(value: Long, width: BitWidth): Long = when (width) {
        BitWidth.BIT8 -> value and 0xFFL
        BitWidth.BIT16 -> value and 0xFFFFL
        BitWidth.BIT32 -> value and 0xFFFFFFFFL
        BitWidth.BIT64 -> value
    }

    fun formatInBase(value: Long, base: NumberBase, width: BitWidth): String {
        val masked = maskForWidth(value, width)
        return when (base) {
            NumberBase.HEX -> java.lang.Long.toUnsignedString(masked, 16).uppercase()
            NumberBase.DEC -> masked.toString()
            NumberBase.OCT -> java.lang.Long.toUnsignedString(masked, 8)
            NumberBase.BIN -> java.lang.Long.toUnsignedString(masked, 2)
        }
    }

    fun parseInBase(text: String, base: NumberBase, width: BitWidth): Result<Long> = runCatching {
        val cleaned = text.trim().replace(" ", "")
        if (cleaned.isEmpty()) return Result.success(0L)
        val parsed = if (base == NumberBase.DEC && cleaned.startsWith("-")) {
            cleaned.toLong()
        } else {
            java.lang.Long.parseUnsignedLong(cleaned, base.radix)
        }
        maskForWidth(parsed, width)
    }

    fun applyBitwise(a: Long, b: Long, op: BitwiseOp, width: BitWidth): Long {
        val ma = maskForWidth(a, width)
        val mb = maskForWidth(b, width)
        val raw = when (op) {
            BitwiseOp.AND -> ma and mb
            BitwiseOp.OR -> ma or mb
            BitwiseOp.XOR -> ma xor mb
            BitwiseOp.SHL -> ma shl (mb.toInt() and 63)
            BitwiseOp.SHR -> ma ushr (mb.toInt() and 63)
        }
        return maskForWidth(raw, width)
    }

    fun bitwiseNot(a: Long, width: BitWidth): Long = maskForWidth(a.inv(), width)

    // ---------- DATA SIZE & BANDWIDTH ----------

    val dataUnits: List<DataUnit> = listOf(
        DataUnit("b", "Bit (b)", 0.125),
        DataUnit("B", "Byte (B)", 1.0),
        DataUnit("KB", "Kilobyte (KB, 10³)", 1_000.0),
        DataUnit("KiB", "Kibibyte (KiB, 2¹⁰)", 1_024.0),
        DataUnit("MB", "Megabyte (MB, 10⁶)", 1_000_000.0),
        DataUnit("MiB", "Mebibyte (MiB, 2²⁰)", 1_048_576.0),
        DataUnit("GB", "Gigabyte (GB, 10⁹)", 1_000_000_000.0),
        DataUnit("GiB", "Gibibyte (GiB, 2³⁰)", 1_073_741_824.0),
        DataUnit("TB", "Terabyte (TB, 10¹²)", 1_000_000_000_000.0),
        DataUnit("TiB", "Tebibyte (TiB, 2⁴⁰)", 1_099_511_627_776.0)
    )

    fun convertData(amount: Double, from: DataUnit, to: DataUnit): Double =
        (amount * from.bytesPerUnit) / to.bytesPerUnit

    /** Returns estimated transfer time in seconds. */
    fun estimateTransferSeconds(fileSizeBytes: Double, speedMbps: Double): Result<Double> {
        if (fileSizeBytes < 0 || speedMbps <= 0) {
            return Result.failure(IllegalArgumentException("Enter positive size and speed"))
        }
        val bits = fileSizeBytes * 8.0
        val bitsPerSec = speedMbps * 1_000_000.0
        return Result.success(bits / bitsPerSec)
    }

    fun formatSecondsReadable(seconds: Double): String {
        if (seconds < 1.0) return "${(seconds * 1000).roundToInt()} ms"
        val total = seconds.toLong()
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return when {
            h > 0 -> "${h}h ${m}m ${s}s"
            m > 0 -> "${m}m ${s}s"
            else -> "${s}s"
        }
    }

    // ---------- COLOR & ASPECT RATIO ----------

    fun rgbToHex(r: Int, g: Int, b: Int): String =
        String.format(Locale.US, "#%02X%02X%02X", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))

    fun hexToRgb(hex: String): Triple<Int, Int, Int>? {
        val clean = hex.trim().removePrefix("#")
        if (clean.length != 6) return null
        val v = clean.toIntOrNull(16) ?: return null
        return Triple((v shr 16) and 0xFF, (v shr 8) and 0xFF, v and 0xFF)
    }

    fun rgbToHsl(r: Int, g: Int, b: Int): HslColor {
        val rf = r / 255.0; val gf = g / 255.0; val bf = b / 255.0
        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        val l = (max + min) / 2.0
        if (max == min) return HslColor(0.0, 0.0, l * 100.0)
        val d = max - min
        val s = if (l > 0.5) d / (2.0 - max - min) else d / (max + min)
        val hRaw = when (max) {
            rf -> (gf - bf) / d + (if (gf < bf) 6.0 else 0.0)
            gf -> (bf - rf) / d + 2.0
            else -> (rf - gf) / d + 4.0
        }
        return HslColor((hRaw * 60.0) % 360.0, s * 100.0, l * 100.0)
    }

    fun relativeLuminance(r: Int, g: Int, b: Int): Double {
        fun lin(c: Int): Double {
            val s = c / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)
    }

    fun contrastRatio(rgb1: Triple<Int, Int, Int>, rgb2: Triple<Int, Int, Int>): Double {
        val l1 = relativeLuminance(rgb1.first, rgb1.second, rgb1.third)
        val l2 = relativeLuminance(rgb2.first, rgb2.second, rgb2.third)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun aspectRatio(width: Long, height: Long, targetWidth: Double?): Result<AspectRatioResult> {
        if (width <= 0 || height <= 0) {
            return Result.failure(IllegalArgumentException("Dimensions must be > 0"))
        }
        val g = gcd(width, height)
        val rw = width / g
        val rh = height / g
        val scaledH = if (targetWidth != null && targetWidth > 0) {
            targetWidth * height.toDouble() / width.toDouble()
        } else {
            height.toDouble()
        }
        return Result.success(AspectRatioResult(rw, rh, scaledH))
    }

    private fun gcd(a: Long, b: Long): Long {
        var x = abs(a); var y = abs(b)
        while (y != 0L) { val t = x % y; x = y; y = t }
        return if (x == 0L) 1L else x
    }

    // ---------- ELECTRONICS ----------

    fun solveOhmsLaw(v: Double?, i: Double?, r: Double?, p: Double?): Result<OhmsLawResult> {
        val provided = listOfNotNull(v, i, r, p)
        if (provided.size != 2) {
            return Result.failure(IllegalArgumentException("Enter exactly 2 values and leave 2 blank"))
        }
        if (provided.any { it <= 0.0 }) {
            return Result.failure(IllegalArgumentException("Values must be positive"))
        }
        return when {
            v != null && i != null -> Result.success(OhmsLawResult(v, i, v / i, v * i))
            v != null && r != null -> Result.success(OhmsLawResult(v, v / r, r, v * v / r))
            v != null && p != null -> Result.success(OhmsLawResult(v, p / v, v * v / p, p))
            i != null && r != null -> Result.success(OhmsLawResult(i * r, i, r, i * i * r))
            i != null && p != null -> Result.success(OhmsLawResult(p / i, i, p / (i * i), p))
            r != null && p != null -> {
                val curr = sqrt(p / r)
                Result.success(OhmsLawResult(curr * r, curr, r, p))
            }
            else -> Result.failure(IllegalArgumentException("Invalid combination"))
        }
    }

    fun decodeResistor4Band(
        band1: ResistorColor,
        band2: ResistorColor,
        multiplier: ResistorColor,
        tolerance: ResistorColor
    ): Pair<Double, Double> {
        val d1 = band1.digit ?: 0
        val d2 = band2.digit ?: 0
        val ohms = (d1 * 10 + d2) * multiplier.multiplier
        val tol = tolerance.tolerancePercent ?: 5.0
        return ohms to tol
    }

    fun formatOhms(ohms: Double): String = when {
        ohms >= 1_000_000_000.0 -> "${String.format(Locale.US, "%.2f", ohms / 1_000_000_000.0).trimEnd('0').trimEnd('.')} GΩ"
        ohms >= 1_000_000.0 -> "${String.format(Locale.US, "%.2f", ohms / 1_000_000.0).trimEnd('0').trimEnd('.')} MΩ"
        ohms >= 1_000.0 -> "${String.format(Locale.US, "%.2f", ohms / 1_000.0).trimEnd('0').trimEnd('.')} kΩ"
        else -> "${String.format(Locale.US, "%.2f", ohms).trimEnd('0').trimEnd('.')} Ω"
    }
}
