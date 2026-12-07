package com.example.calculator.packages.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageNumberField
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.ui.components.CalculatorIcons

object InvestingCalculatorPackage : CalculatorPackage {
    override val id = "investing_calculator"
    override val name = "Investing Calculator"
    override val shortName = "Invest"
    override val description = "Portfolio growth (inflation, fees & taxes), ROI/CAGR, and dividend income."
    override val version = "1.0.0"
    override val category = PackageCategory.FINANCE
    override val icon: ImageVector = CalculatorIcons.CandlestickChart
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Growth, 1 = ROI / CAGR, 2 = Dividends

        val seedInitial = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "10000"
        }

        // Tab 0: Growth
        var initialText by remember { mutableStateOf(seedInitial) }
        var monthlyText by remember { mutableStateOf("500") }
        var returnText by remember { mutableStateOf("8.5") }
        var inflationText by remember { mutableStateOf("2.5") }
        var feeText by remember { mutableStateOf("0.15") }
        var taxText by remember { mutableStateOf("15") }
        var yearsText by remember { mutableStateOf("20") }

        // Tab 1: ROI & CAGR
        var startValText by remember { mutableStateOf(seedInitial) }
        var endValText by remember { mutableStateOf("25000") }
        var holdYearsText by remember { mutableStateOf("5") }

        // Tab 2: Dividends
        var divPortfolioText by remember { mutableStateOf("50000") }
        var divYieldText by remember { mutableStateOf("3.5") }
        var divGrowthText by remember { mutableStateOf("5") }
        var priceGrowthText by remember { mutableStateOf("5") }
        var divYearsText by remember { mutableStateOf("15") }
        var dripEnabled by remember { mutableStateOf(true) }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Growth", "ROI & CAGR", "Dividends").forEachIndexed { idx, label ->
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
                        PackageNumberField(initialText, { initialText = it }, "Initial", Modifier.weight(1f))
                        PackageNumberField(monthlyText, { monthlyText = it }, "Monthly DCA", Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PackageNumberField(returnText, { returnText = it }, "Return", Modifier.weight(1f), suffix = "%", allowNegative = true)
                        PackageNumberField(yearsText, { yearsText = it }, "Horizon", Modifier.weight(1f), suffix = "yrs")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PackageNumberField(inflationText, { inflationText = it }, "Inflation", Modifier.weight(1f), suffix = "%")
                        PackageNumberField(feeText, { feeText = it }, "Fee/TER", Modifier.weight(1f), suffix = "%")
                        PackageNumberField(taxText, { taxText = it }, "Tax", Modifier.weight(1f), suffix = "%")
                    }

                    val res = FinanceEngines.calculateInvestmentProjection(
                        initialInvestment = initialText.toDoubleOrNull() ?: 0.0,
                        monthlyDca = monthlyText.toDoubleOrNull() ?: 0.0,
                        annualReturnPercent = returnText.toDoubleOrNull() ?: 0.0,
                        annualInflationPercent = inflationText.toDoubleOrNull() ?: 0.0,
                        expenseRatioPercent = feeText.toDoubleOrNull() ?: 0.0,
                        capitalGainsTaxPercent = taxText.toDoubleOrNull() ?: 0.0,
                        years = yearsText.toDoubleOrNull() ?: 0.0
                    ).getOrNull()

                    if (res != null) {
                        val afterTaxStr = formatDouble(res.finalValueAfterTax, 2)
                        val investedRatio = if (res.finalValueAfterTax > 0) {
                            (res.totalInvested / res.finalValueAfterTax).toFloat().coerceIn(0.05f, 1f)
                        } else 1f

                        // Visual invested vs. net profit bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(investedRatio)
                                    .height(12.dp)
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Invested: ${formatDouble(investedRatio * 100.0, 1)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Net profit: ${formatDouble((1f - investedRatio) * 100.0, 1)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        PackageResultCard(
                            title = "Projected portfolio (after tax)",
                            primaryValue = afterTaxStr,
                            breakdown = listOf(
                                "Today's purchasing power" to formatDouble(res.inflationAdjustedValue, 2),
                                "Before-tax value" to formatDouble(res.finalValueBeforeTax, 2),
                                "Total invested" to formatDouble(res.totalInvested, 2),
                                "Net profit" to "${formatDouble(res.netGain, 2)} (${formatDouble(res.totalReturnPercent, 1)}%)",
                                "Capital gains tax" to formatDouble(res.taxPaid, 2)
                            ),
                            applyButtonLabel = "Use after-tax value in calculator",
                            onApply = {
                                onApplyResult(afterTaxStr, "Portfolio ${yearsText}y @ $returnText%")
                            }
                        )
                    }
                }

                1 -> {
                    PackageNumberField(startValText, { startValText = it }, "Initial investment value")
                    PackageNumberField(endValText, { endValText = it }, "Ending investment value")
                    PackageNumberField(holdYearsText, { holdYearsText = it }, "Holding period", suffix = "years")

                    val res = FinanceEngines.calculateRoiCagr(
                        startValue = startValText.toDoubleOrNull() ?: 0.0,
                        endValue = endValText.toDoubleOrNull() ?: 0.0,
                        years = holdYearsText.toDoubleOrNull() ?: 0.0
                    ).getOrNull()

                    if (res != null) {
                        val cagrStr = formatDouble(res.cagrPercent, 2)
                        PackageResultCard(
                            title = "Annualized return (CAGR)",
                            primaryValue = "$cagrStr%",
                            breakdown = listOf(
                                "Total ROI" to "${formatDouble(res.totalRoiPercent, 2)}%",
                                "Net profit / loss" to formatDouble(res.netProfit, 2),
                                "Growth multiple" to "${formatDouble(res.multiplier, 2)}×",
                                "Est. doubling time (Rule of 72)" to (
                                    res.doublingYears?.let { "${formatDouble(it, 1)} years" } ?: "—"
                                )
                            ),
                            applyButtonLabel = "Use CAGR (%) in calculator",
                            onApply = { onApplyResult(cagrStr, "CAGR $startValText → $endValText (${holdYearsText}y)") }
                        )
                    }
                }

                2 -> {
                    PackageNumberField(divPortfolioText, { divPortfolioText = it }, "Initial portfolio value")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PackageNumberField(divYieldText, { divYieldText = it }, "Div yield", Modifier.weight(1f), suffix = "%")
                        PackageNumberField(divYearsText, { divYearsText = it }, "Horizon", Modifier.weight(1f), suffix = "yrs")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PackageNumberField(divGrowthText, { divGrowthText = it }, "Div growth/yr", Modifier.weight(1f), suffix = "%")
                        PackageNumberField(priceGrowthText, { priceGrowthText = it }, "Price growth/yr", Modifier.weight(1f), suffix = "%")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reinvest dividends (DRIP)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(checked = dripEnabled, onCheckedChange = { dripEnabled = it })
                    }

                    val res = FinanceEngines.calculateDividends(
                        initialPortfolio = divPortfolioText.toDoubleOrNull() ?: 0.0,
                        dividendYieldPercent = divYieldText.toDoubleOrNull() ?: 0.0,
                        annualDivGrowthPercent = divGrowthText.toDoubleOrNull() ?: 0.0,
                        annualPriceGrowthPercent = priceGrowthText.toDoubleOrNull() ?: 0.0,
                        years = divYearsText.toIntOrNull() ?: 0,
                        reinvestDrip = dripEnabled
                    ).getOrNull()

                    if (res != null) {
                        val annualStr = formatDouble(res.projectedAnnualDividend, 2)
                        PackageResultCard(
                            title = "Projected annual dividend (year $divYearsText)",
                            primaryValue = "$annualStr / yr",
                            breakdown = listOf(
                                "Monthly passive income" to "${formatDouble(res.projectedMonthlyDividend, 2)} / mo",
                                "Final portfolio value" to formatDouble(res.finalPortfolioValue, 2),
                                "Total dividends earned" to formatDouble(res.totalDividendsEarned, 2),
                                "Yield on cost" to "${formatDouble(res.yieldOnCostPercent, 2)}%"
                            ),
                            applyButtonLabel = "Use annual dividend in calculator",
                            onApply = { onApplyResult(annualStr, "Annual dividend (${divYearsText}y)") }
                        )
                    }
                }
            }
        }
    }
}
