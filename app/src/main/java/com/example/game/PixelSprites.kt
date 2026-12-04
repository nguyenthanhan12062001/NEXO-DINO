package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.BackgroundTheme
import com.example.data.DinoSkin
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
                skyTop = Color(0xFF1A1A1F),
                skyBottom = Color(0xFF42424B),
                mountainFar = Color(0xFF34343B),
                mountainNear = Color(0xFF232328),
                groundTop = appPalette.groundTop,
                groundFill = appPalette.groundFill,
                cloudColor = appPalette.cloudColor.copy(alpha = 0.72f),
                celestialColor = appPalette.celestialColor,
                pebbleColor = appPalette.dark,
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
            DesertPalette(
                skyTop = Color(0xFF0E0E11),
                skyBottom = Color(0xFF1E1E24),
                mountainFar = Color(0xFF28282F),
                mountainNear = Color(0xFF17171B),
                groundTop = Color(0xFF6C6C75),
                groundFill = Color(0xFF3C3C44),
                cloudColor = appPalette.cloudColor.copy(alpha = 0.28f),
                celestialColor = appPalette.celestialColor,
                pebbleColor = appPalette.dark,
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
                // Iconic Chrome-Dino-inspired Day -> Dusk -> Starry Night -> Dawn cycle every 900 pts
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
        dimOverlayAlpha: Float = 0f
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
        val sunY = groundY * 0.22f
        val px = (sunSize / 8f).coerceAtLeast(3f)
        drawRect(palette.celestialColor.copy(alpha = 0.22f), Offset(sunX - px, sunY - px), Size(sunSize + px * 2, sunSize + px * 2))
        drawRect(palette.celestialColor, Offset(sunX, sunY), Size(sunSize, sunSize))

        if (palette.isNight) {
            val starSize = (px * 0.55f).coerceAtLeast(2f)
            val starCoords = floatArrayOf(0.12f, 0.16f, 0.28f, 0.10f, 0.44f, 0.22f, 0.59f, 0.13f, 0.90f, 0.18f, 0.68f, 0.31f)
            for (i in starCoords.indices step 2) {
                drawRect(palette.celestialColor, Offset(size.width * starCoords[i], groundY * starCoords[i + 1]), Size(starSize, starSize))
            }
        }

        val cloudUnit = (size.height * 0.028f).coerceAtLeast(4f)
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

        val groundH = size.height - groundY
        val lipH = (groundH * 0.16f).coerceIn(6f, 16f)
        drawRect(palette.groundFill, Offset(0f, groundY), Size(size.width, groundH))
        drawRect(palette.groundTop, Offset(0f, groundY), Size(size.width, lipH))
        drawRect(palette.pebbleColor.copy(alpha = 0.55f), Offset(0f, groundY), Size(size.width, 3f))

        val tileStep = 64f
        val scrollPx = (groundOffsetRatio * size.width) % tileStep
        var gx = -scrollPx
        var idx = 0
        while (gx < size.width + tileStep) {
            val pebbleY = groundY + lipH + ((idx * 17) % 24) + 6f
            if (pebbleY < size.height - 6f) {
                val pw = if (idx % 2 == 0) 10f else 6f
                drawRect(palette.pebbleColor.copy(alpha = 0.32f), Offset(gx, pebbleY), Size(pw, 4f))
            }
            gx += tileStep
            idx++
        }

        if (dimOverlayAlpha > 0f) {
            drawRect(palette.pebbleColor.copy(alpha = dimOverlayAlpha), Offset.Zero, size)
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
     * across all 7 gameplay states: Idle, Running, Jumping, Falling, Landing, Ducking, Dead.
     * When [monochrome] is true (Classic default theme), forces pure black/white/grayscale tones
     * synced with the monochrome interface.
     */
    fun DrawScope.drawDino(
        x: Float,
        bottomY: Float,
        pixelSize: Float,
        skin: DinoSkin,
        pose: DinoPose,
        isBlinking: Boolean = false,
        alpha: Float = 1f,
        monochrome: Boolean = false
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
            if (skin.id == "classic_sand") {
                outlineColor = Color(0xFF070708).copy(alpha = alpha)
                bodyColor = Color(0xFFECECF0).copy(alpha = alpha)
                bellyColor = Color(0xFFB8B8C2).copy(alpha = alpha)
                accentColor = Color(0xFF7D7D87).copy(alpha = alpha)
            } else {
                outlineColor = toMonochrome(Color(skin.outlineHex), floor = 0.03f, ceil = 0.14f).copy(alpha = alpha)
                bodyColor = toMonochrome(Color(skin.bodyHex), floor = 0.62f, ceil = 0.94f).copy(alpha = alpha)
                bellyColor = toMonochrome(Color(skin.bellyHex), floor = 0.35f, ceil = 0.85f).copy(alpha = alpha)
                accentColor = toMonochrome(Color(skin.accentHex), floor = 0.25f, ceil = 0.62f).copy(alpha = alpha)
            }
            eyeWhite = Color(0xFFFFFFFF).copy(alpha = alpha)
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
        monochrome: Boolean = false
    ) {
        when (kind) {
            ObstacleKind.CACTUS_SMALL, ObstacleKind.CACTUS_TALL -> {
                drawCactusColumn(x, bottomY, width, height, monochrome)
            }
            ObstacleKind.CACTUS_CLUSTER -> {
                val w1 = width * 0.44f
                drawCactusColumn(x, bottomY, w1, height * 0.95f, monochrome)
                drawCactusColumn(x + width * 0.52f, bottomY, w1, height * 0.78f, monochrome)
            }
            ObstacleKind.PTERO_LOW, ObstacleKind.PTERO_MID, ObstacleKind.PTERO_HIGH -> {
                drawPterodactyl(x, bottomY - height, width, height, wingPhase, monochrome)
            }
        }
    }

    private fun DrawScope.drawCactusColumn(x: Float, bottomY: Float, w: Float, h: Float, monochrome: Boolean) {
        val trunkDark = if (monochrome) Color(0xFF0A0A0D) else NexoColors.CactusDark
        val trunkFill = if (monochrome) Color(0xFFD0D0D8) else NexoColors.CactusGreen
        val highlight = if (monochrome) Color(0xFFF2F2F6).copy(alpha = 0.65f) else NexoColors.SandyGoldBright.copy(alpha = 0.5f)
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

    private fun DrawScope.drawPterodactyl(x: Float, topY: Float, w: Float, h: Float, wingPhase: Float, monochrome: Boolean) {
        val wingUp = (wingPhase.toInt() % 2 == 0)
        val u = w / 16f
        val v = h / 11f
        val bodyColor = if (monochrome) Color(0xFFE0E0E6) else NexoColors.CoralRed
        val beakColor = if (monochrome) Color(0xFFB4B4BE) else NexoColors.SandyGold
        val darkColor = if (monochrome) Color(0xFF0A0A0D) else NexoColors.IndigoDark
        val eyeColor = if (monochrome) Color(0xFFFFFFFF) else NexoColors.CreamWhite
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
        val highlight = if (filled) NexoColors.CreamWhite.copy(alpha = 0.75f) else Color.Transparent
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
