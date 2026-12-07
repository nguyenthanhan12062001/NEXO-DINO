package com.example.ui.screens

import android.view.SurfaceView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.audio.RetroAudioEngine
import com.example.audio.SoundEvent
import com.example.data.DinoSkin
import com.example.data.GameSettings
import com.example.data.LocalizedStrings
import com.example.game.DinoPose
import com.example.game.GameEngine
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.game.PixelSprites.drawObstacle
import com.example.game.PixelSprites.drawPixelHeart
import com.example.hardware.AdaptiveDisplayController
import com.example.hardware.RuntimeOptimizationState
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.PixelDisplayFontFamily
import kotlinx.coroutines.delay
import kotlin.math.sin

data class GameplayDiscoveryTargets(
    val jumpBounds: Rect? = null,
    val duckBounds: Rect? = null
)

@Composable
fun GameplayScreen(
    strings: LocalizedStrings,
    bestScore: Int,
    settings: GameSettings,
    skin: DinoSkin,
    isPaused: Boolean,
    showPauseOverlay: Boolean,
    runtimeOptimization: RuntimeOptimizationState,
    displayController: AdaptiveDisplayController,
    audioEngine: RetroAudioEngine,
    onAttachSurfaceView: (SurfaceView) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettingsFromPause: () -> Unit,
    onExitToMenu: () -> Unit,
    onGameOver: (score: Int, survivalSeconds: Int, obstaclesPassed: Int) -> Unit,
    onDiscoveryTargetsChanged: (GameplayDiscoveryTargets) -> Unit = {}
) {
    val engine = remember(runtimeOptimization.profile.obstaclePoolSize, runtimeOptimization.profile.maxDustParticles) {
        GameEngine(
            obstaclePoolCapacity = runtimeOptimization.profile.obstaclePoolSize,
            particlePoolCapacity = runtimeOptimization.profile.maxDustParticles.coerceAtLeast(24),
            speedLinePoolCapacity = runtimeOptimization.profile.maxSpeedLines.coerceAtLeast(10)
        )
    }

    var renderTick by remember { mutableIntStateOf(0) }
    var weatherTime by remember { mutableFloatStateOf(0f) }
    var displayScore by remember { mutableIntStateOf(0) }
    var displayLives by remember { mutableIntStateOf(3) }
    var jumpPressed by remember { mutableStateOf(false) }
    var duckPressed by remember { mutableStateOf(false) }
    var isDeadImpact by remember { mutableStateOf(false) }
    var targets by remember { mutableStateOf(GameplayDiscoveryTargets()) }

    // Chrome Dino milestone flash (flashes frozen 100pt score 3 times) & live New Best pill
    var milestoneFlashTimer by remember { mutableFloatStateOf(0f) }
    var milestoneLockedScore by remember { mutableIntStateOf(0) }
    var hasShownNewBestPill by remember { mutableStateOf(false) }
    var newBestBannerTimer by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(targets) {
        onDiscoveryTargetsChanged(targets)
    }

    LaunchedEffect(isPaused) {
        if (isPaused) {
            jumpPressed = false
            duckPressed = false
            engine.onJumpReleased()
            engine.onDuckStateChanged(false)
        }
    }

    LaunchedEffect(isDeadImpact) {
        if (isDeadImpact) {
            delay(380L)
            onGameOver(
                engine.score,
                engine.survivalSeconds.toInt(),
                engine.obstaclesPassed
            )
        }
    }

    // Active VSYNC game loop: runs ONLY when not paused, alive, and foregrounded
    LaunchedEffect(isPaused, runtimeOptimization.isForeground, isDeadImpact) {
        if (isPaused || !runtimeOptimization.isForeground || isDeadImpact) return@LaunchedEffect
        var lastNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastNs != 0L) {
                    val dtNs = (frameNs - lastNs).coerceAtLeast(1_000_000L)
                    val dtMs = dtNs / 1_000_000f
                    val dtSec = (dtNs / 1_000_000_000f).coerceIn(0f, 0.05f)
                    displayController.reportFrameDurationMs(dtMs)
                    weatherTime += dtSec

                    val events = engine.step(
                        rawDt = dtSec,
                        maxDustParticles = runtimeOptimization.effectiveDustParticles,
                        maxSpeedLines = runtimeOptimization.effectiveSpeedLines,
                        pixelEffectsEnabled = settings.pixelEffectEnabled
                    )

                    if (events.jumped) audioEngine.playEvent(SoundEvent.JUMP)
                    if (events.landed) {
                        audioEngine.playEvent(SoundEvent.LAND)
                        if (events.heavyLanded) {
                            audioEngine.vibrateImpact(heavy = false)
                        }
                    }
                    if (events.hitObstacle) {
                        audioEngine.playEvent(SoundEvent.HIT)
                        audioEngine.vibrateImpact(heavy = true)
                    }
                    if (events.milestoneReached != null) {
                        audioEngine.playEvent(SoundEvent.MILESTONE)
                        milestoneLockedScore = events.milestoneReached
                        milestoneFlashTimer = 1.05f
                    }
                    if (milestoneFlashTimer > 0f) {
                        milestoneFlashTimer = (milestoneFlashTimer - dtSec).coerceAtLeast(0f)
                    }
                    if (bestScore > 0 && engine.score > bestScore && !hasShownNewBestPill) {
                        hasShownNewBestPill = true
                        newBestBannerTimer = 2.4f
                    }
                    if (newBestBannerTimer > 0f) {
                        newBestBannerTimer = (newBestBannerTimer - dtSec).coerceAtLeast(0f)
                    }

                    displayScore = engine.score
                    displayLives = engine.lives
                    renderTick++

                    if (events.gameOver && !isDeadImpact) {
                        isDeadImpact = true
                    }
                }
                lastNs = frameNs
            }
        }
    }

    val appPalette = LocalNexoPalette.current
    val worldPalette = PixelSprites.paletteFor(settings.backgroundTheme, displayScore, appPalette)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("gameplay_screen")
    ) {
        // Lightweight 1x1 Surface anchor for Surface.setFrameRate() API 30+ pacing
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    setZOrderOnTop(false)
                    onAttachSurfaceView(this)
                }
            },
            modifier = Modifier.size(1.dp)
        )

        val shakePx = if (settings.screenShakeEnabled && engine.traumaShake > 0f) {
            val mag = engine.traumaShake * engine.traumaShake * 14f
            Offset(
                x = sin(renderTick * 1.9f) * mag,
                y = sin(renderTick * 2.7f) * mag * 0.7f
            )
        } else {
            Offset.Zero
        }

        // Full-screen tap-to-jump playfield layer (sits beneath Pause and Duck controls so no input conflict occurs)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("gameplay_touch_area")
                .pointerInput(isPaused, isDeadImpact) {
                    if (isPaused || isDeadImpact) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val anyDown = event.changes.any { it.pressed && !it.isConsumed }
                            if (anyDown && !jumpPressed) {
                                jumpPressed = true
                                engine.onJumpPressed()
                            } else if (!anyDown && jumpPressed) {
                                jumpPressed = false
                                engine.onJumpReleased()
                            }
                        }
                    }
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = shakePx.x
                        translationY = shakePx.y
                    }
            ) {
                val tick = renderTick
                val groundY = size.height * 0.78f
                val scaleX = size.width / GameEngine.WORLD_WIDTH
                val scaleY = (groundY / 320f).coerceIn(0.6f, 2.2f)

                drawDesertEnvironment(
                    palette = worldPalette,
                    groundY = groundY,
                    cloudOffsetRatio = (engine.cloudScrollOffset / GameEngine.WORLD_WIDTH),
                    mountainOffsetRatio = (engine.mountainScrollOffset / GameEngine.WORLD_WIDTH),
                    groundOffsetRatio = (engine.groundScrollOffset / GameEngine.WORLD_WIDTH),
                    weatherEffect = if (settings.pixelEffectEnabled) appPalette.weatherEffect else com.example.data.WeatherEffect.NONE,
                    weatherPhase = weatherTime
                )

                val dustTint = if (worldPalette.isNight && appPalette.isLight) appPalette.onPrimary else appPalette.particleColor
                if (settings.pixelEffectEnabled) {
                    for (line in engine.speedLines) {
                        if (!line.active) continue
                        val lx = line.x * scaleX
                        val ly = groundY - line.y * scaleY
                        drawRect(
                            color = dustTint.copy(alpha = 0.25f),
                            topLeft = Offset(lx, ly),
                            size = Size(line.length * scaleX, 3f)
                        )
                    }
                }

                for (obs in engine.obstacles) {
                    if (!obs.active) continue
                    drawObstacle(
                        kind = obs.kind,
                        x = obs.x * scaleX,
                        bottomY = groundY - obs.yOffset * scaleY,
                        width = obs.width * scaleX,
                        height = obs.height * scaleY,
                        wingPhase = obs.wingPhase,
                        monochrome = appPalette.isMonochrome,
                        isNight = worldPalette.isNight,
                        appPalette = appPalette
                    )
                }

                if (settings.pixelEffectEnabled) {
                    for (p in engine.dustParticles) {
                        if (!p.active) continue
                        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f) * 0.72f
                        drawRect(
                            color = dustTint.copy(alpha = alpha),
                            topLeft = Offset(p.x * scaleX, groundY - p.y * scaleY),
                            size = Size(p.size * scaleX * 0.8f, p.size * scaleX * 0.8f)
                        )
                    }
                }

                val blinkHidden = !engine.isDead && engine.invulnerableTimer > 0f && ((tick / 3) % 2 == 0)
                val dinoAlpha = if (blinkHidden) 0.35f else 1f
                val dinoBottom = groundY - engine.dinoY * scaleY
                val dinoPx = ((GameEngine.DINO_STAND_HEIGHT * scaleY) / PixelSprites.STAND_GRID_HEIGHT).coerceAtLeast(2.4f)
                val pose = if (isDeadImpact || engine.isDead) DinoPose.DEAD else engine.currentDinoPose
                drawDino(
                    x = engine.dinoX * scaleX,
                    bottomY = dinoBottom,
                    pixelSize = dinoPx,
                    skin = skin,
                    pose = pose,
                    alpha = dinoAlpha,
                    monochrome = appPalette.isMonochrome,
                    isNight = worldPalette.isNight
                )

                val heartSize = (size.height * 0.056f).coerceIn(20f, 30f)
                val startX = 22.dp.toPx()
                val heartY = 16.dp.toPx()
                for (h in 0 until 3) {
                    drawPixelHeart(
                        x = startX + h * (heartSize + 8f),
                        y = heartY,
                        sizePx = heartSize,
                        filled = h < displayLives,
                        filledColor = appPalette.heartFilled,
                        emptyColor = appPalette.heartEmpty,
                        outlineColor = if (worldPalette.isNight) appPalette.dark else appPalette.textPrimary
                    )
                }
            }
        }

        // Translucent Editorial HUD + Bottom-Right Duck Button respecting safe insets & navigation bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Spotlight anchor for tap-to-jump playfield discovery
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
                    .fillMaxWidth(0.48f)
                    .fillMaxHeight(0.45f)
                    .onGloballyPositioned { coords ->
                        targets = targets.copy(jumpBounds = coords.boundsInRoot())
                    }
            )

            // Top-center Editorial Score Counter with 3-blink Chrome milestone flash + transient NEW BEST pill
            val hudInk = if (appPalette.isLight && worldPalette.isNight) appPalette.onPrimary else appPalette.textPrimary
            val hudMuted = if (appPalette.isLight && worldPalette.isNight) appPalette.onPrimary.copy(alpha = 0.72f) else appPalette.textMuted
            val isMilestoneFlashing = milestoneFlashTimer > 0f
            val milestoneVisible = !isMilestoneFlashing || ((milestoneFlashTimer / 0.17f).toInt() % 2 == 0)
            val scoreText = if (isMilestoneFlashing) {
                milestoneLockedScore.toString().padStart(5, '0')
            } else {
                displayScore.toString().padStart(5, '0')
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${strings.bestScoreLabel} ${maxOf(bestScore, displayScore).toString().padStart(5, '0')}",
                        color = hudMuted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = scoreText,
                        fontFamily = PixelDisplayFontFamily,
                        fontSize = 24.sp,
                        color = hudInk,
                        modifier = Modifier
                            .testTag("hud_score")
                            .alpha(if (milestoneVisible) 1f else 0.15f)
                    )
                }

                AnimatedVisibility(
                    visible = newBestBannerTimer > 0f,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    EditorialPillBadge(
                        text = strings.liveNewBestBadge,
                        icon = Icons.Filled.AutoAwesome,
                        containerColor = appPalette.primary,
                        borderColor = appPalette.primary,
                        textColor = appPalette.onPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Minimal Top-right Pause Button
            EditorialIconButton(
                icon = Icons.Filled.Pause,
                contentDescription = strings.pauseTitle,
                onClick = { if (!isDeadImpact) onPause() },
                testTag = "pause_button",
                containerColor = appPalette.panel.copy(alpha = 0.78f),
                iconTint = appPalette.textPrimary,
                borderColor = appPalette.border,
                shapeRadius = 24.dp,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // Clean Corner DUCK / Fast-Fall Button (zero conflict with tap-to-jump playfield)
            val duckSizeDp = (60f * settings.controlSizeScale).coerceAtLeast(48f).dp
            val duckBg = if (duckPressed) appPalette.primary else appPalette.panel
            val duckContentTint = if (duckPressed) appPalette.onPrimary else appPalette.textPrimary
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(duckSizeDp)
                    .testTag("duck_control_button")
                    .onGloballyPositioned { coords ->
                        targets = targets.copy(duckBounds = coords.boundsInRoot())
                    }
                    .clip(CircleShape)
                    .background(duckBg.copy(alpha = if (duckPressed) 0.94f else settings.controlOpacity))
                    .border(
                        width = if (duckPressed) 2.dp else 1.dp,
                        color = if (duckPressed) appPalette.primary else appPalette.border,
                        shape = CircleShape
                    )
                    .pointerInput(isPaused, isDeadImpact) {
                        if (isPaused || isDeadImpact) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                                val anyDown = event.changes.any { it.pressed }
                                if (anyDown != duckPressed) {
                                    duckPressed = anyDown
                                    engine.onDuckStateChanged(anyDown)
                                    if (anyDown) audioEngine.playEvent(SoundEvent.DUCK)
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDownward,
                        contentDescription = strings.duckLabel,
                        tint = duckContentTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.duckLabel,
                        color = duckContentTint,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        // Frosted Minimal Pause Overlay Dialog
        if (showPauseOverlay && !isDeadImpact) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(appPalette.dark.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("pause_overlay"),
                contentAlignment = Alignment.Center
            ) {
                PixelPanel(
                    borderColor = appPalette.border,
                    modifier = Modifier.width(300.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.width(268.dp)
                    ) {
                        Text(
                            text = strings.pauseTitle,
                            color = appPalette.textPrimary,
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        PixelButton(
                            text = strings.continueGame,
                            icon = Icons.Filled.PlayArrow,
                            onClick = onResume,
                            testTag = "pause_continue_button",
                            containerColor = appPalette.primary,
                            contentColor = appPalette.onPrimary,
                            modifier = Modifier.width(240.dp)
                        )
                        PixelButton(
                            text = strings.restartGame,
                            icon = Icons.Filled.Refresh,
                            onClick = {
                                engine.reset()
                                displayScore = 0
                                displayLives = 3
                                isDeadImpact = false
                                milestoneFlashTimer = 0f
                                hasShownNewBestPill = false
                                newBestBannerTimer = 0f
                                onRestart()
                            },
                            testTag = "pause_restart_button",
                            containerColor = appPalette.secondary,
                            contentColor = appPalette.onSecondary,
                            modifier = Modifier.width(240.dp)
                        )
                        PixelButton(
                            text = strings.navSettings,
                            icon = Icons.Filled.Settings,
                            onClick = onOpenSettingsFromPause,
                            testTag = "pause_settings_button",
                            containerColor = appPalette.bg,
                            contentColor = appPalette.textPrimary,
                            borderColor = appPalette.border,
                            modifier = Modifier.width(240.dp)
                        )
                        PixelButton(
                            text = strings.mainMenu,
                            icon = Icons.Filled.Home,
                            onClick = onExitToMenu,
                            testTag = "pause_main_menu_button",
                            containerColor = appPalette.disabledContainer,
                            contentColor = appPalette.textPrimary,
                            borderColor = appPalette.border,
                            modifier = Modifier.width(240.dp)
                        )
                    }
                }
            }
        }
    }
}
