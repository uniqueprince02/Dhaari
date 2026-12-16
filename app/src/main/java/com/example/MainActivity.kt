package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkOutline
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiHelperRepository
import com.example.data.DhaariRepository
import com.example.data.LocalCacheStore
import com.example.data.LocalizationProvider
import com.example.firebase.configureAppCheck
import com.example.ui.DhaariViewModel
import com.example.ui.components.DhaariTopBrandHeader
import com.example.ui.components.OfflineBanner
import com.example.ui.screens.CareersScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.DhaariTheme
import com.example.util.LocationHelper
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
    val firebaseAvailable = remember(context) {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }
    val resolvedAuth = remember(auth, firebaseAvailable) {
        auth ?: if (firebaseAvailable) Firebase.auth else null
    }
    val currentUser by (resolvedAuth?.authStateFlow() ?: flowOf(null))
        .collectAsStateWithLifecycle(initialValue = resolvedAuth?.currentUser)
    val uidKey = currentUser?.uid ?: "guest"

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
    val effectiveLatLng by viewModel.effectiveLatLng.collectAsStateWithLifecycle()
    val effectiveLocationLabel by viewModel.effectiveLocationLabel.collectAsStateWithLifecycle()
    val liveJobAlerts by viewModel.liveJobAlerts.collectAsStateWithLifecycle()
    val alertsLoading by viewModel.alertsLoading.collectAsStateWithLifecycle()
    val alertsLastSynced by viewModel.alertsLastSynced.collectAsStateWithLifecycle()
    val alertsError by viewModel.alertsError.collectAsStateWithLifecycle()

    LaunchedEffect(studentState.onboardingCompleted) {
        if (studentState.onboardingCompleted && LocationHelper.hasLocationPermission(context)) {
            LocationHelper.getLastKnownLatLng(context)?.let { gpsLatLng ->
                viewModel.setUserLocation(gpsLatLng, "Live GPS", sortByDistance = false)
            }
        }
    }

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
    var careersSubTab by remember { mutableIntStateOf(0) }
    var activePassionId by remember { mutableStateOf("police_ips") }
    var moreSubTab by remember { mutableIntStateOf(0) }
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

        if (!studentState.onboardingCompleted) {
            OnboardingScreen(
                strings = strings,
                initialState = studentState,
                institutions = institutions,
                onToggleLanguage = { viewModel.setLanguage(it) },
                onCompleteOnboarding = { profile ->
                    viewModel.saveFullProfile(profile)
                }
            )
            return@DhaariTheme
        }

        BackHandler(enabled = selectedTab != 0) {
            selectedTab = 0
        }

        val navItems = listOf(
            Triple(0, strings.tabHome, Icons.Default.Home),
            Triple(1, strings.tabExplore, Icons.Default.Explore),
            Triple(2, strings.tabCareers, Icons.Default.WorkOutline),
            Triple(3, strings.tabDiscover, Icons.Default.School),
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
                                0 -> HomeScreen(
                                    strings = strings,
                                    studentState = studentState,
                                    goals = goals,
                                    institutions = institutions,
                                    userLatLng = effectiveLatLng,
                                    locationLabel = effectiveLocationLabel,
                                    onToggleSkill = { viewModel.toggleSkill(it) },
                                    onToggleExam = { viewModel.toggleExamPreparing(it) },
                                    onToggleGoal = { viewModel.toggleGoalCompleted(it) },
                                    onSaveGoal = { id, title, cat, due, rem ->
                                        viewModel.addOrUpdateGoal(id, title, cat, due, rem)
                                    },
                                    onOpenPassionPath = { passionId ->
                                        activePassionId = passionId
                                        careersSubTab = 0
                                        selectedTab = 2
                                    },
                                    onOpenDiscoverNearby = {
                                        viewModel.openNearbyDiscover(null)
                                        selectedTab = 3
                                    },
                                    onNavigateToTarget = { target ->
                                        when (target) {
                                            "EXPLORE" -> selectedTab = 1
                                            "PASSIONS" -> {
                                                careersSubTab = 0
                                                selectedTab = 2
                                            }
                                            "CAREERS" -> {
                                                careersSubTab = 1
                                                selectedTab = 2
                                            }
                                            "DISCOVER" -> selectedTab = 3
                                            "PLANNER" -> {
                                                moreSubTab = 0
                                                selectedTab = 4
                                            }
                                            "EXAMS" -> {
                                                moreSubTab = 1
                                                selectedTab = 4
                                            }
                                            "MORE" -> {
                                                moreSubTab = 2
                                                selectedTab = 4
                                            }
                                        }
                                    }
                                )
                                1 -> ExploreScreen(
                                    strings = strings,
                                    studentState = studentState,
                                    onToggleBookmark = { viewModel.toggleBookmarkPath(it) },
                                    onToggleSkill = { viewModel.toggleSkill(it) },
                                    onFindColleges = { level, stream ->
                                        viewModel.applyExplorePresetToDiscover(level, stream)
                                        selectedTab = 3
                                    }
                                )
                                2 -> CareersScreen(
                                    strings = strings,
                                    studentState = studentState,
                                    selectedSubTab = careersSubTab,
                                    onSelectSubTab = { careersSubTab = it },
                                    activePassionId = activePassionId,
                                    onSelectPassionId = { activePassionId = it },
                                    onTogglePassion = { viewModel.togglePassionChoice(it) },
                                    onSyncPassionRoadmap = { viewModel.syncPassionRoadmap(it) },
                                    onToggleSkill = { viewModel.toggleSkill(it) },
                                    onToggleExam = { viewModel.toggleExamPreparing(it) },
                                    onSetTargetJob = { viewModel.setTargetJob(it) },
                                    onSyncTargetJobRoadmap = { viewModel.syncTargetJobRoadmap(it) },
                                    liveJobAlerts = liveJobAlerts,
                                    alertsLoading = alertsLoading,
                                    alertsLastSynced = alertsLastSynced,
                                    alertsError = alertsError,
                                    onRefreshAlerts = { viewModel.refreshLiveJobAlerts(it) },
                                    onSaveAlertToPlanner = { viewModel.addGoalFromJobAlert(it) }
                                )
                                3 -> DiscoverScreen(
                                    strings = strings,
                                    institutions = institutions,
                                    filterState = discoverFilter,
                                    shortlistedIds = studentState.shortlistedCollegeIds,
                                    userLatLng = effectiveLatLng,
                                    locationLabel = effectiveLocationLabel,
                                    studentCity = studentState.city,
                                    isSignedIn = currentUser != null,
                                    reviews = reviews,
                                    aiState = aiState,
                                    onUpdateFilter = { viewModel.updateDiscoverFilter(it) },
                                    onSetUserLocation = { latLng, label, sortByDist ->
                                        viewModel.setUserLocation(latLng, label, sortByDist)
                                    },
                                    onSelectCityAnchor = { city ->
                                        viewModel.setCityLocationAnchor(city, sortByDistance = true)
                                    },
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
                                4 -> MoreScreen(
                                    strings = strings,
                                    selectedSubTab = moreSubTab,
                                    onSelectSubTab = { moreSubTab = it },
                                    studentState = studentState,
                                    goals = goals,
                                    institutions = institutions,
                                    isSignedIn = currentUser != null,
                                    userEmail = currentUser?.email,
                                    isAdmin = isAdmin,
                                    adminReviews = adminReviews,
                                    adminReports = adminReports,
                                    onSaveGoal = { id, title, cat, due, rem ->
                                        viewModel.addOrUpdateGoal(id, title, cat, due, rem)
                                    },
                                    onToggleGoal = { viewModel.toggleGoalCompleted(it) },
                                    onDeleteGoal = { viewModel.deleteGoal(it) },
                                    onToggleExamPreparing = { viewModel.toggleExamPreparing(it) },
                                    onToggleDocChecked = { viewModel.toggleDocumentChecked(it) },
                                    onSaveProfile = { viewModel.saveFullProfile(it) },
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
                                    onJumpToExplore = { selectedTab = 1 }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
