package com.example.calculator.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calculator.domain.CalculatorAction
import com.example.calculator.domain.CalculatorState
import com.example.calculator.domain.HistoryEntry
import com.example.calculator.packages.PackageRegistry
import com.example.calculator.ui.components.CalculatorDisplay
import com.example.calculator.ui.components.CalculatorKeypadArea
import com.example.calculator.ui.components.HistoryBottomSheet
import com.example.calculator.ui.theme.CalculatorTheme

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onOpenPackages: () -> Unit = {},
    onOpenPackage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    CalculatorScreen(
        state = state,
        onAction = viewModel::onAction,
        onOpenPackages = onOpenPackages,
        onOpenPackage = onOpenPackage,
        modifier = modifier
    )
}

@Composable
fun CalculatorScreen(
    state: CalculatorState,
    onAction: (CalculatorAction) -> Unit,
    onOpenPackages: () -> Unit = {},
    onOpenPackage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }

    val enabledPackages = remember(state.packages) {
        PackageRegistry.allPackages.filter { pkg ->
            val pkgState = state.packages[pkg.id]
            pkgState?.isInstalled == true && pkgState.isEnabled
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Fixed 34% height so opening scientific mode never shrinks the equation display
            CalculatorDisplay(
                equation = state.equation,
                cursorPosition = state.cursorPosition,
                previousExpression = state.previousExpression,
                previewResult = state.previewResult,
                periodicFraction = state.periodicFraction,
                calculationSequence = state.calculationSequence,
                errorMessage = state.errorMessage,
                isHistoryPaused = state.isHistoryPaused,
                onCursorChange = { pos -> onAction(CalculatorAction.SetCursor(pos)) },
                onOpenHistory = { showHistorySheet = true },
                modifier = Modifier.weight(0.34f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Fixed 66% height: buttons smoothly squish when scientific rows expand
            CalculatorKeypadArea(
                isScientificMode = state.isScientificMode,
                isDegreeMode = state.isDegreeMode,
                enabledPackages = enabledPackages,
                onAction = onAction,
                onOpenPackage = onOpenPackage,
                onOpenPackages = onOpenPackages,
                modifier = Modifier.weight(0.66f)
            )
        }
    }

    if (showHistorySheet) {
        HistoryBottomSheet(
            history = state.history,
            isHistoryPaused = state.isHistoryPaused,
            onToggleHistoryPaused = { onAction(CalculatorAction.ToggleHistoryPaused) },
            onSelectEntry = { entry -> onAction(CalculatorAction.SelectHistoryEntry(entry)) },
            onClearHistory = { onAction(CalculatorAction.ClearHistory) },
            onDismiss = { showHistorySheet = false }
        )
    }
}

@Preview(name = "Light Mode", showSystemUi = true)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
private fun CalculatorScreenPreview() {
    CalculatorTheme(dynamicColor = false) {
        CalculatorScreen(
            state = CalculatorState(
                equation = "128×4",
                cursorPosition = 5,
                previewResult = "512",
                isScientificMode = false,
                history = listOf(
                    HistoryEntry(1L, "128×4", "512")
                )
            ),
            onAction = {}
        )
    }
}
