package com.example.ui.components

import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.LaserRed
import com.example.ui.theme.MutedCocoaText
import com.example.ui.theme.PastelLilacStroke
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkStroke
import com.example.ui.theme.SoftCreamBorder
import com.example.ui.theme.SoftCreamContainer
import com.example.ui.theme.WarmBrownInk
import com.example.ui.theme.WarmCardWhite
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun BarcodeScannerViewport(
    hasCameraPermission: Boolean,
    flashEnabled: Boolean,
    soundEnabled: Boolean,
    lastScannedBarcode: String,
    onRequestPermission: () -> Unit,
    onBarcodeScanned: (String) -> Unit,
    onQuickDemoScan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var lastDetectedCode by remember { mutableStateOf("") }
    var lastDetectedTime by remember { mutableLongStateOf(0L) }

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }

    LaunchedEffect(flashEnabled, hasCameraPermission) {
        if (hasCameraPermission) {
            runCatching { cameraController.enableTorch(flashEnabled) }
        }
    }

    if (hasCameraPermission) {
        DisposableEffect(lifecycleOwner, cameraController) {
            val options = BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .build()
            val scanner = BarcodeScanning.getClient(options)
            val mainExecutor = ContextCompat.getMainExecutor(context)
            val analysisExecutor = java.util.concurrent.Executors.newSingleThreadExecutor()

            cameraController.setImageAnalysisAnalyzer(
                analysisExecutor,
                MlKitAnalyzer(
                    listOf(scanner),
                    CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                    analysisExecutor,
                ) { result: MlKitAnalyzer.Result? ->
                    val barcodes = result?.getValue(scanner) ?: return@MlKitAnalyzer
                    val first = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                    val code = first?.rawValue?.trim().orEmpty()
                    if (code.isNotEmpty()) {
                        val now = System.currentTimeMillis()
                        val sameCodeCooldown = (now - lastDetectedTime) > 2200L
                        val differentCodeCooldown = code != lastDetectedCode && (now - lastDetectedTime) > 1200L
                        if (sameCodeCooldown || differentCodeCooldown) {
                            lastDetectedCode = code
                            lastDetectedTime = now
                            mainExecutor.execute { onBarcodeScanned(code) }
                        }
                    }
                },
            )
            mainExecutor.execute {
                runCatching { cameraController.bindToLifecycle(lifecycleOwner) }
            }

            onDispose {
                cameraController.clearImageAnalysisAnalyzer()
                runCatching { cameraController.unbind() }
                analysisExecutor.shutdown()
                scanner.close()
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "laser_scan")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "laser_y",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SoftCreamContainer,
        border = BorderStroke(2.dp, SoftCreamBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp)),
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            controller = cameraController
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                // Permission not yet granted fallback
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SoftCreamContainer)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = WarmBrownInk,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Allow Camera to scan live GTIN barcodes",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmBrownInk,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PastelPeach,
                            contentColor = WarmBrownInk,
                        ),
                        border = BorderStroke(1.5.dp, WarmBrownInk),
                        modifier = Modifier.testTag("grant_camera_button"),
                    ) {
                        Text("Enable Camera", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Cute Viewfinder Brackets + Animated Laser Scan Line
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val outerPad = 14.dp.toPx()
                val bracketLen = 24.dp.toPx()
                val strokeW = 3.5.dp.toPx()

                // Outer lilac corner brackets
                val corners = listOf(
                    // top-left
                    Pair(Offset(outerPad, outerPad + bracketLen), Offset(outerPad, outerPad)),
                    Pair(Offset(outerPad, outerPad), Offset(outerPad + bracketLen, outerPad)),
                    // top-right
                    Pair(Offset(w - outerPad - bracketLen, outerPad), Offset(w - outerPad, outerPad)),
                    Pair(Offset(w - outerPad, outerPad), Offset(w - outerPad, outerPad + bracketLen)),
                    // bottom-left
                    Pair(Offset(outerPad, h - outerPad - bracketLen), Offset(outerPad, h - outerPad)),
                    Pair(Offset(outerPad, h - outerPad), Offset(outerPad + bracketLen, h - outerPad)),
                    // bottom-right
                    Pair(Offset(w - outerPad - bracketLen, h - outerPad), Offset(w - outerPad, h - outerPad)),
                    Pair(Offset(w - outerPad, h - outerPad - bracketLen), Offset(w - outerPad, h - outerPad)),
                )
                corners.forEach { (start, end) ->
                    drawLine(PastelLilacStroke, start, end, strokeW, cap = StrokeCap.Round)
                }

                // Inner pink target reticle
                val innerLeft = w * 0.25f
                val innerRight = w * 0.75f
                val innerTop = h * 0.16f
                val innerBottom = h * 0.72f
                drawRoundRect(
                    color = PastelPinkStroke.copy(alpha = 0.85f),
                    topLeft = Offset(innerLeft, innerTop),
                    size = Size(innerRight - innerLeft, innerBottom - innerTop),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(2.2.dp.toPx()),
                )

                // Laser line when active
                if (hasCameraPermission) {
                    val y = h * laserProgress
                    drawLine(
                        color = LaserRed.copy(alpha = 0.85f),
                        start = Offset(innerLeft + 8.dp.toPx(), y),
                        end = Offset(innerRight - 8.dp.toPx(), y),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Quick Demo Scan chip at top right (helpful in emulator / quick test)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarmCardWhite.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, SoftCreamBorder),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clickable(onClick = onQuickDemoScan)
                    .testTag("demo_scan_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "Simulate sample barcode scan",
                        tint = WarmBrownInk,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Sample Scan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmBrownInk,
                    )
                }
            }

            // Current detected barcode pill (subtle top-left)
            if (lastScannedBarcode.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmCardWhite.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, SoftCreamBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = lastScannedBarcode,
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmBrownInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            // Cute Headphone Cat + "Meow! ♪" speech bubble at bottom center
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
            ) {
                KawaiiHeadphoneCat(modifier = Modifier.size(54.dp))
                Spacer(Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarmCardWhite.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, WarmBrownInk),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (soundEnabled) "Meow! ♪" else "Quiet Mode 🐾",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmBrownInk,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (soundEnabled) "Cat sound enabled: Meow on Scan!" else "Cat sound muted below",
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            color = MutedCocoaText,
                        )
                    }
                }
            }
        }
    }
}
