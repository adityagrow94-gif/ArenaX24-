package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.data.model.VirtualWallet
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.GuestDemoRestrictedCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SectionHeader
import com.example.ui.state.UiState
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
fun EarnScreen(
    profileState: UiState<UserProfile?>,
    walletState: UiState<VirtualWallet?>,
    isGuest: Boolean = false,
    isBusy: Boolean,
    nowMs: Long,
    onClaimDailyReward: (VirtualWallet) -> Unit,
    onApplyReferralCode: (UserProfile, String) -> Unit,
    onCopiedToast: (String) -> Unit,
    onRequireAuth: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    val wallet = (walletState as? UiState.Success)?.data

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var referralInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EARN VIRTUAL COINS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ArenaWhite
                    )
                    if (isGuest) {
                        DemoModeBadge()
                    }
                }
                Text(
                    text = "Non-monetary rewards earned via daily check-ins, verified matches, and achievements.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ArenaTextSecondary
                )
            }
        }

        if (isGuest) {
            item {
                GuestDemoRestrictedCard(
                    title = "Player Rewards Locked",
                    subtitle = "Guest Demo Mode cannot claim Daily Login Coins, track achievements, or link referrals. Sign in or create an account to earn.",
                    onSignInClick = onRequireAuth
                )
            }
            return@LazyColumn
        }

        // Daily Login Reward Card
        item {
            if (wallet == null && walletState is UiState.Loading) {
                LoadingPanel("Syncing reward status...")
            } else {
                val activeWallet = wallet ?: VirtualWallet()
                val canClaim = PointsCalculator.isDailyClaimAvailable(activeWallet.lastDailyRewardAt, nowMs)
                val cooldown = PointsCalculator.formatDailyCooldownRemaining(activeWallet.lastDailyRewardAt, nowMs)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, if (canClaim) ArenaGold.copy(alpha = 0.7f) else ArenaBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF281E05), ArenaCard)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = "Daily streak",
                                        tint = ArenaGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Daily Arena Check-In",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ArenaWhite
                                        )
                                        Text(
                                            text = "Current Streak: ${activeWallet.dailyStreak} Days",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ArenaGold
                                        )
                                    }
                                }
                                Surface(
                                    color = ArenaGold.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "+25 COINS",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ArenaGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Button(
                                onClick = { onClaimDailyReward(activeWallet) },
                                enabled = canClaim && !isBusy && wallet != null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canClaim) ArenaGold else ArenaCardElevated,
                                    contentColor = if (canClaim) ArenaBlack else ArenaTextMuted
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("claim_daily_reward_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = ArenaBlack,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (canClaim) "CLAIM +25 VIRTUAL COINS" else "NEXT CLAIM IN $cooldown",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Achievement Milestones
        item {
            SectionHeader(title = "Achievement Milestones")
            Spacer(Modifier.height(10.dp))
            val matches = profile?.totalMatches ?: 0L
            val kills = profile?.totalKills ?: 0L
            val points = profile?.totalPoints ?: 0L

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AchievementProgressCard(
                    title = "Arena Veteran",
                    description = "Complete 5 verified tournament matches (Admin awards +100 coins)",
                    current = matches,
                    target = 5L
                )
                AchievementProgressCard(
                    title = "Sharpshooter",
                    description = "Record 25 verified eliminations across matches (+150 coins)",
                    current = kills,
                    target = 25L
                )
                AchievementProgressCard(
                    title = "Rank Climber",
                    description = "Reach 250 verified leaderboard points (+250 coins)",
                    current = points,
                    target = 250L
                )
            }
        }

        // Referrals Card
        if (profile != null) {
            item {
                SectionHeader(title = "My Referrals")
                Spacer(Modifier.height(10.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Invite squadmates to ArenaX24",
                            style = MaterialTheme.typography.titleMedium,
                            color = ArenaWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            color = ArenaBlack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ArenaRed.copy(alpha = 0.5f)),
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
                                    Text("YOUR INVITE CODE", style = MaterialTheme.typography.labelSmall, color = ArenaTextMuted)
                                    Text(
                                        text = profile.referralCode,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = ArenaRedGlow
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(profile.referralCode))
                                        onCopiedToast("Referral code copied!")
                                    }
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy referral code", tint = ArenaWhite)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        if (profile.referredBy.isNullOrBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = referralInput,
                                    onValueChange = { referralInput = it.uppercase() },
                                    placeholder = { Text("Friend's referral code", color = ArenaTextMuted) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ArenaRed,
                                        unfocusedBorderColor = ArenaBorder,
                                        focusedTextColor = ArenaWhite,
                                        unfocusedTextColor = ArenaWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (referralInput.trim().length >= 4) {
                                            onApplyReferralCode(profile, referralInput.trim())
                                        }
                                    },
                                    enabled = referralInput.trim().length >= 4 && !isBusy,
                                    modifier = Modifier.heightIn(min = 52.dp)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, tint = ArenaRedGlow, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Link", color = ArenaWhite)
                                }
                            }
                        } else {
                            Text(
                                text = "Linked Referral Code: ${profile.referredBy}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArenaGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementProgressCard(
    title: String,
    description: String,
    current: Long,
    target: Long
) {
    val completed = current >= target
    val progress = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        border = BorderStroke(1.dp, if (completed) ArenaGreen.copy(alpha = 0.5f) else ArenaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                        contentDescription = title,
                        tint = if (completed) ArenaGreen else ArenaRedGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, color = ArenaWhite)
                }
                Text(
                    text = "${current.coerceAtMost(target)}/$target",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = if (completed) ArenaGreen else ArenaTextSecondary
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = ArenaTextSecondary)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (completed) ArenaGreen else ArenaRed,
                trackColor = ArenaBlack
            )
        }
    }
}
