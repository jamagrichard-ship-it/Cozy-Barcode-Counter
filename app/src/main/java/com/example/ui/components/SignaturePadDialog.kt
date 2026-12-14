package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.MutedCocoaText
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelPink
import com.example.ui.theme.SoftCreamBorder
import com.example.ui.theme.SoftCreamContainer
import com.example.ui.theme.WarmBrownInk
import com.example.ui.theme.WarmCardWhite

@Composable
fun SignaturePreviewBox(
    strokes: List<List<Offset>>,
    signatureName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = WarmCardWhite,
            border = BorderStroke(1.4.dp, SoftCreamBorder),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable(onClick = onClick)
                .testTag("signature_box"),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (strokes.isNotEmpty()) {
                    SignatureStrokesCanvas(
                        strokes = strokes,
                        strokeWidthDp = 2.2f,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = if (signatureName.isNotBlank()) "($signatureName) — Tap to sign" else "Tap to draw signature",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MutedCocoaText,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit handwritten signature",
                    tint = MutedCocoaText,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.CenterEnd),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        KawaiiCatPawPenIcon(
            modifier = Modifier
                .size(28.dp)
                .clickable(onClick = onClick),
        )
    }
}

@Composable
fun SignatureStrokesCanvas(
    strokes: List<List<Offset>>,
    strokeWidthDp: Float = 2.6f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokePx = strokeWidthDp.dp.toPx()
        strokes.forEach { pts ->
            if (pts.size == 1) {
                drawCircle(
                    color = WarmBrownInk,
                    radius = strokePx * 0.6f,
                    center = Offset(pts[0].x * size.width, pts[0].y * size.height),
                )
            } else if (pts.size > 1) {
                val path = Path().apply {
                    moveTo(pts[0].x * size.width, pts[0].y * size.height)
                    for (i in 1 until pts.size) {
                        lineTo(pts[i].x * size.width, pts[i].y * size.height)
                    }
                }
                drawPath(
                    path = path,
                    color = WarmBrownInk,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

@Composable
fun SignaturePadDialog(
    initialStrokes: List<List<Offset>>,
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (List<List<Offset>>, String) -> Unit,
) {
    val strokes = remember {
        mutableStateListOf<List<Offset>>().apply { addAll(initialStrokes) }
    }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var nameInput by remember { mutableStateOf(initialName) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = WarmCardWhite,
            border = BorderStroke(2.dp, WarmBrownInk),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KawaiiCatPawPenIcon(modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            text = "Handwritten Signature",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Draw inside the cozy pad below",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SoftCreamContainer)
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                val norm = Offset(
                                    (pos.x / w).coerceIn(0f, 1f),
                                    (pos.y / h).coerceIn(0f, 1f),
                                )
                                strokes.add(listOf(norm))
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    currentStroke = listOf(
                                        Offset(
                                            (start.x / w).coerceIn(0f, 1f),
                                            (start.y / h).coerceIn(0f, 1f),
                                        )
                                    )
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    val norm = Offset(
                                        (change.position.x / w).coerceIn(0f, 1f),
                                        (change.position.y / h).coerceIn(0f, 1f),
                                    )
                                    currentStroke = currentStroke + norm
                                },
                                onDragEnd = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes.add(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    currentStroke = emptyList()
                                },
                            )
                        },
                ) {
                    val combined = if (currentStroke.isNotEmpty()) strokes + listOf(currentStroke) else strokes
                    SignatureStrokesCanvas(
                        strokes = combined,
                        strokeWidthDp = 3.2f,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (combined.isEmpty()) {
                        Text(
                            text = "Sign here...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedCocoaText,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(80) },
                    label = { Text("Printed Signer Label") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmBrownInk,
                        unfocusedBorderColor = SoftCreamBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, SoftCreamBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Undo")
                    }
                    OutlinedButton(
                        onClick = { strokes.clear() },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, SoftCreamBorder),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, WarmBrownInk),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancel", color = WarmBrownInk)
                    }
                    Button(
                        onClick = { onSave(strokes.toList(), nameInput.trim()) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PastelMint,
                            contentColor = WarmBrownInk,
                        ),
                        border = BorderStroke(1.5.dp, WarmBrownInk),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_signature_button"),
                    ) {
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
