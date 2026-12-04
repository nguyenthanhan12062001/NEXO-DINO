package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LocalizedStrings
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.NexoColors

@Composable
fun OnboardingOverviewModal(
    strings: LocalizedStrings,
    onComplete: () -> Unit
) {
    var slideIndex by remember { mutableIntStateOf(0) }
    val slides = listOf(
        Triple(Icons.Filled.Pets, strings.onboardingSlide1Title, strings.onboardingSlide1Body),
        Triple(Icons.Filled.TouchApp, strings.onboardingSlide2Title, strings.onboardingSlide2Body),
        Triple(Icons.Filled.EmojiEvents, strings.onboardingSlide3Title, strings.onboardingSlide3Body)
    )
    val (icon, title, body) = slides[slideIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexoColors.IndigoDark.copy(alpha = 0.84f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("onboarding_modal"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = NexoColors.SandyGold,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.75f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NexoColors.SandyGold.copy(alpha = 0.16f))
                        .border(2.dp, NexoColors.SandyGold, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NexoColors.SandyGold,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = title,
                    color = NexoColors.SandyGold,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = body,
                    color = NexoColors.CreamWhite,
                    style = MaterialTheme.typography.bodyLarge
                )

                // Step indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in slides.indices) {
                        Box(
                            modifier = Modifier
                                .size(width = if (i == slideIndex) 20.dp else 8.dp, height = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (i == slideIndex) NexoColors.SandyGold else NexoColors.IndigoBorder)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = strings.onboardingSkip,
                        onClick = onComplete,
                        testTag = "onboarding_skip_button",
                        containerColor = NexoColors.IndigoDark,
                        contentColor = NexoColors.CreamMuted,
                        borderColor = NexoColors.IndigoBorder,
                        shadowColor = NexoColors.IndigoBg,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(
                        text = if (slideIndex < slides.lastIndex) strings.onboardingNext else strings.onboardingStart,
                        onClick = {
                            if (slideIndex < slides.lastIndex) slideIndex++ else onComplete()
                        },
                        testTag = "onboarding_next_button",
                        fontSizeSp = 14,
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }
    }
}

@Composable
fun FeatureDiscoveryOverlay(
    targetBounds: Rect?,
    title: String,
    body: String,
    stepLabel: String,
    strings: LocalizedStrings,
    onNext: () -> Unit,
    onSkip: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onNext
            )
            .testTag("feature_discovery_overlay")
    ) {
        // Spotlight cutout around the live UI target
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = NexoColors.IndigoDark.copy(alpha = 0.78f))
            if (targetBounds != null && targetBounds.width > 0f && targetBounds.height > 0f) {
                val pad = 10.dp.toPx()
                val left = (targetBounds.left - pad).coerceAtLeast(0f)
                val top = (targetBounds.top - pad).coerceAtLeast(0f)
                val w = targetBounds.width + pad * 2f
                val h = targetBounds.height + pad * 2f
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = NexoColors.SandyGold,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        // Coach mark card positioned away from bottom controls so target remains unobstructed
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            PixelPanel(
                borderColor = NexoColors.SandyGold,
                modifier = Modifier
                    .padding(top = 48.dp)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(0.72f)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = title,
                            color = NexoColors.SandyGold,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stepLabel,
                            color = NexoColors.CreamMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(
                        text = body,
                        color = NexoColors.CreamWhite,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (onSkip != null) {
                            PixelButton(
                                text = strings.onboardingSkip,
                                onClick = onSkip,
                                containerColor = NexoColors.IndigoDark,
                                contentColor = NexoColors.CreamMuted,
                                borderColor = NexoColors.IndigoBorder,
                                shadowColor = NexoColors.IndigoBg,
                                fontSizeSp = 12,
                                minHeight = 40.dp,
                                modifier = Modifier.width(104.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        PixelButton(
                            text = strings.onboardingGotIt,
                            onClick = onNext,
                            testTag = "discovery_got_it_button",
                            fontSizeSp = 13,
                            minHeight = 40.dp,
                            modifier = Modifier.width(128.dp)
                        )
                    }
                }
            }
        }
    }
}
