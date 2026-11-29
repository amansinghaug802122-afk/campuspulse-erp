package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.model.AssignmentItem
import com.example.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CampusCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireSignedInUid(expectedUserId: String): String {
        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(currentUid == expectedUserId) {
            "Signed-in user changed; refusing cross-user Firestore operation."
        }
        return currentUid
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        if (userId.isBlank()) return flowOf(null)
        val path = "users/$userId"
        return db.collection("users")
            .document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    suspend fun syncSignedInUser(
        userId: String,
        displayName: String,
        email: String,
        photoUrl: String?,
        defaultRole: UserRole = UserRole.ADMIN,
        defaultChildId: String = "stu-1",
    ): Result<UserProfile> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            require(uid.isNotBlank() && uid.length <= 128) { "Invalid user ID" }
            val safeName = displayName.trim().ifEmpty { "CampusPulse Member" }.take(100)
            val safeEmail = email.trim().ifEmpty { "$uid@campuspulse.local" }.take(200)
            val safePhoto = photoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val safeChild = defaultChildId.trim().ifEmpty { "stu-1" }.take(64)

            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()

            if (!existingSnap.exists()) {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "preferredRole" to defaultRole.name,
                    "selectedChildId" to safeChild,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safePhoto != null) {
                    createPayload["photoUrl"] = safePhoto
                }
                docRef.set(createPayload).await()
                Result.success(
                    UserProfile(
                        id = uid,
                        userId = uid,
                        displayName = safeName,
                        email = safeEmail,
                        photoUrl = safePhoto,
                        preferredRole = defaultRole.name,
                        selectedChildId = safeChild,
                    )
                )
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safePhoto != null) {
                    updates["photoUrl"] = safePhoto
                }
                docRef.update(updates).await()
                val loaded = existingSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                Result.success(
                    loaded?.copy(
                        displayName = safeName,
                        email = safeEmail,
                        photoUrl = safePhoto ?: loaded.photoUrl,
                    ) ?: UserProfile(
                        id = uid,
                        userId = uid,
                        displayName = safeName,
                        email = safeEmail,
                        photoUrl = safePhoto,
                        preferredRole = defaultRole.name,
                        selectedChildId = safeChild,
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        userId: String,
        preferredRole: UserRole,
        selectedChildId: String,
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            val safeChild = selectedChildId.trim().ifEmpty { "stu-1" }.take(64)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "preferredRole" to preferredRole.name,
                        "selectedChildId" to safeChild,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAssignments(userId: String): Flow<List<CloudAssignment>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/assignments"
        return db.collection("users")
            .document(userId)
            .collection("assignments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CloudAssignment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun upsertAssignment(userId: String, assignment: AssignmentItem): Result<Unit> {
        val safeDocId = assignment.id
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(128)
            .ifBlank { "asg-${System.currentTimeMillis()}" }
        val docPath = "users/$userId/assignments/$safeDocId"

        return try {
            val uid = requireSignedInUid(userId)
            val safeCourseId = assignment.courseId.trim().ifEmpty { "crs-general" }.take(64)
            val safeGradeLevel = assignment.gradeLevel.trim().ifEmpty { "Grade 10-A" }.take(64)
            val safeTitle = assignment.title.trim().ifEmpty { "Untitled Assignment" }.take(160)
            val safeDescription = assignment.description.trim().take(2000)
            val safeDueDate = assignment.dueDate.trim().ifEmpty { "Dec 05, 2026" }.take(64)
            val safeMaxPoints = assignment.maxPoints.coerceIn(5, 500).toLong()
            val safeAttachment = assignment.attachmentName.trim().take(200)
            val safeSharedBy = assignment.sharedBy.trim().ifEmpty { "Faculty" }.take(100)
            val safeSharedAt = assignment.sharedAt.trim().ifEmpty { "Nov 28, 2026" }.take(64)
            val safeSubmissionCount = assignment.submissions.size.coerceIn(0, 1000).toLong()

            val docRef = db.collection("users")
                .document(uid)
                .collection("assignments")
                .document(safeDocId)

            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "courseId" to safeCourseId,
                    "gradeLevel" to safeGradeLevel,
                    "title" to safeTitle,
                    "description" to safeDescription,
                    "dueDate" to safeDueDate,
                    "maxPoints" to safeMaxPoints,
                    "sharedBy" to safeSharedBy,
                    "sharedAt" to safeSharedAt,
                    "submissionCount" to safeSubmissionCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safeAttachment.isNotEmpty()) {
                    createPayload["attachmentName"] = safeAttachment
                }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "courseId" to safeCourseId,
                    "gradeLevel" to safeGradeLevel,
                    "title" to safeTitle,
                    "description" to safeDescription,
                    "dueDate" to safeDueDate,
                    "maxPoints" to safeMaxPoints,
                    "submissionCount" to safeSubmissionCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (safeAttachment.isNotEmpty()) {
                    updatePayload["attachmentName"] = safeAttachment
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
