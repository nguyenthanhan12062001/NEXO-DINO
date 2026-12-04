package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DinoSkin
import com.example.data.LocalizedStrings
import com.example.game.PixelSprites.drawDino
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.NexoColors
import kotlin.math.sin

@Composable
fun SkinSelectorScreen(
    strings: LocalizedStrings,
    selectedSkinId: String,
    unlockedSkinIds: Set<String>,
    onSelectSkin: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val skins = DinoSkin.ALL_SKINS
    var previewIndex by remember(selectedSkinId) {
        mutableIntStateOf(skins.indexOfFirst { it.id == selectedSkinId }.coerceAtLeast(0))
    }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) animTime += ((ns - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNs = ns
            }
        }
    }

    val currentPreview = skins[previewIndex]
    val isUnlocked = currentPreview.id in unlockedSkinIds
    val isEquipped = currentPreview.id == selectedSkinId

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexoColors.IndigoBg)
            .testTag("skin_selector_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Header
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .testTag("skin_back_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(NexoColors.IndigoPanel)
                        .border(2.dp, NexoColors.IndigoBorder, RoundedCornerShape(10.dp))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backButton,
                        tint = NexoColors.CreamWhite
                    )
                }
                Text(
                    text = strings.characterSelectTitle,
                    color = NexoColors.SandyGold,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Center Card Preview + Left/Right Arrows
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 560.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("skin_prev_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(NexoColors.IndigoPanel)
                        .border(2.dp, NexoColors.IndigoBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            previewIndex = (previewIndex - 1 + skins.size) % skins.size
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = NexoColors.CreamWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }

                PixelPanel(
                    borderColor = if (isEquipped) NexoColors.SandyGold else NexoColors.IndigoBorder,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NexoColors.IndigoBg)
                                .border(2.dp, NexoColors.IndigoBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val p = (size.minDimension / 20f).coerceAtLeast(3.5f)
                                val bottomY = size.height * 0.84f
                                val dinoX = size.width * 0.5f - p * 5.5f
                                drawDino(
                                    x = dinoX,
                                    bottomY = bottomY,
                                    pixelSize = p,
                                    skin = currentPreview,
                                    isDucking = false,
                                    isExhausted = false,
                                    legStep = if (isUnlocked) ((animTime * 5f).toInt() % 2) + 1 else 0,
                                    isBlinking = (animTime % 3.2f) > 3.05f,
                                    breathOffsetPx = sin(animTime * 3f) * 1.5f,
                                    tailPhase = (animTime * 2f).toInt(),
                                    alpha = if (isUnlocked) 1f else 0.4f
                                )
                            }
                            if (!isUnlocked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = strings.lockedLabel,
                                    tint = NexoColors.SandyGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = DinoSkin.localizedName(currentPreview.id, strings),
                                color = NexoColors.CreamWhite,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isUnlocked) NexoColors.ContinueGreen.copy(alpha = 0.2f)
                                        else NexoColors.CoralRed.copy(alpha = 0.2f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isUnlocked) NexoColors.ContinueGreen else NexoColors.CoralRed,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = when {
                                        isEquipped -> strings.selectedBadge
                                        isUnlocked -> strings.unlockedLabel
                                        else -> strings.lockedLabel
                                    },
                                    color = if (isUnlocked) NexoColors.ContinueGreen else NexoColors.CoralRed,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            if (!isUnlocked) {
                                Text(
                                    text = String.format(strings.unlockRequirementTemplate, currentPreview.unlockScore),
                                    color = NexoColors.CreamMuted,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            PixelButton(
                                text = if (isEquipped) strings.selectedBadge else strings.selectButton,
                                icon = if (isEquipped) Icons.Filled.Check else null,
                                enabled = isUnlocked && !isEquipped,
                                onClick = { onSelectSkin(currentPreview.id) },
                                testTag = "skin_select_button",
                                fontSizeSp = 14,
                                modifier = Modifier.width(160.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("skin_next_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(NexoColors.IndigoPanel)
                        .border(2.dp, NexoColors.IndigoBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            previewIndex = (previewIndex + 1) % skins.size
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = NexoColors.CreamWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            // Bottom Thumbnail Strip + BACK button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    skins.forEachIndexed { idx, skin ->
                        val unlocked = skin.id in unlockedSkinIds
                        val activePreview = idx == previewIndex
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NexoColors.IndigoPanel)
                                .border(
                                    width = if (activePreview) 2.5.dp else 1.5.dp,
                                    color = if (activePreview) NexoColors.SandyGold else NexoColors.IndigoBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { previewIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val p = (size.minDimension / 20f).coerceAtLeast(2f)
                                drawDino(
                                    x = size.width * 0.5f - p * 5.5f,
                                    bottomY = size.height * 0.85f,
                                    pixelSize = p,
                                    skin = skin,
                                    isDucking = false,
                                    isExhausted = false,
                                    legStep = 0,
                                    isBlinking = false,
                                    breathOffsetPx = 0f,
                                    tailPhase = 0,
                                    alpha = if (unlocked) 1f else 0.35f
                                )
                            }
                            if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = strings.lockedLabel,
                                    tint = NexoColors.SandyGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                PixelButton(
                    text = strings.backButton,
                    onClick = onBack,
                    containerColor = NexoColors.IndigoPanel,
                    contentColor = NexoColors.CreamWhite,
                    borderColor = NexoColors.IndigoBorder,
                    shadowColor = NexoColors.IndigoDark,
                    fontSizeSp = 13,
                    modifier = Modifier.width(120.dp)
                )
            }
        }
    }
}
