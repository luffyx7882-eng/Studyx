package com.example.data.repository

import android.util.Log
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiStudyRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val COOLDOWN_MS = 3_000L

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

enum class AiExplanationLevel(val label: String) {
    SIMPLE("Simple"),
    STANDARD("Standard"),
    DETAILED("Detailed")
}

enum class AiStudyMode(val label: String) {
    EXPLAIN_CONCEPT("Explain Concept"),
    SOLVE_QUESTION("Explain Question"),
    CHAPTER_SUMMARY("Chapter Summary"),
    PRACTICE_QUIZ("Practice Quiz"),
    EXPLAIN_MISTAKE("Explain Mistake"),
    NUMERICAL_GUIDE("Numerical Steps")
}

data class AiGeneratedQuestion(
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String
)

data class AiPracticeQuiz(
    val topicTitle: String,
    val questions: List<AiGeneratedQuestion>
)

sealed interface AiStreamChunk {
    data class Delta(val accumulatedText: String) : AiStreamChunk
    data class Completed(val fullText: String) : AiStreamChunk
}

class AiStudyRepository {

    private var lastRequestTimestampMs: Long = 0L

    private val academicSystemInstruction = content {
        text(
            "You are StudyX AI Tutor for CBSE Class 12 students. Provide clear, accurate, NCERT-aligned explanations. " +
                "Never claim your generated practice questions are official CBSE board exam PYQs. " +
                "Keep formatting clean with clear steps and readable equations."
        )
    }

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = academicSystemInstruction
        )

    private val primaryTextModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string(description = "Title of the practice quiz"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Question prompt"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 MCQ options"
                        ),
                        "correctAnswer" to Schema.string(description = "Exact text of the correct option"),
                        "explanation" to Schema.string(description = "Concise CBSE explanation")
                    )
                ),
                description = "List of 4 CBSE Class 12 practice MCQs"
            )
        )
    )

    private fun createQuizConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createQuizConfig(ThinkingLevel.LOW),
            systemInstruction = academicSystemInstruction
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createQuizConfig(ThinkingLevel.MINIMAL),
            systemInstruction = academicSystemInstruction
        )
    }

    private fun enforceRateLimitAndValidate(input: String) {
        val now = System.currentTimeMillis()
        if (now - lastRequestTimestampMs < COOLDOWN_MS) {
            throw IllegalStateException("Please wait a moment before sending another AI request.")
        }
        require(input.trim().isNotEmpty()) { "Please enter a topic or question first." }
        require(input.length <= 1500) { "Input is too long (max 1500 characters)." }
        lastRequestTimestampMs = now
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamStudyHelp(
        mode: AiStudyMode,
        subject: String,
        chapterName: String,
        level: AiExplanationLevel,
        userInput: String
    ): Flow<AiStreamChunk> = flow {
        enforceRateLimitAndValidate(userInput)
        val prompt = buildPrompt(mode, subject, chapterName, level, userInput.trim())
        val finalText = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(AiStreamChunk.Delta(buffer.toString()))
                }
            }
            buffer.toString()
        }
        if (finalText.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
        emit(AiStreamChunk.Completed(finalText))
    }

    suspend fun generatePracticeQuiz(
        subject: String,
        chapterName: String,
        topicHint: String
    ): AiPracticeQuiz {
        enforceRateLimitAndValidate(topicHint.ifBlank { chapterName })
        val prompt = """
            Generate 4 original CBSE Class 12 multiple-choice practice questions for:
            Subject: $subject
            Chapter: ${chapterName.ifBlank { "General Syllabus" }}
            Focus: ${topicHint.ifBlank { "Key NCERT concepts and numericals" }}
            Provide 4 distinct options per question, exact correctAnswer matching one option, and a brief NCERT explanation.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Quiz generator returned an empty response.")
        }

        val root = JSONObject(jsonString)
        val title = root.optString("topicTitle", "$subject Practice Quiz")
        val qArr = root.getJSONArray("questions")
        val parsed = (0 until qArr.length()).map { idx ->
            val qObj = qArr.getJSONObject(idx)
            val optsArr = qObj.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { oIdx -> optsArr.getString(oIdx) }
            AiGeneratedQuestion(
                prompt = qObj.getString("prompt"),
                options = opts,
                correctAnswer = qObj.getString("correctAnswer"),
                explanation = qObj.getString("explanation")
            )
        }
        return AiPracticeQuiz(topicTitle = title, questions = parsed)
    }

    private fun buildPrompt(
        mode: AiStudyMode,
        subject: String,
        chapterName: String,
        level: AiExplanationLevel,
        input: String
    ): String {
        val levelDirective = when (level) {
            AiExplanationLevel.SIMPLE -> "Explain in very simple, beginner-friendly language using an everyday analogy."
            AiExplanationLevel.STANDARD -> "Explain at standard CBSE Class 12 board exam depth with key definitions and formulas."
            AiExplanationLevel.DETAILED -> "Give a thorough, board-exam ready explanation including derivations, edge cases, and common pitfalls."
        }
        val chapterContext = if (chapterName.isNotBlank()) "Chapter: $chapterName" else "General Class 12"
        return when (mode) {
            AiStudyMode.EXPLAIN_CONCEPT ->
                "Subject: $subject ($chapterContext)\n$levelDirective\nConcept to explain:\n$input"
            AiStudyMode.SOLVE_QUESTION ->
                "Subject: $subject ($chapterContext)\n$levelDirective\nSolve and explain this question step-by-step:\n$input"
            AiStudyMode.CHAPTER_SUMMARY ->
                "Subject: $subject ($chapterContext)\n$levelDirective\nCreate a structured revision summary covering key concepts, important formulas/reactions, and high-yield exam pointers for:\n$input"
            AiStudyMode.EXPLAIN_MISTAKE ->
                "Subject: $subject ($chapterContext)\n$levelDirective\nIdentify the misconception and explain why the student's answer was wrong vs the right answer:\n$input"
            AiStudyMode.NUMERICAL_GUIDE ->
                "Subject: $subject ($chapterContext)\n$levelDirective\nProvide step-by-step numerical solving guidance (Given, Formula, Substitution, Units, Final Answer):\n$input"
            AiStudyMode.PRACTICE_QUIZ ->
                "Subject: $subject ($chapterContext)\n$input"
        }
    }
}
