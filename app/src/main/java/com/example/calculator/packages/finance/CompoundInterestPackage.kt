package com.example.calculator.packages.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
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

object CompoundInterestPackage : CalculatorPackage {
    override val id = "compound_interest"
    override val name = "Compound Interest & Savings"
    override val shortName = "Savings"
    override val description = "Project future value with recurring deposits and compounding."
    override val version = "1.0.0"
    override val category = PackageCategory.FINANCE
    override val icon: ImageVector = CalculatorIcons.TrendingUp
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val seedDeposit = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "5000"
        }
        var initialText by remember { mutableStateOf(seedDeposit) }
        var monthlyText by remember { mutableStateOf("200") }
        var rateText by remember { mutableStateOf("7") }
        var yearsText by remember { mutableStateOf("10") }
        var compoundsPerYear by remember { mutableIntStateOf(12) }

        val res = remember(initialText, monthlyText, rateText, yearsText, compoundsPerYear) {
            FinanceEngines.calculateCompoundInterest(
                initialDeposit = initialText.toDoubleOrNull() ?: 0.0,
                monthlyContribution = monthlyText.toDoubleOrNull() ?: 0.0,
                annualRatePercent = rateText.toDoubleOrNull() ?: 0.0,
                years = yearsText.toDoubleOrNull() ?: 0.0,
                compoundsPerYear = compoundsPerYear
            ).getOrNull()
        }

        PackageScrollColumn {
            PackageNumberField(
                value = initialText,
                onValueChange = { initialText = it },
                label = "Initial deposit"
            )
            PackageNumberField(
                value = monthlyText,
                onValueChange = { monthlyText = it },
                label = "Monthly contribution"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PackageNumberField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = "Annual return",
                    suffix = "%",
                    modifier = Modifier.weight(1f)
                )
                PackageNumberField(
                    value = yearsText,
                    onValueChange = { yearsText = it },
                    label = "Duration",
                    suffix = "yrs",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(12 to "Monthly", 4 to "Quarterly", 1 to "Yearly").forEach { (freq, label) ->
                    FilterChip(
                        selected = compoundsPerYear == freq,
                        onClick = { compoundsPerYear = freq },
                        label = { Text(label) }
                    )
                }
            }

            if (res != null) {
                val fvFormatted = formatDouble(res.futureValue, 2)
                PackageResultCard(
                    title = "Future value after $yearsText years",
                    primaryValue = fvFormatted,
                    breakdown = listOf(
                        "Total contributed" to formatDouble(res.totalContributed, 2),
                        "Interest earned" to formatDouble(res.totalInterest, 2)
                    ),
                    onApply = {
                        onApplyResult(fvFormatted, "Savings @ $rateText% for ${yearsText}y")
                    }
                )
            }
        }
    }
}
