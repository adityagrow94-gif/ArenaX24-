package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.NotificationType
import com.example.data.model.Registration
import com.example.data.model.SupportTicket
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.Tournament
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.ui.components.ArenaX24Wordmark
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GuestDemoRestrictedCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.TournamentCard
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
import com.example.util.LocalNotificationHelper
import com.example.util.PointsCalculator

@Composable
fun SupportScreen(
    profileState: UiState<UserProfile?>,
    ticketsState: UiState<List<SupportTicket>>,
    isGuest: Boolean = false,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitTicket: (playerName: String, category: TicketCategory, subject: String, message: String) -> Unit,
    onCloseTicket: (String) -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    var selectedCategory by remember { mutableStateOf(TicketCategory.TOURNAMENT) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        SimpleTopBar("Customer Support", onBack)

        if (isGuest) {
            Box(Modifier.padding(16.dp)) {
                GuestDemoRestrictedCard(
                    title = "Customer Support Locked",
                    subtitle = "Sign in or create an ArenaX24 account to submit support tickets and receive admin replies.",
                    onSignInClick = onRequireAuth
                )
            }
            return
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.HeadsetMic, contentDescription = null, tint = ArenaRed)
                            Spacer(Modifier.width(8.dp))
                            Text("Submit Support Ticket", style = MaterialTheme.typography.titleLarge, color = ArenaWhite)
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TicketCategory.entries, key = { it.name }) { cat ->
                                val selected = cat == selectedCategory
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedCategory = cat },
                                    color = if (selected) ArenaRed else ArenaBlack,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ArenaWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it; validationError = null },
                            label = { Text("Subject") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArenaRed,
                                unfocusedBorderColor = ArenaBorder,
                                focusedTextColor = ArenaWhite,
                                unfocusedTextColor = ArenaWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_subject_input")
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it; validationError = null },
                            label = { Text("Describe your issue") },
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArenaRed,
                                unfocusedBorderColor = ArenaBorder,
                                focusedTextColor = ArenaWhite,
                                unfocusedTextColor = ArenaWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_message_input")
                        )

                        if (validationError != null) {
                            Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = ArenaRedGlow)
                        }

                        Button(
                            onClick = {
                                when {
                                    subject.trim().length < 3 -> validationError = "Subject must be at least 3 characters."
                                    message.trim().length < 5 -> validationError = "Message must be at least 5 characters."
                                    else -> {
                                        onSubmitTicket(
                                            profile?.inGameName ?: profile?.fullName ?: "Player",
                                            selectedCategory,
                                            subject,
                                            message
                                        )
                                        subject = ""
                                        message = ""
                                    }
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("submit_ticket_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(color = ArenaWhite, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("SUBMIT TICKET", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "My Ticket History") }

            when (ticketsState) {
                is UiState.Loading -> item { LoadingPanel("Loading support tickets...") }
                is UiState.Error -> item { EmptyStateCard("Tickets Unavailable", ticketsState.message) }
                is UiState.Success -> {
                    val tickets = ticketsState.data
                    if (tickets.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Support Tickets",
                                subtitle = "Need help with a match or room credentials? Submit a ticket above."
                            )
                        }
                    } else {
                        items(tickets, key = { it.id }) { ticket ->
                            val status = TicketStatus.fromRaw(ticket.status)
                            val statusColor = when (status) {
                                TicketStatus.OPEN -> ArenaAmber
                                TicketStatus.IN_PROGRESS -> ArenaRedGlow
                                TicketStatus.RESOLVED -> ArenaGreen
                                TicketStatus.CLOSED -> ArenaTextMuted
                            }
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
                                        Text(
                                            text = TicketCategory.fromRaw(ticket.category).label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaRedGlow
                                        )
                                        Text(
                                            text = status.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(ticket.subject, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                                    Spacer(Modifier.height(4.dp))
                                    Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)

                                    if (!ticket.adminReply.isNullOrBlank()) {
                                        Spacer(Modifier.height(10.dp))
                                        Surface(
                                            color = ArenaBlack,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, ArenaGreen.copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("ADMIN REPLY", style = MaterialTheme.typography.labelSmall, color = ArenaGreen)
                                                Spacer(Modifier.height(2.dp))
                                                Text(ticket.adminReply, style = MaterialTheme.typography.bodySmall, color = ArenaWhite)
                                            }
                                        }
                                    }
                                    if (status != TicketStatus.CLOSED) {
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { onCloseTicket(ticket.id) },
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        ) {
                                            Text("Mark Closed", color = ArenaTextSecondary)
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
}

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<UserNotification>>,
    announcementsState: UiState<List<Announcement>>,
    isGuest: Boolean = false,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val context = LocalContext.current
    var hasNotifPerm by remember { mutableStateOf(LocalNotificationHelper.hasNotificationPermission(context)) }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            LocalNotificationHelper.ensureChannel(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        SimpleTopBar("Notifications & Alerts", onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaRedContainer),
                        border = BorderStroke(1.dp, ArenaRed),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = ArenaRedGlow)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Enable device alerts for Room ID releases and Match Start reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArenaWhite
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = ArenaRed)
                            ) {
                                Text("Enable")
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "My Match Alerts") }

            if (isGuest) {
                item {
                    GuestDemoRestrictedCard(
                        title = "Personal Match Alerts Locked",
                        subtitle = "Sign in to receive room credential release alerts, slot confirmations, and verified result notifications.",
                        onSignInClick = onRequireAuth
                    )
                }
            } else when (notificationsState) {
                is UiState.Loading -> item { LoadingPanel("Loading alerts...") }
                is UiState.Error -> item { EmptyStateCard("Alerts Unavailable", notificationsState.message) }
                is UiState.Success -> {
                    val notifs = notificationsState.data
                    if (notifs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Personal Alerts Yet",
                                subtitle = "Registration confirmations, room detail drops, and verified results will appear here."
                            )
                        }
                    } else {
                        items(notifs, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (!item.read) onMarkRead(item.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (!item.read) ArenaRedContainer else ArenaCard
                                ),
                                border = BorderStroke(1.dp, if (!item.read) ArenaRed else ArenaBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = NotificationType.fromRaw(item.type).label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaRedGlow
                                        )
                                        Text(
                                            text = PointsCalculator.formatTimestamp(item.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaTextMuted
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                                    Text(item.body, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                SectionHeader(title = "Platform Announcements")
            }

            val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
            items(announcements, key = { "ann_${it.id}" }) { ann ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(ann.category, style = MaterialTheme.typography.labelSmall, color = ArenaGold)
                        Spacer(Modifier.height(4.dp))
                        Text(ann.title, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                        Text(ann.message, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementsScreen(
    announcementsState: UiState<List<Announcement>>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        SimpleTopBar("Arena Announcements", onBack)
        when (announcementsState) {
            is UiState.Loading -> LoadingPanel()
            is UiState.Error -> Box(Modifier.padding(16.dp)) {
                EmptyStateCard("Error", announcementsState.message)
            }
            is UiState.Success -> {
                val list = announcementsState.data
                if (list.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard("No Announcements", "Official ArenaX24 notices will appear here.", Icons.Filled.Campaign)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list, key = { it.id }) { ann ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = if (ann.pinned) ArenaRedContainer else ArenaCard),
                                border = BorderStroke(1.dp, if (ann.pinned) ArenaRed else ArenaBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(ann.category, style = MaterialTheme.typography.labelSmall, color = ArenaRedGlow)
                                        Text(PointsCalculator.formatTimestamp(ann.createdAt), style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(ann.title, style = MaterialTheme.typography.titleLarge, color = ArenaWhite)
                                    Spacer(Modifier.height(4.dp))
                                    Text(ann.message, style = MaterialTheme.typography.bodyMedium, color = ArenaTextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyMatchesScreen(
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<Registration>>,
    isGuest: Boolean = false,
    nowMs: Long,
    onBack: () -> Unit,
    onOpenMatchDetails: (String) -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val joinedIds = remember(registrations) { registrations.map { it.tournamentId }.toSet() }
    val myTournaments = remember(tournaments, joinedIds) { tournaments.filter { it.id in joinedIds } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        SimpleTopBar("My Joined Matches", onBack)
        if (isGuest) {
            Box(Modifier.padding(16.dp)) {
                GuestDemoRestrictedCard(
                    title = "My Matches Locked (DEMO)",
                    subtitle = "Guest Demo accounts cannot join tournaments. Sign in or create an account to register and track your matches.",
                    onSignInClick = onRequireAuth
                )
            }
        } else if (myTournaments.isEmpty()) {
            Box(Modifier.padding(16.dp)) {
                EmptyStateCard(
                    title = "No Joined Matches Yet",
                    subtitle = "Join any Free Fire tournament from the Play tab to track countdowns and unlock Room IDs."
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(myTournaments, key = { it.id }) { tour ->
                    TournamentCard(
                        tournament = tour,
                        isJoined = true,
                        nowMs = nowMs,
                        onOpenDetails = { onOpenMatchDetails(tour.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun TutorialAndAboutScreen(
    isTutorial: Boolean,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
            .safeDrawingPadding()
    ) {
        SimpleTopBar(if (isTutorial) "App Tutorial" else "About ArenaX24", onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ArenaX24Wordmark()
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isTutorial) {
                                "How to Compete in ArenaX24"
                            } else {
                                "Competitive Free Fire Esports Platform"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = ArenaWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isTutorial) {
                                "1. Verify your Free Fire UID & In-Game Name in Account.\n" +
                                    "2. Browse any of the 7 categories on the Play tab.\n" +
                                    "3. Tap JOIN MATCH (100% FREE) before slots fill.\n" +
                                    "4. Open Match Details when room credentials release to copy Room ID & Password.\n" +
                                    "5. Climb the Live Leaderboard as admins verify placements & kills!"
                            } else {
                                "ArenaX24 is built for fair, verified community esports tournaments. " +
                                    "All matches are free to enter. Virtual Coins are non-monetary digital achievement points only — " +
                                    "no deposits, no cash withdrawals, and no player-to-player transfers."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaTextSecondary
                        )
                    }
                }
            }
            if (!isTutorial) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        border = BorderStroke(1.dp, ArenaBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.non_monetary_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaGold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ArenaWhite)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = ArenaWhite
        )
    }
}

@Composable
fun AdminRestrictedScreen(onBack: () -> Unit) {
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
            subtitle = "Guest Demo and regular player accounts cannot access administrative operations."
        )
    }
}
