package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.BuildConfig
import com.example.data.AppLanguage
import com.example.data.AppearanceTheme
import com.example.data.BackgroundTheme
import com.example.data.CustomThemeColors
import com.example.data.DinoSkin
import com.example.data.FpsPreference
import com.example.data.GameSettings
import com.example.data.LocalizedStrings
import com.example.hardware.RuntimeOptimizationState
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelSlider
import com.example.ui.components.PixelSwitch
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.NexoThemePalettes
import com.example.update.AppUpdateState

@Composable
internal fun AppearanceSettingsTab(
    strings: LocalizedStrings,
    settings: GameSettings,
    onSetAppearanceTheme: (AppearanceTheme) -> Unit,
    onOpenCustomStudio: () -> Unit,
    onOpenSkinSelector: () -> Unit,
    onSetBackgroundTheme: (BackgroundTheme) -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit
) {
    val palette = LocalNexoPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSectionBlock(title = strings.appearanceThemeLabel) {
            val themes = AppearanceTheme.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                themes.chunked(3).forEach { rowThemes ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowThemes.forEach { theme ->
                            ThemePreviewCard(
                                theme = theme,
                                label = theme.localizedName(strings),
                                customColors = settings.customThemeColors,
                                selected = settings.appearanceTheme == theme,
                                onClick = {
                                    onSetAppearanceTheme(theme)
                                    if (theme == AppearanceTheme.CUSTOM) {
                                        onOpenCustomStudio()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("appearance_theme_${theme.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (settings.appearanceTheme == AppearanceTheme.CUSTOM) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    ColorSwatchDot(Color(settings.customThemeColors.primaryHex))
                    ColorSwatchDot(Color(settings.customThemeColors.backgroundHex))
                    ColorSwatchDot(Color(settings.customThemeColors.surfaceHex))
                    ColorSwatchDot(Color(settings.customThemeColors.skyHex))
                    Spacer(modifier = Modifier.weight(1f))
                    PixelButton(
                        text = strings.customColorsButton,
                        icon = Icons.Filled.ColorLens,
                        onClick = onOpenCustomStudio,
                        testTag = "edit_custom_colors_button",
                        fontSizeSp = 12,
                        minHeight = 42.dp
                    )
                }
            }
        }

        SettingsSectionBlock(title = strings.characterSkin) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenSkinSelector)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = strings.characterSkin,
                    tint = palette.primary,
                    modifier = Modifier.size(20.dp)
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
                EditorialPillBadge(
                    text = DinoSkin.localizedName(settings.selectedSkinId, strings),
                    containerColor = palette.bg,
                    borderColor = palette.border,
                    textColor = palette.textPrimary
                )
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
}

@Composable
private fun ThemePreviewCard(
    theme: AppearanceTheme,
    label: String,
    customColors: CustomThemeColors,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNexoPalette.current
    val preview = NexoThemePalettes.forAppearance(theme, customColors)
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.primary.copy(alpha = 0.12f) else palette.bg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.primary else palette.border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(preview.bg)
                    .border(1.dp, preview.border, CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(preview.primary)
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(preview.skyDayBottom)
            )
            Spacer(modifier = Modifier.weight(1f))
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun GameplaySettingsTab(
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    settings: GameSettings,
    runtimeOptimization: RuntimeOptimizationState,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onSetFpsPreference: (FpsPreference) -> Unit,
    onOpenLanguagePicker: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSectionBlock(title = strings.gameplayGroup) {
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
        }

        SettingsSectionBlock(title = strings.languageSetting) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("settings_language_row")
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenLanguagePicker)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = strings.languageSetting,
                    tint = palette.primary,
                    modifier = Modifier.size(20.dp)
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
                EditorialPillBadge(
                    text = "${currentLanguage.nativeName} (${currentLanguage.displayCode})",
                    containerColor = palette.bg,
                    borderColor = palette.primary.copy(alpha = 0.45f),
                    textColor = palette.primary
                )
            }
        }
    }
}

