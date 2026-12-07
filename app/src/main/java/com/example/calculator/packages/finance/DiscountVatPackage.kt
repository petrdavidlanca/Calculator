package com.example.calculator.packages.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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

object DiscountVatPackage : CalculatorPackage {
    override val id = "discount_vat"
    override val name = "Discount & VAT / Sales Tax"
    override val shortName = "Discount"
    override val description = "Compute percentage discounts, original prices, and VAT/sales tax."
    override val version = "1.0.0"
    override val category = PackageCategory.FINANCE
    override val icon: ImageVector = CalculatorIcons.LocalOffer
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val seedPrice = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "120"
        }
        var mode by remember { mutableIntStateOf(0) } // 0 = Discount, 1 = VAT
        var amountText by remember { mutableStateOf(seedPrice) }
        var discount1Text by remember { mutableStateOf("20") }
        var discount2Text by remember { mutableStateOf("0") }
        var vatRateText by remember { mutableStateOf("21") }
        var addVat by remember { mutableStateOf(true) }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Discount", "VAT / Tax").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { mode = idx },
                        selected = mode == idx,
                        label = { Text(label) }
                    )
                }
            }

            if (mode == 0) {
                PackageNumberField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "Original price"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PackageNumberField(
                        value = discount1Text,
                        onValueChange = { discount1Text = it },
                        label = "Discount",
                        suffix = "%",
                        modifier = Modifier.weight(1f)
                    )
                    PackageNumberField(
                        value = discount2Text,
                        onValueChange = { discount2Text = it },
                        label = "Extra off",
                        suffix = "%",
                        modifier = Modifier.weight(1f)
                    )
                }

                val res = FinanceEngines.calculateDiscount(
                    originalPrice = amountText.toDoubleOrNull() ?: 0.0,
                    discountPercent = discount1Text.toDoubleOrNull() ?: 0.0,
                    extraDiscountPercent = discount2Text.toDoubleOrNull() ?: 0.0
                ).getOrNull()

                if (res != null) {
                    val finalFormatted = formatDouble(res.finalPrice, 2)
                    PackageResultCard(
                        title = "Final price",
                        primaryValue = finalFormatted,
                        breakdown = listOf(
                            "You save" to formatDouble(res.totalSaved, 2),
                            "Effective discount" to "${formatDouble(res.effectiveDiscountPercent, 2)}%"
                        ),
                        onApply = {
                            onApplyResult(finalFormatted, "$amountText − $discount1Text%")
                        }
                    )
                }
            } else {
                PackageNumberField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = if (addVat) "Net amount (excl. VAT)" else "Gross amount (incl. VAT)"
                )
                PackageNumberField(
                    value = vatRateText,
                    onValueChange = { vatRateText = it },
                    label = "VAT / Sales tax rate",
                    suffix = "%"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = addVat,
                        onClick = { addVat = true },
                        label = { Text("Add VAT") }
                    )
                    FilterChip(
                        selected = !addVat,
                        onClick = { addVat = false },
                        label = { Text("Extract VAT") }
                    )
                }

                val res = FinanceEngines.calculateVat(
                    amount = amountText.toDoubleOrNull() ?: 0.0,
                    taxRatePercent = vatRateText.toDoubleOrNull() ?: 0.0,
                    addVat = addVat
                ).getOrNull()

                if (res != null) {
                    val primary = if (addVat) formatDouble(res.grossAmount, 2) else formatDouble(res.netAmount, 2)
                    PackageResultCard(
                        title = if (addVat) "Gross total (incl. VAT)" else "Net price (excl. VAT)",
                        primaryValue = primary,
                        breakdown = listOf(
                            "Net amount" to formatDouble(res.netAmount, 2),
                            "VAT ($vatRateText%)" to formatDouble(res.taxAmount, 2),
                            "Gross amount" to formatDouble(res.grossAmount, 2)
                        ),
                        onApply = {
                            val label = if (addVat) "$amountText + $vatRateText% VAT" else "$amountText excl. $vatRateText% VAT"
                            onApplyResult(primary, label)
                        }
                    )
                }
            }
        }
    }
}
