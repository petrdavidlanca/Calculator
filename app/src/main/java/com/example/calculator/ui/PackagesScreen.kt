package com.example.calculator.ui

import android.content.res.Configuration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calculator.R
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.PackageInstallState
import com.example.calculator.packages.PackageRegistry
import com.example.calculator.packages.localizedDescription
import com.example.calculator.packages.localizedLabel
import com.example.calculator.packages.localizedName
import com.example.calculator.ui.theme.CalculatorTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackagesScreen(
    packageStates: Map<String, PackageInstallState>,
    onInstall: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onSetEnabled: (String, Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<PackageCategory?>(null) }

    val filteredPackages = remember(selectedCategory) {
        if (selectedCategory == null) {
            PackageRegistry.allPackages
        } else {
            PackageRegistry.allPackages.filter { it.category == selectedCategory }
        }
    }

    val installedPackages = filteredPackages.filter { packageStates[it.id]?.isInstalled == true }
    val availablePackages = filteredPackages.filter { packageStates[it.id]?.isInstalled != true }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.packages_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_calculator)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "subtitle") {
                Text(
                    text = stringResource(R.string.packages_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "category_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(stringResource(R.string.packages_filter_all)) }
                    )
                    PackageCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(category.localizedLabel()) }
                        )
                    }
                }
            }

            if (installedPackages.isNotEmpty()) {
                item(key = "header_installed") {
                    Text(
                        text = stringResource(R.string.packages_installed_header, installedPackages.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(installedPackages, key = { it.id }) { pkg ->
                    val state = packageStates[pkg.id] ?: PackageInstallState(pkg.id, true, true)
                    PackageCard(
                        pkg = pkg,
                        installState = state,
                        onInstall = { onInstall(pkg.id) },
                        onUninstall = { onUninstall(pkg.id) },
                        onSetEnabled = { enabled -> onSetEnabled(pkg.id, enabled) }
                    )
                }
            }

            if (availablePackages.isNotEmpty()) {
                item(key = "header_available") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.packages_available_header, availablePackages.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(availablePackages, key = { it.id }) { pkg ->
                    val state = packageStates[pkg.id] ?: PackageInstallState(pkg.id, false, false)
                    PackageCard(
                        pkg = pkg,
                        installState = state,
                        onInstall = { onInstall(pkg.id) },
                        onUninstall = { onUninstall(pkg.id) },
                        onSetEnabled = { enabled -> onSetEnabled(pkg.id, enabled) }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PackageCard(
    pkg: CalculatorPackage,
    installState: PackageInstallState,
    onInstall: () -> Unit,
    onUninstall: () -> Unit,
    onSetEnabled: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (installState.isEnabled) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = pkg.icon,
                        contentDescription = null,
                        tint = if (installState.isEnabled) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pkg.localizedName(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val categoryLabel = pkg.category.localizedLabel()
                    val statusTag = if (pkg.isImplemented) {
                        "$categoryLabel • v${pkg.version}"
                    } else {
                        "$categoryLabel • ${stringResource(R.string.packages_preview_module)}"
                    }
                    Text(
                        text = statusTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (installState.isInstalled) {
                    Switch(
                        checked = installState.isEnabled,
                        onCheckedChange = onSetEnabled
                    )
                }
            }

            Text(
                text = pkg.localizedDescription(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (installState.isInstalled) {
                    OutlinedButton(
                        onClick = onUninstall,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(stringResource(R.string.packages_uninstall))
                    }
                } else {
                    Button(onClick = onInstall) {
                        Text(stringResource(R.string.packages_install))
                    }
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showSystemUi = true)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
@Composable
private fun PackagesScreenPreview() {
    CalculatorTheme(dynamicColor = false) {
        PackagesScreen(
            packageStates = PackageRegistry.defaultStates(),
            onInstall = {},
            onUninstall = {},
            onSetEnabled = { _, _ -> },
            onNavigateBack = {}
        )
    }
}
