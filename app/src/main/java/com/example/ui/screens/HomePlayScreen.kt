package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.Announcement
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.TournamentStatus
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.VirtualWallet
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TournamentCard
import com.example.ui.components.VirtualCoinBadge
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

@Composable
fun HomePlayScreen(
    profileState: UiState<UserProfile?>,
    walletState: UiState<VirtualWallet?>,
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<Registration>>,
    announcementsState: UiState<List<Announcement>>,
    notificationsState: UiState<List<UserNotification>>,
    isAdmin: Boolean,
    isGuest: Boolean = false,
    nowMs: Long,
    onOpenWallet: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenCategory: (TournamentCategory) -> Unit,
    onOpenMatchDetails: (String) -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    onSeedScheduleIfAdmin: () -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    val wallet = (walletState as? UiState.Success)?.data
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val joinedIds = remember(registrations) { registrations.map { it.tournamentId }.toSet() }
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadCount = remember(notifications) { notifications.count { !it.read } }

    var activeSectionTab by remember { mutableStateOf("UPCOMING") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header: Welcome Back + Avatar + Coins + Notifications + Support
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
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
                            photoUrl = profile?.photoUrl,
                            initials = if (isGuest) "DM" else (profile?.inGameName ?: profile?.fullName ?: "AX"),
                            size = 44.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isGuest) "GUEST PREVIEW" else "WELCOME BACK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isGuest) ArenaAmber else ArenaRedGlow
                                )
                                if (isGuest) {
                                    DemoModeBadge()
                                }
                            }
                            Text(
                                text = if (isGuest) {
                                    "Demo Explorer"
                                } else {
                                    profile?.inGameName?.ifBlank { profile.fullName } ?: "Striker"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = ArenaWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        VirtualCoinBadge(
                            balance = wallet?.balance ?: 0L,
                            onClick = onOpenWallet
                        )
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = ArenaRed) {
                                            Text(
                                                text = unreadCount.coerceAtMost(9).toString(),
                                                color = ArenaWhite
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = ArenaWhite
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSupport,
                            modifier = Modifier.testTag("support_shortcut_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HeadsetMic,
                                contentDescription = "Customer support",
                                tint = ArenaWhite
                            )
                        }
                    }
                }

                if (profile?.accountStatus == AccountStatus.SUSPENDED.name) {
                    Spacer(Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaRedContainer),
                        border = BorderStroke(1.dp, ArenaRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Account Suspended: Tournament registration is restricted. Contact Customer Support.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (isGuest) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onRequireAuth)
                            .testTag("guest_demo_home_banner"),
                        color = ArenaCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArenaAmber.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "GUEST DEMO MODE (READ-ONLY)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArenaAmber
                                )
                                Text(
                                    text = "Sign in to join matches, unlock Room IDs & use Virtual Coins.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArenaTextSecondary
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "SIGN IN",
                                style = MaterialTheme.typography.labelLarge,
                                color = ArenaRedGlow
                            )
                        }
                    }
                }

                if (!isGuest && isAdmin) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenAdminPortal)
                            .testTag("admin_portal_banner"),
                        color = ArenaRedContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArenaRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Admin portal",
                                    tint = ArenaRedGlow
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ADMIN COMMAND CENTER (/admin)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ArenaWhite
                                    )
                                    Text(
                                        text = "Manage tournaments, rooms, results & players",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaTextSecondary
                                    )
                                }
                            }
                            Text(
                                text = "OPEN",
                                style = MaterialTheme.typography.labelLarge,
                                color = ArenaRedGlow
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = ArenaCard)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_arena),
                        contentDescription = "ArenaX24 Free Fire Esports Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ArenaBlack.copy(alpha = 0.94f),
                                        ArenaBlack.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = ArenaRed,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "FREE ENTRY • VERIFIED LOBBIES",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArenaWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "PLAY. COMPETE. DOMINATE.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ArenaWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Join 7 Free Fire tournament modes, unlock Room IDs & climb the global leaderboard.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArenaTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Important Announcements Carousel
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Important Announcements",
                    actionLabel = "View All",
                    onAction = onOpenAnnouncements
                )
                Spacer(Modifier.height(10.dp))
                if (announcements.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaCard),
                        border = BorderStroke(1.dp, ArenaBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = "Announcement",
                                tint = ArenaRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Welcome to ArenaX24 Season 1",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ArenaWhite
                                )
                                Text(
                                    text = "Update your Free Fire UID in Account to register for open matches.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArenaTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(announcements.take(5), key = { it.id }) { ann ->
                            Card(
                                modifier = Modifier
                                    .width(290.dp)
                                    .clickable(onClick = onOpenAnnouncements),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (ann.pinned) ArenaRedContainer else ArenaCard
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (ann.pinned) ArenaRed else ArenaBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = ann.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaRedGlow
                                        )
                                        if (ann.pinned) {
                                            Text(
                                                text = "PINNED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ArenaGold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = ann.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ArenaWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = ann.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaTextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7 Tournament Categories
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(title = "Tournament Categories")
                Spacer(Modifier.height(10.dp))
                val countsByCat = (tournamentsState as? UiState.Success)?.data
                    ?.groupBy { it.categoryEnum }
                    ?.mapValues { it.value.size }
                    ?: emptyMap()

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(TournamentCategory.entries, key = { it.name }) { category ->
                        CategoryTileCard(
                            category = category,
                            count = countsByCat[category] ?: 0,
                            onClick = { onOpenCategory(category) }
                        )
                    }
                }
            }
        }

        // Match Section Switcher: Ongoing / Upcoming / Completed / My Matches
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(title = "Arena Matches")
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tabs = listOf(
                        "UPCOMING" to "Upcoming & Open",
                        "ONGOING" to "Ongoing",
                        "MY_MATCHES" to "My Matches (${joinedIds.size})",
                        "COMPLETED" to "Completed"
                    )
                    items(tabs, key = { it.first }) { (key, label) ->
                        val selected = activeSectionTab == key
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeSectionTab = key }
                                .testTag("match_filter_$key"),
                            color = if (selected) ArenaRed else ArenaCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) ArenaRed else ArenaBorder)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = ArenaWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Match List based on activeSectionTab
        when (tournamentsState) {
            is UiState.Loading -> {
                item { LoadingPanel("Loading ArenaX24 tournaments...") }
            }
            is UiState.Error -> {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            title = "Unable to sync tournaments",
                            subtitle = tournamentsState.message
                        )
                    }
                }
            }
            is UiState.Success -> {
                val all = tournamentsState.data
                val filtered = when (activeSectionTab) {
                    "ONGOING" -> all.filter { it.statusEnum == TournamentStatus.ONGOING }
                    "COMPLETED" -> all.filter { it.statusEnum == TournamentStatus.COMPLETED }
                    "MY_MATCHES" -> all.filter { it.id in joinedIds }
                    else -> all.filter {
                        it.statusEnum == TournamentStatus.REGISTRATION_OPEN ||
                            it.statusEnum == TournamentStatus.UPCOMING ||
                            it.statusEnum == TournamentStatus.FULL
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            val isMyMatchesGuest = activeSectionTab == "MY_MATCHES" && isGuest
                            EmptyStateCard(
                                title = when {
                                    isMyMatchesGuest -> "Sign In for My Matches"
                                    activeSectionTab == "MY_MATCHES" -> "No Joined Matches Yet"
                                    activeSectionTab == "ONGOING" -> "No Ongoing Matches Right Now"
                                    activeSectionTab == "COMPLETED" -> "No Completed Matches Yet"
                                    else -> "No Tournaments Scheduled Yet"
                                },
                                subtitle = when {
                                    isMyMatchesGuest -> "Guest Demo accounts cannot register for matches. Sign in or create an account to compete."
                                    all.isEmpty() && isAdmin && !isGuest -> "Launch starter tournaments across all 7 categories from the Admin Command Center or below."
                                    else -> "Check other categories or upcoming schedules to join a FREE match."
                                },
                                actionLabel = when {
                                    isMyMatchesGuest -> "Sign In / Create Account"
                                    all.isEmpty() && isAdmin && !isGuest -> "Launch 7 Starter Tournaments"
                                    else -> null
                                },
                                onAction = when {
                                    isMyMatchesGuest -> onRequireAuth
                                    all.isEmpty() && isAdmin && !isGuest -> onSeedScheduleIfAdmin
                                    else -> null
                                }
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { tournament ->
                        Box(Modifier.padding(horizontal = 16.dp)) {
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

@Composable
private fun CategoryTileCard(
    category: TournamentCategory,
    count: Int,
    onClick: () -> Unit
) {
    val icon: ImageVector = when (category) {
        TournamentCategory.FULL_MAP_SOLO -> Icons.Filled.Public
        TournamentCategory.LONE_WOLF_1V1 -> Icons.Filled.Person
        TournamentCategory.LONE_WOLF_2V2 -> Icons.Filled.Groups
        TournamentCategory.CLASH_SQUAD_1V1 -> Icons.Filled.Shield
        TournamentCategory.CLASH_SQUAD_2V2 -> Icons.Filled.Whatshot
        TournamentCategory.FREE_MATCH -> Icons.Filled.SportsEsports
        TournamentCategory.NIGHT_MODE -> Icons.Filled.NightsStay
    }
    val accent = when (category) {
        TournamentCategory.NIGHT_MODE -> ArenaAmber
        TournamentCategory.FREE_MATCH -> ArenaGreen
        else -> ArenaRed
    }

    Card(
        modifier = Modifier
            .width(138.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.name}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, ArenaBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.displayName,
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelLarge,
                    color = ArenaWhite
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = ArenaWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = category.defaultMap,
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
