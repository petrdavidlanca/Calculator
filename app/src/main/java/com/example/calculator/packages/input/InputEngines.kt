package com.example.calculator.packages.input

import android.graphics.Bitmap
import android.graphics.Color
import com.example.calculator.packages.common.MathExpressionParser
import kotlin.math.abs

// --- Notepad / Tape ---

data class NotepadLineResult(
    val lineNumber: Int,
    val source: String,
    val variableName: String?,
    val value: Double?,
    val error: String?
)

data class NotepadEvaluation(
    val lines: List<NotepadLineResult>,
    val lastValue: Double?,
    val sumOfUnassignedOrAll: Double
)

object InputEngines {

    private val assignRegex = Regex("""^([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.+)$""")

    fun evaluateNotepad(rawText: String): NotepadEvaluation {
        val variables = linkedMapOf<String, Double>()
        val results = mutableListOf<NotepadLineResult>()
        var lastVal: Double? = null
        var runningSum = 0.0

        rawText.lines().forEachIndexed { idx, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
                return@forEachIndexed
            }

            val assignMatch = assignRegex.matchEntire(trimmed)
            if (assignMatch != null) {
                val varName = assignMatch.groupValues[1]
                val expr = assignMatch.groupValues[2]
                val eval = MathExpressionParser.evaluate(expr, variables)
                eval.fold(
                    onSuccess = { v ->
                        variables[varName] = v
                        lastVal = v
                        runningSum += v
                        results.add(NotepadLineResult(idx + 1, trimmed, varName, v, null))
                    },
                    onFailure = { err ->
                        results.add(NotepadLineResult(idx + 1, trimmed, varName, null, err.message ?: "Error"))
                    }
                )
            } else {
                val eval = MathExpressionParser.evaluate(trimmed, variables)
                eval.fold(
                    onSuccess = { v ->
                        lastVal = v
                        runningSum += v
                        results.add(NotepadLineResult(idx + 1, trimmed, null, v, null))
                    },
                    onFailure = { err ->
                        results.add(NotepadLineResult(idx + 1, trimmed, null, null, err.message ?: "Error"))
                    }
                )
            }
        }

