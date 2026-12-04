package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.data.AppearanceTheme
import com.example.data.CustomThemeColors

/**
 * Legacy static palette constants retained for sprite baselines and non-themed accents.
 */
object NexoColors {
    val IndigoBg = Color(0xFF25243D)
    val IndigoPanel = Color(0xFF2E2D4C)
    val IndigoDark = Color(0xFF19182B)
    val IndigoBorder = Color(0xFF565482)
    val SkyBlue = Color(0xFF829DEB)
    val SandyGold = Color(0xFFF4BD68)
    val SandyGoldBright = Color(0xFFFFD88A)
    val SandyGoldDark = Color(0xFFB87F2E)
    val CoralRed = Color(0xFFE66B60)
    val CoralRedDark = Color(0xFFA84239)
    val CreamWhite = Color(0xFFF5F0E5)
    val CreamMuted = Color(0xFFC5BEB0)

    val ContinueGreen = Color(0xFF53B877)
    val ContinueGreenDark = Color(0xFF2F7D4C)
    val DuckBlue = Color(0xFF5D76C9)
    val DuckBlueDark = Color(0xFF394D94)
    val HeartLostGray = Color(0xFF64637A)
    val DesertSand = Color(0xFFE7B66E)
    val DesertSandDark = Color(0xFFC48B44)
    val DesertMountain = Color(0xFF6579B8)
    val DesertMountainFar = Color(0xFF7289CF)
    val CactusGreen = Color(0xFF3F8B5D)
    val CactusDark = Color(0xFF265A3B)
}

/**
 * Complete reactive UI + World backdrop palette driven by AppearanceTheme.
 * Classic Monochrome is the default palette across all screens.
 */
@Immutable
data class NexoPalette(
    val bg: Color,
    val panel: Color,
    val dark: Color,
    val border: Color,
    val primary: Color,
    val primaryBright: Color,
    val primaryDark: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondaryBright: Color,
    val secondaryDark: Color,
    val onSecondary: Color,
    val danger: Color,
    val dangerBorder: Color,
    val dangerDark: Color,
    val onDanger: Color,
    val success: Color,
    val successBorder: Color,
    val successDark: Color,
    val onSuccess: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val disabledContainer: Color,
    val skyDayTop: Color,
    val skyDayBottom: Color,
    val mountainFar: Color,
    val mountainNear: Color,
    val groundTop: Color,
    val groundFill: Color,
    val cloudColor: Color,
    val celestialColor: Color,
    val heartFilled: Color,
    val heartEmpty: Color,
    val particleColor: Color,
    val isMonochrome: Boolean
)

object NexoThemePalettes {

    fun classic(): NexoPalette = NexoPalette(
        bg = Color(0xFF121214),
        panel = Color(0xFF1E1E22),
        dark = Color(0xFF070708),
        border = Color(0xFF5B5B64),
        primary = Color(0xFFF2F2F4),
        primaryBright = Color(0xFFFFFFFF),
        primaryDark = Color(0xFF83838D),
        onPrimary = Color(0xFF121214),
        secondary = Color(0xFFB4B4BE),
        secondaryBright = Color(0xFFE0E0E6),
        secondaryDark = Color(0xFF585862),
        onSecondary = Color(0xFF121214),
        danger = Color(0xFF3D3D44),
        dangerBorder = Color(0xFF9C9CA6),
        dangerDark = Color(0xFF141418),
        onDanger = Color(0xFFF5F5F7),
        success = Color(0xFFE6E6EC),
        successBorder = Color(0xFFFFFFFF),
        successDark = Color(0xFF7D7D87),
        onSuccess = Color(0xFF121214),
        textPrimary = Color(0xFFF5F5F7),
        textMuted = Color(0xFFA0A0AA),
        disabledContainer = Color(0xFF3A3A40),
        skyDayTop = Color(0xFF232328),
        skyDayBottom = Color(0xFF3A3A42),
        mountainFar = Color(0xFF4B4B54),
        mountainNear = Color(0xFF2E2E34),
        groundTop = Color(0xFF8C8C96),
        groundFill = Color(0xFF54545E),
        cloudColor = Color(0xFFE6E6EC),
        celestialColor = Color(0xFFF5F5F7),
        heartFilled = Color(0xFFE6E6EC),
        heartEmpty = Color(0xFF4C4C54),
        particleColor = Color(0xFFEAEAEF),
        isMonochrome = true
    )

