package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.AdminLog
import com.example.data.model.Announcement
import com.example.data.model.AnnouncementCategory
import com.example.data.model.CoinTransaction
import com.example.data.model.MatchRoom
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TournamentStatusPill
import com.example.ui.state.AdminViewModel
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedGlow
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.PointsCalculator

@Composable
fun AdminTournamentsSection(
    tournaments: List<Tournament>,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingTournament by remember { mutableStateOf<Tournament?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("admin_create_tournament_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("CREATE NEW TOURNAMENT", style = MaterialTheme.typography.labelLarge)
            }
        }

        items(tournaments, key = { it.id }) { tour ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${tour.matchCode} • ${tour.title}", style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                            Text(
                                "${tour.categoryEnum.displayName} • ${tour.registeredCount}/${tour.maxCapacity} Slots",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArenaTextSecondary
                            )
                        }
                        TournamentStatusPill(tour.statusEnum)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { editingTournament = tour },
                            modifier = Modifier.heightIn(min = 42.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = ArenaWhite)
                            Spacer(Modifier.width(4.dp))
                            Text("Edit / Status", color = ArenaWhite)
                        }
                        OutlinedButton(
                            onClick = { adminViewModel.deleteTournament(tour) },
                            enabled = !isBusy,
                            modifier = Modifier.heightIn(min = 42.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ArenaRedGlow)
                            Spacer(Modifier.width(4.dp))
                            Text("Delete", color = ArenaRedGlow)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        TournamentEditorDialog(
            initial = null,
            onDismiss = { showCreateDialog = false },
            onSave = { title, code, cat, map, date, time, cap, coins, rules, status, banner ->
                adminViewModel.createTournament(
                    title = title,
                    matchCode = code,
                    category = cat,
                    gameMode = cat.defaultMode,
                    mapName = map,
                    matchType = cat.defaultMatchType,
                    bannerKey = banner,
                    scheduledDate = date,
                    scheduledTime = time,
                    hoursFromNow = 3,
                    maxCapacity = cap,
                    rewardCoins = coins,
                    rules = rules,
                    status = status
                )
                showCreateDialog = false
            }
        )
    }

    editingTournament?.let { tour ->
        TournamentEditorDialog(
            initial = tour,
            onDismiss = { editingTournament = null },
            onSave = { title, _, _, map, date, time, cap, coins, rules, status, _ ->
                adminViewModel.updateTournament(
                    tournamentId = tour.id,
                    title = title,
                    mapName = map,
                    scheduledDate = date,
                    scheduledTime = time,
                    maxCapacity = cap,
                    rewardCoins = coins,
                    rules = rules,
                    status = status
                )
                editingTournament = null
            }
        )
    }
}

