package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ScanRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "Unknown",
    val componentName: String = "",
    val status: String = ScanStatus.UNKNOWN.name,
    val extractedMarkings: String = "",
    val extractedValue: String = "",
    val colorBands: String = "",
    val toleranceOrRating: String = "",
    val workingPrinciple: String = "",
    val applications: String = "",
    val pinoutNotes: String = "",
    val verificationLevel: String = VerificationLevel.AI_VISUAL.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val topic: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LessonProgressRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
