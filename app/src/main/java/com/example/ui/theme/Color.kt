package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.data.AppearanceTheme
import com.example.data.CustomThemeColors
import com.example.data.WeatherEffect

/**
 * Baseline reference colors used for sprites and non-monochrome fallback details.
 */
object NexoColors {
    val IndigoBg = Color(0xFF25243D)
    val IndigoDark = Color(0xFF19182B)
    val SandyGold = Color(0xFFF4BD68)
    val SandyGoldBright = Color(0xFFFFD88A)
    val CoralRed = Color(0xFFE66B60)
    val CreamWhite = Color(0xFFF5F0E5)
    val HeartLostGray = Color(0xFF64637A)
    val CactusGreen = Color(0xFF3F8B5D)
    val CactusDark = Color(0xFF265A3B)
}

/**
 * Curated Minimal Editorial 2D palette driving UI surfaces, typography contrast, and 2D world artwork.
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
    val isMonochrome: Boolean,
    val isLight: Boolean = false,
    val weatherEffect: WeatherEffect = WeatherEffect.NONE
)

object NexoThemePalettes {

    /**
     * 1. Ink & Paper (Default): Warm ivory paper & crisp charcoal ink inspired by Chrome Dino + Indie Print Art.
     */
    fun classic(): NexoPalette = NexoPalette(
        bg = Color(0xFFF4F3EF),
        panel = Color(0xFFFFFFFF),
        dark = Color(0xFF161618),
        border = Color(0xFFD5D4CE),
        primary = Color(0xFF161618),
        primaryBright = Color(0xFF34343A),
        primaryDark = Color(0xFF0A0A0C),
        onPrimary = Color(0xFFF7F6F2),
        secondary = Color(0xFF4C4C54),
        secondaryBright = Color(0xFF6E6E78),
        secondaryDark = Color(0xFF27272C),
        onSecondary = Color(0xFFF7F6F2),
        danger = Color(0xFF2C2C32),
        dangerBorder = Color(0xFF707078),
        dangerDark = Color(0xFF121215),
        onDanger = Color(0xFFF7F6F2),
        success = Color(0xFF1E1E22),
        successBorder = Color(0xFF5A5A64),
        successDark = Color(0xFF0B0B0D),
        onSuccess = Color(0xFFF7F6F2),
        textPrimary = Color(0xFF161618),
        textMuted = Color(0xFF6D6D76),
        disabledContainer = Color(0xFFE4E3DD),
        skyDayTop = Color(0xFFF4F3EF),
        skyDayBottom = Color(0xFFE9E8E2),
        mountainFar = Color(0xFFD7D6CF),
        mountainNear = Color(0xFFC2C1B9),
        groundTop = Color(0xFF2B2B30),
        groundFill = Color(0xFFE2E0D8),
        cloudColor = Color(0xFFCAC9C1),
        celestialColor = Color(0xFF2C2C32),
        heartFilled = Color(0xFF1E1E22),
        heartEmpty = Color(0xFFD0CFC9),
        particleColor = Color(0xFF34343A),
        isMonochrome = true,
        isLight = true,
        weatherEffect = WeatherEffect.NONE
    )

    /**
     * 2. Dusk Mirage: Warm terracotta earth, sunlit amber dunes, twilight violet haze & sand drift.
     */
    fun desert(): NexoPalette = NexoPalette(
        bg = Color(0xFF1F1412),
        panel = Color(0xFF2D1D1A),
        dark = Color(0xFF120B09),
        border = Color(0xFF6B463D),
        primary = Color(0xFFE98A4E),
        primaryBright = Color(0xFFFFB57A),
        primaryDark = Color(0xFF9C4D1E),
        onPrimary = Color(0xFF1A0D08),
        secondary = Color(0xFFB36A82),
        secondaryBright = Color(0xFFD995AB),
        secondaryDark = Color(0xFF6B3548),
        onSecondary = Color(0xFFFFF4EE),
        danger = Color(0xFFE65B4F),
        dangerBorder = Color(0xFFFF968C),
        dangerDark = Color(0xFF8C2A22),
        onDanger = Color(0xFFFFF5F2),
        success = Color(0xFF63B878),
        successBorder = Color(0xFF97E5AA),
        successDark = Color(0xFF337544),
        onSuccess = Color(0xFF0A1D0F),
        textPrimary = Color(0xFFFBF3E8),
        textMuted = Color(0xFFC8AFA5),
        disabledContainer = Color(0xFF47332F),
        skyDayTop = Color(0xFF3F2946),
        skyDayBottom = Color(0xFFD97E54),
        mountainFar = Color(0xFF6E4356),
        mountainNear = Color(0xFF472A38),
        groundTop = Color(0xFFE39B5B),
        groundFill = Color(0xFF7D4832),
        cloudColor = Color(0xFFF6C69E),
        celestialColor = Color(0xFFFFDF9B),
        heartFilled = Color(0xFFE96A5E),
        heartEmpty = Color(0xFF5E4540),
        particleColor = Color(0xFFF7CE98),
        isMonochrome = false,
        isLight = false,
        weatherEffect = WeatherEffect.SAND_DRIFT
    )

    /**
     * 3. Glacier Drift: Deep arctic sapphire, frosted cyan accents, crisp snow peaks & snowfall.
     */
    fun ocean(): NexoPalette = NexoPalette(
        bg = Color(0xFF0D1B2A),
        panel = Color(0xFF15273B),
        dark = Color(0xFF06101B),
        border = Color(0xFF35587A),
        primary = Color(0xFF6EE7F9),
        primaryBright = Color(0xFFB3F4FD),
        primaryDark = Color(0xFF2196AC),
        onPrimary = Color(0xFF061822),
        secondary = Color(0xFF709CE8),
        secondaryBright = Color(0xFFA7C4F7),
        secondaryDark = Color(0xFF35599C),
        onSecondary = Color(0xFFF2F8FF),
        danger = Color(0xFFFF6E7F),
        dangerBorder = Color(0xFFFFA8B2),
        dangerDark = Color(0xFFA13040),
        onDanger = Color(0xFFFFF5F6),
        success = Color(0xFF56DFB8),
        successBorder = Color(0xFF98F5DA),
        successDark = Color(0xFF228568),
        onSuccess = Color(0xFF061E17),
        textPrimary = Color(0xFFE8F4F8),
        textMuted = Color(0xFF96B6CE),
        disabledContainer = Color(0xFF283F58),
        skyDayTop = Color(0xFF1A3C5E),
        skyDayBottom = Color(0xFF67A6CC),
        mountainFar = Color(0xFF3B6B94),
        mountainNear = Color(0xFF224769),
        groundTop = Color(0xFFBFE8F5),
        groundFill = Color(0xFF386588),
        cloudColor = Color(0xFFEAF6FA),
        celestialColor = Color(0xFFFFFFFF),
        heartFilled = Color(0xFFFF6E7F),
        heartEmpty = Color(0xFF385470),
        particleColor = Color(0xFFE8F4F8),
        isMonochrome = false,
        isLight = false,
        weatherEffect = WeatherEffect.SNOWFALL
    )

    /**
     * 4. Matcha Zen: Serene bamboo moss, muted matcha foliage, warm rice paper & misty drift.
     */
    fun forest(): NexoPalette = NexoPalette(
        bg = Color(0xFF131E18),
        panel = Color(0xFF1C2C23),
        dark = Color(0xFF09120D),
        border = Color(0xFF42664F),
        primary = Color(0xFF86C792),
        primaryBright = Color(0xFFB5E6BE),
        primaryDark = Color(0xFF3E7A4B),
        onPrimary = Color(0xFF0A170E),
        secondary = Color(0xFFB8A97C),
        secondaryBright = Color(0xFFDDD1A8),
        secondaryDark = Color(0xFF6E6240),
        onSecondary = Color(0xFF18150C),
        danger = Color(0xFFE07160),
        dangerBorder = Color(0xFFFFA99B),
        dangerDark = Color(0xFF8F392C),
        onDanger = Color(0xFFFFF5F3),
        success = Color(0xFF72D187),
        successBorder = Color(0xFFA8EBB7),
        successDark = Color(0xFF318044),
        onSuccess = Color(0xFF0A1B0E),
        textPrimary = Color(0xFFEAE6D7),
        textMuted = Color(0xFF9EB5A3),
        disabledContainer = Color(0xFF304437),
        skyDayTop = Color(0xFF2E4A39),
        skyDayBottom = Color(0xFF7D9E7C),
        mountainFar = Color(0xFF456950),
        mountainNear = Color(0xFF2A4733),
        groundTop = Color(0xFF7CB272),
        groundFill = Color(0xFF3A5C3B),
        cloudColor = Color(0xFFEAE6D7),
        celestialColor = Color(0xFFF6E7B4),
        heartFilled = Color(0xFFE07160),
        heartEmpty = Color(0xFF3D5645),
        particleColor = Color(0xFFEAE6D7),
        isMonochrome = false,
        isLight = false,
        weatherEffect = WeatherEffect.MIST
    )

    /**
     * 5. Neon Grid: Deep cyber obsidian, electric mint & neon magenta horizon streaks.
     */
    fun sunset(): NexoPalette = NexoPalette(
        bg = Color(0xFF0B0914),
        panel = Color(0xFF151226),
        dark = Color(0xFF05040A),
        border = Color(0xFF3F3166),
        primary = Color(0xFF00F5D4),
        primaryBright = Color(0xFF88FFEE),
        primaryDark = Color(0xFF009B86),
        onPrimary = Color(0xFF041A16),
        secondary = Color(0xFFFF4D8D),
        secondaryBright = Color(0xFFFF8DB6),
        secondaryDark = Color(0xFFA61C50),
        onSecondary = Color(0xFFFFF2F7),
        danger = Color(0xFFFF4D6D),
        dangerBorder = Color(0xFFFF96AA),
        dangerDark = Color(0xFFA81D37),
        onDanger = Color(0xFFFFF2F5),
        success = Color(0xFF00F5D4),
        successBorder = Color(0xFF88FFEE),
        successDark = Color(0xFF008F7B),
        onSuccess = Color(0xFF041A16),
        textPrimary = Color(0xFFF4F1FF),
        textMuted = Color(0xFFA79EC8),
        disabledContainer = Color(0xFF2A2347),
        skyDayTop = Color(0xFF0D0A1C),
        skyDayBottom = Color(0xFF2C174A),
        mountainFar = Color(0xFF2E1E59),
        mountainNear = Color(0xFF191136),
        groundTop = Color(0xFF00F5D4),
        groundFill = Color(0xFF120C28),
        cloudColor = Color(0xFFFF4D8D).copy(alpha = 0.35f),
        celestialColor = Color(0xFFFF5E97),
        heartFilled = Color(0xFFFF4D8D),
        heartEmpty = Color(0xFF342A54),
        particleColor = Color(0xFF00F5D4),
        isMonochrome = false,
        isLight = false,
        weatherEffect = WeatherEffect.NEON_STREAKS
    )

    /**
     * 6. Custom Studio: Auto-adapts light/dark UI surfaces, readable ink, and world palette from 4 user colors.
     */
    fun custom(cfg: CustomThemeColors): NexoPalette {
        val bg = Color(cfg.backgroundHex).copy(alpha = 1f)
        val panel = Color(cfg.surfaceHex).copy(alpha = 1f)
        val primary = Color(cfg.primaryHex).copy(alpha = 1f)
        val sky = Color(cfg.skyHex).copy(alpha = 1f)
        val isLight = bg.luminance() > 0.48f
        val bgDark = blendColors(bg, Color.Black, if (isLight) 0.25f else 0.55f)
        val panelIsLight = panel.luminance() > 0.48f
        val textPrimary = if (panelIsLight) Color(0xFF15151A) else Color(0xFFF4F4F8)
        val textMuted = if (panelIsLight) Color(0xFF5A5A66) else Color(0xFFAAB0C2)
        val border = blendColors(panel, primary, 0.35f)
        val primaryBright = blendColors(primary, Color.White, 0.34f)
        val primaryDark = blendColors(primary, Color.Black, 0.42f)
        val onPrimary = if (primary.luminance() > 0.44f) Color(0xFF121216) else Color(0xFFF7F7FA)
        val secondary = blendColors(sky, primary, 0.3f)
        val onSecondary = if (secondary.luminance() > 0.44f) Color(0xFF121216) else Color(0xFFF7F7FA)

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
            disabledContainer = blendColors(panel, textMuted, 0.22f),
            skyDayTop = blendColors(sky, Color.Black, 0.14f),
            skyDayBottom = blendColors(sky, Color.White, 0.2f),
            mountainFar = blendColors(sky, bg, 0.42f),
            mountainNear = blendColors(sky, bg, 0.68f),
            groundTop = blendColors(primary, panel, 0.3f),
            groundFill = blendColors(primary, bgDark, 0.62f),
            cloudColor = if (sky.luminance() > 0.55f) Color(0xFFFFFFFF) else Color(0xFFF4F6FA),
            celestialColor = primaryBright,
            heartFilled = Color(0xFFE66B60),
            heartEmpty = blendColors(panel, textMuted, 0.32f),
            particleColor = textPrimary,
            isMonochrome = false,
            isLight = isLight,
            weatherEffect = WeatherEffect.NONE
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
