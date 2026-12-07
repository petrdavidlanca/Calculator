package com.example.calculator.packages

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.calculator.R

enum class PackageCategory(val label: String, @StringRes val labelRes: Int) {
    CONVERSIONS("Conversions", R.string.cat_conversions),
    FINANCE("Finance", R.string.cat_finance),
    MATH("Math & STEM", R.string.cat_math),
    DEVELOPER("Developer", R.string.cat_developer),
    EVERYDAY("Everyday", R.string.cat_everyday),
    INPUT("Smart Input", R.string.cat_input)
}

data class PackageInstallState(
    val packageId: String,
    val isInstalled: Boolean,
    val isEnabled: Boolean
)

/**
 * Contract for every modular calculator extension package.
 * New packages only need to implement this interface and register in [PackageRegistry].
 */
interface CalculatorPackage {
    val id: String
    val name: String
    val shortName: String
    val description: String
    val version: String
    val category: PackageCategory
    val icon: ImageVector
    val isImplemented: Boolean
    val defaultInstalled: Boolean

    @Composable
    fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    )
}

@Composable
fun PackageCategory.localizedLabel(): String = stringResource(labelRes)

@Composable
fun CalculatorPackage.localizedName(): String {
    val resId = packageNameResMap[id]
    return if (resId != null) stringResource(resId) else name
}

@Composable
fun CalculatorPackage.localizedDescription(): String {
    val resId = packageDescResMap[id]
    return if (resId != null) stringResource(resId) else description
}

private val packageNameResMap: Map<String, Int> = mapOf(
    "metric_currency_converter" to R.string.pkg_converter_name,
    "investing_calculator" to R.string.pkg_investing_name,
    "loan_mortgage" to R.string.pkg_loan_name,
    "tip_splitter" to R.string.pkg_tip_name,
    "discount_vat" to R.string.pkg_discount_name,
    "compound_interest" to R.string.pkg_compound_name,
    "date_time" to R.string.pkg_datetime_name,
    "fuel_trip_cost" to R.string.pkg_fuel_name,
    "health_fitness" to R.string.pkg_health_name,
    "geometry" to R.string.pkg_geometry_name,
    "graphing" to R.string.pkg_graphing_name,
    "equation_solver" to R.string.pkg_equations_name,
    "matrix_vector" to R.string.pkg_matrix_name,
    "statistics_probability" to R.string.pkg_stats_name,
    "fraction_ratio" to R.string.pkg_fractions_name,
    "constants_formulas" to R.string.pkg_constants_name,
    "programmer_mode" to R.string.pkg_programmer_name,
    "data_bandwidth" to R.string.pkg_data_name,
    "color_aspect_ratio" to R.string.pkg_color_name,
    "electronics" to R.string.pkg_electronics_name,
    "photo_scan" to R.string.pkg_photoscan_name,
    "voice_input" to R.string.pkg_voice_name,
    "notepad_tape" to R.string.pkg_notepad_name
)

private val packageDescResMap: Map<String, Int> = mapOf(
    "metric_currency_converter" to R.string.pkg_converter_desc,
    "investing_calculator" to R.string.pkg_investing_desc,
    "loan_mortgage" to R.string.pkg_loan_desc,
    "tip_splitter" to R.string.pkg_tip_desc,
    "discount_vat" to R.string.pkg_discount_desc,
    "compound_interest" to R.string.pkg_compound_desc,
    "date_time" to R.string.pkg_datetime_desc,
    "fuel_trip_cost" to R.string.pkg_fuel_desc,
    "health_fitness" to R.string.pkg_health_desc,
    "geometry" to R.string.pkg_geometry_desc,
    "graphing" to R.string.pkg_graphing_desc,
    "equation_solver" to R.string.pkg_equations_desc,
    "matrix_vector" to R.string.pkg_matrix_desc,
    "statistics_probability" to R.string.pkg_stats_desc,
    "fraction_ratio" to R.string.pkg_fractions_desc,
    "constants_formulas" to R.string.pkg_constants_desc,
    "programmer_mode" to R.string.pkg_programmer_desc,
    "data_bandwidth" to R.string.pkg_data_desc,
    "color_aspect_ratio" to R.string.pkg_color_desc,
    "electronics" to R.string.pkg_electronics_desc,
    "photo_scan" to R.string.pkg_photoscan_desc,
    "voice_input" to R.string.pkg_voice_desc,
    "notepad_tape" to R.string.pkg_notepad_desc
)
