package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CozyColorScheme = lightColorScheme(
    primary = WarmBrownInk,
    onPrimary = WarmCardWhite,
    primaryContainer = PastelPeach,
    onPrimaryContainer = WarmBrownInk,
    secondary = PastelPinkDeep,
    onSecondary = WarmBrownInk,
    secondaryContainer = PastelPink,
    onSecondaryContainer = WarmBrownInk,
    tertiary = PastelMintAccent,
    onTertiary = WarmCardWhite,
    tertiaryContainer = PastelMint,
    onTertiaryContainer = WarmBrownInk,
    background = CreamPaperBg,
    onBackground = WarmBrownInk,
    surface = WarmCardWhite,
    onSurface = WarmBrownInk,
    surfaceVariant = SoftCreamContainer,
    onSurfaceVariant = MutedCocoaText,
    outline = WarmBrownInk,
    outlineVariant = SoftCreamBorder,
    error = AlertCoralText,
    onError = WarmCardWhite,
    errorContainer = AlertCoralBg,
    onErrorContainer = AlertCoralText,
)

private val CozyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun CozyStockTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CozyColorScheme,
        typography = CozyTypography,
        shapes = CozyShapes,
        content = content,
    )
}
