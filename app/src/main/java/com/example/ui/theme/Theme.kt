package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppearanceTheme
import com.example.data.CustomThemeColors

val LocalNexoPalette = staticCompositionLocalOf { NexoThemePalettes.classic() }

private val NexoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NexoDinoTheme(
    language: AppLanguage = AppLanguage.EN,
    appearanceTheme: AppearanceTheme = AppearanceTheme.CLASSIC,
    customColors: CustomThemeColors = CustomThemeColors(),
    content: @Composable () -> Unit
) {
    val palette = remember(appearanceTheme, customColors) {
        NexoThemePalettes.forAppearance(appearanceTheme, customColors)
    }
    val colorScheme = remember(palette) {
        if (palette.isLight) {
            lightColorScheme(
                primary = palette.primary,
                onPrimary = palette.onPrimary,
                primaryContainer = palette.panel,
                onPrimaryContainer = palette.textPrimary,
                secondary = palette.secondary,
                onSecondary = palette.onSecondary,
                tertiary = palette.danger,
                onTertiary = palette.onDanger,
                background = palette.bg,
                onBackground = palette.textPrimary,
                surface = palette.panel,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.disabledContainer,
                onSurfaceVariant = palette.textMuted,
                outline = palette.border,
                error = palette.danger,
                onError = palette.onDanger
            )
        } else {
            darkColorScheme(
                primary = palette.primary,
                onPrimary = palette.onPrimary,
                primaryContainer = palette.panel,
                onPrimaryContainer = palette.textPrimary,
                secondary = palette.secondary,
                onSecondary = palette.onSecondary,
                tertiary = palette.danger,
                onTertiary = palette.onDanger,
                background = palette.bg,
                onBackground = palette.textPrimary,
                surface = palette.panel,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.dark,
                onSurfaceVariant = palette.textMuted,
                outline = palette.border,
                error = palette.danger,
                onError = palette.onDanger
            )
        }
    }
    val typography = remember(language) { createNexoTypography(language) }
    CompositionLocalProvider(LocalNexoPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = NexoShapes,
            content = content
        )
    }
}
