package com.example.calculator.packages

import com.example.calculator.packages.converter.MetricCurrencyConverterPackage
import com.example.calculator.packages.developer.ColorAspectRatioPackage
import com.example.calculator.packages.developer.DataBandwidthPackage
import com.example.calculator.packages.developer.ElectronicsPackage
import com.example.calculator.packages.developer.ProgrammerModePackage
import com.example.calculator.packages.everyday.DateTimePackage
import com.example.calculator.packages.everyday.FuelTripCostPackage
import com.example.calculator.packages.everyday.HealthFitnessPackage
import com.example.calculator.packages.finance.CompoundInterestPackage
import com.example.calculator.packages.finance.DiscountVatPackage
import com.example.calculator.packages.finance.InvestingCalculatorPackage
import com.example.calculator.packages.finance.LoanMortgagePackage
import com.example.calculator.packages.finance.TipSplitterPackage
import com.example.calculator.packages.input.NotepadTapePackage
import com.example.calculator.packages.input.PhotoScanPackage
import com.example.calculator.packages.input.VoiceInputPackage
import com.example.calculator.packages.math.ConstantsFormulaPackage
import com.example.calculator.packages.math.EquationSolverPackage
import com.example.calculator.packages.math.FractionRatioPackage
import com.example.calculator.packages.math.GeometryPackage
import com.example.calculator.packages.math.GraphingPackage
import com.example.calculator.packages.math.MatrixVectorPackage
import com.example.calculator.packages.math.StatisticsProbabilityPackage

/**
 * Central registry for all 23 modular calculator packages.
 */
object PackageRegistry {

    val allPackages: List<CalculatorPackage> = listOf(
        // Conversions
        MetricCurrencyConverterPackage,

        // Finance
        InvestingCalculatorPackage,
        LoanMortgagePackage,
        TipSplitterPackage,
        DiscountVatPackage,
        CompoundInterestPackage,

        // Everyday
        DateTimePackage,
        FuelTripCostPackage,
        HealthFitnessPackage,

        // Math & STEM
        GeometryPackage,
        GraphingPackage,
        EquationSolverPackage,
        MatrixVectorPackage,
        StatisticsProbabilityPackage,
        FractionRatioPackage,
        ConstantsFormulaPackage,

        // Developer & Engineering
        ProgrammerModePackage,
        DataBandwidthPackage,
        ColorAspectRatioPackage,
        ElectronicsPackage,

        // Smart Input & Productivity
        PhotoScanPackage,
        VoiceInputPackage,
        NotepadTapePackage
    )

    fun findById(id: String): CalculatorPackage? =
        allPackages.firstOrNull { it.id == id }

    fun defaultStates(): Map<String, PackageInstallState> =
        allPackages.associate { pkg ->
            pkg.id to PackageInstallState(
                packageId = pkg.id,
                isInstalled = pkg.defaultInstalled,
                isEnabled = pkg.defaultInstalled
            )
        }
}
