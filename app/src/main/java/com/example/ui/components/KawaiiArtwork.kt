package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CatBlushPink
import com.example.ui.theme.CatEarInner
import com.example.ui.theme.CatFurWhite
import com.example.ui.theme.CatPatchBrown
import com.example.ui.theme.CoffeeBeanBrown
import com.example.ui.theme.CreamPaperBg
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GraphGridLine
import com.example.ui.theme.MutedCocoaText
import com.example.ui.theme.PastelButter
import com.example.ui.theme.PastelLilac
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintAccent
import com.example.ui.theme.PastelMintDeep
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPeachLight
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDeep
import com.example.ui.theme.RainbowLilac
import com.example.ui.theme.RainbowMint
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowYellow
import com.example.ui.theme.SoftCreamBorder
import com.example.ui.theme.WarmBrownInk
import com.example.ui.theme.WarmCardWhite

fun Modifier.graphPaperBackground(gridStep: Dp = 22.dp): Modifier = this
    .background(CreamPaperBg)
    .drawBehind {
        val stepPx = gridStep.toPx()
        val stroke = 1.dp.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(
                color = GraphGridLine,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = stroke,
            )
            x += stepPx
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(
                color = GraphGridLine,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = stroke,
            )
            y += stepPx
        }
    }

@Composable
fun CozyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WarmCardWhite,
    borderColor: Color = SoftCreamBorder,
    cornerRadius: Dp = 22.dp,
    borderWidth: Dp = 1.8.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content,
        )
    }
}

@Composable
fun CozyHeaderBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Main puffed banner card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PastelPeachLight,
            border = BorderStroke(2.dp, SoftCreamBorder),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Left doodles: star & coffee bean
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    KawaiiStar(modifier = Modifier.size(18.dp))
                    KawaiiCoffeeBean(modifier = Modifier.size(14.dp))
                }

                // Bubbly 3D-style Title
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Cozy Stock Counter",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = WarmBrownInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.offset(x = 1.5.dp, y = 2.dp),
                    )
                    Text(
                        text = "Cozy Stock Counter",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = PastelPeach,
                        textAlign = TextAlign.Center,
                    )
                }

                // Right doodles: heart & mini barcode
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    KawaiiHeart(modifier = Modifier.size(16.dp))
                    KawaiiMiniBarcode(modifier = Modifier.size(width = 24.dp, height = 14.dp))
                }
            }
        }

        // Peeking patch cat on top edge
        KawaiiPeekingCat(
            modifier = Modifier
                .size(width = 68.dp, height = 38.dp)
                .align(Alignment.TopCenter),
        )
    }
}

