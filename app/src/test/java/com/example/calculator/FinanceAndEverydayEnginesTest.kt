package com.example.calculator

import com.example.calculator.packages.everyday.ActivityLevel
import com.example.calculator.packages.everyday.EverydayEngines
import com.example.calculator.packages.finance.FinanceEngines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FinanceAndEverydayEnginesTest {

    @Test
    fun loanCalculation_computesZeroAndNonZeroRateAccurately() {
        val zeroRate = FinanceEngines.calculateLoan(12_000.0, 0.0, 1.0, 12).getOrThrow()
        assertEquals(1_000.0, zeroRate.paymentPerPeriod, 1e-6)
        assertEquals(0.0, zeroRate.totalInterest, 1e-6)

        val mortgage = FinanceEngines.calculateLoan(200_000.0, 6.0, 30.0, 12).getOrThrow()
        assertEquals(1199.10, mortgage.paymentPerPeriod, 0.05)
    }

    @Test
    fun tipDiscountVatAndSavings_computeExpectedValues() {
        val tip = FinanceEngines.calculateTip(100.0, 10.0, 15.0, 5).getOrThrow()
        assertEquals(125.0, tip.totalBill, 1e-6)
        assertEquals(25.0, tip.perPerson, 1e-6)

        val disc = FinanceEngines.calculateDiscount(200.0, 20.0, 10.0).getOrThrow()
        assertEquals(144.0, disc.finalPrice, 1e-6)
        assertEquals(56.0, disc.totalSaved, 1e-6)

        val addVat = FinanceEngines.calculateVat(100.0, 21.0, addVat = true).getOrThrow()
        assertEquals(121.0, addVat.grossAmount, 1e-6)

        val extractVat = FinanceEngines.calculateVat(121.0, 21.0, addVat = false).getOrThrow()
        assertEquals(100.0, extractVat.netAmount, 1e-6)

        val savings = FinanceEngines.calculateCompoundInterest(1000.0, 0.0, 10.0, 2.0, 1).getOrThrow()
        assertEquals(1210.0, savings.futureValue, 0.01)
    }

    @Test
    fun everydayEngines_dateFuelHealthPace_computeCorrectly() {
        val diff = EverydayEngines.dateDifference(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 15))
        assertEquals(14L, diff.totalDays)
        assertEquals(10L, diff.businessDays)

        val shifted = EverydayEngines.shiftDate(LocalDate.of(2026, 1, 1), 0, 1, 0, 5, add = true)
        assertEquals(LocalDate.of(2026, 2, 6), shifted)

        val fuel = EverydayEngines.calculateFuelTrip(200.0, 7.5, 2.0, 3, isMetric = true).getOrThrow()
        assertEquals(15.0, fuel.fuelNeeded, 1e-6)
        assertEquals(30.0, fuel.totalCost, 1e-6)
        assertEquals(10.0, fuel.costPerPassenger, 1e-6)

        val bmi = EverydayEngines.calculateBmi(70.0, 175.0).getOrThrow()
        assertEquals(22.86, bmi.bmi, 0.02)
        assertEquals("Normal", bmi.category)

        val cals = EverydayEngines.calculateCalories(70.0, 175.0, 30.0, true, ActivityLevel.SEDENTARY).getOrThrow()
        assertTrue(cals.bmr > 1600.0)
        assertEquals(cals.bmr * 1.2, cals.tdee, 1e-6)

        val pace = EverydayEngines.calculatePace(10.0, 3000.0).getOrThrow()
        assertEquals("5:00", EverydayEngines.formatDurationMmSs(pace.secondsPerKm))
        assertEquals(12.0, pace.speedKmh, 1e-6)
    }

    @Test
    fun investingCalculator_projectionRoiCagrAndDividends() {
        val proj = FinanceEngines.calculateInvestmentProjection(
            initialInvestment = 10_000.0,
            monthlyDca = 0.0,
            annualReturnPercent = 10.0,
            annualInflationPercent = 2.0,
            expenseRatioPercent = 0.0,
            capitalGainsTaxPercent = 20.0,
            years = 1.0
        ).getOrThrow()
        assertEquals(11_000.0, proj.finalValueBeforeTax, 0.5)
        assertEquals(200.0, proj.taxPaid, 0.5)
        assertEquals(10_800.0, proj.finalValueAfterTax, 0.5)
        assertTrue(proj.inflationAdjustedValue < proj.finalValueAfterTax)

        val roi = FinanceEngines.calculateRoiCagr(10_000.0, 20_000.0, 10.0).getOrThrow()
        assertEquals(100.0, roi.totalRoiPercent, 1e-6)
        assertEquals(7.177, roi.cagrPercent, 0.01)
        assertEquals(2.0, roi.multiplier, 1e-6)

        val div = FinanceEngines.calculateDividends(
            initialPortfolio = 100_000.0,
            dividendYieldPercent = 4.0,
            annualDivGrowthPercent = 5.0,
            annualPriceGrowthPercent = 5.0,
            years = 1,
            reinvestDrip = true
        ).getOrThrow()
        assertEquals(4_000.0, div.projectedAnnualDividend, 1e-6)
        assertEquals(109_000.0, div.finalPortfolioValue, 1e-6)

        // Regression guards: excessive years & <= -100% return must fail cleanly without hanging/NaN
        assertTrue(FinanceEngines.calculateCompoundInterest(1000.0, 100.0, 5.0, 999999.0).isFailure)
        assertTrue(
            FinanceEngines.calculateInvestmentProjection(1000.0, 0.0, -100.0, 2.0, 0.5, 0.0, 5.0).isFailure
        )
    }
}
