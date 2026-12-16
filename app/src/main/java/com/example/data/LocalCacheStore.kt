package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

private val Context.dhaariDataStore: DataStore<Preferences> by preferencesDataStore(name = "dhaari_prefs")

data class LocalGoalItem(
    val id: String,
    val title: String,
    val category: String,
    val dueDate: String,
    val completed: Boolean,
    val reminderEnabled: Boolean
)

data class LocalStudentState(
    val onboardingCompleted: Boolean = false,
    val name: String = "",
    val dob: String = "",
    val gender: String = "",
    val state: String = "Karnataka",
    val city: String = "Bengaluru",
    val currentStage: String = "10th",
    val boardOrUniversity: String = "State",
    val courseOrStream: String = "",
    val institutionName: String = "",
    val passingYear: String = "2027",
    val marksOrCgpa: String = "",
    val interests: Set<String> = emptySet(),
    val passionChoices: Set<String> = emptySet(),
    val careerGoal: String = "HIGHER_STUDIES",
    val salaryExpectation: String = "",
    val willingToRelocate: Boolean = true,
    val privacyConsentAccepted: Boolean = false,
    val targetJobId: String = "",
    val board: String = "SSLC",
    val goal: String = "HIGHER_STUDIES",
    val language: String = "en",
    val themeMode: String = "SYSTEM",
    val bookmarkedPathIds: Set<String> = emptySet(),
    val completedSkillIds: Set<String> = emptySet(),
    val preparingExamIds: Set<String> = emptySet(),
    val shortlistedCollegeIds: Set<String> = emptySet(),
    val checkedDocIds: Set<String> = emptySet(),
    val goals: List<LocalGoalItem> = emptyList(),
    val streakDays: Int = 0,
    val lastActiveDate: String = ""
) {
    val computedAgeYears: Int?
        get() = calculateAgeFromDob(dob)

    companion object {
        fun calculateAgeFromDob(dob: String): Int? {
            val parts = dob.trim().split("-")
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            if (year !in 1950..2025 || month !in 1..12 || day !in 1..31) return null
            val now = Calendar.getInstance()
            val currentYear = now.get(Calendar.YEAR)
            val currentMonth = now.get(Calendar.MONTH) + 1
            val currentDay = now.get(Calendar.DAY_OF_MONTH)
            var age = currentYear - year
            if (currentMonth < month || (currentMonth == month && currentDay < day)) {
                age -= 1
            }
            return age.takeIf { it in 5..90 }
        }
    }
}

class LocalCacheStore(private val context: Context) {

    private object Keys {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val NAME = stringPreferencesKey("name")
        val DOB = stringPreferencesKey("dob")
        val GENDER = stringPreferencesKey("gender")
        val STATE = stringPreferencesKey("state")
        val CITY = stringPreferencesKey("city")
        val STAGE = stringPreferencesKey("current_stage")
        val BOARD_UNI = stringPreferencesKey("board_university")
        val COURSE_STREAM = stringPreferencesKey("course_stream")
        val INST_NAME = stringPreferencesKey("institution_name")
        val PASSING_YEAR = stringPreferencesKey("passing_year")
        val MARKS_CGPA = stringPreferencesKey("marks_cgpa")
        val INTERESTS = stringSetPreferencesKey("interests")
        val PASSIONS = stringSetPreferencesKey("passion_choices")
        val CAREER_GOAL = stringPreferencesKey("career_goal")
        val SALARY_EXP = stringPreferencesKey("salary_expectation")
        val RELOCATE = booleanPreferencesKey("willing_relocate")
        val DPDP_CONSENT = booleanPreferencesKey("dpdp_consent")
        val TARGET_JOB_ID = stringPreferencesKey("target_job_id")
        val BOARD = stringPreferencesKey("board")
        val GOAL = stringPreferencesKey("goal")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BOOKMARKS = stringSetPreferencesKey("bookmarks")
        val SKILLS = stringSetPreferencesKey("skills")
        val EXAMS = stringSetPreferencesKey("exams")
        val SHORTLIST = stringSetPreferencesKey("shortlist")
        val DOCS = stringSetPreferencesKey("docs")
        val GOALS_JSON = stringPreferencesKey("goals_json")
        val STREAK = intPreferencesKey("streak")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val LIVE_JOB_ALERTS_JSON = stringPreferencesKey("live_job_alerts_json")
        val LIVE_JOB_ALERTS_SYNCED_AT = stringPreferencesKey("live_job_alerts_synced_at")
    }

