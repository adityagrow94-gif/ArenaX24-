package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val freeFireUid: String = "",
    val inGameName: String = "",
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val totalMatches: Long = 0L,
    val totalKills: Long = 0L,
    val totalPoints: Long = 0L,
    val currentRank: Long = 0L,
    val referralCode: String = "",
    val referredBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val roleTitle: String = "Tournament Admin",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Tournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val matchCode: String = "",
    val category: String = TournamentCategory.FULL_MAP_SOLO.name,
    val gameMode: String = "",
    val mapName: String = "",
    val matchType: String = "",
    val bannerKey: String = "hero_arena",
    val scheduledDate: String = "",
    val scheduledTime: String = "",
    val scheduledTimestamp: Timestamp? = null,
    val registeredCount: Long = 0L,
    val maxCapacity: Long = 48L,
    val entryType: String = "FREE",
    val rewardCoins: Long = 0L,
    val rules: String = "",
    val status: String = TournamentStatus.UPCOMING.name,
    val roomReleased: Boolean = false,
    val roomReleaseAt: Timestamp? = null,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: TournamentCategory
        get() = TournamentCategory.fromRaw(category)

    val statusEnum: TournamentStatus
        get() = TournamentStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class RosterEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tournamentId: String = "",
    val inGameName: String = "",
    val freeFireUid: String = "",
    val slotNumber: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Registration(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val userId: String = "",
    val playerName: String = "",
    val inGameName: String = "",
    val freeFireUid: String = "",
    val status: String = RegistrationStatus.APPROVED.name,
    @ServerTimestamp val registeredAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRoom(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val credentialReleaseAt: Timestamp? = null,
    val released: Boolean = false,
    val notes: String? = null,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchResult(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val userId: String = "",
    val inGameName: String = "",
    val placement: Long = 1L,
    val kills: Long = 0L,
    val pointsAwarded: Long = 0L,
    val coinsAwarded: Long = 0L,
    val verified: Boolean = true,
    val approvedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val inGameName: String = "",
    val photoUrl: String? = null,
    val matchesPlayed: Long = 0L,
    val totalKills: Long = 0L,
    val totalPoints: Long = 0L,
    val dailyPoints: Long = 0L,
    val weeklyPoints: Long = 0L,
    val monthlyPoints: Long = 0L,
    val rank: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = AnnouncementCategory.TOURNAMENT.name,
    val pinned: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VirtualWallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val balance: Long = 0L,
    val totalEarned: Long = 0L,
    val dailyStreak: Long = 0L,
    val lastDailyRewardAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val txType: String = TransactionType.DAILY_LOGIN.name,
    val amount: Long = 0L,
    val description: String = "",
    val referenceId: String? = null,
    val awardedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val category: String = TicketCategory.TOURNAMENT.name,
    val subject: String = "",
    val message: String = "",
    val status: String = TicketStatus.OPEN.name,
    val adminReply: String? = null,
    val repliedBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = NotificationType.ANNOUNCEMENT.name,
    val referenceId: String? = null,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
