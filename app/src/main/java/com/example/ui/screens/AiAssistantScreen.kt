package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AcademicCatalog
import com.example.data.repository.AiExplanationLevel
import com.example.data.repository.AiPracticeQuiz
import com.example.data.repository.AiStudyMode
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.SectionHeader
import com.example.ui.state.AiQuizUiState
import com.example.ui.state.AiUiState
import com.example.ui.state.StudyViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    viewModel: StudyViewModel
) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val quizState by viewModel.aiQuizState.collectAsStateWithLifecycle()
    val prefillMode by viewModel.aiPrefillMode.collectAsStateWithLifecycle()
    val prefillSubject by viewModel.aiPrefillSubject.collectAsStateWithLifecycle()
    val prefillPrompt by viewModel.aiPrefillPrompt.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val availableSubjects = remember(profile) {
        val selected = profile?.selectedSubjects.orEmpty()
        (selected + AcademicCatalog.allSubjects).distinct()
    }

    var selectedMode by remember { mutableStateOf(prefillMode) }
    var selectedSubject by remember { mutableStateOf(prefillSubject) }
    var selectedLevel by remember { mutableStateOf(AiExplanationLevel.STANDARD) }
    var chapterInput by remember { mutableStateOf("") }
    var promptInput by remember { mutableStateOf(prefillPrompt) }
    var copiedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(prefillMode, prefillSubject, prefillPrompt) {
        selectedMode = prefillMode
        if (prefillSubject.isNotBlank()) selectedSubject = prefillSubject
        if (prefillPrompt.isNotBlank()) promptInput = prefillPrompt
    }

    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_companion),
                        contentDescription = "StudyX AI Tutor companion artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xDE1E1B4B),
                                        Color(0x99312E81)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "StudyX AI Tutor",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Concept clarity, NCERT question breakdowns, numerical step-by-step coaching, and AI practice quizzes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        // Academic Verification Disclaimer
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = "Academic disclaimer",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "AI-generated answers may contain mistakes. Verify academic content against NCERT textbooks and official CBSE materials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Mode & Subject Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(title = "Study Mode")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AiStudyMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Text("Subject", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(availableSubjects) { subject ->
                            FilterChip(
                                selected = selectedSubject == subject,
                                onClick = { selectedSubject = subject },
                                label = { Text(subject) }
                            )
                        }
                    }

                    if (selectedMode != AiStudyMode.PRACTICE_QUIZ) {
                        Text("Explanation Depth", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AiExplanationLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = selectedLevel == level,
                                    onClick = { selectedLevel = level },
                                    label = { Text(level.label) },
                                    modifier = Modifier.testTag("ai_level_${level.name.lowercase()}")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = chapterInput,
                        onValueChange = { chapterInput = it },
                        label = { Text("Chapter (optional, e.g., Electrochemistry)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chapter_input")
                    )

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = {
                            Text(
                                when (selectedMode) {
                                    AiStudyMode.PRACTICE_QUIZ -> "Topic focus (e.g., Nernst equation numericals)"
                                    AiStudyMode.NUMERICAL_GUIDE -> "Paste the numerical problem"
                                    AiStudyMode.EXPLAIN_MISTAKE -> "Paste the question & your answer"
                                    else -> "Enter concept, question, or chapter topic"
                                }
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input")
                    )

                    val isBusy = (selectedMode == AiStudyMode.PRACTICE_QUIZ && quizState is AiQuizUiState.Loading) ||
                        (selectedMode != AiStudyMode.PRACTICE_QUIZ &&
                            (aiState is AiUiState.Loading || aiState is AiUiState.Streaming))

                    Button(
                        onClick = {
                            copiedNotice = false
                            if (selectedMode == AiStudyMode.PRACTICE_QUIZ) {
                                viewModel.generateAiPracticeQuiz(
                                    subject = selectedSubject,
                                    chapterName = chapterInput.trim(),
                                    topicHint = promptInput.trim().ifBlank { chapterInput.trim() }
                                )
                            } else {
                                viewModel.askAiTutor(
                                    mode = selectedMode,
                                    subject = selectedSubject,
                                    chapterName = chapterInput.trim(),
                                    level = selectedLevel,
                                    userInput = promptInput.trim()
                                )
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_submit_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (selectedMode == AiStudyMode.PRACTICE_QUIZ) {
                                "Generate AI Practice Quiz"
                            } else {
                                "Ask StudyX AI"
                            }
                        )
                    }
                }
            }
        }

        // Output Section
        if (selectedMode == AiStudyMode.PRACTICE_QUIZ) {
            item {
                when (val qState = quizState) {
                    AiQuizUiState.Idle -> {
                        QuickPromptSuggestions(
                            onSelect = { subj, chap, topic ->
                                selectedSubject = subj
                                chapterInput = chap
                                promptInput = topic
                            }
                        )
                    }
                    AiQuizUiState.Loading -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Generating 4 original CBSE practice MCQs...", style = MaterialTheme.typography.titleSmall)
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    is AiQuizUiState.Error -> {
                        ErrorBannerCard(
                            message = qState.message,
                            onRetry = {
                                viewModel.generateAiPracticeQuiz(
                                    subject = selectedSubject,
                                    chapterName = chapterInput.trim(),
                                    topicHint = promptInput.trim().ifBlank { chapterInput.trim() }
                                )
                            }
                        )
                    }
                    is AiQuizUiState.Success -> {
                        AiPracticeQuizRunnerCard(quiz = qState.quiz)
                    }
                }
            }
        } else {
            item {
                when (val state = aiState) {
                    AiUiState.Idle -> {
                        QuickPromptSuggestions(
                            onSelect = { subj, chap, topic ->
                                selectedSubject = subj
                                chapterInput = chap
                                promptInput = topic
                            }
                        )
                    }
                    AiUiState.Loading -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Preparing NCERT-aligned explanation...", style = MaterialTheme.typography.titleSmall)
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    is AiUiState.Streaming -> {
                        AiTextOutputCard(
                            title = "StudyX AI Tutor (Streaming...)",
                            content = state.text,
                            isStreaming = true,
                            copiedNotice = copiedNotice,
                            onCopy = {
                                clipboard.setText(AnnotatedString(state.text))
                                copiedNotice = true
                            }
                        )
                    }
                    is AiUiState.Success -> {
                        AiTextOutputCard(
                            title = "${selectedMode.label} • $selectedSubject",
                            content = state.text,
                            isStreaming = false,
                            copiedNotice = copiedNotice,
                            onCopy = {
                                clipboard.setText(AnnotatedString(state.text))
                                copiedNotice = true
                            }
                        )
                    }
                    is AiUiState.Error -> {
                        ErrorBannerCard(
                            message = state.message,
                            onRetry = {
                                if (promptInput.isNotBlank()) {
                                    viewModel.askAiTutor(
                                        mode = selectedMode,
                                        subject = selectedSubject,
                                        chapterName = chapterInput.trim(),
                                        level = selectedLevel,
                                        userInput = promptInput.trim()
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickPromptSuggestions(
    onSelect: (subject: String, chapter: String, prompt: String) -> Unit
) {
    val samples = listOf(
        Triple("Physics", "Alternating Current", "Derive impedance and resonance condition in an LCR series circuit."),
        Triple("Chemistry", "Electrochemistry", "Explain Nernst equation with cell potential calculation steps."),
        Triple("Mathematics", "Integrals", "Explain King's property for definite integrals with a solved example."),
        Triple("Physics", "Ray Optics and Optical Instruments", "Derive Lens Maker's formula for a double convex lens.")
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Try a CBSE Class 12 Prompt", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                samples.forEachIndexed { idx, (subj, chap, prompt) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(subj, chap, prompt) }
                            .testTag("ai_suggestion_$idx")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                "$subj • $chap",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(prompt, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTextOutputCard(
    title: String,
    content: String,
    isStreaming: Boolean,
    copiedNotice: Boolean,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_output_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    if (isStreaming) {
                        Text(
                            "Generating response...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else if (copiedNotice) {
                        Text(
                            "Copied to clipboard",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen
                        )
                    }
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("ai_copy_output_button")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy AI response")
                }
            }
            if (isStreaming) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AiPracticeQuizRunnerCard(quiz: AiPracticeQuiz) {
    val selectedOptions = remember(quiz) { mutableStateMapOf<Int, String>() }
    var checked by remember(quiz) { mutableStateOf(false) }

    val score = quiz.questions.indices.count { idx ->
        selectedOptions[idx] == quiz.questions[idx].correctAnswer
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_quiz_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(quiz.topicTitle, style = MaterialTheme.typography.titleMedium)
                    Surface(
                        color = WarningAmber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "AI Practice (Not Official PYQs)",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (checked) {
                    Surface(
                        color = SuccessGreen.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "$score / ${quiz.questions.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = SuccessGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            quiz.questions.forEachIndexed { qIdx, q ->
                val chosen = selectedOptions[qIdx]
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Q${qIdx + 1}. ${q.prompt}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        q.options.forEach { option ->
                            val isSelected = chosen == option
                            val isCorrect = option == q.correctAnswer
                            val borderColor = when {
                                checked && isCorrect -> SuccessGreen
                                checked && isSelected && !isCorrect -> ErrorRose
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !checked) {
                                        selectedOptions[qIdx] = option
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { if (!checked) selectedOptions[qIdx] = option }
                                    )
                                    Text(option, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        if (checked) {
                            val correct = chosen == q.correctAnswer
                            Surface(
                                color = if (correct) SuccessGreen.copy(alpha = 0.12f) else ErrorRose.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        if (correct) "Correct" else "Answer: ${q.correctAnswer}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (correct) SuccessGreen else ErrorRose
                                    )
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!checked) {
                    Button(
                        onClick = { checked = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_quiz_check_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Check Answers")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            selectedOptions.clear()
                            checked = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Retake Quiz")
                    }
                }
            }
        }
    }
}
