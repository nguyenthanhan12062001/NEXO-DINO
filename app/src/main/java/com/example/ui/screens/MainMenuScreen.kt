package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.BackgroundTheme
import com.example.data.DinoSkin
import com.example.data.LocalizedStrings
import com.example.game.ObstacleKind
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.game.PixelSprites.drawObstacle
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelIconSquareButton
import com.example.ui.theme.NexoColors
import com.example.ui.theme.PixelDisplayFontFamily
import kotlin.math.sin

data class MenuDiscoveryTargets(
    val playBounds: Rect? = null,
    val skinsBounds: Rect? = null,
    val leaderboardBounds: Rect? = null,
    val settingsBounds: Rect? = null
)

@Composable
fun MainMenuScreen(
    strings: LocalizedStrings,
    bestScore: Int,
    selectedSkin: DinoSkin,
    isAnimated: Boolean,
    onStartPlay: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSkinSelector: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onDiscoveryTargetsChanged: (MenuDiscoveryTargets) -> Unit = {}
) {
    var animTime by remember { mutableFloatStateOf(0f) }
    var targets by remember { mutableStateOf(MenuDiscoveryTargets()) }

    LaunchedEffect(isAnimated) {
        if (!isAnimated) return@LaunchedEffect
        var lastNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastNs != 0L) {
                    val dt = ((frameNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    animTime += dt
                }
                lastNs = frameNs
            }
        }
    }

    LaunchedEffect(targets) {
        onDiscoveryTargetsChanged(targets)
    }

    val palette = remember { PixelSprites.paletteFor(BackgroundTheme.DESERT_DAY, 0) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_menu_screen")
    ) {
        // Daytime Pixel Desert background with 75% ground height + idle T-Rex
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundY = size.height * 0.75f
            val cloudOffset = (animTime * 0.025f) % 1f
            drawDesertEnvironment(
                palette = palette,
                groundY = groundY,
                cloudOffsetRatio = cloudOffset,
                mountainOffsetRatio = 0.05f,
                groundOffsetRatio = 0f
            )

            // Decorative cactus in background desert
            val cactusW = (size.height * 0.07f).coerceIn(22f, 44f)
            val cactusH = (size.height * 0.14f).coerceIn(42f, 78f)
            drawObstacle(ObstacleKind.CACTUS_TALL, size.width * 0.78f, groundY, cactusW, cactusH, 0f)
            drawObstacle(ObstacleKind.CACTUS_SMALL, size.width * 0.18f, groundY, cactusW * 0.8f, cactusH * 0.68f, 0f)

            // Centered standing T-Rex near the ground with blink, breathing, tail wag
            val dinoPx = (size.height * 0.0155f).coerceIn(4f, 8.5f)
            val dinoX = size.width * 0.5f - dinoPx * 6f
            val isBlinking = (animTime % 3.6f) > 3.42f
            val breath = sin(animTime * 3.1f) * (dinoPx * 0.35f)
            val tailPhase = (animTime * 2.2f).toInt()
            drawDino(
                x = dinoX,
                bottomY = groundY,
                pixelSize = dinoPx,
                skin = selectedSkin,
                isDucking = false,
                isExhausted = false,
                legStep = 0,
                isBlinking = isBlinking,
                breathOffsetPx = breath,
                tailPhase = tailPhase
            )
        }

        // Foreground UI overlay respecting safe drawing insets
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top-right Quick Settings gear
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("quick_settings_button")
                    .clip(RoundedCornerShape(10.dp))
                    .background(NexoColors.IndigoPanel.copy(alpha = 0.9f))
                    .border(2.dp, NexoColors.IndigoBorder, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = strings.navSettings,
                    tint = NexoColors.SandyGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Top-center Logo NEXO DINO + ENDLESS ADVENTURE
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Pixel drop shadow
                    Row(modifier = Modifier.offset(x = 3.dp, y = 3.dp)) {
                        Text(
                            text = "${strings.gameTitleLeft} ",
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = NexoColors.IndigoDark
                        )
                        Text(
                            text = strings.gameTitleRight,
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = NexoColors.IndigoDark
                        )
                    }
                    Row {
                        Text(
                            text = "${strings.gameTitleLeft} ",
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = NexoColors.CreamWhite
                        )
                        Text(
                            text = strings.gameTitleRight,
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = NexoColors.SandyGold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(NexoColors.IndigoBg.copy(alpha = 0.72f))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = strings.subtitleAdventure,
                        color = NexoColors.CreamWhite,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom-left BEST SCORE badge
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NexoColors.IndigoBg.copy(alpha = 0.85f))
                    .border(1.5.dp, NexoColors.IndigoBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.bestScoreLabel,
                    color = NexoColors.SandyGold,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
                Text(
                    text = bestScore.toString().padStart(5, '0'),
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 18.sp,
                    color = NexoColors.CreamWhite
                )
            }

            // Bottom-right Version tag
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NexoColors.IndigoBg.copy(alpha = 0.78f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "${strings.versionPrefix}${BuildConfig.VERSION_NAME}",
                    color = NexoColors.CreamMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            // Bottom-center PLAY button + 4 quick icon buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                PixelButton(
                    text = strings.startPlay,
                    icon = Icons.Filled.PlayArrow,
                    onClick = onStartPlay,
                    testTag = "play_button",
                    minHeight = 52.dp,
                    fontSizeSp = 17,
                    modifier = Modifier
                        .width(220.dp)
                        .onGloballyPositioned { coords ->
                            targets = targets.copy(playBounds = coords.boundsInRoot())
                        }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NexoColors.IndigoBg.copy(alpha = 0.78f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    PixelIconSquareButton(
                        icon = Icons.Filled.EmojiEvents,
                        label = strings.navLeaderboard,
                        onClick = onOpenLeaderboard,
                        testTag = "menu_leaderboard_button",
                        iconTint = NexoColors.SandyGold,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            targets = targets.copy(leaderboardBounds = coords.boundsInRoot())
                        }
                    )
                    PixelIconSquareButton(
                        icon = Icons.Filled.Pets,
                        label = strings.navCharacters,
                        onClick = onOpenSkinSelector,
                        testTag = "menu_characters_button",
                        iconTint = NexoColors.SkyBlue,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            targets = targets.copy(skinsBounds = coords.boundsInRoot())
                        }
                    )
                    PixelIconSquareButton(
                        icon = Icons.Filled.Settings,
                        label = strings.navSettings,
                        onClick = onOpenSettings,
                        testTag = "menu_settings_button",
                        iconTint = NexoColors.CreamWhite,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            targets = targets.copy(settingsBounds = coords.boundsInRoot())
                        }
                    )
                    PixelIconSquareButton(
                        icon = Icons.Filled.Info,
                        label = strings.navAbout,
                        onClick = onOpenAbout,
                        testTag = "menu_about_button",
                        iconTint = NexoColors.CoralRed
                    )
                }
            }
        }
    }
}
