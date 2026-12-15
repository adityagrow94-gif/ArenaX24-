package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.RosterEntry
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.TournamentStatusPill
import com.example.ui.components.bannerResForKey
import com.example.ui.state.MatchRoomAccessState
import com.example.ui.state.UiState
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaCardElevated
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

@Composable
fun MatchDetailsScreen(
    tournamentId: String,
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<Registration>>,
    rosterState: UiState<List<RosterEntry>>,
    profileState: UiState<UserProfile?>,
    roomAccessState: MatchRoomAccessState,
    isAdmin: Boolean,
    isGuest: Boolean = false,
    isBusy: Boolean,
    nowMs: Long,
    onSelectTournament: (String?) -> Unit,
    onBack: () -> Unit,
    onJoinMatch: (Tournament, UserProfile) -> Unit,
    onSaveFreeFireProfile: (fullName: String, ign: String, ffUid: String) -> Unit,
    onRevealRoom: (Tournament, Boolean) -> Unit,
    onShowCopiedMessage: (String) -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    DisposableEffect(tournamentId) {
        onSelectTournament(tournamentId)
        onDispose { onSelectTournament(null) }
    }

    val tournament = (tournamentsState as? UiState.Success)?.data?.firstOrNull { it.id == tournamentId }
    val profile = (profileState as? UiState.Success)?.data
    val myRegistration = (registrationsState as? UiState.Success)?.data?.firstOrNull {
        it.tournamentId == tournamentId
    }
    val isApprovedRegistered = myRegistration?.status == RegistrationStatus.APPROVED.name

    var showProfileSetupDialog by remember { mutableStateOf(false) }

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("match_details_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ArenaWhite
                )
            }
            Text(
                text = tournament?.matchCode?.let { "Match $it" } ?: "Match Details",
                style = MaterialTheme.typography.titleLarge,
                color = ArenaWhite,
                modifier = Modifier.weight(1f)
            )
            if (isGuest) {
                DemoModeBadge()
            }
        }

        if (tournament == null) {
            if (tournamentsState is UiState.Loading) {
                LoadingPanel("Loading match briefing...")
            } else {
                Box(Modifier.padding(16.dp)) {
                    EmptyStateCard("Tournament Not Found", "This match may have been removed.")
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = bannerResForKey(tournament.bannerKey)),
                        contentDescription = tournament.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, ArenaBlack.copy(alpha = 0.96f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TournamentStatusPill(status = tournament.statusEnum)
                            Surface(
                                color = ArenaRedContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "ENTRY: ${tournament.entryType}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArenaRedGlow,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = tournament.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ArenaWhite
                        )
                        Text(
                            text = "${tournament.categoryEnum.displayName} • ${tournament.mapName} • ${tournament.matchType}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaTextSecondary
                        )
                    }
                }
            }

            // Countdown + Slots + JOIN Action
            item {
                val progress = if (tournament.maxCapacity > 0) {
                    (tournament.registeredCount.toFloat() / tournament.maxCapacity.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "MATCH COUNTDOWN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArenaTextMuted
                                )
                                Text(
                                    text = PointsCalculator.formatCountdown(tournament.scheduledTimestamp, nowMs),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = ArenaRedGlow
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "REWARD POOL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArenaTextMuted
                                )
                                Text(
                                    text = "+${tournament.rewardCoins} Virtual Coins",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ArenaGold
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = ArenaRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${tournament.scheduledDate} at ${tournament.scheduledTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArenaTextSecondary
                                )
                            }
                            Text(
                                text = "${tournament.registeredCount}/${tournament.maxCapacity} Players",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ArenaWhite
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = ArenaRed,
                            trackColor = ArenaBlack
                        )

                        Spacer(Modifier.height(14.dp))

                        when {
                            isGuest -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "DEMO MODE: Guests cannot join tournaments. Sign in or create an account to register.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaAmber
                                    )
                                    Button(
                                        onClick = onRequireAuth,
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaRed, contentColor = ArenaWhite),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("guest_join_sign_in_button")
                                    ) {
                                        Text("SIGN IN TO JOIN MATCH", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            myRegistration != null -> {
                                Surface(
                                    color = ArenaGreen.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Verified, contentDescription = "Registered", tint = ArenaGreen)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Registration ${myRegistration.status}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ArenaGreen
                                            )
                                            Text(
                                                text = "IGN: ${myRegistration.inGameName} • UID: ${myRegistration.freeFireUid}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ArenaWhite
                                            )
                                        }
                                    }
                                }
                            }
                            profile?.accountStatus == AccountStatus.SUSPENDED.name -> {
                                Text(
                                    text = "Your account is currently suspended and ineligible to join.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArenaRedGlow
                                )
                            }
                            tournament.statusEnum == TournamentStatus.REGISTRATION_OPEN &&
                                tournament.registeredCount < tournament.maxCapacity -> {
                                Button(
                                    onClick = {
                                        if (profile == null) return@Button
                                        if (profile.freeFireUid.trim().length < 3 || profile.inGameName.isBlank()) {
                                            showProfileSetupDialog = true
                                        } else {
                                            onJoinMatch(tournament, profile)
                                        }
                                    },
                                    enabled = !isBusy && profile != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("join_match_button")
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(
                                            color = ArenaWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Text("JOIN MATCH (FREE)", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            else -> {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("Status: ${tournament.statusEnum.label}")
                                }
                            }
                        }
                    }
                }
            }

            // Room Credentials Gate Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, if (isApprovedRegistered || isAdmin) ArenaRed.copy(alpha = 0.55f) else ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (roomAccessState is MatchRoomAccessState.Unlocked) Icons.Filled.Key else Icons.Filled.Lock,
                                contentDescription = "Room credentials",
                                tint = if (roomAccessState is MatchRoomAccessState.Unlocked) ArenaGreen else ArenaRed
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Custom Room Credentials",
                                style = MaterialTheme.typography.titleLarge,
                                color = ArenaWhite
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Strictly restricted to approved registered players & admins according to host release schedule.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary
                        )
                        Spacer(Modifier.height(12.dp))

                        if (isGuest || (!isApprovedRegistered && !isAdmin)) {
                            Surface(
                                color = ArenaBlack,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isGuest) ArenaAmber.copy(alpha = 0.5f) else ArenaBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isGuest) {
                                        "DEMO MODE: Room ID and Password are hidden from guests and accessible only to signed-in approved players."
                                    } else {
                                        "Join this match and get approved to unlock Room ID and Password."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isGuest) ArenaAmber else ArenaTextMuted,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            when (roomAccessState) {
                                is MatchRoomAccessState.Unlocked -> {
                                    val room = roomAccessState.room
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CredentialCopyRow(
                                            label = "ROOM ID",
                                            value = room.roomId,
                                            onCopy = {
                                                clipboard.setText(AnnotatedString(room.roomId))
                                                onShowCopiedMessage("Room ID copied!")
                                            }
                                        )
                                        CredentialCopyRow(
                                            label = "PASSWORD",
                                            value = room.roomPassword,
                                            onCopy = {
                                                clipboard.setText(AnnotatedString(room.roomPassword))
                                                onShowCopiedMessage("Room Password copied!")
                                            }
                                        )
                                        if (!room.notes.isNullOrBlank()) {
                                            Text(
                                                text = "Host Note: ${room.notes}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ArenaAmber
                                            )
                                        }
                                    }
                                }
                                is MatchRoomAccessState.Locked -> {
                                    Text(
                                        text = roomAccessState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaAmber
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { onRevealRoom(tournament, isApprovedRegistered) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Check Room Release", color = ArenaWhite)
                                    }
                                }
                                is MatchRoomAccessState.Loading -> {
                                    CircularProgressIndicator(color = ArenaRed, modifier = Modifier.size(24.dp))
                                }
                                is MatchRoomAccessState.Error -> {
                                    Text(
                                        text = roomAccessState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaRedGlow
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { onRevealRoom(tournament, isApprovedRegistered) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Retry", color = ArenaWhite)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onRevealRoom(tournament, isApprovedRegistered) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ArenaCardElevated),
                                        border = BorderStroke(1.dp, ArenaRed),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("reveal_room_button")
                                    ) {
                                        Icon(Icons.Filled.Key, contentDescription = null, tint = ArenaRedGlow)
                                        Spacer(Modifier.width(8.dp))
                                        Text("REVEAL ROOM ID & PASSWORD", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tournament Rules
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(title = "Match Rules & Scoring")
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tournament.rules,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaTextSecondary
                        )
                    }
                }
            }

            // Registered Players Roster
            item {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(title = "Registered Players Roster")
                }
            }

            if (isGuest) {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            title = "Lobby Roster Protected (DEMO)",
                            subtitle = "Sign in with Google or Email to view registered player slots and join this match.",
                            actionLabel = "Sign In / Create Account",
                            onAction = onRequireAuth
                        )
                    }
                }
            } else when (rosterState) {
                is UiState.Loading -> item { LoadingPanel("Loading lobby roster...") }
                is UiState.Error -> item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard("Roster Unavailable", rosterState.message)
                    }
                }
                is UiState.Success -> {
                    val roster = rosterState.data
                    if (roster.isEmpty()) {
                        item {
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                EmptyStateCard(
                                    title = "Lobby Waiting for Players",
                                    subtitle = "Be the first striker to claim Slot #1!"
                                )
                            }
                        }
                    } else {
                        items(roster, key = { it.userId }) { entry ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = ArenaRedContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "#${entry.slotNumber}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ArenaRedGlow,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = entry.inGameName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ArenaWhite
                                            )
                                            Text(
                                                text = "FF UID: ${entry.freeFireUid}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily
                                                ),
                                                color = ArenaTextMuted
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Approved slot",
                                        tint = ArenaGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileSetupDialog && profile != null) {
        var ignInput by remember { mutableStateOf(profile.inGameName) }
        var uidInput by remember { mutableStateOf(profile.freeFireUid) }
        var localErr by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showProfileSetupDialog = false },
            containerColor = ArenaCard,
            title = {
                Text("Verify Free Fire Profile", color = ArenaWhite)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your Free Fire In-Game Name and UID before joining tournaments.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                    OutlinedTextField(
                        value = ignInput,
                        onValueChange = { ignInput = it; localErr = null },
                        label = { Text("In-Game Name (IGN)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = ArenaWhite,
                            unfocusedTextColor = ArenaWhite
                        )
                    )
                    OutlinedTextField(
                        value = uidInput,
                        onValueChange = { uidInput = it; localErr = null },
                        label = { Text("Free Fire UID (digits)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = ArenaWhite,
                            unfocusedTextColor = ArenaWhite
                        )
                    )
                    if (localErr != null) {
                        Text(localErr!!, style = MaterialTheme.typography.bodySmall, color = ArenaRedGlow)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ignInput.trim().length < 2) {
                            localErr = "Enter a valid In-Game Name."
                        } else if (!PointsCalculator.isValidFreeFireUid(uidInput)) {
                            localErr = "Enter a numeric Free Fire UID (5–16 digits)."
                        } else {
                            onSaveFreeFireProfile(profile.fullName, ignInput.trim(), uidInput.trim())
                            showProfileSetupDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaRed)
                ) {
                    Text("Save & Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileSetupDialog = false }) {
                    Text("Cancel", color = ArenaTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Surface(
        color = ArenaBlack,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = ArenaGreen
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = ArenaWhite
                )
            }
        }
    }
}
