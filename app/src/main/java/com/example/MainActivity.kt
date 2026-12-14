package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiHelperRepository
import com.example.data.DhaariRepository
import com.example.data.LocalCacheStore
import com.example.data.LocalizationProvider
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.ui.DhaariViewModel
import com.example.ui.components.DhaariTopBrandHeader
import com.example.ui.components.OfflineBanner
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.DhaariTheme
import com.example.util.NetworkMonitor
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            DhaariRootApp()
        }
    }
}

@Composable
fun DhaariRootApp(auth: FirebaseAuth? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseAvailable = remember(context) {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }
    val resolvedAuth = remember(auth, firebaseAvailable) {
        auth ?: if (firebaseAvailable) Firebase.auth else null
    }
    val currentUser by (resolvedAuth?.authStateFlow() ?: flowOf(null))
        .collectAsStateWithLifecycle(initialValue = resolvedAuth?.currentUser)
    val uidKey = currentUser?.uid ?: "guest"

    LaunchedEffect(resolvedAuth) {
        if (resolvedAuth != null && resolvedAuth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = CredentialManager.create(context),
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    key(uidKey) {
        val viewModel: DhaariViewModel = viewModel(
            key = uidKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = if (firebaseAvailable) FirebaseFirestore.getInstance(databaseId) else null
                    val localCache = LocalCacheStore(app)
                    val repo = DhaariRepository(db, resolvedAuth, localCache)
                    DhaariViewModel(
                        currentUserId = currentUser?.uid,
                        repository = repo,
                        localCache = localCache,
                        aiRepo = AiHelperRepository()
                    )
                }
            }
        )
        DhaariAppShell(
            viewModel = viewModel,
            currentUser = currentUser
        )
    }
}

