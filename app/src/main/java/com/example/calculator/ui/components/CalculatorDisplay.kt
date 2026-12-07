package com.example.calculator.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calculator.R
import kotlinx.coroutines.awaitCancellation

private val EmphasizedDecelerateEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CalculatorDisplay(
    equation: String,
    cursorPosition: Int,
    previousExpression: String,
    previewResult: String,
    periodicFraction: String?,
    calculationSequence: Int,
    errorMessage: String?,
    isHistoryPaused: Boolean,
    onCursorChange: (Int) -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val density = LocalDensity.current
    val clampedCursor = cursorPosition.coerceIn(0, equation.length)
    val textFieldValue = TextFieldValue(
        text = equation,
        selection = TextRange(clampedCursor)
    )

    // Smooth promotion animation when '=' is pressed:
    // - Result glides up & scales up from the preview row into the main equation place.
    // - Equation glides up & scales down from the main equation place into the row above.
    val promotionProgress = remember { Animatable(1f) }
    LaunchedEffect(calculationSequence) {
        if (calculationSequence > 0) {
            promotionProgress.snapTo(0f)
            promotionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EmphasizedDecelerateEasing
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val p = promotionProgress.value
    val remaining = 1f - p
    val equationRisePx = with(density) { 46.dp.toPx() }
    val resultRisePx = with(density) { 42.dp.toPx() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Top bar: History icon only (no Settings menu; theme follows system)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenHistory) {
                    Icon(
                        imageVector = CalculatorIcons.History,
                        contentDescription = stringResource(
                            if (isHistoryPaused) R.string.cd_history_paused else R.string.cd_history
                        ),
                        tint = if (isHistoryPaused) {
                            MaterialTheme.colorScheme.outline
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            // Equation editor with blinking cursor + promotion animation + live preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (previousExpression.isNotEmpty()) {
                    Text(
                        text = previousExpression,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = 0.75f + 0.25f * remaining
                        ),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .graphicsLayer {
                                translationY = equationRisePx * remaining
                                val scale = 1f + 0.35f * remaining
                                scaleX = scale
                                scaleY = scale
                                transformOrigin = TransformOrigin(1f, 0.5f)
                            }
                    )
                }

                val equationTextStyle = when {
                    equation.length > 14 -> MaterialTheme.typography.displaySmall
                    equation.length > 9 -> MaterialTheme.typography.displayMedium
                    else -> MaterialTheme.typography.displayLarge
                }.copy(
                    color = if (errorMessage != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End
                )

                // Suppress Android soft keyboard while preserving blinking cursor & tap/drag positioning
                InterceptPlatformTextInput(
                    interceptor = { _, _ -> awaitCancellation() }
                ) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { updated ->
                            if (updated.text == equation) {
                                onCursorChange(updated.selection.start)
                            }
                        },
                        textStyle = equationTextStyle,
                        singleLine = true,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .graphicsLayer {
                                translationY = resultRisePx * remaining
                                val scale = 0.55f + 0.45f * p
                                scaleX = scale
                                scaleY = scale
                                alpha = 0.65f + 0.35f * p
                                transformOrigin = TransformOrigin(1f, 0.5f)
                            },
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                if (equation.isEmpty()) {
                                    Text(
                                        text = "0",
                                        style = equationTextStyle.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                        ),
                                        maxLines = 1
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                // Fixed-height live preview / error slot so equation never jumps vertically
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    when {
                        errorMessage != null -> Text(
                            text = localizedCalculatorError(errorMessage),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                        previewResult.isNotEmpty() -> Text(
                            text = if (periodicFraction != null) "$previewResult  ($periodicFraction)" else previewResult,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                        periodicFraction != null -> Text(
                            text = "= $periodicFraction",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.End,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun localizedCalculatorError(raw: String): String = when (raw) {
    "Cannot divide by 0" -> stringResource(R.string.err_divide_by_zero)
    "Invalid input", "Invalid factorial input" -> stringResource(R.string.err_invalid_input)
    "Undefined", "Undefined or overflow" -> stringResource(R.string.err_undefined)
    "Overflow" -> stringResource(R.string.err_overflow)
    else -> stringResource(R.string.err_generic)
}
