package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.BackgroundTheme
import com.example.data.DinoAccessory
import com.example.data.DinoSkin
import com.example.data.WeatherEffect
import com.example.ui.theme.NexoColors
import com.example.ui.theme.NexoPalette
import com.example.ui.theme.NexoThemePalettes

enum class DinoPose {
    IDLE,
    RUN_1,
    RUN_2,
    JUMP,
    FALL,
    LAND,
    DUCK_1,
    DUCK_2,
    DEAD
}

/**
 * Crisp grid-aligned 2D Pixel Art renderer for Chrome-inspired Nexo Dino T-Rex sprites,
 * obstacles, HUD hearts, and parallax desert environment.
 * Pre-compiles sprite rows into horizontal merged spans at initialization for zero per-frame allocations.
 */
object PixelSprites {

    const val STAND_GRID_WIDTH = 22
    const val STAND_GRID_HEIGHT = 24
    const val DUCK_GRID_WIDTH = 28
    const val DUCK_GRID_HEIGHT = 14

    internal enum class PixelRole { OUTLINE, BODY, BELLY, ACCENT, EYE_WHITE, EYE_PUPIL }

    internal data class PixelSpan(
        val row: Int,
        val startCol: Int,
        val length: Int,
        val role: PixelRole
    )

    internal class CompiledSprite(
        val width: Int,
        val height: Int,
        val rawRows: List<String>
    ) {
        val spans: List<PixelSpan> = buildList {
            for (r in rawRows.indices) {
                val line = rawRows[r]
                var c = 0
                while (c < line.length) {
                    val ch = line[c]
                    val role = when (ch) {
                        'O' -> PixelRole.OUTLINE
                        '#' -> PixelRole.BODY
                        'L' -> PixelRole.BELLY
                        'A' -> PixelRole.ACCENT
                        'W' -> PixelRole.EYE_WHITE
                        'E' -> PixelRole.EYE_PUPIL
                        else -> null
                    }
                    if (role == null) {
                        c++
                    } else {
                        val start = c
                        while (c < line.length && line[c] == ch) c++
                        add(PixelSpan(row = r, startCol = start, length = c - start, role = role))
                    }
                }
            }
        }
    }

    private val UPPER_BODY_OPEN_EYE = listOf(
        "...........OOOOOOOOO..",
        "..........O#########O.",
        "..........O##WE#####O.",
        "..........O#########O.",
        "..........O#########O.",
        "..........O#########O.",
        "..........O####OOOOOO.",
        "..........O#####LLO...",
        "..........O####OOOO...",
        "O........O#####AO.....",
        "OO......O#######OO....",
        "O#O....O#######L#OO...",
        "O#AO..O########L###O..",
        "O###OO#########LLO#O..",
        "O#############LLLOO...",
        ".O###########LLLO.....",
        "..O##########LLLO.....",
        "...O#########LLO......"
    )

    private val UPPER_BODY_BLINK = UPPER_BODY_OPEN_EYE.mapIndexed { idx, row ->
        if (idx == 2) "..........O##OO#####O." else row
    }

    private val IDLE_LEGS = listOf(
        "....O###OO##OO........",
        "....O##O..O##O........",
        "....O#O...O#O.........",
        "....O#O...O#O.........",
        "....O##O..O##O........",
        "....OOOO..OOOO........"
    )

    private val RUN_1_LEGS = listOf(
        "....O###OO##OO........",
        "....O##O..O##O........",
        "....O#O...O###O.......",
        "....O#O...OOOOO.......",
        "....O##O..............",
        "....OOOO.............."
    )

    private val RUN_2_LEGS = listOf(
        "....O###OO##OO........",
        "....O##O..O##O........",
        "....O###O.O#O.........",
        "....OOOOO.O#O.........",
        "..........O##O........",
        "..........OOOO........"
    )

    private val JUMP_LEGS = listOf(
        "....O###OO###O........",
        "....O##O..O###O.......",
        "...O##O...OOOOO.......",
        "...O##O...............",
        "...OOOO...............",
        "......................"
    )

    private val FALL_UPPER = listOf(
        "...........OOOOOOOOO..",
        "..........O#########O.",
        "..........O##WE#####O.",
        "..........O#########O.",
        "..........O#########O.",
        "..........O#########O.",
        "..........O####OOOOOO.",
        "..........O#####LLO...",
        "O.........O####OOOO...",
        "OO.......O#####AO.....",
        "O#O.....O#######OO....",
        "O#AO...O#######L#OO...",
        "O###O.O########L###O..",
        ".O###OO########LLO#O..",
        "..O###########LLLOO...",
        "..O##########LLLO.....",
        "...O#########LLLO.....",
        "...O#########LLO......"
    )

    private val FALL_LEGS = listOf(
        "....O###OO##OO........",
        ".....O##O..O##O.......",
        ".....O#O...O#O........",
        "......O#O...O#O.......",
        "......O##O..O##O......",
        "......OOOO..OOOO......"
    )