@Composable
private fun DhaariAppShell(
    viewModel: DhaariViewModel,
    currentUser: FirebaseUser?
) {
    val context = LocalContext.current
    val studentState by viewModel.studentState.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val institutions by viewModel.institutions.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val adminReviews by viewModel.adminReviews.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val discoverFilter by viewModel.discoverFilter.collectAsStateWithLifecycle()
    val userLatLng by viewModel.userLatLng.collectAsStateWithLifecycle()

    val onlineFlow by NetworkMonitor.observeOnline(context).collectAsStateWithLifecycle(
        initialValue = NetworkMonitor.isCurrentlyOnline(context)
    )
    var manualOfflineCheck by remember { mutableStateOf(onlineFlow) }
    LaunchedEffect(onlineFlow) { manualOfflineCheck = onlineFlow }

    val darkTheme = when (studentState.themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }
    val strings = remember(studentState.language) {
        LocalizationProvider.forLanguage(studentState.language)
    }

    var showSplash by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    DhaariTheme(darkTheme = darkTheme) {
        if (showSplash) {
            SplashScreen(
                strings = strings,
                onFinished = { showSplash = false }
            )
            return@DhaariTheme
        }

        if (!studentState.onboardingCompleted && currentUser == null) {
            OnboardingScreen(
                strings = strings,
                initialName = studentState.name,
                initialBoard = studentState.board,
                initialGoal = studentState.goal,
                initialLang = studentState.language,
                onToggleLanguage = { viewModel.setLanguage(it) },
                onCompleteGuest = { name, board, goal ->
                    viewModel.saveOnboarding(name, board, goal)
                },
                onGoogleAuthSuccess = { name, board, goal ->
                    viewModel.saveOnboarding(name, board, goal)
                },
                onAuthError = { err -> viewModel.showMessage(err) }
            )
            return@DhaariTheme
        }

        val navItems = listOf(
            Triple(0, strings.tabExplore, Icons.Default.Explore),
            Triple(1, strings.tabDiscover, Icons.Default.School),
            Triple(2, strings.tabPlanner, Icons.Default.CalendarMonth),
            Triple(3, strings.tabExams, Icons.Default.Quiz),
            Triple(4, strings.tabMore, Icons.Default.MoreHoriz)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            navItems.forEach { (idx, label, icon) ->
                                NavigationBarItem(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_$idx")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            navItems.forEach { (idx, label, icon) ->
                                NavigationRailItem(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_rail_$idx")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        DhaariTopBrandHeader(
                            strings = strings,
                            studentName = studentState.name,
                            isSignedIn = currentUser != null
                        )
                        OfflineBanner(
                            visible = !manualOfflineCheck,
                            strings = strings,
                            onRetry = {
                                manualOfflineCheck = NetworkMonitor.isCurrentlyOnline(context)
                                viewModel.showMessage(
                                    if (manualOfflineCheck) "Back online!" else "Still offline — using cached data."
                                )
                            }
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            when (selectedTab) {
                                0 -> ExploreScreen(
                                    strings = strings,
                                    studentState = studentState,
                                    onToggleBookmark = { viewModel.toggleBookmarkPath(it) },
                                    onToggleSkill = { viewModel.toggleSkill(it) },
                                    onFindColleges = { level, stream ->
                                        viewModel.applyExplorePresetToDiscover(level, stream)
                                        selectedTab = 1
                                    }
                                )
                                1 -> DiscoverScreen(
                                    strings = strings,
                                    institutions = institutions,
                                    filterState = discoverFilter,
                                    shortlistedIds = studentState.shortlistedCollegeIds,
                                    userLatLng = userLatLng,
                                    isSignedIn = currentUser != null,
                                    reviews = reviews,
                                    aiState = aiState,
                                    onUpdateFilter = { viewModel.updateDiscoverFilter(it) },
                                    onSetUserLocation = { viewModel.setUserLocation(it) },
                                    onToggleShortlist = { viewModel.toggleShortlist(it) },
                                    onOpenInstitutionReviews = { viewModel.loadReviewsForInstitution(it) },
                                    onSubmitReview = { instId, rating, course, year, text, pros, cons ->
                                        viewModel.submitReview(instId, rating, course, year, text, pros, cons)
                                    },
                                    onReportReview = { revId, instId, reason ->
                                        viewModel.reportReview(revId, instId, reason)
                                    },
                                    onAddGoalFromInstitution = { title ->
                                        viewModel.addOrUpdateGoal(null, title, "APPLICATION", "2026-12-31", false)
                                    },
                                    onAddExamFromInstitution = { exam ->
                                        viewModel.addExamFromInstitution(exam)
                                    },
                                    onAskAi = { q, list -> viewModel.askDhaariAi(q, list) },
                                    onResetAi = { viewModel.resetAiState() },
                                    onShowMessage = { viewModel.showMessage(it) }
                                )
                                2 -> PlannerScreen(
                                    strings = strings,
                                    goals = goals,
                                    streakDays = studentState.streakDays,
                                    onSaveGoal = { id, title, cat, due, rem ->
                                        viewModel.addOrUpdateGoal(id, title, cat, due, rem)
                                    },
                                    onToggleGoal = { viewModel.toggleGoalCompleted(it) },
                                    onDeleteGoal = { viewModel.deleteGoal(it) }
                                )
                                3 -> ExamsScreen(
                                    strings = strings,
                                    preparingExamIds = studentState.preparingExamIds,
                                    onTogglePreparing = { viewModel.toggleExamPreparing(it) }
                                )
                                4 -> MoreScreen(
                                    strings = strings,
                                    studentState = studentState,
                                    goals = goals,
                                    institutions = institutions,
                                    isSignedIn = currentUser != null,
                                    userEmail = currentUser?.email,
                                    isAdmin = isAdmin,
                                    adminReviews = adminReviews,
                                    adminReports = adminReports,
                                    onToggleDocChecked = { viewModel.toggleDocumentChecked(it) },
                                    onSetLanguage = { viewModel.setLanguage(it) },
                                    onSetThemeMode = { viewModel.setThemeMode(it) },
                                    onExportJson = { viewModel.exportProgressJson() },
                                    onImportJson = { viewModel.importProgressJson(it) },
                                    onResetData = { viewModel.resetAllData() },
                                    onSeedInstitutions = { viewModel.seedInstitutionsToFirestore() },
                                    onUpdateInstitutionFees = { id, min, max, src ->
                                        viewModel.updateInstitutionFeesAsAdmin(id, min, max, src)
                                    },
                                    onModerateReview = { revId, st ->
                                        viewModel.moderateReviewAsAdmin(revId, st)
                                    },
                                    onShowMessage = { viewModel.showMessage(it) },
                                    onJumpToExplore = { selectedTab = 0 }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
