package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AdminLog
import com.example.data.model.Announcement
import com.example.data.model.AnnouncementCategory
import com.example.data.model.CoinTransaction
import com.example.data.model.MatchRoom
import com.example.data.model.NotificationType
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.VirtualWallet
import com.example.util.PointsCalculator
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAdminIdentity(): Pair<String, String> {
        val user = auth.currentUser
            ?: throw IllegalStateException("Admin session required.")
        return user.uid to (user.email ?: "admin@arenax24.app")
    }

    fun observeAllPlayers(expectedUid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, expectedUid)
                    throw error
                }
        )
    }

    fun observeAllRegistrations(expectedUid: String): Flow<List<Registration>> = flow {
        val path = "registrations"
        emitAll(
            db.collection(path)
                .orderBy("registeredAt", Query.Direction.DESCENDING)
                .limit(150)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Registration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, expectedUid)
                    throw error
                }
        )
    }

    fun observeAllTickets(expectedUid: String): Flow<List<SupportTicket>> = flow {
        val path = "support_tickets"
        emitAll(
            db.collection(path)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, expectedUid)
                    throw error
                }
        )
    }

    fun observeAllTransactions(expectedUid: String): Flow<List<CoinTransaction>> = flow {
        val path = "transactions"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(120)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, expectedUid)
                    throw error
                }
        )
    }

    fun observeAdminLogs(expectedUid: String): Flow<List<AdminLog>> = flow {
        val path = "admin_logs"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, expectedUid)
                    throw error
                }
        )
    }

    suspend fun createTournament(
        title: String,
        matchCode: String,
        category: TournamentCategory,
        gameMode: String,
        mapName: String,
        matchType: String,
        bannerKey: String,
        scheduledDate: String,
        scheduledTime: String,
        scheduledTimestamp: Timestamp,
        maxCapacity: Long,
        rewardCoins: Long,
        rules: String,
        status: TournamentStatus
    ): Result<String> {
        val docId = "tour_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val path = "tournaments/$docId"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            require(title.trim().length in 3..120) { "Title must be 3 to 120 characters." }
            require(matchCode.trim().length in 2..32) { "Match code must be 2 to 32 characters." }
            require(maxCapacity in 2L..200L) { "Capacity must be between 2 and 200." }
            require(rewardCoins in 0L..50000L) { "Reward coins must be 0 to 50000." }
            require(rules.trim().length in 5..4000) { "Rules must be at least 5 characters." }

            val batch = db.batch()
            batch.set(
                db.collection("tournaments").document(docId),
                mapOf(
                    "title" to title.trim(),
                    "matchCode" to matchCode.trim().uppercase(),
                    "category" to category.name,
                    "gameMode" to gameMode.trim().take(60),
                    "mapName" to mapName.trim().take(60),
                    "matchType" to matchType.trim().take(40),
                    "bannerKey" to bannerKey.trim().take(120),
                    "scheduledDate" to scheduledDate.trim().take(32),
                    "scheduledTime" to scheduledTime.trim().take(32),
                    "scheduledTimestamp" to scheduledTimestamp,
                    "registeredCount" to 0L,
                    "maxCapacity" to maxCapacity,
                    "entryType" to "FREE",
                    "rewardCoins" to rewardCoins,
                    "rules" to rules.trim(),
                    "status" to status.name,
                    "roomReleased" to false,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch = batch,
                adminUid = adminUid,
                adminEmail = adminEmail,
                action = "CREATE_TOURNAMENT",
                targetCollection = "tournaments",
                targetId = docId,
                summary = "Created ${title.trim()} (${category.displayName}, $status)"
            )
            batch.commit().await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournament(
        tournamentId: String,
        title: String,
        mapName: String,
        scheduledDate: String,
        scheduledTime: String,
        maxCapacity: Long,
        rewardCoins: Long,
        rules: String,
        status: TournamentStatus
    ): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            require(title.trim().length in 3..120) { "Title must be 3 to 120 characters." }
            require(maxCapacity in 2L..200L) { "Capacity must be 2 to 200." }
            require(rules.trim().length in 5..4000) { "Rules must be at least 5 characters." }

            val batch = db.batch()
            batch.update(
                db.collection("tournaments").document(tournamentId),
                mapOf(
                    "title" to title.trim(),
                    "mapName" to mapName.trim().take(60),
                    "scheduledDate" to scheduledDate.trim().take(32),
                    "scheduledTime" to scheduledTime.trim().take(32),
                    "maxCapacity" to maxCapacity,
                    "rewardCoins" to rewardCoins.coerceIn(0L, 50000L),
                    "rules" to rules.trim(),
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                "UPDATE_TOURNAMENT", "tournaments", tournamentId,
                "Updated tournament '${title.trim()}' -> status ${status.name}"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTournament(tournament: Tournament): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val batch = db.batch()
            batch.delete(db.collection("tournaments").document(tournament.id))
            addAuditLog(
                batch, adminUid, adminEmail,
                "DELETE_TOURNAMENT", "tournaments", tournament.id,
                "Deleted tournament '${tournament.title}' (${tournament.matchCode})"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertMatchRoom(
        tournament: Tournament,
        roomId: String,
        roomPassword: String,
        releaseMinutesFromNow: Int,
        releaseImmediately: Boolean,
        notes: String?
    ): Result<Unit> {
        val path = "matches/${tournament.id}"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val cleanRoomId = roomId.trim()
            val cleanPass = roomPassword.trim()
            require(cleanRoomId.length in 2..40) { "Room ID must be 2 to 40 characters." }
            require(cleanPass.length in 1..40) { "Room password must be 1 to 40 characters." }

            val releaseDate = if (releaseImmediately) {
                Date(System.currentTimeMillis() - 1000L)
            } else {
                Date(System.currentTimeMillis() + releaseMinutesFromNow.coerceAtLeast(1) * 60_000L)
            }
            val releaseTimestamp = Timestamp(releaseDate)

            val existing = db.collection("matches").document(tournament.id).get().await()
            val batch = db.batch()

            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "roomId" to cleanRoomId,
                    "roomPassword" to cleanPass,
                    "credentialReleaseAt" to releaseTimestamp,
                    "released" to releaseImmediately,
                    "updatedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                notes?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["notes"] = it.take(500) }
                batch.update(db.collection("matches").document(tournament.id), updates)
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "tournamentId" to tournament.id,
                    "roomId" to cleanRoomId,
                    "roomPassword" to cleanPass,
                    "credentialReleaseAt" to releaseTimestamp,
                    "released" to releaseImmediately,
                    "updatedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                notes?.trim()?.takeIf { it.isNotEmpty() }?.let { createMap["notes"] = it.take(500) }
                batch.set(db.collection("matches").document(tournament.id), createMap)
            }

            batch.update(
                db.collection("tournaments").document(tournament.id),
                mapOf(
                    "roomReleased" to releaseImmediately,
                    "roomReleaseAt" to releaseTimestamp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            addAuditLog(
                batch, adminUid, adminEmail,
                if (releaseImmediately) "RELEASE_ROOM" else "CONFIGURE_ROOM",
                "matches", tournament.id,
                "Configured room for ${tournament.title} (released=$releaseImmediately)"
            )
            batch.commit().await()

            // Notify approved registered players if released immediately
            if (releaseImmediately) {
                val regs = db.collection("registrations")
                    .whereEqualTo("tournamentId", tournament.id)
                    .get()
                    .await()
                if (!regs.isEmpty) {
                    val notifBatch = db.batch()
                    regs.documents.forEach { doc ->
                        val targetUid = doc.getString("userId") ?: return@forEach
                        val status = doc.getString("status") ?: ""
                        if (status == RegistrationStatus.APPROVED.name) {
                            val nid = "room_${tournament.id}_${System.currentTimeMillis()}"
                            notifBatch.set(
                                db.collection("users").document(targetUid)
                                    .collection("notifications").document(nid),
                                mapOf(
                                    "userId" to targetUid,
                                    "title" to "Room Details Released",
                                    "body" to "${tournament.title} (${tournament.matchCode}) Room ID & Password are now unlocked in Match Details.",
                                    "type" to NotificationType.ROOM_RELEASED.name,
                                    "referenceId" to tournament.id,
                                    "read" to false,
                                    "createdAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                    notifBatch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun getMatchRoomForAdmin(tournamentId: String): Result<MatchRoom?> {
        val path = "matches/$tournamentId"
        return try {
            requireAdminIdentity()
            val snap = db.collection("matches").document(tournamentId).get().await()
            Result.success(snap.toObject(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun setPlayerAccountStatus(player: UserProfile, newStatus: AccountStatus): Result<Unit> {
        val path = "users/${player.userId}"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val batch = db.batch()
            batch.update(
                db.collection("users").document(player.userId),
                mapOf(
                    "accountStatus" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                if (newStatus == AccountStatus.SUSPENDED) "SUSPEND_PLAYER" else "RESTORE_PLAYER",
                "users", player.userId,
                "Set ${player.inGameName} (${player.email}) status to ${newStatus.name}"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRegistrationStatus(
        registration: Registration,
        newStatus: RegistrationStatus
    ): Result<Unit> {
        val path = "registrations/${registration.id}"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val batch = db.batch()
            batch.update(
                db.collection("registrations").document(registration.id),
                mapOf(
                    "status" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                "REVIEW_REGISTRATION", "registrations", registration.id,
                "Set registration for ${registration.inGameName} in ${registration.tournamentTitle} to ${newStatus.name}"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishVerifiedResult(
        tournament: Tournament,
        targetPlayer: UserProfile,
        placement: Int,
        kills: Int,
        customCoins: Long?
    ): Result<Unit> {
        val resultId = "${tournament.id}_${targetPlayer.userId}"
        val path = "results/$resultId"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            require(placement in 1..200) { "Placement must be 1 to 200." }
            require(kills in 0..100) { "Kills must be 0 to 100." }

            val points = PointsCalculator.calculateMatchPoints(placement, kills)
            val coins = (customCoins ?: PointsCalculator.calculateRecommendedCoins(placement, kills, tournament.rewardCoins))
                .coerceIn(0L, 10000L)

            val walletRef = db.collection("virtual_wallets").document(targetPlayer.userId)
            val walletSnap = walletRef.get().await()
            val lbRef = db.collection("leaderboard").document(targetPlayer.userId)
            val lbSnap = lbRef.get().await()

            val batch = db.batch()

            // 1. Write verified match result
            batch.set(
                db.collection("results").document(resultId),
                mapOf(
                    "tournamentId" to tournament.id,
                    "tournamentTitle" to tournament.title.take(120),
                    "userId" to targetPlayer.userId,
                    "inGameName" to targetPlayer.inGameName.take(40),
                    "placement" to placement.toLong(),
                    "kills" to kills.toLong(),
                    "pointsAwarded" to points,
                    "coinsAwarded" to coins,
                    "verified" to true,
                    "approvedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 2. Update user aggregate stats
            val nextMatches = targetPlayer.totalMatches + 1L
            val nextKills = targetPlayer.totalKills + kills.toLong()
            val nextPoints = targetPlayer.totalPoints + points
            batch.update(
                db.collection("users").document(targetPlayer.userId),
                mapOf(
                    "totalMatches" to nextMatches,
                    "totalKills" to nextKills,
                    "totalPoints" to nextPoints,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 3. Update leaderboard entry
            val prevDaily = lbSnap.getLong("dailyPoints") ?: 0L
            val prevWeekly = lbSnap.getLong("weeklyPoints") ?: 0L
            val prevMonthly = lbSnap.getLong("monthlyPoints") ?: 0L
            val lbMap = mutableMapOf<String, Any>(
                "userId" to targetPlayer.userId,
                "inGameName" to targetPlayer.inGameName.take(40),
                "matchesPlayed" to nextMatches,
                "totalKills" to nextKills,
                "totalPoints" to nextPoints,
                "dailyPoints" to (prevDaily + points),
                "weeklyPoints" to (prevWeekly + points),
                "monthlyPoints" to (prevMonthly + points),
                "rank" to (lbSnap.getLong("rank") ?: 1L).coerceAtLeast(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            targetPlayer.photoUrl?.take(500)?.let { lbMap["photoUrl"] = it }
            batch.set(lbRef, lbMap)

            // 4. Award virtual coins if > 0
            if (coins > 0L) {
                if (walletSnap.exists()) {
                    val curBal = walletSnap.getLong("balance") ?: 0L
                    val curEarned = walletSnap.getLong("totalEarned") ?: 0L
                    batch.update(
                        walletRef,
                        mapOf(
                            "balance" to (curBal + coins),
                            "totalEarned" to (curEarned + coins),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.set(
                        walletRef,
                        mapOf(
                            "userId" to targetPlayer.userId,
                            "balance" to coins,
                            "totalEarned" to coins,
                            "dailyStreak" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val txId = "res_${tournament.id}_${System.currentTimeMillis()}"
                batch.set(
                    db.collection("transactions").document(txId),
                    mapOf(
                        "userId" to targetPlayer.userId,
                        "txType" to TransactionType.TOURNAMENT_BONUS.name,
                        "amount" to coins,
                        "description" to "Rank #$placement ($kills kills) in ${tournament.title}",
                        "referenceId" to tournament.id,
                        "awardedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // 5. Notify player
            val notifId = "res_${tournament.id}_${System.currentTimeMillis()}"
            batch.set(
                db.collection("users").document(targetPlayer.userId)
                    .collection("notifications").document(notifId),
                mapOf(
                    "userId" to targetPlayer.userId,
                    "title" to "Match Result Published",
                    "body" to "Verified Rank #$placement • $kills Kills • +$points pts • +$coins Virtual Coins in ${tournament.title}.",
                    "type" to NotificationType.RESULT_PUBLISHED.name,
                    "referenceId" to tournament.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            addAuditLog(
                batch, adminUid, adminEmail,
                "PUBLISH_RESULT", "results", resultId,
                "Published Rank #$placement ($kills kills, +$points pts, +$coins coins) for ${targetPlayer.inGameName}"
            )
            batch.commit().await()

            // Recompute leaderboard ranks cleanly
            recomputeLeaderboardRanks()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recomputeLeaderboardRanks(): Result<Unit> {
        return try {
            requireAdminIdentity()
            val snaps = db.collection("leaderboard")
                .orderBy("totalPoints", Query.Direction.DESCENDING)
                .limit(200)
                .get()
                .await()
            if (snaps.isEmpty) return Result.success(Unit)
            val batch = db.batch()
            snaps.documents.forEachIndexed { index, doc ->
                val rank = (index + 1).toLong()
                val uid = doc.id
                batch.update(
                    db.collection("leaderboard").document(uid),
                    mapOf("rank" to rank, "updatedAt" to FieldValue.serverTimestamp())
                )
                batch.update(
                    db.collection("users").document(uid),
                    mapOf("currentRank" to rank, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "leaderboard")
            Result.failure(e)
        }
    }

    suspend fun awardAchievementCoins(
        targetPlayer: UserProfile,
        amount: Long,
        txType: TransactionType,
        reason: String
    ): Result<Unit> {
        val path = "virtual_wallets/${targetPlayer.userId}"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            require(amount in 1L..10000L) { "Coin award must be between 1 and 10,000." }
            require(reason.trim().length in 2..240) { "Reason must be 2 to 240 characters." }

            val walletRef = db.collection("virtual_wallets").document(targetPlayer.userId)
            val walletSnap = walletRef.get().await()
            val batch = db.batch()

            if (walletSnap.exists()) {
                val curBal = walletSnap.getLong("balance") ?: 0L
                val curEarned = walletSnap.getLong("totalEarned") ?: 0L
                batch.update(
                    walletRef,
                    mapOf(
                        "balance" to (curBal + amount),
                        "totalEarned" to (curEarned + amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    walletRef,
                    mapOf(
                        "userId" to targetPlayer.userId,
                        "balance" to amount,
                        "totalEarned" to amount,
                        "dailyStreak" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val txId = "adm_${targetPlayer.userId}_${System.currentTimeMillis()}"
            batch.set(
                db.collection("transactions").document(txId),
                mapOf(
                    "userId" to targetPlayer.userId,
                    "txType" to txType.name,
                    "amount" to amount,
                    "description" to reason.trim(),
                    "awardedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                "AWARD_COINS", "virtual_wallets", targetPlayer.userId,
                "Awarded +$amount coins (${txType.label}) to ${targetPlayer.inGameName}: ${reason.trim()}"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createAnnouncement(
        title: String,
        message: String,
        category: AnnouncementCategory,
        pinned: Boolean
    ): Result<Unit> {
        val docId = "ann_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val path = "announcements/$docId"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            require(title.trim().length in 2..120) { "Title must be 2 to 120 characters." }
            require(message.trim().length in 2..1000) { "Message must be 2 to 1000 characters." }
            val batch = db.batch()
            batch.set(
                db.collection("announcements").document(docId),
                mapOf(
                    "title" to title.trim(),
                    "message" to message.trim(),
                    "category" to category.name,
                    "pinned" to pinned,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                "CREATE_ANNOUNCEMENT", "announcements", docId,
                "Published announcement '${title.trim()}'"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val batch = db.batch()
            batch.delete(db.collection("announcements").document(announcementId))
            addAuditLog(
                batch, adminUid, adminEmail,
                "DELETE_ANNOUNCEMENT", "announcements", announcementId,
                "Deleted announcement $announcementId"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun replyToTicket(
        ticket: SupportTicket,
        reply: String,
        newStatus: TicketStatus
    ): Result<Unit> {
        val path = "support_tickets/${ticket.id}"
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val cleanReply = reply.trim()
            require(cleanReply.length in 2..2000) { "Reply must be 2 to 2000 characters." }
            val batch = db.batch()
            batch.update(
                db.collection("support_tickets").document(ticket.id),
                mapOf(
                    "adminReply" to cleanReply,
                    "repliedBy" to adminUid,
                    "status" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                "REPLY_TICKET", "support_tickets", ticket.id,
                "Replied to ${ticket.playerName}'s ticket (${newStatus.name})"
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedArenaTournaments(): Result<Int> {
        return try {
            val (adminUid, adminEmail) = requireAdminIdentity()
            val existing = db.collection("tournaments").limit(1).get().await()
            if (!existing.isEmpty) {
                return Result.success(0)
            }
            val nowMs = System.currentTimeMillis()
            val samples = listOf(
                Triple(TournamentCategory.FULL_MAP_SOLO, "Bermuda Championship Solo", 48L) to (180_000_000L to 250L),
                Triple(TournamentCategory.LONE_WOLF_1V1, "Iron Cage 1v1 Showdown", 16L) to (90_000_000L to 150L),
                Triple(TournamentCategory.LONE_WOLF_2V2, "Twin Blade 2v2 Duel", 24L) to (120_000_000L to 200L),
                Triple(TournamentCategory.CLASH_SQUAD_1V1, "Nexterra CS 1v1 Rush", 16L) to (60_000_000L to 150L),
                Triple(TournamentCategory.CLASH_SQUAD_2V2, "Kalahari CS 2v2 Arena", 24L) to (150_000_000L to 220L),
                Triple(TournamentCategory.FREE_MATCH, "Open Community Scrims", 48L) to (45_000_000L to 100L),
                Triple(TournamentCategory.NIGHT_MODE, "Midnight Ops Invitational", 32L) to (240_000_000L to 300L)
            )
            val batch = db.batch()
            samples.forEachIndexed { idx, (triple, timing) ->
                val (cat, title, cap) = triple
                val (offsetMs, coins) = timing
                val id = "tour_seed_${idx + 1}"
                val matchTs = Timestamp(Date(nowMs + offsetMs))
                batch.set(
                    db.collection("tournaments").document(id),
                    mapOf(
                        "title" to title,
                        "matchCode" to "AX-${201 + idx}",
                        "category" to cat.name,
                        "gameMode" to cat.defaultMode,
                        "mapName" to cat.defaultMap,
                        "matchType" to cat.defaultMatchType,
                        "bannerKey" to cat.defaultBannerKey,
                        "scheduledDate" to "Tonight / Upcoming",
                        "scheduledTime" to "${18 + idx}:00 UTC",
                        "scheduledTimestamp" to matchTs,
                        "registeredCount" to 0L,
                        "maxCapacity" to cap,
                        "entryType" to "FREE",
                        "rewardCoins" to coins,
                        "rules" to "1. Mobile devices only — emulators prohibited.\n2. Join custom room 10 minutes before start.\n3. No teaming, hacking, or stream sniping.\n4. Screenshot final scoreboard if requested.",
                        "status" to if (idx == 6) TournamentStatus.UPCOMING.name else TournamentStatus.REGISTRATION_OPEN.name,
                        "roomReleased" to false,
                        "createdBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val annId = "ann_welcome_ax24"
            batch.set(
                db.collection("announcements").document(annId),
                mapOf(
                    "title" to "Season 1 Open Arena Live!",
                    "message" to "All ArenaX24 tournaments are 100% FREE to enter. Verify your Free Fire UID in Account before joining and earn Virtual Coins for daily check-ins and verified placements.",
                    "category" to AnnouncementCategory.TOURNAMENT.name,
                    "pinned" to true,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            addAuditLog(
                batch, adminUid, adminEmail,
                "SEED_SCHEDULE", "tournaments", "batch_7",
                "Launched 7 category tournaments and welcome announcement"
            )
            batch.commit().await()
            Result.success(samples.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tournaments")
            Result.failure(e)
        }
    }

    private fun addAuditLog(
        batch: com.google.firebase.firestore.WriteBatch,
        adminUid: String,
        adminEmail: String,
        action: String,
        targetCollection: String,
        targetId: String,
        summary: String
    ) {
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        batch.set(
            db.collection("admin_logs").document(logId),
            mapOf(
                "adminUid" to adminUid,
                "adminEmail" to adminEmail,
                "action" to action.take(80),
                "targetCollection" to targetCollection.take(60),
                "targetId" to targetId.take(128),
                "summary" to summary.take(400),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
    }

    private fun handleFlowError(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
