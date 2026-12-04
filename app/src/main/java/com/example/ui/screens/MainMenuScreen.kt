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
import com.example.game.DinoPose
import com.example.game.ObstacleKind
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.game.PixelSprites.drawObstacle
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelIconSquareButton
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.PixelDisplayFontFamily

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

    val appPalette = LocalNexoPalette.current
    val worldPalette = remember(appPalette) {
        PixelSprites.paletteFor(BackgroundTheme.DESERT_DAY, 0, appPalette)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_menu_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundY = size.height * 0.75f
            val cloudOffset = (animTime * 0.025f) % 1f
            drawDesertEnvironment(
                palette = worldPalette,
                groundY = groundY,
                cloudOffsetRatio = cloudOffset,
                mountainOffsetRatio = 0.05f,
                groundOffsetRatio = 0f
            )

            val cactusW = (size.height * 0.07f).coerceIn(22f, 44f)
            val cactusH = (size.height * 0.14f).coerceIn(42f, 78f)
            drawObstacle(ObstacleKind.CACTUS_TALL, size.width * 0.78f, groundY, cactusW, cactusH, 0f, monochrome = appPalette.isMonochrome)
            drawObstacle(ObstacleKind.CACTUS_SMALL, size.width * 0.18f, groundY, cactusW * 0.8f, cactusH * 0.68f, 0f, monochrome = appPalette.isMonochrome)

            // Crisp Idle Chrome T-Rex anchored firmly on ground with subtle blink animation
            val dinoPx = (size.height * 0.0115f).coerceIn(3f, 6.2f)
            val dinoX = size.width * 0.5f - dinoPx * (PixelSprites.STAND_GRID_WIDTH * 0.5f)
            val isBlinking = (animTime % 3.6f) > 3.44f
            drawDino(
                x = dinoX,
                bottomY = groundY,
                pixelSize = dinoPx,
                skin = selectedSkin,
                pose = DinoPose.IDLE,
                isBlinking = isBlinking,
                monochrome = appPalette.isMonochrome
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("quick_settings_button")
                    .clip(RoundedCornerShape(10.dp))
                    .background(appPalette.panel.copy(alpha = 0.9f))
                    .border(2.dp, appPalette.border, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = strings.navSettings,
                    tint = appPalette.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Row(modifier = Modifier.offset(x = 3.dp, y = 3.dp)) {
                        Text(
                            text = "${strings.gameTitleLeft} ",
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = appPalette.dark
                        )
                        Text(
                            text = strings.gameTitleRight,
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = appPalette.dark
                        )
                    }
                    Row {
                        Text(
                            text = "${strings.gameTitleLeft} ",
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = appPalette.textPrimary
                        )
                        Text(
                            text = strings.gameTitleRight,
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 34.sp,
                            color = appPalette.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(appPalette.bg.copy(alpha = 0.78f))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = strings.subtitleAdventure,
                        color = appPalette.textPrimary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .clip(RoundedCornerShape(8.dp))
                    .background(appPalette.bg.copy(alpha = 0.88f))
                    .border(1.5.dp, appPalette.border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = strings.bestScoreLabel,
                    color = appPalette.primary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
                Text(
                    text = bestScore.toString().padStart(5, '0'),
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 18.sp,
                    color = appPalette.textPrimary
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(appPalette.bg.copy(alpha = 0.82f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "${strings.versionPrefix}${BuildConfig.VERSION_NAME}",
                    color = appPalette.textMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }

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
                        .background(appPalette.bg.copy(alpha = 0.82f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    PixelIconSquareButton(
                        icon = Icons.Filled.EmojiEvents,
                        label = strings.navLeaderboard,
                        onClick = onOpenLeaderboard,
                        testTag = "menu_leaderboard_button",
                        iconTint = appPalette.primary,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            targets = targets.copy(leaderboardBounds = coords.boundsInRoot())
                        }
                    )
                    PixelIconSquareButton(
                        icon = Icons.Filled.Pets,
                        label = strings.navCharacters,
                        onClick = onOpenSkinSelector,
                        testTag = "menu_characters_button",
                        iconTint = appPalette.secondary,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            targets = targets.copy(skinsBounds = coords.boundsInRoot())
                        }
                    )
                    PixelIconSquareButton(
                        icon = Icons.Filled.Settings,
                        label = strings.navSettings,
                        onClick = onOpenSettings,
                        testTag = "menu_settings_button",
                        iconTint = appPalette.textPrimary,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            targets = targets.copy(settingsBounds = coords.boundsInRoot())
                        }
                    )
                    PixelIconSquareButton(
                        icon = Icons.Filled.Info,
                        label = strings.navAbout,
                        onClick = onOpenAbout,
                        testTag = "menu_about_button",
                        iconTint = if (appPalette.isMonochrome) appPalette.textPrimary else appPalette.danger
                    )
                }
            }
        }
    }
}
