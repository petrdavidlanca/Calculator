package com.example.calculator.domain

import com.example.calculator.packages.PackageInstallState
import com.example.calculator.packages.PackageRegistry

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String
)

data class CalculatorState(
    val equation: String = "",
    val cursorPosition: Int = 0,
    val previousExpression: String = "",
    val previewResult: String = "",
    val periodicFraction: String? = null,
    val calculationSequence: Int = 0,
    val isResultDisplayed: Boolean = false,
    val errorMessage: String? = null,
    val isScientificMode: Boolean = false,
    val isDegreeMode: Boolean = true,
    val history: List<HistoryEntry> = emptyList(),
    val isHistoryPaused: Boolean = false,
    val packages: Map<String, PackageInstallState> = PackageRegistry.defaultStates()
) {
    /** Best numeric value to pre-fill into modular packages (Converter, Loan, etc.). */
    val numericSeedForPackages: String
        get() = previewResult.takeIf { it.isNotBlank() && it.toDoubleOrNull() != null }
            ?: equation.replace('−', '-').takeIf { it.toDoubleOrNull() != null }
            ?: "0"
}
