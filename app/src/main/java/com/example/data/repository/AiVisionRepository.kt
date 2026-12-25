package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.IcCatalog
import com.example.data.model.AiAnalysisResult
import com.example.data.model.ChatMessage
import com.example.data.model.ScanStatus
import com.example.data.model.VerificationLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiVisionRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val IDENTIFY_SYSTEM_PROMPT = """
You are ElectroVision AI, a careful electronics laboratory computer vision analyzer.
Examine the supplied photo of physical electronic component(s) and return strictly factual JSON matching the schema.

Critical honesty rules:
1. Do NOT invent part numbers, resistor values, voltage ratings, or datasheet specifications you cannot clearly see or verify.
2. Separate visual package identification from readable markings (OCR) and unverified electrical properties.
3. For axial resistors, list exact visible color bands in order ONLY if clearly distinguishable. If lighting obscures a band, report status NEEDS_CLEARER_IMAGE and explain in uncertaintyNotes.
4. For polarized capacitors, diodes, BJTs, FETs, and ICs, transcribe printed markings exactly as seen in extractedMarkings.
5. Set category strictly to one of: Resistors, Capacitors, Inductors, BJTs, FETs, Diodes, Integrated Circuits, Unknown.
6. Set status strictly to one of: IDENTIFIED, PARTIALLY_IDENTIFIED, NEEDS_CLEARER_IMAGE, UNKNOWN.
7. Set verificationLevel strictly to one of: AI_VISUAL, OCR_EXTRACTED, UNVERIFIED.
8. If no electronic component is visible or the image is too blurry/dark, set category="Unknown", status="NEEDS_CLEARER_IMAGE", verificationLevel="UNVERIFIED".
"""

private const val ASSISTANT_SYSTEM_PROMPT = """
You are ElectroVision AI's concise, beginner-friendly electronics tutor.
Explain electronic components, color codes, pinouts, Ohm's law, and practical benchtop safety clearly in plain English.
Never fabricate unverified datasheet URLs or exact ratings for unknown part numbers; tell the user when physical multimeter testing or a manufacturer datasheet is required.
Keep responses structured, practical, and easy to scan on a phone screen.
"""

class AiVisionRepository {
    private val identifySchema = Schema.obj(
        properties = mapOf(
            "category" to Schema.enumeration(
                values = listOf(
                    "Resistors",
                    "Capacitors",
                    "Inductors",
                    "BJTs",
                    "FETs",
                    "Diodes",
                    "Integrated Circuits",
                    "Unknown",
                ),
                description = "Primary component category",
            ),
            "componentName" to Schema.string(description = "Specific component type or part name if readable"),
            "status" to Schema.enumeration(
                values = listOf("IDENTIFIED", "PARTIALLY_IDENTIFIED", "NEEDS_CLEARER_IMAGE", "UNKNOWN"),
                description = "Honest identification status",
            ),
            "extractedMarkings" to Schema.string(description = "Exact text or markings visible on the body, empty if none"),
            "extractedValue" to Schema.string(description = "Calculated resistance/capacitance/inductance ONLY if clearly legible, empty otherwise"),
            "colorBands" to Schema.array(
                items = Schema.string(),
                description = "Resistor color bands in reading order if resistor and clearly visible",
            ),
            "toleranceOrRating" to Schema.string(description = "Visible tolerance or voltage rating, empty if not legible"),
            "workingPrinciple" to Schema.string(description = "Concise explanation of how this component works"),
            "applications" to Schema.string(description = "Common practical electronics applications"),
            "pinoutNotes" to Schema.string(description = "Polarity or pinout guidance without inventing unverified pins"),
            "verificationLevel" to Schema.enumeration(
                values = listOf("AI_VISUAL", "OCR_EXTRACTED", "UNVERIFIED"),
                description = "Source level of the identification",
            ),
            "uncertaintyNotes" to Schema.string(description = "What could not be verified visually and what to check physically"),
        )
    )

