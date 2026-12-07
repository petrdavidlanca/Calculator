package com.example.calculator.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator.data.CalculatorStorage
import com.example.calculator.domain.CalculatorAction
import com.example.calculator.domain.CalculatorOperation
import com.example.calculator.domain.CalculatorState
import com.example.calculator.domain.HistoryEntry
import com.example.calculator.domain.ScientificConstant
import com.example.calculator.domain.ScientificFunction
import com.example.calculator.packages.PackageInstallState
import com.example.calculator.packages.PackageRegistry
import com.example.calculator.packages.common.MathExpressionParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel(
    private val storage: CalculatorStorage? = null
) : ViewModel() {

    private val initialHistory = storage?.loadHistory().orEmpty()
    private val initialHistoryPaused = storage?.loadHistoryPaused() ?: false
    private val initialPackages = storage?.loadPackageStates() ?: PackageRegistry.defaultStates()
    private var nextHistoryId: Long = (initialHistory.maxOfOrNull { it.id } ?: 0L) + 1L

    private val _state = MutableStateFlow(
        CalculatorState(
            history = initialHistory,
            isHistoryPaused = initialHistoryPaused,
            packages = initialPackages
        )
    )
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    companion object {
        private const val MAX_EQUATION_LENGTH = 80
        private const val MAX_HISTORY_ENTRIES = 50
        private val BINARY_OPS = setOf('+', '−', '-', '×', '÷', '^')
        private val FUNCTION_TOKENS = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")

        fun factory(storage: CalculatorStorage): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CalculatorViewModel(storage) as T
                }
            }
    }

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> insertDigit(action.number)
            is CalculatorAction.Decimal -> insertDecimal()
            is CalculatorAction.Clear -> clear()
            is CalculatorAction.Delete -> deleteAtCursor()
            is CalculatorAction.Operation -> insertOperation(action.operation)
            is CalculatorAction.Calculate -> evaluateEquation()
            is CalculatorAction.Percent -> insertPercent()
            is CalculatorAction.Parenthesis -> insertSmartParenthesis()
            is CalculatorAction.ToggleSign -> toggleSignAtCursor()
            is CalculatorAction.Scientific -> insertScientific(action.function)
            is CalculatorAction.Constant -> insertConstant(action.constant)
            is CalculatorAction.SetCursor -> setCursor(action.position)
            is CalculatorAction.ToggleScientificMode -> toggleScientificMode()
            is CalculatorAction.ToggleAngleUnit -> toggleAngleUnit()
            is CalculatorAction.SelectHistoryEntry -> selectHistoryEntry(action.entry)
            is CalculatorAction.ClearHistory -> clearHistory()
            is CalculatorAction.ToggleHistoryPaused -> toggleHistoryPaused()
            is CalculatorAction.InstallPackage -> installPackage(action.packageId)
            is CalculatorAction.UninstallPackage -> uninstallPackage(action.packageId)
            is CalculatorAction.SetPackageEnabled -> setPackageEnabled(action.packageId, action.enabled)
            is CalculatorAction.ApplyExternalResult -> applyExternalResult(action.result, action.expression)
        }
    }

    private fun CalculatorState.withEquation(
        newEquation: String,
        newCursor: Int,
        previousExpression: String = this.previousExpression,
        isResultDisplayed: Boolean = false,
        errorMessage: String? = null
    ): CalculatorState {
        val clampedCursor = newCursor.coerceIn(0, newEquation.length)
        val (preview, fraction) = if (errorMessage == null && !isResultDisplayed) {
            computeLivePreview(newEquation, isDegreeMode)
        } else {
            "" to null
        }
        return copy(
            equation = newEquation,
            cursorPosition = clampedCursor,
            previousExpression = previousExpression,
            previewResult = preview,
            periodicFraction = fraction,
            isResultDisplayed = isResultDisplayed,
            errorMessage = errorMessage
        )
    }

    private fun setCursor(position: Int) {
        _state.update { current ->
            val clamped = position.coerceIn(0, current.equation.length)
            current.copy(
                cursorPosition = clamped,
                // If user moves cursor inside a finished result, switch back to editing mode
                isResultDisplayed = current.isResultDisplayed && clamped == current.equation.length
            )
        }
    }

    private fun insertDigit(digit: Int) {
        _state.update { current ->
            val digitStr = digit.toString()
            if (current.errorMessage != null || (current.isResultDisplayed && current.cursorPosition == current.equation.length)) {
                return@update current.withEquation(
                    newEquation = digitStr,
                    newCursor = 1,
                    previousExpression = ""
                )
            }
            if (current.equation.length >= MAX_EQUATION_LENGTH) return@update current

            val cursor = current.cursorPosition.coerceIn(0, current.equation.length)
            val before = current.equation.substring(0, cursor)
            val after = current.equation.substring(cursor)

            // Replace a standalone leading zero in the current number token (e.g. "0" + "5" -> "5")
            val isStandaloneZero = before.endsWith("0") &&
                (before.length == 1 || (!before[before.length - 2].isDigit() && before[before.length - 2] != '.'))

            val updated = if (isStandaloneZero) {
                before.dropLast(1) + digitStr + after
            } else {
                before + digitStr + after
            }
            val newCursor = if (isStandaloneZero) cursor else cursor + 1
            current.withEquation(updated, newCursor)
        }
    }

    private fun insertDecimal() {
        _state.update { current ->
            if (current.errorMessage != null || (current.isResultDisplayed && current.cursorPosition == current.equation.length)) {
                return@update current.withEquation(
                    newEquation = "0.",
                    newCursor = 2,
                    previousExpression = ""
                )
            }
            if (current.equation.length >= MAX_EQUATION_LENGTH) return@update current

            val cursor = current.cursorPosition.coerceIn(0, current.equation.length)
            val (tokenStart, tokenEnd) = numberTokenBounds(current.equation, cursor)
            val currentToken = current.equation.substring(tokenStart, tokenEnd)
            if (currentToken.contains('.')) return@update current

            val charBefore = current.equation.getOrNull(cursor - 1)
            val toInsert = if (charBefore != null && charBefore.isDigit()) "." else "0."
            val updated = current.equation.substring(0, cursor) + toInsert + current.equation.substring(cursor)
            current.withEquation(updated, cursor + toInsert.length)
        }
    }

    private fun insertOperation(operation: CalculatorOperation) {
        _state.update { current ->
            val eq = if (current.errorMessage != null) "" else current.equation
            val cursor = current.cursorPosition.coerceIn(0, eq.length)
            val sym = operation.symbol

            if (eq.isEmpty()) {
                return@update if (operation is CalculatorOperation.Subtract) {
                    current.withEquation(sym, 1, previousExpression = "")
                } else {
                    current
                }
            }
            if (eq.length >= MAX_EQUATION_LENGTH) return@update current

            val before = eq.substring(0, cursor)
            val after = eq.substring(cursor)
            val prevChar = before.lastOrNull()

            // Prevent putting binary ops (except unary minus) at index 0 or right after '('
            if ((prevChar == null || prevChar == '(') && operation !is CalculatorOperation.Subtract) {
                return@update current
            }

            // Replace immediately preceding binary operator cleanly
            if (prevChar != null && prevChar in BINARY_OPS) {
                // Keep unary minus at start if user tries to replace it with ×/÷/+
                if (before.length == 1 && operation !is CalculatorOperation.Subtract) {
                    return@update current
                }
                val updated = before.dropLast(1) + sym + after
                return@update current.withEquation(updated, cursor)
            }

            val updated = before + sym + after
            current.withEquation(updated, cursor + sym.length)
        }
    }

    private fun deleteAtCursor() {
        _state.update { current ->
            if (current.errorMessage != null) {
                return@update current.copy(errorMessage = null)
            }
            val cursor = current.cursorPosition.coerceIn(0, current.equation.length)
            if (cursor == 0 || current.equation.isEmpty()) return@update current

            val before = current.equation.substring(0, cursor)
            val after = current.equation.substring(cursor)

            val matchedFunc = FUNCTION_TOKENS.firstOrNull { before.endsWith(it) }
            val deleteCount = matchedFunc?.length ?: 1
            val newBefore = before.dropLast(deleteCount)
            current.withEquation(newBefore + after, cursor - deleteCount)
        }
    }

    private fun clear() {
        _state.update { current ->
            current.copy(
                equation = "",
                cursorPosition = 0,
                previousExpression = "",
                previewResult = "",
                periodicFraction = null,
                isResultDisplayed = false,
                errorMessage = null
            )
        }
    }

    private fun insertSmartParenthesis() {
        _state.update { current ->
            if (current.errorMessage != null) {
                return@update current.withEquation("(", 1, previousExpression = "")
            }
            if (current.equation.length >= MAX_EQUATION_LENGTH) return@update current

            val eq = current.equation
            val cursor = current.cursorPosition.coerceIn(0, eq.length)
            val before = eq.substring(0, cursor)
            val after = eq.substring(cursor)

            val unclosed = before.count { it == '(' } - before.count { it == ')' }
            val prev = before.lastOrNull()
            val canClose = unclosed > 0 && prev != null &&
                (prev.isDigit() || prev == ')' || prev == 'π' || prev == 'e' || prev == '!' || prev == '%')

            val paren = if (canClose) ")" else "("
            current.withEquation(before + paren + after, cursor + 1)
        }
    }

    private fun insertPercent() {
        _state.update { current ->
            if (current.errorMessage != null) return@update current
            val cursor = current.cursorPosition.coerceIn(0, current.equation.length)
            val prev = current.equation.getOrNull(cursor - 1) ?: return@update current
            if (!prev.isDigit() && prev != ')' && prev != 'π' && prev != 'e') return@update current
            if (current.equation.length >= MAX_EQUATION_LENGTH) return@update current

            val updated = current.equation.substring(0, cursor) + "%" + current.equation.substring(cursor)
            current.withEquation(updated, cursor + 1)
        }
    }

    private fun toggleSignAtCursor() {
        _state.update { current ->
            if (current.errorMessage != null) return@update current
            val eq = current.equation
            val cursor = current.cursorPosition.coerceIn(0, eq.length)

            if (eq.isEmpty()) {
                return@update current.withEquation("−", 1)
            }

            val (tokenStart, tokenEnd) = numberTokenBounds(eq, cursor)
            if (tokenStart == tokenEnd) {
                val updated = eq.substring(0, cursor) + "−" + eq.substring(cursor)
                return@update current.withEquation(updated, cursor + 1)
            }

            // Check if a unary minus immediately precedes this number token
            val charBeforeToken = eq.getOrNull(tokenStart - 1)
            val charTwoBefore = eq.getOrNull(tokenStart - 2)
            val hasUnaryMinus = (charBeforeToken == '−' || charBeforeToken == '-') &&
                (tokenStart - 1 == 0 || charTwoBefore == '(' || charTwoBefore in BINARY_OPS)

            return@update if (hasUnaryMinus) {
                val updated = eq.removeRange(tokenStart - 1, tokenStart)
                current.withEquation(updated, (cursor - 1).coerceAtLeast(0))
            } else {
                val updated = eq.substring(0, tokenStart) + "−" + eq.substring(tokenStart)
                current.withEquation(updated, cursor + 1)
            }
        }
    }

    private fun insertScientific(function: ScientificFunction) {
        _state.update { current ->
            val eq = if (current.errorMessage != null) "" else current.equation
            val cursor = current.cursorPosition.coerceIn(0, eq.length)
            if (eq.length + 5 >= MAX_EQUATION_LENGTH) return@update current

            val isPlainNumber = eq.isNotEmpty() && eq.replace('−', '-').toDoubleOrNull() != null

            when (function) {
                ScientificFunction.Square -> {
                    if (eq.isEmpty()) return@update current
                    val updated = eq.substring(0, cursor) + "^2" + eq.substring(cursor)
                    current.withEquation(updated, cursor + 2)
                }
                ScientificFunction.Factorial -> {
                    if (eq.isEmpty()) return@update current
                    val updated = eq.substring(0, cursor) + "!" + eq.substring(cursor)
                    current.withEquation(updated, cursor + 1)
                }
                ScientificFunction.Reciprocal -> {
                    if (isPlainNumber && cursor == eq.length) {
                        val wrapped = "1÷($eq)"
                        current.withEquation(wrapped, wrapped.length)
                    } else {
                        val ins = "1÷("
                        val updated = eq.substring(0, cursor) + ins + eq.substring(cursor)
                        current.withEquation(updated, cursor + ins.length)
                    }
                }
                ScientificFunction.Sin,
                ScientificFunction.Cos,
                ScientificFunction.Tan,
                ScientificFunction.Ln,
                ScientificFunction.Log10,
                ScientificFunction.Sqrt -> {
                    val prefix = "${function.symbol}("
                    if (isPlainNumber && cursor == eq.length) {
                        val wrapped = "$prefix$eq)"
                        current.withEquation(wrapped, wrapped.length)
                    } else {
                        val updated = eq.substring(0, cursor) + prefix + eq.substring(cursor)
                        current.withEquation(updated, cursor + prefix.length)
                    }
                }
            }
        }
    }

    private fun insertConstant(constant: ScientificConstant) {
        _state.update { current ->
            if (current.errorMessage != null || (current.isResultDisplayed && current.cursorPosition == current.equation.length)) {
                return@update current.withEquation(
                    newEquation = constant.symbol,
                    newCursor = constant.symbol.length,
                    previousExpression = ""
                )
            }
            if (current.equation.length >= MAX_EQUATION_LENGTH) return@update current
            val cursor = current.cursorPosition.coerceIn(0, current.equation.length)
            val updated = current.equation.substring(0, cursor) + constant.symbol + current.equation.substring(cursor)
            current.withEquation(updated, cursor + constant.symbol.length)
        }
    }

    private fun evaluateEquation() {
        _state.update { current ->
            val rawEq = current.equation.trim()
            if (rawEq.isEmpty()) return@update current

            val eval = MathExpressionParser.evaluate(
                expression = rawEq,
                useDegrees = current.isDegreeMode,
                autoCloseParentheses = true
            )

            eval.fold(
                onSuccess = { value ->
                    val formatted = MathExpressionParser.formatDouble(value, maxScale = 10)
                    val periodic = MathExpressionParser.formatPeriodicFraction(value)
                    val displayEq = autoCloseDisplay(rawEq)
                    val isTrivialLiteral = rawEq.replace('−', '-') == formatted
                    val updatedHistory = if (!current.isHistoryPaused && !isTrivialLiteral) {
                        appendHistory(current.history, displayEq, formatted)
                    } else {
                        current.history
                    }
                    current.copy(
                        equation = formatted,
                        cursorPosition = formatted.length,
                        previousExpression = "$displayEq =",
                        previewResult = "",
                        periodicFraction = periodic,
                        calculationSequence = current.calculationSequence + 1,
                        isResultDisplayed = true,
                        errorMessage = null,
                        history = updatedHistory
                    )
                },
                onFailure = { err ->
                    current.copy(
                        errorMessage = err.message ?: "Error",
                        previewResult = "",
                        periodicFraction = null
                    )
                }
            )
        }
    }

    private fun computeLivePreview(equation: String, useDegrees: Boolean): Pair<String, String?> {
        val trimmed = equation.trim()
        if (trimmed.isEmpty()) return "" to null
        // Don't show redundant preview for a plain number literal
        if (trimmed.replace('−', '-').toDoubleOrNull() != null) return "" to null

        return MathExpressionParser.evaluate(
            expression = trimmed,
            useDegrees = useDegrees,
            autoCloseParentheses = true
        ).fold(
            onSuccess = { value ->
                val formatted = MathExpressionParser.formatDouble(value, maxScale = 10)
                val periodic = MathExpressionParser.formatPeriodicFraction(value)
                formatted to periodic
            },
            onFailure = { "" to null }
        )
    }

    private fun autoCloseDisplay(expr: String): String {
        val opens = expr.count { it == '(' }
        val closes = expr.count { it == ')' }
        return if (opens > closes) expr + ")".repeat(opens - closes) else expr
    }

    private fun numberTokenBounds(text: String, cursor: Int): Pair<Int, Int> {
        var start = cursor
        while (start > 0 && (text[start - 1].isDigit() || text[start - 1] == '.')) {
            start--
        }
        var end = cursor
        while (end < text.length && (text[end].isDigit() || text[end] == '.')) {
            end++
        }
        return start to end
    }

    private fun toggleScientificMode() {
        _state.update { it.copy(isScientificMode = !it.isScientificMode) }
    }

    private fun toggleAngleUnit() {
        _state.update { current ->
            val nextDegree = !current.isDegreeMode
            val (preview, periodic) = if (current.errorMessage == null && !current.isResultDisplayed) {
                computeLivePreview(current.equation, nextDegree)
            } else {
                "" to current.periodicFraction
            }
            current.copy(
                isDegreeMode = nextDegree,
                previewResult = preview,
                periodicFraction = periodic
            )
        }
    }

    private fun selectHistoryEntry(entry: HistoryEntry) {
        _state.update { current ->
            val periodic = entry.result.toDoubleOrNull()?.let { MathExpressionParser.formatPeriodicFraction(it) }
            current.copy(
                equation = entry.result,
                cursorPosition = entry.result.length,
                previousExpression = "${entry.expression} =",
                previewResult = "",
                periodicFraction = periodic,
                isResultDisplayed = true,
                errorMessage = null
            )
        }
    }

    private fun clearHistory() {
        storage?.saveHistory(emptyList())
        _state.update { it.copy(history = emptyList()) }
    }

    private fun toggleHistoryPaused() {
        _state.update { current ->
            val nextPaused = !current.isHistoryPaused
            storage?.saveHistoryPaused(nextPaused)
            current.copy(isHistoryPaused = nextPaused)
        }
    }

    private fun installPackage(packageId: String) {
        if (PackageRegistry.findById(packageId) == null) return
        _state.update { current ->
            val updated = current.packages.toMutableMap()
            updated[packageId] = PackageInstallState(
                packageId = packageId,
                isInstalled = true,
                isEnabled = true
            )
            storage?.savePackageStates(updated)
            current.copy(packages = updated)
        }
    }

    private fun uninstallPackage(packageId: String) {
        if (PackageRegistry.findById(packageId) == null) return
        _state.update { current ->
            val updated = current.packages.toMutableMap()
            updated[packageId] = PackageInstallState(
                packageId = packageId,
                isInstalled = false,
                isEnabled = false
            )
            storage?.savePackageStates(updated)
            current.copy(packages = updated)
        }
    }

    private fun setPackageEnabled(packageId: String, enabled: Boolean) {
        _state.update { current ->
            val existing = current.packages[packageId] ?: return@update current
            if (!existing.isInstalled) return@update current
            val updated = current.packages.toMutableMap()
            updated[packageId] = existing.copy(isEnabled = enabled)
            storage?.savePackageStates(updated)
            current.copy(packages = updated)
        }
    }

    private fun applyExternalResult(result: String, expression: String?) {
        _state.update { current ->
            val updatedHistory = if (!current.isHistoryPaused && !expression.isNullOrBlank()) {
                appendHistory(current.history, expression, result)
            } else {
                current.history
            }
            current.copy(
                equation = result,
                cursorPosition = result.length,
                previousExpression = if (!expression.isNullOrBlank()) "$expression =" else "",
                previewResult = "",
                periodicFraction = result.toDoubleOrNull()?.let { MathExpressionParser.formatPeriodicFraction(it) },
                isResultDisplayed = true,
                errorMessage = null,
                history = updatedHistory
            )
        }
    }

    private fun appendHistory(
        existing: List<HistoryEntry>,
        expression: String,
        result: String
    ): List<HistoryEntry> {
        val entry = HistoryEntry(
            id = nextHistoryId++,
            expression = expression,
            result = result
        )
        val updated = (listOf(entry) + existing).take(MAX_HISTORY_ENTRIES)
        storage?.saveHistory(updated)
        return updated
    }
}
