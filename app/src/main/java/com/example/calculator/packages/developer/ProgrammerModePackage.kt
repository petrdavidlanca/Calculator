package com.example.calculator.packages.developer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.packages.common.PackageSectionCard
import com.example.calculator.ui.components.CalculatorIcons

object ProgrammerModePackage : CalculatorPackage {
    override val id = "programmer_mode"
    override val name = "Programmer Mode"
    override val shortName = "Prog"
    override val description = "HEX/DEC/OCT/BIN conversion, bitwise operators, and bit widths."
    override val version = "1.0.0"
    override val category = PackageCategory.DEVELOPER
    override val icon: ImageVector = CalculatorIcons.Code
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var bitWidth by remember { mutableStateOf(BitWidth.BIT32) }
        var activeBase by remember { mutableStateOf(NumberBase.DEC) }
        var currentVal by remember {
            val seed = initialValue.toDoubleOrNull()?.toLong() ?: 255L
            mutableLongStateOf(DeveloperEngines.maskForWidth(seed, BitWidth.BIT32))
        }
        var inputText by remember {
            mutableStateOf(DeveloperEngines.formatInBase(currentVal, NumberBase.DEC, BitWidth.BIT32))
        }
        var pendingFirst by remember { mutableStateOf<Long?>(null) }
        var pendingOp by remember { mutableStateOf<BitwiseOp?>(null) }

        fun setNumeric(value: Long) {
            val masked = DeveloperEngines.maskForWidth(value, bitWidth)
            currentVal = masked
            inputText = DeveloperEngines.formatInBase(masked, activeBase, bitWidth)
        }

        PackageScrollColumn {
            // Bit width selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BitWidth.entries.forEach { w ->
                    FilterChip(
                        selected = bitWidth == w,
                        onClick = {
                            bitWidth = w
                            setNumeric(currentVal)
                        },
                        label = { Text(w.label) }
                    )
                }
            }

            // Live HEX / DEC / OCT / BIN readout (tap any row to switch input base)
            PackageSectionCard(title = "Base Representations (tap to switch input)") {
                NumberBase.entries.forEach { base ->
                    val selected = activeBase == base
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                activeBase = base
                                inputText = DeveloperEngines.formatInBase(currentVal, base, bitWidth)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = base.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = DeveloperEngines.formatInBase(currentVal, base, bitWidth),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            // Input in active base
            OutlinedTextField(
                value = inputText,
                onValueChange = { raw ->
                    val allowed = when (activeBase) {
                        NumberBase.HEX -> raw.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }
                        NumberBase.DEC -> raw.filter { it.isDigit() || it == '-' }
                        NumberBase.OCT -> raw.filter { it in '0'..'7' }
                        NumberBase.BIN -> raw.filter { it == '0' || it == '1' }
                    }
                    inputText = allowed
                    DeveloperEngines.parseInBase(allowed, activeBase, bitWidth).onSuccess {
                        currentVal = it
                    }
                },
                label = {
                    val firstVal = pendingFirst
                    val activeOp = pendingOp
                    val pendingHint = if (firstVal != null && activeOp != null) {
                        " (${DeveloperEngines.formatInBase(firstVal, activeBase, bitWidth)} ${activeOp.label} …)"
                    } else ""
                    Text("Input (${activeBase.label})$pendingHint")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Bitwise operators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BitwiseOp.entries.forEach { op ->
                    FilterChip(
                        selected = pendingOp == op,
                        onClick = {
                            pendingFirst = currentVal
                            pendingOp = op
                            inputText = ""
                        },
                        label = { Text(op.label) }
                    )
                }
                FilledTonalButton(onClick = { setNumeric(DeveloperEngines.bitwiseNot(currentVal, bitWidth)) }) {
                    Text("NOT")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        pendingFirst = null
                        pendingOp = null
                        setNumeric(0L)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Clear") }

                Button(
                    onClick = {
                        val first = pendingFirst
                        val op = pendingOp
                        if (first != null && op != null) {
                            val res = DeveloperEngines.applyBitwise(first, currentVal, op, bitWidth)
                            pendingFirst = null
                            pendingOp = null
                            setNumeric(res)
                        }
                    },
                    enabled = pendingFirst != null && pendingOp != null,
                    modifier = Modifier.weight(1f)
                ) { Text("Evaluate (=)") }
            }

            // Interactive Low 8 Bits toggle grid
            PackageSectionCard(title = "Toggle Low 8 Bits (bit 7 → bit 0)") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (bit in 7 downTo 0) {
                        val isSet = ((currentVal ushr bit) and 1L) == 1L
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { setNumeric(currentVal xor (1L shl bit)) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSet) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isSet) "1" else "0",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSet) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = "$bit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSet) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val dec = DeveloperEngines.formatInBase(currentVal, NumberBase.DEC, bitWidth)
                    val hex = DeveloperEngines.formatInBase(currentVal, NumberBase.HEX, bitWidth)
                    onApplyResult(dec, "0x$hex (${bitWidth.label})")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Use decimal value in calculator")
            }
        }
    }
}