@Composable
private fun TournamentEditorDialog(
    initial: Tournament?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        code: String,
        category: TournamentCategory,
        mapName: String,
        date: String,
        time: String,
        capacity: Long,
        coins: Long,
        rules: String,
        status: TournamentStatus,
        bannerKey: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var code by remember { mutableStateOf(initial?.matchCode ?: "AX-305") }
    var category by remember { mutableStateOf(initial?.categoryEnum ?: TournamentCategory.FULL_MAP_SOLO) }
    var mapName by remember { mutableStateOf(initial?.mapName ?: category.defaultMap) }
    var date by remember { mutableStateOf(initial?.scheduledDate ?: "Today") }
    var time by remember { mutableStateOf(initial?.scheduledTime ?: "20:00 UTC") }
    var capText by remember { mutableStateOf((initial?.maxCapacity ?: 48L).toString()) }
    var coinsText by remember { mutableStateOf((initial?.rewardCoins ?: 200L).toString()) }
    var rules by remember { mutableStateOf(initial?.rules ?: "Mobile only. No emulators or teaming. Join room 10 mins early.") }
    var status by remember { mutableStateOf(initial?.statusEnum ?: TournamentStatus.REGISTRATION_OPEN) }
    var bannerKey by remember { mutableStateOf(initial?.bannerKey ?: category.defaultBannerKey) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaCard,
        title = { Text(if (initial == null) "Create Tournament" else "Edit Tournament", color = ArenaWhite) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("Title") }, singleLine = true,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                }
                if (initial == null) {
                    item {
                        OutlinedTextField(
                            value = code, onValueChange = { code = it },
                            label = { Text("Match Code (e.g. AX-305)") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text("Category", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(TournamentCategory.entries) { c ->
                                FilterPill(c.displayName, category == c) {
                                    category = c
                                    mapName = c.defaultMap
                                    bannerKey = c.defaultBannerKey
                                }
                            }
                        }
                    }
                }
                item {
                    Text("Status", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TournamentStatus.entries) { s ->
                            FilterPill(s.label, status == s) { status = s }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = mapName, onValueChange = { mapName = it },
                        label = { Text("Map") }, singleLine = true,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = date, onValueChange = { date = it },
                            label = { Text("Date") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = time, onValueChange = { time = it },
                            label = { Text("Time") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = capText, onValueChange = { capText = it },
                            label = { Text("Capacity") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = coinsText, onValueChange = { coinsText = it },
                            label = { Text("Coin Pool") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = rules, onValueChange = { rules = it },
                        label = { Text("Tournament Rules") }, minLines = 2,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                }
                if (err != null) {
                    item { Text(err!!, style = MaterialTheme.typography.bodySmall, color = ArenaRedGlow) }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cap = capText.toLongOrNull()
                    val coins = coinsText.toLongOrNull() ?: 0L
                    when {
                        title.trim().length < 3 -> err = "Title must be at least 3 chars."
                        cap == null || cap !in 2L..200L -> err = "Capacity must be 2–200."
                        rules.trim().length < 5 -> err = "Rules must be at least 5 chars."
                        else -> onSave(title, code, category, mapName, date, time, cap, coins, rules, status, bannerKey)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ArenaRed)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = ArenaTextSecondary) }
        }
    )
}

@Composable
fun AdminRoomsSection(
    tournaments: List<Tournament>,
    loadedRoom: MatchRoom?,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var selectedTour by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()) }
    LaunchedEffect(selectedTour?.id) {
        selectedTour?.id?.let { adminViewModel.loadRoomForAdmin(it) }
    }

    var roomId by remember(loadedRoom, selectedTour?.id) { mutableStateOf(loadedRoom?.roomId ?: "") }
    var roomPassword by remember(loadedRoom, selectedTour?.id) { mutableStateOf(loadedRoom?.roomPassword ?: "") }
    var releaseMins by remember { mutableStateOf("15") }
    var releaseNow by remember(loadedRoom, selectedTour?.id) { mutableStateOf(loadedRoom?.released ?: false) }
    var notes by remember(loadedRoom, selectedTour?.id) { mutableStateOf(loadedRoom?.notes ?: "") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader(title = "Select Tournament Lobby") }
        item {
            if (tournaments.isEmpty()) {
                EmptyStateCard("No Tournaments", "Create a tournament first to configure room credentials.")
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tournaments, key = { it.id }) { tour ->
                        FilterPill("${tour.matchCode}: ${tour.title}", selectedTour?.id == tour.id) {
                            selectedTour = tour
                        }
                    }
                }
            }
        }
        selectedTour?.let { tour ->
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Room Credentials for ${tour.title}", style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                        OutlinedTextField(
                            value = roomId, onValueChange = { roomId = it },
                            label = { Text("Room ID") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = roomPassword, onValueChange = { roomPassword = it },
                            label = { Text("Room Password") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Release Immediately to Approved Players", style = MaterialTheme.typography.bodySmall, color = ArenaWhite)
                            Switch(
                                checked = releaseNow,
                                onCheckedChange = { releaseNow = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ArenaWhite, checkedTrackColor = ArenaRed)
                            )
                        }
                        if (!releaseNow) {
                            OutlinedTextField(
                                value = releaseMins, onValueChange = { releaseMins = it },
                                label = { Text("Scheduled Release (minutes from now)") }, singleLine = true,
                                colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedTextField(
                            value = notes, onValueChange = { notes = it },
                            label = { Text("Host Instructions (optional)") },
                            colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                adminViewModel.saveRoomCredentials(
                                    tournament = tour,
                                    roomId = roomId,
                                    roomPassword = roomPassword,
                                    releaseMinutesFromNow = releaseMins.toIntOrNull() ?: 15,
                                    releaseImmediately = releaseNow,
                                    notes = notes
                                )
                            },
                            enabled = !isBusy && roomId.trim().length >= 2 && roomPassword.trim().isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(if (releaseNow) "SAVE & RELEASE ROOM NOW" else "SAVE SCHEDULED ROOM")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPlayersSection(
    players: List<UserProfile>,
    registrations: List<Registration>,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(players, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) players else players.filter {
            it.inGameName.lowercase().contains(q) ||
                it.fullName.lowercase().contains(q) ||
                it.freeFireUid.lowercase().contains(q) ||
                it.email.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Search players by IGN, email, or FF UID") }, singleLine = true,
                colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.userId }) { player ->
            val isSuspended = player.accountStatus == AccountStatus.SUSPENDED.name
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, if (isSuspended) ArenaRed else ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(player.inGameName, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                        Text("${player.fullName} • ${player.email}", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                        Text(
                            "UID: ${player.freeFireUid.ifBlank { "Unset" }} • ${player.totalMatches}M / ${player.totalKills}K / ${player.totalPoints}P",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaTextMuted
                        )
                    }
                    OutlinedButton(
                        onClick = { adminViewModel.togglePlayerStatus(player) },
                        enabled = !isBusy
                    ) {
                        Text(
                            text = if (isSuspended) "Restore" else "Suspend",
                            color = if (isSuspended) ArenaGreen else ArenaRedGlow
                        )
                    }
                }
            }
        }
        item { SectionHeader(title = "Review Registrations") }
        items(registrations.take(25), key = { "rev_${it.id}" }) { reg ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${reg.inGameName} -> ${reg.tournamentTitle}", style = MaterialTheme.typography.titleSmall, color = ArenaWhite)
                    Text("UID: ${reg.freeFireUid} • Current: ${reg.status}", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterPill("Approve", reg.status == RegistrationStatus.APPROVED.name) {
                            adminViewModel.updateRegistrationStatus(reg, RegistrationStatus.APPROVED)
                        }
                        FilterPill("Reject", reg.status == RegistrationStatus.REJECTED.name) {
                            adminViewModel.updateRegistrationStatus(reg, RegistrationStatus.REJECTED)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminResultsSection(
    tournaments: List<Tournament>,
    players: List<UserProfile>,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var selectedTour by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()) }
    var selectedPlayer by remember(players) { mutableStateOf(players.firstOrNull()) }
    var placementText by remember { mutableStateOf("1") }
    var killsText by remember { mutableStateOf("5") }
    var coinsText by remember { mutableStateOf("") }

    val placement = placementText.toIntOrNull()?.coerceIn(1, 200) ?: 1
    val kills = killsText.toIntOrNull()?.coerceIn(0, 100) ?: 0
    val previewPoints = PointsCalculator.calculateMatchPoints(placement, kills)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader(title = "Publish Verified Match Result") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tournaments, key = { it.id }) { t ->
                    FilterPill("${t.matchCode}: ${t.title}", selectedTour?.id == t.id) { selectedTour = t }
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(players, key = { it.userId }) { p ->
                    FilterPill("${p.inGameName} (${p.freeFireUid.ifBlank { "NoUID" }})", selectedPlayer?.userId == p.userId) {
                        selectedPlayer = p
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = placementText, onValueChange = { placementText = it },
                            label = { Text("Placement (#)") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = killsText, onValueChange = { killsText = it },
                            label = { Text("Verified Kills") }, singleLine = true,
                            colors = adminFieldColors(), modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = coinsText, onValueChange = { coinsText = it },
                        label = { Text("Virtual Coins (blank = auto)") }, singleLine = true,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Calculated Points: +$previewPoints pts",
                        style = MaterialTheme.typography.titleMedium,
                        color = ArenaGold
                    )
                    Button(
                        onClick = {
                            val t = selectedTour ?: return@Button
                            val p = selectedPlayer ?: return@Button
                            adminViewModel.publishVerifiedResult(t, p, placement, kills, coinsText.toLongOrNull())
                        },
                        enabled = !isBusy && selectedTour != null && selectedPlayer != null,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("APPROVE RESULT & PUBLISH LEADERBOARD")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAnnouncementsSection(
    announcements: List<Announcement>,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AnnouncementCategory.TOURNAMENT) }
    var pinned by remember { mutableStateOf(true) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Publish Announcement", style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AnnouncementCategory.entries) { c ->
                            FilterPill(c.label, category == c) { category = c }
                        }
                    }
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("Title") }, singleLine = true,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message, onValueChange = { message = it },
                        label = { Text("Message") }, minLines = 3,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = pinned,
                            onCheckedChange = { pinned = it },
                            colors = CheckboxDefaults.colors(checkedColor = ArenaRed)
                        )
                        Text("Pin to top of Player Dashboard", style = MaterialTheme.typography.bodySmall, color = ArenaWhite)
                    }
                    Button(
                        onClick = {
                            adminViewModel.createAnnouncement(title, message, category, pinned)
                            title = ""
                            message = ""
                        },
                        enabled = !isBusy && title.trim().length >= 2 && message.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("PUBLISH ANNOUNCEMENT")
                    }
                }
            }
        }
        items(announcements, key = { it.id }) { ann ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${ann.category}${if (ann.pinned) " • PINNED" else ""}", style = MaterialTheme.typography.labelSmall, color = ArenaRedGlow)
                        Text(ann.title, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                        Text(ann.message, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                    }
                    IconButton(onClick = { adminViewModel.deleteAnnouncement(ann.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete announcement", tint = ArenaRedGlow)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCoinsSection(
    players: List<UserProfile>,
    transactions: List<CoinTransaction>,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var selectedPlayer by remember(players) { mutableStateOf(players.firstOrNull()) }
    var amountText by remember { mutableStateOf("100") }
    var txType by remember { mutableStateOf(TransactionType.ACHIEVEMENT) }
    var reason by remember { mutableStateOf("Achievement milestone bonus") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Award Virtual Coins (Non-Monetary)", style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(players, key = { it.userId }) { p ->
                            FilterPill(p.inGameName, selectedPlayer?.userId == p.userId) { selectedPlayer = p }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(TransactionType.ACHIEVEMENT, TransactionType.PARTICIPATION, TransactionType.ADMIN_AWARD)) { t ->
                            FilterPill(t.label, txType == t) { txType = t }
                        }
                    }
                    OutlinedTextField(
                        value = amountText, onValueChange = { amountText = it },
                        label = { Text("Coin Amount (1 - 10,000)") }, singleLine = true,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason, onValueChange = { reason = it },
                        label = { Text("Reason") }, singleLine = true,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val player = selectedPlayer ?: return@Button
                            val amt = amountText.toLongOrNull() ?: return@Button
                            adminViewModel.awardAchievementCoins(player, amt, txType, reason)
                        },
                        enabled = !isBusy && selectedPlayer != null && (amountText.toLongOrNull() ?: 0L) in 1L..10000L,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaGold, contentColor = ArenaBlack),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("AWARD VIRTUAL COINS")
                    }
                }
            }
        }

        item { SectionHeader(title = "Recent Virtual Coin Logs") }
        items(transactions, key = { it.id }) { tx ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tx.txType} • ${tx.description}", style = MaterialTheme.typography.bodySmall, color = ArenaWhite)
                        Text("UID: ${tx.userId.take(10)}...", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                    }
                    Text("+${tx.amount}", style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ArenaGold)
                }
            }
        }
    }
}