    fun desert(): NexoPalette = NexoPalette(
        bg = Color(0xFF281D15),
        panel = Color(0xFF38291E),
        dark = Color(0xFF18100A),
        border = Color(0xFF7D5C40),
        primary = Color(0xFFF0B860),
        primaryBright = Color(0xFFFFD88A),
        primaryDark = Color(0xFFA87224),
        onPrimary = Color(0xFF1F140C),
        secondary = Color(0xFFB87642),
        secondaryBright = Color(0xFFE2A26E),
        secondaryDark = Color(0xFF754723),
        onSecondary = Color(0xFFFFF8EE),
        danger = Color(0xFFD95B4E),
        dangerBorder = Color(0xFFFF988D),
        dangerDark = Color(0xFF8C2F26),
        onDanger = Color(0xFFFFF8EE),
        success = Color(0xFF56B06C),
        successBorder = Color(0xFF8BE09E),
        successDark = Color(0xFF2E7340),
        onSuccess = Color(0xFFFFF8EE),
        textPrimary = Color(0xFFF7EFE2),
        textMuted = Color(0xFFCBBBA4),
        disabledContainer = Color(0xFF5E4E42),
        skyDayTop = Color(0xFF7B95D6),
        skyDayBottom = Color(0xFFDDC091),
        mountainFar = Color(0xFF8C735B),
        mountainNear = Color(0xFF664B37),
        groundTop = Color(0xFFE0AB5E),
        groundFill = Color(0xFFA86F38),
        cloudColor = Color(0xFFF8F2E7),
        celestialColor = Color(0xFFFFDE8A),
        heartFilled = Color(0xFFE66B60),
        heartEmpty = Color(0xFF6A5C52),
        particleColor = Color(0xFFF7EFE2),
        isMonochrome = false
    )

    fun ocean(): NexoPalette = NexoPalette(
        bg = Color(0xFF0E2034),
        panel = Color(0xFF16314E),
        dark = Color(0xFF06111D),
        border = Color(0xFF3F6E9E),
        primary = Color(0xFF66CAFF),
        primaryBright = Color(0xFFA8E3FF),
        primaryDark = Color(0xFF257AA8),
        onPrimary = Color(0xFF071828),
        secondary = Color(0xFF4C8CD9),
        secondaryBright = Color(0xFF88BDF7),
        secondaryDark = Color(0xFF26528C),
        onSecondary = Color(0xFFF0F8FF),
        danger = Color(0xFFE66B6B),
        dangerBorder = Color(0xFFFFA3A3),
        dangerDark = Color(0xFF943333),
        onDanger = Color(0xFFF0F8FF),
        success = Color(0xFF47C4A2),
        successBorder = Color(0xFF86EBD0),
        successDark = Color(0xFF217A63),
        onSuccess = Color(0xFF061A15),
        textPrimary = Color(0xFFEAF5FF),
        textMuted = Color(0xFF9EC0DF),
        disabledContainer = Color(0xFF344B63),
        skyDayTop = Color(0xFF2D6E9E),
        skyDayBottom = Color(0xFF82C4E8),
        mountainFar = Color(0xFF457FA8),
        mountainNear = Color(0xFF275478),
        groundTop = Color(0xFF72B0D9),
        groundFill = Color(0xFF36668A),
        cloudColor = Color(0xFFF0F8FF),
        celestialColor = Color(0xFFFFEB99),
        heartFilled = Color(0xFFFF6E7A),
        heartEmpty = Color(0xFF435E78),
        particleColor = Color(0xFFEAF5FF),
        isMonochrome = false
    )

    fun forest(): NexoPalette = NexoPalette(
        bg = Color(0xFF122117),
        panel = Color(0xFF1B3123),
        dark = Color(0xFF08130C),
        border = Color(0xFF487857),
        primary = Color(0xFF82DC8D),
        primaryBright = Color(0xFFB5F2BC),
        primaryDark = Color(0xFF3A8245),
        onPrimary = Color(0xFF0A1B0E),
        secondary = Color(0xFF5D9C6C),
        secondaryBright = Color(0xFF8FC99C),
        secondaryDark = Color(0xFF31613E),
        onSecondary = Color(0xFFF0FAF2),
        danger = Color(0xFFE06D5E),
        dangerBorder = Color(0xFFFFA599),
        dangerDark = Color(0xFF91362A),
        onDanger = Color(0xFFF0FAF2),
        success = Color(0xFF58C777),
        successBorder = Color(0xFF93EAA8),
        successDark = Color(0xFF2A7A42),
        onSuccess = Color(0xFF0A1B0E),
        textPrimary = Color(0xFFEDF7EF),
        textMuted = Color(0xFFA2C4A9),
        disabledContainer = Color(0xFF3B5242),
        skyDayTop = Color(0xFF3C634B),
        skyDayBottom = Color(0xFF84AE82),
        mountainFar = Color(0xFF4D7A56),
        mountainNear = Color(0xFF2E5236),
        groundTop = Color(0xFF74A868),
        groundFill = Color(0xFF426B3B),
        cloudColor = Color(0xFFEDF7EF),
        celestialColor = Color(0xFFFFE594),
        heartFilled = Color(0xFFE66B60),
        heartEmpty = Color(0xFF496350),
        particleColor = Color(0xFFEDF7EF),
        isMonochrome = false
    )

