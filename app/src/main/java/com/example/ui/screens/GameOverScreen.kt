package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.GameOverSummary
import com.example.data.BackgroundTheme
import com.example.data.DinoSkin
import com.example.data.LocalizedStrings
import com.example.game.DinoPose
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.PixelDisplayFontFamily

@Composable
fun GameOverScreen(
    strings: LocalizedStrings,
    summary: GameOverSummary,
    skin: DinoSkin,
    backgroundTheme: BackgroundTheme,
    onRestart: () -> Unit,
    onHome: () -> Unit,
    onLeaderboard: () -> Unit
) {
    BackHandler { onHome() }

    val panelScale = remember { Animatable(0.86f) }
    val scoreAnim = remember { Animatable(0f) }

    LaunchedEffect(summary.score) {
        panelScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(summary.score) {
        scoreAnim.snapTo(0f)
        scoreAnim.animateTo(
            targetValue = summary.score.toFloat(),
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "record_fx")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "trophy_pulse"
    )
    val sparklePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Restart),
        label = "sparkle"
    )

    val appPalette = LocalNexoPalette.current
    val worldPalette = remember(backgroundTheme, summary.score, appPalette) {
        PixelSprites.paletteFor(backgroundTheme, summary.score, appPalette)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("game_over_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundY = size.height * 0.78f
            drawDesertEnvironment(
                palette = worldPalette,
                groundY = groundY,
                cloudOffsetRatio = 0.2f,
                mountainOffsetRatio = 0.1f,
                groundOffsetRatio = 0.1f,
                dimOverlayAlpha = 0.58f
            )

            // Shocked Chrome-Dino-style Dead T-Rex on left ground
            val dinoPx = (size.height * 0.0115f).coerceIn(3f, 6.2f)
            drawDino(
                x = size.width * 0.09f,
                bottomY = groundY,
                pixelSize = dinoPx,
                skin = skin,
                pose = DinoPose.DEAD,
                monochrome = appPalette.isMonochrome
            )

            if (summary.isNewRecord) {
                val offsets = floatArrayOf(0.24f, 0.22f, 0.76f, 0.24f, 0.30f, 0.62f, 0.72f, 0.64f, 0.50f, 0.14f)
                for (i in offsets.indices step 2) {
                    val alpha = (0.4f + 0.6f * kotlin.math.abs(kotlin.math.sin(sparklePhase + i))).coerceIn(0f, 1f)
                    drawRect(
                        color = appPalette.primaryBright.copy(alpha = alpha),
                        topLeft = Offset(size.width * offsets[i], size.height * offsets[i + 1]),
                        size = Size(7f, 7f)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = strings.gameOverTitle,
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 26.sp,
                    color = appPalette.dark,
                    modifier = Modifier.offset(x = 3.dp, y = 3.dp)
                )
                Text(
                    text = strings.gameOverTitle,
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 26.sp,
                    color = if (appPalette.isMonochrome) appPalette.primaryBright else appPalette.dangerBorder
                )
            }

            PixelPanel(
                backgroundColor = appPalette.bg.copy(alpha = 0.96f),
                borderColor = appPalette.primary,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(0.74f)
                    .graphicsLayer {
                        scaleX = panelScale.value
                        scaleY = panelScale.value
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (summary.isNewRecord) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = pulse
                                    scaleY = pulse
                                }
                                .clip(RoundedCornerShape(6.dp))
                                .background(appPalette.primary.copy(alpha = 0.18f))
                                .border(1.5.dp, appPalette.primary, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = strings.newRecordBadge,
                                tint = appPalette.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.newRecordBadge,
                                color = appPalette.primaryBright,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Text(
                        text = strings.currentScoreLabel,
                        color = appPalette.textMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = scoreAnim.value.toInt().toString().padStart(5, '0'),
                        fontFamily = PixelDisplayFontFamily,
                        fontSize = 32.sp,
                        color = appPalette.primary,
                        modifier = Modifier.testTag("game_over_score")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(appPalette.panel)
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        StatColumn(
                            label = strings.bestScoreLabel,
                            value = summary.bestScore.toString().padStart(5, '0')
                        )
                        StatColumn(
                            label = strings.survivalTimeLabel,
                            value = "${summary.survivalSeconds}${strings.timeUnitSec}"
                        )
                        StatColumn(
                            label = strings.obstaclesPassedLabel,
                            value = summary.obstaclesPassed.toString()
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PixelButton(
                    text = strings.restartGame,
                    icon = Icons.Filled.Refresh,
                    onClick = onRestart,
                    testTag = "game_over_restart_button",
                    minHeight = 48.dp,
                    fontSizeSp = 16,
                    modifier = Modifier.width(220.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PixelButton(
                        text = strings.homeButton,
                        icon = Icons.Filled.Home,
                        onClick = onHome,
                        testTag = "game_over_home_button",
                        containerColor = appPalette.panel,
                        contentColor = appPalette.textPrimary,
                        borderColor = appPalette.border,
                        shadowColor = appPalette.dark,
                        minHeight = 48.dp,
                        fontSizeSp = 13,
                        modifier = Modifier.width(150.dp)
                    )
                    PixelButton(
                        text = strings.leaderboardButton,
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onLeaderboard,
                        testTag = "game_over_leaderboard_button",
                        containerColor = appPalette.secondary,
                        contentColor = appPalette.onSecondary,
                        borderColor = appPalette.secondaryBright,
                        shadowColor = appPalette.secondaryDark,
                        minHeight = 48.dp,
                        fontSizeSp = 13,
                        modifier = Modifier.width(165.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    val palette = LocalNexoPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = label,
            color = palette.textMuted,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = PixelDisplayFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
    }
}
