package com.example.calculator.packages.input

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.calculator.packages.CalculatorPackage
import com.example.calculator.packages.PackageCategory
import com.example.calculator.packages.common.MathExpressionParser
import com.example.calculator.packages.common.MathExpressionParser.formatDouble
import com.example.calculator.packages.common.PackageResultCard
import com.example.calculator.packages.common.PackageScrollColumn
import com.example.calculator.ui.components.CalculatorIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object PhotoScanPackage : CalculatorPackage {
    override val id = "photo_scan"
    override val name = "Photo Scan"
    override val shortName = "Scan"
    override val description = "Scan printed math equations with your camera or gallery."
    override val version = "1.0.0"
    override val category = PackageCategory.INPUT
    override val icon: ImageVector = CalculatorIcons.Camera
    override val isImplemented = true
    override val defaultInstalled = false

    @Composable
    override fun Content(
        initialValue: String,
        onApplyResult: (result: String, expression: String?) -> Unit,
        onDismiss: () -> Unit
    ) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
        var detectedExpression by remember { mutableStateOf("") }
        var isScanning by remember { mutableStateOf(false) }
        var scanHint by remember { mutableStateOf("Take a close-up photo of a clear printed expression, or pick an image from your gallery.") }

        fun runOcr(bitmap: Bitmap) {
            capturedBitmap = bitmap
            isScanning = true
            scanHint = "Scanning image…"
            scope.launch {
                val detected = withContext(Dispatchers.Default) {
                    InputEngines.recognizeExpressionFromBitmap(bitmap)
                }
                isScanning = false
                if (detected.isNotBlank()) {
                    detectedExpression = detected
                    scanHint = "Detected expression below — verify or edit if needed."
                } else {
                    scanHint = "No clear equation detected. Try higher contrast lighting or edit the expression below."
                }
            }
        }

        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) runOcr(bitmap)
        }

        val galleryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                isScanning = true
                scanHint = "Loading image…"
                scope.launch {
                    val decoded = withContext(Dispatchers.IO) {
                        decodeSampledBitmap(context, uri, maxDimension = 1024)
                    }
                    if (decoded != null) {
                        runOcr(decoded)
                    } else {
                        isScanning = false
                        scanHint = "Could not load selected image."
                    }
                }
            }
        }

        val evalResult = remember(detectedExpression) {
            if (detectedExpression.isBlank()) null
            else MathExpressionParser.evaluate(detectedExpression)
        }

        PackageScrollColumn {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        runCatching { cameraLauncher.launch(null) }
                            .onFailure { scanHint = "Camera unavailable on this device." }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = CalculatorIcons.Camera,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera")
                }
                FilledTonalButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Gallery")
                }
            }

            // Image preview area
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val bmp = capturedBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Captured equation image",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    } else {
                        Icon(
                            imageVector = CalculatorIcons.Camera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    if (isScanning) {
                        CircularProgressIndicator()
                    }
                }
            }

            Text(
                text = scanHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = detectedExpression,
                onValueChange = { detectedExpression = it },
                label = { Text("Detected / editable expression") },
                placeholder = { Text("e.g. (12 + 8) * 4") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            evalResult?.fold(
                onSuccess = { value ->
                    val formatted = formatDouble(value, 6)
                    PackageResultCard(
                        title = "Calculated result",
                        primaryValue = formatted,
                        breakdown = listOf("Expression" to detectedExpression),
                        onApply = { onApplyResult(formatted, detectedExpression) }
                    )
                },
                onFailure = { err ->
                    PackageResultCard(
                        title = "Expression",
                        primaryValue = err.message ?: "Edit expression to evaluate",
                        applyButtonLabel = null
                    )
                }
            )
        }
    }

    private fun decodeSampledBitmap(
        context: android.content.Context,
        uri: android.net.Uri,
        maxDimension: Int
    ): Bitmap? = runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxSide > 0 && maxSide / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }.getOrNull()
}
