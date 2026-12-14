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
)

class LocalCacheStore(private val context: Context) {

    private object Keys {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val NAME = stringPreferencesKey("name")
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
    }

    val stateFlow: Flow<LocalStudentState> = context.dhaariDataStore.data.map { prefs ->
        LocalStudentState(
            onboardingCompleted = prefs[Keys.ONBOARDED] ?: false,
            name = prefs[Keys.NAME] ?: "",
            board = prefs[Keys.BOARD] ?: "SSLC",
            goal = prefs[Keys.GOAL] ?: "HIGHER_STUDIES",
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

    suspend fun saveOnboarding(name: String, board: String, goal: String) {
        context.dhaariDataStore.edit { prefs ->
            prefs[Keys.ONBOARDED] = true
            prefs[Keys.NAME] = name.trim().ifBlank { "Student" }.take(80)
            prefs[Keys.BOARD] = board
            prefs[Keys.GOAL] = goal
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
            put("version", 1)
            put("name", state.name)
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
