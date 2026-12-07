package com.example.calculator.domain

sealed interface CalculatorAction {
    data class Number(val number: Int) : CalculatorAction
    data object Decimal : CalculatorAction
    data object Clear : CalculatorAction
    data object Delete : CalculatorAction
    data class Operation(val operation: CalculatorOperation) : CalculatorAction
    data object Calculate : CalculatorAction
    data object Percent : CalculatorAction
    data object Parenthesis : CalculatorAction
    data object ToggleSign : CalculatorAction
    data class Scientific(val function: ScientificFunction) : CalculatorAction
    data class Constant(val constant: ScientificConstant) : CalculatorAction
    data class SetCursor(val position: Int) : CalculatorAction
    data object ToggleScientificMode : CalculatorAction
    data object ToggleAngleUnit : CalculatorAction
    data class SelectHistoryEntry(val entry: HistoryEntry) : CalculatorAction
    data object ClearHistory : CalculatorAction
    data object ToggleHistoryPaused : CalculatorAction
    data class InstallPackage(val packageId: String) : CalculatorAction
    data class UninstallPackage(val packageId: String) : CalculatorAction
    data class SetPackageEnabled(val packageId: String, val enabled: Boolean) : CalculatorAction
    data class ApplyExternalResult(val result: String, val expression: String? = null) : CalculatorAction
}
