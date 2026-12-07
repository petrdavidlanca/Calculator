package com.example.calculator.packages.math

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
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

object StatisticsProbabilityPackage : CalculatorPackage {
    override val id = "statistics_probability"
    override val name = "Statistics & Probability"
    override val shortName = "Stats"
    override val description = "Mean, median, standard deviation, variance, nPr, nCr, and binomial."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.BarChart
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Data Set, 1 = Combinatorics
        var dataText by remember { mutableStateOf("12, 15, 18, 20, 20, 24, 31") }

        var nText by remember { mutableStateOf("10") }
        var rText by remember { mutableStateOf("3") }
        var pText by remember { mutableStateOf("0.5") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Data Set", "Combinatorics").forEachIndexed { idx, label ->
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
                    value = dataText,
                    onValueChange = { dataText = it },
                    label = { Text("Numbers (comma or space separated)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                val numbers = remember(dataText) { MathPackageEngines.parseNumberList(dataText) }
                val stats = remember(numbers) { MathPackageEngines.computeStatistics(numbers).getOrNull() }

                if (stats != null) {
                    val meanStr = formatDouble(stats.mean, 4)
                    PackageResultCard(
                        title = "Mean (${stats.count} values)",
                        primaryValue = meanStr,
                        breakdown = listOf(
                            "Sum" to formatDouble(stats.sum, 4),
                            "Median" to formatDouble(stats.median, 4),
                            "Mode" to stats.mode,
                            "Min / Max" to "${formatDouble(stats.min, 4)} / ${formatDouble(stats.max, 4)}",
                            "Range" to formatDouble(stats.range, 4),
                            "Sample std dev (s)" to formatDouble(stats.sampleStdDev, 4),
                            "Population std dev (σ)" to formatDouble(stats.populationStdDev, 4),
                            "Variance (σ²)" to formatDouble(stats.populationVariance, 4)
                        ),
                        applyButtonLabel = "Use mean in calculator",
                        onApply = { onApplyResult(meanStr, "Mean of ${stats.count} values") }
                    )
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PackageNumberField(nText, { nText = it }, "n (total)", Modifier.weight(1f))
                    PackageNumberField(rText, { rText = it }, "r / k (choose)", Modifier.weight(1f))
                }
                PackageNumberField(
                    value = pText,
                    onValueChange = { pText = it },
                    label = "Success probability p (0 to 1)"
                )

                val n = nText.toIntOrNull() ?: -1
                val r = rText.toIntOrNull() ?: -1
                val p = pText.toDoubleOrNull() ?: -1.0

                val nCr = MathPackageEngines.combinations(n, r).getOrNull()
                val nPr = MathPackageEngines.permutations(n, r).getOrNull()
                val binom = MathPackageEngines.binomialProbability(n, r, p).getOrNull()

                if (nCr != null && nPr != null) {
                    val nCrStr = nCr.toString()
                    PackageResultCard(
                        title = "Combinations C($n, $r)",
                        primaryValue = nCrStr,
                        breakdown = listOf(
                            "Permutations P($n, $r)" to nPr.toString(),
                            "Binomial P(X = $r)" to (binom?.let { formatDouble(it, 6) } ?: "Enter p ∈ [0, 1]")
                        ),
                        applyButtonLabel = "Use C($n, $r) in calculator",
                        onApply = { onApplyResult(nCrStr, "C($n, $r)") }
                    )
                } else {
                    PackageResultCard(
                        title = "Combinatorics",
                        primaryValue = "Require 0 ≤ r ≤ n ≤ 100",
                        applyButtonLabel = null
                    )
                }
            }
        }
    }
}
