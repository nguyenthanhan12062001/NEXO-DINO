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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Palette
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
import com.example.data.AppLanguage
import com.example.data.AppearanceTheme
import com.example.data.BackgroundTheme
import com.example.data.CustomThemeColors
import com.example.data.FpsPreference
import com.example.data.GameSettings
import com.example.data.LocalizedStrings
import com.example.hardware.RuntimeOptimizationState
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.NexoThemePalettes
import com.example.update.AppUpdateState

private enum class SettingsTab {
    APPEARANCE,
    GAMEPLAY,
    AUDIO,
    SYSTEM
}

@Composable
fun SettingsScreen(
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    settings: GameSettings,
    runtimeOptimization: RuntimeOptimizationState,
    updateState: AppUpdateState = AppUpdateState.Idle,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onOpenSkinSelector: () -> Unit,
    onSetAppearanceTheme: (AppearanceTheme) -> Unit,
    onSetCustomThemeColors: (CustomThemeColors) -> Unit,
    onSetBackgroundTheme: (BackgroundTheme) -> Unit,
    onSetFpsPreference: (FpsPreference) -> Unit,
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    onResetSettings: () -> Unit,
    onClearRecords: () -> Unit
) {
    BackHandler { onBack() }

    val palette = LocalNexoPalette.current
    var activeTab by remember { mutableStateOf(SettingsTab.APPEARANCE) }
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
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Left Editorial Navigation Rail
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .width(172.dp)
                    .fillMaxHeight()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    EditorialIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backButton,
                        onClick = onBack,
                        testTag = "settings_back_button"
                    )
                    Text(
                        text = strings.settingsTitle,
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                SettingsNavTabItem(
                    icon = Icons.Filled.Palette,
                    label = strings.tabAppearance,
                    selected = activeTab == SettingsTab.APPEARANCE,
                    onClick = { activeTab = SettingsTab.APPEARANCE },
                    testTag = "settings_tab_appearance"
                )
                SettingsNavTabItem(
                    icon = Icons.Filled.Gamepad,
                    label = strings.tabGameplay,
                    selected = activeTab == SettingsTab.GAMEPLAY,
                    onClick = { activeTab = SettingsTab.GAMEPLAY },
                    testTag = "settings_tab_gameplay"
                )
                SettingsNavTabItem(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    label = strings.tabAudio,
                    selected = activeTab == SettingsTab.AUDIO,
                    onClick = { activeTab = SettingsTab.AUDIO },
                    testTag = "settings_tab_audio"
                )
                SettingsNavTabItem(
                    icon = Icons.Filled.Build,
                    label = strings.tabSystem,
                    selected = activeTab == SettingsTab.SYSTEM,
                    onClick = { activeTab = SettingsTab.SYSTEM },
                    testTag = "settings_tab_system"
                )
            }

            // Right Spacious Detail Pane
            PixelPanel(
                borderColor = palette.border,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (activeTab) {
                        SettingsTab.APPEARANCE -> {
                            AppearanceSettingsTab(
                                strings = strings,
                                settings = settings,
                                onSetAppearanceTheme = onSetAppearanceTheme,
                                onOpenCustomStudio = { showCustomColorDialog = true },
                                onOpenSkinSelector = onOpenSkinSelector,
                                onSetBackgroundTheme = onSetBackgroundTheme,
                                onUpdateSettings = onUpdateSettings
                            )
                        }
                        SettingsTab.GAMEPLAY -> {
                            GameplaySettingsTab(
                                strings = strings,
                                currentLanguage = currentLanguage,
                                settings = settings,
                                runtimeOptimization = runtimeOptimization,
                                onUpdateSettings = onUpdateSettings,
                                onSetFpsPreference = onSetFpsPreference,
                                onOpenLanguagePicker = { showLanguageDialog = true }
                            )
                        }
                        SettingsTab.AUDIO -> {
                            AudioSettingsTab(
                                strings = strings,
                                settings = settings,
                                onUpdateSettings = onUpdateSettings
                            )
                        }
                        SettingsTab.SYSTEM -> {
                            SystemSettingsTab(
                                strings = strings,
                                updateState = updateState,
                                onCheckForUpdates = onCheckForUpdates,
                                onOpenUpdateDialog = onOpenUpdateDialog,
                                onRequestReset = { showResetConfirm = true },
                                onRequestClear = { showClearConfirm = true }
                            )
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
private fun SettingsNavTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalNexoPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.primary else palette.panel.copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                color = if (selected) palette.primary else palette.border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) palette.onPrimary else palette.textPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = if (selected) palette.onPrimary else palette.textPrimary,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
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

    val studioPresets = remember {
        listOf(
            "Editorial" to CustomThemeColors(0xFF161618, 0xFFF4F3EF, 0xFFFFFFFF, 0xFFCFD0CA),
            "Cyber" to CustomThemeColors(0xFF00F5D4, 0xFF12151E, 0xFF1D2230, 0xFF2E4766),
            "Amber" to CustomThemeColors(0xFFE98A4E, 0xFF1F1412, 0xFF2D1D1A, 0xFFD97E54),
            "Mint" to CustomThemeColors(0xFF2A9D8F, 0xFFF2F7F5, 0xFFFFFFFF, 0xFF83C5BE)
        )
    }
    val accentSwatches = remember {
        listOf(0xFF161618, 0xFF00F5D4, 0xFFE98A4E, 0xFF6EE7F9, 0xFF86C792, 0xFFFF4D8D, 0xFF2A9D8F, 0xFFF4C54C)
    }
    val bgSwatches = remember {
        listOf(0xFFF4F3EF, 0xFF12151E, 0xFF1F1412, 0xFF0D1B2A, 0xFF131E18, 0xFF0B0914, 0xFFF2F7F5, 0xFF26262C)
    }
    val panelSwatches = remember {
        listOf(0xFFFFFFFF, 0xFF1D2230, 0xFF2D1D1A, 0xFF15273B, 0xFF1C2C23, 0xFF151226, 0xFFEAECE8, 0xFF32323A)
    }
    val skySwatches = remember {
        listOf(0xFFCFD0CA, 0xFF2E4766, 0xFFD97E54, 0xFF67A6CC, 0xFF7D9E7C, 0xFF2C174A, 0xFF83C5BE, 0xFF6C638A)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .testTag("custom_palette_dialog"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = previewPalette.primary,
            backgroundColor = previewPalette.panel,
            shadowColor = previewPalette.dark,
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth(0.86f)
                .clickable(enabled = false) {}
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(previewPalette.bg)
                        .border(1.dp, previewPalette.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = strings.customThemeTitle,
                        color = previewPalette.primary,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        studioPresets.forEach { (presetName, presetColors) ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(presetColors.backgroundHex))
                                    .border(1.dp, Color(presetColors.primaryHex), CircleShape)
                                    .clickable { draft = presetColors }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = presetName,
                                    color = Color(presetColors.primaryHex),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                SwatchRow(strings.customAccentLabel, accentSwatches, draft.primaryHex, previewPalette.textPrimary) {
                    draft = draft.copy(primaryHex = it)
                }
                SwatchRow(strings.customBgLabel, bgSwatches, draft.backgroundHex, previewPalette.textPrimary) {
                    draft = draft.copy(backgroundHex = it)
                }
                SwatchRow(strings.customPanelLabel, panelSwatches, draft.surfaceHex, previewPalette.textPrimary) {
                    draft = draft.copy(surfaceHex = it)
                }
                SwatchRow(strings.customSkyLabel, skySwatches, draft.skyHex, previewPalette.textPrimary) {
                    draft = draft.copy(skyHex = it)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = strings.cancelAction,
                        onClick = onDismiss,
                        containerColor = previewPalette.bg,
                        contentColor = previewPalette.textPrimary,
                        borderColor = previewPalette.border,
                        shadowColor = previewPalette.dark,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(
                        text = strings.saveAction,
                        onClick = { onApply(draft) },
                        testTag = "custom_palette_apply_button",
                        containerColor = previewPalette.primary,
                        contentColor = previewPalette.onPrimary,
                        borderColor = previewPalette.primary,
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Color.White else Color.Gray.copy(alpha = 0.55f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = if (hex > 0xFF888888) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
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
            .background(palette.dark.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .testTag("language_picker_modal"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = palette.border,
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
                    color = palette.textPrimary,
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) palette.primary.copy(alpha = 0.12f) else palette.bg)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) palette.primary else palette.border,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelect(lang) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = lang.nativeName,
                            color = if (isSelected) palette.primary else palette.textPrimary,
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
                                modifier = Modifier.size(18.dp)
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
            .background(palette.dark.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = if (destructive) palette.danger else palette.border,
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.72f)
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    color = if (destructive) palette.danger else palette.textPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = body,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = cancelLabel,
                        onClick = onDismiss,
                        containerColor = palette.bg,
                        contentColor = palette.textPrimary,
                        borderColor = palette.border,
                        shadowColor = palette.dark,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(
                        text = confirmLabel,
                        onClick = onConfirm,
                        containerColor = if (destructive) palette.danger else palette.primary,
                        contentColor = if (destructive) palette.onDanger else palette.onPrimary,
                        borderColor = if (destructive) palette.danger else palette.primary,
                        shadowColor = if (destructive) palette.dangerDark else palette.primaryDark,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