        return NotepadEvaluation(
            lines = results,
            lastValue = lastVal,
            sumOfUnassignedOrAll = runningSum
        )
    }

    // ---------- SPOKEN MATH PARSER ----------

    private val numberWords = mapOf(
        "zero" to 0.0, "one" to 1.0, "two" to 2.0, "three" to 3.0, "four" to 4.0,
        "five" to 5.0, "six" to 6.0, "seven" to 7.0, "eight" to 8.0, "nine" to 9.0,
        "ten" to 10.0, "eleven" to 11.0, "twelve" to 12.0, "thirteen" to 13.0,
        "fourteen" to 14.0, "fifteen" to 15.0, "sixteen" to 16.0, "seventeen" to 17.0,
        "eighteen" to 18.0, "nineteen" to 19.0, "twenty" to 20.0, "thirty" to 30.0,
        "forty" to 40.0, "fifty" to 50.0, "sixty" to 60.0, "seventy" to 70.0,
        "eighty" to 80.0, "ninety" to 90.0
    )

    fun parseSpokenMath(spoken: String): String {
        var s = spoken.lowercase().trim()
            .replace(",", "")
            .replace("×", " * ")
            .replace("÷", " / ")
            .replace("−", " - ")

        // Replace multi-word phrases first
        val phraseReplacements = listOf(
            "square root of" to " sqrt ",
            "to the power of" to " ^ ",
            "raised to the power of" to " ^ ",
            "raised to" to " ^ ",
            "multiplied by" to " * ",
            "divided by" to " / ",
            "percent of" to " / 100 * ",
            "open parenthesis" to " ( ",
            "close parenthesis" to " ) ",
            "open bracket" to " ( ",
            "close bracket" to " ) "
        )
        for ((phrase, rep) in phraseReplacements) {
            s = s.replace(phrase, rep)
        }

        // Convert compound English number words to digits (e.g. "twenty five" -> "25")
        val tokens = s.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val converted = mutableListOf<String>()
        var i = 0
        while (i < tokens.size) {
            val tok = tokens[i]
            if (tok in numberWords || tok == "hundred" || tok == "thousand") {
                var total = 0.0
                var current = 0.0
                var consumed = 0
                while (i + consumed < tokens.size) {
                    val w = tokens[i + consumed]
                    val wordVal = numberWords[w]
                    when {
                        wordVal != null -> {
                            current += wordVal
                            consumed++
                        }
                        w == "hundred" -> {
                            current = (if (current == 0.0) 1.0 else current) * 100.0
                            consumed++
                        }
                        w == "thousand" -> {
                            total += (if (current == 0.0) 1.0 else current) * 1000.0
                            current = 0.0
                            consumed++
                        }
                        w == "and" && (i + consumed + 1 < tokens.size && tokens[i + consumed + 1] in numberWords) -> {
                            consumed++
                        }
                        else -> break
                    }
                }
                val num = total + current
                val str = if (num == num.toLong().toDouble()) num.toLong().toString() else num.toString()
                converted.add(str)
                i += consumed.coerceAtLeast(1)
            } else {
                val mapped = when (tok) {
                    "plus", "add" -> "+"
                    "minus", "subtract" -> "-"
                    "times", "multiply", "x" -> "*"
                    "over", "divide" -> "/"
                    "power" -> "^"
                    "squared" -> "^ 2"
                    "cubed" -> "^ 3"
                    "point", "dot" -> "."
                    "sine" -> "sin"
                    "cosine" -> "cos"
                    "tangent" -> "tan"
                    "equals", "what", "is", "calculate", "compute" -> ""
                    else -> tok
                }
                if (mapped.isNotEmpty()) converted.add(mapped)
                i++
            }
        }

        return converted.joinToString(" ")
            .replace(" . ", ".")
            .replace(Regex("""sqrt\s+([0-9.]+)"""), "sqrt($1)")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    // ---------- ON-DEVICE BITMAP OCR (ZERO-DEPENDENCY TEMPLATE MATCHER) ----------

    private val glyphTemplates: Map<Char, Array<String>> = mapOf(
        '0' to arrayOf(
            ".######.",
            "##....##",
            "##....##",
            "##...###",
            "##..####",
            "##.##.##",
            "####..##",
            "###...##",
            "##....##",
            "##....##",
            "##....##",
            ".######."
        ),
        '1' to arrayOf(
            "...##...",
            "..###...",
            ".####...",
            "...##...",
            "...##...",
            "...##...",
            "...##...",
            "...##...",
            "...##...",
            "...##...",
            "...##...",
            ".######."
        ),
        '2' to arrayOf(
            ".######.",
            "##....##",
            "......##",
            "......##",
            ".....##.",
            "....##..",
            "...##...",
            "..##....",
            ".##.....",
            "##......",
            "##......",
            "########"
        ),
        '3' to arrayOf(
            ".######.",
            "##....##",
            "......##",
            "......##",
            ".....##.",
            "..####..",
            ".....##.",
            "......##",
            "......##",
            "......##",
            "##....##",
            ".######."
        ),
        '4' to arrayOf(
            ".....##.",
            "....###.",
            "...####.",
            "..##.##.",
            ".##..##.",
            "##...##.",
            "########",
            ".....##.",
            ".....##.",
            ".....##.",
            ".....##.",
            ".....##."
        ),
        '5' to arrayOf(
            "########",
            "##......",
            "##......",
            "##......",
            "#######.",
            "......##",
            "......##",
            "......##",
            "......##",
            "......##",
            "##....##",
            ".######."
        ),
        '6' to arrayOf(
            "..#####.",
            ".##.....",
            "##......",
            "##......",
            "#######.",
            "##....##",
            "##....##",
            "##....##",
            "##....##",
            "##....##",
            "##....##",
            ".######."
        ),
        '7' to arrayOf(
            "########",
            "......##",
            ".....##.",
            ".....##.",
            "....##..",
            "....##..",
            "...##...",
            "...##...",
            "..##....",
            "..##....",
            "..##....",
            "..##...."
        ),
        '8' to arrayOf(
            ".######.",
            "##....##",
            "##....##",
            "##....##",
            ".######.",
            ".######.",
            "##....##",
            "##....##",
            "##....##",
            "##....##",
            "##....##",
            ".######."
        ),
        '9' to arrayOf(
            ".######.",
            "##....##",
            "##....##",
            "##....##",
            "##....##",
            ".#######",
            "......##",
            "......##",
            "......##",
            ".....##.",
            "....##..",
            ".#####.."
        ),
        '+' to arrayOf(
            "........",
            "........",
            "...##...",
            "...##...",
            "...##...",
            "########",
            "########",
            "...##...",
            "...##...",
            "...##...",
            "........",
            "........"
        ),
        '-' to arrayOf(
            "........",
            "........",
            "........",
            "........",
            "........",
            "########",
            "########",
            "........",
            "........",
            "........",
            "........",
            "........"
        ),
        '*' to arrayOf(
            "........",
            "........",
            "##....##",
            ".##..##.",
            "..####..",
            "...##...",
            "..####..",
            ".##..##.",
            "##....##",
            "........",
            "........",
            "........"
        ),
        '/' to arrayOf(
            "......##",
            "......##",
            ".....##.",
            ".....##.",
            "....##..",
            "....##..",
            "...##...",
            "...##...",
            "..##....",
            "..##....",
            ".##.....",
            ".##....."
        )
    )

    /**
     * Lightweight offline bitmap expression recognizer for printed digits & operators.
     * Segments high-contrast ink columns and matches normalized 8×12 glyphs against templates.
     */
    fun recognizeExpressionFromBitmap(bitmap: Bitmap): String {
        val maxW = 320
        val scale = if (bitmap.width > maxW) maxW.toFloat() / bitmap.width else 1f
        val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bitmap, w, h, true) else bitmap

        val gray = IntArray(w * h)
        var sum = 0L
        try {
            for (y in 0 until h) {
                for (x in 0 until w) {
                    val px = scaled.getPixel(x, y)
                    val lum = (Color.red(px) * 299 + Color.green(px) * 587 + Color.blue(px) * 114) / 1000
                    gray[y * w + x] = lum
                    sum += lum
                }
            }
        } finally {
            if (scaled !== bitmap) {
                scaled.recycle()
            }
        }
        val meanLum = (sum / (w * h)).toInt()
        val threshold = (meanLum * 0.72).toInt().coerceIn(40, 200)

        // Focus on the central 60% vertical band to reduce background clutter
        val yStart = (h * 0.15).toInt()
        val yEnd = (h * 0.85).toInt().coerceAtLeast(yStart + 1)

        // Vertical projection (ink pixel count per column)
        val colInk = IntArray(w)
        for (x in 0 until w) {
            var count = 0
            for (y in yStart until yEnd) {
                if (gray[y * w + x] < threshold) count++
            }
            colInk[x] = count
        }

        // Extract contiguous horizontal character segments
        val segments = mutableListOf<IntRange>()
        var segStart = -1
        for (x in 0 until w) {
            if (colInk[x] >= 2) {
                if (segStart == -1) segStart = x
            } else if (segStart != -1) {
                if (x - segStart >= 3) segments.add(segStart until x)
                segStart = -1
            }
        }
        if (segStart != -1 && w - segStart >= 3) segments.add(segStart until w)

        if (segments.isEmpty()) return ""

        val sb = StringBuilder()
        for (xRange in segments.take(16)) {
            var minY = yEnd
            var maxY = yStart
            for (y in yStart until yEnd) {
                for (x in xRange) {
                    if (gray[y * w + x] < threshold) {
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }
            val segW = xRange.last - xRange.first + 1
            val segH = maxY - minY + 1
            if (segH < 3) continue

            // Wide flat bar -> minus sign; tiny square near bottom -> decimal point
            val aspect = segW.toFloat() / segH.toFloat()
            if (aspect > 2.2f) {
                sb.append('-')
                continue
            }
            if (segW <= 6 && segH <= 6 && abs(aspect - 1f) < 0.4f) {
                sb.append('.')
                continue
            }

            // Sample into 8x12 grid
            val sample = BooleanArray(8 * 12)
            for (gy in 0 until 12) {
                val sy = minY + ((gy + 0.5f) / 12f * segH).toInt().coerceIn(0, segH - 1)
                for (gx in 0 until 8) {
                    val sx = xRange.first + ((gx + 0.5f) / 8f * segW).toInt().coerceIn(0, segW - 1)
                    sample[gy * 8 + gx] = gray[sy * w + sx] < threshold
                }
            }

            var bestChar = '?'
            var bestScore = -1.0
            for ((ch, tpl) in glyphTemplates) {
                var intersect = 0
                var union = 0
                for (gy in 0 until 12) {
                    for (gx in 0 until 8) {
                        val a = sample[gy * 8 + gx]
                        val b = tpl[gy][gx] == '#'
                        if (a && b) intersect++
                        if (a || b) union++
                    }
                }
                val score = if (union == 0) 0.0 else intersect.toDouble() / union.toDouble()
                if (score > bestScore) {
                    bestScore = score
                    bestChar = ch
                }
            }
            if (bestScore >= 0.25 && bestChar != '?') {
                sb.append(bestChar)
            }
        }
        return sb.toString()
    }
}
