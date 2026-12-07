package com.example.calculator.packages.developer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageNumberField
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.ui.components.CalculatorIcons
import kotlin.math.roundToInt

object ColorAspectRatioPackage : CalculatorPackage {
    override val id = "color_aspect_ratio"
    override val name = "Color & Aspect Ratio"
    override val shortName = "Color"
    override val description = "HEX/RGB/HSL conversion, WCAG contrast checker, and aspect ratio."
    override val version = "1.0.0"
    override val category = PackageCategory.DEVELOPER
    override val icon: ImageVector = CalculatorIcons.Palette
    override val isImplemented = true
    override val defaultInstalled = false

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        var tab by remember { mutableIntStateOf(0) } // 0 = Color, 1 = Aspect Ratio

        var red by remember { mutableIntStateOf(58) }
        var green by remember { mutableIntStateOf(91) }
        var blue by remember { mutableIntStateOf(169) }
        var hexInput by remember { mutableStateOf(DeveloperEngines.rgbToHex(58, 91, 169)) }

        var widthText by remember { mutableStateOf("1920") }
        var heightText by remember { mutableStateOf("1080") }
        var targetWidthText by remember { mutableStateOf("1280") }

        PackageScrollColumn {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Color & Contrast", "Aspect Ratio").forEachIndexed { idx, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        onClick = { tab = idx },
                        selected = tab == idx,
                        label = { Text(label) }
                    )
                }
            }

            if (tab == 0) {
                val previewColor = Color(red, green, blue)
                val hsl = DeveloperEngines.rgbToHsl(red, green, blue)
                val contrastWhite = DeveloperEngines.contrastRatio(Triple(red, green, blue), Triple(255, 255, 255))
                val contrastBlack = DeveloperEngines.contrastRatio(Triple(red, green, blue), Triple(0, 0, 0))
                val swatchTextColor = if (contrastWhite >= contrastBlack) Color.White else Color.Black

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(previewColor)
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        text = DeveloperEngines.rgbToHex(red, green, blue),
                        style = MaterialTheme.typography.headlineSmall,
                        color = swatchTextColor
                    )
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.uppercase()
                        DeveloperEngines.hexToRgb(raw)?.let { (r, g, b) ->
                            red = r; green = g; blue = b
                        }
                    },
                    label = { Text("HEX color (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ColorSlider("Red (R)", red) { v ->
                    red = v
                    hexInput = DeveloperEngines.rgbToHex(red, green, blue)
                }
                ColorSlider("Green (G)", green) { v ->
                    green = v
                    hexInput = DeveloperEngines.rgbToHex(red, green, blue)
                }
                ColorSlider("Blue (B)", blue) { v ->
                    blue = v
                    hexInput = DeveloperEngines.rgbToHex(red, green, blue)
                }

                val whiteBadge = if (contrastWhite >= 7.0) "AAA" else if (contrastWhite >= 4.5) "AA" else "Fail"
                val blackBadge = if (contrastBlack >= 7.0) "AAA" else if (contrastBlack >= 4.5) "AA" else "Fail"

                PackageResultCard(
                    title = "Color formats & WCAG contrast",
                    primaryValue = "rgb($red, $green, $blue)",
                    breakdown = listOf(
                        "HSL" to "hsl(${hsl.h.roundToInt()}°, ${hsl.s.roundToInt()}%, ${hsl.l.roundToInt()}%)",
                        "vs. White" to "${formatDouble(contrastWhite, 2)}:1 ($whiteBadge)",
                        "vs. Black" to "${formatDouble(contrastBlack, 2)}:1 ($blackBadge)"
                    ),
                    applyButtonLabel = "Use best contrast ratio in calculator",
                    onApply = {
                        val best = formatDouble(maxOf(contrastWhite, contrastBlack), 2)
                        onApplyResult(best, "Contrast of ${DeveloperEngines.rgbToHex(red, green, blue)}")
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "16:9" to ("1920" to "1080"),
                        "4:3" to ("1600" to "1200"),
                        "21:9" to ("2560" to "1080"),
                        "9:16" to ("1080" to "1920"),
                        "1:1" to ("1080" to "1080")
                    ).forEach { (label, dims) ->
                        FilterChip(
                            selected = widthText == dims.first && heightText == dims.second,
                            onClick = { widthText = dims.first; heightText = dims.second },
                            label = { Text(label) }
                        )
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PackageNumberField(widthText, { widthText = it }, "Width (px)", Modifier.weight(1f))
                    PackageNumberField(heightText, { heightText = it }, "Height (px)", Modifier.weight(1f))
                }
                PackageNumberField(
                    value = targetWidthText,
                    onValueChange = { targetWidthText = it },
                    label = "Target scaled width (px)"
                )

                val res = DeveloperEngines.aspectRatio(
                    width = widthText.toLongOrNull() ?: 0L,
                    height = heightText.toLongOrNull() ?: 0L,
                    targetWidth = targetWidthText.toDoubleOrNull()
                ).getOrNull()

                if (res != null) {
                    val scaledHStr = formatDouble(res.scaledOther, 2)
                    PackageResultCard(
                        title = "Aspect ratio",
                        primaryValue = "${res.ratioW} : ${res.ratioH}",
                        breakdown = listOf(
                            "Decimal ratio" to formatDouble(res.ratioW.toDouble() / res.ratioH.toDouble(), 4),
                            "Scaled height for ${targetWidthText}px" to "$scaledHStr px"
                        ),
                        applyButtonLabel = "Use scaled height in calculator",
                        onApply = { onApplyResult(scaledHStr, "${res.ratioW}:${res.ratioH} height for $targetWidthText") }
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$value", style = MaterialTheme.typography.labelLarge)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = 0f..255f
        )
    }
}
