package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccountStatus
import com.example.data.model.AdminLog
import com.example.data.model.AnnouncementCategory
import com.example.data.model.CoinTransaction
import com.example.data.model.MatchRoom
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.SupportTicket
import com.example.data.model.TicketStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.TournamentStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.remote.AdminRepository
import com.example.data.remote.friendlyFirestoreMessage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepository: AdminRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _loadedRoom = MutableStateFlow<MatchRoom?>(null)
    val loadedRoom: StateFlow<MatchRoom?> = _loadedRoom.asStateFlow()

    val playersState: StateFlow<UiState<List<UserProfile>>> =
        adminRepository.observeAllPlayers(currentUserId).toUiState("Failed to load players")

    val registrationsState: StateFlow<UiState<List<Registration>>> =
        adminRepository.observeAllRegistrations(currentUserId).toUiState("Failed to load registrations")

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> =
        adminRepository.observeAllTickets(currentUserId).toUiState("Failed to load tickets")

    val transactionsState: StateFlow<UiState<List<CoinTransaction>>> =
        adminRepository.observeAllTransactions(currentUserId).toUiState("Failed to load coin logs")

    val auditLogsState: StateFlow<UiState<List<AdminLog>>> =
        adminRepository.observeAdminLogs(currentUserId).toUiState("Failed to load audit logs")

    fun clearFeedback() {
        _feedbackMessage.value = null
        _errorMessage.value = null
    }

    fun seedStarterTournaments() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.seedArenaTournaments()
            _isBusy.value = false
            result.onSuccess { count ->
                _feedbackMessage.value = if (count > 0) {
                    "Launched $count tournaments across all 7 categories!"
                } else {
                    "Tournaments already exist in ArenaX24."
                }
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to launch starter schedule.")
            }
        }
    }

    fun createTournament(
        title: String,
        matchCode: String,
        category: TournamentCategory,
        gameMode: String,
        mapName: String,
        matchType: String,
        bannerKey: String,
        scheduledDate: String,
        scheduledTime: String,
        hoursFromNow: Int,
        maxCapacity: Long,
        rewardCoins: Long,
        rules: String,
        status: TournamentStatus
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val ts = Timestamp(java.util.Date(System.currentTimeMillis() + hoursFromNow.coerceAtLeast(1) * 3_600_000L))
            val result = adminRepository.createTournament(
                title = title,
                matchCode = matchCode,
                category = category,
                gameMode = gameMode,
                mapName = mapName,
                matchType = matchType,
                bannerKey = bannerKey,
                scheduledDate = scheduledDate,
                scheduledTime = scheduledTime,
                scheduledTimestamp = ts,
                maxCapacity = maxCapacity,
                rewardCoins = rewardCoins,
                rules = rules,
                status = status
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Tournament '$title' created!"
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Could not create tournament.")
            }
        }
    }

    fun updateTournament(
        tournamentId: String,
        title: String,
        mapName: String,
        scheduledDate: String,
        scheduledTime: String,
        maxCapacity: Long,
        rewardCoins: Long,
        rules: String,
        status: TournamentStatus
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.updateTournament(
                tournamentId, title, mapName, scheduledDate, scheduledTime,
                maxCapacity, rewardCoins, rules, status
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Tournament updated (${status.label})."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Could not update tournament.")
            }
        }
    }

    fun deleteTournament(tournament: Tournament) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.deleteTournament(tournament)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Tournament '${tournament.title}' deleted."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Could not delete tournament.")
            }
        }
    }

    fun loadRoomForAdmin(tournamentId: String) {
        viewModelScope.launch {
            _loadedRoom.value = null
            adminRepository.getMatchRoomForAdmin(tournamentId)
                .onSuccess { _loadedRoom.value = it }
                .onFailure { _errorMessage.value = friendlyFirestoreMessage(it, "Failed to load room") }
        }
    }

    fun saveRoomCredentials(
        tournament: Tournament,
        roomId: String,
        roomPassword: String,
        releaseMinutesFromNow: Int,
        releaseImmediately: Boolean,
        notes: String?
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.upsertMatchRoom(
                tournament, roomId, roomPassword, releaseMinutesFromNow, releaseImmediately, notes
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = if (releaseImmediately) {
                    "Room released & registered players notified!"
                } else {
                    "Room credentials saved (release in ${releaseMinutesFromNow}m)."
                }
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to save room credentials.")
            }
        }
    }

    fun togglePlayerStatus(player: UserProfile) {
        val next = if (player.accountStatus == AccountStatus.SUSPENDED.name) {
            AccountStatus.ACTIVE
        } else {
            AccountStatus.SUSPENDED
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.setPlayerAccountStatus(player, next)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "${player.inGameName} is now ${next.label}."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to update player status.")
            }
        }
    }

    fun updateRegistrationStatus(registration: Registration, status: RegistrationStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.updateRegistrationStatus(registration, status)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Registration marked ${status.label}."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to update registration.")
            }
        }
    }

    fun publishVerifiedResult(
        tournament: Tournament,
        player: UserProfile,
        placement: Int,
        kills: Int,
        customCoins: Long?
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.publishVerifiedResult(tournament, player, placement, kills, customCoins)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Verified result published & leaderboard updated!"
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to publish result.")
            }
        }
    }

    fun awardAchievementCoins(
        player: UserProfile,
        amount: Long,
        txType: TransactionType,
        reason: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.awardAchievementCoins(player, amount, txType, reason)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Awarded +$amount virtual coins to ${player.inGameName}."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to award coins.")
            }
        }
    }

    fun createAnnouncement(
        title: String,
        message: String,
        category: AnnouncementCategory,
        pinned: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.createAnnouncement(title, message, category, pinned)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Announcement published!"
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to publish announcement.")
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.deleteAnnouncement(announcementId)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Announcement removed."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to delete announcement.")
            }
        }
    }

    fun replyToTicket(ticket: SupportTicket, reply: String, status: TicketStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = adminRepository.replyToTicket(ticket, reply, status)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Reply sent & ticket marked ${status.label}."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Failed to reply to ticket.")
            }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, fallbackError, root)
                emit(UiState.Error(friendlyFirestoreMessage(root, fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private companion object {
        const val TAG = "AdminVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
