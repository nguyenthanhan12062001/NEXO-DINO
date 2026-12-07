package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeaderboardEntry
import com.example.data.LocalizedStrings
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.EditorialPillBadge
import com.example.ui.components.PixelPanel
import com.example.ui.theme.LocalNexoPalette
import com.example.ui.theme.PixelDisplayFontFamily
import java.text.DateFormat
import java.util.Date

@Composable
fun LeaderboardScreen(
    strings: LocalizedStrings,
    entries: List<LeaderboardEntry>,
    bestScore: Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val palette = LocalNexoPalette.current
    val dateFormatter = remember { DateFormat.getDateInstance(DateFormat.SHORT) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("leaderboard_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
            ) {
                EditorialIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backButton,
                    onClick = onBack,
                    testTag = "leaderboard_back_button"
                )
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = strings.leaderboardTitle,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                if (bestScore > 0) {
                    EditorialPillBadge(
                        text = "${strings.bestScoreLabel} ${bestScore.toString().padStart(5, '0')}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PixelPanel(
                borderColor = palette.border,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (entries.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = palette.textMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.emptyLeaderboardTitle,
                            color = palette.textPrimary,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.emptyLeaderboardSubtitle,
                            color = palette.textMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = strings.rankHeader,
                                color = palette.textMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.width(72.dp)
                            )
                            Text(
                                text = strings.playerHeader,
                                color = palette.textMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = strings.dateHeader,
                                color = palette.textMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = strings.scoreHeader,
                                color = palette.textMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            itemsIndexed(entries.take(10)) { index, entry ->
                                val rank = index + 1
                                val isBest = entry.score == bestScore && bestScore > 0 && index == 0
                                val medalColor = if (palette.isMonochrome) {
                                    when (rank) {
                                        1 -> palette.textPrimary
                                        2 -> palette.textPrimary.copy(alpha = 0.78f)
                                        3 -> palette.textMuted
                                        else -> palette.textMuted
                                    }
                                } else {
                                    when (rank) {
                                        1 -> Color(0xFFE9B949)
                                        2 -> Color(0xFFA0AEC0)
                                        3 -> Color(0xFFD9824C)
                                        else -> palette.textMuted
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isBest) palette.primary.copy(alpha = 0.1f)
                                            else palette.bg
                                        )
                                        .border(
                                            width = if (isBest) 1.5.dp else 1.dp,
                                            color = if (isBest) palette.primary else palette.border.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.width(72.dp)
                                    ) {
                                        when (rank) {
                                            1 -> Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = medalColor, modifier = Modifier.size(18.dp))
                                            2 -> Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = medalColor, modifier = Modifier.size(18.dp))
                                            3 -> Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = medalColor, modifier = Modifier.size(18.dp))
                                            else -> Spacer(modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "#$rank",
                                            fontFamily = PixelDisplayFontFamily,
                                            fontSize = 14.sp,
                                            color = medalColor
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = strings.playerSelfName,
                                            color = palette.textPrimary,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isBest) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            EditorialPillBadge(
                                                text = strings.personalBestTag,
                                                containerColor = palette.primary,
                                                borderColor = palette.primary,
                                                textColor = palette.onPrimary
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (entry.timestampMillis > 0L) dateFormatter.format(Date(entry.timestampMillis)) else "-",
                                        color = palette.textMuted,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Text(
                                        text = entry.score.toString().padStart(5, '0'),
                                        fontFamily = PixelDisplayFontFamily,
                                        fontSize = 16.sp,
                                        color = if (isBest) palette.primary else palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
