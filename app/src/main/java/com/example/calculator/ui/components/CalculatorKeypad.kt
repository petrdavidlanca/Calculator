package com.example.calculator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.annotation.StringRes
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.calculator.R
import com.example.calculator.domain.CalculatorAction
import com.example.calculator.domain.CalculatorOperation
import com.example.calculator.domain.ScientificConstant
import com.example.calculator.domain.ScientificFunction
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.localizedName

private data class KeypadSpec(
    val symbol: String,
    @StringRes val contentDescriptionRes: Int? = null,
    val action: CalculatorAction,
    val baseRole: CalculatorButtonRole
)

private data class ScientificKeySpec(
    val symbol: String,
    val contentDescription: String,
    val action: CalculatorAction
)

private val scientificKeyRows: List<List<ScientificKeySpec>> = listOf(
    listOf(
        ScientificKeySpec(ScientificFunction.Sin.symbol, ScientificFunction.Sin.label, CalculatorAction.Scientific(ScientificFunction.Sin)),
        ScientificKeySpec(ScientificFunction.Cos.symbol, ScientificFunction.Cos.label, CalculatorAction.Scientific(ScientificFunction.Cos)),
        ScientificKeySpec(ScientificFunction.Tan.symbol, ScientificFunction.Tan.label, CalculatorAction.Scientific(ScientificFunction.Tan)),
        ScientificKeySpec(ScientificFunction.Ln.symbol, ScientificFunction.Ln.label, CalculatorAction.Scientific(ScientificFunction.Ln))
    ),
    listOf(
        ScientificKeySpec(ScientificFunction.Log10.symbol, ScientificFunction.Log10.label, CalculatorAction.Scientific(ScientificFunction.Log10)),
        ScientificKeySpec(ScientificFunction.Sqrt.symbol, ScientificFunction.Sqrt.label, CalculatorAction.Scientific(ScientificFunction.Sqrt)),
        ScientificKeySpec(ScientificFunction.Square.symbol, ScientificFunction.Square.label, CalculatorAction.Scientific(ScientificFunction.Square)),
        ScientificKeySpec("xʸ", "Power", CalculatorAction.Operation(CalculatorOperation.Power))
    ),
    listOf(
        ScientificKeySpec(ScientificConstant.Pi.symbol, ScientificConstant.Pi.label, CalculatorAction.Constant(ScientificConstant.Pi)),
        ScientificKeySpec(ScientificConstant.E.symbol, ScientificConstant.E.label, CalculatorAction.Constant(ScientificConstant.E)),
        ScientificKeySpec(ScientificFunction.Reciprocal.symbol, ScientificFunction.Reciprocal.label, CalculatorAction.Scientific(ScientificFunction.Reciprocal)),
        ScientificKeySpec(ScientificFunction.Factorial.symbol, ScientificFunction.Factorial.label, CalculatorAction.Scientific(ScientificFunction.Factorial))
    )
)

