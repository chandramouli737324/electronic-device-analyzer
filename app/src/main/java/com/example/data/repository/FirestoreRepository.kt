package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AiAnalysisResult
import com.example.data.model.ComponentCategory
import com.example.data.model.LessonProgressRecord
import com.example.data.model.QuizResultRecord
import com.example.data.model.ScanRecord
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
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

private val VALID_CATEGORIES = setOf(
    "Resistors", "Capacitors", "Inductors", "BJTs", "FETs", "Diodes", "Integrated Circuits", "Unknown"
)

class FirestoreRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to access cloud lab data.")

    fun observeScans(): Flow<List<ScanRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/scans"
        emitAll(
            db.collection("users").document(uid).collection("scans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ScanRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveScan(result: AiAnalysisResult, userNotes: String = ""): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scans"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("scans").document()
            docPath = docRef.path

            val safeCategory = ComponentCategory.fromLabel(result.category)?.label
                ?: if (result.category in VALID_CATEGORIES) result.category else "Unknown"

            val payload = mapOf(
                "userId" to uid,
                "category" to safeCategory,
                "componentName" to result.componentName.ifBlank { "Unknown Component" }.take(120),
                "status" to result.status.name,
                "extractedMarkings" to result.extractedMarkings.take(300),
                "extractedValue" to result.extractedValue.take(120),
                "colorBands" to result.colorBands.joinToString(", ").take(200),
                "toleranceOrRating" to result.toleranceOrRating.take(120),
                "workingPrinciple" to result.workingPrinciple.take(1200),
                "applications" to result.applications.take(800),
                "pinoutNotes" to result.pinoutNotes.take(800),
                "verificationLevel" to result.verificationLevel.name,
                "notes" to userNotes.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateScanNotes(scanId: String, notes: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scans/$scanId"
        return try {
            val uid = requireUserId()
            require(scanId.isNotBlank()) { "Scan ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("scans").document(scanId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "notes" to notes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteScan(scanId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/scans/$scanId"
        return try {
            val uid = requireUserId()
            require(scanId.isNotBlank()) { "Scan ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("scans").document(scanId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeQuizResults(): Flow<List<QuizResultRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/quiz_results"
        emitAll(
            db.collection("users").document(uid).collection("quiz_results")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizResultRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveQuizResult(score: Int, totalQuestions: Int, topic: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/quiz_results"
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(1, 100)
            val safeScore = score.coerceIn(0, safeTotal)
            val docRef = db.collection("users").document(uid).collection("quiz_results").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "score" to safeScore,
                "totalQuestions" to safeTotal,
                "topic" to topic.ifBlank { "Electronics Quiz" }.take(80),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeLessonProgress(): Flow<List<LessonProgressRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/lesson_progress"
        emitAll(
            db.collection("users").document(uid).collection("lesson_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LessonProgressRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setLessonCompleted(lessonId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lesson_progress/$lessonId"
        return try {
            val uid = requireUserId()
            require(lessonId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Invalid lesson ID" }
            val docRef = db.collection("users").document(uid).collection("lesson_progress").document(lessonId)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to lessonId.take(80),
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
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
