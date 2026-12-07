package com.example.calculator.packages.finance

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

object TipSplitterPackage : CalculatorPackage {
    override val id = "tip_splitter"
    override val name = "Tip & Bill Splitter"
    override val shortName = "Tip"
    override val description = "Quick tip presets, tax options, and per-person bill splitting."
    override val version = "1.0.0"
    override val category = PackageCategory.FINANCE
    override val icon: ImageVector = CalculatorIcons.Receipt
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val seedBill = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "85"
        }
        var billText by remember { mutableStateOf(seedBill) }
        var tipText by remember { mutableStateOf("15") }
        var taxText by remember { mutableStateOf("0") }
        var people by remember { mutableIntStateOf(2) }

        val presets = listOf(10, 15, 18, 20, 25)
        val tipResult = remember(billText, tipText, taxText, people) {
            FinanceEngines.calculateTip(
                subtotal = billText.toDoubleOrNull() ?: 0.0,
                taxPercent = taxText.toDoubleOrNull() ?: 0.0,
                tipPercent = tipText.toDoubleOrNull() ?: 0.0,
                people = people
            )
        }

        PackageScrollColumn {
            PackageNumberField(
                value = billText,
                onValueChange = { billText = it },
                label = "Bill subtotal"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { pct ->
                    FilterChip(
                        selected = tipText == pct.toString(),
                        onClick = { tipText = pct.toString() },
                        label = { Text("$pct%") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PackageNumberField(
                    value = tipText,
                    onValueChange = { tipText = it },
                    label = "Tip",
                    suffix = "%",
                    modifier = Modifier.weight(1f)
                )
                PackageNumberField(
                    value = taxText,
                    onValueChange = { taxText = it },
                    label = "Tax",
                    suffix = "%",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Split between",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { if (people > 1) people-- },
                        enabled = people > 1
                    ) {
                        Text("−", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "$people",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalIconButton(onClick = { if (people < 99) people++ }) {
                        Text("+", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }

            val result = tipResult.getOrNull()
            if (result != null) {
                val perPersonFormatted = formatDouble(result.perPerson, 2)
                PackageResultCard(
                    title = if (people == 1) "Total bill" else "Per person ($people people)",
                    primaryValue = perPersonFormatted,
                    breakdown = listOf(
                        "Tip ($tipText%)" to formatDouble(result.tipAmount, 2),
                        "Tax ($taxText%)" to formatDouble(result.taxAmount, 2),
                        "Grand total" to formatDouble(result.totalBill, 2)
                    ),
                    onApply = {
                        onApplyResult(
                            perPersonFormatted,
                            "Bill $billText + $tipText% tip ÷ $people"
                        )
                    }
                )
            }
        }
    }
}
