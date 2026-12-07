package com.example.calculator.packages.math

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import com.example.calculator.packages.common.PackageSectionCard
import com.example.calculator.ui.components.CalculatorIcons

private data class ConstantItem(
    val symbol: String,
    val name: String,
    val valueStr: String,
    val unit: String,
    val group: String
)

private val curatedConstants = listOf(
    ConstantItem("π", "Pi", "3.1415926536", "", "Math"),
    ConstantItem("e", "Euler's number", "2.7182818285", "", "Math"),
    ConstantItem("φ", "Golden ratio", "1.6180339887", "", "Math"),
    ConstantItem("√2", "Pythagoras' constant", "1.4142135624", "", "Math"),
    ConstantItem("c", "Speed of light", "299792458", "m/s", "Physics"),
    ConstantItem("g", "Standard gravity", "9.80665", "m/s²", "Physics"),
    ConstantItem("G", "Gravitational constant", "6.6743e-11", "m³/(kg·s²)", "Physics"),
    ConstantItem("h", "Planck constant", "6.62607015e-34", "J·s", "Physics"),
    ConstantItem("Nₐ", "Avogadro constant", "6.02214076e23", "1/mol", "Chemistry"),
    ConstantItem("k_B", "Boltzmann constant", "1.380649e-23", "J/K", "Physics"),
    ConstantItem("R", "Ideal gas constant", "8.314462618", "J/(mol·K)", "Chemistry"),
    ConstantItem("e⁻", "Elementary charge", "1.602176634e-19", "C", "Physics"),
    ConstantItem("mₑ", "Electron mass", "9.1093837e-31", "kg", "Physics"),
    ConstantItem("ε₀", "Vacuum permittivity", "8.8541878e-12", "F/m", "Physics"),
    ConstantItem("atm", "Standard atmosphere", "101325", "Pa", "Physics"),
    ConstantItem("AU", "Astronomical unit", "149597870700", "m", "Astronomy")
)

object ConstantsFormulaPackage : CalculatorPackage {
    override val id = "constants_formulas"
    override val name = "Constants & Formula Library"
    override val shortName = "Formulas"
    override val description = "Searchable physical/math constants and quick-fill formulas."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.MenuBook
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Constants, 1 = Quick Formulas
        var query by remember { mutableStateOf("") }

        // Kinetic Energy: KE = 0.5 * m * v^2
        var massText by remember { mutableStateOf("10") }
        var velText by remember { mutableStateOf("5") }
        // Force: F = m * a
        var accelText by remember { mutableStateOf("9.80665") }
        // Ideal gas: P = nRT / V
        var molesText by remember { mutableStateOf("1") }
        var tempKText by remember { mutableStateOf("298.15") }
        var volM3Text by remember { mutableStateOf("0.024465") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Constants", "Quick Formulas").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label) }
                    )
                }
            }

            if (tab == 0) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search constants (e.g. gravity, light, pi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val filtered = remember(query) {
                    val q = query.trim().lowercase()
                    if (q.isEmpty()) curatedConstants
                    else curatedConstants.filter {
                        it.name.lowercase().contains(q) ||
                            it.symbol.lowercase().contains(q) ||
                            it.group.lowercase().contains(q)
                    }
                }

                filtered.forEach { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onApplyResult(item.valueStr, "${item.name} (${item.symbol})") },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.symbol}  •  ${item.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.group,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = item.valueStr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (item.unit.isNotEmpty()) {
                                    Text(
                                        text = item.unit,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Kinetic Energy
                PackageSectionCard(title = "Kinetic Energy  (KE = ½mv²)") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PackageNumberField(massText, { massText = it }, "Mass (kg)", Modifier.weight(1f))
                        PackageNumberField(velText, { velText = it }, "Velocity (m/s)", Modifier.weight(1f))
                    }
                    val ke = 0.5 * (massText.toDoubleOrNull() ?: 0.0) *
                        (velText.toDoubleOrNull() ?: 0.0) * (velText.toDoubleOrNull() ?: 0.0)
                    val keStr = formatDouble(ke, 4)
                    PackageResultCard(
                        title = "Kinetic Energy",
                        primaryValue = "$keStr J",
                        onApply = { onApplyResult(keStr, "KE = ½($massText)($velText)²") }
                    )
                }

                // Force F = m * a
                PackageSectionCard(title = "Newton's Second Law  (F = ma)") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PackageNumberField(massText, { massText = it }, "Mass (kg)", Modifier.weight(1f))
                        PackageNumberField(accelText, { accelText = it }, "Accel (m/s²)", Modifier.weight(1f))
                    }
                    val force = (massText.toDoubleOrNull() ?: 0.0) * (accelText.toDoubleOrNull() ?: 0.0)
                    val fStr = formatDouble(force, 4)
                    PackageResultCard(
                        title = "Force",
                        primaryValue = "$fStr N",
                        onApply = { onApplyResult(fStr, "F = $massText × $accelText") }
                    )
                }

                // Ideal Gas Law P = nRT / V
                PackageSectionCard(title = "Ideal Gas Pressure  (P = nRT / V)") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PackageNumberField(molesText, { molesText = it }, "n (mol)", Modifier.weight(1f))
                        PackageNumberField(tempKText, { tempKText = it }, "T (K)", Modifier.weight(1f))
                        PackageNumberField(volM3Text, { volM3Text = it }, "V (m³)", Modifier.weight(1f))
                    }
                    val v = volM3Text.toDoubleOrNull() ?: 0.0
                    if (v > 0.0) {
                        val p = (molesText.toDoubleOrNull() ?: 0.0) * 8.314462618 * (tempKText.toDoubleOrNull() ?: 0.0) / v
                        val pStr = formatDouble(p, 2)
                        PackageResultCard(
                            title = "Pressure",
                            primaryValue = "$pStr Pa",
                            onApply = { onApplyResult(pStr, "P = nRT/V") }
                        )
                    }
                }
            }
        }
    }
}
