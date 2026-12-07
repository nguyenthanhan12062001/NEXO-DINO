package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.ui.graphics.Brush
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
import com.example.game.DinoPose
import com.example.game.ObstacleKind
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.game.PixelSprites.drawObstacle
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelIconSquareButton
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.PixelDisplayFontFamily
import com.example.update.AppUpdateState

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
    updateState: AppUpdateState = AppUpdateState.Idle,
    onStartPlay: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSkinSelector: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenUpdate: () -> Unit = {},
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

    val updateAvailableVersion = when (updateState) {
        is AppUpdateState.Available -> updateState.release.versionName
        is AppUpdateState.PermissionRequired -> updateState.release.versionName
        is AppUpdateState.ReadyToInstall -> updateState.release.versionName
        else -> null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_menu_screen")
    ) {
        // Full-bleed live editorial 2D landscape stage with T-Rex featured on the right
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundY = size.height * 0.77f
            val cloudOffset = (animTime * 0.022f) % 1f
            drawDesertEnvironment(
                palette = worldPalette,
                groundY = groundY,
                cloudOffsetRatio = cloudOffset,
                mountainOffsetRatio = 0.04f,
                groundOffsetRatio = 0f,
                weatherEffect = appPalette.weatherEffect,
                weatherPhase = animTime
            )

            val cactusW = (size.height * 0.068f).coerceIn(22f, 42f)
            val cactusH = (size.height * 0.135f).coerceIn(40f, 74f)
            drawObstacle(
                kind = ObstacleKind.CACTUS_TALL,
                x = size.width * 0.86f,
                bottomY = groundY,
                width = cactusW,
                height = cactusH,
                wingPhase = 0f,
                monochrome = appPalette.isMonochrome,
                isNight = worldPalette.isNight,
                appPalette = appPalette
            )
            drawObstacle(
                kind = ObstacleKind.CACTUS_SMALL,
                x = size.width * 0.58f,
                bottomY = groundY,
                width = cactusW * 0.78f,
                height = cactusH * 0.66f,
                wingPhase = 0f,
                monochrome = appPalette.isMonochrome,
                isNight = worldPalette.isNight,
                appPalette = appPalette
            )

            // Featured Idle Chrome T-Rex with equipped skin & accessory on the right horizon
            val dinoPx = (size.height * 0.0145f).coerceIn(3.6f, 7.4f)
            val dinoX = size.width * 0.72f - dinoPx * (PixelSprites.STAND_GRID_WIDTH * 0.5f)
            val isBlinking = (animTime % 3.6f) > 3.44f
            drawDino(
                x = dinoX,
                bottomY = groundY,
                pixelSize = dinoPx,
                skin = selectedSkin,
                pose = DinoPose.IDLE,
                isBlinking = isBlinking,
                monochrome = appPalette.isMonochrome,
                isNight = worldPalette.isNight
            )
        }

        // Subtle left-to-right scrim for razor-sharp editorial typography readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to appPalette.bg.copy(alpha = 0.76f),
                        0.48f to appPalette.bg.copy(alpha = 0.34f),
                        0.75f to Color.Transparent
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp)
        ) {
            // Left Asymmetric Editorial Column: Title + HI Score + PLAY CTA + Floating Pill Rail
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
            ) {
                // Upper Editorial Masthead
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorialPillBadge(
                        text = strings.subtitleAdventure,
                        containerColor = appPalette.panel.copy(alpha = 0.88f),
                        borderColor = appPalette.border,
                        textColor = appPalette.textMuted
                    )

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${strings.gameTitleLeft} ",
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 36.sp,
                            color = appPalette.textPrimary
                        )
                        Text(
                            text = strings.gameTitleRight,
                            fontFamily = PixelDisplayFontFamily,
                            fontSize = 36.sp,
                            color = appPalette.primary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(appPalette.panel.copy(alpha = 0.9f))
                                .border(1.dp, appPalette.border, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = strings.bestScoreLabel,
                                color = appPalette.textMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bestScore.toString().padStart(5, '0'),
                                fontFamily = PixelDisplayFontFamily,
                                fontSize = 18.sp,
                                color = appPalette.textPrimary
                            )
                        }

                        EditorialPillBadge(
                            text = DinoSkin.localizedName(selectedSkin.id, strings),
                            icon = Icons.Filled.Pets,
                            containerColor = appPalette.panel.copy(alpha = 0.88f),
                            borderColor = appPalette.border,
                            textColor = appPalette.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    PixelButton(
                        text = strings.startPlay,
                        icon = Icons.Filled.PlayArrow,
                        onClick = onStartPlay,
                        testTag = "play_button",
                        minHeight = 52.dp,
                        fontSizeSp = 16,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .width(196.dp)
                            .onGloballyPositioned { coords ->
                                targets = targets.copy(playBounds = coords.boundsInRoot())
                            }
                    )
                }

                // Bottom-Left Floating Editorial Pill Rail
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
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

            // Top-right quick settings button
            EditorialIconButton(
                icon = Icons.Filled.Settings,
                contentDescription = strings.navSettings,
                onClick = onOpenSettings,
                testTag = "quick_settings_button",
                iconTint = appPalette.textPrimary,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // Bottom-right clickable version / GitHub update badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .testTag("menu_version_badge")
                    .clip(CircleShape)
                    .background(
                        if (updateAvailableVersion != null) appPalette.primary
                        else appPalette.panel.copy(alpha = 0.88f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (updateAvailableVersion != null) appPalette.primary else appPalette.border,
                        shape = CircleShape
                    )
                    .clickable(onClick = onOpenUpdate)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                if (updateAvailableVersion != null) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = strings.updateBadgeShort,
                        tint = appPalette.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${strings.updateBadgeShort} v$updateAvailableVersion",
                        color = appPalette.onPrimary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "${strings.versionPrefix}${BuildConfig.VERSION_NAME}",
                        color = appPalette.textMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
    }
}
