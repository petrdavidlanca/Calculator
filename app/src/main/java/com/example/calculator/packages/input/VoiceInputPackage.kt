package com.example.calculator.packages.input

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.calculator.packages.common.MathExpressionParser
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.ui.components.CalculatorIcons
import java.util.Locale

object VoiceInputPackage : CalculatorPackage {
    override val id = "voice_input"
    override val name = "Voice Input"
    override val shortName = "Voice"
    override val description = "Speak calculations aloud and hear results spoken back."
    override val version = "1.0.0"
    override val category = PackageCategory.INPUT
    override val icon: ImageVector = CalculatorIcons.Mic
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val context = LocalContext.current
        var spokenText by remember { mutableStateOf("twenty five plus three times four") }
        var statusMsg by remember { mutableStateOf<String?>(null) }

        var ttsReady by remember { mutableStateOf(false) }
        val tts = remember(context) {
            var engine: TextToSpeech? = null
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    engine?.language = Locale.US
                    ttsReady = true
                }
            }
            engine
        }

        DisposableEffect(tts) {
            onDispose {
                tts.stop()
                tts.shutdown()
            }
        }

        val speechLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val top = matches?.firstOrNull()
                if (!top.isNullOrBlank()) {
                    spokenText = top
                    statusMsg = null
                }
            }
        }

        val parsedExpr = remember(spokenText) { InputEngines.parseSpokenMath(spokenText) }
        val evalResult = remember(parsedExpr) { MathExpressionParser.evaluate(parsedExpr, useDegrees = true) }

        PackageScrollColumn {
            Button(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a math expression")
                    }
                    runCatching { speechLauncher.launch(intent) }
                        .onFailure {
                            statusMsg = "System speech recognizer unavailable on this device. You can type or tap a phrase below."
                        }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = CalculatorIcons.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tap to speak expression")
            }

            statusMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "twenty five plus three times four",
                    "square root of 144",
                    "15 percent of 240",
                    "two to the power of eight"
                ).forEach { sample ->
                    FilterChip(
                        selected = spokenText == sample,
                        onClick = { spokenText = sample },
                        label = { Text(sample) }
                    )
                }
            }

            OutlinedTextField(
                value = spokenText,
                onValueChange = { spokenText = it },
                label = { Text("Spoken phrase") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            evalResult.fold(
                onSuccess = { value ->
                    val formatted = formatDouble(value, 6)
                    PackageResultCard(
                        title = "Evaluated result",
                        primaryValue = formatted,
                        breakdown = listOf("Parsed expression" to parsedExpr),
                        onApply = { onApplyResult(formatted, parsedExpr) }
                    )
                    FilledTonalButton(
                        onClick = {
                            if (ttsReady) {
                                tts.speak("The answer is $formatted", TextToSpeech.QUEUE_FLUSH, null, "calc_tts")
                            }
                        },
                        enabled = ttsReady,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Speak answer aloud")
                    }
                },
                onFailure = { err ->
                    PackageResultCard(
                        title = "Parsed: $parsedExpr",
                        primaryValue = err.message ?: "Could not evaluate",
                        applyButtonLabel = null
                    )
                }
            )
        }
    }
}
