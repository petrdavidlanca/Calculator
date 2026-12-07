package com.example.calculator

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.calculator.data.SharedPrefsCalculatorStorage
import com.example.calculator.domain.CalculatorAction
import com.example.calculator.packages.PackageRegistry
import com.example.calculator.ui.CalculatorScreen
import com.example.calculator.ui.CalculatorViewModel
import com.example.calculator.ui.PackageHostScreen
import com.example.calculator.ui.PackagesScreen
import com.example.calculator.ui.theme.CalculatorTheme

private const val ROUTE_CALCULATOR = "calculator"
private const val ROUTE_PACKAGES = "packages"
private const val ROUTE_PACKAGE_PREFIX = "package:"

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels {
        CalculatorViewModel.factory(SharedPrefsCalculatorStorage(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.state.collectAsState()
            var currentRoute by rememberSaveable { mutableStateOf(ROUTE_CALCULATOR) }
            val darkTheme = isSystemInDarkTheme()

            DisposableEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }

            BackHandler(enabled = currentRoute != ROUTE_CALCULATOR) {
                currentRoute = ROUTE_CALCULATOR
            }

            CalculatorTheme(darkTheme = darkTheme) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        if (targetState != ROUTE_CALCULATOR) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 4 } + fadeOut())
                        }
                    },
                    label = "screenTransition"
                ) { route ->
                    when {
                        route == ROUTE_PACKAGES -> PackagesScreen(
                            packageStates = state.packages,
                            onInstall = { id -> viewModel.onAction(CalculatorAction.InstallPackage(id)) },
                            onUninstall = { id -> viewModel.onAction(CalculatorAction.UninstallPackage(id)) },
                            onSetEnabled = { id, enabled ->
                                viewModel.onAction(CalculatorAction.SetPackageEnabled(id, enabled))
                            },
                            onNavigateBack = { currentRoute = ROUTE_CALCULATOR }
                        )
                        route.startsWith(ROUTE_PACKAGE_PREFIX) -> {
                            val packageId = route.removePrefix(ROUTE_PACKAGE_PREFIX)
                            val pkg = PackageRegistry.findById(packageId)
                            if (pkg != null) {
                                PackageHostScreen(
                                    pkg = pkg,
                                    initialValue = state.numericSeedForPackages,
                                    onApplyResult = { result, expression ->
                                        viewModel.onAction(
                                            CalculatorAction.ApplyExternalResult(result, expression)
                                        )
                                        currentRoute = ROUTE_CALCULATOR
                                    },
                                    onNavigateBack = { currentRoute = ROUTE_CALCULATOR }
                                )
                            } else {
                                CalculatorScreen(
                                    state = state,
                                    onAction = viewModel::onAction,
                                    onOpenPackages = { currentRoute = ROUTE_PACKAGES },
                                    onOpenPackage = { id -> currentRoute = "$ROUTE_PACKAGE_PREFIX$id" }
                                )
                            }
                        }
                        else -> CalculatorScreen(
                            state = state,
                            onAction = viewModel::onAction,
                            onOpenPackages = { currentRoute = ROUTE_PACKAGES },
                            onOpenPackage = { id -> currentRoute = "$ROUTE_PACKAGE_PREFIX$id" }
                        )
                    }
                }
            }
        }
    }
}
