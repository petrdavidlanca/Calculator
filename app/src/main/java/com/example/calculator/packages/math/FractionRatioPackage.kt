package com.example.calculator.packages.math

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.calculator.ui.components.CalculatorIcons
import java.math.BigInteger

object FractionRatioPackage : CalculatorPackage {
    override val id = "fraction_ratio"
    override val name = "Fraction & Ratio Calculator"
    override val shortName = "Fractions"
    override val description = "Exact fraction arithmetic, decimal conversion, and ratio scaling."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.PieChart
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Arithmetic, 1 = Decimal->Frac, 2 = Ratio

        var n1 by remember { mutableStateOf("3") }
        var d1 by remember { mutableStateOf("4") }
        var n2 by remember { mutableStateOf("2") }
        var d2 by remember { mutableStateOf("3") }
        var op by remember { mutableStateOf("+") }

        var decimalText by remember {
            val seed = initialValue.toDoubleOrNull()?.takeIf { it != 0.0 }?.toString() ?: "0.375"
            mutableStateOf(seed)
        }

        var rA by remember { mutableStateOf("16") }
        var rB by remember { mutableStateOf("9") }
        var rC by remember { mutableStateOf("1920") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Fractions", "To Fraction", "Ratio").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 3),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }

            when (tab) {
                0 -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PackageNumberField(n1, { n1 = it }, "Num 1", Modifier.weight(1f), allowNegative = true)
                        PackageNumberField(d1, { d1 = it }, "Den 1", Modifier.weight(1f), allowNegative = true)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("+", "−", "×", "÷").forEach { symbol ->
                            FilterChip(selected = op == symbol, onClick = { op = symbol }, label = { Text(symbol) })
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PackageNumberField(n2, { n2 = it }, "Num 2", Modifier.weight(1f), allowNegative = true)
                        PackageNumberField(d2, { d2 = it }, "Den 2", Modifier.weight(1f), allowNegative = true)
                    }

                    val res = runCatching {
                        val f1 = Rational(BigInteger(n1.trim()), BigInteger(d1.trim())).normalized()
                        val f2 = Rational(BigInteger(n2.trim()), BigInteger(d2.trim())).normalized()
                        when (op) {
                            "+" -> f1 + f2
                            "−" -> f1 - f2
                            "×" -> f1 * f2
                            else -> f1 / f2
                        }
                    }

                    res.fold(
                        onSuccess = { frac ->
                            val decStr = formatDouble(frac.toDouble(), 6)
                            PackageResultCard(
                                title = "Simplified fraction",
                                primaryValue = frac.formatSimple(),
                                breakdown = listOf(
                                    "Mixed number" to frac.formatMixed(),
                                    "Decimal" to decStr
                                ),
                                applyButtonLabel = "Use decimal in calculator",
                                onApply = { onApplyResult(decStr, "$n1/$d1 $op $n2/$d2") }
                            )
                        },
                        onFailure = {
                            PackageResultCard(
                                title = "Simplified fraction",
                                primaryValue = "Enter valid non-zero denominators",
                                applyButtonLabel = null
                            )
                        }
                    )
                }

                1 -> {
                    PackageNumberField(
                        value = decimalText,
                        onValueChange = { decimalText = it },
                        label = "Decimal number",
                        allowNegative = true
                    )
                    val dec = decimalText.toDoubleOrNull()
                    if (dec != null) {
                        val frac = MathPackageEngines.decimalToFraction(dec)
                        PackageResultCard(
                            title = "Exact fraction",
                            primaryValue = frac.formatSimple(),
                            breakdown = listOf(
                                "Mixed form" to frac.formatMixed(),
                                "Decimal check" to formatDouble(frac.toDouble(), 6)
                            ),
                            applyButtonLabel = "Use decimal in calculator",
                            onApply = { onApplyResult(formatDouble(frac.toDouble(), 6), frac.formatSimple()) }
                        )
                    }
                }

                2 -> {
                    Text(
                        text = "Proportion:  A : B  =  C : ?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PackageNumberField(rA, { rA = it }, "A", Modifier.weight(1f))
                        PackageNumberField(rB, { rB = it }, "B", Modifier.weight(1f))
                        PackageNumberField(rC, { rC = it }, "C", Modifier.weight(1f))
                    }
                    val res = MathPackageEngines.solveRatio(
                        rA.toDoubleOrNull() ?: 0.0,
                        rB.toDoubleOrNull() ?: 0.0,
                        rC.toDoubleOrNull() ?: 0.0
                    ).getOrNull()

                    if (res != null) {
                        val dStr = formatDouble(res, 4)
                        PackageResultCard(
                            title = "Scaled value (?)",
                            primaryValue = dStr,
                            breakdown = listOf("Ratio" to "$rA : $rB = $rC : $dStr"),
                            onApply = { onApplyResult(dStr, "Ratio $rA:$rB = $rC:$dStr") }
                        )
                    }
                }
            }
        }
    }
}