    fun sunset(): NexoPalette = NexoPalette(
        bg = Color(0xFF23152C),
        panel = Color(0xFF342041),
        dark = Color(0xFF120819),
        border = Color(0xFF75478A),
        primary = Color(0xFFFF8E53),
        primaryBright = Color(0xFFFFBC8E),
        primaryDark = Color(0xFFB54E1E),
        onPrimary = Color(0xFF1D0A14),
        secondary = Color(0xFFE25A76),
        secondaryBright = Color(0xFFFF96AB),
        secondaryDark = Color(0xFF8F2840),
        onSecondary = Color(0xFFFFF2F5),
        danger = Color(0xFFEF5350),
        dangerBorder = Color(0xFFFF9694),
        dangerDark = Color(0xFF9E2624),
        onDanger = Color(0xFFFFF2F5),
        success = Color(0xFFF4B860),
        successBorder = Color(0xFFFFDC9C),
        successDark = Color(0xFFA87124),
        onSuccess = Color(0xFF1D0A14),
        textPrimary = Color(0xFFFFF2EE),
        textMuted = Color(0xFFD1B3C4),
        disabledContainer = Color(0xFF543C61),
        skyDayTop = Color(0xFF4A2B69),
        skyDayBottom = Color(0xFFE86A5E),
        mountainFar = Color(0xFF73406A),
        mountainNear = Color(0xFF41234A),
        groundTop = Color(0xFFDB7E54),
        groundFill = Color(0xFF944438),
        cloudColor = Color(0xFFFFBE8A),
        celestialColor = Color(0xFFFFDA85),
        heartFilled = Color(0xFFFF686B),
        heartEmpty = Color(0xFF664970),
        particleColor = Color(0xFFFFECE6),
        isMonochrome = false
    )

    fun custom(cfg: CustomThemeColors): NexoPalette {
        val bg = Color(cfg.backgroundHex).copy(alpha = 1f)
        val panel = Color(cfg.surfaceHex).copy(alpha = 1f)
        val primary = Color(cfg.primaryHex).copy(alpha = 1f)
        val sky = Color(cfg.skyHex).copy(alpha = 1f)
        val bgDark = blendColors(bg, Color.Black, 0.55f)
        val panelIsLight = panel.luminance() > 0.45f
        val textPrimary = if (panelIsLight) Color(0xFF141418) else Color(0xFFF4F4F8)
        val textMuted = if (panelIsLight) Color(0xFF464652) else Color(0xFFB4B4C2)
        val border = blendColors(panel, primary, 0.38f)
        val primaryBright = blendColors(primary, Color.White, 0.36f)
        val primaryDark = blendColors(primary, Color.Black, 0.42f)
        val onPrimary = if (primary.luminance() > 0.42f) Color(0xFF121216) else Color(0xFFF7F7FA)
        val secondary = blendColors(sky, primary, 0.25f)
        val onSecondary = if (secondary.luminance() > 0.42f) Color(0xFF121216) else Color(0xFFF7F7FA)

        return NexoPalette(
            bg = bg,
            panel = panel,
            dark = bgDark,
            border = border,
            primary = primary,
            primaryBright = primaryBright,
            primaryDark = primaryDark,
            onPrimary = onPrimary,
            secondary = secondary,
            secondaryBright = blendColors(secondary, Color.White, 0.32f),
            secondaryDark = blendColors(secondary, Color.Black, 0.42f),
            onSecondary = onSecondary,
            danger = Color(0xFFE66B60),
            dangerBorder = Color(0xFFFF9E96),
            dangerDark = Color(0xFF9C3A32),
            onDanger = Color(0xFFFFF8F6),
            success = Color(0xFF53B877),
            successBorder = Color(0xFF8BE4AB),
            successDark = Color(0xFF2B7A47),
            onSuccess = Color(0xFFF4FFF8),
            textPrimary = textPrimary,
            textMuted = textMuted,
            disabledContainer = blendColors(panel, textMuted, 0.25f),
            skyDayTop = blendColors(sky, Color.Black, 0.18f),
            skyDayBottom = blendColors(sky, Color.White, 0.18f),
            mountainFar = blendColors(sky, bg, 0.45f),
            mountainNear = blendColors(sky, bg, 0.72f),
            groundTop = blendColors(primary, panel, 0.35f),
            groundFill = blendColors(primary, bgDark, 0.65f),
            cloudColor = Color(0xFFF4F6FA),
            celestialColor = primaryBright,
            heartFilled = Color(0xFFE66B60),
            heartEmpty = blendColors(panel, textMuted, 0.35f),
            particleColor = textPrimary,
            isMonochrome = false
        )
    }

    fun forAppearance(
        appearance: AppearanceTheme,
        customColors: CustomThemeColors = CustomThemeColors()
    ): NexoPalette = when (appearance) {
        AppearanceTheme.CLASSIC -> classic()
        AppearanceTheme.DESERT -> desert()
        AppearanceTheme.OCEAN -> ocean()
        AppearanceTheme.FOREST -> forest()
        AppearanceTheme.SUNSET -> sunset()
        AppearanceTheme.CUSTOM -> custom(customColors)
    }

    fun blendColors(a: Color, b: Color, t: Float): Color {
        val k = t.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * k,
            green = a.green + (b.green - a.green) * k,
            blue = a.blue + (b.blue - a.blue) * k,
            alpha = 1f
        )
    }
}