private val standardKeyRows: List<List<KeypadSpec>> = listOf(
    listOf(
        KeypadSpec("AC", R.string.cd_all_clear, CalculatorAction.Clear, CalculatorButtonRole.Clear),
        KeypadSpec("( )", R.string.cd_parentheses, CalculatorAction.Parenthesis, CalculatorButtonRole.Operator),
        KeypadSpec("%", R.string.cd_percent, CalculatorAction.Percent, CalculatorButtonRole.Operator),
        KeypadSpec("÷", R.string.cd_divide, CalculatorAction.Operation(CalculatorOperation.Divide), CalculatorButtonRole.Operator)
    ),
    listOf(
        KeypadSpec("7", action = CalculatorAction.Number(7), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("8", action = CalculatorAction.Number(8), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("9", action = CalculatorAction.Number(9), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("×", R.string.cd_multiply, CalculatorAction.Operation(CalculatorOperation.Multiply), CalculatorButtonRole.Operator)
    ),
    listOf(
        KeypadSpec("4", action = CalculatorAction.Number(4), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("5", action = CalculatorAction.Number(5), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("6", action = CalculatorAction.Number(6), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("−", R.string.cd_subtract, CalculatorAction.Operation(CalculatorOperation.Subtract), CalculatorButtonRole.Operator)
    ),
    listOf(
        KeypadSpec("1", action = CalculatorAction.Number(1), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("2", action = CalculatorAction.Number(2), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("3", action = CalculatorAction.Number(3), baseRole = CalculatorButtonRole.Number),
        KeypadSpec("+", R.string.cd_add, CalculatorAction.Operation(CalculatorOperation.Add), CalculatorButtonRole.Operator)
    ),
    listOf(
        KeypadSpec("0", action = CalculatorAction.Number(0), baseRole = CalculatorButtonRole.Number),
        KeypadSpec(".", R.string.cd_decimal, CalculatorAction.Decimal, CalculatorButtonRole.Number),
        KeypadSpec("⌫", R.string.cd_backspace, CalculatorAction.Delete, CalculatorButtonRole.Number),
        KeypadSpec("=", R.string.cd_equals, CalculatorAction.Calculate, CalculatorButtonRole.Equals)
    )
)

/**
 * Fixed-height keypad area: when scientific mode is enabled, buttons smoothly squish vertically
 * inside this area so the equation display above stays the exact same height.
 */
@Composable
fun CalculatorKeypadArea(
    isScientificMode: Boolean,
    isDegreeMode: Boolean,
    enabledPackages: List<CalculatorPackage>,
    onAction: (CalculatorAction) -> Unit,
    onOpenPackage: (String) -> Unit,
    onOpenPackages: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
    ) {
        CalculatorToolbar(
            isScientificMode = isScientificMode,
            isDegreeMode = isDegreeMode,
            enabledPackages = enabledPackages,
            onToggleScientific = { onAction(CalculatorAction.ToggleScientificMode) },
            onToggleAngleUnit = { onAction(CalculatorAction.ToggleAngleUnit) },
            onOpenPackage = onOpenPackage,
            onOpenPackages = onOpenPackages
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val totalGridHeight = maxHeight
            val sciTargetHeight = if (isScientificMode) totalGridHeight * 0.34f else 0.dp
            val animatedSciHeight by animateDpAsState(
                targetValue = sciTargetHeight,
                animationSpec = tween(durationMillis = 220),
                label = "scientificKeypadHeight"
            )

            Column(modifier = Modifier.fillMaxSize()) {
                if (animatedSciHeight > 1.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(animatedSciHeight)
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scientificKeyRows.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { key ->
                                    ScientificButton(
                                        symbol = key.symbol,
                                        contentDescription = key.contentDescription,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = { onAction(key.action) }
                                    )
                                }
                            }
                        }
                    }
                }

                val rowSpacing = if (isScientificMode) 7.dp else 10.dp
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(rowSpacing)
                ) {
                    standardKeyRows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { key ->
                                CalculatorButton(
                                    symbol = key.symbol,
                                    contentDescription = key.contentDescriptionRes?.let { stringResource(it) } ?: key.symbol,
                                    role = key.baseRole,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = { onAction(key.action) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorToolbar(
    isScientificMode: Boolean,
    isDegreeMode: Boolean,
    enabledPackages: List<CalculatorPackage>,
    onToggleScientific: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onOpenPackage: (String) -> Unit,
    onOpenPackages: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side (directly above AC): Scientific icon toggle + DEG/RAD chip
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconToggleButton(
                checked = isScientificMode,
                onCheckedChange = { onToggleScientific() },
                colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = CalculatorIcons.Science,
                    contentDescription = stringResource(R.string.cd_toggle_scientific)
                )
            }

            AnimatedVisibility(visible = isScientificMode) {
                FilterChip(
                    selected = !isDegreeMode,
                    onClick = onToggleAngleUnit,
                    label = {
                        Text(stringResource(if (isDegreeMode) R.string.angle_deg else R.string.angle_rad))
                    }
                )
            }
        }

        // Right side: Horizontally scrollable enabled package shortcuts + pinned package manager button
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                enabledPackages.forEach { pkg ->
                    FilledTonalIconButton(
                        onClick = { onOpenPackage(pkg.id) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = pkg.icon,
                            contentDescription = pkg.localizedName()
                        )
                    }
                }
            }

            IconButton(onClick = onOpenPackages) {
                Icon(
                    imageVector = CalculatorIcons.Extension,
                    contentDescription = stringResource(R.string.cd_manage_packages),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
