package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiHelperRepository
import com.example.data.AiStreamState
import com.example.data.DhaariRepository
import com.example.data.Institution
import com.example.data.InstitutionData
import com.example.data.InstitutionFirestoreDoc
import com.example.data.InstitutionLevel
import com.example.data.InstitutionType
import com.example.data.LocalCacheStore
import com.example.data.LocalGoalItem
import com.example.data.LocalStudentState
import com.example.data.ReviewDoc
import com.example.data.ReviewReportDoc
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

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val studentState: StateFlow<LocalStudentState> = localCache.stateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalStudentState())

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

    init {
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

    fun setUserLocation(latLng: Pair<Double, Double>) {
        _userLatLng.value = latLng
        _discoverFilter.value = _discoverFilter.value.copy(sortBy = DiscoverSortOption.DISTANCE)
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
        viewModelScope.launch {
            val authorName = studentState.value.name.ifBlank { "Student" }
            val result = repository.submitReview(
                institutionId = institutionId,
                authorName = authorName,
                rating = rating,
                course = course,
                year = year,
                text = text,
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
