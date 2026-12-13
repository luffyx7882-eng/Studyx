package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.NotificationHelper
import com.example.core.PreferencesManager
import com.example.core.configureAppCheck
import com.example.data.repository.AiStudyMode
import com.example.data.repository.AiStudyRepository
import com.example.data.repository.StudyRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PlannerHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestionsHubScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.state.StudyViewModel
import com.example.ui.theme.StudyXTheme
import com.example.ui.theme.ThemePreference
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object StudyRoutes {
    const val HOME = "home"
    const val QUESTIONS = "questions/{subTab}"
    const val TESTS = "tests/{subTab}"
    const val PLANNER = "planner/{subTab}"
    const val AI = "ai"
    const val PROFILE = "profile"

    fun questions(subTab: Int = 0) = "questions/$subTab"
    fun tests(subTab: Int = 0) = "tests/$subTab"
    fun planner(subTab: Int = 0) = "planner/$subTab"
}

private data class NavDestinationItem(
    val baseRoute: String,
    val defaultDestination: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure App Check before any FirebaseFirestore / Firebase.ai calls
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val prefsManager = remember(context) { PreferencesManager(context.applicationContext) }
            val themePref by prefsManager.themePreference.collectAsStateWithLifecycle(
                initialValue = ThemePreference.SYSTEM
            )

            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            StudyXTheme(themePreference = themePref) {
                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                    })
                } else {
                    key(user.uid) {
                        StudyXAuthenticatedApp(currentUserId = user.uid)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyXAuthenticatedApp(currentUserId: String) {
    val viewModel: StudyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val firestore = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                StudyViewModel(
                    repository = StudyRepository(firestore),
                    aiRepository = AiStudyRepository(),
                    preferencesManager = PreferencesManager(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StudyRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    // Incrementing nonce ensures sub-tab parameters apply cleanly on re-navigation
    var plannerSubTabNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val navItems = remember {
        listOf(
            NavDestinationItem(StudyRoutes.HOME, StudyRoutes.HOME, "Home", Icons.Filled.Home, "nav_home"),
            NavDestinationItem("questions", StudyRoutes.questions(0), "Questions", Icons.AutoMirrored.Filled.LibraryBooks, "nav_questions"),
            NavDestinationItem("tests", StudyRoutes.tests(0), "Tests", Icons.Filled.Quiz, "nav_tests"),
            NavDestinationItem("planner", StudyRoutes.planner(0), "Planner", Icons.Filled.CalendarMonth, "nav_planner"),
            NavDestinationItem(StudyRoutes.PROFILE, StudyRoutes.PROFILE, "Profile", Icons.Filled.Person, "nav_profile")
        )
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun openAiWithPrefill(mode: AiStudyMode, subject: String, prompt: String) {
        viewModel.prefillAiAssistant(mode, subject, prompt)
        navigateTopLevel(StudyRoutes.AI)
    }

    val screenTitle = when {
        currentRoute == StudyRoutes.HOME -> "StudyX"
        currentRoute.startsWith("questions") -> "Question Bank & Syllabus"
        currentRoute.startsWith("tests") -> "Mock Tests & Analytics"
        currentRoute.startsWith("planner") -> "Planner, Focus & Notes"
        currentRoute == StudyRoutes.AI -> "StudyX AI Tutor"
        currentRoute == StudyRoutes.PROFILE -> "Profile & Settings"
        else -> "StudyX"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        FilledTonalIconButton(
                            onClick = { navigateTopLevel(StudyRoutes.AI) },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("open_ai_tutor")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Open AI Study Assistant"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.baseRoute ||
                                currentRoute.startsWith("${item.baseRoute}/")
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.defaultDestination) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.baseRoute ||
                                currentRoute.startsWith("${item.baseRoute}/")
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.defaultDestination) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = StudyRoutes.HOME
                    ) {
                        composable(StudyRoutes.HOME) {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToQuestions = { navigateTopLevel(StudyRoutes.questions(0)) },
                                onNavigateToMockTest = { navigateTopLevel(StudyRoutes.tests(0)) },
                                onNavigateToPlanner = { subTab ->
                                    plannerSubTabNonce++
                                    navigateTopLevel(StudyRoutes.planner(subTab))
                                },
                                onNavigateToAnalytics = { navigateTopLevel(StudyRoutes.tests(2)) },
                                onNavigateToAi = { navigateTopLevel(StudyRoutes.AI) },
                                onNavigateToFormulas = { navigateTopLevel(StudyRoutes.questions(2)) }
                            )
                        }

                        composable(
                            route = StudyRoutes.QUESTIONS,
                            arguments = listOf(navArgument("subTab") { type = NavType.IntType })
                        ) { entry ->
                            val subTab = entry.arguments?.getInt("subTab") ?: 0
                            QuestionsHubScreen(
                                viewModel = viewModel,
                                initialSubTab = subTab,
                                onAskAi = ::openAiWithPrefill
                            )
                        }

                        composable(
                            route = StudyRoutes.TESTS,
                            arguments = listOf(navArgument("subTab") { type = NavType.IntType })
                        ) { entry ->
                            val subTab = entry.arguments?.getInt("subTab") ?: 0
                            TestsScreen(
                                viewModel = viewModel,
                                initialSubTab = subTab,
                                onAskAi = ::openAiWithPrefill,
                                onScheduleWeakChapter = { _, _ ->
                                    navigateTopLevel(StudyRoutes.planner(0))
                                }
                            )
                        }

                        composable(
                            route = StudyRoutes.PLANNER,
                            arguments = listOf(navArgument("subTab") { type = NavType.IntType })
                        ) { entry ->
                            val subTab = entry.arguments?.getInt("subTab") ?: 0
                            key(subTab, plannerSubTabNonce) {
                                PlannerHubScreen(
                                    viewModel = viewModel,
                                    initialSubTab = subTab
                                )
                            }
                        }

                        composable(StudyRoutes.AI) {
                            AiAssistantScreen(viewModel = viewModel)
                        }

                        composable(StudyRoutes.PROFILE) {
                            ProfileScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
