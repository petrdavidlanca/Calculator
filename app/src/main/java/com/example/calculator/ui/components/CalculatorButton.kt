package com.example.calculator.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.LocalButtonFont

enum class CalculatorButtonRole {
    Number,
    Operator,
    ActiveOperator,
    Clear,
    Equals,
    Scientific
}

@Composable
fun CalculatorButton(
    symbol: String,
    role: CalculatorButtonRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = symbol
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor: Color
    val contentColor: Color

    when (role) {
        CalculatorButtonRole.Number -> {
            containerColor = colorScheme.surfaceContainer
            contentColor = colorScheme.onSurface
        }
        CalculatorButtonRole.Operator -> {
            containerColor = colorScheme.secondaryContainer
            contentColor = colorScheme.onSecondaryContainer
        }
        CalculatorButtonRole.ActiveOperator -> {
            containerColor = colorScheme.primaryContainer
            contentColor = colorScheme.onPrimaryContainer
        }
        CalculatorButtonRole.Clear -> {
            containerColor = colorScheme.tertiaryContainer
            contentColor = colorScheme.onTertiaryContainer
        }
        CalculatorButtonRole.Equals -> {
            containerColor = colorScheme.primary
            contentColor = colorScheme.onPrimary
        }
        CalculatorButtonRole.Scientific -> {
            containerColor = colorScheme.surfaceContainerHighest
            contentColor = colorScheme.onSurfaceVariant
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    // Material 3 expressive shape morphing on press (pill/circle -> squircle)
    val cornerPercent by animateIntAsState(
        targetValue = if (isPressed) 26 else 50,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "buttonCornerMorph"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .fillMaxSize()
            .semantics { this.contentDescription = contentDescription },
        shape = RoundedCornerShape(percent = cornerPercent),
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interactionSource
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val minSide = minOf(maxWidth.value, maxHeight.value)
            val scaleFactor = when {
                symbol.length >= 3 -> 0.40f
                symbol.length == 2 -> 0.46f
                else -> 0.62f
            }
            val dynamicSp = (minSide * scaleFactor).coerceIn(18f, 48f)

            val btnFont = LocalButtonFont.current
            Text(
                text = symbol,
                fontFamily = btnFont.fontFamily,
                fontSize = dynamicSp.sp,
                lineHeight = (dynamicSp * 1.05f).sp,
                fontWeight = btnFont.fontWeight,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ScientificButton(
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = symbol,
    isActive: Boolean = false
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (isActive) {
        colorScheme.primaryContainer
    } else {
        colorScheme.surfaceContainerHighest
    }
    val contentColor = if (isActive) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onSurfaceVariant
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val cornerPercent by animateIntAsState(
        targetValue = if (isPressed) 24 else 50,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "sciButtonCornerMorph"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .fillMaxSize()
            .semantics { this.contentDescription = contentDescription },
        shape = RoundedCornerShape(percent = cornerPercent),
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interactionSource
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val minSide = minOf(maxWidth.value, maxHeight.value)
            val scaleFactor = if (symbol.length >= 3) 0.48f else 0.58f
            val dynamicSp = (minSide * scaleFactor).coerceIn(14f, 26f)

            val btnFont = LocalButtonFont.current
            Text(
                text = symbol,
                fontFamily = btnFont.fontFamily,
                fontSize = dynamicSp.sp,
                lineHeight = (dynamicSp * 1.05f).sp,
                fontWeight = btnFont.fontWeight,
                maxLines = 1
            )
        }
    }
}
