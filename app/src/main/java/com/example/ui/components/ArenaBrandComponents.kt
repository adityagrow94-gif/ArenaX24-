package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.ui.theme.ArenaAmber
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaCardElevated
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedContainer
import com.example.ui.theme.ArenaRedDark
import com.example.ui.theme.ArenaRedGlow
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.PointsCalculator

enum class PlayerBottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    EARN("earn", "Earn", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    RANKING("ranking", "Ranking", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard),
    PLAY("play", "Play", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    WALLET("wallet", "Wallet", Icons.Filled.Wallet, Icons.Outlined.AccountBalanceWallet),
    ACCOUNT("account", "Account", Icons.Filled.Person, Icons.Outlined.Person)
}

@DrawableRes
fun bannerResForKey(bannerKey: String): Int = when (bannerKey) {
    "banner_solo" -> R.drawable.img_banner_solo
    "banner_squad" -> R.drawable.img_banner_squad
    else -> R.drawable.img_hero_arena
}

/**
 * Original ArenaX24 geometric esports crest rendered via Compose Canvas.
 */
@Composable
fun ArenaX24Crest(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Shield silhouette
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.92f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.70f)
            lineTo(w * 0.5f, h * 0.95f)
            lineTo(w * 0.16f, h * 0.70f)
            lineTo(w * 0.08f, h * 0.22f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1A1A1A), Color(0xFF0A0A0A)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        drawPath(
            path = shield,
            color = ArenaRed,
            style = Stroke(width = w * 0.07f)
        )

        // Stylized X-Blade inside crest
        drawLine(
            color = ArenaRed,
            start = Offset(w * 0.28f, h * 0.30f),
            end = Offset(w * 0.72f, h * 0.70f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = ArenaWhite,
            start = Offset(w * 0.72f, h * 0.30f),
            end = Offset(w * 0.28f, h * 0.70f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun ArenaX24Wordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArenaX24Crest(size = 32.dp)
        Spacer(Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ARENA",
                    style = MaterialTheme.typography.titleLarge,
                    color = ArenaWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "X24",
                    style = MaterialTheme.typography.titleLarge,
                    color = ArenaRed,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "PLAY. COMPETE. DOMINATE.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = ArenaTextMuted
            )
        }
    }
}

@Composable
fun PlayerAvatar(
    photoUrl: String?,
    initials: String,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ArenaCardElevated)
            .border(1.5.dp, ArenaRed, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Player avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = initials.take(2).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = ArenaWhite
            )
        }
    }
}

@Composable
fun VirtualCoinBadge(
    balance: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("coin_balance_badge"),
        color = Color(0xFF281F05),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Virtual coins",
                tint = ArenaGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = balance.toString(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = ArenaGold
            )
        }
    }
}

@Composable
fun TournamentStatusPill(status: TournamentStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        TournamentStatus.REGISTRATION_OPEN -> ArenaGreen.copy(alpha = 0.16f) to ArenaGreen
        TournamentStatus.ONGOING -> ArenaRed.copy(alpha = 0.22f) to ArenaRedGlow
        TournamentStatus.UPCOMING -> ArenaAmber.copy(alpha = 0.16f) to ArenaAmber
        TournamentStatus.FULL -> Color(0xFF3A2410) to Color(0xFFFF9100)
        TournamentStatus.COMPLETED -> Color(0xFF2B2B2B) to ArenaTextSecondary
        TournamentStatus.CANCELLED -> Color(0xFF331414) to ArenaRedGlow
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Text(
            text = status.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    isJoined: Boolean,
    nowMs: Long,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = tournament.statusEnum
    val progress = if (tournament.maxCapacity > 0) {
        (tournament.registeredCount.toFloat() / tournament.maxCapacity.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("tournament_card_${tournament.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, if (isJoined) ArenaGreen.copy(alpha = 0.5f) else ArenaBorder)
    ) {
        Column {
            // Banner header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Image(
                    painter = painterResource(id = bannerResForKey(tournament.bannerKey)),
                    contentDescription = "${tournament.title} banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.18f),
                                    ArenaBlack.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ArenaBlack.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Text(
                            text = "${tournament.matchCode} • ${tournament.categoryEnum.shortLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    TournamentStatusPill(status = status)
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tournament.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = ArenaWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${tournament.gameMode} • ${tournament.mapName} • ${tournament.matchType}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isJoined) {
                        Surface(
                            color = ArenaGreen.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, ArenaGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Joined",
                                    tint = ArenaGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "JOINED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArenaGreen
                                )
                            }
                        }
                    }
                }
            }

            // Metadata and CTA
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Match schedule",
                            tint = ArenaRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${tournament.scheduledDate} • ${tournament.scheduledTime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary
                        )
                    }
                    Surface(
                        color = ArenaRedContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ENTRY: ${tournament.entryType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaRedGlow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = "Players registered",
                            tint = ArenaTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${tournament.registeredCount}/${tournament.maxCapacity} Slots",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = ArenaWhite
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "Reward coins",
                            tint = ArenaGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "+${tournament.rewardCoins} Pool",
                            style = MaterialTheme.typography.labelMedium,
                            color = ArenaGold
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (status == TournamentStatus.FULL) ArenaAmber else ArenaRed,
                    trackColor = ArenaBlack
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Starts in ${PointsCalculator.formatCountdown(tournament.scheduledTimestamp, nowMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaTextSecondary
                    )
                    Button(
                        onClick = onOpenDetails,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isJoined) ArenaCardElevated else ArenaRed,
                            contentColor = ArenaWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tournament_cta_${tournament.id}")
                    ) {
                        Text(
                            text = when {
                                isJoined -> "VIEW ROOM"
                                status == TournamentStatus.REGISTRATION_OPEN -> "JOIN MATCH"
                                else -> "MATCH INFO"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArenaBottomBar(
    currentRoute: String,
    onSelectTab: (PlayerBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ArenaSurface,
        border = BorderStroke(1.dp, ArenaBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerBottomTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val isCenterPlay = tab == PlayerBottomTab.PLAY
                val tint by animateColorAsState(
                    targetValue = when {
                        selected && isCenterPlay -> ArenaWhite
                        selected -> ArenaRed
                        else -> ArenaTextMuted
                    },
                    label = "tabTint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 6.dp)
                        .testTag("bottom_tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isCenterPlay) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) ArenaRed else ArenaCardElevated
                                )
                                .border(
                                    1.dp,
                                    if (selected) ArenaRedGlow else ArenaBorder,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingPanel(message: String = "Syncing ArenaX24...", modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = ArenaRed, strokeWidth = 3.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ArenaTextSecondary
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Filled.SportsEsports,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, ArenaBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(ArenaRedContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ArenaRed,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ArenaWhite
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ArenaRed)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ArenaWhite
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = ArenaRedGlow,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun DemoModeBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.testTag("demo_mode_badge"),
        color = ArenaAmber.copy(alpha = 0.18f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, ArenaAmber.copy(alpha = 0.7f))
    ) {
        Text(
            text = "DEMO",
            style = MaterialTheme.typography.labelSmall,
            color = ArenaAmber,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun GuestDemoRestrictedCard(
    title: String,
    subtitle: String,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, ArenaAmber.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Account required",
                    tint = ArenaAmber,
                    modifier = Modifier.size(22.dp)
                )
                DemoModeBadge()
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ArenaWhite
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ArenaTextSecondary
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onSignInClick,
                colors = ButtonDefaults.buttonColors(containerColor = ArenaRed, contentColor = ArenaWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("guest_sign_in_cta")
            ) {
                Text("SIGN IN / CREATE ACCOUNT", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
