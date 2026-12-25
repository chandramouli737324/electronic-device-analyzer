package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LearningCatalog
import com.example.data.model.ChatMessage
import com.example.data.model.LessonProgressRecord
import com.example.data.model.QuizResultRecord
import com.example.ui.DataState
import com.example.ui.QuizState
import com.example.ui.components.CircuitSymbolCanvas
import com.example.ui.components.GlassLabCard
import com.example.ui.components.LocalLabImage
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceElevated
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenContainer
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

enum class LearnTab(val label: String) {
    LESSONS("Lessons"),
    QUIZ("Quiz"),
    AI_TUTOR("AI Tutor"),
}

@Composable
fun LearnScreen(
    activeTab: LearnTab,
    onSelectTab: (LearnTab) -> Unit,
    lessonProgressState: DataState<List<LessonProgressRecord>>,
    onToggleLesson: (String, Boolean) -> Unit,
    quizState: QuizState,
    quizResultsState: DataState<List<QuizResultRecord>>,
    onStartQuiz: (String) -> Unit,
    onSelectQuizAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
    chatMessages: List<ChatMessage>,
    assistantContext: String?,
    isAssistantTyping: Boolean,
    onClearContext: () -> Unit,
    onAskAssistant: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Text(
                text = "Learning Centre",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Lessons, quizzes & streaming AI electronics tutor",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Spacer(Modifier.height(10.dp))
        PrimaryTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = LabBgDeep,
            contentColor = ElectricCyan,
        ) {
            LearnTab.entries.forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("learn_tab_${tab.name.lowercase()}"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            val icon = when (tab) {
                                LearnTab.LESSONS -> Icons.Outlined.MenuBook
                                LearnTab.QUIZ -> Icons.Outlined.Quiz
                                LearnTab.AI_TUTOR -> Icons.Outlined.AutoAwesome
                            }
                            Icon(icon, null, modifier = Modifier.size(16.dp))
                            Text(tab.label, maxLines = 1)
                        }
                    },
                )
            }
        }

        when (activeTab) {
            LearnTab.LESSONS -> LessonsTab(
                lessonProgressState = lessonProgressState,
                onToggleLesson = onToggleLesson,
            )
            LearnTab.QUIZ -> QuizTab(
                quizState = quizState,
                quizResultsState = quizResultsState,
                onStartQuiz = onStartQuiz,
                onSelectAnswer = onSelectQuizAnswer,
                onNextQuestion = onNextQuestion,
                onExitQuiz = onExitQuiz,
            )
            LearnTab.AI_TUTOR -> AiTutorTab(
                messages = chatMessages,
                contextSummary = assistantContext,
                isTyping = isAssistantTyping,
                onClearContext = onClearContext,
                onSend = onAskAssistant,
                onClearChat = onClearChat,
                onOpenLibrary = onOpenLibrary,
            )
        }
    }
}