@Composable
internal fun AudioSettingsTab(
    strings: LocalizedStrings,
    settings: GameSettings,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit
) {
    SettingsSectionBlock(title = strings.audioGroup) {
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

@Composable
internal fun SystemSettingsTab(
    strings: LocalizedStrings,
    updateState: AppUpdateState,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onRequestReset: () -> Unit,
    onRequestClear: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSectionBlock(title = strings.updateSectionTitle) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.SystemUpdate,
                    contentDescription = strings.updateSectionTitle,
                    tint = palette.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.versionPrefix}${BuildConfig.VERSION_NAME} (${BuildConfig.APP_CHANNEL.uppercase()})",
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    val subtitle = when (updateState) {
                        is AppUpdateState.Checking -> strings.checkingUpdateLabel
                        is AppUpdateState.Available -> String.format(strings.updateAvailableTitle, updateState.release.versionName)
                        is AppUpdateState.PermissionRequired -> String.format(strings.updateAvailableTitle, updateState.release.versionName)
                        is AppUpdateState.Downloading -> String.format(strings.updateDownloadingLabel, (updateState.progress * 100).toInt())
                        is AppUpdateState.ReadyToInstall -> "APK v${updateState.release.versionName}"
                        is AppUpdateState.UpToDate -> strings.upToDateLabel
                        is AppUpdateState.Error -> String.format(strings.updateFailedLabel, updateState.message)
                        AppUpdateState.Idle -> "GitHub Releases"
                    }
                    Text(
                        text = subtitle,
                        color = if (updateState is AppUpdateState.Available) palette.primary else palette.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when (updateState) {
                    is AppUpdateState.Available,
                    is AppUpdateState.PermissionRequired,
                    is AppUpdateState.Downloading -> {
                        PixelButton(
                            text = strings.updateBadgeShort,
                            icon = Icons.Filled.Download,
                            onClick = onOpenUpdateDialog,
                            testTag = "settings_check_update_button",
                            fontSizeSp = 12,
                            minHeight = 44.dp
                        )
                    }
                    is AppUpdateState.ReadyToInstall -> {
                        PixelButton(
                            text = strings.updateReadyInstallButton,
                            icon = Icons.Filled.InstallMobile,
                            onClick = onOpenUpdateDialog,
                            testTag = "settings_check_update_button",
                            fontSizeSp = 12,
                            minHeight = 44.dp
                        )
                    }
                    else -> {
                        PixelButton(
                            text = strings.checkUpdateButton,
                            onClick = onCheckForUpdates,
                            testTag = "settings_check_update_button",
                            fontSizeSp = 12,
                            minHeight = 44.dp
                        )
                    }
                }
            }
        }

        SettingsSectionBlock(title = strings.dataGroup) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PixelButton(
                    text = strings.resetSettings,
                    icon = Icons.Filled.Restore,
                    onClick = onRequestReset,
                    testTag = "reset_settings_button",
                    containerColor = palette.bg,
                    contentColor = palette.textPrimary,
                    borderColor = palette.border,
                    shadowColor = palette.dark,
                    fontSizeSp = 12,
                    modifier = Modifier.weight(1f)
                )
                PixelButton(
                    text = strings.clearRecords,
                    icon = Icons.Filled.DeleteForever,
                    onClick = onRequestClear,
                    testTag = "clear_records_button",
                    containerColor = palette.danger,
                    contentColor = palette.onDanger,
                    borderColor = palette.dangerBorder,
                    shadowColor = palette.dangerDark,
                    fontSizeSp = 12,
                    modifier = Modifier.weight(1f)
                )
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
internal fun ColorSwatchDot(color: Color) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, palette.border, CircleShape)
    )
}

@Composable
internal fun SettingsSectionBlock(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalNexoPalette.current
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.panel.copy(alpha = 0.65f))
            .border(1.dp, palette.border.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            color = palette.textMuted,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        )
        content()
    }
}

@Composable
internal fun SettingsToggleRow(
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
            modifier = Modifier.size(20.dp)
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
internal fun SettingsSliderRow(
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
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(modifier = Modifier.weight(1.1f)) {
            PixelSlider(value = value, onValueChange = onValueChange, valueRange = valueRange)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = valueText,
            color = palette.primary,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.width(42.dp)
        )
    }
}

@Composable
internal fun <T> SettingsChipSelectorRow(
    icon: ImageVector,
    label: String,
    options: List<T>,
    selectedOption: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit
) {
    val palette = LocalNexoPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.primary,
                modifier = Modifier.size(20.dp)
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
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.primary else palette.bg)
                        .border(
                            width = 1.dp,
                            color = if (active) palette.primary else palette.border,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(opt),
                        color = if (active) palette.onPrimary else palette.textPrimary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
