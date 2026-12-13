package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.NotificationPreferences
import com.example.core.PomodoroPersistedState
import com.example.core.PreferencesManager
import com.example.data.model.ChapterDifficulty
import com.example.data.model.ChapterProgress
import com.example.data.model.ChapterStatus
import com.example.data.model.CustomQuestion
import com.example.data.model.DisplayFormula
import com.example.data.model.DisplayQuestion
import com.example.data.model.FormulaItem
import com.example.data.model.HabitDefinition
import com.example.data.model.HabitLog
import com.example.data.model.MistakeEntry
import com.example.data.model.PdfDocument
import com.example.data.model.PomodoroSession
import com.example.data.model.QuestionState
import com.example.data.model.SessionStatus
import com.example.data.model.StudyNote
import com.example.data.model.StudySession
import com.example.data.model.TestAttempt
import com.example.data.model.UserProfile
import com.example.data.repository.AiExplanationLevel
import com.example.data.repository.AiStreamChunk
import com.example.data.repository.AiStudyMode
import com.example.data.repository.AiStudyRepository
import com.example.data.repository.StudyRepository
import com.example.ui.theme.ThemePreference
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "StudyViewModel"
private const val STOP_TIMEOUT_MS = 5000L

class StudyViewModel(
    private val repository: StudyRepository,
    private val aiRepository: AiStudyRepository,
    private val preferencesManager: PreferencesManager,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing Firestore stream", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync data"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), initial)

    private fun <T> Flow<List<T>>.toSafeListFlow(): StateFlow<List<T>> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error in list flow", firestoreError ?: error)
            emit(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow()

    val savedChapters: StateFlow<List<ChapterProgress>> =
        repository.observeChapters(currentUserId).toSafeListFlow()

    val customQuestions: StateFlow<List<CustomQuestion>> =
        repository.observeCustomQuestions(currentUserId).toSafeListFlow()

    val questionStates: StateFlow<List<QuestionState>> =
        repository.observeQuestionStates(currentUserId).toSafeListFlow()

    val testAttempts: StateFlow<List<TestAttempt>> =
        repository.observeTestAttempts(currentUserId).toSafeListFlow()

    val mistakes: StateFlow<List<MistakeEntry>> =
        repository.observeMistakes(currentUserId).toSafeListFlow()

    val studySessions: StateFlow<List<StudySession>> =
        repository.observeStudySessions(currentUserId).toSafeListFlow()

    val habits: StateFlow<List<HabitDefinition>> =
        repository.observeHabits(currentUserId).toSafeListFlow()

    val habitLogs: StateFlow<List<HabitLog>> =
        repository.observeHabitLogs(currentUserId).toSafeListFlow()

    val pomodoroSessions: StateFlow<List<PomodoroSession>> =
        repository.observePomodoroSessions(currentUserId).toSafeListFlow()

    val userFormulas: StateFlow<List<FormulaItem>> =
        repository.observeFormulas(currentUserId).toSafeListFlow()

    val notes: StateFlow<List<StudyNote>> =
        repository.observeNotes(currentUserId).toSafeListFlow()

    val pdfDocs: StateFlow<List<PdfDocument>> =
        repository.observePdfDocs(currentUserId).toSafeListFlow()

    val themePreference: StateFlow<ThemePreference> =
        preferencesManager.themePreference.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ThemePreference.SYSTEM
        )

    val notificationPreferences: StateFlow<NotificationPreferences> =
        preferencesManager.notificationPreferences.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), NotificationPreferences()
        )

    val mergedChapters: StateFlow<List<MergedChapter>> =
        combine(profileState, savedChapters) { pState, chs ->
            val profile = (pState as? UiState.Success)?.data
            StudyDomainLogic.mergeChapters(profile, chs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val displayQuestions: StateFlow<List<DisplayQuestion>> =
        combine(customQuestions, questionStates) { cqs, states ->
            StudyDomainLogic.mergeQuestions(cqs, states)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val displayFormulas: StateFlow<List<DisplayFormula>> =
        userFormulas.map { StudyDomainLogic.mergeFormulas(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> =
        combine(
            profileState,
            mergedChapters,
            studySessions,
            pomodoroSessions,
            combine(habits, habitLogs) { h, l -> h to l }
        ) { pState, chs, sessions, pomos, habitsPair ->
            StudyDomainLogic.computeDashboardMetrics(
                profile = (pState as? UiState.Success)?.data,
                chapters = chs,
                studySessions = sessions,
                pomodoroSessions = pomos,
                habits = habitsPair.first,
                habitLogs = habitsPair.second
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            DashboardMetrics(75, 0, 0, 240, 0, emptyList(), 0, 0, 0, emptyList(), emptyList())
        )

    val analyticsSummary: StateFlow<AnalyticsSummary> =
        combine(
            mergedChapters,
            studySessions,
            pomodoroSessions,
            combine(testAttempts, mistakes) { t, m -> t to m },
            combine(habits, habitLogs) { h, l -> h to l }
        ) { chs, sessions, pomos, testsPair, habitsPair ->
            StudyDomainLogic.computeAnalytics(
                chapters = chs,
                studySessions = sessions,
                pomodoroSessions = pomos,
                testAttempts = testsPair.first,
                mistakes = testsPair.second,
                habits = habitsPair.first,
                habitLogs = habitsPair.second
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            AnalyticsSummary(0, 0, 0, 0, 0, emptyList(), emptyList(), 0, 0, emptyList())
        )

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // AI Assistant state
    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _aiQuizState = MutableStateFlow<AiQuizUiState>(AiQuizUiState.Idle)
    val aiQuizState: StateFlow<AiQuizUiState> = _aiQuizState.asStateFlow()

    private val _aiPrefillPrompt = MutableStateFlow<String>("")
    val aiPrefillPrompt: StateFlow<String> = _aiPrefillPrompt.asStateFlow()

    private val _aiPrefillSubject = MutableStateFlow<String>("Physics")
    val aiPrefillSubject: StateFlow<String> = _aiPrefillSubject.asStateFlow()

    private val _aiPrefillMode = MutableStateFlow<AiStudyMode>(AiStudyMode.EXPLAIN_CONCEPT)
    val aiPrefillMode: StateFlow<AiStudyMode> = _aiPrefillMode.asStateFlow()

    // Pomodoro Timer live state
    private val _pomodoroState = MutableStateFlow(PomodoroPersistedState())
    val pomodoroState: StateFlow<PomodoroPersistedState> = _pomodoroState.asStateFlow()
    private var pomodoroTickerJob: Job? = null

    init {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == currentUserId) {
                repository.ensureUserInitialized(
                    uid = user.uid,
                    displayName = user.displayName,
                    email = user.email,
                    photoUrl = user.photoUrl?.toString()
                )
            }
        }
        viewModelScope.launch {
            val restored = preferencesManager.pomodoroState.first()
            reconcilePomodoroOnRestore(restored)
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun setThemePreference(pref: ThemePreference) {
        viewModelScope.launch { preferencesManager.setThemePreference(pref) }
    }

    fun saveNotificationPreferences(prefs: NotificationPreferences) {
        viewModelScope.launch { preferencesManager.saveNotificationPreferences(prefs) }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            val res = repository.updateProfile(profile)
            _statusBanner.value = if (res.isSuccess) "Profile updated" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun updateChapter(
        chapter: MergedChapter,
        status: ChapterStatus,
        completionPercent: Int,
        difficulty: ChapterDifficulty = chapter.difficulty,
        incrementRevision: Boolean = false
    ) {
        viewModelScope.launch {
            val rev = if (incrementRevision) chapter.revisionCount + 1 else chapter.revisionCount
            val res = repository.upsertChapterProgress(
                chapterId = chapter.id,
                subject = chapter.subject,
                name = chapter.name,
                difficulty = difficulty,
                status = status,
                completionPercent = completionPercent,
                revisionCount = rev,
                academicYear = chapter.academicYear,
                customChapter = chapter.customChapter
            )
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update chapter"
            }
        }
    }

    fun addCustomChapter(subject: String, name: String, difficulty: ChapterDifficulty, academicYear: String) {
        viewModelScope.launch {
            val id = "ch_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val res = repository.upsertChapterProgress(
                chapterId = id,
                subject = subject,
                name = name,
                difficulty = difficulty,
                status = ChapterStatus.NOT_STARTED,
                completionPercent = 0,
                revisionCount = 0,
                academicYear = academicYear,
                customChapter = true
            )
            _statusBanner.value = if (res.isSuccess) "Chapter added" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun toggleQuestionBookmark(q: DisplayQuestion) {
        viewModelScope.launch {
            repository.setQuestionState(q.id, !q.bookmarked, q.markedDifficult, q.completed)
        }
    }

    fun toggleQuestionDifficult(q: DisplayQuestion) {
        viewModelScope.launch {
            repository.setQuestionState(q.id, q.bookmarked, !q.markedDifficult, q.completed)
        }
    }

    fun toggleQuestionCompleted(q: DisplayQuestion) {
        viewModelScope.launch {
            repository.setQuestionState(q.id, q.bookmarked, q.markedDifficult, !q.completed)
        }
    }

    fun addCustomQuestion(question: CustomQuestion) {
        viewModelScope.launch {
            val res = repository.addCustomQuestion(question)
            _statusBanner.value = if (res.isSuccess) "Question saved" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveMockTestResult(attempt: TestAttempt, newMistakes: List<MistakeEntry>) {
        viewModelScope.launch {
            val res = repository.saveTestAttemptAndMistakes(attempt, newMistakes)
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save test attempt"
            }
        }
    }

    fun markMistakeRevised(mistakeId: String, revised: Boolean) {
        viewModelScope.launch {
            repository.updateMistakeRevised(mistakeId, revised)
        }
    }

    fun deleteMistake(mistakeId: String) {
        viewModelScope.launch {
            repository.deleteMistake(mistakeId)
        }
    }

    fun saveStudySession(session: StudySession) {
        viewModelScope.launch {
            val res = repository.saveStudySession(session)
            _statusBanner.value = if (res.isSuccess) "Session saved" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deleteStudySession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteStudySession(sessionId)
        }
    }

    fun toggleSessionCompleted(session: StudySession) {
        val next = if (session.status == SessionStatus.COMPLETED.name) SessionStatus.PLANNED.name else SessionStatus.COMPLETED.name
        saveStudySession(session.copy(status = next))
    }

    fun generateRevisionPlanPreview(): List<StudySession> {
        val profile = (profileState.value as? UiState.Success)?.data
        val examDate = profile?.examDateMillis ?: (System.currentTimeMillis() + 60L * 86_400_000L)
        val dailyTarget = profile?.dailyStudyTargetMinutes?.toInt() ?: 180
        val weak = analyticsSummary.value.weakChapters.toSet()
        return StudyDomainLogic.generateRevisionPlan(
            userId = currentUserId,
            examDateMillis = examDate,
            dailyAvailableMinutes = dailyTarget,
            chapters = mergedChapters.value,
            weakChapterNames = weak,
            existingSessions = studySessions.value
        )
    }

    fun applyRevisionPlan(sessions: List<StudySession>) {
        if (sessions.isEmpty()) return
        viewModelScope.launch {
            val res = repository.saveStudySessionsBatch(sessions)
            _statusBanner.value = if (res.isSuccess) {
                "Added ${sessions.size} revision sessions without overwriting existing ones"
            } else {
                res.exceptionOrNull()?.localizedMessage
            }
        }
    }

    fun addHabit(name: String, targetValue: Long, unit: String) {
        viewModelScope.launch {
            val res = repository.addHabit(name, targetValue, unit)
            _statusBanner.value = if (res.isSuccess) "Habit added" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun logHabit(dateIso: String, habit: HabitDefinition, newValue: Long) {
        viewModelScope.launch {
            repository.upsertHabitLog(dateIso, habit.id, newValue, habit.targetValue)
        }
    }

    fun toggleFormulaBookmark(formula: DisplayFormula) {
        viewModelScope.launch {
            repository.upsertFormula(
                formulaId = formula.id,
                subject = formula.subject,
                chapterName = formula.chapterName,
                topic = formula.topic,
                title = formula.title,
                expression = formula.expression,
                personalNote = formula.personalNote,
                bookmarked = !formula.bookmarked,
                userCreated = formula.userCreated
            )
        }
    }

    fun addPersonalFormula(subject: String, chapterName: String, topic: String, title: String, expression: String, note: String) {
        viewModelScope.launch {
            val res = repository.upsertFormula(
                formulaId = "",
                subject = subject,
                chapterName = chapterName,
                topic = topic,
                title = title,
                expression = expression,
                personalNote = note,
                bookmarked = true,
                userCreated = true
            )
            _statusBanner.value = if (res.isSuccess) "Formula saved" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun saveNote(note: StudyNote, onSavedId: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            val res = repository.saveNote(note)
            res.onSuccess { id -> onSavedId?.invoke(id) }
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save note"
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }

    fun addPdfDocument(doc: PdfDocument) {
        viewModelScope.launch {
            val res = repository.addPdfDocument(doc)
            _statusBanner.value = if (res.isSuccess) "PDF added to library" else res.exceptionOrNull()?.localizedMessage
        }
    }

    fun deletePdfDocument(docId: String) {
        viewModelScope.launch {
            repository.deletePdfDocument(docId)
        }
    }

    // --- Pomodoro Timer Engine with Duplicate-Recording Protection ---
    private suspend fun reconcilePomodoroOnRestore(restored: PomodoroPersistedState) {
        if (restored.running && restored.targetEndEpochMs > 0L) {
            val remaining = ((restored.targetEndEpochMs - System.currentTimeMillis()) / 1000L).toInt()
            if (remaining <= 0) {
                completeCurrentPhase(restored)
            } else {
                _pomodoroState.value = restored.copy(remainingSeconds = remaining)
                startTicker()
            }
        } else {
            _pomodoroState.value = restored
        }
    }

    fun setPomodoroTarget(subject: String, chapterName: String) {
        val next = _pomodoroState.value.copy(subject = subject, chapterName = chapterName)
        _pomodoroState.value = next
        viewModelScope.launch { preferencesManager.savePomodoroState(next) }
    }

    fun updatePomodoroDurations(studyMin: Int, shortMin: Int, longMin: Int) {
        val cur = _pomodoroState.value
        val newRemaining = when (cur.phase) {
            "STUDY" -> studyMin * 60
            "SHORT_BREAK" -> shortMin * 60
            else -> longMin * 60
        }
        val next = cur.copy(
            running = false,
            targetEndEpochMs = 0L,
            studyMinutes = studyMin.coerceIn(5, 120),
            shortBreakMinutes = shortMin.coerceIn(1, 30),
            longBreakMinutes = longMin.coerceIn(5, 60),
            remainingSeconds = newRemaining
        )
        pomodoroTickerJob?.cancel()
        _pomodoroState.value = next
        viewModelScope.launch { preferencesManager.savePomodoroState(next) }
    }

    fun startOrResumePomodoro() {
        val cur = _pomodoroState.value
        if (cur.running) return
        val token = cur.activeSessionToken.ifBlank {
            "pomo_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        }
        val endEpoch = System.currentTimeMillis() + cur.remainingSeconds * 1000L
        val next = cur.copy(
            running = true,
            targetEndEpochMs = endEpoch,
            activeSessionToken = token
        )
        _pomodoroState.value = next
        viewModelScope.launch { preferencesManager.savePomodoroState(next) }
        startTicker()
    }

    fun pausePomodoro() {
        val cur = _pomodoroState.value
        if (!cur.running) return
        pomodoroTickerJob?.cancel()
        val remaining = ((cur.targetEndEpochMs - System.currentTimeMillis()) / 1000L)
            .toInt()
            .coerceAtLeast(1)
        val next = cur.copy(running = false, targetEndEpochMs = 0L, remainingSeconds = remaining)
        _pomodoroState.value = next
        viewModelScope.launch { preferencesManager.savePomodoroState(next) }
    }

    fun resetPomodoro() {
        pomodoroTickerJob?.cancel()
        val cur = _pomodoroState.value
        val durSec = when (cur.phase) {
            "STUDY" -> cur.studyMinutes * 60
            "SHORT_BREAK" -> cur.shortBreakMinutes * 60
            else -> cur.longBreakMinutes * 60
        }
        val next = cur.copy(
            running = false,
            targetEndEpochMs = 0L,
            remainingSeconds = durSec,
            activeSessionToken = ""
        )
        _pomodoroState.value = next
        viewModelScope.launch { preferencesManager.savePomodoroState(next) }
    }

    fun skipPomodoroBreak() {
        val cur = _pomodoroState.value
        if (cur.phase == "STUDY") return
        pomodoroTickerJob?.cancel()
        val next = cur.copy(
            phase = "STUDY",
            running = false,
            targetEndEpochMs = 0L,
            remainingSeconds = cur.studyMinutes * 60,
            activeSessionToken = ""
        )
        _pomodoroState.value = next
        viewModelScope.launch { preferencesManager.savePomodoroState(next) }
    }

    private fun startTicker() {
        pomodoroTickerJob?.cancel()
        pomodoroTickerJob = viewModelScope.launch {
            while (true) {
                val cur = _pomodoroState.value
                if (!cur.running) break
                val remaining = ((cur.targetEndEpochMs - System.currentTimeMillis()) / 1000L).toInt()
                if (remaining <= 0) {
                    completeCurrentPhase(cur)
                    break
                } else {
                    _pomodoroState.value = cur.copy(remainingSeconds = remaining)
                }
                delay(500L)
            }
        }
    }

    private suspend fun completeCurrentPhase(cur: PomodoroPersistedState) {
        if (cur.phase == "STUDY") {
            val token = cur.activeSessionToken.ifBlank { "pomo_${System.currentTimeMillis()}" }
            if (token != cur.recordedSessionToken) {
                repository.recordPomodoroSession(
                    sessionToken = token,
                    subject = cur.subject,
                    chapterName = cur.chapterName,
                    durationMinutes = cur.studyMinutes.toLong(),
                    dateIso = StudyDomainLogic.todayIso()
                )
            }
            val newCount = cur.completedStudyCount + 1
            val nextPhase = if (newCount % 4 == 0) "LONG_BREAK" else "SHORT_BREAK"
            val nextSec = if (nextPhase == "LONG_BREAK") cur.longBreakMinutes * 60 else cur.shortBreakMinutes * 60
            val next = cur.copy(
                phase = nextPhase,
                running = false,
                targetEndEpochMs = 0L,
                remainingSeconds = nextSec,
                completedStudyCount = newCount,
                activeSessionToken = "",
                recordedSessionToken = token
            )
            _pomodoroState.value = next
            preferencesManager.savePomodoroState(next)
            _statusBanner.value = "Focus session recorded (${cur.studyMinutes} mins)!"
        } else {
            val next = cur.copy(
                phase = "STUDY",
                running = false,
                targetEndEpochMs = 0L,
                remainingSeconds = cur.studyMinutes * 60,
                activeSessionToken = ""
            )
            _pomodoroState.value = next
            preferencesManager.savePomodoroState(next)
        }
    }

    // --- AI Assistant ---
    fun prefillAiAssistant(mode: AiStudyMode, subject: String, prompt: String) {
        _aiPrefillMode.value = mode
        _aiPrefillSubject.value = subject
        _aiPrefillPrompt.value = prompt
    }

    fun askAiTutor(
        mode: AiStudyMode,
        subject: String,
        chapterName: String,
        level: AiExplanationLevel,
        userInput: String
    ) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                var finalResult = ""
                aiRepository.streamStudyHelp(mode, subject, chapterName, level, userInput)
                    .collect { chunk ->
                        when (chunk) {
                            is AiStreamChunk.Delta -> {
                                _aiState.value = AiUiState.Streaming(chunk.accumulatedText)
                            }
                            is AiStreamChunk.Completed -> {
                                finalResult = chunk.fullText
                            }
                        }
                    }
                _aiState.value = if (finalResult.isNotBlank()) {
                    AiUiState.Success(finalResult)
                } else {
                    AiUiState.Error("No response generated. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out", e)
                _aiState.value = AiUiState.Error("Request timed out. Please try a shorter prompt or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI request failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun generateAiPracticeQuiz(subject: String, chapterName: String, topicHint: String) {
        viewModelScope.launch {
            _aiQuizState.value = AiQuizUiState.Loading
            try {
                val quiz = aiRepository.generatePracticeQuiz(subject, chapterName, topicHint)
                _aiQuizState.value = AiQuizUiState.Success(quiz)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI quiz timed out", e)
                _aiQuizState.value = AiQuizUiState.Error("Quiz generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI quiz generation failed", e)
                _aiQuizState.value = AiQuizUiState.Error(e.localizedMessage ?: "Failed to generate quiz.")
            }
        }
    }

    fun buildExportJson(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        return JSONObject().apply {
            put("app", "StudyX")
            put("exportedAt", StudyDomainLogic.todayIso())
            put("studentName", profile?.fullName ?: "")
            put("board", profile?.board ?: "CBSE")
            put("class", profile?.academicClass ?: "12")
            put("stream", profile?.stream ?: "Science PCM")
            put("totalNotes", notes.value.size)
            put("totalTestAttempts", testAttempts.value.size)
            put("totalMistakes", mistakes.value.size)
            put("totalPomodoroSessions", pomodoroSessions.value.size)
            put("notes", JSONArray(notes.value.map { n ->
                JSONObject().apply {
                    put("title", n.title)
                    put("subject", n.subject)
                    put("chapter", n.chapterName)
                    put("content", n.content)
                }
            }))
            put("testAttempts", JSONArray(testAttempts.value.map { t ->
                JSONObject().apply {
                    put("title", t.title)
                    put("score", "${t.obtainedMarks}/${t.totalMarks}")
                    put("accuracy", "${t.accuracyPercent}%")
                }
            }))
        }.toString(2)
    }

    suspend fun deleteAccountData(): Result<Unit> = repository.deleteAllUserData(currentUserId)

    override fun onCleared() {
        super.onCleared()
        pomodoroTickerJob?.cancel()
    }
}
