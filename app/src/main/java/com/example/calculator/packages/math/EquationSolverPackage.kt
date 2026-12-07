package com.example.calculator.packages.math

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageNumberField
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.packages.common.PackageSectionCard
import com.example.calculator.ui.components.CalculatorIcons

object EquationSolverPackage : CalculatorPackage {
    override val id = "equation_solver"
    override val name = "Equation Solver"
    override val shortName = "Solve"
    override val description = "Solve linear, quadratic, and 2×2 simultaneous linear equations."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.Functions
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var mode by remember { mutableIntStateOf(1) } // 0 = Linear, 1 = Quadratic, 2 = 2x2

        var a by remember { mutableStateOf("1") }
        var b by remember { mutableStateOf("-5") }
        var c by remember { mutableStateOf("6") }

        // 2x2 system
        var a1 by remember { mutableStateOf("2") }
        var b1 by remember { mutableStateOf("1") }
        var c1 by remember { mutableStateOf("7") }
        var a2 by remember { mutableStateOf("1") }
        var b2 by remember { mutableStateOf("-1") }
        var c2 by remember { mutableStateOf("2") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Linear", "Quadratic", "2×2 System").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 3),
                        onClick = { mode = idx },
                        selected = mode == idx,
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }

            when (mode) {
                0 -> {
                    Text(
                        text = "Solve:  ax + b = 0",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PackageNumberField(a, { a = it }, "a", Modifier.weight(1f), allowNegative = true)
                        PackageNumberField(b, { b = it }, "b", Modifier.weight(1f), allowNegative = true)
                    }
                    val res = MathPackageEngines.solveLinear(
                        a.toDoubleOrNull() ?: 0.0,
                        b.toDoubleOrNull() ?: 0.0
                    )
                    res.fold(
                        onSuccess = { x ->
                            val xStr = formatDouble(x, 6)
                            PackageResultCard(
                                title = "Solution (x)",
                                primaryValue = "x = $xStr",
                                onApply = { onApplyResult(xStr, "${a}x + $b = 0") }
                            )
                        },
                        onFailure = { err ->
                            PackageResultCard(title = "Solution", primaryValue = err.message ?: "Error", applyButtonLabel = null)
                        }
                    )
                }

                1 -> {
                    Text(
                        text = "Solve:  ax² + bx + c = 0",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PackageNumberField(a, { a = it }, "a", Modifier.weight(1f), allowNegative = true)
                        PackageNumberField(b, { b = it }, "b", Modifier.weight(1f), allowNegative = true)
                        PackageNumberField(c, { c = it }, "c", Modifier.weight(1f), allowNegative = true)
                    }
                    val res = MathPackageEngines.solveQuadratic(
                        a.toDoubleOrNull() ?: 0.0,
                        b.toDoubleOrNull() ?: 0.0,
                        c.toDoubleOrNull() ?: 0.0
                    )
                    res.fold(
                        onSuccess = { sol ->
                            PackageResultCard(
                                title = "Roots",
                                primaryValue = sol.rootSummary,
                                breakdown = listOf(
                                    "Discriminant (Δ)" to formatDouble(sol.discriminant, 4),
                                    "Vertex" to "(${formatDouble(sol.vertexX, 3)}, ${formatDouble(sol.vertexY, 3)})"
                                ),
                                applyButtonLabel = sol.primaryNumeric?.let { "Use x₁ in calculator" },
                                onApply = sol.primaryNumeric?.let { x1 ->
                                    { onApplyResult(formatDouble(x1, 6), "${a}x² + ${b}x + $c = 0") }
                                }
                            )
                        },
                        onFailure = { err ->
                            PackageResultCard(title = "Roots", primaryValue = err.message ?: "Error", applyButtonLabel = null)
                        }
                    )
                }

                2 -> {
                    PackageSectionCard(title = "Equation 1:  a₁x + b₁y = c₁") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PackageNumberField(a1, { a1 = it }, "a₁", Modifier.weight(1f), allowNegative = true)
                            PackageNumberField(b1, { b1 = it }, "b₁", Modifier.weight(1f), allowNegative = true)
                            PackageNumberField(c1, { c1 = it }, "c₁", Modifier.weight(1f), allowNegative = true)
                        }
                    }
                    PackageSectionCard(title = "Equation 2:  a₂x + b₂y = c₂") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PackageNumberField(a2, { a2 = it }, "a₂", Modifier.weight(1f), allowNegative = true)
                            PackageNumberField(b2, { b2 = it }, "b₂", Modifier.weight(1f), allowNegative = true)
                            PackageNumberField(c2, { c2 = it }, "c₂", Modifier.weight(1f), allowNegative = true)
                        }
                    }
                    val res = MathPackageEngines.solveSystem2x2(
                        a1.toDoubleOrNull() ?: 0.0, b1.toDoubleOrNull() ?: 0.0, c1.toDoubleOrNull() ?: 0.0,
                        a2.toDoubleOrNull() ?: 0.0, b2.toDoubleOrNull() ?: 0.0, c2.toDoubleOrNull() ?: 0.0
                    )
                    res.fold(
                        onSuccess = { sys ->
                            val xStr = formatDouble(sys.x, 5)
                            val yStr = formatDouble(sys.y, 5)
                            PackageResultCard(
                                title = "System solution",
                                primaryValue = "x = $xStr,  y = $yStr",
                                breakdown = listOf("Determinant" to formatDouble(sys.determinant, 4)),
                                applyButtonLabel = "Use x in calculator",
                                onApply = { onApplyResult(xStr, "2×2 system x") }
                            )
                        },
                        onFailure = { err ->
                            PackageResultCard(title = "System solution", primaryValue = err.message ?: "Error", applyButtonLabel = null)
                        }
                    )
                }
            }
        }
    }
}