    private fun identifyConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = identifySchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun assistantConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryIdentifyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = identifyConfig(ThinkingLevel.LOW),
            systemInstruction = content { text(IDENTIFY_SYSTEM_PROMPT) },
        )
    }

    private val fallbackIdentifyModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = identifyConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content { text(IDENTIFY_SYSTEM_PROMPT) },
        )
    }

    private val primaryAssistantModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = assistantConfig(ThinkingLevel.LOW),
            systemInstruction = content { text(ASSISTANT_SYSTEM_PROMPT) },
        )
    }

    private val fallbackAssistantModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = assistantConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content { text(ASSISTANT_SYSTEM_PROMPT) },
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun identifyComponent(bitmap: Bitmap): Result<AiAnalysisResult> {
        val scaled = scaleBitmapIfNeeded(bitmap, maxDim = 1280)
        return try {
            val prompt = content {
                image(scaled)
                text(
                    "Identify the primary electronic component in this photo. " +
                        "Extract any clearly legible color bands or printed markings. " +
                        "Be honest about uncertainty."
                )
            }

            val jsonString = runWithFallback(primaryIdentifyModel, fallbackIdentifyModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty analysis response."))
            }

            val json = JSONObject(jsonString)
            val bandsJson = json.optJSONArray("colorBands")
            val bands = if (bandsJson != null) {
                (0 until bandsJson.length()).mapNotNull { idx ->
                    bandsJson.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }

            val markings = json.optString("extractedMarkings", "").trim()
            val matchedIc = IcCatalog.findBestMatch(markings)
                ?: IcCatalog.findBestMatch(json.optString("componentName", ""))

            val rawVerification = VerificationLevel.safeParse(json.optString("verificationLevel"))
            val finalVerification = if (matchedIc != null) VerificationLevel.VERIFIED_DB else rawVerification

            val result = AiAnalysisResult(
                category = json.optString("category", "Unknown").ifBlank { "Unknown" },
                componentName = json.optString("componentName", "Unidentified Component")
                    .ifBlank { "Unidentified Component" },
                status = ScanStatus.safeParse(json.optString("status")),
                extractedMarkings = markings,
                extractedValue = json.optString("extractedValue", "").trim(),
                colorBands = bands,
                toleranceOrRating = json.optString("toleranceOrRating", "").trim(),
                workingPrinciple = json.optString("workingPrinciple", "").trim()
                    .ifBlank { matchedIc?.description.orEmpty() },
                applications = json.optString("applications", "").trim()
                    .ifBlank { matchedIc?.applications?.joinToString(", ").orEmpty() },
                pinoutNotes = json.optString("pinoutNotes", "").trim()
                    .ifBlank {
                        matchedIc?.let { ic ->
                            "${ic.packageType} • Supply: ${ic.supplyVoltage} • ${ic.pins.size} pins documented in IC Explorer."
                        }.orEmpty()
                    },
                verificationLevel = finalVerification,
                uncertaintyNotes = json.optString("uncertaintyNotes", "").trim(),
                matchedIcPart = matchedIc?.partNumber,
            )
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Identification timed out after fallback", e)
            Result.failure(IllegalStateException("Analysis timed out. Check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Component identification failed", e)
            Result.failure(e)
        }
    }

    suspend fun askAssistantStream(
        history: List<ChatMessage>,
        userQuestion: String,
        contextSummary: String?,
        onDelta: (String) -> Unit,
    ): Result<String> {
        return try {
            val chatHistory = history
                .filter { !it.isError && it.text.isNotBlank() }
                .takeLast(12)
                .map { msg ->
                    content(if (msg.isUser) "user" else "model") { text(msg.text) }
                }

            val promptText = if (!contextSummary.isNullOrBlank()) {
                "Component context:\n$contextSummary\n\nStudent question: $userQuestion"
            } else {
                userQuestion
            }

            val fullReply = runWithFallback(primaryAssistantModel, fallbackAssistantModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onDelta(accumulated.toString())
                    }
                }
                accumulated.toString()
            }

            if (fullReply.isBlank()) {
                Result.failure(IllegalStateException("Assistant returned an empty reply."))
            } else {
                Result.success(fullReply)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Assistant stream timed out", e)
            Result.failure(IllegalStateException("Response timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Assistant request failed", e)
            Result.failure(e)
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largest = maxOf(width, height)
        if (largest <= maxDim || width <= 0 || height <= 0) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
