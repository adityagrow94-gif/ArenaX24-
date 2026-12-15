package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.TournamentCategory
import com.example.data.remote.AdminRepository
import com.example.data.remote.PlayerRepository
import com.example.data.remote.signOutSafely
import com.example.ui.components.ArenaBottomBar
import com.example.ui.components.ArenaX24Crest
import com.example.ui.components.PlayerBottomTab
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminRestrictedScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoryTournamentsScreen
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.HomePlayScreen
import com.example.ui.screens.MatchDetailsScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.TutorialAndAboutScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.state.AdminViewModel
import com.example.ui.state.PlayerViewModel
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaCard
import com.example.ui.theme.ArenaRed
import com.example.ui.theme.ArenaRedContainer
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaWhite
import com.example.ui.theme.ArenaX24Theme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object ArenaRoutes {
    const val PLAY = "play"
    const val EARN = "earn"
    const val RANKING = "ranking"
    const val WALLET = "wallet"
    const val ACCOUNT = "account"
    const val CATEGORY = "category/{category}"
    const val MATCH_DETAILS = "match/{tournamentId}"
    const val NOTIFICATIONS = "notifications"
    const val ANNOUNCEMENTS = "announcements"
    const val SUPPORT = "support"
    const val MY_MATCHES = "my_matches"
    const val TUTORIAL = "tutorial"
    const val ABOUT = "about"
    const val ADMIN = "admin"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArenaX24Theme {
                ArenaX24Root()
            }
        }
    }
}

@Composable
fun ArenaX24Root() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }
    var skipAutoSignIn by remember { mutableStateOf(false) }
    var authTransitionLocked by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isGuestMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null && !authTransitionLocked -> {
            key(user.uid) {
                ArenaMainShell(
                    currentUserId = user.uid,
                    isGuest = false,
                    onExitGuestToAuth = {}
                )
            }
        }
        user == null && isGuestMode -> {
            key("guest_demo") {
                ArenaMainShell(
                    currentUserId = null,
                    isGuest = true,
                    onExitGuestToAuth = {
                        skipAutoSignIn = true
                        isGuestMode = false
                    }
                )
            }
        }
        else -> {
            AuthScreen(
                skipAutoSignIn = skipAutoSignIn,
                onBeforeSignUpMutation = { authTransitionLocked = true },
                onAuthSuccess = {
                    authTransitionLocked = false
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onContinueAsGuest = {
                    authTransitionLocked = false
                    isGuestMode = true
                }
            )
        }
    }
}

