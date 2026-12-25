package com.example.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LearningCatalog
import com.example.data.local.ResistorCalculatorEngine
import com.example.data.model.AiAnalysisResult
import com.example.data.model.ChatMessage
import com.example.data.model.ComponentCategory
import com.example.data.model.LessonProgressRecord
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResultRecord
import com.example.data.model.ResistorBandColor
import com.example.data.model.ResistorCalcResult
import com.example.data.model.ScanRecord
import com.example.data.repository.AiVisionRepository
import com.example.data.repository.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

sealed interface ScannerUiState {
    data object Ready : ScannerUiState
    data class Preview(val bitmap: Bitmap) : ScannerUiState
    data class Analyzing(val bitmap: Bitmap, val stepText: String) : ScannerUiState
    data class Result(
        val bitmap: Bitmap,
        val analysis: AiAnalysisResult,
        val isSaving: Boolean = false,
        val savedScanId: String? = null,
        val saveError: String? = null,
    ) : ScannerUiState
    data class Error(val bitmap: Bitmap?, val message: String) : ScannerUiState
}

data class ResistorCalcState(
    val bandCount: Int = 4,
    val band1: ResistorBandColor = ResistorCalculatorEngine.findById("brown"),
    val band2: ResistorBandColor = ResistorCalculatorEngine.findById("black"),
    val band3: ResistorBandColor = ResistorCalculatorEngine.findById("black"),
    val multiplier: ResistorBandColor = ResistorCalculatorEngine.findById("orange"),
    val tolerance: ResistorBandColor = ResistorCalculatorEngine.findById("gold"),
    val tempCoeff: ResistorBandColor = ResistorCalculatorEngine.findById("brown"),
) {
    val result: ResistorCalcResult
        get() = ResistorCalculatorEngine.calculate(
            bandCount = bandCount,
            band1 = band1,
            band2 = band2,
            band3 = band3,
            multiplier = multiplier,
            tolerance = tolerance,
            tempCoeff = if (bandCount == 6) tempCoeff else null,
        )
}

data class QuizState(
    val active: Boolean = false,
    val topic: String = "All Topics",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
    val savingResult: Boolean = false,
)

