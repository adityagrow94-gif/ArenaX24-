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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.TournamentStatus
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.TournamentCard
import com.example.ui.state.UiState
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite

@Composable
fun CategoryTournamentsScreen(
    initialCategory: TournamentCategory,
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<Registration>>,
    isGuest: Boolean = false,
    nowMs: Long,
    onBack: () -> Unit,
    onOpenMatchDetails: (String) -> Unit
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<TournamentStatus?>(null) }

    val joinedIds = remember(registrationsState) {
        (registrationsState as? UiState.Success)?.data?.map { it.tournamentId }?.toSet().orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("category_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ArenaWhite
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedCategory.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ArenaWhite
                )
                Text(
                    text = "${selectedCategory.defaultMode} • ${selectedCategory.defaultMatchType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ArenaTextSecondary
                )
            }
            if (isGuest) {
                DemoModeBadge()
            }
        }

        // Category Switcher
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TournamentCategory.entries, key = { it.name }) { cat ->
                val selected = cat == selectedCategory
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedCategory = cat }
                        .testTag("cat_chip_${cat.name}"),
                    color = if (selected) ArenaRed else ArenaCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
                ) {
                    Text(
                        text = cat.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = ArenaWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by title, map, or match ID...", color = ArenaTextMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ArenaTextMuted) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ArenaCard,
                unfocusedContainerColor = ArenaCard,
                focusedBorderColor = ArenaRed,
                unfocusedBorderColor = ArenaBorder,
                focusedTextColor = ArenaWhite,
                unfocusedTextColor = ArenaWhite
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("category_search_input")
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val allSelected = statusFilter == null
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { statusFilter = null },
                    color = if (allSelected) ArenaRed else ArenaCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (allSelected) ArenaRed else ArenaBorder)
                ) {
                    Text(
                        text = "All Statuses",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArenaWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            items(TournamentStatus.entries, key = { it.name }) { status ->
                val selected = statusFilter == status
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { statusFilter = status },
                    color = if (selected) ArenaRed else ArenaCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
                ) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = ArenaWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when (tournamentsState) {
            is UiState.Loading -> LoadingPanel()
            is UiState.Error -> Box(Modifier.padding(16.dp)) {
                EmptyStateCard("Error Loading Category", tournamentsState.message)
            }
            is UiState.Success -> {
                val filtered = tournamentsState.data.filter { tour ->
                    val matchesCategory = tour.categoryEnum == selectedCategory
                    val matchesStatus = statusFilter == null || tour.statusEnum == statusFilter
                    val q = searchQuery.trim().lowercase()
                    val matchesQuery = q.isEmpty() ||
                        tour.title.lowercase().contains(q) ||
                        tour.matchCode.lowercase().contains(q) ||
                        tour.mapName.lowercase().contains(q)
                    matchesCategory && matchesStatus && matchesQuery
                }

                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            title = "No ${selectedCategory.displayName} Matches",
                            subtitle = "Try another status filter or check back when admins publish new lobbies."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filtered, key = { it.id }) { tournament ->
                            TournamentCard(
                                tournament = tournament,
                                isJoined = tournament.id in joinedIds,
                                nowMs = nowMs,
                                onOpenDetails = { onOpenMatchDetails(tournament.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
