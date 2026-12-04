package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.BackgroundTheme
import com.example.data.DinoSkin
import com.example.ui.theme.NexoColors

/**
 * Crisp grid-aligned 2D Pixel Art renderer for Nexo Dino characters, obstacles, HUD icons, and desert parallax.
 * Draws purely with integer-snapped rects (zero heavy per-frame allocations).
 */
object PixelSprites {

    data class DesertPalette(
        val skyTop: Color,
        val skyBottom: Color,
        val mountainFar: Color,
        val mountainNear: Color,
        val groundTop: Color,
        val groundFill: Color,
        val cloudColor: Color,
        val celestialColor: Color,
        val isNight: Boolean
    )

    fun paletteFor(theme: BackgroundTheme, score: Int): DesertPalette {
        val effective = when (theme) {
            BackgroundTheme.DESERT_DAY -> 0
            BackgroundTheme.SUNSET_CANYON -> 1
            BackgroundTheme.STARRY_DUNES -> 2
            BackgroundTheme.AUTO_CYCLE -> (score / 300) % 3
        }
        return when (effective) {
            1 -> DesertPalette(
                skyTop = Color(0xFF4A3666),
                skyBottom = Color(0xFFE66B60),
                mountainFar = Color(0xFF6B4268),
                mountainNear = Color(0xFF3E294D),
                groundTop = Color(0xFFD98754),
                groundFill = Color(0xFF9E5438),
                cloudColor = Color(0xFFF4BD68).copy(alpha = 0.72f),
                celestialColor = Color(0xFFFFD88A),
                isNight = false
            )
            2 -> DesertPalette(
                skyTop = Color(0xFF18172B),
                skyBottom = Color(0xFF25243D),
                mountainFar = Color(0xFF333159),
                mountainNear = Color(0xFF211F3A),
                groundTop = Color(0xFF9C7B52),
                groundFill = Color(0xFF6B5035),
                cloudColor = Color(0xFF829DEB).copy(alpha = 0.28f),
                celestialColor = Color(0xFFF5F0E5),
                isNight = true
            )
            else -> DesertPalette(
                skyTop = NexoColors.SkyBlue,
                skyBottom = Color(0xFFB5C7FA),
                mountainFar = NexoColors.DesertMountainFar,
                mountainNear = NexoColors.DesertMountain,
                groundTop = NexoColors.DesertSand,
                groundFill = NexoColors.DesertSandDark,
                cloudColor = NexoColors.CreamWhite,
                celestialColor = NexoColors.SandyGoldBright,
                isNight = false
            )
        }
    }

