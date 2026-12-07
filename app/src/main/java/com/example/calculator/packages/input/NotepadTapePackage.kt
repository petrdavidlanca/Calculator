package com.example.calculator.packages.input

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.packages.common.PackageSectionCard
import com.example.calculator.ui.components.CalculatorIcons

object NotepadTapePackage : CalculatorPackage {
    override val id = "notepad_tape"
    override val name = "Notepad / Tape Calculator"
    override val shortName = "Notepad"
    override val description = "Multi-line labeled calculations with variables and live totals."
    override val version = "1.0.0"
    override val category = PackageCategory.INPUT
    override val icon: ImageVector = CalculatorIcons.Note
    override val isImplemented = true
    override val defaultInstalled = false

    private const val PREFS = "calculator_notepad"
    private const val KEY_TEXT = "notes_text"
    private val SAMPLE_NOTES = """
        # Monthly Budget
        Rent = 1200
        Groceries = 420
        Utilities = 135
        Total = Rent + Groceries + Utilities
    """.trimIndent()

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val context = LocalContext.current
        val prefs = remember(context) {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
        var notes by remember {
            mutableStateOf(prefs.getString(KEY_TEXT, SAMPLE_NOTES) ?: SAMPLE_NOTES)
        }

        fun updateNotes(newText: String) {
            notes = newText
            prefs.edit().putString(KEY_TEXT, newText).apply()
        }

        val evaluation = remember(notes) { InputEngines.evaluateNotepad(notes) }

        PackageScrollColumn {
            Text(
                text = "Write one expression per line. Define variables like Rent = 1200 and reuse them below.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = notes,
                onValueChange = ::updateNotes,
                label = { Text("Calculation notes") },
                minLines = 6,
                maxLines = 12,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { updateNotes(SAMPLE_NOTES) },
                    modifier = Modifier.weight(1f)
                ) { Text("Load sample") }
                FilledTonalButton(
                    onClick = { updateNotes("") },
                    modifier = Modifier.weight(1f)
                ) { Text("Clear") }
            }

            if (evaluation.lines.isNotEmpty()) {
                PackageSectionCard(title = "Live Tape Results") {
                    evaluation.lines.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = line.variableName ?: line.source,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = line.value?.let { formatDouble(it, 4) } ?: (line.error ?: "Error"),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (line.error != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }

                val lastValue = evaluation.lastValue
                if (lastValue != null) {
                    val lastStr = formatDouble(lastValue, 4)
                    PackageResultCard(
                        title = "Last line result",
                        primaryValue = lastStr,
                        breakdown = listOf(
                            "Sum of all evaluated lines" to formatDouble(evaluation.sumOfUnassignedOrAll, 4)
                        ),
                        applyButtonLabel = "Use last result in calculator",
                        onApply = { onApplyResult(lastStr, "Notepad result") }
                    )
                }
            }
        }
    }
}
