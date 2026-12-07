package com.example.calculator.packages.developer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageNumberField
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.ui.components.CalculatorIcons

object ElectronicsPackage : CalculatorPackage {
    override val id = "electronics"
    override val name = "Electronics (Ohm's Law)"
    override val shortName = "Ohm's"
    override val description = "Voltage, current, resistance, power solver, and resistor bands."
    override val version = "1.0.0"
    override val category = PackageCategory.DEVELOPER
    override val icon: ImageVector = CalculatorIcons.Bolt
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Ohm's Law, 1 = Resistor Bands

        var vText by remember { mutableStateOf("12") }
        var iText by remember { mutableStateOf("") }
        var rText by remember { mutableStateOf("240") }
        var pText by remember { mutableStateOf("") }

        var band1 by remember { mutableStateOf(ResistorColor.RED) }
        var band2 by remember { mutableStateOf(ResistorColor.VIOLET) }
        var mult by remember { mutableStateOf(ResistorColor.ORANGE) }
        var tol by remember { mutableStateOf(ResistorColor.GOLD) }

        val digitColors = remember { ResistorColor.entries.filter { it.digit != null } }
        val tolColors = remember { ResistorColor.entries.filter { it.tolerancePercent != null } }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Ohm's Law", "4-Band Resistor").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label) }
                    )
                }
            }

            if (tab == 0) {
                Text(
                    text = "Enter any 2 values and leave the other 2 blank:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PackageNumberField(vText, { vText = it }, "Voltage (V)", Modifier.weight(1f), suffix = "V")
                    PackageNumberField(iText, { iText = it }, "Current (I)", Modifier.weight(1f), suffix = "A")
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PackageNumberField(rText, { rText = it }, "Resistance (R)", Modifier.weight(1f), suffix = "Ω")
                    PackageNumberField(pText, { pText = it }, "Power (P)", Modifier.weight(1f), suffix = "W")
                }

                FilledTonalButton(
                    onClick = { vText = ""; iText = ""; rText = ""; pText = "" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear all fields")
                }

                val res = DeveloperEngines.solveOhmsLaw(
                    v = vText.toDoubleOrNull(),
                    i = iText.toDoubleOrNull(),
                    r = rText.toDoubleOrNull(),
                    p = pText.toDoubleOrNull()
                )

                res.fold(
                    onSuccess = { sol ->
                        val pStr = formatDouble(sol.power, 4)
                        PackageResultCard(
                            title = "Solved Circuit",
                            primaryValue = "$pStr W",
                            breakdown = listOf(
                                "Voltage (V)" to "${formatDouble(sol.voltage, 4)} V",
                                "Current (I)" to "${formatDouble(sol.current, 5)} A",
                                "Resistance (R)" to DeveloperEngines.formatOhms(sol.resistance),
                                "Power (P)" to "$pStr W"
                            ),
                            applyButtonLabel = "Use power (W) in calculator",
                            onApply = { onApplyResult(pStr, "Ohm's Law Power") }
                        )
                    },
                    onFailure = { err ->
                        PackageResultCard(
                            title = "Ohm's Law",
                            primaryValue = err.message ?: "Enter 2 values",
                            applyButtonLabel = null
                        )
                    }
                )
            } else {
                // Visual resistor preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Lead wire
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )
                    // Resistor body
                    Row(
                        modifier = Modifier
                            .width(220.dp)
                            .height(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFD7B889))
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(band1, band2, mult, tol).forEach { band ->
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(56.dp)
                                    .background(Color(band.colorHex))
                            )
                        }
                    }
                }

                BandSelector("Band 1 (1st digit)", digitColors, band1) { band1 = it }
                BandSelector("Band 2 (2nd digit)", digitColors, band2) { band2 = it }
                BandSelector("Band 3 (Multiplier)", ResistorColor.entries, mult) { mult = it }
                BandSelector("Band 4 (Tolerance)", tolColors, tol) { tol = it }

                val (ohms, tolerance) = DeveloperEngines.decodeResistor4Band(band1, band2, mult, tol)
                val formatted = DeveloperEngines.formatOhms(ohms)
                PackageResultCard(
                    title = "Resistance",
                    primaryValue = "$formatted  ±${formatDouble(tolerance, 2)}%",
                    breakdown = listOf("Exact value" to "${formatDouble(ohms, 2)} Ω"),
                    applyButtonLabel = "Use ohms in calculator",
                    onApply = { onApplyResult(formatDouble(ohms, 2), "Resistor $formatted") }
                )
            }
        }
    }
}

@Composable
private fun BandSelector(
    label: String,
    options: List<ResistorColor>,
    selected: ResistorColor,
    onSelect: (ResistorColor) -> Unit
) {
    Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { color ->
            FilterChip(
                selected = selected == color,
                onClick = { onSelect(color) },
                label = { Text(color.label) }
            )
        }
    }
}
