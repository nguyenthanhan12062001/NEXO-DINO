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
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.NexoColors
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

    val dateFormatter = remember { DateFormat.getDateInstance(DateFormat.SHORT) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexoColors.IndigoBg)
            .testTag("leaderboard_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = NexoColors.SandyGold,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.leaderboardTitle,
                    color = NexoColors.SandyGold,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            PixelPanel(
                borderColor = NexoColors.SandyGold.copy(alpha = 0.7f),
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .widthIn(max = 640.dp)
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
                            tint = NexoColors.SandyGold.copy(alpha = 0.45f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.emptyLeaderboardTitle,
                            color = NexoColors.CreamWhite,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.emptyLeaderboardSubtitle,
                            color = NexoColors.CreamMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Table Header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = strings.rankHeader,
                                color = NexoColors.SandyGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.width(72.dp)
                            )
                            Text(
                                text = strings.playerHeader,
                                color = NexoColors.SandyGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = strings.dateHeader,
                                color = NexoColors.SandyGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = strings.scoreHeader,
                                color = NexoColors.SandyGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            itemsIndexed(entries.take(10)) { index, entry ->
                                val rank = index + 1
                                val isBest = entry.score == bestScore && bestScore > 0 && index == 0
                                val medalColor = when (rank) {
                                    1 -> Color(0xFFFFD54F)
                                    2 -> Color(0xFFD8DEE9)
                                    3 -> Color(0xFFE59866)
                                    else -> NexoColors.CreamMuted
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isBest) NexoColors.SandyGold.copy(alpha = 0.14f)
                                            else NexoColors.IndigoBg.copy(alpha = 0.8f)
                                        )
                                        .border(
                                            width = if (isBest) 2.dp else 1.dp,
                                            color = if (isBest) NexoColors.SandyGold else NexoColors.IndigoBorder.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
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
                                            color = NexoColors.CreamWhite,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isBest) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(NexoColors.SandyGold)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = strings.personalBestTag,
                                                    color = NexoColors.IndigoBg,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (entry.timestampMillis > 0L) dateFormatter.format(Date(entry.timestampMillis)) else "-",
                                        color = NexoColors.CreamMuted,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Text(
                                        text = entry.score.toString().padStart(5, '0'),
                                        fontFamily = PixelDisplayFontFamily,
                                        fontSize = 16.sp,
                                        color = if (isBest) NexoColors.SandyGoldBright else NexoColors.CreamWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            PixelButton(
                text = strings.backButton,
                onClick = onBack,
                testTag = "leaderboard_back_button",
                containerColor = NexoColors.SandyGold,
                contentColor = NexoColors.IndigoBg,
                fontSizeSp = 14,
                modifier = Modifier.width(180.dp)
            )
        }
    }
}
