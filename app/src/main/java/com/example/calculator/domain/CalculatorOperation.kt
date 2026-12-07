package com.example.calculator.domain

sealed class CalculatorOperation(val symbol: String) {
    data object Add : CalculatorOperation("+")
    data object Subtract : CalculatorOperation("−")
    data object Multiply : CalculatorOperation("×")
    data object Divide : CalculatorOperation("÷")
    data object Power : CalculatorOperation("^")

    companion object {
        fun fromSymbol(symbol: String): CalculatorOperation? = when (symbol) {
            "+" -> Add
            "-", "−" -> Subtract
            "*", "×" -> Multiply
            "/", "÷" -> Divide
            "^" -> Power
            else -> null
        }
    }
}

enum class ScientificFunction(val symbol: String, val label: String) {
    Sin("sin", "Sine"),
    Cos("cos", "Cosine"),
    Tan("tan", "Tangent"),
    Sqrt("√", "Square Root"),
    Square("x²", "Square"),
    Reciprocal("1/x", "Reciprocal"),
    Ln("ln", "Natural Logarithm"),
    Log10("log", "Base-10 Logarithm"),
    Factorial("n!", "Factorial")
}

enum class ScientificConstant(val symbol: String, val label: String, val value: Double) {
    Pi("π", "Pi", Math.PI),
    E("e", "Euler's number", Math.E)
}
