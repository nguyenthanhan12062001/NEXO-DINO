package com.example.ui.screens

import android.view.SurfaceView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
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
import com.example.game.GameEngine
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDesertEnvironment
import com.example.game.PixelSprites.drawDino
import com.example.game.PixelSprites.drawObstacle
import com.example.game.PixelSprites.drawPixelHeart
import com.example.hardware.AdaptiveDisplayController
import com.example.hardware.RuntimeOptimizationState
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.NexoColors
import com.example.ui.theme.PixelDisplayFontFamily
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
    var displayScore by remember { mutableIntStateOf(0) }
    var displayLives by remember { mutableIntStateOf(3) }
    var jumpPressed by remember { mutableStateOf(false) }
    var duckPressed by remember { mutableStateOf(false) }
    var targets by remember { mutableStateOf(GameplayDiscoveryTargets()) }

    LaunchedEffect(targets) {
        onDiscoveryTargetsChanged(targets)
    }

    // Active VSYNC game loop: runs ONLY when not paused and app is foregrounded
    LaunchedEffect(isPaused, runtimeOptimization.isForeground) {
        if (isPaused || !runtimeOptimization.isForeground) return@LaunchedEffect
        var lastNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastNs != 0L) {
                    val dtNs = (frameNs - lastNs).coerceAtLeast(1_000_000L)
                    val dtMs = dtNs / 1_000_000f
                    displayController.reportFrameDurationMs(dtMs)

                    val events = engine.step(
                        rawDt = dtNs / 1_000_000_000f,
                        maxDustParticles = runtimeOptimization.effectiveDustParticles,
                        maxSpeedLines = runtimeOptimization.effectiveSpeedLines,
                        pixelEffectsEnabled = settings.pixelEffectEnabled
                    )

                    if (events.jumped) audioEngine.playEvent(SoundEvent.JUMP)
                    if (events.landed) audioEngine.playEvent(SoundEvent.LAND)
                    if (events.hitObstacle) {
                        audioEngine.playEvent(SoundEvent.HIT)
                        audioEngine.vibrateImpact(heavy = true)
                    }
                    if (events.milestoneReached != null) {
                        audioEngine.playEvent(SoundEvent.MILESTONE)
                    }
                    displayScore = engine.score
                    displayLives = engine.lives
                    renderTick++

                    if (events.gameOver) {
                        onGameOver(
                            engine.score,
                            engine.survivalSeconds.toInt(),
                            engine.obstaclesPassed
                        )
                    }
                }
                lastNs = frameNs
            }
        }
    }

    val palette = PixelSprites.paletteFor(settings.backgroundTheme, displayScore)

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

        // Full-bleed 75-80% playfield Canvas
        val shakePx = if (settings.screenShakeEnabled && engine.traumaShake > 0f) {
            val mag = engine.traumaShake * engine.traumaShake * 14f
            Offset(
                x = sin(renderTick * 1.9f) * mag,
                y = sin(renderTick * 2.7f) * mag * 0.7f
            )
        } else {
            Offset.Zero
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = shakePx.x
                    translationY = shakePx.y
                }
        ) {
            // Read tick so Compose redraws Canvas strictly in sync with simulation frame
            val tick = renderTick
            val groundY = size.height * 0.77f
            val scaleX = size.width / GameEngine.WORLD_WIDTH
            val scaleY = (groundY / 320f).coerceIn(0.6f, 2.2f)

            drawDesertEnvironment(
                palette = palette,
                groundY = groundY,
                cloudOffsetRatio = (engine.cloudScrollOffset / GameEngine.WORLD_WIDTH),
                mountainOffsetRatio = (engine.mountainScrollOffset / GameEngine.WORLD_WIDTH),
                groundOffsetRatio = (engine.groundScrollOffset / GameEngine.WORLD_WIDTH)
            )

            // Speed lines when running fast
            if (settings.pixelEffectEnabled) {
                for (line in engine.speedLines) {
                    if (!line.active) continue
                    val lx = line.x * scaleX
                    val ly = groundY - line.y * scaleY
                    drawRect(
                        color = NexoColors.CreamWhite.copy(alpha = 0.25f),
                        topLeft = Offset(lx, ly),
                        size = Size(line.length * scaleX, 3f)
                    )
                }
            }

            // Obstacles
            for (obs in engine.obstacles) {
                if (!obs.active) continue
                drawObstacle(
                    kind = obs.kind,
                    x = obs.x * scaleX,
                    bottomY = groundY - obs.yOffset * scaleY,
                    width = obs.width * scaleX,
                    height = obs.height * scaleY,
                    wingPhase = obs.wingPhase
                )
            }

            // Dust particles
            if (settings.pixelEffectEnabled) {
                for (p in engine.dustParticles) {
                    if (!p.active) continue
                    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f) * 0.75f
                    drawRect(
                        color = NexoColors.CreamWhite.copy(alpha = alpha),
                        topLeft = Offset(p.x * scaleX, groundY - p.y * scaleY),
                        size = Size(p.size * scaleX * 0.8f, p.size * scaleX * 0.8f)
                    )
                }
            }

            // T-Rex Character (blink alpha during invulnerability frames)
            val blinkHidden = engine.invulnerableTimer > 0f && ((tick / 3) % 2 == 0)
            val dinoAlpha = if (blinkHidden) 0.35f else 1f
            val dinoBottom = groundY - engine.dinoY * scaleY
            val dinoPx = ((GameEngine.DINO_STAND_HEIGHT * scaleY) / 16f).coerceAtLeast(3.5f)
            val squashStretchY = if (engine.squashTimer > 0f) 0.88f else 1f
            val legStep = if (engine.dinoY > 2f) 0 else ((engine.runAnimTimer * 8f).toInt() % 2) + 1
            drawDino(
                x = GameEngine.DINO_X * scaleX,
                bottomY = dinoBottom,
                pixelSize = dinoPx * squashStretchY,
                skin = skin,
                isDucking = engine.isDucking && engine.dinoY <= 2f,
                isExhausted = false,
                legStep = legStep,
                isBlinking = false,
                breathOffsetPx = 0f,
                tailPhase = legStep,
                alpha = dinoAlpha
            )

            // Subtle top-left Hearts on Canvas OR crisp HUD row
            val heartSize = (size.height * 0.062f).coerceIn(22f, 34f)
            val startX = 24.dp.toPx()
            val heartY = 16.dp.toPx()
            for (h in 0 until 3) {
                drawPixelHeart(
                    x = startX + h * (heartSize + 10f),
                    y = heartY,
                    sizePx = heartSize,
                    filled = h < displayLives
                )
            }
        }

        // Top HUD + Bottom Touch Controls respecting safe insets
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Top-center Score & Best Score
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Text(
                    text = displayScore.toString().padStart(5, '0'),
                    fontFamily = PixelDisplayFontFamily,
                    fontSize = 26.sp,
                    color = NexoColors.CreamWhite,
                    modifier = Modifier.testTag("hud_score")
                )
                Text(
                    text = "${strings.bestScoreLabel}: ${maxOf(bestScore, displayScore).toString().padStart(5, '0')}",
                    color = NexoColors.SandyGold,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Top-right Pause Button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("pause_button")
                    .clip(CircleShape)
                    .background(NexoColors.IndigoBg.copy(alpha = 0.58f))
                    .border(2.dp, NexoColors.CreamWhite.copy(alpha = 0.7f), CircleShape)
                    .clickable(onClick = onPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = strings.pauseTitle,
                    tint = NexoColors.CreamWhite,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Bottom-left JUMP circular touch control
            val controlSizeDp = (82f * settings.controlSizeScale).dp
            val jumpColor = if (jumpPressed) NexoColors.SandyGoldBright else NexoColors.SandyGold
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(controlSizeDp)
                    .testTag("jump_control_button")
                    .onGloballyPositioned { coords ->
                        targets = targets.copy(jumpBounds = coords.boundsInRoot())
                    }
                    .clip(CircleShape)
                    .background(jumpColor.copy(alpha = if (jumpPressed) 0.92f else settings.controlOpacity))
                    .border(
                        width = if (jumpPressed) 3.dp else 2.dp,
                        color = NexoColors.CreamWhite.copy(alpha = 0.85f),
                        shape = CircleShape
                    )
                    .pointerInput(isPaused) {
                        if (isPaused) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val anyDown = event.changes.any { it.pressed }
                                if (anyDown && !jumpPressed) {
                                    jumpPressed = true
                                    engine.onJumpPressed()
                                } else if (!anyDown && jumpPressed) {
                                    jumpPressed = false
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = strings.jumpLabel,
                        tint = NexoColors.IndigoBg,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = strings.jumpLabel,
                        color = NexoColors.IndigoBg,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }

            // Bottom-right DUCK circular touch control
            val duckColor = if (duckPressed) NexoColors.SkyBlue else NexoColors.DuckBlue
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(controlSizeDp)
                    .testTag("duck_control_button")
                    .onGloballyPositioned { coords ->
                        targets = targets.copy(duckBounds = coords.boundsInRoot())
                    }
                    .clip(CircleShape)
                    .background(duckColor.copy(alpha = if (duckPressed) 0.92f else settings.controlOpacity))
                    .border(
                        width = if (duckPressed) 3.dp else 2.dp,
                        color = NexoColors.CreamWhite.copy(alpha = 0.85f),
                        shape = CircleShape
                    )
                    .pointerInput(isPaused) {
                        if (isPaused) return@pointerInput
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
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
                        tint = NexoColors.CreamWhite,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = strings.duckLabel,
                        color = NexoColors.CreamWhite,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }

        // Pause Overlay Dialog
        if (showPauseOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NexoColors.IndigoDark.copy(alpha = 0.72f))
                    .testTag("pause_overlay"),
                contentAlignment = Alignment.Center
            ) {
                PixelPanel(
                    borderColor = NexoColors.SandyGold,
                    modifier = Modifier.width(300.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.width(268.dp)
                    ) {
                        Text(
                            text = strings.pauseTitle,
                            color = NexoColors.SandyGold,
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        PixelButton(
                            text = strings.continueGame,
                            icon = Icons.Filled.PlayArrow,
                            onClick = onResume,
                            testTag = "pause_continue_button",
                            containerColor = NexoColors.ContinueGreen,
                            contentColor = NexoColors.CreamWhite,
                            borderColor = Color(0xFF7BE0A0),
                            shadowColor = NexoColors.ContinueGreenDark,
                            modifier = Modifier.width(240.dp)
                        )
                        PixelButton(
                            text = strings.restartGame,
                            icon = Icons.Filled.Refresh,
                            onClick = {
                                engine.reset()
                                displayScore = 0
                                displayLives = 3
                                onRestart()
                            },
                            testTag = "pause_restart_button",
                            containerColor = NexoColors.SandyGold,
                            contentColor = NexoColors.IndigoBg,
                            modifier = Modifier.width(240.dp)
                        )
                        PixelButton(
                            text = strings.navSettings,
                            icon = Icons.Filled.Settings,
                            onClick = onOpenSettingsFromPause,
                            testTag = "pause_settings_button",
                            containerColor = NexoColors.DuckBlue,
                            contentColor = NexoColors.CreamWhite,
                            borderColor = NexoColors.SkyBlue,
                            shadowColor = NexoColors.DuckBlueDark,
                            modifier = Modifier.width(240.dp)
                        )
                        PixelButton(
                            text = strings.mainMenu,
                            icon = Icons.Filled.Home,
                            onClick = onExitToMenu,
                            testTag = "pause_main_menu_button",
                            containerColor = NexoColors.HeartLostGray,
                            contentColor = NexoColors.CreamWhite,
                            borderColor = NexoColors.IndigoBorder,
                            shadowColor = NexoColors.IndigoDark,
                            modifier = Modifier.width(240.dp)
                        )
                    }
                }
            }
        }
    }
}
