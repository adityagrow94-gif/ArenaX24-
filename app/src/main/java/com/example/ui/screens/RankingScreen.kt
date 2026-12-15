package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeaderboardFilter
import com.example.data.model.MatchResult
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.state.UiState
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaBronze
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedContainer
import com.example.ui.theme.ArenaRedGlow
import com.example.ui.theme.ArenaSilver
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun RankingScreen(
    leaderboardState: UiState<List<LeaderboardEntry>>,
    resultsState: UiState<List<MatchResult>>,
    currentUserId: String?,
    isGuest: Boolean = false
) {
    var activeFilter by remember { mutableStateOf(LeaderboardFilter.ALL_TIME) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE LEADERBOARD",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ArenaWhite
                    )
                    if (isGuest) {
                        DemoModeBadge()
                    }
                }
                Text(
                    text = "Official rankings computed from admin-verified match placements & eliminations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ArenaTextSecondary
                )
            }
        }

        // Scoring Formula Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaRedContainer),
                border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ArenaGold)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Points System: #1 Booyah = 25 pts • #2 = 18 • #3 = 15 • +4 pts per verified kill",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaWhite
                    )
                }
            }
        }

        // Filters: Daily / Weekly / Monthly / All Time
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LeaderboardFilter.entries, key = { it.name }) { filter ->
                    val selected = activeFilter == filter
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeFilter = filter }
                            .testTag("leaderboard_filter_${filter.name}"),
                        color = if (selected) ArenaRed else ArenaCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = ArenaWhite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        when (leaderboardState) {
            is UiState.Loading -> item { LoadingPanel("Loading live rankings...") }
            is UiState.Error -> item {
                EmptyStateCard("Leaderboard Unavailable", leaderboardState.message)
            }
            is UiState.Success -> {
                val sorted = leaderboardState.data.sortedByDescending { entry ->
                    when (activeFilter) {
                        LeaderboardFilter.DAILY -> entry.dailyPoints
                        LeaderboardFilter.WEEKLY -> entry.weeklyPoints
                        LeaderboardFilter.MONTHLY -> entry.monthlyPoints
                        LeaderboardFilter.ALL_TIME -> entry.totalPoints
                    }
                }

                if (sorted.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Season Rankings Pending",
                            subtitle = "Verified tournament results published by admins will populate the live leaderboard."
                        )
                    }
                } else {
                    itemsIndexed(sorted, key = { _, item -> item.userId }) { index, entry ->
                        val displayPoints = when (activeFilter) {
                            LeaderboardFilter.DAILY -> entry.dailyPoints
                            LeaderboardFilter.WEEKLY -> entry.weeklyPoints
                            LeaderboardFilter.MONTHLY -> entry.monthlyPoints
                            LeaderboardFilter.ALL_TIME -> entry.totalPoints
                        }
                        val rank = index + 1
                        val isMe = entry.userId == currentUserId
                        val rankColor = when (rank) {
                            1 -> ArenaGold
                            2 -> ArenaSilver
                            3 -> ArenaBronze
                            else -> ArenaTextSecondary
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) ArenaRedContainer else ArenaCard
                            ),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isMe -> ArenaRed
                                    rank == 1 -> ArenaGold.copy(alpha = 0.6f)
                                    else -> ArenaBorder
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#$rank",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = rankColor,
                                        modifier = Modifier.width(42.dp)
                                    )
                                    PlayerAvatar(
                                        photoUrl = entry.photoUrl,
                                        initials = entry.inGameName,
                                        size = 40.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (isMe) "${entry.inGameName} (You)" else entry.inGameName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ArenaWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${entry.matchesPlayed} Matches • ${entry.totalKills} Kills",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ArenaTextMuted
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$displayPoints",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = if (rank <= 3) rankColor else ArenaRedGlow
                                    )
                                    Text(
                                        text = "PTS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArenaTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Verified Results Feed
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(title = "Verified Match Results")
        }

        when (resultsState) {
            is UiState.Loading -> item { LoadingPanel("Loading verified results...") }
            is UiState.Error -> item { EmptyStateCard("Results Unavailable", resultsState.message) }
            is UiState.Success -> {
                val results = resultsState.data
                if (results.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Verified Results Yet",
                            subtitle = "Completed match scoreboards appear here once verified by an admin."
                        )
                    }
                } else {
                    items(results.take(15), key = { it.id }) { res ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ArenaCard),
                            border = BorderStroke(1.dp, ArenaBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = "Verified",
                                            tint = ArenaGreen,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = res.inGameName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ArenaWhite
                                        )
                                    }
                                    Text(
                                        text = "${res.tournamentTitle} • Rank #${res.placement} • ${res.kills} Kills",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${res.pointsAwarded} pts",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ArenaRedGlow
                                    )
                                    if (res.coinsAwarded > 0) {
                                        Text(
                                            text = "+${res.coinsAwarded} coins",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaGold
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
}