class MainViewModel(
    private val firestoreRepo: FirestoreRepository,
    private val aiRepo: AiVisionRepository = AiVisionRepository(),
) : ViewModel() {

    val scansState: StateFlow<DataState<List<ScanRecord>>> = firestoreRepo.observeScans()
        .map<List<ScanRecord>, DataState<List<ScanRecord>>> { DataState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataState.Error((fsError ?: error).localizedMessage ?: "Failed to load scan history."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataState.Loading,
        )

    val quizResultsState: StateFlow<DataState<List<QuizResultRecord>>> = firestoreRepo.observeQuizResults()
        .map<List<QuizResultRecord>, DataState<List<QuizResultRecord>>> { DataState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataState.Error((fsError ?: error).localizedMessage ?: "Failed to load quiz results."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataState.Loading,
        )

    val lessonProgressState: StateFlow<DataState<List<LessonProgressRecord>>> = firestoreRepo.observeLessonProgress()
        .map<List<LessonProgressRecord>, DataState<List<LessonProgressRecord>>> { DataState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataState.Error((fsError ?: error).localizedMessage ?: "Failed to load lesson progress."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataState.Loading,
        )

    private val _scannerState = MutableStateFlow<ScannerUiState>(ScannerUiState.Ready)
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    private val _resistorState = MutableStateFlow(ResistorCalcState())
    val resistorState: StateFlow<ResistorCalcState> = _resistorState.asStateFlow()

    private val _libraryCategory = MutableStateFlow<ComponentCategory?>(null)
    val libraryCategory: StateFlow<ComponentCategory?> = _libraryCategory.asStateFlow()

    private val _libraryQuery = MutableStateFlow("")
    val libraryQuery: StateFlow<String> = _libraryQuery.asStateFlow()

    private val _icQuery = MutableStateFlow("")
    val icQuery: StateFlow<String> = _icQuery.asStateFlow()

    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Welcome to ElectroVision AI Tutor. Ask me about resistor color codes, component identification, pinouts, polarity safety, or scan a part to discuss it here.",
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _assistantContext = MutableStateFlow<String?>(null)
    val assistantContext: StateFlow<String?> = _assistantContext.asStateFlow()

    private val _isAssistantTyping = MutableStateFlow(false)
    val isAssistantTyping: StateFlow<Boolean> = _isAssistantTyping.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- Scanner actions ---
    fun setCapturedImage(bitmap: Bitmap) {
        _scannerState.value = ScannerUiState.Preview(bitmap)
    }

    fun resetScanner() {
        _scannerState.value = ScannerUiState.Ready
    }

    fun identifyCurrentImage() {
        val currentBitmap = when (val s = _scannerState.value) {
            is ScannerUiState.Preview -> s.bitmap
            is ScannerUiState.Error -> s.bitmap
            is ScannerUiState.Result -> s.bitmap
            else -> null
        } ?: return

        viewModelScope.launch {
            _scannerState.value = ScannerUiState.Analyzing(
                bitmap = currentBitmap,
                stepText = "Inspecting package, color bands, and printed markings…",
            )
            val outcome = aiRepo.identifyComponent(currentBitmap)
            outcome.fold(
                onSuccess = { analysis ->
                    _scannerState.value = ScannerUiState.Result(
                        bitmap = currentBitmap,
                        analysis = analysis,
                    )
                },
                onFailure = { err ->
                    _scannerState.value = ScannerUiState.Error(
                        bitmap = currentBitmap,
                        message = err.localizedMessage ?: "Component identification failed. Please try again.",
                    )
                },
            )
        }
    }

    fun saveCurrentScanToHistory(notes: String) {
        val current = _scannerState.value as? ScannerUiState.Result ?: return
        if (current.isSaving || current.savedScanId != null) return

        viewModelScope.launch {
            _scannerState.value = current.copy(isSaving = true, saveError = null)
            firestoreRepo.saveScan(current.analysis, notes).fold(
                onSuccess = { id ->
                    _scannerState.value = current.copy(isSaving = false, savedScanId = id)
                    _snackbarMessage.value = "Saved scan to cloud history."
                },
                onFailure = { err ->
                    _scannerState.value = current.copy(
                        isSaving = false,
                        saveError = err.localizedMessage ?: "Failed to save scan.",
                    )
                },
            )
        }
    }

    fun updateScanNotes(scanId: String, notes: String) {
        viewModelScope.launch {
            firestoreRepo.updateScanNotes(scanId, notes).fold(
                onSuccess = { _snackbarMessage.value = "Lab notes updated." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Could not update notes." },
            )
        }
    }

    fun deleteScan(scanId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteScan(scanId).fold(
                onSuccess = { _snackbarMessage.value = "Scan deleted." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Could not delete scan." },
            )
        }
    }

    // --- Library & IC Explorer ---
    fun setLibraryCategory(category: ComponentCategory?) {
        _libraryCategory.value = category
    }

    fun setLibraryQuery(query: String) {
        _libraryQuery.value = query
    }

    fun setIcQuery(query: String) {
        _icQuery.value = query
    }

    // --- Resistor Calculator ---
    fun setBandCount(count: Int) {
        _resistorState.update { state ->
            val defaultTol = if (count >= 5) {
                ResistorCalculatorEngine.findById("brown")
            } else {
                ResistorCalculatorEngine.findById("gold")
            }
            state.copy(bandCount = count, tolerance = defaultTol)
        }
    }

    fun setBand1(color: ResistorBandColor) { _resistorState.update { it.copy(band1 = color) } }
    fun setBand2(color: ResistorBandColor) { _resistorState.update { it.copy(band2 = color) } }
    fun setBand3(color: ResistorBandColor) { _resistorState.update { it.copy(band3 = color) } }
    fun setMultiplier(color: ResistorBandColor) { _resistorState.update { it.copy(multiplier = color) } }
    fun setTolerance(color: ResistorBandColor) { _resistorState.update { it.copy(tolerance = color) } }
    fun setTempCoeff(color: ResistorBandColor) { _resistorState.update { it.copy(tempCoeff = color) } }

    // --- Learning Centre ---
    fun toggleLessonCompleted(lessonId: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            firestoreRepo.setLessonCompleted(lessonId, !currentlyCompleted).fold(
                onSuccess = {
                    _snackbarMessage.value = if (!currentlyCompleted) "Lesson marked complete!" else "Lesson marked incomplete."
                },
                onFailure = {
                    _snackbarMessage.value = it.localizedMessage ?: "Failed to update progress."
                },
            )
        }
    }

    fun startQuiz(topic: String) {
        val pool = if (topic == "All Topics") {
            LearningCatalog.quizzes.shuffled()
        } else {
            LearningCatalog.quizzes.filter { it.topic == topic }.shuffled().ifEmpty {
                LearningCatalog.quizzes.shuffled()
            }
        }
        _quizState.value = QuizState(
            active = true,
            topic = topic,
            questions = pool,
            currentIndex = 0,
            selectedOption = null,
            score = 0,
            finished = false,
        )
    }

    fun selectQuizAnswer(optionIndex: Int) {
        _quizState.update { q ->
            if (q.selectedOption != null || q.finished) q
            else {
                val correct = q.questions.getOrNull(q.currentIndex)?.correctIndex == optionIndex
                q.copy(
                    selectedOption = optionIndex,
                    score = if (correct) q.score + 1 else q.score,
                )
            }
        }
    }

    fun nextQuizQuestion() {
        val current = _quizState.value
        if (current.currentIndex + 1 < current.questions.size) {
            _quizState.update {
                it.copy(currentIndex = it.currentIndex + 1, selectedOption = null)
            }
        } else {
            _quizState.update { it.copy(finished = true, savingResult = true) }
            viewModelScope.launch {
                firestoreRepo.saveQuizResult(
                    score = current.score,
                    totalQuestions = current.questions.size,
                    topic = current.topic,
                ).fold(
                    onSuccess = {
                        _quizState.update { it.copy(savingResult = false) }
                        _snackbarMessage.value = "Quiz score saved!"
                    },
                    onFailure = {
                        _quizState.update { it.copy(savingResult = false) }
                        _snackbarMessage.value = it.localizedMessage ?: "Could not save quiz score."
                    },
                )
            }
        }
    }

    fun exitQuiz() {
        _quizState.value = QuizState()
    }

    // --- AI Learning Assistant ---
    fun attachComponentContext(summary: String?) {
        _assistantContext.value = summary
    }

    fun askAssistant(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isAssistantTyping.value) return

        val historyBefore = _chatMessages.value
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = trimmed)
        val assistantMsgId = UUID.randomUUID().toString()
        _chatMessages.value = historyBefore + userMsg + ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
        )
        _isAssistantTyping.value = true

        viewModelScope.launch {
            val result = aiRepo.askAssistantStream(
                history = historyBefore,
                userQuestion = trimmed,
                contextSummary = _assistantContext.value,
                onDelta = { partial ->
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) msg.copy(text = partial) else msg
                        }
                    }
                },
            )
            result.fold(
                onSuccess = { full ->
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) msg.copy(text = full, isError = false) else msg
                        }
                    }
                },
                onFailure = { err ->
                    _chatMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(
                                    text = err.localizedMessage ?: "AI tutor request failed. Please try again or check the Component Library.",
                                    isError = true,
                                )
                            } else msg
                        }
                    }
                },
            )
            _isAssistantTyping.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "Chat cleared. Ask anything about electronic components, circuit symbols, or scan results.",
            )
        )
    }
}
