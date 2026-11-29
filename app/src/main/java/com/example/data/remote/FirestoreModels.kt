package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val preferredRole: String = "ADMIN",
    val selectedChildId: String = "stu-1",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudAssignment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val gradeLevel: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: String = "",
    val maxPoints: Long = 100L,
    val attachmentName: String = "",
    val sharedBy: String = "",
    val sharedAt: String = "",
    val submissionCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
