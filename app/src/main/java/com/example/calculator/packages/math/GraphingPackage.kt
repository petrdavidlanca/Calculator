package com.example.calculator.packages.math

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageNumberField
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.ui.components.CalculatorIcons
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

object GraphingPackage : CalculatorPackage {
    override val id = "graphing"
    override val name = "Graphing Calculator"
    override val shortName = "Graph"
    override val description = "Plot y = f(x) functions interactively with zoom, pan, and trace."
    override val version = "1.0.0"
    override val category = PackageCategory.MATH
    override val icon: ImageVector = CalculatorIcons.ShowChart
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var f1 by remember { mutableStateOf("sin(x)") }
        var f2 by remember { mutableStateOf("0.2*x^2 - 1") }
        var traceXText by remember { mutableStateOf("1") }

        var centerX by remember { mutableDoubleStateOf(0.0) }
        var centerY by remember { mutableDoubleStateOf(0.0) }
        var halfSpanX by remember { mutableDoubleStateOf(6.0) }

        val curve1Color = MaterialTheme.colorScheme.primary
        val curve2Color = MaterialTheme.colorScheme.tertiary
        val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
        val gridColor = MaterialTheme.colorScheme.outlineVariant

        val compiled1 = remember(f1) { MathExpressionParser.compile(f1).getOrNull() }
        val compiled2 = remember(f2) { MathExpressionParser.compile(f2).getOrNull() }

        val traceX = traceXText.toDoubleOrNull()
        val traceY1 = remember(compiled1, traceX) {
            if (traceX != null) compiled1?.evaluate(mapOf("x" to traceX))?.getOrNull() else null
        }
        val traceY2 = remember(compiled2, traceX) {
            if (traceX != null) compiled2?.evaluate(mapOf("x" to traceX))?.getOrNull() else null
        }

