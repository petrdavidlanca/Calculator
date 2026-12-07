package com.example.calculator.packages.converter

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.sanitizeNumberInput
import com.example.calculator.ui.components.CalculatorIcons
import kotlinx.coroutines.launch

object MetricCurrencyConverterPackage : CalculatorPackage {
    override val id: String = "metric_currency_converter"
    override val name: String = "Metric & Currency Conversions"
    override val shortName: String = "Convert"
    override val description: String =
        "Convert currencies, length, mass, temperature, area, volume, and speed."
    override val version: String = "1.1.0"
    override val category: PackageCategory = PackageCategory.CONVERSIONS
    override val icon: ImageVector = CalculatorIcons.SwapHoriz
    override val isImplemented: Boolean = true
    override val defaultInstalled: Boolean = true

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        MetricCurrencyConverterContent(
            initialValue = initialValue,
            onApplyResult = onApplyResult
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetricCurrencyConverterContent(
    initialValue: String,
    onApplyResult: (result: String, expression: String?) -> Unit
) {
    val context = LocalContext.current
    val rateStorage = remember(context) { ExchangeRateStorage(context.applicationContext) }
    val coroutineScope = rememberCoroutineScope()

    var rateSnapshot by remember { mutableStateOf(rateStorage.load()) }
    var isSyncingRates by remember { mutableStateOf(false) }
    var syncError by remember { mutableStateOf<String?>(null) }

    var selectedCategory by remember { mutableStateOf(ConversionCategory.CURRENCY) }
    val units = remember(selectedCategory, rateSnapshot) {
        UnitConverter.unitsFor(
            category = selectedCategory,
            usdToCurrencyRates = rateSnapshot?.usdToCurrencyRates.orEmpty()
        )
    }

    var fromUnitId by remember(selectedCategory) { mutableStateOf(units.first().id) }
    var toUnitId by remember(selectedCategory) {
        mutableStateOf(units.getOrElse(1) { units.first() }.id)
    }

    val fromUnit = units.firstOrNull { it.id == fromUnitId } ?: units.first()
    val toUnit = units.firstOrNull { it.id == toUnitId } ?: units.getOrElse(1) { units.first() }

    val seedInput = remember(initialValue) {
        val parsed = initialValue.toDoubleOrNull()
        if (parsed != null && initialValue != "0") initialValue else "1"
    }
    var inputText by remember { mutableStateOf(seedInput) }

    val conversionResult = remember(inputText, fromUnit, toUnit, selectedCategory) {
        UnitConverter.convert(inputText, fromUnit, toUnit, selectedCategory)
    }
    val convertedText = conversionResult.getOrElse { "Error" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Category selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConversionCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.label) }
                )
            }
        }

        // From value & unit
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { raw ->
                    inputText = sanitizeNumberInput(raw, allowNegative = true)
                },
                label = { Text("Amount (${fromUnit.symbol})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            UnitDropdownField(
                label = "From",
                selectedUnit = fromUnit,
                units = units,
                onSelect = { fromUnitId = it.id }
            )
        }

        // Swap button
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            FilledTonalIconButton(
                onClick = {
                    val prevFrom = fromUnitId
                    fromUnitId = toUnitId
                    toUnitId = prevFrom
                }
            ) {
                Icon(
                    imageVector = CalculatorIcons.SwapVert,
                    contentDescription = "Swap units"
                )
            }
        }

        // To unit & converted result
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            UnitDropdownField(
                label = "To",
                selectedUnit = toUnit,
                units = units,
                onSelect = { toUnitId = it.id }
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${toUnit.name} (${toUnit.symbol})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$convertedText ${toUnit.symbol}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Live currency exchange rate sync row
        if (selectedCategory == ConversionCategory.CURRENCY) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val errorMsg = syncError
                val snapshot = rateSnapshot
                val statusText = when {
                    errorMsg != null -> errorMsg
                    snapshot != null -> "Synced rates: ${snapshot.updatedLabel}"
                    else -> "Offline reference rates"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (syncError != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        if (isSyncingRates) return@FilledTonalButton
                        isSyncingRates = true
                        syncError = null
                        coroutineScope.launch {
                            val result = ExchangeRateService.fetchLatestRates()
                            if (result.isSuccess) {
                                val snapshot = result.getOrThrow()
                                rateStorage.save(snapshot)
                                rateSnapshot = snapshot
                            } else {
                                syncError = "Sync failed. Check connection."
                            }
                            isSyncingRates = false
                        }
                    },
                    enabled = !isSyncingRates
                ) {
                    if (isSyncingRates) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Syncing…")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync rates")
                    }
                }
            }
        }

        Button(
            onClick = {
                val safeInput = inputText.ifBlank { "0" }
                onApplyResult(
                    convertedText,
                    "$safeInput ${fromUnit.symbol} → ${toUnit.symbol}"
                )
            },
            enabled = conversionResult.isSuccess,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Use result in calculator")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitDropdownField(
    label: String,
    selectedUnit: ConversionUnit,
    units: List<ConversionUnit>,
    onSelect: (ConversionUnit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = "${selectedUnit.name} (${selectedUnit.symbol})",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text("${unit.name} (${unit.symbol})") },
                    onClick = {
                        onSelect(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}
