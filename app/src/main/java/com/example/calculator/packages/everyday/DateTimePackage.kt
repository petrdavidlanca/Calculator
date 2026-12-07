package com.example.calculator.packages.everyday

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.calculator.packages.common.PackageSectionCard
import com.example.calculator.ui.components.CalculatorIcons
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateTimePackage : CalculatorPackage {
    override val id = "date_time"
    override val name = "Date & Time Calculator"
    override val shortName = "Date"
    override val description = "Days between dates, add or subtract durations, and weekdays."
    override val version = "1.0.0"
    override val category = PackageCategory.EVERYDAY
    override val icon: ImageVector = CalculatorIcons.Calendar
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val today = remember { LocalDate.now() }
        var mode by remember { mutableIntStateOf(0) } // 0 = Between dates, 1 = Add/Subtract

        // Start / Base date fields
        var startYear by remember { mutableStateOf(today.year.toString()) }
        var startMonth by remember { mutableStateOf(today.monthValue.toString()) }
        var startDay by remember { mutableStateOf(today.dayOfMonth.toString()) }

        // End date fields
        val nextMonth = remember { today.plusDays(30) }
        var endYear by remember { mutableStateOf(nextMonth.year.toString()) }
        var endMonth by remember { mutableStateOf(nextMonth.monthValue.toString()) }
        var endDay by remember { mutableStateOf(nextMonth.dayOfMonth.toString()) }

        // Shift fields
        var isAdd by remember { mutableStateOf(true) }
        var shiftYears by remember { mutableStateOf("0") }
        var shiftMonths by remember { mutableStateOf("0") }
        var shiftWeeks by remember { mutableStateOf("0") }
        var shiftDays by remember {
            val seed = initialValue.toLongOrNull()?.takeIf { it > 0 && it < 10000 }?.toString() ?: "30"
            mutableStateOf(seed)
        }

        val startDate = remember(startYear, startMonth, startDay) {
            parseLocalDate(startYear, startMonth, startDay)
        }
        val endDate = remember(endYear, endMonth, endDay) {
            parseLocalDate(endYear, endMonth, endDay)
        }

        val dateFormatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US) }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Between Dates", "Add / Subtract").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { mode = idx },
                        selected = mode == idx,
                        label = { Text(label) }
                    )
                }
            }

            DateInputCard(
                title = if (mode == 0) "Start date" else "Base date",
                year = startYear,
                month = startMonth,
                day = startDay,
                onYearChange = { startYear = it },
                onMonthChange = { startMonth = it },
                onDayChange = { startDay = it },
                onSetToday = {
                    startYear = today.year.toString()
                    startMonth = today.monthValue.toString()
                    startDay = today.dayOfMonth.toString()
                }
            )

            if (mode == 0) {
                DateInputCard(
                    title = "End date",
                    year = endYear,
                    month = endMonth,
                    day = endDay,
                    onYearChange = { endYear = it },
                    onMonthChange = { endMonth = it },
                    onDayChange = { endDay = it },
                    onSetToday = {
                        endYear = today.year.toString()
                        endMonth = today.monthValue.toString()
                        endDay = today.dayOfMonth.toString()
                    }
                )

                if (startDate != null && endDate != null) {
                    val diff = EverydayEngines.dateDifference(startDate, endDate)
                    PackageResultCard(
                        title = "Duration",
                        primaryValue = "${diff.totalDays} days",
                        breakdown = listOf(
                            "Breakdown" to "${diff.years}y ${diff.months}m ${diff.days}d",
                            "Weeks" to formatDouble(diff.totalWeeks, 2),
                            "Business days (Mon–Fri)" to "${diff.businessDays}"
                        ),
                        applyButtonLabel = "Use total days in calculator",
                        onApply = {
                            onApplyResult(
                                diff.totalDays.toString(),
                                "${startDate.format(dateFormatter)} → ${endDate.format(dateFormatter)}"
                            )
                        }
                    )
                } else {
                    Text(
                        text = "Enter valid calendar dates (YYYY / MM / DD).",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = isAdd, onClick = { isAdd = true }, label = { Text("Add (+)") })
                    FilterChip(selected = !isAdd, onClick = { isAdd = false }, label = { Text("Subtract (−)") })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PackageNumberField(
                        value = shiftYears,
                        onValueChange = { shiftYears = it },
                        label = "Years",
                        modifier = Modifier.weight(1f)
                    )
                    PackageNumberField(
                        value = shiftMonths,
                        onValueChange = { shiftMonths = it },
                        label = "Months",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PackageNumberField(
                        value = shiftWeeks,
                        onValueChange = { shiftWeeks = it },
                        label = "Weeks",
                        modifier = Modifier.weight(1f)
                    )
                    PackageNumberField(
                        value = shiftDays,
                        onValueChange = { shiftDays = it },
                        label = "Days",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (startDate != null) {
                    val resultDate = EverydayEngines.shiftDate(
                        base = startDate,
                        years = shiftYears.toLongOrNull() ?: 0L,
                        months = shiftMonths.toLongOrNull() ?: 0L,
                        weeks = shiftWeeks.toLongOrNull() ?: 0L,
                        days = shiftDays.toLongOrNull() ?: 0L,
                        add = isAdd
                    )
                    val dayOfWeek = resultDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                    val totalDelta = EverydayEngines.dateDifference(startDate, resultDate).totalDays
                    PackageResultCard(
                        title = "Resulting date",
                        primaryValue = resultDate.format(dateFormatter),
                        breakdown = listOf(
                            "Day of week" to dayOfWeek,
                            "Total day offset" to "$totalDelta days"
                        ),
                        applyButtonLabel = "Use day offset in calculator",
                        onApply = {
                            onApplyResult(
                                totalDelta.toString(),
                                "Days from ${startDate.format(dateFormatter)} to ${resultDate.format(dateFormatter)}"
                            )
                        }
                    )
                }
            }
        }
    }

    private fun parseLocalDate(y: String, m: String, d: String): LocalDate? = runCatching {
        LocalDate.of(y.toInt(), m.toInt(), d.toInt())
    }.getOrNull()
}

@Composable
private fun DateInputCard(
    title: String,
    year: String,
    month: String,
    day: String,
    onYearChange: (String) -> Unit,
    onMonthChange: (String) -> Unit,
    onDayChange: (String) -> Unit,
    onSetToday: () -> Unit
) {
    PackageSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onSetToday) {
                Text("Today")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PackageNumberField(
                value = year,
                onValueChange = { if (it.length <= 4) onYearChange(it) },
                label = "Year",
                modifier = Modifier.weight(1.3f)
            )
            PackageNumberField(
                value = month,
                onValueChange = { if (it.length <= 2) onMonthChange(it) },
                label = "Month",
                modifier = Modifier.weight(1f)
            )
            PackageNumberField(
                value = day,
                onValueChange = { if (it.length <= 2) onDayChange(it) },
                label = "Day",
                modifier = Modifier.weight(1f)
            )
        }
    }
}