    private val LAND_ROWS = listOf(
        "......................",
        "......................",
        "...........OOOOOOOOO..",
        "..........O#########O.",
        "..........O##WE#####O.",
        "..........O#########O.",
        "..........O#########O.",
        "..........O####OOOOOO.",
        "..........O#####LLO...",
        "..........O####OOOO...",
        "O........O#####AO.....",
        "OO......O#######OO....",
        "O#O....O#######L#OO...",
        "O#AO..O########L###O..",
        "O###OO#########LLO#O..",
        "O#############LLLOO...",
        ".O###########LLLLOO...",
        "..O##########LLLO.....",
        "...O####OO###OO.......",
        "...O##O....O##O.......",
        "...O##O....O##O.......",
        "....O#O.....O#O.......",
        "....O##O....O##O......",
        "....OOOO....OOOO......"
    )

    private val DEAD_UPPER = listOf(
        "...........OOOOOOOOO..",
        "..........O#########O.",
        "..........O#WWW#####O.",
        "..........O#WEW#####O.",
        "..........O#WWW#####O.",
        "..........O#########O.",
        "..........O####OOOOOO.",
        "..........O###OOOOO...",
        "..........O######O....",
        "O........O#####AO.....",
        "OO......O#######OO....",
        "O#O....O#######L#OO...",
        "O#AO..O########L###O..",
        "O###OO#########LLO#O..",
        "O#############LLLOO...",
        ".O###########LLLO.....",
        "..O##########LLLO.....",
        "...O#########LLO......"
    )

    private val DUCK_UPPER = listOf(
        ".................OOOOOOOOO..",
        "O...............O#########O.",
        "OO......OOOOOOO##WE#######O.",
        "O#O...OO##################O.",
        "O#AO.O####################O.",
        "O###O################OOOOOO.",
        ".O#################LLLL#O...",
        "..O###############LLLOOO....",
        "...O###########LLLO##O......",
        "....O#########LLLOOO#O......",
        ".....O###OO##OOOO..OO......."
    )

    private val DUCK_1_LEGS = listOf(
        "......O#O..O###O............",
        "......O##O.OOOOO............",
        "......OOOO.................."
    )

    private val DUCK_2_LEGS = listOf(
        "......O###OO#O..............",
        "......OOOOOO##O.............",
        "...........OOOO............."
    )