    fun DrawScope.drawDesertEnvironment(
        palette: DesertPalette,
        groundY: Float,
        cloudOffsetRatio: Float,
        mountainOffsetRatio: Float,
        groundOffsetRatio: Float,
        dimOverlayAlpha: Float = 0f
    ) {
        // Sky gradient bands (stepped pixel art style)
        val bandCount = 5
        val bandH = groundY / bandCount
        for (i in 0 until bandCount) {
            val t = i.toFloat() / (bandCount - 1)
            val color = lerpColor(palette.skyTop, palette.skyBottom, t)
            drawRect(color = color, topLeft = Offset(0f, i * bandH), size = Size(size.width, bandH + 2f))
        }

        // Sun / Moon pixel disc
        val sunSize = (size.height * 0.13f).coerceIn(28f, 68f)
        val sunX = size.width * 0.78f
        val sunY = groundY * 0.22f
        val px = (sunSize / 8f).coerceAtLeast(3f)
        drawRect(palette.celestialColor.copy(alpha = 0.25f), Offset(sunX - px, sunY - px), Size(sunSize + px * 2, sunSize + px * 2))
        drawRect(palette.celestialColor, Offset(sunX, sunY), Size(sunSize, sunSize))

        if (palette.isNight) {
            // Crisp static pixel stars
            val starSize = (px * 0.55f).coerceAtLeast(2f)
            val starCoords = floatArrayOf(0.12f, 0.16f, 0.28f, 0.10f, 0.44f, 0.22f, 0.59f, 0.13f, 0.90f, 0.18f, 0.68f, 0.31f)
            for (i in starCoords.indices step 2) {
                drawRect(NexoColors.CreamWhite, Offset(size.width * starCoords[i], groundY * starCoords[i + 1]), Size(starSize, starSize))
            }
        }

        // Drifting pixel clouds
        val cloudUnit = (size.height * 0.028f).coerceAtLeast(4f)
        for (i in 0..3) {
            val baseX = ((i * 0.29f - cloudOffsetRatio + 2f) % 1.25f - 0.15f) * size.width
            val baseY = groundY * (0.18f + (i % 2) * 0.13f)
            drawPixelCloud(baseX, baseY, cloudUnit, palette.cloudColor)
        }

        // Far stepped pixel mountains
        val mWidth = size.width * 0.34f
        for (i in -1..4) {
            val mx = i * mWidth - (mountainOffsetRatio * size.width) % mWidth
            val mh = groundY * (0.34f + (i and 1) * 0.10f)
            drawPixelMountain(mx, groundY, mWidth * 1.15f, mh, palette.mountainFar)
        }

        // Near silhouette dunes/buttes + decorative distant cacti
        val nearW = size.width * 0.42f
        for (i in -1..3) {
            val nx = i * nearW - ((mountainOffsetRatio * 1.8f) * size.width) % nearW
            val nh = groundY * (0.19f + ((i + 1) and 1) * 0.06f)
            drawPixelMountain(nx, groundY, nearW * 0.9f, nh, palette.mountainNear)
        }

        // Ground layer
        val groundH = size.height - groundY
        val lipH = (groundH * 0.16f).coerceIn(6f, 16f)
        drawRect(palette.groundFill, Offset(0f, groundY), Size(size.width, groundH))
        drawRect(palette.groundTop, Offset(0f, groundY), Size(size.width, lipH))
        drawRect(NexoColors.IndigoDark.copy(alpha = 0.45f), Offset(0f, groundY), Size(size.width, 3f))

        // Ground scrolling pebbles & tufts
        val tileStep = 64f
        val scrollPx = (groundOffsetRatio * size.width) % tileStep
        var gx = -scrollPx
        var idx = 0
        while (gx < size.width + tileStep) {
            val pebbleY = groundY + lipH + ((idx * 17) % 24) + 6f
            if (pebbleY < size.height - 6f) {
                val pw = if (idx % 2 == 0) 10f else 6f
                drawRect(NexoColors.IndigoDark.copy(alpha = 0.28f), Offset(gx, pebbleY), Size(pw, 4f))
            }
            gx += tileStep
            idx++
        }

        if (dimOverlayAlpha > 0f) {
            drawRect(NexoColors.IndigoDark.copy(alpha = dimOverlayAlpha), Offset.Zero, size)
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
     * Draws pixel-art T-Rex in Idle, Run, Jump, Duck, or Exhausted poses.
     */
    fun DrawScope.drawDino(
        x: Float,
        bottomY: Float,
        pixelSize: Float,
        skin: DinoSkin,
        isDucking: Boolean,
        isExhausted: Boolean,
        legStep: Int,
        isBlinking: Boolean,
        breathOffsetPx: Float,
        tailPhase: Int,
        alpha: Float = 1f
    ) {
        val body = Color(skin.bodyHex).copy(alpha = alpha)
        val belly = Color(skin.bellyHex).copy(alpha = alpha)
        val accent = Color(skin.accentHex).copy(alpha = alpha)
        val outline = Color(skin.outlineHex).copy(alpha = alpha)
        val p = pixelSize

        if (isExhausted) {
            // Exhausted sitting/slumped T-Rex on ground
            val top = bottomY - p * 11f
            // Body & head slumped forward
            drawRect(outline, Offset(x, top + p * 3f), Size(p * 14f, p * 8f))
            drawRect(body, Offset(x + p, top + p * 4f), Size(p * 12f, p * 6f))
            // Head resting down
            drawRect(outline, Offset(x + p * 9f, top + p * 1f), Size(p * 7f, p * 6f))
            drawRect(body, Offset(x + p * 10f, top + p * 2f), Size(p * 5f, p * 4f))
            // X-eye (dizzy)
            drawRect(outline, Offset(x + p * 12f, top + p * 3f), Size(p, p))
            drawRect(outline, Offset(x + p * 14f, top + p * 3f), Size(p, p))
            drawRect(outline, Offset(x + p * 13f, top + p * 4f), Size(p, p))
            // Spikes
            drawRect(accent, Offset(x + p * 2f, top + p * 2.5f), Size(p * 2f, p * 1.5f))
            drawRect(accent, Offset(x + p * 5f, top + p * 2.5f), Size(p * 2f, p * 1.5f))
            // Tail flat
            drawRect(body, Offset(x - p * 4f, top + p * 8f), Size(p * 4f, p * 2f))
            return
        }

        if (isDucking) {
            // Low horizontal sprint posture (18x9 pixel grid)
            val top = bottomY - p * 9f
            // Tail
            drawRect(outline, Offset(x - p * 2f, top + p * 2f), Size(p * 4f, p * 3f))
            drawRect(body, Offset(x - p, top + p * 2.5f), Size(p * 3f, p * 2f))
            // Horizontal torso
            drawRect(outline, Offset(x + p * 2f, top + p), Size(p * 10f, p * 5f))
            drawRect(body, Offset(x + p * 3f, top + p * 1.6f), Size(p * 8f, p * 3.8f))
            drawRect(belly, Offset(x + p * 4f, top + p * 4f), Size(p * 6f, p * 1.5f))
            // Head stretched forward
            drawRect(outline, Offset(x + p * 11f, top + p * 0.5f), Size(p * 7f, p * 5f))
            drawRect(body, Offset(x + p * 12f, top + p * 1.2f), Size(p * 5f, p * 3.5f))
            drawRect(NexoColors.CreamWhite.copy(alpha = alpha), Offset(x + p * 13.5f, top + p * 1.8f), Size(p * 1.5f, p * 1.5f))
            drawRect(outline, Offset(x + p * 14.3f, top + p * 2.1f), Size(p * 0.8f, p * 0.8f))
            // Spikes
            drawRect(accent, Offset(x + p * 4f, top), Size(p * 1.5f, p))
            drawRect(accent, Offset(x + p * 7f, top), Size(p * 1.5f, p))
            // Fast alternating legs
            val leg1X = if (legStep % 2 == 0) x + p * 4f else x + p * 6.5f
            val leg2X = if (legStep % 2 == 0) x + p * 8.5f else x + p * 5f
            drawRect(outline, Offset(leg1X, top + p * 6f), Size(p * 2f, p * 3f))
            drawRect(outline, Offset(leg2X, top + p * 6f), Size(p * 2f, p * 2.4f))
            return
        }

        // Standing / Running / Jumping posture (14x16 grid)
        val top = bottomY - p * 16f + breathOffsetPx
        val tailOffsetY = if (tailPhase % 2 == 0) 0f else -p * 0.8f

        // Tail
        drawRect(outline, Offset(x - p * 3f, top + p * 7f + tailOffsetY), Size(p * 4f, p * 4f))
        drawRect(body, Offset(x - p * 2f, top + p * 7.6f + tailOffsetY), Size(p * 3f, p * 2.8f))

        // Torso
        drawRect(outline, Offset(x + p, top + p * 6f), Size(p * 8f, p * 7f))
        drawRect(body, Offset(x + p * 1.8f, top + p * 6.6f), Size(p * 6.4f, p * 5.8f))
        drawRect(belly, Offset(x + p * 5.2f, top + p * 7.8f), Size(p * 3f, p * 4.2f))

        // Back spikes
        drawRect(accent, Offset(x + p * 0.2f, top + p * 6.5f), Size(p * 1.2f, p * 1.6f))
        drawRect(accent, Offset(x + p * 0.2f, top + p * 9f), Size(p * 1.2f, p * 1.6f))

        // Tiny T-Rex arm
        drawRect(outline, Offset(x + p * 8.5f, top + p * 8.2f), Size(p * 2.2f, p * 1.4f))
        drawRect(body, Offset(x + p * 8.5f, top + p * 8.4f), Size(p * 1.8f, p))

        // Head
        drawRect(outline, Offset(x + p * 4.5f, top), Size(p * 8.5f, p * 6.5f))
        drawRect(body, Offset(x + p * 5.2f, top + p * 0.8f), Size(p * 7.1f, p * 4.9f))
        // Jaw cutout
        drawRect(outline, Offset(x + p * 9.5f, top + p * 4.4f), Size(p * 3.5f, p * 0.9f))

        // Eye (blink support)
        if (isBlinking) {
            drawRect(outline, Offset(x + p * 7.4f, top + p * 2.4f), Size(p * 2f, p * 0.7f))
        } else {
            drawRect(NexoColors.CreamWhite.copy(alpha = alpha), Offset(x + p * 7.4f, top + p * 1.6f), Size(p * 2f, p * 2f))
            drawRect(outline, Offset(x + p * 8.3f, top + p * 2f), Size(p, p))
        }

        // Legs (idle vs running step)
        val leftH = when (legStep) {
            1 -> p * 2.2f
            else -> p * 3.4f
        }
        val rightH = when (legStep) {
            2 -> p * 2.2f
            else -> p * 3.4f
        }
        drawRect(outline, Offset(x + p * 2.4f, bottomY - leftH), Size(p * 2.2f, leftH))
        drawRect(body, Offset(x + p * 2.8f, bottomY - leftH), Size(p * 1.4f, leftH - p * 0.5f))
        drawRect(outline, Offset(x + p * 6.2f, bottomY - rightH), Size(p * 2.2f, rightH))
        drawRect(body, Offset(x + p * 6.6f, bottomY - rightH), Size(p * 1.4f, rightH - p * 0.5f))
    }

    fun DrawScope.drawObstacle(
        kind: ObstacleKind,
        x: Float,
        bottomY: Float,
        width: Float,
        height: Float,
        wingPhase: Float
    ) {
        when (kind) {
            ObstacleKind.CACTUS_SMALL, ObstacleKind.CACTUS_TALL -> {
                drawCactusColumn(x, bottomY, width, height)
            }
            ObstacleKind.CACTUS_CLUSTER -> {
                val w1 = width * 0.44f
                drawCactusColumn(x, bottomY, w1, height * 0.95f)
                drawCactusColumn(x + width * 0.52f, bottomY, w1, height * 0.78f)
            }
            ObstacleKind.PTERO_LOW, ObstacleKind.PTERO_MID -> {
                drawPterodactyl(x, bottomY - height, width, height, wingPhase)
            }
        }
    }

    private fun DrawScope.drawCactusColumn(x: Float, bottomY: Float, w: Float, h: Float) {
        val trunkW = w * 0.42f
        val trunkX = x + (w - trunkW) * 0.5f
        val topY = bottomY - h
        drawRect(NexoColors.CactusDark, Offset(trunkX - 2f, topY - 2f), Size(trunkW + 4f, h + 2f))
        drawRect(NexoColors.CactusGreen, Offset(trunkX, topY), Size(trunkW, h))
        // Left & right pixel arms
        val armW = w * 0.28f
        val armH = h * 0.34f
        drawRect(NexoColors.CactusGreen, Offset(x, topY + h * 0.28f), Size(armW + 4f, armH))
        drawRect(NexoColors.CactusGreen, Offset(x, topY + h * 0.28f + armH - 6f), Size(trunkX - x + 2f, 6f))
        drawRect(NexoColors.CactusGreen, Offset(x + w - armW, topY + h * 0.18f), Size(armW, armH))
        drawRect(NexoColors.CactusGreen, Offset(trunkX + trunkW - 2f, topY + h * 0.18f + armH - 6f), Size(x + w - (trunkX + trunkW) + 2f, 6f))
        // Pixel highlight & spikes
        drawRect(NexoColors.SandyGoldBright.copy(alpha = 0.5f), Offset(trunkX + 3f, topY + 4f), Size(3f, h * 0.6f))
    }

    private fun DrawScope.drawPterodactyl(x: Float, topY: Float, w: Float, h: Float, wingPhase: Float) {
        val wingUp = (wingPhase.toInt() % 2 == 0)
        val bodyColor = NexoColors.CoralRed
        val darkColor = NexoColors.IndigoDark
        // Beak + head pointing left toward player
        drawRect(darkColor, Offset(x, topY + h * 0.35f), Size(w * 0.34f, h * 0.24f))
        drawRect(NexoColors.SandyGold, Offset(x + 2f, topY + h * 0.38f), Size(w * 0.28f, h * 0.16f))
        // Torso
        drawRect(darkColor, Offset(x + w * 0.28f, topY + h * 0.32f), Size(w * 0.45f, h * 0.32f))
        drawRect(bodyColor, Offset(x + w * 0.30f, topY + h * 0.35f), Size(w * 0.40f, h * 0.25f))
        // Wing flap
        if (wingUp) {
            drawRect(bodyColor, Offset(x + w * 0.42f, topY), Size(w * 0.32f, h * 0.36f))
        } else {
            drawRect(bodyColor, Offset(x + w * 0.42f, topY + h * 0.60f), Size(w * 0.32f, h * 0.36f))
        }
        // Tail
        drawRect(darkColor, Offset(x + w * 0.72f, topY + h * 0.42f), Size(w * 0.26f, h * 0.12f))
    }

    fun DrawScope.drawPixelHeart(x: Float, y: Float, sizePx: Float, filled: Boolean) {
        val fill = if (filled) NexoColors.CoralRed else NexoColors.HeartLostGray
        val highlight = if (filled) NexoColors.CreamWhite.copy(alpha = 0.75f) else Color.Transparent
        val outline = NexoColors.IndigoDark
        val u = sizePx / 7f
        // Heart pixel silhouette (7x6)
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
                    drawRect(outline, Offset(x + c * u - 1f, y + r * u - 1f), Size(u + 2f, u + 2f))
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
