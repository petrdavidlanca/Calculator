package com.example.calculator.packages

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class PackageCategory(val label: String) {
    CONVERSIONS("Conversions"),
    FINANCE("Finance"),
    MATH("Math & STEM"),
    DEVELOPER("Developer"),
    EVERYDAY("Everyday"),
    INPUT("Smart Input")
}

data class PackageInstallState(
    val packageId: String,
    val isInstalled: Boolean,
    val isEnabled: Boolean
)

/**
 * Contract for every modular calculator extension package.
 * New packages only need to implement this interface and register in [PackageRegistry].
 */
interface CalculatorPackage {
    val id: String
    val name: String
    val shortName: String
    val description: String
    val version: String
    val category: PackageCategory
    val icon: ImageVector
    val isImplemented: Boolean
    val defaultInstalled: Boolean

    @Composable
    fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    )
}
