package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppearanceTheme
import com.example.data.BackgroundTheme
import com.example.data.CustomThemeColors
import com.example.data.DinoSkin
import com.example.data.FpsPreference
import com.example.data.GameSettings
import com.example.data.LocalizedStrings
import com.example.hardware.RuntimeOptimizationState
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSlider
import com.example.ui.components.PixelSwitch
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.NexoThemePalettes

@Composable
fun SettingsScreen(
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    settings: GameSettings,
    runtimeOptimization: RuntimeOptimizationState,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onOpenSkinSelector: () -> Unit,
    onSetAppearanceTheme: (AppearanceTheme) -> Unit,
    onSetCustomThemeColors: (CustomThemeColors) -> Unit,
    onSetBackgroundTheme: (BackgroundTheme) -> Unit,
    onSetFpsPreference: (FpsPreference) -> Unit,
    onResetSettings: () -> Unit,
    onClearRecords: () -> Unit
) {
    BackHandler { onBack() }

    val palette = LocalNexoPalette.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("settings_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Header row: Back top-left + Gear & Title centered
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .testTag("settings_back_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.panel)
                        .border(2.dp, palette.border, RoundedCornerShape(10.dp))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backButton,
                        tint = palette.textPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.settingsTitle,
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            PixelPanel(
                borderColor = palette.border,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // GROUP 1: AUDIO
                    item {
                        SettingsGroupCard(title = strings.audioGroup) {
                            SettingsToggleRow(
                                icon = Icons.Filled.GraphicEq,
                                label = strings.soundEffects,
                                checked = settings.soundEffectsEnabled,
                                testTag = "toggle_sfx",
                                onCheckedChange = { v -> onUpdateSettings { it.copy(soundEffectsEnabled = v) } }
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.MusicNote,
                                label = strings.backgroundMusic,
                                checked = settings.backgroundMusicEnabled,
                                testTag = "toggle_bgm",
                                onCheckedChange = { v -> onUpdateSettings { it.copy(backgroundMusicEnabled = v) } }
                            )
                            SettingsSliderRow(
                                icon = Icons.AutoMirrored.Filled.VolumeUp,
                                label = strings.masterVolume,
                                value = settings.masterVolume,
                                valueText = "${(settings.masterVolume * 100).toInt()}%",
                                valueRange = 0f..1f,
                                onValueChange = { v -> onUpdateSettings { it.copy(masterVolume = v) } }
                            )
                        }
                    }

                    // GROUP 2: GAMEPLAY (Controls, Vibration, Shake, FPS, Language)
                    item {
                        SettingsGroupCard(title = strings.gameplayGroup) {
                            SettingsSliderRow(
                                icon = Icons.Filled.AspectRatio,
                                label = strings.controlSize,
                                value = settings.controlSizeScale,
                                valueText = "${(settings.controlSizeScale * 100).toInt()}%",
                                valueRange = 0.8f..1.3f,
                                onValueChange = { v -> onUpdateSettings { it.copy(controlSizeScale = v) } }
                            )
                            SettingsSliderRow(
                                icon = Icons.Filled.Opacity,
                                label = strings.controlOpacity,
                                value = settings.controlOpacity,
                                valueText = "${(settings.controlOpacity * 100).toInt()}%",
                                valueRange = 0.35f..0.95f,
                                onValueChange = { v -> onUpdateSettings { it.copy(controlOpacity = v) } }
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.Vibration,
                                label = strings.vibration,
                                checked = settings.vibrationEnabled,
                                testTag = "toggle_vibration",
                                onCheckedChange = { v -> onUpdateSettings { it.copy(vibrationEnabled = v) } }
                            )
                            SettingsToggleRow(
                                icon = Icons.Filled.Waves,
                                label = strings.screenShake,
                                checked = settings.screenShakeEnabled,
                                testTag = "toggle_shake",
                                onCheckedChange = { v -> onUpdateSettings { it.copy(screenShakeEnabled = v) } }
                            )

                            SettingsChipSelectorRow(
                                icon = Icons.Filled.Speed,
                                label = "${strings.fpsMode} (${runtimeOptimization.targetFrameRateHz.toInt()} Hz)",
                                options = buildFpsOptions(runtimeOptimization.maxRefreshRateHz),
                                selectedOption = settings.fpsPreference,
                                labelFor = { it.localizedName(strings, runtimeOptimization.maxRefreshRateHz) },
                                onSelect = onSetFpsPreference
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("settings_language_row")
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showLanguageDialog = true }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.languageSetting,
                                    tint = palette.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = strings.languageSetting,
                                    color = palette.textPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.dark)
                                        .border(1.5.dp, palette.primary, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${currentLanguage.nativeName} (${currentLanguage.displayCode})",
                                        color = palette.primary,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    // GROUP 3: APPEARANCE (Palette, Custom Colors, Character Skin, Background Theme, FX)
                    item {
                        SettingsGroupCard(title = strings.appearanceGroup) {
                            SettingsChipSelectorRow(
                                icon = Icons.Filled.Palette,
                                label = strings.appearanceThemeLabel,
                                options = AppearanceTheme.entries,
                                selectedOption = settings.appearanceTheme,
                                labelFor = { it.localizedName(strings) },
                                onSelect = { selected ->
                                    onSetAppearanceTheme(selected)
                                    if (selected == AppearanceTheme.CUSTOM) {
                                        showCustomColorDialog = true
                                    }
                                },
                                chipTestTagPrefix = "appearance_theme_"
                            )

                            if (settings.appearanceTheme == AppearanceTheme.CUSTOM) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ColorSwatchDot(Color(settings.customThemeColors.primaryHex))
                                        ColorSwatchDot(Color(settings.customThemeColors.backgroundHex))
                                        ColorSwatchDot(Color(settings.customThemeColors.surfaceHex))
                                        ColorSwatchDot(Color(settings.customThemeColors.skyHex))
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    PixelButton(
                                        text = strings.customColorsButton,
                                        icon = Icons.Filled.ColorLens,
                                        onClick = { showCustomColorDialog = true },
                                        testTag = "edit_custom_colors_button",
                                        fontSizeSp = 12,
                                        minHeight = 42.dp
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenSkinSelector)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Pets,
                                    contentDescription = strings.characterSkin,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = strings.characterSkin,
                                    color = palette.textPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.dark)
                                        .border(1.5.dp, palette.secondary, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = DinoSkin.localizedName(settings.selectedSkinId, strings),
                                        color = palette.textPrimary,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            SettingsChipSelectorRow(
                                icon = Icons.Filled.Landscape,
                                label = strings.backgroundTheme,
                                options = BackgroundTheme.entries,
                                selectedOption = settings.backgroundTheme,
                                labelFor = { it.localizedName(strings) },
                                onSelect = onSetBackgroundTheme
                            )

                            SettingsToggleRow(
                                icon = Icons.Filled.AutoAwesome,
                                label = strings.pixelEffect,
                                checked = settings.pixelEffectEnabled,
                                testTag = "toggle_pixel_fx",
                                onCheckedChange = { v -> onUpdateSettings { it.copy(pixelEffectEnabled = v) } }
                            )
                        }
                    }

                    // GROUP 4: DATA
                    item {
                        SettingsGroupCard(title = strings.dataGroup) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PixelButton(
                                    text = strings.resetSettings,
                                    icon = Icons.Filled.Restore,
                                    onClick = { showResetConfirm = true },
                                    testTag = "reset_settings_button",
                                    containerColor = palette.secondary,
                                    contentColor = palette.onSecondary,
                                    borderColor = palette.secondaryBright,
                                    shadowColor = palette.secondaryDark,
                                    fontSizeSp = 13,
                                    modifier = Modifier.weight(1f)
                                )
                                PixelButton(
                                    text = strings.clearRecords,
                                    icon = Icons.Filled.DeleteForever,
                                    onClick = { showClearConfirm = true },
                                    testTag = "clear_records_button",
                                    containerColor = palette.danger,
                                    contentColor = palette.onDanger,
                                    borderColor = palette.dangerBorder,
                                    shadowColor = palette.dangerDark,
                                    fontSizeSp = 13,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showLanguageDialog) {
            LanguagePickerModal(
                strings = strings,
                selectedLanguage = currentLanguage,
                onSelect = { lang ->
                    onSelectLanguage(lang)
                    showLanguageDialog = false
                },
                onDismiss = { showLanguageDialog = false }
            )
        }

        if (showCustomColorDialog) {
            CustomPaletteEditorDialog(
                strings = strings,
                initialColors = settings.customThemeColors,
                onApply = { customColors ->
                    onSetCustomThemeColors(customColors)
                    showCustomColorDialog = false
                },
                onDismiss = { showCustomColorDialog = false }
            )
        }

        if (showResetConfirm) {
            PixelConfirmDialog(
                title = strings.confirmResetTitle,
                body = strings.confirmResetBody,
                confirmLabel = strings.confirmAction,
                cancelLabel = strings.cancelAction,
                onConfirm = {
                    onResetSettings()
                    showResetConfirm = false
                },
                onDismiss = { showResetConfirm = false }
            )
        }

        if (showClearConfirm) {
            PixelConfirmDialog(
                title = strings.confirmClearTitle,
                body = strings.confirmClearBody,
                confirmLabel = strings.confirmAction,
                cancelLabel = strings.cancelAction,
                destructive = true,
                onConfirm = {
                    onClearRecords()
                    showClearConfirm = false
                },
                onDismiss = { showClearConfirm = false }
            )
        }
    }
}

@Composable
private fun ColorSwatchDot(color: Color) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(color)
            .border(1.5.dp, palette.border, RoundedCornerShape(5.dp))
    )
}

@Composable
private fun CustomPaletteEditorDialog(
    strings: LocalizedStrings,
    initialColors: CustomThemeColors,
    onApply: (CustomThemeColors) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNexoPalette.current
    var draft by remember(initialColors) { mutableStateOf(initialColors) }
    val previewPalette = remember(draft) { NexoThemePalettes.custom(draft) }

    val accentSwatches = remember {
        listOf(0xFFE8EAEE, 0xFFF4BD68, 0xFF66CAFF, 0xFF7AD689, 0xFFFF8C52, 0xFFE66B60, 0xFFB892FF, 0xFF47E5BC)
    }
    val bgSwatches = remember {
        listOf(0xFF121214, 0xFF16191F, 0xFF0E2034, 0xFF122117, 0xFF281D15, 0xFF23152C, 0xFF1C232B, 0xFF2B2B30)
    }
    val panelSwatches = remember {
        listOf(0xFF1E1E22, 0xFF232832, 0xFF16314E, 0xFF1B3123, 0xFF38291E, 0xFF342041, 0xFF29323D, 0xFF3B3B42)
    }
    val skySwatches = remember {
        listOf(0xFF3A3A42, 0xFF3E566E, 0xFF2D6E9E, 0xFF466B54, 0xFF7B95D6, 0xFF6B4268, 0xFF567D8C, 0xFF6C638A)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.8f))
            .clickable(onClick = onDismiss)
            .testTag("custom_palette_dialog"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = previewPalette.primary,
            backgroundColor = previewPalette.panel,
            shadowColor = previewPalette.dark,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.84f)
                .clickable(enabled = false) {}
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Live theme preview header strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(previewPalette.bg)
                        .border(1.5.dp, previewPalette.border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = strings.customThemeTitle,
                        color = previewPalette.primary,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(previewPalette.skyDayTop)
                            .border(1.dp, previewPalette.border, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "NEXO",
                            color = previewPalette.textPrimary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                SwatchRow(
                    label = strings.customAccentLabel,
                    swatches = accentSwatches,
                    selectedHex = draft.primaryHex,
                    textColor = previewPalette.textPrimary,
                    onSelect = { draft = draft.copy(primaryHex = it) }
                )
                SwatchRow(
                    label = strings.customBgLabel,
                    swatches = bgSwatches,
                    selectedHex = draft.backgroundHex,
                    textColor = previewPalette.textPrimary,
                    onSelect = { draft = draft.copy(backgroundHex = it) }
                )
                SwatchRow(
                    label = strings.customPanelLabel,
                    swatches = panelSwatches,
                    selectedHex = draft.surfaceHex,
                    textColor = previewPalette.textPrimary,
                    onSelect = { draft = draft.copy(surfaceHex = it) }
                )
                SwatchRow(
                    label = strings.customSkyLabel,
                    swatches = skySwatches,
                    selectedHex = draft.skyHex,
                    textColor = previewPalette.textPrimary,
                    onSelect = { draft = draft.copy(skyHex = it) }
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = strings.cancelAction,
                        onClick = onDismiss,
                        containerColor = previewPalette.dark,
                        contentColor = previewPalette.textPrimary,
                        borderColor = previewPalette.border,
                        shadowColor = previewPalette.bg,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(
                        text = strings.saveAction,
                        onClick = { onApply(draft) },
                        testTag = "custom_palette_apply_button",
                        containerColor = previewPalette.primary,
                        contentColor = previewPalette.onPrimary,
                        borderColor = previewPalette.primaryBright,
                        shadowColor = previewPalette.primaryDark,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SwatchRow(
    label: String,
    swatches: List<Long>,
    selectedHex: Long,
    textColor: Color,
    onSelect: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            swatches.forEach { hex ->
                val selected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(hex))
                        .border(
                            width = if (selected) 3.dp else 1.5.dp,
                            color = if (selected) Color.White else Color.Gray.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = if (hex > 0xFF888888) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun buildFpsOptions(maxHz: Float): List<FpsPreference> = buildList {
    add(FpsPreference.AUTO)
    add(FpsPreference.FPS_60)
    if (maxHz >= 85f) add(FpsPreference.FPS_90)
    if (maxHz >= 115f) add(FpsPreference.FPS_120)
    add(FpsPreference.MAX_SUPPORTED)
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalNexoPalette.current
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(palette.bg.copy(alpha = 0.78f))
            .border(1.5.dp, palette.border.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = title,
            color = palette.primaryBright,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            letterSpacing = 1.sp
        )
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalNexoPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = palette.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        PixelSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            testTag = testTag
        )
    }
}

@Composable
private fun SettingsSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    valueText: String,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalNexoPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = palette.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(modifier = Modifier.weight(1.1f)) {
            PixelSlider(value = value, onValueChange = onValueChange, valueRange = valueRange)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = valueText,
            color = palette.primary,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.width(42.dp)
        )
    }
}

@Composable
private fun <T> SettingsChipSelectorRow(
    icon: ImageVector,
    label: String,
    options: List<T>,
    selectedOption: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    chipTestTagPrefix: String = ""
) {
    val palette = LocalNexoPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            options.forEach { opt ->
                val active = opt == selectedOption
                val tagMod = if (chipTestTagPrefix.isNotEmpty()) {
                    Modifier.testTag("$chipTestTagPrefix${opt.toString().lowercase()}")
                } else Modifier
                Box(
                    modifier = Modifier
                        .then(tagMod)
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) palette.primary else palette.dark)
                        .border(
                            width = 1.5.dp,
                            color = if (active) palette.primaryBright else palette.border,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(opt),
                        color = if (active) palette.onPrimary else palette.textPrimary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun LanguagePickerModal(
    strings: LocalizedStrings,
    selectedLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss)
            .testTag("language_picker_modal"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = palette.primary,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.75f)
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.languagePickerTitle,
                    color = palette.primary,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1
                )
                Text(
                    text = strings.languageAutoHint,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                AppLanguage.entries.forEach { lang ->
                    val isSelected = lang == selectedLanguage
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("lang_option_${lang.displayCode}")
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) palette.bg else palette.dark.copy(alpha = 0.7f))
                            .border(
                                width = 2.dp,
                                color = if (isSelected) palette.primary else palette.border,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelect(lang) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = lang.nativeName,
                            color = if (isSelected) palette.primaryBright else palette.textPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = lang.displayCode,
                            color = palette.textMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PixelConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = if (destructive) palette.dangerBorder else palette.primary,
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.7f)
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    color = if (destructive) palette.dangerBorder else palette.primary,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = body,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = cancelLabel,
                        onClick = onDismiss,
                        containerColor = palette.dark,
                        contentColor = palette.textPrimary,
                        borderColor = palette.border,
                        shadowColor = palette.bg,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(
                        text = confirmLabel,
                        onClick = onConfirm,
                        containerColor = if (destructive) palette.danger else palette.primary,
                        contentColor = if (destructive) palette.onDanger else palette.onPrimary,
                        borderColor = if (destructive) palette.dangerBorder else palette.primaryBright,
                        shadowColor = if (destructive) palette.dangerDark else palette.primaryDark,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
