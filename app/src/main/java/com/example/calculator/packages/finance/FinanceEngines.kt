package com.example.calculator.packages.finance

import kotlin.math.pow

data class LoanResult(
    val paymentPerPeriod: Double,
    val totalPayment: Double,
    val totalInterest: Double,
    val numberOfPayments: Int
)

data class TipResult(
    val taxAmount: Double,
    val tipAmount: Double,
    val totalBill: Double,
    val perPerson: Double
)

data class DiscountResult(
    val finalPrice: Double,
    val totalSaved: Double,
    val effectiveDiscountPercent: Double
)

data class VatResult(
    val netAmount: Double,
    val taxAmount: Double,
    val grossAmount: Double
)

data class CompoundInterestResult(
    val futureValue: Double,
    val totalContributed: Double,
    val totalInterest: Double
)

data class InvestmentProjectionResult(
    val finalValueBeforeTax: Double,
    val finalValueAfterTax: Double,
    val inflationAdjustedValue: Double,
    val totalInvested: Double,
    val grossGain: Double,
    val taxPaid: Double,
    val netGain: Double,
    val totalReturnPercent: Double
)

data class RoiCagrResult(
    val netProfit: Double,
    val totalRoiPercent: Double,
    val cagrPercent: Double,
    val multiplier: Double,
    val doublingYears: Double?
)

data class DividendResult(
    val finalPortfolioValue: Double,
    val projectedAnnualDividend: Double,
    val projectedMonthlyDividend: Double,
    val totalDividendsEarned: Double,
    val yieldOnCostPercent: Double
)

object FinanceEngines {

    private const val MAX_YEARS = 200.0

    fun calculateLoan(
        principal: Double,
        annualRatePercent: Double,
        years: Double,
        paymentsPerYear: Int = 12
    ): Result<LoanResult> {
        if (principal <= 0 || years <= 0 || years > MAX_YEARS || paymentsPerYear <= 0 || annualRatePercent < 0) {
            return Result.failure(IllegalArgumentException("Enter valid loan parameters (years ≤ 200)"))
        }
        val n = (years * paymentsPerYear).toInt().coerceAtLeast(1)
        val periodRate = (annualRatePercent / 100.0) / paymentsPerYear
        val payment = if (periodRate == 0.0) {
            principal / n
        } else {
            val factor = (1.0 + periodRate).pow(n)
            principal * (periodRate * factor) / (factor - 1.0)
        }
        val total = payment * n
        val interest = total - principal
        return Result.success(
            LoanResult(
                paymentPerPeriod = payment,
                totalPayment = total,
                totalInterest = interest,
                numberOfPayments = n
            )
        )
    }

    fun calculateTip(
        subtotal: Double,
        taxPercent: Double,
        tipPercent: Double,
        people: Int
    ): Result<TipResult> {
        if (subtotal < 0 || taxPercent < 0 || tipPercent < 0 || people <= 0) {
            return Result.failure(IllegalArgumentException("Invalid bill values"))
        }
        val tax = subtotal * (taxPercent / 100.0)
        val tip = subtotal * (tipPercent / 100.0)
        val total = subtotal + tax + tip
        return Result.success(
            TipResult(
                taxAmount = tax,
                tipAmount = tip,
                totalBill = total,
                perPerson = total / people
            )
        )
    }

    fun calculateDiscount(
        originalPrice: Double,
        discountPercent: Double,
        extraDiscountPercent: Double = 0.0
    ): Result<DiscountResult> {
        if (originalPrice < 0 || discountPercent !in 0.0..100.0 || extraDiscountPercent !in 0.0..100.0) {
            return Result.failure(IllegalArgumentException("Discount must be between 0% and 100%"))
        }
        val afterFirst = originalPrice * (1.0 - discountPercent / 100.0)
        val finalPrice = afterFirst * (1.0 - extraDiscountPercent / 100.0)
        val saved = originalPrice - finalPrice
        val effective = if (originalPrice == 0.0) 0.0 else (saved / originalPrice) * 100.0
        return Result.success(
            DiscountResult(
                finalPrice = finalPrice,
                totalSaved = saved,
                effectiveDiscountPercent = effective
            )
        )
    }

    fun calculateVat(
        amount: Double,
        taxRatePercent: Double,
        addVat: Boolean
    ): Result<VatResult> {
        if (amount < 0 || taxRatePercent < 0) {
            return Result.failure(IllegalArgumentException("Enter non-negative values"))
        }
        val rate = taxRatePercent / 100.0
        return if (addVat) {
            val tax = amount * rate
            Result.success(VatResult(netAmount = amount, taxAmount = tax, grossAmount = amount + tax))
        } else {
            val net = amount / (1.0 + rate)
            val tax = amount - net
            Result.success(VatResult(netAmount = net, taxAmount = tax, grossAmount = amount))
        }
    }

    fun calculateCompoundInterest(
        initialDeposit: Double,
        monthlyContribution: Double,
        annualRatePercent: Double,
        years: Double,
        compoundsPerYear: Int = 12
    ): Result<CompoundInterestResult> {
        if (initialDeposit < 0 || monthlyContribution < 0 || annualRatePercent < 0 ||
            years <= 0 || years > MAX_YEARS || compoundsPerYear <= 0
        ) {
            return Result.failure(IllegalArgumentException("Enter valid savings parameters (years ≤ 200)"))
        }
        val r = annualRatePercent / 100.0
        val months = (years * 12).toInt().coerceAtLeast(1)
        val effectiveMonthlyRate = if (r == 0.0) {
            0.0
        } else {
            (1.0 + r / compoundsPerYear).pow(compoundsPerYear.toDouble() / 12.0) - 1.0
        }

        var balance = initialDeposit
        for (m in 1..months) {
            balance = balance * (1.0 + effectiveMonthlyRate) + monthlyContribution
        }
        val totalContributed = initialDeposit + monthlyContribution * months
        return Result.success(
            CompoundInterestResult(
                futureValue = balance,
                totalContributed = totalContributed,
                totalInterest = balance - totalContributed
            )
        )
    }

