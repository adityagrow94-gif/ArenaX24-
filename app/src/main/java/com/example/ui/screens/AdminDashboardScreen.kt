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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.Announcement
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.state.AdminViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedContainer
import com.example.ui.theme.ArenaRedGlow
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.PointsCalculator

enum class AdminSection(val label: String) {
    OVERVIEW("Overview"),
    TOURNAMENTS("Tournaments"),
    ROOMS("Rooms"),
    PLAYERS("Players"),
    RESULTS("Results"),
    ANNOUNCEMENTS("Announcements"),
    COINS("Coins"),
    SUPPORT("Support"),
    LOGS("Audit Logs")
}

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    tournamentsState: UiState<List<Tournament>>,
    announcementsState: UiState<List<Announcement>>,
    adminViewModel: AdminViewModel,
    playersState: UiState<List<com.example.data.model.UserProfile>>,
    registrationsState: UiState<List<com.example.data.model.Registration>>,
    ticketsState: UiState<List<com.example.data.model.SupportTicket>>,
    transactionsState: UiState<List<com.example.data.model.CoinTransaction>>,
    auditLogsState: UiState<List<com.example.data.model.AdminLog>>,
    loadedRoom: com.example.data.model.MatchRoom?,
    isBusy: Boolean,
    onBack: () -> Unit
) {
    if (!isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ArenaBlack)
                .safeDrawingPadding()
                .padding(16.dp)
        ) {
            SimpleTopBar("Restricted (/admin)", onBack)
            Spacer(Modifier.height(24.dp))
            EmptyStateCard(
                title = "Server-Authorized Admins Only",
                subtitle = "Your account does not hold administrative privileges for /admin."
            )
        }
        return
    }

    var selectedSection by remember { mutableStateOf(AdminSection.OVERVIEW) }

    val players = (playersState as? UiState.Success)?.data.orEmpty()
    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        // Admin Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("admin_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ArenaWhite)
                }
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ArenaRed)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("ARENAX24 ADMIN", style = MaterialTheme.typography.titleLarge, color = ArenaWhite)
                    Text("Route: /admin • Verified Command Center", style = MaterialTheme.typography.labelSmall, color = ArenaRedGlow)
                }
            }
        }

        // Admin Navigation Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdminSection.entries, key = { it.name }) { section ->
                val selected = selectedSection == section
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedSection = section }
                        .testTag("admin_tab_${section.name}"),
                    color = if (selected) ArenaRed else ArenaCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
                ) {
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = ArenaWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Section Content
        when (selectedSection) {
            AdminSection.OVERVIEW -> {
                val activePlayers = players.count { it.accountStatus == AccountStatus.ACTIVE.name }
                val upcomingCount = tournaments.count {
                    it.statusEnum == TournamentStatus.UPCOMING || it.statusEnum == TournamentStatus.REGISTRATION_OPEN
                }
                val ongoingCount = tournaments.count { it.statusEnum == TournamentStatus.ONGOING }
                val completedCount = tournaments.count { it.statusEnum == TournamentStatus.COMPLETED }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminKpiCard("Total Players", players.size.toString(), ArenaWhite, Modifier.weight(1f))
                            AdminKpiCard("Active Players", activePlayers.toString(), ArenaGreen, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminKpiCard("Tournaments", tournaments.size.toString(), ArenaRedGlow, Modifier.weight(1f))
                            AdminKpiCard("Upcoming/Open", upcomingCount.toString(), ArenaAmber, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminKpiCard("Ongoing", ongoingCount.toString(), ArenaRed, Modifier.weight(1f))
                            AdminKpiCard("Completed", completedCount.toString(), ArenaGold, Modifier.weight(1f))
                        }
                    }

                    if (tournaments.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ArenaRedContainer),
                                border = BorderStroke(1.dp, ArenaRed),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Quick Launch Arena Schedule", style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Populate all 7 Free Fire categories with starter tournaments and a welcome announcement.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaTextSecondary
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { adminViewModel.seedStarterTournaments() },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.RocketLaunch, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("LAUNCH 7 STARTER TOURNAMENTS")
                                    }
                                }
                            }
                        }
                    }

                    item { SectionHeader(title = "Recent Registrations (${registrations.size})") }
                    if (registrations.isEmpty()) {
                        item {
                            EmptyStateCard("No Registrations Yet", "Player match registrations appear here in real time.")
                        }
                    } else {
                        items(registrations.take(15), key = { it.id }) { reg ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                                border = BorderStroke(1.dp, ArenaBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(reg.inGameName, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                                        Text(
                                            text = "${reg.tournamentTitle} • UID: ${reg.freeFireUid}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ArenaTextSecondary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(reg.status, style = MaterialTheme.typography.labelSmall, color = ArenaGreen)
                                        Text(
                                            text = PointsCalculator.formatTimestamp(reg.registeredAt),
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
            AdminSection.TOURNAMENTS -> AdminTournamentsSection(tournaments, isBusy, adminViewModel)
            AdminSection.ROOMS -> AdminRoomsSection(tournaments, loadedRoom, isBusy, adminViewModel)
            AdminSection.PLAYERS -> AdminPlayersSection(players, registrations, isBusy, adminViewModel)
            AdminSection.RESULTS -> AdminResultsSection(tournaments, players, isBusy, adminViewModel)
            AdminSection.ANNOUNCEMENTS -> AdminAnnouncementsSection(announcements, isBusy, adminViewModel)
            AdminSection.COINS -> AdminCoinsSection(players, transactions, isBusy, adminViewModel)
            AdminSection.SUPPORT -> AdminSupportSection(tickets, isBusy, adminViewModel)
            AdminSection.LOGS -> AdminLogsSection(auditLogs)
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, ArenaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accent
            )
        }
    }
}
