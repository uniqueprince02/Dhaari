package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiHelperRepository
import com.example.data.AiStreamState
import com.example.data.CareerJobProfile
import com.example.data.CareersData
import com.example.data.DhaariRepository
import com.example.data.PassionBlueprint
import com.example.data.Institution
import com.example.data.InstitutionData
import com.example.data.InstitutionFirestoreDoc
import com.example.data.InstitutionLevel
import com.example.data.InstitutionType
import com.example.data.JobPortalFetcher
import com.example.data.LiveJobAlert
import com.example.data.LocalCacheStore
import com.example.data.LocalGoalItem
import com.example.data.LocalStudentState
import com.example.data.ReviewDoc
import com.example.data.ReviewReportDoc
import com.example.util.LocationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class DiscoverSortOption(val label: String) {
    RATING("Rating"),
    FEES_LOW("Fees (Low–High)"),
    NIRF_RANK("NIRF Rank"),
    DISTANCE("Near Me")
}

data class DiscoverFilterState(
    val query: String = "",
    val state: String = "All",
    val district: String = "All",
    val city: String = "All",
    val type: InstitutionType? = null,
    val level: InstitutionLevel? = null,
    val boardOrAffiliation: String = "All",
    val stream: String = "All",
    val maxFeeInr: Int = 300000,
    val minRating: Double = 0.0,
    val nirfOnly: Boolean = false,
    val hostelOnly: Boolean = false,
    val medium: String = "All",
    val maxDistanceKm: Int? = null,
    val sortBy: DiscoverSortOption = DiscoverSortOption.RATING
)