@Composable
private fun LessonsTab(
    lessonProgressState: DataState<List<LessonProgressRecord>>,
    onToggleLesson: (String, Boolean) -> Unit,
) {
    val completedSet = remember(lessonProgressState) {
        (lessonProgressState as? DataState.Success)?.data
            ?.filter { it.completed }
            ?.map { it.lessonId }
            ?.toSet()
            .orEmpty()
    }
    var expandedId by remember { mutableStateOf<String?>(LearningCatalog.lessons.firstOrNull()?.id) }
    val progress = if (LearningCatalog.lessons.isEmpty()) 0f
    else completedSet.size.toFloat() / LearningCatalog.lessons.size.toFloat()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(18.dp)),
            ) {
                LocalLabImage(
                    resId = R.drawable.img_learning_banner,
                    contentDescription = stringResource(R.string.cd_learning_banner),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, LabBgDeep.copy(alpha = 0.88f))
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                ) {
                    Text(
                        text = "${completedSet.size} of ${LearningCatalog.lessons.size} lessons completed",
                        style = MaterialTheme.typography.titleSmall,
                        color = ElectricCyan,
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = ElectricCyan,
                        trackColor = LabSurfaceElevated,
                    )
                }
            }
        }

        items(LearningCatalog.lessons, key = { it.id }) { lesson ->
            val isDone = lesson.id in completedSet
            val isExpanded = expandedId == lesson.id
            GlassLabCard(
                borderColor = if (isDone) StatusGreen.copy(alpha = 0.45f) else LabOutline,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedId = if (isExpanded) null else lesson.id },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircuitSymbolCanvas(lesson.symbolKey, tint = if (isDone) StatusGreen else ElectricCyan, modifier = Modifier.size(38.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${lesson.categoryTag.uppercase()} • ${lesson.readMinutes} MIN", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(lesson.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(
                        onClick = { onToggleLesson(lesson.id, isDone) },
                        modifier = Modifier.testTag("lesson_toggle_${lesson.id}"),
                    ) {
                        Icon(
                            if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (isDone) "Mark incomplete" else "Mark complete",
                            tint = if (isDone) StatusGreen else TextMuted,
                        )
                    }
                    Icon(
                        if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = TextSecondary,
                    )
                }
                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        lesson.keyPoints.forEach { pt ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("•", color = ElectricCyan)
                                Text(pt, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LabBgDeep,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f)),
                        ) {
                            Text(
                                text = "Example: ${lesson.practicalExample}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizTab(
    quizState: QuizState,
    quizResultsState: DataState<List<QuizResultRecord>>,
    onStartQuiz: (String) -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit,
) {
    val topics = listOf("All Topics", "Resistor Color Codes", "Component Markings", "Polarity & Identification", "IC Numbers")
    val pastScores = (quizResultsState as? DataState.Success)?.data.orEmpty()

    if (!quizState.active) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassLabCard(borderColor = ElectricCyan.copy(alpha = 0.35f)) {
                    Text("Test Your Benchtop Knowledge", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Practice reading resistor bands, capacitor codes, polarity markings, and classic IC numbers. Scores sync automatically to your cloud profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
            items(topics) { topic ->
                val count = if (topic == "All Topics") LearningCatalog.quizzes.size
                else LearningCatalog.quizzes.count { it.topic == topic }
                GlassLabCard(
                    onClick = { onStartQuiz(topic) },
                    modifier = Modifier.testTag("start_quiz_${topic.lowercase().replace(" ", "_")}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(topic, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("$count questions", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                        Text("Start →", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                    }
                }
            }

            if (pastScores.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Recent Quiz Scores", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                items(pastScores.take(5), key = { it.id }) { record ->
                    val pct = ((record.score.toFloat() / record.totalQuestions.coerceAtLeast(1)) * 100).toInt()
                    GlassLabCard(containerColor = LabSurface) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(record.topic, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("${record.score} / ${record.totalQuestions} correct", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(
                                "$pct%",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (pct >= 70) StatusGreen else ElectricCyan,
                            )
                        }
                    }
                }
            }
        }
    } else if (quizState.finished) {
        val pct = ((quizState.score.toFloat() / quizState.questions.size.coerceAtLeast(1)) * 100).toInt()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            GlassLabCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricCyan.copy(alpha = 0.5f),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Quiz Complete", style = MaterialTheme.typography.headlineMedium, color = ElectricCyan)
                    Text("$pct%", style = MaterialTheme.typography.displayLarge, color = StatusGreen)
                    Text(
                        "${quizState.score} of ${quizState.questions.size} answered correctly • ${quizState.topic}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    if (quizState.savingResult) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ElectricCyan, strokeWidth = 2.dp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = onExitQuiz,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = LabBgDeep),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Back to Quizzes")
                    }
                }
            }
        }
    } else {
        val q = quizState.questions[quizState.currentIndex]
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Question ${quizState.currentIndex + 1} / ${quizState.questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan,
                )
                OutlinedButton(onClick = onExitQuiz, shape = RoundedCornerShape(10.dp)) {
                    Text("Exit")
                }
            }
            LinearProgressIndicator(
                progress = { (quizState.currentIndex + 1).toFloat() / quizState.questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = ElectricCyan,
                trackColor = LabSurfaceElevated,
            )
            GlassLabCard(borderColor = ElectricCyan.copy(alpha = 0.35f)) {
                if (q.visualTag != null) {
                    Surface(shape = RoundedCornerShape(6.dp), color = CyanContainer) {
                        Text(
                            q.visualTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Text(q.prompt, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            }

            q.options.forEachIndexed { idx, opt ->
                val isSelected = quizState.selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val revealed = quizState.selectedOption != null
                val borderColor = when {
                    revealed && isCorrect -> StatusGreen
                    revealed && isSelected && !isCorrect -> StatusRed
                    else -> LabOutline
                }
                val bg = when {
                    revealed && isCorrect -> StatusGreenContainer.copy(alpha = 0.65f)
                    revealed && isSelected && !isCorrect -> StatusRedContainer.copy(alpha = 0.65f)
                    else -> LabSurface
                }
                GlassLabCard(
                    onClick = if (!revealed) ({ onSelectAnswer(idx) }) else null,
                    containerColor = bg,
                    borderColor = borderColor,
                ) {
                    Text(opt, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            if (quizState.selectedOption != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LabSurfaceElevated,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                ) {
                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(12.dp))
                }
                Button(
                    onClick = onNextQuestion,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = LabBgDeep),
                ) {
                    Text(if (quizState.currentIndex + 1 < quizState.questions.size) "Next Question" else "Finish & Save Score")
                }
            }
        }
    }
}

@Composable
private fun AiTutorTab(
    messages: List<ChatMessage>,
    contextSummary: String?,
    isTyping: Boolean,
    onClearContext: () -> Unit,
    onSend: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val starterPrompts = listOf(
        "How do I tell NPN vs PNP?",
        "Why is 0.1 µF used on IC pins?",
        "Explain 4.7 kΩ resistor bands",
        "How does an NE555 timer work?",
    )

    Column(modifier = Modifier.fillMaxSize()) {
        if (!contextSummary.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = CyanContainer,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Discussing: $contextSummary",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                    )
                    IconButton(onClick = onClearContext) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear context", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(starterPrompts) { prompt ->
                SuggestionChip(
                    onClick = { onSend(prompt) },
                    enabled = !isTyping,
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 16.dp,
                        ),
                        color = when {
                            msg.isUser -> ElectricCyan.copy(alpha = 0.20f)
                            msg.isError -> StatusRedContainer
                            else -> LabSurfaceElevated
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                msg.isUser -> ElectricCyan.copy(alpha = 0.55f)
                                msg.isError -> StatusRed.copy(alpha = 0.5f)
                                else -> LabOutline
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(0.86f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (msg.text.isEmpty() && isTyping && !msg.isUser) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = ElectricCyan, strokeWidth = 2.dp)
                                    Text("Thinking…", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isError) StatusRed else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (msg.isError) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Browse verified Component Library →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    modifier = Modifier.clickable(onClick = onOpenLibrary),
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LabSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onClearChat) {
                Icon(Icons.Outlined.DeleteSweep, contentDescription = "Clear chat", tint = TextMuted)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask about any component…", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = LabBgDeep,
                    unfocusedContainerColor = LabBgDeep,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = LabOutline,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_tutor_input"),
            )
            IconButton(
                onClick = {
                    val q = input.trim()
                    if (q.isNotEmpty()) {
                        input = ""
                        onSend(q)
                    }
                },
                enabled = !isTyping && input.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (input.isNotBlank() && !isTyping) ElectricCyan else LabSurfaceElevated)
                    .testTag("ai_tutor_send_button"),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.Send,
                    contentDescription = "Send question",
                    tint = if (input.isNotBlank() && !isTyping) LabBgDeep else TextMuted,
                )
            }
        }
    }
}
