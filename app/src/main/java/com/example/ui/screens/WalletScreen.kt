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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CoinTransaction
import com.example.data.model.TransactionType
import com.example.data.model.VirtualWallet
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GuestDemoRestrictedCard
import com.example.ui.components.LoadingPanel
import com.example.ui.components.SectionHeader
import com.example.ui.state.UiState
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaGreen
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextSecondary
import com.example.ui.theme.ArenaWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.PointsCalculator

@Composable
fun WalletScreen(
    walletState: UiState<VirtualWallet?>,
    transactionsState: UiState<List<CoinTransaction>>,
    isGuest: Boolean = false,
    onRequireAuth: () -> Unit = {}
) {
    val wallet = (walletState as? UiState.Success)?.data

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MY VIRTUAL WALLET",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ArenaWhite
                )
                if (isGuest) {
                    DemoModeBadge()
                }
            }
        }

        if (isGuest) {
            item {
                GuestDemoRestrictedCard(
                    title = "Virtual Wallet Locked",
                    subtitle = "Sign in or create an ArenaX24 account to access your non-monetary Virtual Coin balance and ledger.",
                    onSignInClick = onRequireAuth
                )
            }
            item {
                Surface(
                    color = ArenaCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Non-monetary notice",
                            tint = ArenaGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.non_monetary_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaTextSecondary
                        )
                    }
                }
            }
            return@LazyColumn
        }

        // Virtual Balance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                border = BorderStroke(1.dp, ArenaGold.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF2B2006), ArenaCard)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Virtual Coins",
                                tint = ArenaGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "ARENAX24 VIRTUAL COINS",
                                style = MaterialTheme.typography.labelLarge,
                                color = ArenaGold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = (wallet?.balance ?: 0L).toString(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = ArenaWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Lifetime Earned: ${wallet?.totalEarned ?: 0L} Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArenaTextSecondary
                            )
                            Text(
                                text = "Streak: ${wallet?.dailyStreak ?: 0L}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArenaGold
                            )
                        }
                    }
                }
            }
        }

        // Strict Non-Monetary Policy Banner
        item {
            Surface(
                color = ArenaCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ArenaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Non-monetary notice",
                        tint = ArenaGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.non_monetary_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = ArenaTextSecondary
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Coin Transaction History")
        }

        when (transactionsState) {
            is UiState.Loading -> item { LoadingPanel("Loading coin ledger...") }
            is UiState.Error -> item {
                EmptyStateCard("Unable to load transactions", transactionsState.message)
            }
            is UiState.Success -> {
                val txs = transactionsState.data
                if (txs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Coin Transactions Yet",
                            subtitle = "Claim your Daily Login Reward in the Earn tab or compete in matches!"
                        )
                    }
                } else {
                    items(txs, key = { it.id }) { tx ->
                        val typeLabel = TransactionType.fromRaw(tx.txType).label
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ArenaCard),
                            border = BorderStroke(1.dp, ArenaBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ArenaGreen.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowDownward,
                                            contentDescription = typeLabel,
                                            tint = ArenaGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = typeLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ArenaWhite
                                        )
                                        Text(
                                            text = tx.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ArenaTextSecondary
                                        )
                                        Text(
                                            text = PointsCalculator.formatTimestamp(tx.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaTextMuted
                                        )
                                    }
                                }
                                Text(
                                    text = "+${tx.amount}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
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
