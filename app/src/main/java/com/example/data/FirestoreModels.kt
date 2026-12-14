package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val board: String = "SSLC",
    val goal: String = "HIGHER_STUDIES",
    val language: String = "en",
    val themeMode: String = "SYSTEM",
    val bookmarkedPathIds: List<String> = emptyList(),
    val completedSkillIds: List<String> = emptyList(),
    val preparingExamIds: List<String> = emptyList(),
    val shortlistedCollegeIds: List<String> = emptyList(),
    val checkedDocIds: List<String> = emptyList(),
    val streakDays: Long = 0L,
    val lastActiveDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "name" to name.ifBlank { "Student" }.take(80),
        "board" to if (board in listOf("SSLC", "CBSE")) board else "SSLC",
        "goal" to if (goal in listOf("HIGHER_STUDIES", "EARLY_JOB", "NOT_SURE")) goal else "NOT_SURE",
        "language" to if (language in listOf("en", "kn")) language else "en",
        "themeMode" to if (themeMode in listOf("SYSTEM", "LIGHT", "DARK")) themeMode else "SYSTEM",
        "bookmarkedPathIds" to bookmarkedPathIds.take(30),
        "completedSkillIds" to completedSkillIds.take(200),
        "preparingExamIds" to preparingExamIds.take(30),
        "shortlistedCollegeIds" to shortlistedCollegeIds.take(10),
        "checkedDocIds" to checkedDocIds.take(30),
        "streakDays" to streakDays.coerceIn(0L, 3650L),
        "lastActiveDate" to lastActiveDate.take(32),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PlannerGoalDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "STUDY",
    val dueDate: String = "",
    val completed: Boolean = false,
    val reminderEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InstitutionFirestoreDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val state: String = "",
    val district: String = "",
    val city: String = "",
    val type: String = "GOVERNMENT",
    val level: String = "UG",
    val affiliation: String = "",
    val establishedYear: Long = 1990L,
    val minFeeInr: Long = 0L,
    val maxFeeInr: Long = 0L,
    val rating: Double = 4.0,
    val nirfRank: Long = 0L,
    val hostelAvailable: Boolean = false,
    val medium: String = "English",
    val source: String = "",
    val lastUpdated: String = "",
    val website: String = "",
    val phone: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReviewDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val institutionId: String = "",
    val rating: Long = 5L,
    val course: String = "",
    val year: Long = 2026L,
    val text: String = "",
    val pros: String? = null,
    val cons: String? = null,
    val helpfulCount: Long = 0L,
    val status: String = "APPROVED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReviewReportDoc(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reviewId: String = "",
    val institutionId: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