@Composable
fun CameraPermissionBadge(
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (granted) WarmCardWhite else PastelPeach,
        border = BorderStroke(1.5.dp, if (granted) SoftCreamBorder else WarmBrownInk),
        shadowElevation = 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(
                        if (granted) PastelMint else PastelPink,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.Check else Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = if (granted) PastelMintAccent else WarmBrownInk,
                    modifier = Modifier.size(14.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (granted) "Camera Permission Approved" else "Tap to Enable Camera",
                style = MaterialTheme.typography.labelMedium,
                color = WarmBrownInk,
            )
            Spacer(Modifier.width(8.dp))
            KawaiiCatPawCamera(modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun KawaiiPeekingCat(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = 2.2.dp.toPx()

        // Left & right ears
        val leftEar = Path().apply {
            moveTo(w * 0.22f, h * 0.55f)
            lineTo(w * 0.26f, h * 0.08f)
            lineTo(w * 0.40f, h * 0.36f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(w * 0.78f, h * 0.55f)
            lineTo(w * 0.74f, h * 0.08f)
            lineTo(w * 0.60f, h * 0.36f)
            close()
        }
        drawPath(leftEar, CatFurWhite)
        drawPath(rightEar, CatPatchBrown)
        drawPath(leftEar, WarmBrownInk, style = Stroke(strokeW, join = StrokeJoin.Round))
        drawPath(rightEar, WarmBrownInk, style = Stroke(strokeW, join = StrokeJoin.Round))

        // Head dome
        drawOval(
            color = CatFurWhite,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.76f),
        )
        // Right brown patch
        drawArc(
            color = CatPatchBrown,
            startAngle = -80f,
            sweepAngle = 100f,
            useCenter = true,
            topLeft = Offset(w * 0.22f, h * 0.24f),
            size = Size(w * 0.62f, h * 0.72f),
        )
        drawOval(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.76f),
            style = Stroke(strokeW),
        )
        // Eyes & blush
        drawCircle(WarmBrownInk, radius = w * 0.036f, center = Offset(w * 0.38f, h * 0.60f))
        drawCircle(WarmBrownInk, radius = w * 0.036f, center = Offset(w * 0.62f, h * 0.60f))
        drawOval(
            color = CatBlushPink,
            topLeft = Offset(w * 0.26f, h * 0.67f),
            size = Size(w * 0.11f, h * 0.07f),
        )
        drawOval(
            color = CatBlushPink,
            topLeft = Offset(w * 0.63f, h * 0.67f),
            size = Size(w * 0.11f, h * 0.07f),
        )
        // Tiny :3 mouth
        drawArc(
            color = WarmBrownInk,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.64f),
            size = Size(w * 0.06f, h * 0.07f),
            style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = WarmBrownInk,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.50f, h * 0.64f),
            size = Size(w * 0.06f, h * 0.07f),
            style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun KawaiiHeadphoneCat(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = 2.dp.toPx()

        // Headphone band
        drawArc(
            color = PastelPinkDeep,
            startAngle = 185f,
            sweepAngle = 170f,
            useCenter = false,
            topLeft = Offset(w * 0.12f, h * 0.06f),
            size = Size(w * 0.76f, h * 0.72f),
            style = Stroke(4.5.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = WarmBrownInk,
            startAngle = 185f,
            sweepAngle = 170f,
            useCenter = false,
            topLeft = Offset(w * 0.12f, h * 0.06f),
            size = Size(w * 0.76f, h * 0.72f),
            style = Stroke(strokeW, cap = StrokeCap.Round),
        )

        // Ears
        val lEar = Path().apply {
            moveTo(w * 0.25f, h * 0.40f)
            lineTo(w * 0.29f, h * 0.16f)
            lineTo(w * 0.41f, h * 0.30f)
            close()
        }
        val rEar = Path().apply {
            moveTo(w * 0.75f, h * 0.40f)
            lineTo(w * 0.71f, h * 0.16f)
            lineTo(w * 0.59f, h * 0.30f)
            close()
        }
        drawPath(lEar, CatFurWhite)
        drawPath(rEar, CatPatchBrown)
        drawPath(lEar, WarmBrownInk, style = Stroke(strokeW, join = StrokeJoin.Round))
        drawPath(rEar, WarmBrownInk, style = Stroke(strokeW, join = StrokeJoin.Round))

        // Face
        drawOval(
            color = CatFurWhite,
            topLeft = Offset(w * 0.20f, h * 0.26f),
            size = Size(w * 0.60f, h * 0.56f),
        )
        drawOval(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.20f, h * 0.26f),
            size = Size(w * 0.60f, h * 0.56f),
            style = Stroke(strokeW),
        )

        // Headphone ear cups
        drawOval(
            color = PastelPink,
            topLeft = Offset(w * 0.09f, h * 0.36f),
            size = Size(w * 0.16f, h * 0.28f),
        )
        drawOval(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.09f, h * 0.36f),
            size = Size(w * 0.16f, h * 0.28f),
            style = Stroke(strokeW),
        )
        drawOval(
            color = PastelPink,
            topLeft = Offset(w * 0.75f, h * 0.36f),
            size = Size(w * 0.16f, h * 0.28f),
        )
        drawOval(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.75f, h * 0.36f),
            size = Size(w * 0.16f, h * 0.28f),
            style = Stroke(strokeW),
        )

        // Happy curved eyes (^ ^)
        drawArc(
            color = WarmBrownInk,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.32f, h * 0.45f),
            size = Size(w * 0.11f, h * 0.09f),
            style = Stroke(strokeW, cap = StrokeCap.Round),
        )
        drawArc(
            color = WarmBrownInk,
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.57f, h * 0.45f),
            size = Size(w * 0.11f, h * 0.09f),
            style = Stroke(strokeW, cap = StrokeCap.Round),
        )
        // Blush & smile
        drawCircle(CatBlushPink, radius = w * 0.05f, center = Offset(w * 0.31f, h * 0.59f))
        drawCircle(CatBlushPink, radius = w * 0.05f, center = Offset(w * 0.69f, h * 0.59f))
        drawArc(
            color = WarmBrownInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.43f, h * 0.55f),
            size = Size(w * 0.14f, h * 0.12f),
            style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun KawaiiRainbowClipboardCat(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()

        // Mini Rainbow on left
        val colors = listOf(RainbowRed, RainbowYellow, RainbowMint, RainbowLilac)
        colors.forEachIndexed { idx, color ->
            val inset = idx * 4.dp.toPx()
            drawArc(
                color = color,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.04f + inset * 0.5f, h * 0.25f + inset * 0.5f),
                size = Size((w * 0.52f - inset).coerceAtLeast(4f), (h * 0.55f - inset).coerceAtLeast(4f)),
                style = Stroke(3.2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        // Cute cloud
        drawCircle(WarmCardWhite, radius = w * 0.09f, center = Offset(w * 0.12f, h * 0.58f))
        drawCircle(WarmCardWhite, radius = w * 0.10f, center = Offset(w * 0.20f, h * 0.56f))

        // Cat on right holding clipboard
        drawOval(
            color = CatFurWhite,
            topLeft = Offset(w * 0.52f, h * 0.28f),
            size = Size(w * 0.40f, h * 0.42f),
        )
        drawOval(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.52f, h * 0.28f),
            size = Size(w * 0.40f, h * 0.42f),
            style = Stroke(stroke),
        )
        // Ears
        val lEar = Path().apply {
            moveTo(w * 0.56f, h * 0.34f)
            lineTo(w * 0.59f, h * 0.16f)
            lineTo(w * 0.67f, h * 0.29f)
            close()
        }
        val rEar = Path().apply {
            moveTo(w * 0.88f, h * 0.34f)
            lineTo(w * 0.85f, h * 0.16f)
            lineTo(w * 0.77f, h * 0.29f)
            close()
        }
        drawPath(lEar, CatFurWhite)
        drawPath(rEar, CatPatchBrown)
        drawPath(lEar, WarmBrownInk, style = Stroke(stroke))
        drawPath(rEar, WarmBrownInk, style = Stroke(stroke))

        // Eyes & blush
        drawCircle(WarmBrownInk, radius = w * 0.025f, center = Offset(w * 0.65f, h * 0.47f))
        drawCircle(WarmBrownInk, radius = w * 0.025f, center = Offset(w * 0.79f, h * 0.47f))
        drawCircle(CatBlushPink, radius = w * 0.035f, center = Offset(w * 0.60f, h * 0.54f))
        drawCircle(CatBlushPink, radius = w * 0.035f, center = Offset(w * 0.84f, h * 0.54f))

        // Mini Clipboard
        drawRoundRect(
            color = PastelPeach,
            topLeft = Offset(w * 0.44f, h * 0.56f),
            size = Size(w * 0.28f, h * 0.34f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        drawRoundRect(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.44f, h * 0.56f),
            size = Size(w * 0.28f, h * 0.34f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(stroke),
        )
    }
}

@Composable
fun KawaiiSpreadsheetIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        drawRoundRect(
            color = WarmCardWhite,
            topLeft = Offset(w * 0.16f, h * 0.10f),
            size = Size(w * 0.68f, h * 0.80f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
        drawRoundRect(
            color = PastelMintAccent,
            topLeft = Offset(w * 0.16f, h * 0.10f),
            size = Size(w * 0.68f, h * 0.80f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(stroke),
        )
        // Grid inside
        drawRoundRect(
            color = PastelMintDeep,
            topLeft = Offset(w * 0.26f, h * 0.32f),
            size = Size(w * 0.48f, h * 0.44f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
        )
        drawLine(PastelMintAccent, Offset(w * 0.26f, h * 0.47f), Offset(w * 0.74f, h * 0.47f), stroke)
        drawLine(PastelMintAccent, Offset(w * 0.26f, h * 0.61f), Offset(w * 0.74f, h * 0.61f), stroke)
        drawLine(PastelMintAccent, Offset(w * 0.46f, h * 0.32f), Offset(w * 0.46f, h * 0.76f), stroke)
    }
}

@Composable
fun KawaiiCatPawCamera(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.4.dp.toPx()
        // Tiny camera body
        drawRoundRect(
            color = PastelLilac,
            topLeft = Offset(w * 0.12f, h * 0.25f),
            size = Size(w * 0.76f, h * 0.52f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        drawRoundRect(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.12f, h * 0.25f),
            size = Size(w * 0.76f, h * 0.52f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(stroke),
        )
        drawCircle(WarmCardWhite, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.51f))
        drawCircle(WarmBrownInk, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.51f), style = Stroke(stroke))
        // Tiny cat paw beans at bottom right
        drawCircle(CatFurWhite, radius = w * 0.16f, center = Offset(w * 0.78f, h * 0.76f))
        drawCircle(WarmBrownInk, radius = w * 0.16f, center = Offset(w * 0.78f, h * 0.76f), style = Stroke(1.dp.toPx()))
        drawCircle(CatEarInner, radius = w * 0.06f, center = Offset(w * 0.78f, h * 0.76f))
    }
}

@Composable
fun KawaiiCatPawPenIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.4.dp.toPx()
        // Main paw pad
        drawOval(
            color = CatFurWhite,
            topLeft = Offset(w * 0.20f, h * 0.36f),
            size = Size(w * 0.60f, h * 0.52f),
        )
        drawOval(
            color = WarmBrownInk,
            topLeft = Offset(w * 0.20f, h * 0.36f),
            size = Size(w * 0.60f, h * 0.52f),
            style = Stroke(stroke),
        )
        drawOval(
            color = CatEarInner,
            topLeft = Offset(w * 0.35f, h * 0.50f),
            size = Size(w * 0.30f, h * 0.24f),
        )
        // Toe beans
        val toes = listOf(
            Offset(w * 0.26f, h * 0.27f),
            Offset(w * 0.50f, h * 0.18f),
            Offset(w * 0.74f, h * 0.27f),
        )
        toes.forEach { center ->
            drawCircle(CatFurWhite, radius = w * 0.11f, center = center)
            drawCircle(WarmBrownInk, radius = w * 0.11f, center = center, style = Stroke(stroke))
            drawCircle(CatEarInner, radius = w * 0.05f, center = center)
        }
    }
}

@Composable
fun KawaiiStar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.05f)
            lineTo(w * 0.63f, h * 0.36f)
            lineTo(w * 0.95f, h * 0.38f)
            lineTo(w * 0.70f, h * 0.59f)
            lineTo(w * 0.79f, h * 0.92f)
            lineTo(w * 0.50f, h * 0.73f)
            lineTo(w * 0.21f, h * 0.92f)
            lineTo(w * 0.30f, h * 0.59f)
            lineTo(w * 0.05f, h * 0.38f)
            lineTo(w * 0.37f, h * 0.36f)
            close()
        }
        drawPath(path, PastelButter)
        drawPath(path, WarmBrownInk, style = Stroke(1.3.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun KawaiiHeart(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.62f, w * 0.04f, h * 0.25f, w * 0.28f, h * 0.16f)
            cubicTo(w * 0.42f, h * 0.11f, w * 0.50f, h * 0.24f, w * 0.50f, h * 0.30f)
            cubicTo(w * 0.50f, h * 0.24f, w * 0.58f, h * 0.11f, w * 0.72f, h * 0.16f)
            cubicTo(w * 0.96f, h * 0.25f, w * 0.88f, h * 0.62f, w * 0.50f, h * 0.88f)
            close()
        }
        drawPath(path, CatBlushPink)
        drawPath(path, WarmBrownInk, style = Stroke(1.3.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun KawaiiCoffeeBean(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawOval(CoffeeBeanBrown, Offset(w * 0.15f, h * 0.10f), Size(w * 0.70f, h * 0.80f))
        drawOval(WarmBrownInk, Offset(w * 0.15f, h * 0.10f), Size(w * 0.70f, h * 0.80f), style = Stroke(1.1.dp.toPx()))
        drawLine(WarmCardWhite, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.78f), 1.1.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
fun KawaiiMiniBarcode(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bars = listOf(0.10f, 0.22f, 0.36f, 0.46f, 0.62f, 0.76f, 0.88f)
        bars.forEachIndexed { i, xFrac ->
            drawLine(
                color = MutedCocoaText,
                start = Offset(w * xFrac, h * 0.15f),
                end = Offset(w * xFrac, h * 0.85f),
                strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