@Composable
fun AdminSupportSection(
    tickets: List<SupportTicket>,
    isBusy: Boolean,
    adminViewModel: AdminViewModel
) {
    var replyingTicket by remember { mutableStateOf<SupportTicket?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (tickets.isEmpty()) {
            item { EmptyStateCard("No Support Tickets", "Player support tickets will appear here.") }
        } else {
            items(tickets, key = { it.id }) { ticket ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ticket.playerName} • ${ticket.category}", style = MaterialTheme.typography.labelSmall, color = ArenaRedGlow)
                            Text(ticket.status, style = MaterialTheme.typography.labelSmall, color = ArenaAmber)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(ticket.subject, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                        Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                        if (!ticket.adminReply.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Reply: ${ticket.adminReply}", style = MaterialTheme.typography.bodySmall, color = ArenaGreen)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { replyingTicket = ticket }) {
                            Text("Reply / Update Status", color = ArenaWhite)
                        }
                    }
                }
            }
        }
    }

    replyingTicket?.let { ticket ->
        var replyText by remember { mutableStateOf(ticket.adminReply ?: "") }
        var status by remember { mutableStateOf(TicketStatus.RESOLVED) }

        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            containerColor = ArenaCard,
            title = { Text("Reply to ${ticket.playerName}", color = ArenaWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TicketStatus.entries) { s ->
                            FilterPill(s.label, status == s) { status = s }
                        }
                    }
                    OutlinedTextField(
                        value = replyText, onValueChange = { replyText = it },
                        label = { Text("Admin Reply") }, minLines = 3,
                        colors = adminFieldColors(), modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        adminViewModel.replyToTicket(ticket, replyText, status)
                        replyingTicket = null
                    },
                    enabled = !isBusy && replyText.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaRed)
                ) { Text("Send Reply") }
            },
            dismissButton = {
                TextButton(onClick = { replyingTicket = null }) { Text("Cancel", color = ArenaTextSecondary) }
            }
        )
    }
}

@Composable
fun AdminLogsSection(logs: List<AdminLog>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (logs.isEmpty()) {
            item { EmptyStateCard("No Audit Logs Yet", "Administrative changes are recorded here immutably.") }
        } else {
            items(logs, key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelSmall, color = ArenaRedGlow)
                            Text(PointsCalculator.formatTimestamp(log.createdAt), style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(log.summary, style = MaterialTheme.typography.bodySmall, color = ArenaWhite)
                        Text("By: ${log.adminEmail}", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (selected) ArenaRed else ArenaBlack,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ArenaWhite,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ArenaRed,
    unfocusedBorderColor = ArenaBorder,
    focusedTextColor = ArenaWhite,
    unfocusedTextColor = ArenaWhite
)
