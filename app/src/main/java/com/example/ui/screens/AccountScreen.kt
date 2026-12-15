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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.GuestDemoRestrictedCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SectionHeader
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

@Composable
fun AccountScreen(
    profileState: UiState<UserProfile?>,
    registrationsState: UiState<List<Registration>>,
    tournamentsState: UiState<List<Tournament>>,
    isAdmin: Boolean,
    isGuest: Boolean = false,
    onUpdateProfile: (fullName: String, ign: String, ffUid: String, referredBy: String?) -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateMyMatches: () -> Unit,
    onNavigateEarn: () -> Unit,
    onNavigateAnnouncements: () -> Unit,
    onNavigateSupport: () -> Unit,
    onNavigateTutorial: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onLogout: () -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()

    val joinedTourIds = remember(registrations) { registrations.map { it.tournamentId }.toSet() }
    val completedJoinedCount = remember(tournaments, joinedTourIds) {
        tournaments.count { it.id in joinedTourIds && it.statusEnum == TournamentStatus.COMPLETED }
    }

    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        item {
            if (isGuest) {
                GuestDemoRestrictedCard(
                    title = "Guest Demo Account",
                    subtitle = "You are exploring ArenaX24 in read-only DEMO mode. Sign in or create an account to save your Free Fire UID, join matches & earn Virtual Coins.",
                    onSignInClick = onRequireAuth
                )
            } else if (profile == null && profileState is UiState.Loading) {
                LoadingPanel("Loading player profile...")
            } else if (profile != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                PlayerAvatar(
                                    photoUrl = profile.photoUrl,
                                    initials = profile.inGameName.ifBlank { profile.fullName },
                                    size = 58.dp
                                )
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = profile.inGameName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = ArenaWhite
                                    )
                                    Text(
                                        text = profile.fullName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaTextSecondary
                                    )
                                    Text(
                                        text = profile.email,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArenaTextMuted
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = ArenaRedGlow)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = ArenaBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ArenaBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("FREE FIRE UID", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                                    Text(
                                        text = profile.freeFireUid.ifBlank { "Tap edit to set" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = if (profile.freeFireUid.isBlank()) ArenaRedGlow else ArenaWhite
                                    )
                                }
                            }
                            Surface(
                                color = ArenaBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ArenaBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("STATUS", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                                    Text(
                                        text = profile.accountStatus,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (profile.accountStatus == "ACTIVE") ArenaGreen else ArenaRedGlow
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Player Statistics Grid
        if (!isGuest && profile != null) {
            item {
                SectionHeader(title = "My Statistics")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile("Matches Played", profile.totalMatches.toString(), ArenaWhite, Modifier.weight(1f))
                        StatTile("Total Kills", profile.totalKills.toString(), ArenaRedGlow, Modifier.weight(1f))
                        StatTile("Points", profile.totalPoints.toString(), ArenaGold, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile("Completed", completedJoinedCount.toString(), ArenaGreen, Modifier.weight(1f))
                        StatTile(
                            "Leaderboard",
                            if (profile.currentRank > 0) "#${profile.currentRank}" else "Unranked",
                            ArenaGold,
                            Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Admin Entry if Authorized (never available in Guest mode)
        if (!isGuest && isAdmin) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onNavigateAdmin)
                        .testTag("account_admin_entry"),
                    colors = CardDefaults.cardColors(containerColor = ArenaRedContainer),
                    border = BorderStroke(1.dp, ArenaRed),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin Portal", tint = ArenaRedGlow)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Admin Dashboard (/admin)", style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                                Text("Server-authorized tournament & player operations", style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ArenaWhite)
                    }
                }
            }
        }

        // Complete Account Menu
        item {
            SectionHeader(title = "Account Menu")
            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaBorder)
            ) {
                Column {
                    AccountMenuRow(
                        Icons.Filled.Person,
                        "My Profile",
                        if (isGuest) "Sign in required (DEMO)" else "Edit Free Fire UID & IGN",
                        onClick = { if (isGuest) onRequireAuth() else showEditDialog = true }
                    )
                    MenuDivider()
                    AccountMenuRow(
                        Icons.Filled.AccountBalanceWallet,
                        "My Wallet",
                        if (isGuest) "Sign in required (DEMO)" else "Virtual coin balance & history",
                        onClick = { if (isGuest) onRequireAuth() else onNavigateWallet() }
                    )
                    MenuDivider()
                    AccountMenuRow(
                        Icons.Filled.SportsEsports,
                        "My Matches",
                        if (isGuest) "Sign in required (DEMO)" else "Registered lobbies (${registrations.size})",
                        onClick = { if (isGuest) onRequireAuth() else onNavigateMyMatches() }
                    )
                    MenuDivider()
                    AccountMenuRow(
                        Icons.Filled.BarChart,
                        "My Statistics",
                        if (isGuest) "Sign in required (DEMO)" else "Kills, matches & leaderboard rank",
                        onClick = { if (isGuest) onRequireAuth() else showEditDialog = true }
                    )
                    MenuDivider()
                    AccountMenuRow(
                        Icons.Filled.EmojiEvents,
                        "My Rewards",
                        if (isGuest) "Sign in required (DEMO)" else "Daily check-in & milestones",
                        onClick = { if (isGuest) onRequireAuth() else onNavigateEarn() }
                    )
                    MenuDivider()
                    AccountMenuRow(
                        Icons.Filled.Share,
                        "My Referrals",
                        if (isGuest) "Sign in required (DEMO)" else "Invite code & squad bonuses",
                        onClick = { if (isGuest) onRequireAuth() else onNavigateEarn() }
                    )
                    MenuDivider()
                    AccountMenuRow(Icons.Filled.Campaign, "Announcements", "Latest platform & rule updates", onClick = onNavigateAnnouncements)
                    MenuDivider()
                    AccountMenuRow(Icons.AutoMirrored.Filled.HelpOutline, "App Tutorial", "How tournaments & rooms work", onClick = onNavigateTutorial)
                    MenuDivider()
                    AccountMenuRow(Icons.Filled.Info, "About Us", "ArenaX24 mission & non-monetary rules", onClick = onNavigateAbout)
                    MenuDivider()
                    AccountMenuRow(
                        Icons.Filled.HeadsetMic,
                        "Customer Support",
                        if (isGuest) "Sign in required (DEMO)" else "Submit tickets & view replies",
                        onClick = { if (isGuest) onRequireAuth() else onNavigateSupport() }
                    )
                    MenuDivider()
                    AccountMenuRow(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = if (isGuest) "Exit Demo Mode" else "Logout",
                        subtitle = if (isGuest) "Return to Sign In / Create Account" else "Sign out safely from your ArenaX24 session",
                        tint = if (isGuest) ArenaAmber else ArenaRedGlow,
                        onClick = if (isGuest) onRequireAuth else onLogout
                    )
                }
            }
        }
    }

    if (showEditDialog && profile != null) {
        var nameInput by remember { mutableStateOf(profile.fullName) }
        var ignInput by remember { mutableStateOf(profile.inGameName) }
        var ffUidInput by remember { mutableStateOf(profile.freeFireUid) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = ArenaCard,
            title = { Text("Edit Player Profile", color = ArenaWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it; err = null },
                        label = { Text("Full Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = ArenaWhite,
                            unfocusedTextColor = ArenaWhite
                        )
                    )
                    OutlinedTextField(
                        value = ignInput,
                        onValueChange = { ignInput = it; err = null },
                        label = { Text("Free Fire In-Game Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = ArenaWhite,
                            unfocusedTextColor = ArenaWhite
                        )
                    )
                    OutlinedTextField(
                        value = ffUidInput,
                        onValueChange = { ffUidInput = it; err = null },
                        label = { Text("Free Fire UID") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaRed,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = ArenaWhite,
                            unfocusedTextColor = ArenaWhite
                        )
                    )
                    if (err != null) {
                        Text(err!!, style = MaterialTheme.typography.bodySmall, color = ArenaRedGlow)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            nameInput.trim().isBlank() -> err = "Full name is required."
                            ignInput.trim().isBlank() -> err = "In-Game Name is required."
                            ffUidInput.trim().isNotEmpty() && !PointsCalculator.isValidFreeFireUid(ffUidInput) ->
                                err = "Free Fire UID must be 5–16 digits."
                            else -> {
                                onUpdateProfile(nameInput.trim(), ignInput.trim(), ffUidInput.trim(), profile.referredBy)
                                showEditDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaRed)
                ) {
                    Text("Save Profile")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = ArenaTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, ArenaBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = valueColor
            )
        }
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color = ArenaWhite,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = title, tint = if (tint == ArenaWhite) ArenaRed else tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ArenaTextMuted)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ArenaTextMuted)
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(color = ArenaBorder, thickness = 0.75.dp)
}