    internal val spriteIdle = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, UPPER_BODY_OPEN_EYE + IDLE_LEGS)
    internal val spriteIdleBlink = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, UPPER_BODY_BLINK + IDLE_LEGS)
    internal val spriteRun1 = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, UPPER_BODY_OPEN_EYE + RUN_1_LEGS)
    internal val spriteRun2 = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, UPPER_BODY_OPEN_EYE + RUN_2_LEGS)
    internal val spriteJump = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, UPPER_BODY_OPEN_EYE + JUMP_LEGS)
    internal val spriteFall = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, FALL_UPPER + FALL_LEGS)
    internal val spriteLand = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, LAND_ROWS)
    internal val spriteDead = CompiledSprite(STAND_GRID_WIDTH, STAND_GRID_HEIGHT, DEAD_UPPER + IDLE_LEGS)
    internal val spriteDuck1 = CompiledSprite(DUCK_GRID_WIDTH, DUCK_GRID_HEIGHT, DUCK_UPPER + DUCK_1_LEGS)
    internal val spriteDuck2 = CompiledSprite(DUCK_GRID_WIDTH, DUCK_GRID_HEIGHT, DUCK_UPPER + DUCK_2_LEGS)

    internal val allPoseSprites: List<CompiledSprite> = listOf(
        spriteIdle, spriteIdleBlink, spriteRun1, spriteRun2,
        spriteJump, spriteFall, spriteLand, spriteDead,
        spriteDuck1, spriteDuck2
    )

    data class DesertPalette(
        val skyTop: Color,
        val skyBottom: Color,
        val mountainFar: Color,
        val mountainNear: Color,
        val groundTop: Color,
        val groundFill: Color,
        val cloudColor: Color,
        val celestialColor: Color,
        val pebbleColor: Color,
        val isNight: Boolean
    )

    fun paletteFor(
        theme: BackgroundTheme,
        score: Int,
        appPalette: NexoPalette = NexoThemePalettes.classic()
    ): DesertPalette {
        val dayPalette = DesertPalette(
            skyTop = appPalette.skyDayTop,
            skyBottom = appPalette.skyDayBottom,
            mountainFar = appPalette.mountainFar,
            mountainNear = appPalette.mountainNear,
            groundTop = appPalette.groundTop,
            groundFill = appPalette.groundFill,
            cloudColor = appPalette.cloudColor,
            celestialColor = appPalette.celestialColor,
            pebbleColor = appPalette.dark,
            isNight = false
        )
        val sunsetPalette = if (appPalette.isMonochrome) {
            DesertPalette(
                skyTop = Color(0xFF424249),
                skyBottom = Color(0xFF9C9CA4),
                mountainFar = Color(0xFF6B6B74),
                mountainNear = Color(0xFF4F4F58),
                groundTop = Color(0xFF28282D),
                groundFill = Color(0xFF707078),
                cloudColor = Color(0xFFE0E0E6).copy(alpha = 0.65f),
                celestialColor = Color(0xFFF5F5F7),
                pebbleColor = Color(0xFF141418),
                isNight = false
            )
        } else {
            DesertPalette(
                skyTop = NexoThemePalettes.blendColors(appPalette.bg, Color(0xFF4A2B69), 0.55f),
                skyBottom = NexoThemePalettes.blendColors(appPalette.primary, Color(0xFFE66B60), 0.5f),
                mountainFar = NexoThemePalettes.blendColors(appPalette.mountainFar, Color(0xFF6B4268), 0.45f),
                mountainNear = NexoThemePalettes.blendColors(appPalette.mountainNear, Color(0xFF3E294D), 0.45f),
                groundTop = appPalette.groundTop,
                groundFill = appPalette.groundFill,
                cloudColor = appPalette.primaryBright.copy(alpha = 0.72f),
                celestialColor = appPalette.celestialColor,
                pebbleColor = appPalette.dark,
                isNight = false
            )
        }
        val nightPalette = if (appPalette.isMonochrome) {
            // Chalk-on-Obsidian starry night matching Chrome Dino inverted night palette
            DesertPalette(
                skyTop = Color(0xFF0E0E12),
                skyBottom = Color(0xFF1C1C22),
                mountainFar = Color(0xFF2B2B33),
                mountainNear = Color(0xFF1A1A20),
                groundTop = Color(0xFFE2E2E8),
                groundFill = Color(0xFF222228),
                cloudColor = Color(0xFFEAEAEF).copy(alpha = 0.24f),
                celestialColor = Color(0xFFF5F5F7),
                pebbleColor = Color(0xFFD0D0D8),
                isNight = true
            )
        } else {
            DesertPalette(
                skyTop = NexoThemePalettes.blendColors(appPalette.dark, Color(0xFF121426), 0.45f),
                skyBottom = NexoThemePalettes.blendColors(appPalette.bg, appPalette.skyDayBottom, 0.25f),
                mountainFar = NexoThemePalettes.blendColors(appPalette.mountainFar, appPalette.bg, 0.45f),
                mountainNear = NexoThemePalettes.blendColors(appPalette.mountainNear, appPalette.dark, 0.5f),
                groundTop = NexoThemePalettes.blendColors(appPalette.groundTop, appPalette.bg, 0.35f),
                groundFill = NexoThemePalettes.blendColors(appPalette.groundFill, appPalette.dark, 0.45f),
                cloudColor = appPalette.cloudColor.copy(alpha = 0.28f),
                celestialColor = appPalette.celestialColor,
                pebbleColor = appPalette.dark,
                isNight = true
            )
        }

        return when (theme) {
            BackgroundTheme.DESERT_DAY -> dayPalette
            BackgroundTheme.SUNSET_CANYON -> sunsetPalette
            BackgroundTheme.STARRY_DUNES -> nightPalette
            BackgroundTheme.AUTO_CYCLE -> {
                // Smooth Day -> Dusk -> Starry Night -> Dawn cycle every 900 pts
                val cycle = score % 900
                when {
                    cycle < 350 -> dayPalette
                    cycle < 450 -> lerpDesertPalette(dayPalette, sunsetPalette, (cycle - 350) / 100f, nightFlag = false)
                    cycle < 520 -> lerpDesertPalette(sunsetPalette, nightPalette, (cycle - 450) / 70f, nightFlag = cycle >= 485)
                    cycle < 820 -> nightPalette
                    else -> lerpDesertPalette(nightPalette, dayPalette, (cycle - 820) / 80f, nightFlag = cycle < 860)
                }
            }
        }
    }

    private fun lerpDesertPalette(a: DesertPalette, b: DesertPalette, t: Float, nightFlag: Boolean): DesertPalette {
        val k = t.coerceIn(0f, 1f)
        return DesertPalette(
            skyTop = lerpColor(a.skyTop, b.skyTop, k),
            skyBottom = lerpColor(a.skyBottom, b.skyBottom, k),
            mountainFar = lerpColor(a.mountainFar, b.mountainFar, k),
            mountainNear = lerpColor(a.mountainNear, b.mountainNear, k),
            groundTop = lerpColor(a.groundTop, b.groundTop, k),
            groundFill = lerpColor(a.groundFill, b.groundFill, k),
            cloudColor = lerpColor(a.cloudColor, b.cloudColor, k).copy(alpha = a.cloudColor.alpha + (b.cloudColor.alpha - a.cloudColor.alpha) * k),
            celestialColor = lerpColor(a.celestialColor, b.celestialColor, k),
            pebbleColor = lerpColor(a.pebbleColor, b.pebbleColor, k),
            isNight = nightFlag
        )
    }

    fun DrawScope.drawDesertEnvironment(
        palette: DesertPalette,
        groundY: Float,
        cloudOffsetRatio: Float,
        mountainOffsetRatio: Float,
        groundOffsetRatio: Float,
        dimOverlayAlpha: Float = 0f,
        weatherEffect: WeatherEffect = WeatherEffect.NONE,
        weatherPhase: Float = 0f
    ) {
        val bandCount = 5
        val bandH = groundY / bandCount
        for (i in 0 until bandCount) {
            val t = i.toFloat() / (bandCount - 1)
            val color = lerpColor(palette.skyTop, palette.skyBottom, t)
            drawRect(color = color, topLeft = Offset(0f, i * bandH), size = Size(size.width, bandH + 2f))
        }

        val sunSize = (size.height * 0.13f).coerceIn(28f, 68f)
        val sunX = size.width * 0.78f
        val sunY = groundY * 0.20f
        val px = (sunSize / 8f).coerceAtLeast(3f)
        drawRect(palette.celestialColor.copy(alpha = 0.16f), Offset(sunX - px, sunY - px), Size(sunSize + px * 2, sunSize + px * 2))
        drawRect(palette.celestialColor, Offset(sunX, sunY), Size(sunSize, sunSize))

        if (palette.isNight) {
            val starSize = (px * 0.55f).coerceAtLeast(2f)
            val starCoords = floatArrayOf(0.12f, 0.16f, 0.28f, 0.10f, 0.44f, 0.22f, 0.59f, 0.13f, 0.90f, 0.18f, 0.68f, 0.31f)
            for (i in starCoords.indices step 2) {
                drawRect(palette.celestialColor, Offset(size.width * starCoords[i], groundY * starCoords[i + 1]), Size(starSize, starSize))
            }
        }

        val cloudUnit = (size.height * 0.026f).coerceAtLeast(4f)
        for (i in 0..3) {
            val baseX = ((i * 0.29f - cloudOffsetRatio + 2f) % 1.25f - 0.15f) * size.width
            val baseY = groundY * (0.18f + (i % 2) * 0.13f)
            drawPixelCloud(baseX, baseY, cloudUnit, palette.cloudColor)
        }

        val mWidth = size.width * 0.34f
        for (i in -1..4) {
            val mx = i * mWidth - (mountainOffsetRatio * size.width) % mWidth
            val mh = groundY * (0.34f + (i and 1) * 0.10f)
            drawPixelMountain(mx, groundY, mWidth * 1.15f, mh, palette.mountainFar)
        }

        val nearW = size.width * 0.42f
        for (i in -1..3) {
            val nx = i * nearW - ((mountainOffsetRatio * 1.8f) * size.width) % nearW
            val nh = groundY * (0.19f + ((i + 1) and 1) * 0.06f)
            drawPixelMountain(nx, groundY, nearW * 0.9f, nh, palette.mountainNear)
        }

        // Subtle horizon grid glow for Neon Grid theme
        if (weatherEffect == WeatherEffect.NEON_STREAKS) {
            drawRect(palette.groundTop.copy(alpha = 0.22f), Offset(0f, groundY - 3f), Size(size.width, 6f))
        }

        val groundH = size.height - groundY
        val lipH = (groundH * 0.14f).coerceIn(4f, 12f)
        drawRect(palette.groundFill, Offset(0f, groundY), Size(size.width, groundH))
        drawRect(palette.groundTop, Offset(0f, groundY), Size(size.width, lipH))

        val tileStep = 64f
        val scrollPx = (groundOffsetRatio * size.width) % tileStep
        var gx = -scrollPx
        var idx = 0
        while (gx < size.width + tileStep) {
            val pebbleY = groundY + lipH + ((idx * 17) % 24) + 6f
            if (pebbleY < size.height - 6f) {
                val pw = if (idx % 2 == 0) 10f else 6f
                drawRect(palette.pebbleColor.copy(alpha = 0.28f), Offset(gx, pebbleY), Size(pw, 3.5f))
            }
            if (weatherEffect == WeatherEffect.NEON_STREAKS && idx % 2 == 0) {
                drawRect(palette.groundTop.copy(alpha = 0.18f), Offset(gx, groundY + lipH + 14f), Size(28f, 2f))
            }
            gx += tileStep
            idx++
        }

        // Theme-specific subtle atmospheric particles
        drawThemeWeather(weatherEffect, weatherPhase, palette, groundY)

        if (dimOverlayAlpha > 0f) {
            drawRect(palette.pebbleColor.copy(alpha = dimOverlayAlpha), Offset.Zero, size)
        }
    }

    private fun DrawScope.drawThemeWeather(
        effect: WeatherEffect,
        phase: Float,
        palette: DesertPalette,
        groundY: Float
    ) {
        when (effect) {
            WeatherEffect.NONE -> Unit
            WeatherEffect.SNOWFALL -> {
                for (i in 0 until 18) {
                    val sx = (((i * 0.083f) - phase * (0.14f + (i % 3) * 0.04f) + 4f) % 1.05f) * size.width
                    val sy = (((i * 0.137f) + phase * (0.22f + (i % 4) * 0.05f)) % 1f) * groundY
                    val sz = if (i % 3 == 0) 5f else 3.5f
                    drawRect(Color.White.copy(alpha = 0.55f), Offset(sx, sy), Size(sz, sz))
                }
            }
            WeatherEffect.SAND_DRIFT -> {
                for (i in 0 until 14) {
                    val sx = (((i * 0.11f) - phase * (0.55f + (i % 3) * 0.18f) + 12f) % 1.1f) * size.width
                    val sy = groundY - (8f + (i * 19) % 72)
                    drawRect(palette.celestialColor.copy(alpha = 0.28f), Offset(sx, sy), Size(10f + (i % 3) * 4f, 2.5f))
                }
            }
            WeatherEffect.MIST -> {
                for (i in 0 until 5) {
                    val mx = (((i * 0.26f) - phase * 0.07f + 8f) % 1.25f - 0.1f) * size.width
                    val my = groundY - 22f - (i % 3) * 18f
                    drawRect(palette.cloudColor.copy(alpha = 0.14f), Offset(mx, my), Size(size.width * 0.18f, 6f))
                }
            }
            WeatherEffect.NEON_STREAKS -> {
                for (i in 0 until 10) {
                    val sx = (((i * 0.15f) - phase * (0.75f + (i % 2) * 0.25f) + 15f) % 1.15f) * size.width
                    val sy = groundY * (0.28f + (i * 0.07f) % 0.65f)
                    val len = 24f + (i % 3) * 18f
                    drawRect(palette.groundTop.copy(alpha = 0.30f), Offset(sx, sy), Size(len, 2.5f))
                }
            }
        }
    }

    private fun DrawScope.drawPixelCloud(x: Float, y: Float, u: Float, color: Color) {
        drawRect(color, Offset(x, y + u), Size(u * 9, u * 2))
        drawRect(color, Offset(x + u, y), Size(u * 6, u))
        drawRect(color, Offset(x + u * 2, y - u * 0.8f), Size(u * 3, u))
    }

    private fun DrawScope.drawPixelMountain(x: Float, groundY: Float, width: Float, height: Float, color: Color) {
        val steps = 5
        val stepH = height / steps
        for (s in 0 until steps) {
            val ratio = (s + 1).toFloat() / steps
            val w = width * ratio
            val lx = x + (width - w) * 0.5f
            val ty = groundY - height + s * stepH
            drawRect(color, Offset(lx, ty), Size(w, stepH + 1f))
        }
    }

    /**
     * Draws a crisp Chrome-Dino-proportioned T-Rex using unified baseline anchoring (bottomY)
     * across all 7 gameplay states AND distinct per-skin pixel accessories.
     * Adapts Ink & Paper monochrome smoothly between light paper day and chalk night.
     */
    fun DrawScope.drawDino(
        x: Float,
        bottomY: Float,
        pixelSize: Float,
        skin: DinoSkin,
        pose: DinoPose,
        isBlinking: Boolean = false,
        alpha: Float = 1f,
        monochrome: Boolean = false,
        isNight: Boolean = false
    ) {
        val sprite = when (pose) {
            DinoPose.IDLE -> if (isBlinking) spriteIdleBlink else spriteIdle
            DinoPose.RUN_1 -> spriteRun1
            DinoPose.RUN_2 -> spriteRun2
            DinoPose.JUMP -> spriteJump
            DinoPose.FALL -> spriteFall
            DinoPose.LAND -> spriteLand
            DinoPose.DUCK_1 -> spriteDuck1
            DinoPose.DUCK_2 -> spriteDuck2
            DinoPose.DEAD -> spriteDead
        }

        val outlineColor: Color
        val bodyColor: Color
        val bellyColor: Color
        val accentColor: Color
        val eyeWhite: Color
        if (monochrome) {
            if (!isNight) {
                // Light Ink & Paper day: charcoal ink silhouette on warm ivory paper
                if (skin.id == "classic_sand") {
                    outlineColor = Color(0xFF141418).copy(alpha = alpha)
                    bodyColor = Color(0xFF28282E).copy(alpha = alpha)
                    bellyColor = Color(0xFF565660).copy(alpha = alpha)
                    accentColor = Color(0xFF7C7C86).copy(alpha = alpha)
                } else {
                    outlineColor = Color(0xFF121216).copy(alpha = alpha)
                    bodyColor = toMonochrome(Color(skin.bodyHex), floor = 0.16f, ceil = 0.52f).copy(alpha = alpha)
                    bellyColor = toMonochrome(Color(skin.bellyHex), floor = 0.42f, ceil = 0.80f).copy(alpha = alpha)
                    accentColor = toMonochrome(Color(skin.accentHex), floor = 0.28f, ceil = 0.65f).copy(alpha = alpha)
                }
                eyeWhite = Color(0xFFF6F5F0).copy(alpha = alpha)
            } else {
                // Starry Chalk Night: bright chalk white silhouette on obsidian sky
                if (skin.id == "classic_sand") {
                    outlineColor = Color(0xFF0A0A0E).copy(alpha = alpha)
                    bodyColor = Color(0xFFEEEEF2).copy(alpha = alpha)
                    bellyColor = Color(0xFFB8B8C2).copy(alpha = alpha)
                    accentColor = Color(0xFF82828C).copy(alpha = alpha)
                } else {
                    outlineColor = toMonochrome(Color(skin.outlineHex), floor = 0.03f, ceil = 0.14f).copy(alpha = alpha)
                    bodyColor = toMonochrome(Color(skin.bodyHex), floor = 0.65f, ceil = 0.94f).copy(alpha = alpha)
                    bellyColor = toMonochrome(Color(skin.bellyHex), floor = 0.40f, ceil = 0.85f).copy(alpha = alpha)
                    accentColor = toMonochrome(Color(skin.accentHex), floor = 0.25f, ceil = 0.62f).copy(alpha = alpha)
                }
                eyeWhite = Color(0xFFFFFFFF).copy(alpha = alpha)
            }
        } else {
            outlineColor = Color(skin.outlineHex).copy(alpha = alpha)
            bodyColor = Color(skin.bodyHex).copy(alpha = alpha)
            bellyColor = Color(skin.bellyHex).copy(alpha = alpha)
            accentColor = Color(skin.accentHex).copy(alpha = alpha)
            eyeWhite = NexoColors.CreamWhite.copy(alpha = alpha)
        }

        val originX = x
        val originY = bottomY - sprite.height * pixelSize

        for (span in sprite.spans) {
            val color = when (span.role) {
                PixelRole.OUTLINE -> outlineColor
                PixelRole.BODY -> bodyColor
                PixelRole.BELLY -> bellyColor
                PixelRole.ACCENT -> accentColor
                PixelRole.EYE_WHITE -> eyeWhite
                PixelRole.EYE_PUPIL -> outlineColor
            }
            drawRect(
                color = color,
                topLeft = Offset(originX + span.startCol * pixelSize, originY + span.row * pixelSize),
                size = Size(span.length * pixelSize + 0.35f, pixelSize + 0.35f)
            )
        }

        drawDinoAccessory(
            accessory = skin.accessory,
            pose = pose,
            originX = originX,
            originY = originY,
            p = pixelSize,
            accent = accentColor,
            outline = outlineColor,
            belly = bellyColor
        )
    }

    private fun DrawScope.drawDinoAccessory(
        accessory: DinoAccessory,
        pose: DinoPose,
        originX: Float,
        originY: Float,
        p: Float,
        accent: Color,
        outline: Color,
        belly: Color
    ) {
        if (accessory == DinoAccessory.NONE) return
        val isDuck = pose == DinoPose.DUCK_1 || pose == DinoPose.DUCK_2
        val isStrideAlt = pose == DinoPose.RUN_2 || pose == DinoPose.DUCK_2 || pose == DinoPose.JUMP
        val rowShift = when (pose) {
            DinoPose.LAND -> 2f
            else -> 0f
        }
        val headX = if (isDuck) 17f else 11f
        val browY = (if (isDuck) 1f else 1f) + rowShift
        val flutterY = if (isStrideAlt) -0.5f else 0.5f

        when (accessory) {
            DinoAccessory.NONE -> Unit
            DinoAccessory.BANDANA -> {
                // Crisp headband across brow + trailing double bandana tails
                drawRect(accent, Offset(originX + headX * p, originY + browY * p), Size(9f * p, p * 1.15f))
                val tailX = originX + (headX - 2.4f) * p
                val tailY = originY + (browY + flutterY) * p
                drawRect(outline, Offset(tailX - 0.3f * p, tailY - 0.2f * p), Size(2.7f * p, 1.4f * p))
                drawRect(accent, Offset(tailX, tailY), Size(2.3f * p, p))
                drawRect(accent, Offset(tailX - 0.8f * p, tailY + 1.1f * p), Size(2.0f * p, 0.9f * p))
            }
            DinoAccessory.EXPLORER -> {
                // Explorer brimmed cap + amber goggles on brow + compact trail pack
                val brimColor = accent
                drawRect(outline, Offset(originX + (headX - 1f) * p, originY + (browY - 1.2f) * p), Size(11f * p, 1.4f * p))
                drawRect(brimColor, Offset(originX + headX * p, originY + (browY - 1.0f) * p), Size(10.5f * p, p))
                drawRect(belly, Offset(originX + (headX + 2f) * p, originY + (browY + 0.1f) * p), Size(3.2f * p, p))
                if (!isDuck) {
                    drawRect(outline, Offset(originX + 6f * p, originY + (9f + rowShift) * p), Size(3.5f * p, 4.5f * p))
                    drawRect(brimColor, Offset(originX + 6.5f * p, originY + (9.5f + rowShift) * p), Size(2.5f * p, 3.5f * p))
                }
            }
            DinoAccessory.ROYAL_CROWN -> {
                // 3-point royal crown on skull + trailing royal shoulder mantle
                val crownBaseY = originY + (browY - 2.3f) * p
                val crownX = originX + (headX + 1.5f) * p
                drawRect(outline, Offset(crownX - 0.3f * p, crownBaseY + 0.9f * p), Size(6.6f * p, 1.4f * p))
                drawRect(accent, Offset(crownX, crownBaseY + p), Size(6f * p, p))
                drawRect(accent, Offset(crownX, crownBaseY), Size(1.3f * p, p))
                drawRect(accent, Offset(crownX + 2.35f * p, crownBaseY - 0.3f * p), Size(1.3f * p, 1.3f * p))
                drawRect(accent, Offset(crownX + 4.7f * p, crownBaseY), Size(1.3f * p, p))
                if (!isDuck) {
                    drawRect(accent, Offset(originX + (5.5f + if (isStrideAlt) -0.8f else 0f) * p, originY + (10f + rowShift + flutterY) * p), Size(3.8f * p, 2.5f * p))
                }
            }
            DinoAccessory.CYBER_VISOR -> {
                // Glowing neon visor across eye + digital spine nodes
                val eyeRow = (if (isDuck) 2f else 2f) + rowShift
                val visorX = originX + (headX + 1.6f) * p
                drawRect(accent.copy(alpha = 0.35f), Offset(visorX - 0.4f * p, originY + (eyeRow - 0.3f) * p), Size(6.8f * p, 1.6f * p))
                drawRect(accent, Offset(visorX, originY + eyeRow * p), Size(6.2f * p, p))
                if (!isDuck) {
                    drawRect(accent, Offset(originX + 7f * p, originY + (11f + rowShift) * p), Size(1.4f * p, p))
                    drawRect(accent, Offset(originX + 5f * p, originY + (13f + rowShift) * p), Size(1.4f * p, p))
                }
            }
            DinoAccessory.FOSSIL -> {
                // Skeletal ribs along torso & hollow eye socket highlight
                val ribColor = belly
                val ribStartX = if (isDuck) 8f else 7.5f
                val ribY = (if (isDuck) 4f else 11.5f) + rowShift
                for (r in 0..2) {
                    drawRect(ribColor, Offset(originX + (ribStartX + r * 2.2f) * p, originY + ribY * p), Size(1.1f * p, 3.2f * p))
                }
            }
        }
    }

    private fun toMonochrome(color: Color, floor: Float = 0f, ceil: Float = 1f): Color {
        val lum = (0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue).coerceIn(floor, ceil)
        return Color(red = lum, green = lum, blue = lum, alpha = color.alpha)
    }

    fun DrawScope.drawObstacle(
        kind: ObstacleKind,
        x: Float,
        bottomY: Float,
        width: Float,
        height: Float,
        wingPhase: Float,
        monochrome: Boolean = false,
        isNight: Boolean = false,
        appPalette: NexoPalette? = null
    ) {
        when (kind) {
            ObstacleKind.CACTUS_SMALL, ObstacleKind.CACTUS_TALL -> {
                drawCactusColumn(x, bottomY, width, height, monochrome, isNight, appPalette)
            }
            ObstacleKind.CACTUS_CLUSTER -> {
                val w1 = width * 0.44f
                drawCactusColumn(x, bottomY, w1, height * 0.95f, monochrome, isNight, appPalette)
                drawCactusColumn(x + width * 0.52f, bottomY, w1, height * 0.78f, monochrome, isNight, appPalette)
            }
            ObstacleKind.PTERO_LOW, ObstacleKind.PTERO_MID, ObstacleKind.PTERO_HIGH -> {
                drawPterodactyl(x, bottomY - height, width, height, wingPhase, monochrome, isNight, appPalette)
            }
        }
    }

    private fun DrawScope.drawCactusColumn(
        x: Float,
        bottomY: Float,
        w: Float,
        h: Float,
        monochrome: Boolean,
        isNight: Boolean,
        appPalette: NexoPalette?
    ) {
        val trunkDark: Color
        val trunkFill: Color
        val highlight: Color
        when {
            monochrome && !isNight -> {
                trunkDark = Color(0xFF141418)
                trunkFill = Color(0xFF2D2D34)
                highlight = Color(0xFF7C7C86).copy(alpha = 0.65f)
            }
            monochrome && isNight -> {
                trunkDark = Color(0xFF0A0A0D)
                trunkFill = Color(0xFFD6D6DE)
                highlight = Color(0xFFFFFFFF).copy(alpha = 0.65f)
            }
            appPalette?.weatherEffect == WeatherEffect.SNOWFALL -> {
                trunkDark = Color(0xFF102A42)
                trunkFill = Color(0xFF69CFE6)
                highlight = Color(0xFFE8FAFF).copy(alpha = 0.75f)
            }
            appPalette?.weatherEffect == WeatherEffect.NEON_STREAKS -> {
                trunkDark = Color(0xFF070414)
                trunkFill = Color(0xFF00D6BA)
                highlight = Color(0xFF9EFFEE).copy(alpha = 0.8f)
            }
            else -> {
                trunkDark = NexoColors.CactusDark
                trunkFill = NexoColors.CactusGreen
                highlight = NexoColors.SandyGoldBright.copy(alpha = 0.5f)
            }
        }

        val trunkW = w * 0.42f
        val trunkX = x + (w - trunkW) * 0.5f
        val topY = bottomY - h
        drawRect(trunkDark, Offset(trunkX - 2f, topY - 2f), Size(trunkW + 4f, h + 2f))
        drawRect(trunkFill, Offset(trunkX, topY), Size(trunkW, h))
        val armW = w * 0.28f
        val armH = h * 0.34f
        drawRect(trunkFill, Offset(x, topY + h * 0.28f), Size(armW + 4f, armH))
        drawRect(trunkFill, Offset(x, topY + h * 0.28f + armH - 6f), Size(trunkX - x + 2f, 6f))
        drawRect(trunkFill, Offset(x + w - armW, topY + h * 0.18f), Size(armW, armH))
        drawRect(trunkFill, Offset(trunkX + trunkW - 2f, topY + h * 0.18f + armH - 6f), Size(x + w - (trunkX + trunkW) + 2f, 6f))
        drawRect(highlight, Offset(trunkX + 3f, topY + 4f), Size(3f, h * 0.6f))
    }

    private fun DrawScope.drawPterodactyl(
        x: Float,
        topY: Float,
        w: Float,
        h: Float,
        wingPhase: Float,
        monochrome: Boolean,
        isNight: Boolean,
        appPalette: NexoPalette?
    ) {
        val wingUp = (wingPhase.toInt() % 2 == 0)
        val u = w / 16f
        val v = h / 11f
        val bodyColor: Color
        val beakColor: Color
        val darkColor: Color
        val eyeColor: Color
        when {
            monochrome && !isNight -> {
                bodyColor = Color(0xFF2B2B31)
                beakColor = Color(0xFF5C5C66)
                darkColor = Color(0xFF141418)
                eyeColor = Color(0xFFF4F3EF)
            }
            monochrome && isNight -> {
                bodyColor = Color(0xFFE4E4EC)
                beakColor = Color(0xFFB4B4BE)
                darkColor = Color(0xFF0A0A0D)
                eyeColor = Color(0xFFFFFFFF)
            }
            appPalette?.weatherEffect == WeatherEffect.NEON_STREAKS -> {
                bodyColor = Color(0xFFFF4D8D)
                beakColor = Color(0xFF00F5D4)
                darkColor = Color(0xFF0D0821)
                eyeColor = Color(0xFFFFFFFF)
            }
            else -> {
                bodyColor = NexoColors.CoralRed
                beakColor = NexoColors.SandyGold
                darkColor = NexoColors.IndigoDark
                eyeColor = NexoColors.CreamWhite
            }
        }
        // Head crest & pointed left-facing beak
        drawRect(darkColor, Offset(x + u * 3f, topY + v * 2f), Size(u * 4f, v * 2f))
        drawRect(bodyColor, Offset(x + u * 3.5f, topY + v * 2.5f), Size(u * 3f, v * 1.5f))
        drawRect(darkColor, Offset(x, topY + v * 4f), Size(u * 5f, v * 2.2f))
        drawRect(beakColor, Offset(x + u * 0.4f, topY + v * 4.3f), Size(u * 4.2f, v * 1.5f))
        drawRect(eyeColor, Offset(x + u * 3.5f, topY + v * 3.4f), Size(u * 0.9f, v * 0.9f))
        // Body & tail
        drawRect(darkColor, Offset(x + u * 4.5f, topY + v * 4.2f), Size(u * 7.5f, v * 3.2f))
        drawRect(bodyColor, Offset(x + u * 5f, topY + v * 4.6f), Size(u * 6.5f, v * 2.3f))
        drawRect(darkColor, Offset(x + u * 12f, topY + v * 5.2f), Size(u * 4f, v * 1.3f))
        // Flapping pixel wing
        if (wingUp) {
            drawRect(darkColor, Offset(x + u * 6.5f, topY), Size(u * 5f, v * 4.4f))
            drawRect(bodyColor, Offset(x + u * 7f, topY + v * 0.4f), Size(u * 4f, v * 3.8f))
        } else {
            drawRect(darkColor, Offset(x + u * 6.5f, topY + v * 7.2f), Size(u * 5f, v * 3.8f))
            drawRect(bodyColor, Offset(x + u * 7f, topY + v * 7.4f), Size(u * 4f, v * 3.1f))
        }
    }

    fun DrawScope.drawPixelHeart(
        x: Float,
        y: Float,
        sizePx: Float,
        filled: Boolean,
        filledColor: Color = NexoColors.CoralRed,
        emptyColor: Color = NexoColors.HeartLostGray,
        outlineColor: Color = NexoColors.IndigoDark
    ) {
        val fill = if (filled) filledColor else emptyColor
        val highlight = if (filled) Color.White.copy(alpha = 0.65f) else Color.Transparent
        val u = sizePx / 7f
        val rows = listOf(
            intArrayOf(0, 1, 1, 0, 1, 1, 0),
            intArrayOf(1, 1, 1, 1, 1, 1, 1),
            intArrayOf(1, 1, 1, 1, 1, 1, 1),
            intArrayOf(0, 1, 1, 1, 1, 1, 0),
            intArrayOf(0, 0, 1, 1, 1, 0, 0),
            intArrayOf(0, 0, 0, 1, 0, 0, 0)
        )
        for (r in rows.indices) {
            for (c in rows[r].indices) {
                if (rows[r][c] == 1) {
                    drawRect(outlineColor, Offset(x + c * u - 1f, y + r * u - 1f), Size(u + 2f, u + 2f))
                }
            }
        }
        for (r in rows.indices) {
            for (c in rows[r].indices) {
                if (rows[r][c] == 1) {
                    drawRect(fill, Offset(x + c * u, y + r * u), Size(u + 0.5f, u + 0.5f))
                }
            }
        }
        if (filled) {
            drawRect(highlight, Offset(x + u, y + u), Size(u, u))
        }
    }

    private fun lerpColor(a: Color, b: Color, t: Float): Color {
        val clamped = t.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * clamped,
            green = a.green + (b.green - a.green) * clamped,
            blue = a.blue + (b.blue - a.blue) * clamped,
            alpha = 1f
        )
    }
}
