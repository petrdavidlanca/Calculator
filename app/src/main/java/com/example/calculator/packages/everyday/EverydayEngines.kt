package com.example.calculator.packages.everyday

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

data class DateDiffResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Double,
    val businessDays: Long
)

data class FuelTripResult(
    val fuelNeeded: Double,
    val totalCost: Double,
    val costPerPassenger: Double
)

data class BmiResult(
    val bmi: Double,
    val category: String
)

data class CalorieResult(
    val bmr: Double,
    val tdee: Double,
    val mildLoss: Double,
    val mildGain: Double
)

data class PaceResult(
    val secondsPerKm: Double,
    val secondsPerMile: Double,
    val speedKmh: Double
)

enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHT("Light", 1.375),
    MODERATE("Moderate", 1.55),
    ACTIVE("Active", 1.725),
    ATHLETE("Athlete", 1.9)
}

object EverydayEngines {

    fun dateDifference(start: LocalDate, end: LocalDate): DateDiffResult {
        val (from, to) = if (start <= end) start to end else end to start
        val period = Period.between(from, to)
        val totalDays = ChronoUnit.DAYS.between(from, to)
        val businessDays = countBusinessDays(from, to)
        return DateDiffResult(
            years = period.years,
            months = period.months,
            days = period.days,
            totalDays = totalDays,
            totalWeeks = totalDays / 7.0,
            businessDays = businessDays
        )
    }

    private fun countBusinessDays(start: LocalDate, end: LocalDate): Long {
        val totalDays = ChronoUnit.DAYS.between(start, end)
        if (totalDays <= 0L) return 0L
        val fullWeeks = totalDays / 7L
        val remainder = (totalDays % 7L).toInt()
        var extra = 0L
        var cursor = start.plusWeeks(fullWeeks)
        repeat(remainder) {
            if (cursor.dayOfWeek != DayOfWeek.SATURDAY && cursor.dayOfWeek != DayOfWeek.SUNDAY) {
                extra++
            }
            cursor = cursor.plusDays(1)
        }
        return fullWeeks * 5L + extra
    }

    fun shiftDate(
        base: LocalDate,
        years: Long,
        months: Long,
        weeks: Long,
        days: Long,
        add: Boolean
    ): LocalDate {
        val sign = if (add) 1L else -1L
        return base
            .plusYears(sign * years)
            .plusMonths(sign * months)
            .plusWeeks(sign * weeks)
            .plusDays(sign * days)
    }

    fun calculateFuelTrip(
        distance: Double,
        efficiency: Double,
        fuelPrice: Double,
        passengers: Int,
        isMetric: Boolean
    ): Result<FuelTripResult> {
        if (distance < 0 || efficiency <= 0 || fuelPrice < 0 || passengers <= 0) {
            return Result.failure(IllegalArgumentException("Enter valid trip values"))
        }
        val fuelNeeded = if (isMetric) {
            // efficiency = L / 100 km
            (distance / 100.0) * efficiency
        } else {
            // efficiency = miles per gallon (MPG)
            distance / efficiency
        }
        val totalCost = fuelNeeded * fuelPrice
        return Result.success(
            FuelTripResult(
                fuelNeeded = fuelNeeded,
                totalCost = totalCost,
                costPerPassenger = totalCost / passengers
            )
        )
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): Result<BmiResult> {
        if (weightKg <= 0 || heightCm <= 0) {
            return Result.failure(IllegalArgumentException("Enter positive weight and height"))
        }
        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)
        val category = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Normal"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
        return Result.success(BmiResult(bmi = bmi, category = category))
    }

    fun calculateCalories(
        weightKg: Double,
        heightCm: Double,
        ageYears: Double,
        isMale: Boolean,
        activity: ActivityLevel
    ): Result<CalorieResult> {
        if (weightKg <= 0 || heightCm <= 0 || ageYears <= 0) {
            return Result.failure(IllegalArgumentException("Enter positive values"))
        }
        // Mifflin-St Jeor equation
        val base = 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears
        val bmr = if (isMale) base + 5.0 else base - 161.0
        val tdee = bmr * activity.multiplier
        return Result.success(
            CalorieResult(
                bmr = bmr,
                tdee = tdee,
                mildLoss = (tdee - 300.0).coerceAtLeast(1200.0),
                mildGain = tdee + 300.0
            )
        )
    }

    fun calculatePace(distanceKm: Double, totalSeconds: Double): Result<PaceResult> {
        if (distanceKm <= 0 || totalSeconds <= 0) {
            return Result.failure(IllegalArgumentException("Enter positive distance and duration"))
        }
        val secPerKm = totalSeconds / distanceKm
        val secPerMile = secPerKm * 1.609344
        val speedKmh = distanceKm / (totalSeconds / 3600.0)
        return Result.success(
            PaceResult(
                secondsPerKm = secPerKm,
                secondsPerMile = secPerMile,
                speedKmh = speedKmh
            )
        )
    }

    fun formatDurationMmSs(seconds: Double): String {
        val total = abs(seconds).toLong()
        val mins = total / 60
        val secs = total % 60
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }
}
