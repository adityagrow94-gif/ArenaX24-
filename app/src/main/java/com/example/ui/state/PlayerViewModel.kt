package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Announcement
import com.example.data.model.CoinTransaction
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchResult
import com.example.data.model.MatchRoom
import com.example.data.model.Registration
import com.example.data.model.RosterEntry
import com.example.data.model.SupportTicket
import com.example.data.model.TicketCategory
import com.example.data.model.Tournament
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.VirtualWallet
import com.example.data.remote.PlayerRepository
import com.example.data.remote.friendlyFirestoreMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MatchRoomAccessState {
    data object Idle : MatchRoomAccessState
    data object Loading : MatchRoomAccessState
    data object NotRegistered : MatchRoomAccessState
    data class Locked(val message: String) : MatchRoomAccessState
    data class Unlocked(val room: MatchRoom) : MatchRoomAccessState
    data class Error(val message: String) : MatchRoomAccessState
}

class PlayerViewModel(
    private val repository: PlayerRepository,
    val currentUserId: String?
) : ViewModel() {

    val isGuest: Boolean = currentUserId.isNullOrBlank()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _selectedTournamentId = MutableStateFlow<String?>(null)
    private val _roomAccessState = MutableStateFlow<MatchRoomAccessState>(MatchRoomAccessState.Idle)
    val roomAccessState: StateFlow<MatchRoomAccessState> = _roomAccessState.asStateFlow()

    val currentTimeMs: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), System.currentTimeMillis())

    // Private/User-scoped streams are never queried in Guest Demo Mode
    val profileState: StateFlow<UiState<UserProfile?>> =
        if (isGuest) {
            MutableStateFlow<UiState<UserProfile?>>(UiState.Success(null)).asStateFlow()
        } else {
            repository.observeUserProfile(currentUserId!!).toUiState("Failed to load player profile")
        }

    // Public catalog streams (legitimate read-only access under Firestore rules)
    val tournamentsState: StateFlow<UiState<List<Tournament>>> =
        repository.observeTournaments(currentUserId).toUiState("Failed to load tournaments")

    val registrationsState: StateFlow<UiState<List<Registration>>> =
        if (isGuest) {
            MutableStateFlow<UiState<List<Registration>>>(UiState.Success(emptyList())).asStateFlow()
        } else {
            repository.observeMyRegistrations(currentUserId!!).toUiState("Failed to load your matches")
        }

    val resultsState: StateFlow<UiState<List<MatchResult>>> =
        repository.observeResults(currentUserId).toUiState("Failed to load match results")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId).toUiState("Failed to load leaderboard")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements(currentUserId).toUiState("Failed to load announcements")

    val walletState: StateFlow<UiState<VirtualWallet?>> =
        if (isGuest) {
            MutableStateFlow<UiState<VirtualWallet?>>(UiState.Success(null)).asStateFlow()
        } else {
            repository.observeWallet(currentUserId!!).toUiState("Failed to load virtual wallet")
        }

    val transactionsState: StateFlow<UiState<List<CoinTransaction>>> =
        if (isGuest) {
            MutableStateFlow<UiState<List<CoinTransaction>>>(UiState.Success(emptyList())).asStateFlow()
        } else {
            repository.observeMyTransactions(currentUserId!!).toUiState("Failed to load coin history")
        }

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> =
        if (isGuest) {
            MutableStateFlow<UiState<List<SupportTicket>>>(UiState.Success(emptyList())).asStateFlow()
        } else {
            repository.observeMySupportTickets(currentUserId!!).toUiState("Failed to load support tickets")
        }

    val notificationsState: StateFlow<UiState<List<UserNotification>>> =
        if (isGuest) {
            MutableStateFlow<UiState<List<UserNotification>>>(UiState.Success(emptyList())).asStateFlow()
        } else {
            repository.observeNotifications(currentUserId!!).toUiState("Failed to load notifications")
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedRosterState: StateFlow<UiState<List<RosterEntry>>> =
        _selectedTournamentId.flatMapLatest { tid ->
            if (isGuest || tid.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeTournamentRoster(tid, currentUserId!!)
                    .map<List<RosterEntry>, UiState<List<RosterEntry>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = unwrapFirestoreException(error)
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(friendlyFirestoreMessage(firestoreError ?: error, "Failed to load roster")))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        initializeSession()
    }

    private fun initializeSession() {
        if (isGuest) {
            _isAdmin.value = false
            return
        }
        val uid = currentUserId ?: return
        val user = Firebase.auth.currentUser ?: return
        if (user.uid != uid) return
        viewModelScope.launch {
            val initResult = repository.ensurePlayerInitialized(user)
            if (initResult.isFailure) {
                _errorMessage.value = friendlyFirestoreMessage(
                    initResult.exceptionOrNull() ?: IllegalStateException(),
                    "Unable to initialize player profile."
                )
            }
            _isAdmin.value = repository.checkIsAdmin(user)
        }
    }

    fun selectTournament(tournamentId: String?) {
        _selectedTournamentId.value = tournamentId
        _roomAccessState.value = MatchRoomAccessState.Idle
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
        _errorMessage.value = null
    }

    fun updateProfile(
        fullName: String,
        inGameName: String,
        freeFireUid: String,
        referredBy: String?
    ) {
        if (isGuest || currentUserId == null) {
            _errorMessage.value = "Sign in or create an account to edit a player profile."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updatePlayerProfile(
                userId = currentUserId,
                fullName = fullName,
                inGameName = inGameName,
                freeFireUid = freeFireUid,
                referredBy = referredBy
            )
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Player profile updated."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Could not update profile.")
            }
        }
    }

    fun joinTournament(tournament: Tournament, profile: UserProfile) {
        if (isGuest) {
            _errorMessage.value = "Guest Demo accounts cannot join tournaments. Please sign in or create an account."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.joinTournament(tournament, profile)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Registered for ${tournament.title}! Added to My Matches."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Could not join match.")
            }
        }
    }

    fun revealRoomCredentials(
        tournament: Tournament,
        isApprovedRegistered: Boolean
    ) {
        if (isGuest) {
            _roomAccessState.value = MatchRoomAccessState.Locked(
                "Guest Demo Mode: Room ID & Password are restricted to signed-in approved players."
            )
            return
        }
        if (!isApprovedRegistered && !_isAdmin.value) {
            _roomAccessState.value = MatchRoomAccessState.NotRegistered
            return
        }
        viewModelScope.launch {
            _roomAccessState.value = MatchRoomAccessState.Loading
            val result = repository.fetchMatchRoomCredentials(tournament.id)
            result.onSuccess { room ->
                if (room == null) {
                    _roomAccessState.value = MatchRoomAccessState.Locked(
                        "Room ID & Password have not been configured by the tournament host yet."
                    )
                } else {
                    _roomAccessState.value = MatchRoomAccessState.Unlocked(room)
                }
            }.onFailure { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    _roomAccessState.value = MatchRoomAccessState.Locked(
                        "Room credentials are locked until the scheduled release time or host unlock."
                    )
                } else {
                    _roomAccessState.value = MatchRoomAccessState.Error(
                        friendlyFirestoreMessage(error, "Unable to retrieve room details.")
                    )
                }
            }
        }
    }

    fun claimDailyReward(wallet: VirtualWallet) {
        if (isGuest) {
            _errorMessage.value = "Sign in or create an account to claim daily Virtual Coins."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.claimDailyReward(wallet)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "+25 Virtual Coins claimed! Keep your streak alive."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Unable to claim daily reward.")
            }
        }
    }

    fun submitSupportTicket(
        playerName: String,
        category: TicketCategory,
        subject: String,
        message: String
    ) {
        if (isGuest) {
            _errorMessage.value = "Sign in or create an account to submit support tickets."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitSupportTicket(playerName, category, subject, message)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Support ticket submitted. An admin will reply soon."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Unable to submit support ticket.")
            }
        }
    }

    fun closeSupportTicket(ticketId: String) {
        if (isGuest) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.closeSupportTicket(ticketId)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Ticket marked as closed."
            }.onFailure {
                _errorMessage.value = friendlyFirestoreMessage(it, "Unable to close ticket.")
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        if (isGuest || currentUserId == null) return
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, notificationId)
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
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

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "PlayerVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
