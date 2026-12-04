package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import android.graphics.BitmapFactory
import com.example.R
import com.example.ui.theme.NexoColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AnimatedSplashScreen(
    isAppInitialized: Boolean,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val logoBitmap = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.img_nexo_dino_logo)?.asImageBitmap()
    }

    val entryScale = remember { Animatable(0.72f) }
    val entryAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }
    var entryCompleted by remember { mutableStateOf(false) }

    // Stage 1: Smooth Scale + Fade In
    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                entryScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                )
            }
            launch {
                entryAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
            }
        }
        entryCompleted = true
    }

    // Stage 4: Transition smoothly once both Stage 1 and real initialization are done
    LaunchedEffect(entryCompleted, isAppInitialized) {
        if (entryCompleted && isAppInitialized) {
            delay(180L) // Brief visual settle so pulse reads naturally without artificial delay
            coroutineScope {
                launch {
                    exitScale.animateTo(
                        targetValue = 1.07f,
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    exitAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                    )
                }
            }
            onFinished()
        }
    }

    // Stage 2 & 3: Subtle Pulse + Glow + Real-loading pixel indicator
    val infiniteTransition = rememberInfiniteTransition(label = "splash_loop")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.99f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    val loadingPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("splash_screen")
            .background(NexoColors.IndigoBg)
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient glow behind the official logo
        Canvas(modifier = Modifier.size(280.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NexoColors.SandyGold.copy(alpha = glowAlpha),
                        NexoColors.CoralRed.copy(alpha = glowAlpha * 0.35f),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension * 0.52f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (logoBitmap != null) {
                Image(
                    bitmap = logoBitmap,
                    contentDescription = "Nexo Dino",
                    filterQuality = FilterQuality.None,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(176.dp)
                        .graphicsLayer {
                            val s = entryScale.value * (if (entryCompleted) pulseScale else 1f)
                            scaleX = s
                            scaleY = s
                            alpha = entryAlpha.value
                        }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Minimal pixel loading dots active while initializing
            if (!isAppInitialized || !entryCompleted) {
                val activeIndex = loadingPhase.toInt() % 3
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.graphicsLayer { alpha = entryAlpha.value }
                ) {
                    for (i in 0 until 3) {
                        val isActive = i == activeIndex
                        Canvas(modifier = Modifier.size(if (isActive) 10.dp else 8.dp)) {
                            drawRect(
                                color = if (isActive) NexoColors.SandyGold else NexoColors.IndigoBorder,
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
