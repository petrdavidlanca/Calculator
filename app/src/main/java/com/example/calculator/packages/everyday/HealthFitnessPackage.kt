package com.example.calculator.packages.everyday

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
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

object HealthFitnessPackage : CalculatorPackage {
    override val id = "health_fitness"
    override val name = "Health & Fitness"
    override val shortName = "Health"
    override val description = "BMI, BMR / daily calories (TDEE), and running pace calculator."
    override val version = "1.0.0"
    override val category = PackageCategory.EVERYDAY
    override val icon: ImageVector = CalculatorIcons.Favorite
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = BMI, 1 = Calories, 2 = Pace
        var weightText by remember { mutableStateOf("72") }
        var heightText by remember { mutableStateOf("176") }
        var ageText by remember { mutableStateOf("28") }
        var isMale by remember { mutableStateOf(true) }
        var activity by remember { mutableStateOf(ActivityLevel.MODERATE) }

        var runDistText by remember { mutableStateOf("10") }
        var runMinText by remember { mutableStateOf("50") }
        var runSecText by remember { mutableStateOf("0") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("BMI", "Calories", "Pace").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 3),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label) }
                    )
                }
            }

            when (tab) {
                0 -> {
                    PackageNumberField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = "Weight",
                        suffix = "kg"
                    )
                    PackageNumberField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = "Height",
                        suffix = "cm"
                    )
                    val res = EverydayEngines.calculateBmi(
                        weightKg = weightText.toDoubleOrNull() ?: 0.0,
                        heightCm = heightText.toDoubleOrNull() ?: 0.0
                    ).getOrNull()

                    if (res != null) {
                        val bmiFormatted = formatDouble(res.bmi, 1)
                        PackageResultCard(
                            title = "Body Mass Index (BMI)",
                            primaryValue = bmiFormatted,
                            breakdown = listOf(
                                "Category" to res.category,
                                "Healthy range" to "18.5 – 24.9"
                            ),
                            onApply = { onApplyResult(bmiFormatted, "BMI ($weightText kg, $heightText cm)") }
                        )
                    }
                }

                1 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Male") })
                        FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Female") })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PackageNumberField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = "Weight",
                            suffix = "kg",
                            modifier = Modifier.weight(1f)
                        )
                        PackageNumberField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = "Height",
                            suffix = "cm",
                            modifier = Modifier.weight(1f)
                        )
                        PackageNumberField(
                            value = ageText,
                            onValueChange = { ageText = it },
                            label = "Age",
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = activity == lvl,
                                onClick = { activity = lvl },
                                label = { Text(lvl.label) }
                            )
                        }
                    }

                    val res = EverydayEngines.calculateCalories(
                        weightKg = weightText.toDoubleOrNull() ?: 0.0,
                        heightCm = heightText.toDoubleOrNull() ?: 0.0,
                        ageYears = ageText.toDoubleOrNull() ?: 0.0,
                        isMale = isMale,
                        activity = activity
                    ).getOrNull()

                    if (res != null) {
                        val tdeeStr = formatDouble(res.tdee, 0)
                        PackageResultCard(
                            title = "Daily maintenance calories (TDEE)",
                            primaryValue = "$tdeeStr kcal",
                            breakdown = listOf(
                                "Basal metabolic rate (BMR)" to "${formatDouble(res.bmr, 0)} kcal",
                                "Mild weight loss" to "${formatDouble(res.mildLoss, 0)} kcal",
                                "Mild weight gain" to "${formatDouble(res.mildGain, 0)} kcal"
                            ),
                            onApply = { onApplyResult(tdeeStr, "Daily TDEE (${activity.label})") }
                        )
                    }
                }

                2 -> {
                    PackageNumberField(
                        value = runDistText,
                        onValueChange = { runDistText = it },
                        label = "Distance",
                        suffix = "km"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PackageNumberField(
                            value = runMinText,
                            onValueChange = { runMinText = it },
                            label = "Minutes",
                            modifier = Modifier.weight(1f)
                        )
                        PackageNumberField(
                            value = runSecText,
                            onValueChange = { runSecText = it },
                            label = "Seconds",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val totalSec = (runMinText.toDoubleOrNull() ?: 0.0) * 60.0 + (runSecText.toDoubleOrNull() ?: 0.0)
                    val res = EverydayEngines.calculatePace(
                        distanceKm = runDistText.toDoubleOrNull() ?: 0.0,
                        totalSeconds = totalSec
                    ).getOrNull()

                    if (res != null) {
                        val kmPace = EverydayEngines.formatDurationMmSs(res.secondsPerKm)
                        val miPace = EverydayEngines.formatDurationMmSs(res.secondsPerMile)
                        val speedStr = formatDouble(res.speedKmh, 2)
                        PackageResultCard(
                            title = "Running pace",
                            primaryValue = "$kmPace /km",
                            breakdown = listOf(
                                "Pace per mile" to "$miPace /mi",
                                "Average speed" to "$speedStr km/h"
                            ),
                            applyButtonLabel = "Use speed (km/h) in calculator",
                            onApply = { onApplyResult(speedStr, "Running speed ($runDistText km)") }
                        )
                    }
                }
            }
        }
    }
}
