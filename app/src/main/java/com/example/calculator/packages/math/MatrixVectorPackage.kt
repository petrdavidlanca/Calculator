package com.example.calculator.packages.math

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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

private enum class MatrixOp(val label: String) {
    ADD("A + B"),
    SUB("A − B"),
    MUL("A × B"),
    DET("det(A)"),
    TRANSPOSE("Aᵀ"),
    INVERSE("A⁻¹")
}

object MatrixVectorPackage : CalculatorPackage {
    override val id = "matrix_vector"
    override val name = "Matrix & Vector Operations"
    override val shortName = "Matrix"
    override val description = "Determinant, inverse, transpose, dot/cross product, and multiplication."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.Grid
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = 2x2, 1 = 3x3, 2 = 3D Vectors
        var selectedOp by remember { mutableStateOf(MatrixOp.DET) }

        val matA = remember { mutableStateListOf("1", "2", "0", "3", "4", "0", "0", "0", "1") }
        val matB = remember { mutableStateListOf("2", "0", "0", "1", "2", "0", "0", "0", "1") }

        val vecU = remember { mutableStateListOf("3", "4", "0") }
        val vecV = remember { mutableStateListOf("1", "2", "2") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("2×2 Matrix", "3×3 Matrix", "3D Vector").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 3),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }

            if (tab == 0 || tab == 1) {
                val n = if (tab == 0) 2 else 3
                val needsB = selectedOp in setOf(MatrixOp.ADD, MatrixOp.SUB, MatrixOp.MUL)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MatrixOp.entries.forEach { op ->
                        FilterChip(
                            selected = selectedOp == op,
                            onClick = { selectedOp = op },
                            label = { Text(op.label) }
                        )
                    }
                }

                MatrixGridCard("Matrix A ($n×$n)", n, matA)
                if (needsB) {
                    MatrixGridCard("Matrix B ($n×$n)", n, matB)
                }

                val a = Array(n) { r -> DoubleArray(n) { c -> matA[r * 3 + c].toDoubleOrNull() ?: 0.0 } }
                val b = Array(n) { r -> DoubleArray(n) { c -> matB[r * 3 + c].toDoubleOrNull() ?: 0.0 } }

                when (selectedOp) {
                    MatrixOp.DET -> {
                        val det = MathPackageEngines.matrixDeterminant(a)
                        val detStr = formatDouble(det, 5)
                        PackageResultCard(
                            title = "Determinant det(A)",
                            primaryValue = detStr,
                            onApply = { onApplyResult(detStr, "det(${n}×${n} A)") }
                        )
                    }
                    MatrixOp.INVERSE -> {
                        MathPackageEngines.matrixInverse(a).fold(
                            onSuccess = { inv ->
                                PackageResultCard(
                                    title = "Inverse A⁻¹",
                                    primaryValue = formatMatrix(inv),
                                    applyButtonLabel = null
                                )
                            },
                            onFailure = { err ->
                                PackageResultCard(
                                    title = "Inverse A⁻¹",
                                    primaryValue = err.message ?: "Singular",
                                    applyButtonLabel = null
                                )
                            }
                        )
                    }
                    else -> {
                        val out = when (selectedOp) {
                            MatrixOp.ADD -> MathPackageEngines.matrixAdd(a, b)
                            MatrixOp.SUB -> MathPackageEngines.matrixSub(a, b)
                            MatrixOp.MUL -> MathPackageEngines.matrixMul(a, b)
                            MatrixOp.TRANSPOSE -> MathPackageEngines.matrixTranspose(a)
                            else -> a
                        }
                        PackageResultCard(
                            title = "Result (${selectedOp.label})",
                            primaryValue = formatMatrix(out),
                            applyButtonLabel = null
                        )
                    }
                }
            } else {
                PackageSectionCard(title = "Vector u = (x, y, z)") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("x", "y", "z").forEachIndexed { i, lbl ->
                            PackageNumberField(vecU[i], { vecU[i] = it }, lbl, Modifier.weight(1f), allowNegative = true)
                        }
                    }
                }
                PackageSectionCard(title = "Vector v = (x, y, z)") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("x", "y", "z").forEachIndexed { i, lbl ->
                            PackageNumberField(vecV[i], { vecV[i] = it }, lbl, Modifier.weight(1f), allowNegative = true)
                        }
                    }
                }

                val u = DoubleArray(3) { vecU[it].toDoubleOrNull() ?: 0.0 }
                val v = DoubleArray(3) { vecV[it].toDoubleOrNull() ?: 0.0 }
                val dot = MathPackageEngines.vectorDot(u, v)
                val cross = MathPackageEngines.vectorCross(u, v)
                val magU = MathPackageEngines.vectorMagnitude(u)
                val magV = MathPackageEngines.vectorMagnitude(v)
                val angle = MathPackageEngines.vectorAngleDegrees(u, v).getOrNull()

                val dotStr = formatDouble(dot, 4)
                PackageResultCard(
                    title = "Dot product (u · v)",
                    primaryValue = dotStr,
                    breakdown = listOf(
                        "Cross (u × v)" to "(${formatDouble(cross[0], 3)}, ${formatDouble(cross[1], 3)}, ${formatDouble(cross[2], 3)})",
                        "|u|" to formatDouble(magU, 4),
                        "|v|" to formatDouble(magV, 4),
                        "Angle θ" to (angle?.let { "${formatDouble(it, 2)}°" } ?: "—")
                    ),
                    applyButtonLabel = "Use dot product in calculator",
                    onApply = { onApplyResult(dotStr, "u · v") }
                )
            }
        }
    }

    private fun formatMatrix(m: Array<DoubleArray>): String =
        m.joinToString("\n") { row ->
            "[ " + row.joinToString("  ") { formatDouble(it, 3) } + " ]"
        }
}

@Composable
private fun MatrixGridCard(
    title: String,
    n: Int,
    values: MutableList<String>
) {
    PackageSectionCard(title = title) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until n) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until n) {
                        val idx = r * 3 + c
                        PackageNumberField(
                            value = values[idx],
                            onValueChange = { values[idx] = it },
                            label = "r${r + 1}c${c + 1}",
                            modifier = Modifier.weight(1f),
                            allowNegative = true
                        )
                    }
                }
            }
        }
    }
}