class DhaariViewModel(
    private val currentUserId: String?,
    private val repository: DhaariRepository,
    private val localCache: LocalCacheStore,
    private val aiRepo: AiHelperRepository
) : ViewModel() {

    private val _remoteGoals = MutableStateFlow<List<LocalGoalItem>?>(null)
    private val _remoteOverrides = MutableStateFlow<List<InstitutionFirestoreDoc>>(emptyList())
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _reviews = MutableStateFlow<List<ReviewDoc>>(emptyList())
    val reviews: StateFlow<List<ReviewDoc>> = _reviews.asStateFlow()

    private val _adminReviews = MutableStateFlow<List<ReviewDoc>>(emptyList())
    val adminReviews: StateFlow<List<ReviewDoc>> = _adminReviews.asStateFlow()

    private val _adminReports = MutableStateFlow<List<ReviewReportDoc>>(emptyList())
    val adminReports: StateFlow<List<ReviewReportDoc>> = _adminReports.asStateFlow()

    private val _aiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiState: StateFlow<AiStreamState> = _aiState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _discoverFilter = MutableStateFlow(DiscoverFilterState())
    val discoverFilter: StateFlow<DiscoverFilterState> = _discoverFilter.asStateFlow()

    private val _userLatLng = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLatLng: StateFlow<Pair<Double, Double>?> = _userLatLng.asStateFlow()

    private val _locationLabel = MutableStateFlow<String?>(null)

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _liveJobAlerts = MutableStateFlow<List<LiveJobAlert>>(emptyList())
    val liveJobAlerts: StateFlow<List<LiveJobAlert>> = _liveJobAlerts.asStateFlow()

    private val _alertsLoading = MutableStateFlow(false)
    val alertsLoading: StateFlow<Boolean> = _alertsLoading.asStateFlow()

    private val _alertsLastSynced = MutableStateFlow("")
    val alertsLastSynced: StateFlow<String> = _alertsLastSynced.asStateFlow()

    private val _alertsError = MutableStateFlow<String?>(null)
    val alertsError: StateFlow<String?> = _alertsError.asStateFlow()

    val studentState: StateFlow<LocalStudentState> = localCache.stateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalStudentState())

    val effectiveLatLng: StateFlow<Pair<Double, Double>> = combine(
        _userLatLng,
        studentState
    ) { gps, student ->
        gps ?: LocationHelper.coordinatesForCity(student.city)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 12.9716 to 77.5946)

    val effectiveLocationLabel: StateFlow<String> = combine(
        _locationLabel,
        studentState
    ) { label, student ->
        label ?: "Near ${student.city.ifBlank { "Bengaluru" }}"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "Near Bengaluru")

    val goals: StateFlow<List<LocalGoalItem>> = combine(
        localCache.stateFlow,
        _remoteGoals
    ) { local, remote ->
        remote ?: local.goals
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val institutions: StateFlow<List<Institution>> = _remoteOverrides
        .combine(MutableStateFlow(InstitutionData.sampleInstitutions)) { overrides, baseList ->
            if (overrides.isEmpty()) baseList
            else {
                val mapById = overrides.associateBy { it.id }
                baseList.map { base ->
                    val ov = mapById[base.id]
                    if (ov == null) base
                    else base.copy(
                        name = ov.name.ifBlank { base.name },
                        minFeeInr = ov.minFeeInr.toInt(),
                        maxFeeInr = ov.maxFeeInr.toInt(),
                        source = ov.source.ifBlank { base.source },
                        lastUpdated = ov.lastUpdated.ifBlank { base.lastUpdated },
                        rating = if (ov.rating > 0) ov.rating else base.rating
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), InstitutionData.sampleInstitutions)

    private var reviewJob: Job? = null
    private var aiJob: Job? = null
    private var lastReviewSubmitAtMs: Long = 0L

    init {
        viewModelScope.launch {
            val (cached, syncedAt) = localCache.cachedJobAlertsFlow.first()
            if (cached.isNotEmpty()) {
                _liveJobAlerts.value = cached
                _alertsLastSynced.value = syncedAt
            }
        }
        if (!currentUserId.isNullOrBlank()) {
            startAuthenticatedSync(currentUserId)
        }
    }

    private fun startAuthenticatedSync(uid: String) {
        viewModelScope.launch {
            _isSyncing.value = true
            val local = localCache.stateFlow.first()
            repository.ensureRemoteUserProfile(local)
            _isAdmin.value = repository.checkIsAdmin()
            _isSyncing.value = false

            launch {
                repository.observeUserProfile(uid)
                    .catch { err ->
                        val fsErr = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && err is CancellationException) throw err
                        Log.w("DhaariVM", "Profile sync notice: ${(fsErr ?: err).message}")
                    }
                    .collect { doc ->
                        if (doc != null) {
                            localCache.replaceFromRemoteProfile(doc)
                        }
                    }
            }

            launch {
                repository.observeGoals(uid)
                    .catch { err ->
                        val fsErr = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && err is CancellationException) throw err
                        Log.w("DhaariVM", "Goals sync notice: ${(fsErr ?: err).message}")
                    }
                    .collect { docs ->
                        val mapped = docs.map {
                            LocalGoalItem(
                                id = it.id,
                                title = it.title,
                                category = it.category,
                                dueDate = it.dueDate,
                                completed = it.completed,
                                reminderEnabled = it.reminderEnabled
                            )
                        }
                        _remoteGoals.value = mapped
                        localCache.saveGoals(mapped)
                    }
            }

            launch {
                repository.observeInstitutionOverrides(uid)
                    .catch { err ->
                        val fsErr = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && err is CancellationException) throw err
                    }
                    .collect { list ->
                        _remoteOverrides.value = list
                    }
            }

            if (_isAdmin.value) {
                launch {
                    repository.observeAllReviewsForAdmin(uid)
                        .catch { err ->
                            val fsErr = generateSequence(err) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (fsErr == null && err is CancellationException) throw err
                        }
                        .collect { _adminReviews.value = it }
                }
                launch {
                    repository.observeReportsForAdmin(uid)
                        .catch { err ->
                            val fsErr = generateSequence(err) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (fsErr == null && err is CancellationException) throw err
                        }
                        .collect { _adminReports.value = it }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun saveFullProfile(profile: LocalStudentState) {
        viewModelScope.launch {
            localCache.saveFullProfile(profile)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(
                    mapOf(
                        "name" to profile.name.trim().ifBlank { "Student" }.take(80),
                        "board" to if (profile.boardOrUniversity.equals("CBSE", ignoreCase = true)) "CBSE" else "SSLC",
                        "goal" to when (profile.careerGoal) {
                            "GOVERNMENT_JOB", "PRIVATE_JOB" -> "EARLY_JOB"
                            "HIGHER_STUDIES" -> "HIGHER_STUDIES"
                            else -> "NOT_SURE"
                        }
                    )
                )
            }
            _statusMessage.value = "Profile saved on this device"
        }
    }

    fun saveOnboarding(name: String, board: String, goal: String) {
        viewModelScope.launch {
            localCache.saveOnboarding(name, board, goal)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(
                    mapOf(
                        "name" to name.trim().ifBlank { "Student" }.take(80),
                        "board" to board,
                        "goal" to goal
                    )
                )
            }
        }
    }

    fun setTargetJob(jobId: String) {
        viewModelScope.launch {
            localCache.setTargetJob(jobId)
            val job = CareersData.jobById(jobId)
            _statusMessage.value = if (job != null) {
                "Target job set: ${job.role}"
            } else {
                "Target job cleared"
            }
        }
    }

    fun togglePassionChoice(passionId: String) {
        viewModelScope.launch {
            val updated = localCache.togglePassion(passionId)
            val passion = CareersData.passionById(passionId)
            if (passion != null) {
                _statusMessage.value = if (passionId in updated) {
                    "Added passion: ${passion.title}"
                } else {
                    "Removed passion: ${passion.title}"
                }
            }
        }
    }

    fun syncPassionRoadmap(passion: PassionBlueprint) {
        viewModelScope.launch {
            val currentPassions = studentState.value.passionChoices + passion.id
            localCache.setPassionChoices(currentPassions)
            passion.jobIds.firstOrNull()?.let { firstJobId ->
                localCache.setTargetJob(firstJobId)
            }
            if (passion.examIds.isNotEmpty()) {
                val updatedExams = localCache.addExams(passion.examIds)
                if (!currentUserId.isNullOrBlank()) {
                    repository.updateUserFields(mapOf("preparingExamIds" to updatedExams.toList()))
                }
            }
            val currentGoals = goals.value.toMutableList()
            val completedSkills = studentState.value.completedSkillIds
            val missingSkills = passion.skillsNeeded
                .filter { it !in completedSkills }
                .mapNotNull { CareersData.skillById(it) }

            val today = todayIso()
            var addedCount = 0
            missingSkills.forEach { skill ->
                val title = "Passion skill (${passion.title}): ${skill.name}".take(160)
                if (currentGoals.none { it.title.equals(title, ignoreCase = true) }) {
                    val item = LocalGoalItem(
                        id = "goal_passion_${passion.id}_${skill.id}",
                        title = title,
                        category = "SKILL",
                        dueDate = today,
                        completed = false,
                        reminderEnabled = false
                    )
                    currentGoals.add(0, item)
                    if (!currentUserId.isNullOrBlank()) repository.upsertGoal(item)
                    addedCount++
                }
            }
            val eduTitle = "Education path (${passion.title}): ${passion.streamGuidance}".take(160)
            if (currentGoals.none { it.title.equals(eduTitle, ignoreCase = true) }) {
                val item = LocalGoalItem(
                    id = "goal_passion_edu_${passion.id}",
                    title = eduTitle,
                    category = "STUDY",
                    dueDate = today,
                    completed = false,
                    reminderEnabled = false
                )
                currentGoals.add(0, item)
                if (!currentUserId.isNullOrBlank()) repository.upsertGoal(item)
                addedCount++
            }
            localCache.saveGoals(currentGoals)
            _statusMessage.value = "${passion.title} roadmap synced: ${passion.examIds.size} exams & $addedCount tasks!"
        }
    }

    fun syncTargetJobRoadmap(job: CareerJobProfile) {
        viewModelScope.launch {
            localCache.setTargetJob(job.id)
            if (job.requiredExamIds.isNotEmpty()) {
                val updatedExams = localCache.addExams(job.requiredExamIds)
                if (!currentUserId.isNullOrBlank()) {
                    repository.updateUserFields(mapOf("preparingExamIds" to updatedExams.toList()))
                }
            }
            val currentGoals = goals.value.toMutableList()
            val completedSkills = studentState.value.completedSkillIds
            val missingSkills = job.topSkillIds
                .filter { it !in completedSkills }
                .mapNotNull { CareersData.skillById(it) }

            val today = todayIso()
            var addedCount = 0
            missingSkills.forEach { skill ->
                val title = "Build skill: ${skill.name}".take(160)
                if (currentGoals.none { it.title.equals(title, ignoreCase = true) }) {
                    val item = LocalGoalItem(
                        id = "goal_road_${skill.id}",
                        title = title,
                        category = "SKILL",
                        dueDate = today,
                        completed = false,
                        reminderEnabled = false
                    )
                    currentGoals.add(0, item)
                    if (!currentUserId.isNullOrBlank()) repository.upsertGoal(item)
                    addedCount++
                }
            }
            val examSummaryTitle = "Prep for ${job.role}: ${job.recruitmentRoute}".take(160)
            if (currentGoals.none { it.title.equals(examSummaryTitle, ignoreCase = true) }) {
                val item = LocalGoalItem(
                    id = "goal_job_${job.id}",
                    title = examSummaryTitle,
                    category = "EXAM_PREP",
                    dueDate = today,
                    completed = false,
                    reminderEnabled = false
                )
                currentGoals.add(0, item)
                if (!currentUserId.isNullOrBlank()) repository.upsertGoal(item)
                addedCount++
            }
            localCache.saveGoals(currentGoals)
            _statusMessage.value = "Synced ${job.requiredExamIds.size} exams & $addedCount roadmap tasks!"
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            localCache.setLanguage(lang)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("language" to lang))
            }
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            localCache.setThemeMode(mode)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("themeMode" to mode))
            }
        }
    }

    fun toggleBookmarkPath(pathId: String) {
        viewModelScope.launch {
            val updated = localCache.toggleBookmark(pathId)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("bookmarkedPathIds" to updated.toList()))
            }
            _statusMessage.value = if (pathId in updated) "Path bookmarked" else "Bookmark removed"
        }
    }

    fun toggleSkill(skillId: String) {
        viewModelScope.launch {
            val updated = localCache.toggleSkill(skillId)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("completedSkillIds" to updated.toList()))
            }
        }
    }

    fun toggleExamPreparing(examId: String) {
        viewModelScope.launch {
            val updated = localCache.toggleExam(examId)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("preparingExamIds" to updated.toList()))
            }
            _statusMessage.value = if (examId in updated) "Added to preparing exams" else "Removed from preparing exams"
        }
    }

    fun addExamFromInstitution(examKeyword: String) {
        viewModelScope.launch {
            val matched = when {
                "KCET" in examKeyword -> "kcet"
                "NEET" in examKeyword -> "neet_ug"
                "JEE" in examKeyword -> "jee_main"
                "CUET" in examKeyword -> "cuet_ug"
                "CA" in examKeyword -> "ca_foundation"
                "CLAT" in examKeyword -> "clat"
                "NATA" in examKeyword -> "nata"
                "DCET" in examKeyword -> "dcet"
                "GATE" in examKeyword -> "gate"
                "PGCET" in examKeyword -> "pgcet"
                else -> "kcet"
            }
            val updated = localCache.addExam(matched)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("preparingExamIds" to updated.toList()))
            }
            _statusMessage.value = "Added exam tracker to Exams tab"
        }
    }

    fun toggleShortlist(institutionId: String) {
        viewModelScope.launch {
            val (updated, ok) = localCache.toggleShortlist(institutionId)
            if (!ok) {
                _statusMessage.value = "Shortlist limit is 10 colleges. Remove one first."
                return@launch
            }
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("shortlistedCollegeIds" to updated.toList()))
            }
            _statusMessage.value = if (institutionId in updated) "Added to shortlist (${updated.size}/10)" else "Removed from shortlist"
        }
    }

    fun toggleDocumentChecked(docId: String) {
        viewModelScope.launch {
            val updated = localCache.toggleDocChecked(docId)
            if (!currentUserId.isNullOrBlank()) {
                repository.updateUserFields(mapOf("checkedDocIds" to updated.toList()))
            }
        }
    }

    fun addOrUpdateGoal(
        existingId: String?,
        title: String,
        category: String,
        dueDate: String,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            val cleanTitle = title.trim().take(160)
            if (cleanTitle.isEmpty()) return@launch
            val current = goals.value.toMutableList()
            val id = existingId ?: "goal_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val existing = current.find { it.id == id }
            val updatedItem = LocalGoalItem(
                id = id,
                title = cleanTitle,
                category = category,
                dueDate = dueDate.ifBlank { todayIso() },
                completed = existing?.completed ?: false,
                reminderEnabled = reminderEnabled
            )
            if (existing != null) {
                val idx = current.indexOf(existing)
                current[idx] = updatedItem
            } else {
                current.add(0, updatedItem)
            }
            localCache.saveGoals(current)
            if (!currentUserId.isNullOrBlank()) {
                repository.upsertGoal(updatedItem)
            }
            _statusMessage.value = if (existing == null) "Goal added to Planner" else "Goal updated"
        }
    }

    fun toggleGoalCompleted(goal: LocalGoalItem) {
        viewModelScope.launch {
            val nowCompleted = !goal.completed
            val updatedGoal = goal.copy(completed = nowCompleted)
            val updatedList = goals.value.map { if (it.id == goal.id) updatedGoal else it }
            val state = studentState.value
            val today = todayIso()
            var newStreak = state.streakDays
            var newLastDate = state.lastActiveDate
            if (nowCompleted && state.lastActiveDate != today) {
                newStreak = state.streakDays + 1
                newLastDate = today
            }
            localCache.saveGoals(updatedList, streakDays = newStreak, lastActiveDate = newLastDate)
            if (!currentUserId.isNullOrBlank()) {
                repository.upsertGoal(updatedGoal)
                if (newLastDate != state.lastActiveDate) {
                    repository.updateUserFields(
                        mapOf("streakDays" to newStreak, "lastActiveDate" to newLastDate)
                    )
                }
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            val updatedList = goals.value.filterNot { it.id == goalId }
            localCache.saveGoals(updatedList)
            if (!currentUserId.isNullOrBlank()) {
                repository.deleteGoal(goalId)
            }
            _statusMessage.value = "Goal deleted"
        }
    }

    fun updateDiscoverFilter(transform: (DiscoverFilterState) -> DiscoverFilterState) {
        _discoverFilter.value = transform(_discoverFilter.value)
    }

    fun applyExplorePresetToDiscover(level: InstitutionLevel, stream: String) {
        _discoverFilter.value = DiscoverFilterState(
            level = level,
            stream = stream,
            sortBy = DiscoverSortOption.RATING
        )
    }

    fun setUserLocation(latLng: Pair<Double, Double>, label: String = "Live GPS", sortByDistance: Boolean = true) {
        _userLatLng.value = latLng
        _locationLabel.value = label
        if (sortByDistance) {
            _discoverFilter.value = _discoverFilter.value.copy(sortBy = DiscoverSortOption.DISTANCE)
        }
    }

    fun setCityLocationAnchor(city: String, sortByDistance: Boolean = true) {
        val clean = city.trim().ifBlank { "Bengaluru" }
        _userLatLng.value = LocationHelper.coordinatesForCity(clean)
        _locationLabel.value = "Near $clean"
        if (sortByDistance) {
            _discoverFilter.value = _discoverFilter.value.copy(sortBy = DiscoverSortOption.DISTANCE)
        }
        _statusMessage.value = "Showing nearby institutions from $clean"
    }

    fun openNearbyDiscover(radiusKm: Int? = null) {
        _discoverFilter.value = _discoverFilter.value.copy(
            sortBy = DiscoverSortOption.DISTANCE,
            maxDistanceKm = radiusKm
        )
    }

    fun refreshLiveJobAlerts(showToast: Boolean = false) {
        if (_alertsLoading.value) return
        viewModelScope.launch {
            _alertsLoading.value = true
            _alertsError.value = null
            val result = JobPortalFetcher.fetchLiveJobAlerts()
            if (result.alerts.isNotEmpty()) {
                _liveJobAlerts.value = result.alerts
                _alertsLastSynced.value = result.fetchedAtLabel
                localCache.saveCachedJobAlerts(result.alerts, result.fetchedAtLabel)
                if (result.failedSources.isNotEmpty()) {
                    _alertsError.value = "Partial sync (offline or blocked: ${result.failedSources.joinToString()})"
                }
                if (showToast) {
                    _statusMessage.value = "Updated ${result.alerts.size} job notices from portals"
                }
            } else {
                _alertsError.value = "Live feed temporarily unreachable (${result.failedSources.joinToString()}). Tap any portal card below to view directly."
                if (showToast) {
                    _statusMessage.value = "Could not reach live job feeds — check internet or open portal links"
                }
            }
            _alertsLoading.value = false
        }
    }

    fun addGoalFromJobAlert(alert: LiveJobAlert) {
        val title = "Apply/Track (${alert.sourceName}): ${alert.title}".take(160)
        addOrUpdateGoal(
            existingId = null,
            title = title,
            category = "APPLICATION",
            dueDate = todayIso(),
            reminderEnabled = false
        )
    }

    fun loadReviewsForInstitution(institutionId: String) {
        reviewJob?.cancel()
        if (currentUserId.isNullOrBlank()) {
            _reviews.value = emptyList()
            return
        }
        reviewJob = viewModelScope.launch {
            repository.observeApprovedReviews(currentUserId, institutionId)
                .catch { err ->
                    val fsErr = generateSequence(err) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && err is CancellationException) throw err
                    Log.w("DhaariVM", "Review stream notice: ${(fsErr ?: err).message}")
                }
                .collect { _reviews.value = it }
        }
    }

    fun submitReview(
        institutionId: String,
        rating: Int,
        course: String,
        year: Int,
        text: String,
        pros: String,
        cons: String
    ) {
        val now = System.currentTimeMillis()
        val elapsedSec = (now - lastReviewSubmitAtMs) / 1000
        if (lastReviewSubmitAtMs > 0 && elapsedSec < 30) {
            _statusMessage.value = "Please wait ${30 - elapsedSec}s before submitting another review."
            return
        }
        val cleanText = text.trim()
        if (cleanText.length < 5) {
            _statusMessage.value = "Please write at least 5 characters in your review."
            return
        }
        viewModelScope.launch {
            lastReviewSubmitAtMs = System.currentTimeMillis()
            val authorName = studentState.value.name.ifBlank { "Student" }
            val result = repository.submitReview(
                institutionId = institutionId,
                authorName = authorName,
                rating = rating,
                course = course,
                year = year,
                text = cleanText,
                pros = pros,
                cons = cons
            )
            _statusMessage.value = if (result.isSuccess) {
                "Review published!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to publish review."
            }
        }
    }

    fun reportReview(reviewId: String, institutionId: String, reason: String) {
        viewModelScope.launch {
            val result = repository.reportReview(reviewId, institutionId, reason)
            _statusMessage.value = if (result.isSuccess) {
                "Review reported for admin moderation."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Unable to submit report."
            }
        }
    }

    fun seedInstitutionsToFirestore() {
        viewModelScope.launch {
            val result = repository.seedSampleInstitutionsAsAdmin(InstitutionData.sampleInstitutions)
            _statusMessage.value = if (result.isSuccess) {
                "Seeded ${result.getOrDefault(0)} institutions to Firestore."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Admin seed failed."
            }
        }
    }

    fun updateInstitutionFeesAsAdmin(institutionId: String, minFee: Int, maxFee: Int, source: String) {
        viewModelScope.launch {
            val result = repository.updateInstitutionAsAdmin(institutionId, minFee, maxFee, source, todayIso())
            _statusMessage.value = if (result.isSuccess) {
                "Institution updated in Firestore."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Update failed."
            }
        }
    }

    fun moderateReviewAsAdmin(reviewId: String, newStatus: String) {
        viewModelScope.launch {
            val result = repository.moderateReviewAsAdmin(reviewId, newStatus)
            _statusMessage.value = if (result.isSuccess) {
                "Review marked $newStatus."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Moderation failed."
            }
        }
    }

    fun askDhaariAi(question: String, contextInstitutions: List<Institution>) {
        aiJob?.cancel()
        val summary = contextInstitutions.take(6).joinToString("\n") { inst ->
            "- ${inst.name} (${inst.city}, ${inst.state} | ${inst.type.label} | ${inst.levels.joinToString { it.label }} | " +
                "Approx Fee: Rs ${inst.minFeeInr}-${inst.maxFeeInr}/yr | Rating: ${inst.rating}/5 | NIRF: ${if (inst.nirfRank > 0) inst.nirfRank else "N/A"} | " +
                "Top: ${inst.topCourses.joinToString()} | Official: ${inst.website})"
        }
        aiJob = viewModelScope.launch {
            aiRepo.askStream(question, summary).collect { state ->
                _aiState.value = state
            }
        }
    }

    fun resetAiState() {
        aiJob?.cancel()
        _aiState.value = AiStreamState.Idle
    }

    suspend fun exportProgressJson(): String = localCache.exportJson()

    fun importProgressJson(raw: String) {
        viewModelScope.launch {
            val res = localCache.importJson(raw)
            _statusMessage.value = if (res.isSuccess) "Data imported successfully." else "Invalid JSON backup file."
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            localCache.resetAll()
            _statusMessage.value = "All local data reset."
        }
    }

    private fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
