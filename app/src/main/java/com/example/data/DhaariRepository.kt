package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class DhaariRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth?,
    private val localCache: LocalCacheStore
) {
    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException("Firebase is not configured in this build.")

    private fun requireUserId(): String =
        auth?.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun unwrapFirestoreFlowError(error: Throwable, uid: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth?.currentUser?.uid == uid) {
            handleFirestoreError(toLog, op, path)
        }
    }

    suspend fun ensureRemoteUserProfile(localState: LocalStudentState): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val ref = firestore.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val doc = UserProfileDoc(
                    userId = uid,
                    name = localState.name.ifBlank { auth?.currentUser?.displayName ?: "Student" },
                    board = localState.board,
                    goal = localState.goal,
                    language = localState.language,
                    themeMode = localState.themeMode,
                    bookmarkedPathIds = localState.bookmarkedPathIds.toList(),
                    completedSkillIds = localState.completedSkillIds.toList(),
                    preparingExamIds = localState.preparingExamIds.toList(),
                    shortlistedCollegeIds = localState.shortlistedCollegeIds.toList(),
                    checkedDocIds = localState.checkedDocIds.toList(),
                    streakDays = localState.streakDays.toLong(),
                    lastActiveDate = localState.lastActiveDate
                )
                ref.set(doc.toCreateMap(uid)).await()
                // Also migrate any local guest goals into Firestore subcollection
                localState.goals.forEach { goal ->
                    val safeGoalId = goal.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
                        .ifBlank { UUID.randomUUID().toString() }
                    firestore.collection("users").document(uid).collection("goals").document(safeGoalId)
                        .set(
                            mapOf(
                                "userId" to uid,
                                "title" to goal.title.take(160),
                                "category" to goal.category,
                                "dueDate" to goal.dueDate.take(32),
                                "completed" to goal.completed,
                                "reminderEnabled" to goal.reminderEnabled,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfileDoc?> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            firestore.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapFirestoreFlowError(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeGoals(uid: String): Flow<List<PlannerGoalDoc>> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/goals"
        emitAll(
            firestore.collection("users").document(uid).collection("goals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PlannerGoalDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapFirestoreFlowError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun updateUserFields(fields: Map<String, Any>): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val ref = firestore.collection("users").document(uid)
            path = ref.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertGoal(goal: LocalGoalItem): Result<Unit> {
        var path = "users/unauthenticated/goals"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val safeId = goal.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val ref = firestore.collection("users").document(uid).collection("goals").document(safeId)
            path = ref.path
            val existingSnap = ref.get().await()
            if (existingSnap.exists()) {
                ref.update(
                    mapOf(
                        "title" to goal.title.take(160),
                        "category" to goal.category,
                        "dueDate" to goal.dueDate.take(32),
                        "completed" to goal.completed,
                        "reminderEnabled" to goal.reminderEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "title" to goal.title.take(160),
                        "category" to goal.category,
                        "dueDate" to goal.dueDate.take(32),
                        "completed" to goal.completed,
                        "reminderEnabled" to goal.reminderEnabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        var path = "users/unauthenticated/goals/$goalId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val safeId = goalId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val ref = firestore.collection("users").document(uid).collection("goals").document(safeId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeInstitutionOverrides(uid: String): Flow<List<InstitutionFirestoreDoc>> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "institutions"
        emitAll(
            firestore.collection("institutions")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(InstitutionFirestoreDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapFirestoreFlowError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeApprovedReviews(uid: String, institutionId: String): Flow<List<ReviewDoc>> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "reviews"
        emitAll(
            firestore.collection("reviews")
                .whereEqualTo("institutionId", institutionId)
                .whereEqualTo("status", "APPROVED")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReviewDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapFirestoreFlowError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllReviewsForAdmin(uid: String): Flow<List<ReviewDoc>> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "reviews"
        emitAll(
            firestore.collection("reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReviewDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapFirestoreFlowError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeReportsForAdmin(uid: String): Flow<List<ReviewReportDoc>> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "review_reports"
        emitAll(
            firestore.collection("review_reports")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReviewReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapFirestoreFlowError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun submitReview(
        institutionId: String,
        authorName: String,
        rating: Int,
        course: String,
        year: Int,
        text: String,
        pros: String?,
        cons: String?
    ): Result<Unit> {
        var path = "reviews"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            require(text.trim().length >= 5) { "Review text must be at least 5 characters." }
            val revId = "rev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val ref = firestore.collection("reviews").document(revId)
            path = ref.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "authorName" to authorName.trim().ifBlank { "Student" }.take(80),
                "institutionId" to institutionId,
                "rating" to rating.coerceIn(1, 5),
                "course" to course.trim().ifBlank { "General" }.take(100),
                "year" to year.coerceIn(1990, 2035),
                "text" to text.trim().take(1000),
                "helpfulCount" to 0,
                "status" to "APPROVED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!pros.isNullOrBlank()) payload["pros"] = pros.trim().take(300)
            if (!cons.isNullOrBlank()) payload["cons"] = cons.trim().take(300)
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reportReview(reviewId: String, institutionId: String, reason: String): Result<Unit> {
        var path = "review_reports"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val repId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val ref = firestore.collection("review_reports").document(repId)
            path = ref.path
            ref.set(
                mapOf(
                    "reporterId" to uid,
                    "reviewId" to reviewId,
                    "institutionId" to institutionId,
                    "reason" to reason.trim().ifBlank { "Flagged for moderation" }.take(300),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(): Boolean {
        val firestore = db ?: return false
        val user = auth?.currentUser ?: return false
        if (user.isEmailVerified && user.email == "uniqueprince0002@gmail.com") return true
        return try {
            firestore.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun seedSampleInstitutionsAsAdmin(institutions: List<Institution>): Result<Int> {
        var path = "institutions"
        return try {
            val firestore = requireDb()
            requireUserId()
            var count = 0
            institutions.forEach { inst ->
                val ref = firestore.collection("institutions").document(inst.id)
                path = ref.path
                ref.set(
                    mapOf(
                        "name" to inst.name.take(200),
                        "state" to inst.state.take(80),
                        "district" to inst.district.take(80),
                        "city" to inst.city.take(80),
                        "type" to inst.type.name,
                        "level" to (inst.levels.firstOrNull()?.name ?: "UG"),
                        "affiliation" to inst.boardOrAffiliation.take(120),
                        "establishedYear" to inst.establishedYear,
                        "minFeeInr" to inst.minFeeInr,
                        "maxFeeInr" to inst.maxFeeInr,
                        "rating" to inst.rating,
                        "nirfRank" to inst.nirfRank,
                        "hostelAvailable" to inst.hostelAvailable,
                        "medium" to inst.medium.take(80),
                        "source" to inst.source.take(120),
                        "lastUpdated" to inst.lastUpdated.take(40),
                        "website" to inst.website.take(300),
                        "phone" to inst.phone.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                count++
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateInstitutionAsAdmin(
        institutionId: String,
        minFeeInr: Int,
        maxFeeInr: Int,
        source: String,
        lastUpdated: String
    ): Result<Unit> {
        val path = "institutions/$institutionId"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("institutions").document(institutionId).update(
                mapOf(
                    "minFeeInr" to minFeeInr.coerceAtLeast(0),
                    "maxFeeInr" to maxFeeInr.coerceAtLeast(minFeeInr),
                    "source" to source.trim().take(120),
                    "lastUpdated" to lastUpdated.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun moderateReviewAsAdmin(reviewId: String, status: String): Result<Unit> {
        val path = "reviews/$reviewId"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("reviews").document(reviewId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