    fun calculateInvestmentProjection(
        initialInvestment: Double,
        monthlyDca: Double,
        annualReturnPercent: Double,
        annualInflationPercent: Double,
        expenseRatioPercent: Double,
        capitalGainsTaxPercent: Double,
        years: Double
    ): Result<InvestmentProjectionResult> {
        if (initialInvestment < 0 || monthlyDca < 0 || years <= 0 || years > MAX_YEARS ||
            annualInflationPercent < 0 || expenseRatioPercent < 0 || capitalGainsTaxPercent !in 0.0..100.0
        ) {
            return Result.failure(IllegalArgumentException("Enter valid investment parameters (years ≤ 200)"))
        }
        val netAnnualRate = (annualReturnPercent - expenseRatioPercent) / 100.0
        if (1.0 + netAnnualRate <= 0.0) {
            return Result.failure(IllegalArgumentException("Net annual return must be above -100%"))
        }
        val months = (years * 12).toInt().coerceAtLeast(1)
        val monthlyRate = (1.0 + netAnnualRate).pow(1.0 / 12.0) - 1.0

        var balance = initialInvestment
        for (m in 1..months) {
            balance = balance * (1.0 + monthlyRate) + monthlyDca
        }

        val totalInvested = initialInvestment + monthlyDca * months
        val grossGain = balance - totalInvested
        val taxPaid = if (grossGain > 0) grossGain * (capitalGainsTaxPercent / 100.0) else 0.0
        val afterTax = balance - taxPaid
        val inflationFactor = (1.0 + annualInflationPercent / 100.0).pow(years)
        val realValue = afterTax / inflationFactor
        val netGain = afterTax - totalInvested
        val totalReturnPct = if (totalInvested > 0) (netGain / totalInvested) * 100.0 else 0.0

        return Result.success(
            InvestmentProjectionResult(
                finalValueBeforeTax = balance,
                finalValueAfterTax = afterTax,
                inflationAdjustedValue = realValue,
                totalInvested = totalInvested,
                grossGain = grossGain,
                taxPaid = taxPaid,
                netGain = netGain,
                totalReturnPercent = totalReturnPct
            )
        )
    }

    fun calculateRoiCagr(
        startValue: Double,
        endValue: Double,
        years: Double
    ): Result<RoiCagrResult> {
        if (startValue <= 0 || endValue < 0 || years <= 0) {
            return Result.failure(IllegalArgumentException("Start value and years must be > 0"))
        }
        val netProfit = endValue - startValue
        val roiPct = (netProfit / startValue) * 100.0
        val multiplier = endValue / startValue
        val cagrPct = if (endValue == 0.0) -100.0 else (multiplier.pow(1.0 / years) - 1.0) * 100.0
        val doubling = if (cagrPct > 0.01) 72.0 / cagrPct else null

        return Result.success(
            RoiCagrResult(
                netProfit = netProfit,
                totalRoiPercent = roiPct,
                cagrPercent = cagrPct,
                multiplier = multiplier,
                doublingYears = doubling
            )
        )
    }

    fun calculateDividends(
        initialPortfolio: Double,
        dividendYieldPercent: Double,
        annualDivGrowthPercent: Double,
        annualPriceGrowthPercent: Double,
        years: Int,
        reinvestDrip: Boolean
    ): Result<DividendResult> {
        if (initialPortfolio <= 0 || dividendYieldPercent < 0 || years <= 0 || years > MAX_YEARS.toInt()) {
            return Result.failure(IllegalArgumentException("Enter positive portfolio and years (≤ 200)"))
        }
        var portfolio = initialPortfolio
        var yieldRate = dividendYieldPercent / 100.0
        val divGrowth = annualDivGrowthPercent / 100.0
        val priceGrowth = annualPriceGrowthPercent / 100.0
        var totalDivs = 0.0
        var lastYearDiv = portfolio * yieldRate

        for (y in 1..years) {
            val yearlyDiv = if (reinvestDrip) {
                portfolio * yieldRate
            } else {
                initialPortfolio * (dividendYieldPercent / 100.0) * (1.0 + divGrowth).pow(y - 1)
            }
            lastYearDiv = yearlyDiv
            totalDivs += yearlyDiv
            portfolio *= (1.0 + priceGrowth)
            if (reinvestDrip) {
                portfolio += yearlyDiv
                yieldRate *= (1.0 + divGrowth) / (1.0 + priceGrowth).coerceAtLeast(0.01)
            }
        }

        val yoc = (lastYearDiv / initialPortfolio) * 100.0
        return Result.success(
            DividendResult(
                finalPortfolioValue = portfolio,
                projectedAnnualDividend = lastYearDiv,
                projectedMonthlyDividend = lastYearDiv / 12.0,
                totalDividendsEarned = totalDivs,
                yieldOnCostPercent = yoc
            )
        )
    }
}
