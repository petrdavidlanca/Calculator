package com.example.calculator.data

import android.content.Context
import com.example.calculator.domain.HistoryEntry
import com.example.calculator.packages.PackageInstallState
import com.example.calculator.packages.PackageRegistry

interface CalculatorStorage {
    fun loadHistory(): List<HistoryEntry>
    fun saveHistory(history: List<HistoryEntry>)
    fun loadHistoryPaused(): Boolean
    fun saveHistoryPaused(paused: Boolean)
    fun loadPackageStates(): Map<String, PackageInstallState>
    fun savePackageStates(states: Map<String, PackageInstallState>)
}

class SharedPrefsCalculatorStorage(context: Context) : CalculatorStorage {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadHistory(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence()
            .mapNotNull { line ->
                val parts = line.split(FIELD_DELIMITER)
                if (parts.size == 3) {
                    val id = parts[0].toLongOrNull() ?: return@mapNotNull null
                    HistoryEntry(id = id, expression = parts[1], result = parts[2])
                } else {
                    null
                }
            }
            .toList()
    }

    override fun saveHistory(history: List<HistoryEntry>) {
        val serialized = history.joinToString("\n") { entry ->
            "${entry.id}$FIELD_DELIMITER${entry.expression}$FIELD_DELIMITER${entry.result}"
        }
        prefs.edit().putString(KEY_HISTORY, serialized).apply()
    }

    override fun loadHistoryPaused(): Boolean =
        prefs.getBoolean(KEY_HISTORY_PAUSED, false)

    override fun saveHistoryPaused(paused: Boolean) {
        prefs.edit().putBoolean(KEY_HISTORY_PAUSED, paused).apply()
    }

    override fun loadPackageStates(): Map<String, PackageInstallState> {
        val defaults = PackageRegistry.defaultStates().toMutableMap()
        val raw = prefs.getString(KEY_PACKAGES, null).orEmpty()
        if (raw.isBlank()) return defaults
        raw.lineSequence().forEach { line ->
            val parts = line.split(FIELD_DELIMITER)
            if (parts.size == 3) {
                val id = parts[0]
                if (defaults.containsKey(id)) {
                    val installed = parts[1].toBooleanStrictOrNull() ?: false
                    val enabled = installed && (parts[2].toBooleanStrictOrNull() ?: false)
                    defaults[id] = PackageInstallState(
                        packageId = id,
                        isInstalled = installed,
                        isEnabled = enabled
                    )
                }
            }
        }
        return defaults
    }

    override fun savePackageStates(states: Map<String, PackageInstallState>) {
        val serialized = states.values.joinToString("\n") { state ->
            "${state.packageId}$FIELD_DELIMITER${state.isInstalled}$FIELD_DELIMITER${state.isEnabled}"
        }
        prefs.edit().putString(KEY_PACKAGES, serialized).apply()
    }

    companion object {
        private const val PREFS_NAME = "calculator_prefs"
        private const val KEY_HISTORY = "history"
        private const val KEY_HISTORY_PAUSED = "history_paused"
        private const val KEY_PACKAGES = "packages"
        private const val FIELD_DELIMITER = "\u001F"
    }
}
