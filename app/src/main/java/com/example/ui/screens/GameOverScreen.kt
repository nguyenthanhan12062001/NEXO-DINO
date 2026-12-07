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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.EditorialPillBadge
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

    val panelScale = remember { Animatable(0.9f) }
    val scoreAnim = remember { Animatable(0f) }

    LaunchedEffect(summary.score) {
        panelScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(summary.score) {
        scoreAnim.snapTo(0f)
        scoreAnim.animateTo(
            targetValue = summary.score.toFloat(),
            animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "record_fx")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "trophy_pulse"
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
                dimOverlayAlpha = 0.56f,
                weatherEffect = appPalette.weatherEffect,
                weatherPhase = 0.5f
            )

            // Shocked Chrome-Dino-style Dead T-Rex on left ground
            val dinoPx = (size.height * 0.0125f).coerceIn(3.2f, 6.4f)
            drawDino(
                x = size.width * 0.08f,
                bottomY = groundY,
                pixelSize = dinoPx,
                skin = skin,
                pose = DinoPose.DEAD,
                monochrome = appPalette.isMonochrome,
                isNight = worldPalette.isNight
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.gameOverTitle,
                fontFamily = PixelDisplayFontFamily,
                fontSize = 26.sp,
                color = if (appPalette.isLight && !worldPalette.isNight) appPalette.textPrimary else appPalette.onPrimary
            )

            PixelPanel(
                backgroundColor = appPalette.panel.copy(alpha = 0.96f),
                borderColor = appPalette.border,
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
                        EditorialPillBadge(
                            text = strings.newRecordBadge,
                            icon = Icons.Filled.EmojiEvents,
                            containerColor = appPalette.primary,
                            borderColor = appPalette.primary,
                            textColor = appPalette.onPrimary,
                            modifier = Modifier.graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Text(
                        text = strings.currentScoreLabel,
                        color = appPalette.textMuted,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp)
                    )
                    Text(
                        text = scoreAnim.value.toInt().toString().padStart(5, '0'),
                        fontFamily = PixelDisplayFontFamily,
                        fontSize = 34.sp,
                        color = appPalette.primary,
                        modifier = Modifier.testTag("game_over_score")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(appPalette.bg)
                            .border(1.dp, appPalette.border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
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
                    fontSizeSp = 15,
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
                        modifier = Modifier.width(146.dp)
                    )
                    PixelButton(
                        text = strings.leaderboardButton,
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onLeaderboard,
                        testTag = "game_over_leaderboard_button",
                        containerColor = appPalette.secondary,
                        contentColor = appPalette.onSecondary,
                        borderColor = appPalette.secondary,
                        shadowColor = appPalette.secondaryDark,
                        minHeight = 48.dp,
                        fontSizeSp = 13,
                        modifier = Modifier.width(160.dp)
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
        modifier = Modifier.padding(horizontal = 6.dp)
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
