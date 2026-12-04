package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage

private val NexoDarkColorScheme = darkColorScheme(
    primary = NexoColors.SandyGold,
    onPrimary = NexoColors.IndigoBg,
    primaryContainer = NexoColors.IndigoPanel,
    onPrimaryContainer = NexoColors.CreamWhite,
    secondary = NexoColors.SkyBlue,
    onSecondary = NexoColors.IndigoBg,
    tertiary = NexoColors.CoralRed,
    onTertiary = NexoColors.CreamWhite,
    background = NexoColors.IndigoBg,
    onBackground = NexoColors.CreamWhite,
    surface = NexoColors.IndigoPanel,
    onSurface = NexoColors.CreamWhite,
    surfaceVariant = NexoColors.IndigoDark,
    onSurfaceVariant = NexoColors.CreamMuted,
    outline = NexoColors.IndigoBorder,
    error = NexoColors.CoralRed,
    onError = NexoColors.CreamWhite
)

private val NexoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun NexoDinoTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val typography = remember(language) { createNexoTypography(language) }
    MaterialTheme(
        colorScheme = NexoDarkColorScheme,
        typography = typography,
        shapes = NexoShapes,
        content = content
    )
}
