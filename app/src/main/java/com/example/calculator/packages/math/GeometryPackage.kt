package com.example.calculator.packages.math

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

private enum class Shape2D(val label: String) {
    CIRCLE("Circle"),
    RECTANGLE("Rectangle"),
    RIGHT_TRIANGLE("Right Triangle"),
    TRIANGLE("Triangle (SSS)"),
    TRAPEZOID("Trapezoid")
}

private enum class Shape3D(val label: String) {
    SPHERE("Sphere"),
    CYLINDER("Cylinder"),
    CONE("Cone"),
    BOX("Box / Cube")
}

object GeometryPackage : CalculatorPackage {
    override val id = "geometry"
    override val name = "Geometry Calculations"
    override val shortName = "Geometry"
    override val description = "Calculate area, perimeter, and volume for 2D & 3D shapes."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.Geometry
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var dimTab by remember { mutableIntStateOf(0) } // 0 = 2D, 1 = 3D
        var shape2D by remember { mutableStateOf(Shape2D.CIRCLE) }
        var shape3D by remember { mutableStateOf(Shape3D.SPHERE) }

        val seed = remember(initialValue) {
            val v = initialValue.toDoubleOrNull()
            if (v != null && v > 0) initialValue else "5"
        }
        var p1 by remember { mutableStateOf(seed) }
        var p2 by remember { mutableStateOf("8") }
        var p3 by remember { mutableStateOf("6") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("2D Shapes", "3D Solids").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { dimTab = idx },
                        selected = dimTab == idx,
                        label = { Text(label) }
                    )
                }
            }

            if (dimTab == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Shape2D.entries.forEach { s ->
                        FilterChip(
                            selected = shape2D == s,
                            onClick = { shape2D = s },
                            label = { Text(s.label) }
                        )
                    }
                }

                when (shape2D) {
                    Shape2D.CIRCLE -> PackageNumberField(p1, { p1 = it }, "Radius (r)")
                    Shape2D.RECTANGLE -> {
                        PackageNumberField(p1, { p1 = it }, "Width (w)")
                        PackageNumberField(p2, { p2 = it }, "Height (h)")
                    }
                    Shape2D.RIGHT_TRIANGLE -> {
                        PackageNumberField(p1, { p1 = it }, "Leg a")
                        PackageNumberField(p2, { p2 = it }, "Leg b")
                    }
                    Shape2D.TRIANGLE -> {
                        PackageNumberField(p1, { p1 = it }, "Side a")
                        PackageNumberField(p2, { p2 = it }, "Side b")
                        PackageNumberField(p3, { p3 = it }, "Side c")
                    }
                    Shape2D.TRAPEZOID -> {
                        PackageNumberField(p1, { p1 = it }, "Base a")
                        PackageNumberField(p2, { p2 = it }, "Base b")
                        PackageNumberField(p3, { p3 = it }, "Height h")
                    }
                }

                val v1 = p1.toDoubleOrNull() ?: 0.0
                val v2 = p2.toDoubleOrNull() ?: 0.0
                val v3 = p3.toDoubleOrNull() ?: 0.0

                val res = when (shape2D) {
                    Shape2D.CIRCLE -> MathPackageEngines.circle(v1)
                    Shape2D.RECTANGLE -> MathPackageEngines.rectangle(v1, v2)
                    Shape2D.RIGHT_TRIANGLE -> MathPackageEngines.rightTriangle(v1, v2)
                    Shape2D.TRIANGLE -> MathPackageEngines.triangleHeron(v1, v2, v3)
                    Shape2D.TRAPEZOID -> MathPackageEngines.trapezoid(v1, v2, v3)
                }.getOrNull()

                if (res != null) {
                    val primaryStr = formatDouble(res.primaryValue, 4)
                    PackageResultCard(
                        title = "${shape2D.label} — ${res.primaryLabel}",
                        primaryValue = primaryStr,
                        breakdown = listOf(res.secondaryLabel to formatDouble(res.secondaryValue, 4)) + res.extra,
                        onApply = { onApplyResult(primaryStr, "${shape2D.label} ${res.primaryLabel}") }
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Shape3D.entries.forEach { s ->
                        FilterChip(
                            selected = shape3D == s,
                            onClick = { shape3D = s },
                            label = { Text(s.label) }
                        )
                    }
                }

                when (shape3D) {
                    Shape3D.SPHERE -> PackageNumberField(p1, { p1 = it }, "Radius (r)")
                    Shape3D.CYLINDER -> {
                        PackageNumberField(p1, { p1 = it }, "Radius (r)")
                        PackageNumberField(p2, { p2 = it }, "Height (h)")
                    }
                    Shape3D.CONE -> {
                        PackageNumberField(p1, { p1 = it }, "Radius (r)")
                        PackageNumberField(p2, { p2 = it }, "Height (h)")
                    }
                    Shape3D.BOX -> {
                        PackageNumberField(p1, { p1 = it }, "Length (l)")
                        PackageNumberField(p2, { p2 = it }, "Width (w)")
                        PackageNumberField(p3, { p3 = it }, "Height (h)")
                    }
                }

                val v1 = p1.toDoubleOrNull() ?: 0.0
                val v2 = p2.toDoubleOrNull() ?: 0.0
                val v3 = p3.toDoubleOrNull() ?: 0.0

                val res = when (shape3D) {
                    Shape3D.SPHERE -> MathPackageEngines.sphere(v1)
                    Shape3D.CYLINDER -> MathPackageEngines.cylinder(v1, v2)
                    Shape3D.CONE -> MathPackageEngines.cone(v1, v2)
                    Shape3D.BOX -> MathPackageEngines.box(v1, v2, v3)
                }.getOrNull()

                if (res != null) {
                    val primaryStr = formatDouble(res.primaryValue, 4)
                    PackageResultCard(
                        title = "${shape3D.label} — ${res.primaryLabel}",
                        primaryValue = primaryStr,
                        breakdown = listOf(res.secondaryLabel to formatDouble(res.secondaryValue, 4)) + res.extra,
                        onApply = { onApplyResult(primaryStr, "${shape3D.label} ${res.primaryLabel}") }
                    )
                }
            }
        }
    }
}
