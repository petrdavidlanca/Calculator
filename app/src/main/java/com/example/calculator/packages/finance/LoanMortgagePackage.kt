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

object LoanMortgagePackage : CalculatorPackage {
    override val id = "loan_mortgage"
    override val name = "Loan & Mortgage Calculator"
    override val shortName = "Loan"
    override val description = "Calculate monthly payments, total interest, and amortization."
    override val version = "1.0.0"
    override val category = PackageCategory.FINANCE
    override val icon: ImageVector = CalculatorIcons.AccountBalance
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val seedPrincipal = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "250000"
        }
        var principalText by remember { mutableStateOf(seedPrincipal) }
        var rateText by remember { mutableStateOf("6.5") }
        var yearsText by remember { mutableStateOf("30") }
        var paymentsPerYear by remember { mutableIntStateOf(12) }

        val loanResult = remember(principalText, rateText, yearsText, paymentsPerYear) {
            val p = principalText.toDoubleOrNull() ?: 0.0
            val r = rateText.toDoubleOrNull() ?: 0.0
            val y = yearsText.toDoubleOrNull() ?: 0.0
            FinanceEngines.calculateLoan(p, r, y, paymentsPerYear)
        }

        PackageScrollColumn {
            PackageNumberField(
                value = principalText,
                onValueChange = { principalText = it },
                label = "Loan amount (Principal)"
            )
            PackageNumberField(
                value = rateText,
                onValueChange = { rateText = it },
                label = "Annual interest rate",
                suffix = "%"
            )
            PackageNumberField(
                value = yearsText,
                onValueChange = { yearsText = it },
                label = "Loan term",
                suffix = "years"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = paymentsPerYear == 12,
                    onClick = { paymentsPerYear = 12 },
                    label = { Text("Monthly") }
                )
                FilterChip(
                    selected = paymentsPerYear == 26,
                    onClick = { paymentsPerYear = 26 },
                    label = { Text("Bi-weekly") }
                )
            }

            val periodLabel = if (paymentsPerYear == 12) "Monthly payment" else "Bi-weekly payment"
            val result = loanResult.getOrNull()
            if (result != null) {
                val paymentFormatted = formatDouble(result.paymentPerPeriod, 2)
                PackageResultCard(
                    title = periodLabel,
                    primaryValue = paymentFormatted,
                    breakdown = listOf(
                        "Total payments" to "${result.numberOfPayments}",
                        "Total interest" to formatDouble(result.totalInterest, 2),
                        "Total repaid" to formatDouble(result.totalPayment, 2)
                    ),
                    applyButtonLabel = "Use $periodLabel in calculator",
                    onApply = {
                        onApplyResult(
                            paymentFormatted,
                            "Loan $principalText @ $rateText% (${yearsText}y)"
                        )
                    }
                )
            } else {
                PackageResultCard(
                    title = periodLabel,
                    primaryValue = "—",
                    applyButtonLabel = null
                )
            }
        }
    }
}
