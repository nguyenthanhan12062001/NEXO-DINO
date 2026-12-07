package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DinoSkin
import com.example.data.LocalizedStrings
import com.example.game.DinoPose
import com.example.game.PixelSprites
import com.example.game.PixelSprites.drawDino
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette

@Composable
fun SkinSelectorScreen(
    strings: LocalizedStrings,
    selectedSkinId: String,
    unlockedSkinIds: Set<String>,
    onSelectSkin: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val palette = LocalNexoPalette.current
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
            .background(palette.bg)
            .testTag("skin_selector_screen")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Minimal Editorial Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                EditorialIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = onBack,
                    testTag = "skin_back_button"
                )
                Text(
                    text = strings.characterSelectTitle,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                EditorialPillBadge(
                    text = "${unlockedSkinIds.size}/${skins.size} ${strings.unlockedLabel}",
                    containerColor = palette.panel,
                    borderColor = palette.border,
                    textColor = palette.textMuted
                )
            }

            // 2-Column Editorial Showcase: Left live spotlight + Right 2x3 Skin Grid
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Left Live Pedestal Card
                PixelPanel(
                    borderColor = if (isEquipped) palette.primary else palette.border,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            EditorialIconButton(
                                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous",
                                onClick = { previewIndex = (previewIndex - 1 + skins.size) % skins.size },
                                testTag = "skin_prev_button"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.bg)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val p = (size.minDimension / 30f).coerceAtLeast(2.6f)
                                    val bottomY = size.height * 0.86f
                                    val dinoX = size.width * 0.5f - p * (PixelSprites.STAND_GRID_WIDTH * 0.5f)
                                    val pose = if (!isUnlocked) {
                                        DinoPose.IDLE
                                    } else if ((animTime * 6f).toInt() % 2 == 0) {
                                        DinoPose.RUN_1
                                    } else {
                                        DinoPose.RUN_2
                                    }
                                    drawDino(
                                        x = dinoX,
                                        bottomY = bottomY,
                                        pixelSize = p,
                                        skin = currentPreview,
                                        pose = pose,
                                        isBlinking = (animTime % 3.2f) > 3.05f,
                                        alpha = if (isUnlocked) 1f else 0.38f,
                                        monochrome = palette.isMonochrome,
                                        isNight = !palette.isLight
                                    )
                                }
                                if (!isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = strings.lockedLabel,
                                        tint = palette.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            EditorialIconButton(
                                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next",
                                onClick = { previewIndex = (previewIndex + 1) % skins.size },
                                testTag = "skin_next_button"
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = DinoSkin.localizedName(currentPreview.id, strings),
                                    color = palette.textPrimary,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                EditorialPillBadge(
                                    text = when {
                                        isEquipped -> strings.selectedBadge
                                        isUnlocked -> strings.unlockedLabel
                                        else -> strings.lockedLabel
                                    },
                                    containerColor = if (isUnlocked) palette.success.copy(alpha = 0.16f) else palette.danger.copy(alpha = 0.16f),
                                    borderColor = if (isUnlocked) palette.success else palette.danger,
                                    textColor = if (isUnlocked) palette.success else palette.danger
                                )
                            }

                            Text(
                                text = if (isUnlocked) {
                                    DinoSkin.localizedDescription(currentPreview.id, strings)
                                } else {
                                    String.format(strings.unlockRequirementTemplate, currentPreview.unlockScore)
                                },
                                color = palette.textMuted,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        PixelButton(
                            text = if (isEquipped) strings.selectedBadge else strings.selectButton,
                            icon = if (isEquipped) Icons.Filled.Check else null,
                            enabled = isUnlocked && !isEquipped,
                            onClick = { onSelectSkin(currentPreview.id) },
                            testTag = "skin_select_button",
                            fontSizeSp = 14,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Right 2x3 Skin Grid Selector
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    skins.chunked(2).forEachIndexed { rowIdx, rowSkins ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowSkins.forEachIndexed { colIdx, skin ->
                                val idx = rowIdx * 2 + colIdx
                                val unlocked = skin.id in unlockedSkinIds
                                val activePreview = idx == previewIndex
                                val equipped = skin.id == selectedSkinId
                                SkinGridCard(
                                    skin = skin,
                                    label = DinoSkin.localizedName(skin.id, strings),
                                    unlocked = unlocked,
                                    equipped = equipped,
                                    selectedPreview = activePreview,
                                    unlockHint = "${skin.unlockScore}",
                                    onClick = { previewIndex = idx },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinGridCard(
    skin: DinoSkin,
    label: String,
    unlocked: Boolean,
    equipped: Boolean,
    selectedPreview: Boolean,
    unlockHint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNexoPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selectedPreview) palette.primary.copy(alpha = 0.12f) else palette.panel)
            .border(
                width = if (selectedPreview) 2.dp else 1.dp,
                color = if (selectedPreview) palette.primary else palette.border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.bg)
                .border(1.dp, palette.border, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = (size.minDimension / 29f).coerceAtLeast(1.3f)
                drawDino(
                    x = size.width * 0.5f - p * (PixelSprites.STAND_GRID_WIDTH * 0.5f),
                    bottomY = size.height * 0.88f,
                    pixelSize = p,
                    skin = skin,
                    pose = DinoPose.IDLE,
                    alpha = if (unlocked) 1f else 0.35f,
                    monochrome = palette.isMonochrome,
                    isNight = !palette.isLight
                )
            }
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = palette.textPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (equipped) "✓" else if (unlocked) "OK" else "$unlockHint pts",
                color = if (equipped) palette.primary else palette.textMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
