package com.example.calculator.packages.everyday

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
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

object FuelTripCostPackage : CalculatorPackage {
    override val id = "fuel_trip_cost"
    override val name = "Fuel & Trip Cost"
    override val shortName = "Fuel"
    override val description = "Estimate fuel usage (L/100km or MPG) and split trip costs."
    override val version = "1.0.0"
    override val category = PackageCategory.EVERYDAY
    override val icon: ImageVector = CalculatorIcons.LocalGasStation
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var isMetric by remember { mutableStateOf(true) }
        val seedDistance = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "350"
        }
        var distanceText by remember { mutableStateOf(seedDistance) }
        var efficiencyText by remember { mutableStateOf("6.8") }
        var priceText by remember { mutableStateOf("1.65") }
        var passengers by remember { mutableIntStateOf(1) }

        val res = remember(distanceText, efficiencyText, priceText, passengers, isMetric) {
            EverydayEngines.calculateFuelTrip(
                distance = distanceText.toDoubleOrNull() ?: 0.0,
                efficiency = efficiencyText.toDoubleOrNull() ?: 0.0,
                fuelPrice = priceText.toDoubleOrNull() ?: 0.0,
                passengers = passengers,
                isMetric = isMetric
            ).getOrNull()
        }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Metric (L/100km)", "Imperial (MPG)").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = {
                            val newMetric = idx == 0
                            if (newMetric != isMetric) {
                                isMetric = newMetric
                                efficiencyText = if (newMetric) "6.8" else "34"
                                priceText = if (newMetric) "1.65" else "3.60"
                            }
                        },
                        selected = (idx == 0) == isMetric,
                        label = { Text(label) }
                    )
                }
            }

            PackageNumberField(
                value = distanceText,
                onValueChange = { distanceText = it },
                label = "Trip distance",
                suffix = if (isMetric) "km" else "mi"
            )
            PackageNumberField(
                value = efficiencyText,
                onValueChange = { efficiencyText = it },
                label = "Fuel consumption",
                suffix = if (isMetric) "L/100km" else "MPG"
            )
            PackageNumberField(
                value = priceText,
                onValueChange = { priceText = it },
                label = "Fuel price",
                suffix = if (isMetric) "per L" else "per gal"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Passengers",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { if (passengers > 1) passengers-- },
                        enabled = passengers > 1
                    ) {
                        Text("−", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "$passengers",
                        style = MaterialTheme.typography.titleLarge
                    )
                    FilledTonalIconButton(onClick = { if (passengers < 50) passengers++ }) {
                        Text("+", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }

            if (res != null) {
                val fuelUnit = if (isMetric) "L" else "gal"
                val costFormatted = formatDouble(res.costPerPassenger, 2)
                PackageResultCard(
                    title = if (passengers == 1) "Total fuel cost" else "Cost per passenger ($passengers)",
                    primaryValue = costFormatted,
                    breakdown = listOf(
                        "Fuel needed" to "${formatDouble(res.fuelNeeded, 2)} $fuelUnit",
                        "Total trip cost" to formatDouble(res.totalCost, 2)
                    ),
                    onApply = {
                        onApplyResult(
                            costFormatted,
                            "Trip $distanceText ${if (isMetric) "km" else "mi"} fuel cost"
                        )
                    }
                )
            }
        }
    }
}
