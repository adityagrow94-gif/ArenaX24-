package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.Announcement
import com.example.data.model.CoinTransaction
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchResult
import com.example.data.model.MatchRoom
import com.example.data.model.NotificationType
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.RosterEntry
import com.example.data.model.SupportTicket
import com.example.data.model.TicketCategory
import com.example.data.model.TicketStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.VirtualWallet
import com.example.util.PointsCalculator
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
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
import java.util.UUID

class PlayerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing ArenaX24.")
    }

    suspend fun ensurePlayerInitialized(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        if (uid.isBlank()) return Result.failure(IllegalStateException("Invalid user session"))
        val userRef = db.collection("users").document(uid)
        val walletRef = db.collection("virtual_wallets").document(uid)
        return try {
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                val displayName = (user.displayName ?: "Arena Striker").trim().take(80).ifBlank { "Arena Striker" }
                val email = (user.email ?: "$uid@arenax24.app").trim().take(150)
                val defaultIgn = displayName.replace(" ", "_").take(24).ifBlank { "AX_Player" }
                val profileMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "fullName" to displayName,
                    "email" to email,
                    "freeFireUid" to "",
                    "inGameName" to defaultIgn,
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "totalMatches" to 0L,
                    "totalKills" to 0L,
                    "totalPoints" to 0L,
                    "currentRank" to 0L,
                    "referralCode" to PointsCalculator.generateReferralCode(uid, displayName),
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                user.photoUrl?.toString()?.take(500)?.let { profileMap["photoUrl"] = it }
                userRef.set(profileMap).await()
            }
            val walletSnap = walletRef.get().await()
            if (!walletSnap.exists()) {
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "balance" to 0L,
                        "totalEarned" to 0L,
                        "dailyStreak" to 0L,
                        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                        "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        val email = user.email?.lowercase()
        if (user.isEmailVerified && email == "adityagrow94@gmail.com") return true
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun updatePlayerProfile(
        userId: String,
        fullName: String,
        inGameName: String,
        freeFireUid: String,
        referredBy: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session changed; cannot update another user's profile." }
            val cleanName = fullName.trim()
            val cleanIgn = inGameName.trim()
            val cleanFfUid = freeFireUid.trim()
            require(cleanName.length in 1..80) { "Full name must be 1 to 80 characters." }
            require(cleanIgn.length in 1..40) { "In-game name must be 1 to 40 characters." }
            require(cleanFfUid.length <= 32) { "Free Fire UID must be under 32 characters." }

            val updates = mutableMapOf<String, Any>(
                "fullName" to cleanName,
                "inGameName" to cleanIgn,
                "freeFireUid" to cleanFfUid,
                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            referredBy?.trim()?.takeIf { it.isNotEmpty() }?.let {
                require(it.length <= 24) { "Referral code too long." }
                updates["referredBy"] = it
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeTournaments(userId: String?): Flow<List<Tournament>> = flow {
        val path = "tournaments"
        emitAll(
            db.collection(path)
                .orderBy("scheduledTimestamp", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeTournamentRoster(tournamentId: String, userId: String): Flow<List<RosterEntry>> = flow {
        val path = "tournaments/$tournamentId/roster"
        emitAll(
            db.collection("tournaments").document(tournamentId)
                .collection("roster")
                .orderBy("slotNumber", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RosterEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeMyRegistrations(userId: String): Flow<List<Registration>> = flow {
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Registration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.registeredAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun joinTournament(tournament: Tournament, profile: UserProfile): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val regId = "${tournament.id}_$uid"
        val regPath = "registrations/$regId"
        return try {
            check(profile.accountStatus == AccountStatus.ACTIVE.name) {
                "Your account is suspended and cannot join tournaments."
            }
            require(profile.inGameName.trim().isNotBlank()) {
                "Set your Free Fire In-Game Name before joining."
            }
            require(profile.freeFireUid.trim().length in 3..32) {
                "Enter a valid Free Fire UID (at least 3 digits) to join."
            }
            check(tournament.status == TournamentStatus.REGISTRATION_OPEN.name) {
                "Registration is not open for this match."
            }
            check(tournament.registeredCount < tournament.maxCapacity) {
                "This tournament is already full."
            }

            val existingReg = db.collection("registrations").document(regId).get().await()
            if (existingReg.exists()) {
                return Result.failure(IllegalStateException("You are already registered for this tournament."))
            }

            // Re-read tournament doc right before atomic batch so capacity count is current
            val freshTourSnap = db.collection("tournaments").document(tournament.id).get().await()
            val freshCount = freshTourSnap.getLong("registeredCount") ?: tournament.registeredCount
            val maxCap = freshTourSnap.getLong("maxCapacity") ?: tournament.maxCapacity
            val freshStatus = freshTourSnap.getString("status") ?: tournament.status
            check(freshStatus == TournamentStatus.REGISTRATION_OPEN.name) {
                "Registration is currently closed."
            }
            check(freshCount < maxCap) {
                "Tournament capacity reached."
            }

            val nextCount = freshCount + 1L
            val nextStatus = if (nextCount >= maxCap) {
                TournamentStatus.FULL.name
            } else {
                TournamentStatus.REGISTRATION_OPEN.name
            }

            val notifId = "reg_${tournament.id}_${System.currentTimeMillis()}"
            val batch = db.batch()

            batch.set(
                db.collection("registrations").document(regId),
                mapOf(
                    "tournamentId" to tournament.id,
                    "tournamentTitle" to tournament.title.take(120),
                    "userId" to uid,
                    "playerName" to profile.fullName.take(80),
                    "inGameName" to profile.inGameName.trim().take(40),
                    "freeFireUid" to profile.freeFireUid.trim().take(32),
                    "status" to RegistrationStatus.APPROVED.name,
                    "registeredAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("tournaments").document(tournament.id)
                    .collection("roster").document(uid),
                mapOf(
                    "userId" to uid,
                    "tournamentId" to tournament.id,
                    "inGameName" to profile.inGameName.trim().take(40),
                    "freeFireUid" to profile.freeFireUid.trim().take(32),
                    "slotNumber" to nextCount,
                    "joinedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("tournaments").document(tournament.id),
                mapOf(
                    "registeredCount" to nextCount,
                    "status" to nextStatus,
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("users").document(uid)
                    .collection("notifications").document(notifId),
                mapOf(
                    "userId" to uid,
                    "title" to "Registration Confirmed",
                    "body" to "You secured Slot #$nextCount in ${tournament.title} (${tournament.matchCode}).",
                    "type" to NotificationType.REGISTRATION_CONFIRMED.name,
                    "referenceId" to tournament.id,
                    "read" to false,
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, regPath)
            Result.failure(e)
        }
    }

    suspend fun fetchMatchRoomCredentials(tournamentId: String): Result<MatchRoom?> {
        val path = "matches/$tournamentId"
        return try {
            requireUserId()
            val snap = db.collection("matches").document(tournamentId).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                Result.success(
                    snap.toObject(MatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    fun observeResults(userId: String?): Flow<List<MatchResult>> = flow {
        val path = "results"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeLeaderboard(userId: String?): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .orderBy("totalPoints", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeAnnouncements(userId: String?): Flow<List<Announcement>> = flow {
        val path = "announcements"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.pinned }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeWallet(userId: String): Flow<VirtualWallet?> = flow {
        val path = "virtual_wallets/$userId"
        emitAll(
            db.collection("virtual_wallets").document(userId)
                .snapshots()
                .map { it.toObject(VirtualWallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeMyTransactions(userId: String): Flow<List<CoinTransaction>> = flow {
        val path = "transactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun claimDailyReward(wallet: VirtualWallet): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val walletPath = "virtual_wallets/$uid"
        return try {
            check(PointsCalculator.isDailyClaimAvailable(wallet.lastDailyRewardAt)) {
                "Daily reward cooldown active (${PointsCalculator.formatDailyCooldownRemaining(wallet.lastDailyRewardAt)} left)."
            }
            val txId = "daily_${uid}_${System.currentTimeMillis()}"
            val batch = db.batch()
            batch.update(
                db.collection("virtual_wallets").document(uid),
                mapOf(
                    "balance" to (wallet.balance + PointsCalculator.DAILY_REWARD_COINS),
                    "totalEarned" to (wallet.totalEarned + PointsCalculator.DAILY_REWARD_COINS),
                    "dailyStreak" to (wallet.dailyStreak + 1L),
                    "lastDailyRewardAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("transactions").document(txId),
                mapOf(
                    "userId" to uid,
                    "txType" to TransactionType.DAILY_LOGIN.name,
                    "amount" to PointsCalculator.DAILY_REWARD_COINS,
                    "description" to "Daily arena check-in reward (Streak #${wallet.dailyStreak + 1})",
                    "awardedBy" to "SYSTEM_DAILY_REWARD",
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, walletPath)
            Result.failure(e)
        }
    }

    fun observeMySupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "support_tickets"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun submitSupportTicket(
        playerName: String,
        category: TicketCategory,
        subject: String,
        message: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val ticketId = "tkt_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "support_tickets/$ticketId"
        return try {
            val cleanSubject = subject.trim()
            val cleanMessage = message.trim()
            require(cleanSubject.length in 3..120) { "Subject must be 3 to 120 characters." }
            require(cleanMessage.length in 5..2000) { "Message must be 5 to 2000 characters." }

            db.collection("support_tickets").document(ticketId).set(
                mapOf(
                    "userId" to uid,
                    "playerName" to playerName.trim().take(80).ifBlank { "Player" },
                    "category" to category.name,
                    "subject" to cleanSubject,
                    "message" to cleanMessage,
                    "status" to TicketStatus.OPEN.name,
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun closeSupportTicket(ticketId: String): Result<Unit> {
        val path = "support_tickets/$ticketId"
        return try {
            requireUserId()
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "status" to TicketStatus.CLOSED.name,
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId)
                .collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun markNotificationRead(userId: String, notificationId: String): Result<Unit> {
        val path = "users/$userId/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
                .update("read", true)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun handleFlowError(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String?
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
