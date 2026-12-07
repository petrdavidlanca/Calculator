package com.example.calculator.packages.common

import com.example.calculator.domain.CalculatorEvaluator
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Recursive-descent mathematical expression parser & evaluator.
 * Supports +, -, *, /, ^ (right-associative), unary +/-, postfix ! (factorial) and % (percent),
 * implicit multiplication (e.g. 2x, 2(3+1), 2π), parentheses (auto-closing unclosed trailing parens),
 * named variables, constants (pi/π, e), and standard math functions (including √).
 */
object MathExpressionParser {

    private const val TRIG_EPSILON = 1e-12
    private const val MAX_FACTORIAL = 170

    internal sealed interface Token {
        data class Num(val value: Double) : Token
        data class Ident(val name: String) : Token
        data class Op(val ch: Char) : Token
        data object LParen : Token
        data object RParen : Token
    }

    /** Pre-tokenized expression for fast repeated evaluation (e.g. graphing curves at 60fps). */
    class CompiledExpression internal constructor(
        private val tokens: List<Token>
    ) {
        fun evaluate(
            variables: Map<String, Double> = emptyMap(),
            useDegrees: Boolean = false
        ): Result<Double> = runCatching {
            val parser = Parser(tokens, variables, useDegrees)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                throw IllegalArgumentException("Unexpected token near end of expression")
            }
            if (result.isNaN() || result.isInfinite()) {
                throw ArithmeticException("Undefined or overflow")
            }
            result
        }
    }

    fun compile(
        expression: String,
        autoCloseParentheses: Boolean = false
    ): Result<CompiledExpression> {
        var cleaned = expression
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace("π", "pi")
            .replace("√", "sqrt")
            .trim()

        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Empty expression"))
        }

        if (autoCloseParentheses) {
            val openCount = cleaned.count { it == '(' }
            val closeCount = cleaned.count { it == ')' }
            if (openCount > closeCount) {
                cleaned += ")".repeat(openCount - closeCount)
            }
        }

        return runCatching {
            val rawTokens = tokenize(cleaned)
            val tokens = insertImplicitMultiplication(rawTokens)
            CompiledExpression(tokens)
        }
    }

    fun evaluate(
        expression: String,
        variables: Map<String, Double> = emptyMap(),
        useDegrees: Boolean = false,
        autoCloseParentheses: Boolean = false
    ): Result<Double> = compile(expression, autoCloseParentheses).fold(
        onSuccess = { compiled -> compiled.evaluate(variables, useDegrees) },
        onFailure = { err -> Result.failure(err) }
    )

    fun formatDouble(value: Double, maxScale: Int = 6): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        if (abs(value) < 1e-12) return "0"
        val bd = BigDecimal.valueOf(value).setScale(maxScale, RoundingMode.HALF_UP)
        return CalculatorEvaluator.format(bd)
    }

    /**
     * Returns the exact reduced fraction (e.g. "1/3" or "4/3 (1 1/3)") if [value] represents
     * a periodic (repeating) rational decimal with denominator 2 <= q <= [maxDenominator].
     * Returns null for integers, terminating decimals (1/2, 1/4, 3/5), and irrationals (π, √2).
     */
    fun formatPeriodicFraction(value: Double, maxDenominator: Long = 1000L): String? {
        if (value.isNaN() || value.isInfinite() || abs(value) < 1e-12) return null
        if (abs(value) > 1e9) return null
        if (abs(value - value.roundToLong()) < 1e-9) return null

        val sign = if (value < 0.0) -1L else 1L
        val x = abs(value)

        // Continued fraction convergents
        var h1 = 1L; var h2 = 0L
        var k1 = 0L; var k2 = 1L
        var b = x
        var bestNum = 0L
        var bestDen = 1L
        var bestErr = Double.MAX_VALUE

        for (step in 0 until 24) {
            val a = floor(b).toLong()
            val h = a * h1 + h2
            val k = a * k1 + k2
            if (k <= 0L || k > maxDenominator) break
            val err = abs(x - h.toDouble() / k.toDouble())
            if (err < bestErr) {
                bestErr = err
                bestNum = h
                bestDen = k
            }
            if (err < 1e-11) break
            val rem = b - a
            if (rem < 1e-12) break
            b = 1.0 / rem
            h2 = h1; h1 = h
            k2 = k1; k1 = k
        }

        if (bestDen <= 1L || bestErr > 1e-9) return null

        // Reduce via GCD
        val g = gcdLong(bestNum, bestDen)
        val num = bestNum / g
        val den = bestDen / g

        // A reduced fraction is periodic in base 10 iff denominator has a prime factor other than 2 or 5
        var remDen = den
        while (remDen % 2L == 0L) remDen /= 2L
        while (remDen % 5L == 0L) remDen /= 5L
        if (remDen <= 1L) return null

        val signedNum = sign * num
        return if (num > den) {
            val whole = signedNum / den
            val fracNum = num % den
            "$signedNum/$den  ($whole $fracNum/$den)"
        } else {
            "$signedNum/$den"
        }
    }

    private fun gcdLong(a: Long, b: Long): Long {
        var x = abs(a)
        var y = abs(b)
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0L) 1L else x
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    var hasDot = c == '.'
                    i++
                    while (i < input.length && (input[i].isDigit() || (!hasDot && input[i] == '.'))) {
                        if (input[i] == '.') hasDot = true
                        i++
                    }
                    if (i < input.length && (input[i] == 'e' || input[i] == 'E')) {
                        val nextIdx = i + 1
                        if (nextIdx < input.length &&
                            (input[nextIdx].isDigit() || input[nextIdx] == '+' || input[nextIdx] == '-')
                        ) {
                            i++
                            if (input[i] == '+' || input[i] == '-') i++
                            while (i < input.length && input[i].isDigit()) i++
                        }
                    }
                    val numStr = input.substring(start, i)
                    val value = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number: $numStr")
                    tokens.add(Token.Num(value))
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    i++
                    while (i < input.length && (input[i].isLetterOrDigit() || input[i] == '_')) {
                        i++
                    }
                    tokens.add(Token.Ident(input.substring(start, i)))
                }
                c == '(' -> {
                    tokens.add(Token.LParen)
                    i++
                }
                c == ')' -> {
                    tokens.add(Token.RParen)
                    i++
                }
                c in charArrayOf('+', '-', '*', '/', '^', '%', '!') -> {
                    tokens.add(Token.Op(c))
                    i++
                }
                else -> throw IllegalArgumentException("Unexpected character: '$c'")
            }
        }
        return tokens
    }

    private val functionNames = setOf(
        "sin", "cos", "tan", "asin", "acos", "atan",
        "sqrt", "abs", "ln", "log", "exp", "floor", "ceil"
    )

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val cur = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevIsPostfix = prev is Token.Op && (prev.ch == '!' || prev.ch == '%')
                val prevIsValue = prev is Token.Num || prev is Token.RParen || prevIsPostfix ||
                    (prev is Token.Ident && prev.name.lowercase() !in functionNames)
                val curStartsValue = cur is Token.LParen || cur is Token.Ident || cur is Token.Num
                val isFuncCall = prev is Token.Ident && prev.name.lowercase() in functionNames && cur is Token.LParen
                if (prevIsValue && curStartsValue && !isFuncCall) {
                    out.add(Token.Op('*'))
                }
            }
            out.add(cur)
        }
        return out
    }

    private class Parser(
        private val tokens: List<Token>,
        private val variables: Map<String, Double>,
        private val useDegrees: Boolean
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val op = (peek() as? Token.Op)?.ch
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm()
                    left = if (op == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val op = (peek() as? Token.Op)?.ch
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseUnary()
                    left = when (op) {
                        '*' -> left * right
                        else -> {
                            if (right == 0.0) throw ArithmeticException("Cannot divide by 0")
                            left / right
                        }
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val op = (peek() as? Token.Op)?.ch
            if (op == '+' || op == '-') {
                consume()
                val value = parseUnary()
                return if (op == '-') -value else value
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val op = (peek() as? Token.Op)?.ch
            if (op == '^') {
                consume()
                val exponent = parseUnary()
                return base.pow(exponent)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                val op = (peek() as? Token.Op)?.ch
                when (op) {
                    '!' -> {
                        consume()
                        value = computeFactorial(value)
                    }
                    '%' -> {
                        consume()
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            return when (val tok = peek()) {
                is Token.Num -> {
                    consume()
                    tok.value
                }
                is Token.LParen -> {
                    consume()
                    val v = parseExpression()
                    if (peek() != Token.RParen) {
                        throw IllegalArgumentException("Missing closing parenthesis")
                    }
                    consume()
                    v
                }
                is Token.Ident -> {
                    consume()
                    val lower = tok.name.lowercase()
                    if (lower in functionNames) {
                        val arg = if (peek() == Token.LParen) {
                            consume()
                            val inner = parseExpression()
                            if (peek() != Token.RParen) {
                                throw IllegalArgumentException("Missing closing parenthesis for $lower")
                            }
                            consume()
                            inner
                        } else {
                            parseUnary()
                        }
                        applyFunction(lower, arg)
                    } else {
                        resolveVariable(tok.name)
                    }
                }
                else -> throw IllegalArgumentException("Expected number or expression")
            }
        }

        private fun computeFactorial(value: Double): Double {
            if (value < 0.0 || abs(value - value.roundToInt()) > 1e-9) {
                throw ArithmeticException("Invalid factorial input")
            }
            val n = value.roundToInt()
            if (n > MAX_FACTORIAL) {
                throw ArithmeticException("Overflow")
            }
            var acc = 1.0
            for (i in 2..n) acc *= i
            return acc
        }

        private fun resolveVariable(name: String): Double {
            variables[name]?.let { return it }
            val lower = name.lowercase()
            variables.entries.firstOrNull { it.key.lowercase() == lower }?.let { return it.value }
            return when (lower) {
                "pi" -> Math.PI
                "e" -> Math.E
                else -> throw IllegalArgumentException("Unknown variable: $name")
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val angle = if (useDegrees) Math.toRadians(arg) else arg
            return when (name) {
                "sin" -> sin(angle).let { if (abs(it) < TRIG_EPSILON) 0.0 else it }
                "cos" -> cos(angle).let { if (abs(it) < TRIG_EPSILON) 0.0 else it }
                "tan" -> {
                    if (abs(cos(angle)) < TRIG_EPSILON) throw ArithmeticException("Undefined")
                    tan(angle).let { if (abs(it) < TRIG_EPSILON) 0.0 else it }
                }
                "asin" -> if (useDegrees) Math.toDegrees(asin(arg)) else asin(arg)
                "acos" -> if (useDegrees) Math.toDegrees(acos(arg)) else acos(arg)
                "atan" -> if (useDegrees) Math.toDegrees(atan(arg)) else atan(arg)
                "sqrt" -> {
                    if (arg < 0) throw ArithmeticException("Invalid input")
                    sqrt(arg)
                }
                "abs" -> abs(arg)
                "ln" -> {
                    if (arg <= 0) throw ArithmeticException("Invalid input")
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0) throw ArithmeticException("Invalid input")
                    log10(arg)
                }
                "exp" -> exp(arg)
                "floor" -> floor(arg)
                "ceil" -> ceil(arg)
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }
    }
}
