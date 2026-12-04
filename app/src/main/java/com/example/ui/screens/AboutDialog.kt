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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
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
    onDismiss: () -> Unit
) {
    val palette = LocalNexoPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.dark.copy(alpha = 0.78f))
            .clickable(onClick = onDismiss)
            .testTag("about_dialog"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            borderColor = palette.primary,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.74f)
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = if (palette.isMonochrome) palette.primary else palette.danger,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.aboutTitle,
                        color = palette.primary,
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
                    style = MaterialTheme.typography.bodyMedium
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.bg)
                        .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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

                Spacer(modifier = Modifier.height(2.dp))
                PixelButton(
                    text = strings.aboutClose,
                    onClick = onDismiss,
                    testTag = "about_close_button",
                    modifier = Modifier.width(150.dp)
                )
            }
        }
    }
}
