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
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.NexoColors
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

    val palette = remember(backgroundTheme, summary.score) {
        PixelSprites.paletteFor(backgroundTheme, summary.score)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("game_over_screen")
    ) {
        // Darkened desert background with exhausted sitting T-Rex
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundY = size.height * 0.78f
            drawDesertEnvironment(
                palette = palette,
                groundY = groundY,
                cloudOffsetRatio = 0.2f,
                mountainOffsetRatio = 0.1f,
                groundOffsetRatio = 0.1f,
                dimOverlayAlpha = 0.58f
            )

            // Exhausted dino on left-center ground
            val dinoPx = (size.height * 0.015f).coerceIn(4f, 8f)
            drawDino(
                x = size.width * 0.10f,
                bottomY = groundY,
                pixelSize = dinoPx,
                skin = skin,
                isDucking = false,
                isExhausted = true,
                legStep = 0,
                isBlinking = false,
                breathOffsetPx = 0f,
                tailPhase = 0
            )

            // Pixel sparkles when New Record achieved
            if (summary.isNewRecord) {
                val offsets = floatArrayOf(0.24f, 0.22f, 0.76f, 0.24f, 0.30f, 0.62f, 0.72f, 0.64f, 0.50f, 0.14f)
                for (i in offsets.indices step 2) {
                    val alpha = (0.4f + 0.6f * kotlin.math.abs(kotlin.math.sin(sparklePhase + i))).coerceIn(0f, 1f)
                    drawRect(
                        color = NexoColors.SandyGoldBright.copy(alpha = alpha),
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
            // Top GAME OVER header
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = strings.gameOverTitle,
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 26.sp,
                    color = NexoColors.IndigoDark,
                    modifier = Modifier.offset(x = 3.dp, y = 3.dp)
                )
                Text(
                    text = strings.gameOverTitle,
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 26.sp,
                    color = NexoColors.CoralRed
                )
            }

            // Center Result Panel
            PixelPanel(
                backgroundColor = NexoColors.IndigoBg.copy(alpha = 0.96f),
                borderColor = NexoColors.SandyGold,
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
                                .background(NexoColors.SandyGold.copy(alpha = 0.18f))
                                .border(1.5.dp, NexoColors.SandyGold, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = strings.newRecordBadge,
                                tint = NexoColors.SandyGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.newRecordBadge,
                                color = NexoColors.SandyGoldBright,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Text(
                        text = strings.currentScoreLabel,
                        color = NexoColors.CreamMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = scoreAnim.value.toInt().toString().padStart(5, '0'),
                        fontFamily = PixelDisplayFontFamily,
                        fontSize = 32.sp,
                        color = NexoColors.SandyGold,
                        modifier = Modifier.testTag("game_over_score")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexoColors.IndigoPanel)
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

            // Bottom Action Buttons (immediately responsive)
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
                        containerColor = NexoColors.IndigoPanel,
                        contentColor = NexoColors.CreamWhite,
                        borderColor = NexoColors.IndigoBorder,
                        shadowColor = NexoColors.IndigoDark,
                        minHeight = 48.dp,
                        fontSizeSp = 13,
                        modifier = Modifier.width(150.dp)
                    )
                    PixelButton(
                        text = strings.leaderboardButton,
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onLeaderboard,
                        testTag = "game_over_leaderboard_button",
                        containerColor = NexoColors.DuckBlue,
                        contentColor = NexoColors.CreamWhite,
                        borderColor = NexoColors.SkyBlue,
                        shadowColor = NexoColors.DuckBlueDark,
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(
            text = label,
            color = NexoColors.CreamMuted,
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
            color = NexoColors.CreamWhite
        )
    }
}