    val stateFlow: Flow<LocalStudentState> = context.dhaariDataStore.data.map { prefs ->
        val careerGoal = prefs[Keys.CAREER_GOAL] ?: prefs[Keys.GOAL] ?: "HIGHER_STUDIES"
        val boardUni = prefs[Keys.BOARD_UNI] ?: (if (prefs[Keys.BOARD] == "CBSE") "CBSE" else "State")
        LocalStudentState(
            onboardingCompleted = prefs[Keys.ONBOARDED] ?: false,
            name = prefs[Keys.NAME] ?: "",
            dob = prefs[Keys.DOB] ?: "",
            gender = prefs[Keys.GENDER] ?: "",
            state = prefs[Keys.STATE] ?: "Karnataka",
            city = prefs[Keys.CITY] ?: "Bengaluru",
            currentStage = prefs[Keys.STAGE] ?: "10th",
            boardOrUniversity = boardUni,
            courseOrStream = prefs[Keys.COURSE_STREAM] ?: "",
            institutionName = prefs[Keys.INST_NAME] ?: "",
            passingYear = prefs[Keys.PASSING_YEAR] ?: "2027",
            marksOrCgpa = prefs[Keys.MARKS_CGPA] ?: "",
            interests = prefs[Keys.INTERESTS] ?: emptySet(),
            passionChoices = prefs[Keys.PASSIONS] ?: emptySet(),
            careerGoal = careerGoal,
            salaryExpectation = prefs[Keys.SALARY_EXP] ?: "",
            willingToRelocate = prefs[Keys.RELOCATE] ?: true,
            privacyConsentAccepted = prefs[Keys.DPDP_CONSENT] ?: false,
            targetJobId = prefs[Keys.TARGET_JOB_ID] ?: "",
            board = prefs[Keys.BOARD] ?: if (boardUni.equals("CBSE", ignoreCase = true)) "CBSE" else "SSLC",
            goal = prefs[Keys.GOAL] ?: careerGoal,
            language = prefs[Keys.LANGUAGE] ?: "en",
            themeMode = prefs[Keys.THEME_MODE] ?: "SYSTEM",
            bookmarkedPathIds = prefs[Keys.BOOKMARKS] ?: emptySet(),
            completedSkillIds = prefs[Keys.SKILLS] ?: emptySet(),
            preparingExamIds = prefs[Keys.EXAMS] ?: emptySet(),
            shortlistedCollegeIds = prefs[Keys.SHORTLIST] ?: emptySet(),
            checkedDocIds = prefs[Keys.DOCS] ?: emptySet(),
            goals = parseGoalsJson(prefs[Keys.GOALS_JSON]),
            streakDays = prefs[Keys.STREAK] ?: 0,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE] ?: ""
        )
    }

    val cachedJobAlertsFlow: Flow<Pair<List<LiveJobAlert>, String>> = context.dhaariDataStore.data.map { prefs ->
        val alerts = JobPortalFetcher.parseAlertsJson(prefs[Keys.LIVE_JOB_ALERTS_JSON])
        val syncedAt = prefs[Keys.LIVE_JOB_ALERTS_SYNCED_AT] ?: ""
        alerts to syncedAt
    }

    suspend fun saveCachedJobAlerts(alerts: List<LiveJobAlert>, syncedAtLabel: String) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.LIVE_JOB_ALERTS_JSON] = JobPortalFetcher.encodeAlertsJson(alerts)
            prefs[Keys.LIVE_JOB_ALERTS_SYNCED_AT] = syncedAtLabel
        }
    }

    suspend fun saveFullProfile(profile: LocalStudentState) {
        val mappedBoard = if (profile.boardOrUniversity.equals("CBSE", ignoreCase = true)) "CBSE" else "SSLC"
        val mappedLegacyGoal = when (profile.careerGoal) {
            "GOVERNMENT_JOB", "PRIVATE_JOB" -> "EARLY_JOB"
            "HIGHER_STUDIES" -> "HIGHER_STUDIES"
            else -> "NOT_SURE"
        }
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.ONBOARDED] = true
            prefs[Keys.NAME] = profile.name.trim().ifBlank { "Student" }.take(80)
            prefs[Keys.DOB] = profile.dob.trim().take(20)
            prefs[Keys.GENDER] = profile.gender.trim().take(30)
            prefs[Keys.STATE] = profile.state.trim().ifBlank { "Karnataka" }.take(60)
            prefs[Keys.CITY] = profile.city.trim().ifBlank { "Bengaluru" }.take(60)
            prefs[Keys.STAGE] = profile.currentStage.trim().ifBlank { "10th" }.take(40)
            prefs[Keys.BOARD_UNI] = profile.boardOrUniversity.trim().ifBlank { "State" }.take(40)
            prefs[Keys.COURSE_STREAM] = profile.courseOrStream.trim().take(80)
            prefs[Keys.INST_NAME] = profile.institutionName.trim().take(120)
            prefs[Keys.PASSING_YEAR] = profile.passingYear.trim().take(10)
            prefs[Keys.MARKS_CGPA] = profile.marksOrCgpa.trim().take(20)
            prefs[Keys.INTERESTS] = profile.interests.take(12).toSet()
            prefs[Keys.PASSIONS] = profile.passionChoices.take(12).toSet()
            prefs[Keys.CAREER_GOAL] = profile.careerGoal
            prefs[Keys.SALARY_EXP] = profile.salaryExpectation.trim().take(40)
            prefs[Keys.RELOCATE] = profile.willingToRelocate
            prefs[Keys.DPDP_CONSENT] = profile.privacyConsentAccepted
            prefs[Keys.BOARD] = mappedBoard
            prefs[Keys.GOAL] = mappedLegacyGoal
        }
    }

    suspend fun saveOnboarding(name: String, board: String, goal: String) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.ONBOARDED] = true
            prefs[Keys.NAME] = name.trim().ifBlank { "Student" }.take(80)
            prefs[Keys.BOARD] = board
            prefs[Keys.GOAL] = goal
            prefs[Keys.CAREER_GOAL] = goal
        }
    }

    suspend fun setTargetJob(jobId: String) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.TARGET_JOB_ID] = jobId
        }
    }

    suspend fun togglePassion(passionId: String): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.PASSIONS] ?: emptySet()).toMutableSet()
            if (!current.add(passionId)) current.remove(passionId)
            result = current.take(12).toSet()
            prefs[Keys.PASSIONS] = result
        }
        return result
    }

    suspend fun setPassionChoices(passions: Set<String>) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.PASSIONS] = passions.take(12).toSet()
        }
    }

    suspend fun setLanguage(lang: String) {
        context.dhaariDataStore.edit { it[Keys.LANGUAGE] = if (lang == "kn") "kn" else "en" }
    }

    suspend fun setThemeMode(mode: String) {
        context.dhaariDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun toggleBookmark(pathId: String): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.BOOKMARKS] ?: emptySet()).toMutableSet()
            if (!current.add(pathId)) current.remove(pathId)
            result = current.take(30).toSet()
            prefs[Keys.BOOKMARKS] = result
        }
        return result
    }

    suspend fun toggleSkill(skillId: String): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.SKILLS] ?: emptySet()).toMutableSet()
            if (!current.add(skillId)) current.remove(skillId)
            result = current.take(200).toSet()
            prefs[Keys.SKILLS] = result
        }
        return result
    }

    suspend fun toggleExam(examId: String): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.EXAMS] ?: emptySet()).toMutableSet()
            if (!current.add(examId)) current.remove(examId)
            result = current.take(30).toSet()
            prefs[Keys.EXAMS] = result
        }
        return result
    }

    suspend fun addExam(examId: String): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.EXAMS] ?: emptySet()).toMutableSet()
            current.add(examId)
            result = current.take(30).toSet()
            prefs[Keys.EXAMS] = result
        }
        return result
    }

    suspend fun addExams(examIds: Collection<String>): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.EXAMS] ?: emptySet()).toMutableSet()
            current.addAll(examIds)
            result = current.take(30).toSet()
            prefs[Keys.EXAMS] = result
        }
        return result
    }

    suspend fun toggleShortlist(institutionId: String): Pair<Set<String>, Boolean> {
        var result = emptySet<String>()
        var addedOrRemoved = true
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.SHORTLIST] ?: emptySet()).toMutableSet()
            if (current.contains(institutionId)) {
                current.remove(institutionId)
            } else if (current.size < 10) {
                current.add(institutionId)
            } else {
                addedOrRemoved = false
            }
            result = current
            prefs[Keys.SHORTLIST] = result
        }
        return result to addedOrRemoved
    }

    suspend fun toggleDocChecked(docId: String): Set<String> {
        var result = emptySet<String>()
        context.dhaariDataStore.edit { prefs ->
            val current = (prefs[Keys.DOCS] ?: emptySet()).toMutableSet()
            if (!current.add(docId)) current.remove(docId)
            result = current.take(30).toSet()
            prefs[Keys.DOCS] = result
        }
        return result
    }

    suspend fun saveGoals(goals: List<LocalGoalItem>, streakDays: Int? = null, lastActiveDate: String? = null) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.GOALS_JSON] = encodeGoalsJson(goals)
            if (streakDays != null) prefs[Keys.STREAK] = streakDays
            if (lastActiveDate != null) prefs[Keys.LAST_ACTIVE_DATE] = lastActiveDate
        }
    }

    suspend fun replaceFromRemoteProfile(profile: UserProfileDoc) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.ONBOARDED] = true
            prefs[Keys.NAME] = profile.name
            prefs[Keys.BOARD] = profile.board
            prefs[Keys.GOAL] = profile.goal
            prefs[Keys.LANGUAGE] = profile.language
            prefs[Keys.THEME_MODE] = profile.themeMode
            prefs[Keys.BOOKMARKS] = profile.bookmarkedPathIds.toSet()
            prefs[Keys.SKILLS] = profile.completedSkillIds.toSet()
            prefs[Keys.EXAMS] = profile.preparingExamIds.toSet()
            prefs[Keys.SHORTLIST] = profile.shortlistedCollegeIds.toSet()
            prefs[Keys.DOCS] = profile.checkedDocIds.toSet()
            prefs[Keys.STREAK] = profile.streakDays.toInt()
            prefs[Keys.LAST_ACTIVE_DATE] = profile.lastActiveDate
        }
    }

    suspend fun exportJson(): String {
        val state = stateFlow.first()
        return JSONObject().apply {
            put("app", "Dhaari")
            put("version", 2)
            put("name", state.name)
            put("dob", state.dob)
            put("gender", state.gender)
            put("state", state.state)
            put("city", state.city)
            put("currentStage", state.currentStage)
            put("boardOrUniversity", state.boardOrUniversity)
            put("courseOrStream", state.courseOrStream)
            put("institutionName", state.institutionName)
            put("passingYear", state.passingYear)
            put("marksOrCgpa", state.marksOrCgpa)
            put("interests", JSONArray(state.interests.toList()))
            put("passionChoices", JSONArray(state.passionChoices.toList()))
            put("careerGoal", state.careerGoal)
            put("salaryExpectation", state.salaryExpectation)
            put("willingToRelocate", state.willingToRelocate)
            put("privacyConsentAccepted", state.privacyConsentAccepted)
            put("targetJobId", state.targetJobId)
            put("board", state.board)
            put("goal", state.goal)
            put("language", state.language)
            put("themeMode", state.themeMode)
            put("bookmarkedPathIds", JSONArray(state.bookmarkedPathIds.toList()))
            put("completedSkillIds", JSONArray(state.completedSkillIds.toList()))
            put("preparingExamIds", JSONArray(state.preparingExamIds.toList()))
            put("shortlistedCollegeIds", JSONArray(state.shortlistedCollegeIds.toList()))
            put("checkedDocIds", JSONArray(state.checkedDocIds.toList()))
            put("streakDays", state.streakDays)
            put("lastActiveDate", state.lastActiveDate)
            put("goals", JSONArray(encodeGoalsJson(state.goals)))
        }.toString(2)
    }

    suspend fun importJson(raw: String): Result<Unit> = runCatching {
        val obj = JSONObject(raw)
        val goalsArr = obj.optJSONArray("goals") ?: JSONArray()
        val importedGoals = (0 until goalsArr.length()).map { i ->
            val g = goalsArr.getJSONObject(i)
            LocalGoalItem(
                id = g.optString("id").ifBlank { "goal_${System.currentTimeMillis()}_$i" },
                title = g.optString("title").take(160),
                category = g.optString("category", "STUDY"),
                dueDate = g.optString("dueDate", ""),
                completed = g.optBoolean("completed", false),
                reminderEnabled = g.optBoolean("reminderEnabled", false)
            )
        }
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.ONBOARDED] = true
            prefs[Keys.NAME] = obj.optString("name", "Student").take(80)
            prefs[Keys.DOB] = obj.optString("dob", "").take(20)
            prefs[Keys.GENDER] = obj.optString("gender", "").take(30)
            prefs[Keys.STATE] = obj.optString("state", "Karnataka").take(60)
            prefs[Keys.CITY] = obj.optString("city", "Bengaluru").take(60)
            prefs[Keys.STAGE] = obj.optString("currentStage", "10th").take(40)
            prefs[Keys.BOARD_UNI] = obj.optString("boardOrUniversity", "State").take(40)
            prefs[Keys.COURSE_STREAM] = obj.optString("courseOrStream", "").take(80)
            prefs[Keys.INST_NAME] = obj.optString("institutionName", "").take(120)
            prefs[Keys.PASSING_YEAR] = obj.optString("passingYear", "2027").take(10)
            prefs[Keys.MARKS_CGPA] = obj.optString("marksOrCgpa", "").take(20)
            prefs[Keys.INTERESTS] = jsonArrayToSet(obj.optJSONArray("interests"), 12)
            prefs[Keys.PASSIONS] = jsonArrayToSet(obj.optJSONArray("passionChoices"), 12)
            prefs[Keys.CAREER_GOAL] = obj.optString("careerGoal", obj.optString("goal", "HIGHER_STUDIES"))
            prefs[Keys.SALARY_EXP] = obj.optString("salaryExpectation", "").take(40)
            prefs[Keys.RELOCATE] = obj.optBoolean("willingToRelocate", true)
            prefs[Keys.DPDP_CONSENT] = obj.optBoolean("privacyConsentAccepted", true)
            prefs[Keys.TARGET_JOB_ID] = obj.optString("targetJobId", "").take(80)
            prefs[Keys.BOARD] = obj.optString("board", "SSLC")
            prefs[Keys.GOAL] = obj.optString("goal", "HIGHER_STUDIES")
            prefs[Keys.LANGUAGE] = obj.optString("language", "en")
            prefs[Keys.THEME_MODE] = obj.optString("themeMode", "SYSTEM")
            prefs[Keys.BOOKMARKS] = jsonArrayToSet(obj.optJSONArray("bookmarkedPathIds"), 30)
            prefs[Keys.SKILLS] = jsonArrayToSet(obj.optJSONArray("completedSkillIds"), 200)
            prefs[Keys.EXAMS] = jsonArrayToSet(obj.optJSONArray("preparingExamIds"), 30)
            prefs[Keys.SHORTLIST] = jsonArrayToSet(obj.optJSONArray("shortlistedCollegeIds"), 10)
            prefs[Keys.DOCS] = jsonArrayToSet(obj.optJSONArray("checkedDocIds"), 30)
            prefs[Keys.STREAK] = obj.optInt("streakDays", 0)
            prefs[Keys.LAST_ACTIVE_DATE] = obj.optString("lastActiveDate", "")
            prefs[Keys.GOALS_JSON] = encodeGoalsJson(importedGoals)
        }
    }

    suspend fun resetAll() {
        context.dhaariDataStore.edit { it.clear() }
    }

    private fun jsonArrayToSet(arr: JSONArray?, max: Int): Set<String> {
        if (arr == null) return emptySet()
        return (0 until minOf(arr.length(), max)).mapNotNull { idx ->
            arr.optString(idx).takeIf { it.isNotBlank() }
        }.toSet()
    }

    private fun parseGoalsJson(raw: String?): List<LocalGoalItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val g = arr.getJSONObject(i)
                LocalGoalItem(
                    id = g.getString("id"),
                    title = g.getString("title"),
                    category = g.optString("category", "STUDY"),
                    dueDate = g.optString("dueDate", ""),
                    completed = g.optBoolean("completed", false),
                    reminderEnabled = g.optBoolean("reminderEnabled", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeGoalsJson(goals: List<LocalGoalItem>): String {
        val arr = JSONArray()
        goals.forEach { goal ->
            arr.put(JSONObject().apply {
                put("id", goal.id)
                put("title", goal.title)
                put("category", goal.category)
                put("dueDate", goal.dueDate)
                put("completed", goal.completed)
                put("reminderEnabled", goal.reminderEnabled)
            })
        }
        return arr.toString()
    }
}