@Composable
fun ArenaMainShell(
    currentUserId: String?,
    isGuest: Boolean,
    onExitGuestToAuth: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vmKey = currentUserId ?: "guest_demo"
    val playerViewModel: PlayerViewModel = viewModel(
        key = vmKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PlayerViewModel(PlayerRepository(db), currentUserId)
            }
        }
    )

    val isAdmin by playerViewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by playerViewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMsg by playerViewModel.feedbackMessage.collectAsStateWithLifecycle()
    val errorMsg by playerViewModel.errorMessage.collectAsStateWithLifecycle()
    val nowMs by playerViewModel.currentTimeMs.collectAsStateWithLifecycle()

    val profileState by playerViewModel.profileState.collectAsStateWithLifecycle()
    val tournamentsState by playerViewModel.tournamentsState.collectAsStateWithLifecycle()
    val registrationsState by playerViewModel.registrationsState.collectAsStateWithLifecycle()
    val resultsState by playerViewModel.resultsState.collectAsStateWithLifecycle()
    val leaderboardState by playerViewModel.leaderboardState.collectAsStateWithLifecycle()
    val announcementsState by playerViewModel.announcementsState.collectAsStateWithLifecycle()
    val walletState by playerViewModel.walletState.collectAsStateWithLifecycle()
    val transactionsState by playerViewModel.transactionsState.collectAsStateWithLifecycle()
    val ticketsState by playerViewModel.ticketsState.collectAsStateWithLifecycle()
    val notificationsState by playerViewModel.notificationsState.collectAsStateWithLifecycle()
    val rosterState by playerViewModel.selectedRosterState.collectAsStateWithLifecycle()
    val roomAccessState by playerViewModel.roomAccessState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ArenaRoutes.PLAY
    val bottomRoutes = remember { PlayerBottomTab.entries.map { it.route }.toSet() }
    val showBottomNav = currentRoute in bottomRoutes

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMsg, errorMsg) {
        val msg = errorMsg ?: feedbackMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            playerViewModel.clearFeedback()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBlack)
    ) {
        val isWideScreen = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen && showBottomNav) {
                NavigationRail(
                    containerColor = ArenaSurface,
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        Box(Modifier.padding(vertical = 12.dp)) {
                            ArenaX24Crest(size = 36.dp)
                        }
                    }
                ) {
                    PlayerBottomTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(ArenaRoutes.PLAY) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ArenaRed,
                                selectedTextColor = ArenaRed,
                                indicatorColor = ArenaRedContainer,
                                unselectedIconColor = ArenaTextMuted,
                                unselectedTextColor = ArenaTextMuted
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = ArenaBlack,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ArenaCard,
                            contentColor = ArenaWhite,
                            actionColor = ArenaRed
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen && showBottomNav) {
                        ArenaBottomBar(
                            currentRoute = currentRoute,
                            onSelectTab = { tab ->
                                navController.navigate(tab.route) {
                                    popUpTo(ArenaRoutes.PLAY) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (showBottomNav) Modifier.statusBarsPadding() else Modifier),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ArenaRoutes.PLAY,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        composable(ArenaRoutes.PLAY) {
                            HomePlayScreen(
                                profileState = profileState,
                                walletState = walletState,
                                tournamentsState = tournamentsState,
                                registrationsState = registrationsState,
                                announcementsState = announcementsState,
                                notificationsState = notificationsState,
                                isAdmin = !isGuest && isAdmin,
                                isGuest = isGuest,
                                nowMs = nowMs,
                                onOpenWallet = { navController.navigate(ArenaRoutes.WALLET) },
                                onOpenNotifications = { navController.navigate(ArenaRoutes.NOTIFICATIONS) },
                                onOpenSupport = { navController.navigate(ArenaRoutes.SUPPORT) },
                                onOpenCategory = { cat -> navController.navigate("category/${cat.name}") },
                                onOpenMatchDetails = { id -> navController.navigate("match/$id") },
                                onOpenAnnouncements = { navController.navigate(ArenaRoutes.ANNOUNCEMENTS) },
                                onOpenAdminPortal = {
                                    if (!isGuest && isAdmin) navController.navigate(ArenaRoutes.ADMIN)
                                },
                                onSeedScheduleIfAdmin = {
                                    if (!isGuest && isAdmin) navController.navigate(ArenaRoutes.ADMIN)
                                },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.EARN) {
                            EarnScreen(
                                profileState = profileState,
                                walletState = walletState,
                                isGuest = isGuest,
                                isBusy = isBusy,
                                nowMs = nowMs,
                                onClaimDailyReward = { wallet -> playerViewModel.claimDailyReward(wallet) },
                                onApplyReferralCode = { prof, code ->
                                    playerViewModel.updateProfile(
                                        prof.fullName,
                                        prof.inGameName,
                                        prof.freeFireUid,
                                        code
                                    )
                                },
                                onCopiedToast = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.RANKING) {
                            RankingScreen(
                                leaderboardState = leaderboardState,
                                resultsState = resultsState,
                                currentUserId = currentUserId,
                                isGuest = isGuest
                            )
                        }

                        composable(ArenaRoutes.WALLET) {
                            WalletScreen(
                                walletState = walletState,
                                transactionsState = transactionsState,
                                isGuest = isGuest,
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.ACCOUNT) {
                            AccountScreen(
                                profileState = profileState,
                                registrationsState = registrationsState,
                                tournamentsState = tournamentsState,
                                isAdmin = !isGuest && isAdmin,
                                isGuest = isGuest,
                                onUpdateProfile = { name, ign, uid, ref ->
                                    playerViewModel.updateProfile(name, ign, uid, ref)
                                },
                                onNavigateWallet = { navController.navigate(ArenaRoutes.WALLET) },
                                onNavigateMyMatches = { navController.navigate(ArenaRoutes.MY_MATCHES) },
                                onNavigateEarn = { navController.navigate(ArenaRoutes.EARN) },
                                onNavigateAnnouncements = { navController.navigate(ArenaRoutes.ANNOUNCEMENTS) },
                                onNavigateSupport = { navController.navigate(ArenaRoutes.SUPPORT) },
                                onNavigateTutorial = { navController.navigate(ArenaRoutes.TUTORIAL) },
                                onNavigateAbout = { navController.navigate(ArenaRoutes.ABOUT) },
                                onNavigateAdmin = {
                                    if (!isGuest && isAdmin) navController.navigate(ArenaRoutes.ADMIN)
                                },
                                onLogout = {
                                    signOutSafely(credentialManager, scope)
                                },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(
                            route = ArenaRoutes.CATEGORY,
                            arguments = listOf(navArgument("category") { type = NavType.StringType })
                        ) { entry ->
                            val rawCat = entry.arguments?.getString("category")
                            CategoryTournamentsScreen(
                                initialCategory = TournamentCategory.fromRaw(rawCat),
                                tournamentsState = tournamentsState,
                                registrationsState = registrationsState,
                                isGuest = isGuest,
                                nowMs = nowMs,
                                onBack = { navController.popBackStack() },
                                onOpenMatchDetails = { id -> navController.navigate("match/$id") }
                            )
                        }

                        composable(
                            route = ArenaRoutes.MATCH_DETAILS,
                            arguments = listOf(navArgument("tournamentId") { type = NavType.StringType })
                        ) { entry ->
                            val tournamentId = entry.arguments?.getString("tournamentId").orEmpty()
                            MatchDetailsScreen(
                                tournamentId = tournamentId,
                                tournamentsState = tournamentsState,
                                registrationsState = registrationsState,
                                rosterState = rosterState,
                                profileState = profileState,
                                roomAccessState = roomAccessState,
                                isAdmin = !isGuest && isAdmin,
                                isGuest = isGuest,
                                isBusy = isBusy,
                                nowMs = nowMs,
                                onSelectTournament = { playerViewModel.selectTournament(it) },
                                onBack = { navController.popBackStack() },
                                onJoinMatch = { tour, prof -> playerViewModel.joinTournament(tour, prof) },
                                onSaveFreeFireProfile = { name, ign, ffUid ->
                                    playerViewModel.updateProfile(name, ign, ffUid, null)
                                },
                                onRevealRoom = { tour, approved ->
                                    playerViewModel.revealRoomCredentials(tour, approved)
                                },
                                onShowCopiedMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                announcementsState = announcementsState,
                                isGuest = isGuest,
                                onBack = { navController.popBackStack() },
                                onMarkRead = { nid -> playerViewModel.markNotificationRead(nid) },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.ANNOUNCEMENTS) {
                            AnnouncementsScreen(
                                announcementsState = announcementsState,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ArenaRoutes.SUPPORT) {
                            SupportScreen(
                                profileState = profileState,
                                ticketsState = ticketsState,
                                isGuest = isGuest,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onSubmitTicket = { playerName, cat, subj, msg ->
                                    playerViewModel.submitSupportTicket(playerName, cat, subj, msg)
                                },
                                onCloseTicket = { tid -> playerViewModel.closeSupportTicket(tid) },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.MY_MATCHES) {
                            MyMatchesScreen(
                                tournamentsState = tournamentsState,
                                registrationsState = registrationsState,
                                isGuest = isGuest,
                                nowMs = nowMs,
                                onBack = { navController.popBackStack() },
                                onOpenMatchDetails = { id -> navController.navigate("match/$id") },
                                onRequireAuth = onExitGuestToAuth
                            )
                        }

                        composable(ArenaRoutes.TUTORIAL) {
                            TutorialAndAboutScreen(
                                isTutorial = true,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ArenaRoutes.ABOUT) {
                            TutorialAndAboutScreen(
                                isTutorial = false,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ArenaRoutes.ADMIN) {
                            val uid = currentUserId
                            if (!isGuest && isAdmin && uid != null) {
                                val adminViewModel: AdminViewModel = viewModel(
                                    key = "admin_$uid",
                                    factory = viewModelFactory {
                                        initializer {
                                            val app = checkNotNull(this[APPLICATION_KEY])
                                            val dbId = app.getString(R.string.firestore_database_id)
                                            AdminViewModel(
                                                AdminRepository(FirebaseFirestore.getInstance(dbId)),
                                                uid
                                            )
                                        }
                                    }
                                )
                                val playersState by adminViewModel.playersState.collectAsStateWithLifecycle()
                                val adminRegsState by adminViewModel.registrationsState.collectAsStateWithLifecycle()
                                val adminTicketsState by adminViewModel.ticketsState.collectAsStateWithLifecycle()
                                val adminTxState by adminViewModel.transactionsState.collectAsStateWithLifecycle()
                                val auditLogsState by adminViewModel.auditLogsState.collectAsStateWithLifecycle()
                                val loadedRoom by adminViewModel.loadedRoom.collectAsStateWithLifecycle()
                                val adminBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
                                val adminFeedback by adminViewModel.feedbackMessage.collectAsStateWithLifecycle()
                                val adminError by adminViewModel.errorMessage.collectAsStateWithLifecycle()

                                LaunchedEffect(adminFeedback, adminError) {
                                    val msg = adminError ?: adminFeedback
                                    if (msg != null) {
                                        snackbarHostState.showSnackbar(msg)
                                        adminViewModel.clearFeedback()
                                    }
                                }

                                AdminDashboardScreen(
                                    isAdmin = true,
                                    tournamentsState = tournamentsState,
                                    announcementsState = announcementsState,
                                    adminViewModel = adminViewModel,
                                    playersState = playersState,
                                    registrationsState = adminRegsState,
                                    ticketsState = adminTicketsState,
                                    transactionsState = adminTxState,
                                    auditLogsState = auditLogsState,
                                    loadedRoom = loadedRoom,
                                    isBusy = adminBusy,
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                // Non-admin and Guest Demo view without instantiating AdminViewModel
                                AdminRestrictedScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}
