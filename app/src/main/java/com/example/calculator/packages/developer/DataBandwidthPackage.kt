package com.example.calculator.packages.developer

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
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

object DataBandwidthPackage : CalculatorPackage {
    override val id = "data_bandwidth"
    override val name = "Data Size & Bandwidth"
    override val shortName = "Data"
    override val description = "Convert B/KB/MB/GB/TB (SI & binary) and estimate transfer times."
    override val version = "1.0.0"
    override val category = PackageCategory.DEVELOPER
    override val icon: ImageVector = CalculatorIcons.Storage
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Storage, 1 = Transfer Time
        val units = DeveloperEngines.dataUnits
        var amountText by remember {
            val seed = initialValue.toDoubleOrNull()?.takeIf { it > 0 }?.toString() ?: "4.5"
            mutableStateOf(seed)
        }
        var fromUnit by remember { mutableStateOf(units.first { it.id == "GB" }) }
        var toUnit by remember { mutableStateOf(units.first { it.id == "MiB" }) }
        var speedMbpsText by remember { mutableStateOf("100") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Data Size", "Transfer Time").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label) }
                    )
                }
            }

            PackageNumberField(
                value = amountText,
                onValueChange = { amountText = it },
                label = "Size (${fromUnit.id})"
            )

            Text("From unit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                units.forEach { u ->
                    FilterChip(
                        selected = fromUnit.id == u.id,
                        onClick = { fromUnit = u },
                        label = { Text(u.id) }
                    )
                }
            }

            if (tab == 0) {
                Text("To unit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    units.forEach { u ->
                        FilterChip(
                            selected = toUnit.id == u.id,
                            onClick = { toUnit = u },
                            label = { Text(u.id) }
                        )
                    }
                }

                val amt = amountText.toDoubleOrNull() ?: 0.0
                val converted = DeveloperEngines.convertData(amt, fromUnit, toUnit)
                val outStr = formatDouble(converted, 4)
                val bytes = amt * fromUnit.bytesPerUnit
                PackageResultCard(
                    title = "${toUnit.label}",
                    primaryValue = "$outStr ${toUnit.id}",
                    breakdown = listOf(
                        "Bytes" to formatDouble(bytes, 0),
                        "Bits" to formatDouble(bytes * 8.0, 0)
                    ),
                    onApply = { onApplyResult(outStr, "$amountText ${fromUnit.id} → ${toUnit.id}") }
                )
            } else {
                PackageNumberField(
                    value = speedMbpsText,
                    onValueChange = { speedMbpsText = it },
                    label = "Connection speed",
                    suffix = "Mbps"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("10", "50", "100", "500", "1000").forEach { preset ->
                        FilterChip(
                            selected = speedMbpsText == preset,
                            onClick = { speedMbpsText = preset },
                            label = { Text("$preset Mbps") }
                        )
                    }
                }

                val bytes = (amountText.toDoubleOrNull() ?: 0.0) * fromUnit.bytesPerUnit
                val speed = speedMbpsText.toDoubleOrNull() ?: 0.0
                val secs = DeveloperEngines.estimateTransferSeconds(bytes, speed).getOrNull()
                if (secs != null) {
                    val secStr = formatDouble(secs, 2)
                    PackageResultCard(
                        title = "Estimated transfer time",
                        primaryValue = DeveloperEngines.formatSecondsReadable(secs),
                        breakdown = listOf(
                            "Effective throughput" to "${formatDouble(speed / 8.0, 2)} MB/s",
                            "Total seconds" to "$secStr s"
                        ),
                        applyButtonLabel = "Use seconds in calculator",
                        onApply = { onApplyResult(secStr, "$amountText ${fromUnit.id} @ $speedMbpsText Mbps") }
                    )
                }
            }
        }
    }
}
