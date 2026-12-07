package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizedStrings
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette
import com.example.update.AppUpdateState

@Composable
fun AppUpdateDialog(
    strings: LocalizedStrings,
    updateState: AppUpdateState,
    onCheckAgain: () -> Unit,
    onStartUpdate: () -> Unit,
    onManualInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .testTag("app_update_dialog"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = palette.primary.copy(alpha = 0.45f),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.76f)
                .clickable(enabled = false) {}
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.updateSectionTitle,
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f)
                    )
                }

                when (updateState) {
                    is AppUpdateState.Idle,
                    is AppUpdateState.Checking -> {
                        Text(
                            text = strings.checkingUpdateLabel,
                            color = palette.textMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.primary,
                            trackColor = palette.disabledContainer
                        )
                    }

                    is AppUpdateState.UpToDate -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = palette.success,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${strings.upToDateLabel} (v${updateState.currentVersion})",
                                color = palette.textPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    is AppUpdateState.Available -> {
                        EditorialPillBadge(
                            text = String.format(strings.updateAvailableTitle, updateState.release.versionName),
                            icon = Icons.Filled.Download
                        )
                        if (updateState.release.releaseNotes.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(108.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.bg)
                                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = updateState.release.releaseNotes,
                                    color = palette.textMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    is AppUpdateState.PermissionRequired -> {
                        EditorialPillBadge(
                            text = String.format(strings.updateAvailableTitle, updateState.release.versionName),
                            icon = Icons.Filled.Security
                        )
                        Text(
                            text = strings.updatePermissionHint,
                            color = palette.textPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    is AppUpdateState.Downloading -> {
                        val pct = (updateState.progress * 100).toInt().coerceIn(0, 100)
                        Text(
                            text = String.format(strings.updateDownloadingLabel, pct),
                            color = palette.textPrimary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        LinearProgressIndicator(
                            progress = { updateState.progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.primary,
                            trackColor = palette.disabledContainer
                        )
                    }

                    is AppUpdateState.ReadyToInstall -> {
                        EditorialPillBadge(
                            text = "APK v${updateState.release.versionName}",
                            icon = Icons.Filled.InstallMobile
                        )
                        Text(
                            text = if (updateState.autoInstallTriggered) {
                                strings.updateReadyInstallButton
                            } else {
                                strings.updatePermissionHint
                            },
                            color = palette.textMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    is AppUpdateState.Error -> {
                        Text(
                            text = String.format(strings.updateFailedLabel, updateState.message),
                            color = palette.danger,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = strings.aboutClose,
                        onClick = onDismiss,
                        containerColor = palette.bg,
                        contentColor = palette.textPrimary,
                        borderColor = palette.border,
                        shadowColor = palette.dark,
                        fontSizeSp = 13,
                        modifier = Modifier.weight(1f)
                    )
                    when (updateState) {
                        is AppUpdateState.Available -> {
                            PixelButton(
                                text = strings.updateDownloadInstallButton,
                                icon = Icons.Filled.Download,
                                onClick = onStartUpdate,
                                testTag = "update_download_button",
                                fontSizeSp = 13,
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                        is AppUpdateState.PermissionRequired -> {
                            PixelButton(
                                text = strings.updateGrantPermissionButton,
                                icon = Icons.Filled.Security,
                                onClick = onStartUpdate,
                                testTag = "update_permission_button",
                                fontSizeSp = 13,
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                        is AppUpdateState.ReadyToInstall -> {
                            PixelButton(
                                text = strings.updateReadyInstallButton,
                                icon = Icons.Filled.InstallMobile,
                                onClick = onManualInstall,
                                testTag = "update_manual_install_button",
                                fontSizeSp = 13,
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                        is AppUpdateState.Error -> {
                            PixelButton(
                                text = strings.checkUpdateButton,
                                onClick = { if (updateState.retryRelease != null) onStartUpdate() else onCheckAgain() },
                                fontSizeSp = 13,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                        is AppUpdateState.UpToDate -> {
                            PixelButton(
                                text = strings.checkUpdateButton,
                                onClick = onCheckAgain,
                                fontSizeSp = 13,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}
