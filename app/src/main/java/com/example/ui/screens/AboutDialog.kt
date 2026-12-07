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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.LocalizedStrings
import com.example.hardware.RuntimeOptimizationState
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette

@Composable
fun AboutGameDialog(
    strings: LocalizedStrings,
    runtimeOptimization: RuntimeOptimizationState,
    onCheckUpdates: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .testTag("about_dialog"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = palette.border,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.76f)
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.aboutTitle,
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Text(
                    text = strings.aboutDescription,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = strings.aboutControlsHint,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodySmall
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.bg)
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.aboutAuthorLabel,
                            color = palette.textPrimary,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${strings.versionPrefix}${BuildConfig.VERSION_NAME} (${BuildConfig.APP_CHANNEL.uppercase()})",
                            color = palette.primary,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${strings.aboutHardwareLabel}: ${runtimeOptimization.profile.tier.label} · ${runtimeOptimization.targetFrameRateHz.toInt()} Hz",
                            color = palette.textMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelButton(
                        text = strings.aboutCheckUpdate,
                        icon = Icons.Filled.SystemUpdate,
                        onClick = onCheckUpdates,
                        testTag = "about_check_update_button",
                        containerColor = palette.bg,
                        contentColor = palette.textPrimary,
                        borderColor = palette.border,
                        shadowColor = palette.dark,
                        fontSizeSp = 12,
                        modifier = Modifier.weight(1.2f)
                    )
                    PixelButton(
                        text = strings.aboutClose,
                        onClick = onDismiss,
                        testTag = "about_close_button",
                        fontSizeSp = 13,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }
    }
}
