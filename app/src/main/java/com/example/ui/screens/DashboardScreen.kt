package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.SessionStatus
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTileCard
import com.example.ui.components.SubjectProgressRow
import com.example.ui.components.WeeklyStudyBarChart
import com.example.ui.state.StudyDomainLogic
import com.example.ui.state.StudyViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: StudyViewModel,
    onNavigateToQuestions: () -> Unit,
    onNavigateToMockTest: () -> Unit,
    onNavigateToPlanner: (initialSubTab: Int) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToFormulas: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val sessions by viewModel.studySessions.collectAsStateWithLifecycle()
    val attempts by viewModel.testAttempts.collectAsStateWithLifecycle()

    val profile: UserProfile? = (profileState as? UiState.Success)?.data
    val todayIso = StudyDomainLogic.todayIso()
    val todayLabel = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    val todaySessions = sessions.filter { it.dateIso == todayIso }
    val upcomingSessions = sessions.filter { it.dateIso >= todayIso && it.status == SessionStatus.PLANNED.name }
        .sortedBy { it.dateIso }
        .take(3)

    val subjectColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        SuccessGreen,
        WarningAmber
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (profileState is UiState.Error) {
            item {
                ErrorBannerCard((profileState as UiState.Error).message)
            }
        }

        // Personalized Hero Banner with Exam Countdown & Daily Target
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studyx_hero),
                        contentDescription = "StudyX dashboard header",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xCC1E1B4B),
                                        Color(0xE60F172A)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (!profile?.photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = profile?.photoUrl,
                                        contentDescription = "Student avatar",
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.School,
                                            contentDescription = "Student avatar",
                                            tint = Color.White
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Hi, ${profile?.fullName?.substringBefore(" ") ?: "Scholar"}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$todayLabel • ${profile?.board ?: "CBSE"} Class ${profile?.academicClass ?: "12"} (${profile?.stream ?: "Science PCM"})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                color = WarningAmber,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${metrics.daysUntilExam}d",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E1B4B)
                                    )
                                    Text(
                                        text = "to Boards",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF1E1B4B)
                                    )
                                }
                            }
                        }

                        // Daily study target bar
                        val targetProgress = if (metrics.dailyTargetMinutes > 0) {
                            (metrics.todayStudyMinutes.toFloat() / metrics.dailyTargetMinutes.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Today's Study Target",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    "${metrics.todayStudyMinutes} / ${metrics.dailyTargetMinutes} min",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF38BDF8)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { targetProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF38BDF8),
                                trackColor = Color.White.copy(alpha = 0.22f)
                            )
                        }
                    }
                }
            }
        }

        // Core Real-Time KPI Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTileCard(
                    label = "Total Focus",
                    value = String.format(Locale.US, "%.1fh", metrics.totalStudyMinutes / 60f),
                    helper = "${metrics.totalStudyMinutes} min logged",
                    icon = Icons.Filled.Schedule,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatTileCard(
                    label = "Syllabus",
                    value = "${metrics.overallSyllabusPercent}%",
                    helper = "Across ${metrics.subjectProgress.size} subjects",
                    icon = Icons.Filled.MenuBook,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTileCard(
                    label = "Study Streak",
                    value = "${metrics.studyStreakDays}d",
                    helper = "Consecutive study days",
                    icon = Icons.Filled.LocalFireDepartment,
                    accentColor = WarningAmber,
                    modifier = Modifier.weight(1f)
                )
                StatTileCard(
                    label = "Habits Today",
                    value = "${metrics.todayHabitsCompleted}/${metrics.todayHabitsTotal}",
                    helper = "Daily targets hit",
                    icon = Icons.Filled.CheckCircle,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions Row
        item {
            SectionHeader(title = "Quick Actions")
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickActionTile("Start Studying", Icons.Filled.PlayArrow, MaterialTheme.colorScheme.primary, "qa_start_studying") {
                        onNavigateToPlanner(0)
                    }
                }
                item {
                    QuickActionTile("Take Mock Test", Icons.Filled.Quiz, MaterialTheme.colorScheme.secondary, "qa_mock_test") {
                        onNavigateToMockTest()
                    }
                }
                item {
                    QuickActionTile("Question Bank", Icons.AutoMirrored.Filled.LibraryBooks, MaterialTheme.colorScheme.tertiary, "qa_question_bank") {
                        onNavigateToQuestions()
                    }
                }
                item {
                    QuickActionTile("Start Pomodoro", Icons.Filled.Timer, WarningAmber, "qa_pomodoro") {
                        onNavigateToPlanner(2)
                    }
                }
                item {
                    QuickActionTile("Add Notes", Icons.AutoMirrored.Filled.NoteAdd, SuccessGreen, "qa_notes") {
                        onNavigateToPlanner(3)
                    }
                }
                item {
                    QuickActionTile("Revision Plan", Icons.Filled.CalendarMonth, MaterialTheme.colorScheme.primary, "qa_revision_plan") {
                        onNavigateToPlanner(0)
                    }
                }
                item {
                    QuickActionTile("Habits", Icons.Filled.SelfImprovement, SuccessGreen, "qa_habits") {
                        onNavigateToPlanner(1)
                    }
                }
                item {
                    QuickActionTile("Formulas", Icons.Filled.Bolt, MaterialTheme.colorScheme.secondary, "qa_formulas") {
                        onNavigateToFormulas()
                    }
                }
                item {
                    QuickActionTile("AI Tutor", Icons.Filled.AutoAwesome, MaterialTheme.colorScheme.tertiary, "qa_ai_tutor") {
                        onNavigateToAi()
                    }
                }
            }
        }

        // Weekly Study Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Weekly Study Activity",
                        subtitle = "Pomodoro & completed planner sessions (last 7 days)",
                        actionLabel = "Analytics",
                        onActionClick = onNavigateToAnalytics
                    )
                    Spacer(Modifier.height(12.dp))
                    WeeklyStudyBarChart(
                        data = metrics.weeklyStudyMinutes,
                        barColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Subject-wise Progress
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
                    SectionHeader(
                        title = "Subject-Wise Syllabus Progress",
                        actionLabel = "Chapters",
                        onActionClick = onNavigateToQuestions
                    )
                    metrics.subjectProgress.forEachIndexed { idx, (subject, pct) ->
                        SubjectProgressRow(
                            subject = subject,
                            percent = pct,
                            accentColor = subjectColors[idx % subjectColors.size]
                        )
                    }
                }
            }
        }

        // Today's Schedule & Upcoming Sessions
        item {
            SectionHeader(
                title = "Today's Schedule",
                subtitle = "${todaySessions.size} session(s) scheduled today",
                actionLabel = "Open Planner",
                onActionClick = { onNavigateToPlanner(0) }
            )
            Spacer(Modifier.height(8.dp))
            if (upcomingSessions.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "No Upcoming Study Sessions",
                    message = "Create a session or generate a personalized CBSE revision plan in the Planner.",
                    actionLabel = "Plan Study Session",
                    onAction = { onNavigateToPlanner(0) }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    upcomingSessions.forEach { session ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${session.subject} • ${session.chapterName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${session.dateIso} at ${session.timeLabel} • ${session.durationMinutes} min",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AssistChip(
                                    onClick = { viewModel.toggleSessionCompleted(session) },
                                    label = { Text(session.priority) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Mock Test Scores
        item {
            SectionHeader(
                title = "Recent Mock Tests",
                actionLabel = "Take Test",
                onActionClick = onNavigateToMockTest
            )
            Spacer(Modifier.height(8.dp))
            if (attempts.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.Quiz,
                    title = "No Mock Tests Taken Yet",
                    message = "Test your Class 12 readiness with timed MCQs & rubrics. Mistakes automatically save to your Mistake Notebook.",
                    actionLabel = "Start Mock Test",
                    onAction = onNavigateToMockTest
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attempts.take(3).forEach { attempt ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(attempt.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${attempt.subjectFilter} • ${attempt.correctCount} correct, ${attempt.incorrectCount} wrong",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${attempt.obtainedMarks}/${attempt.totalMarks} (${attempt.accuracyPercent}%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recommended Revision Tasks
        if (metrics.recommendedRevisions.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recommended Revision",
                    subtitle = "Prioritized by syllabus status and difficulty"
                )
                Spacer(Modifier.height(8.dp))
            }
            items(metrics.recommendedRevisions, key = { it.id }) { chapter ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${chapter.subject} • ${chapter.name}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${chapter.status.label} • ${chapter.completionPercent}% complete • ${chapter.difficulty.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AssistChip(
                            onClick = { onNavigateToQuestions() },
                            label = { Text("Practice") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    color: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(104.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