        PackageScrollColumn {
            // Interactive Canvas
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val w = size.width.toDouble().coerceAtLeast(1.0)
                                val h = size.height.toDouble().coerceAtLeast(1.0)
                                val aspect = h / w
                                val unitsPerPxX = (2.0 * halfSpanX) / w
                                val unitsPerPxY = (2.0 * halfSpanX * aspect) / h
                                centerX -= pan.x * unitsPerPxX
                                centerY += pan.y * unitsPerPxY
                                if (zoom != 1f && zoom > 0.1f) {
                                    halfSpanX = (halfSpanX / zoom).coerceIn(0.5, 100.0)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val aspect = h / w
                    val minX = centerX - halfSpanX
                    val maxX = centerX + halfSpanX
                    val halfSpanY = halfSpanX * aspect
                    val minY = centerY - halfSpanY
                    val maxY = centerY + halfSpanY

                    fun toScreenX(x: Double): Float = ((x - minX) / (maxX - minX) * w).toFloat()
                    fun toScreenY(y: Double): Float = (h - (y - minY) / (maxY - minY) * h).toFloat()

                    val gridStep = when {
                        halfSpanX <= 2.0 -> 0.5
                        halfSpanX <= 8.0 -> 1.0
                        halfSpanX <= 20.0 -> 2.0
                        else -> 5.0
                    }

                    // Grid lines
                    var gx = floor(minX / gridStep) * gridStep
                    while (gx <= ceil(maxX / gridStep) * gridStep) {
                        val sx = toScreenX(gx)
                        drawLine(gridColor, Offset(sx, 0f), Offset(sx, h), strokeWidth = 1f)
                        gx += gridStep
                    }
                    var gy = floor(minY / gridStep) * gridStep
                    while (gy <= ceil(maxY / gridStep) * gridStep) {
                        val sy = toScreenY(gy)
                        drawLine(gridColor, Offset(0f, sy), Offset(w, sy), strokeWidth = 1f)
                        gy += gridStep
                    }

                    // Axes
                    if (minX <= 0.0 && maxX >= 0.0) {
                        val sx = toScreenX(0.0)
                        drawLine(axisColor, Offset(sx, 0f), Offset(sx, h), strokeWidth = 2.5f)
                    }
                    if (minY <= 0.0 && maxY >= 0.0) {
                        val sy = toScreenY(0.0)
                        drawLine(axisColor, Offset(0f, sy), Offset(w, sy), strokeWidth = 2.5f)
                    }

                    // Plot pre-compiled curves smoothly
                    fun plotCurve(compiled: MathExpressionParser.CompiledExpression?, color: Color) {
                        if (compiled == null) return
                        val samples = 240
                        val path = Path()
                        var penDown = false
                        var prevY: Double? = null
                        val vars = HashMap<String, Double>(1)
                        for (i in 0..samples) {
                            val x = minX + (maxX - minX) * (i.toDouble() / samples)
                            vars["x"] = x
                            val y = compiled.evaluate(vars).getOrNull()
                            if (y != null && !y.isNaN() && !y.isInfinite() && abs(y - centerY) < halfSpanY * 8.0) {
                                val sx = toScreenX(x)
                                val sy = toScreenY(y)
                                val lastY = prevY
                                val jump = lastY != null && abs(y - lastY) > halfSpanY * 3.0
                                if (!penDown || jump) {
                                    path.moveTo(sx, sy)
                                    penDown = true
                                } else {
                                    path.lineTo(sx, sy)
                                }
                                prevY = y
                            } else {
                                penDown = false
                                prevY = null
                            }
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 5f, cap = StrokeCap.Round)
                        )
                    }

                    plotCurve(compiled1, curve1Color)
                    plotCurve(compiled2, curve2Color)

                    // Trace dots
                    if (traceX != null && traceX in minX..maxX) {
                        traceY1?.let { y ->
                            if (y in minY..maxY) {
                                drawCircle(curve1Color, radius = 9f, center = Offset(toScreenX(traceX), toScreenY(y)))
                            }
                        }
                        traceY2?.let { y ->
                            if (y in minY..maxY) {
                                drawCircle(curve2Color, radius = 9f, center = Offset(toScreenX(traceX), toScreenY(y)))
                            }
                        }
                    }
                }
            }

            // Zoom / Reset controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { halfSpanX = (halfSpanX / 1.5).coerceAtLeast(0.5) },
                    modifier = Modifier.weight(1f)
                ) { Text("Zoom +") }
                FilledTonalButton(
                    onClick = { halfSpanX = (halfSpanX * 1.5).coerceAtMost(100.0) },
                    modifier = Modifier.weight(1f)
                ) { Text("Zoom −") }
                FilledTonalButton(
                    onClick = { centerX = 0.0; centerY = 0.0; halfSpanX = 6.0 },
                    modifier = Modifier.weight(1f)
                ) { Text("Reset") }
            }

            // Preset chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("sin(x)", "cos(x)", "x^2 - 2", "x^3 - 3x", "sqrt(abs(x))", "1/x").forEach { preset ->
                    FilterChip(
                        selected = f1 == preset,
                        onClick = { f1 = preset },
                        label = { Text(preset) }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = f1,
                    onValueChange = { f1 = it },
                    label = { Text("f₁(x)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = f2,
                    onValueChange = { f2 = it },
                    label = { Text("f₂(x) (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PackageNumberField(
                    value = traceXText,
                    onValueChange = { traceXText = it },
                    label = "Trace value x",
                    allowNegative = true
                )
            }

            if (traceX != null && traceY1 != null) {
                val y1Str = formatDouble(traceY1, 5)
                val breakdown = buildList {
                    add("x" to formatDouble(traceX, 4))
                    if (traceY2 != null) add("f₂($traceXText)" to formatDouble(traceY2, 5))
                    add("View X" to "[${formatDouble(centerX - halfSpanX, 1)}, ${formatDouble(centerX + halfSpanX, 1)}]")
                }
                PackageResultCard(
                    title = "f₁($traceXText)",
                    primaryValue = y1Str,
                    breakdown = breakdown,
                    applyButtonLabel = "Use f₁($traceXText) in calculator",
                    onApply = { onApplyResult(y1Str, "f($traceXText) for $f1") }
                )
            }
        }
    }
}
