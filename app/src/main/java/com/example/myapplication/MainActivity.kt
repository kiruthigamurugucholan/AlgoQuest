package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.remote.TokenManager
import com.example.myapplication.data.quest.DailyQuestCatalog
import com.example.myapplication.data.quest.DailyQuestProgressManager
import com.example.myapplication.data.repository.AdventureRoadmapRepository
import com.example.myapplication.data.repository.DsaLessonContentRepository
import com.example.myapplication.ui.theme.AlgoTheme
import com.example.myapplication.ui.theme.AppThemeMode
import com.example.myapplication.reminder.ReminderPreferences
import com.example.myapplication.reminder.ReminderScheduler
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.ThemePreferences
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.viewmodel.AiChatViewModel
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.DashboardViewModel
import com.example.myapplication.viewmodel.LearningResourceViewModel
import com.example.myapplication.viewmodel.LearningViewModel
import com.example.myapplication.viewmodel.ProfileViewModel
import com.example.myapplication.viewmodel.PuzzleViewModel
import com.example.myapplication.viewmodel.QuizViewModel
import com.example.myapplication.viewmodel.VisualizerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var onOpenQuizFromNotification: ((Int) -> Unit)? = null
    private var onOpenProfileFromNotification: (() -> Unit)? = null
    private var pendingQuizLessonId: Int? = null
    private var pendingOpenProfile: Boolean = false

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val destScreen = intent.getIntExtra(ReminderScheduler.EXTRA_DESTINATION_SCREEN, -1)
        if (destScreen == 13) {
            val lessonId = intent.getIntExtra(ReminderScheduler.EXTRA_QUIZ_LESSON_ID, 5)
            pendingQuizLessonId = lessonId
            onOpenQuizFromNotification?.invoke(lessonId)
        } else if (destScreen == 12) {
            pendingOpenProfile = true
            onOpenProfileFromNotification?.invoke()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        ReminderScheduler.createNotificationChannel(applicationContext)
        if (TokenManager.getInstance(applicationContext).isLoggedIn()) {
            ReminderScheduler.restoreEnabledReminders(applicationContext)
        } else {
            ReminderScheduler.cancelAllReminders(applicationContext)
        }
        setContent {
            val themePreferences = remember { ThemePreferences.getInstance(applicationContext) }
            var themeMode by rememberSaveable { mutableStateOf(themePreferences.getThemeMode()) }
            var syntaxScheme by rememberSaveable { mutableStateOf(themePreferences.getSyntaxScheme()) }
            var editorFont by rememberSaveable { mutableStateOf(themePreferences.getEditorFont()) }

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> systemDark
            }

            MyApplicationTheme(
                darkTheme = isDarkTheme,
                syntaxScheme = syntaxScheme,
                editorFont = editorFont,
                dynamicColor = false
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AlgoTheme.colors.bg
                ) {
                    val tokenManager = remember { TokenManager.getInstance(applicationContext) }
                    val coroutineScope = rememberCoroutineScope()

                    val viewModelProvider = ViewModelProvider(this@MainActivity)
                    val authViewModel = viewModelProvider[AuthViewModel::class.java]
                    val dashboardViewModel = viewModelProvider[DashboardViewModel::class.java]
                    val learningViewModel = viewModelProvider[LearningViewModel::class.java]
                    val visualizerViewModel = viewModelProvider[VisualizerViewModel::class.java]
                    val quizViewModel = viewModelProvider[QuizViewModel::class.java]
                    val profileViewModel = viewModelProvider[ProfileViewModel::class.java]
                    val aiChatViewModel = ViewModelProvider(
                        this@MainActivity,
                        AiChatViewModel.Factory(application)
                    )[AiChatViewModel::class.java]
                    val learningResourceViewModel = viewModelProvider[LearningResourceViewModel::class.java]
                    val puzzleViewModel = viewModelProvider[PuzzleViewModel::class.java]

                    // Navigation Screen indices:
                    // 0 = Splash, 1 = Onboarding, 2 = Visualize Intro, 3 = AI Ally Intro,
                    // 4 = Create Account, 5 = Login, 6 = Personalize, 7 = Home Dashboard,
                    // 8 = Algorithm Visualizer Lab, 9 = Quest AI Chat, 10 = Quest Map,
                    // 11 = Chapter Detail, 12 = Explorer Profile, 13 = Quiz Screen, 14 = Settings Screen,
                    // 15 = Lesson Screen, 16 = Learning Resources (Web Scraper)
                    var screen by rememberSaveable { mutableIntStateOf(0) }
                    var currentChapterId by rememberSaveable { mutableIntStateOf(3) }
                    var currentSubtopicId by rememberSaveable { mutableStateOf<String?>(null) }
                    var currentCatalogueLessonId by rememberSaveable { mutableStateOf<String?>(null) }
                    var currentResourceTopic by rememberSaveable { mutableStateOf<String?>(null) }
                    var previousScreenBeforeResources by rememberSaveable { mutableIntStateOf(10) }
                    var previousScreenBeforeLesson by rememberSaveable { mutableIntStateOf(10) }
                    var currentQuizLessonId by rememberSaveable { mutableIntStateOf(5) }
                    var currentQuizTopicSlug by rememberSaveable { mutableStateOf<String?>(null) }
                    var currentQuizDifficulty by rememberSaveable { mutableStateOf<String?>(null) }
                    var previousScreenBeforeQuiz by rememberSaveable { mutableIntStateOf(11) }
                    val questProgressManager = remember { DailyQuestProgressManager(applicationContext) }
                    var activeDailyQuest by remember { mutableStateOf(questProgressManager.getTodaysQuest()) }
                    var dailyQuestProgress by remember { mutableStateOf(questProgressManager.getProgress(activeDailyQuest.questId)) }
                    var isDailyQuestMode by remember { mutableStateOf(false) }
                    var aiQuery by rememberSaveable { mutableStateOf("") }
                    var previousScreenBeforeSettings by rememberSaveable { mutableIntStateOf(7) }
                    var pendingResetToken by rememberSaveable { mutableStateOf<String?>(null) }
                    var prefilledLoginEmail by rememberSaveable { mutableStateOf("") }

                    LaunchedEffect(Unit) {
                        val uri = intent?.data
                        if (uri != null && uri.scheme == "algoquest" && uri.host == "reset-password") {
                            val token = uri.getQueryParameter("token")
                            if (!token.isNullOrBlank()) {
                                pendingResetToken = token
                                screen = 18
                            }
                        }
                    }

                    DisposableEffect(Unit) {
                        onOpenQuizFromNotification = { quizId ->
                            currentQuizLessonId = quizId
                            screen = 13
                        }
                        onOpenProfileFromNotification = {
                            screen = 12
                        }
                        onDispose {
                            onOpenQuizFromNotification = null
                            onOpenProfileFromNotification = null
                        }
                    }

                    fun tabToScreen(tab: Int): Int = when (tab) {
                        0 -> 7  // Home
                        1 -> 10 // Map
                        2 -> 8  // Visualizer
                        3 -> 9  // AI Ally
                        4 -> 12 // Profile
                        else -> 7
                    }

                    fun screenToTab(s: Int): Int = when (s) {
                        7 -> 0
                        10 -> 1
                        8 -> 2
                        9 -> 3
                        12 -> 4
                        else -> 0
                    }

                    val pagerState = rememberPagerState(
                        initialPage = screenToTab(screen),
                        pageCount = { 5 }
                    )

                    // Synchronize external screen changes with the pager
                    LaunchedEffect(screen) {
                        val targetTab = when (screen) {
                            7 -> 0
                            10 -> 1
                            8 -> 2
                            9 -> 3
                            12 -> 4
                            else -> -1
                        }
                        if (targetTab in 0..4 && pagerState.currentPage != targetTab && pagerState.targetPage != targetTab) {
                            pagerState.animateScrollToPage(targetTab)
                        }
                    }

                    // Synchronize swipe gesture page changes with screen state
                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.settledPage }.collect { settledTab ->
                            val currentScreenForTab = tabToScreen(settledTab)
                            if (screen in listOf(7, 10, 8, 9, 12) && screen != currentScreenForTab) {
                                screen = currentScreenForTab
                            }
                        }
                    }

                    fun onSelectTab(tabIndex: Int) {
                        screen = tabToScreen(tabIndex)
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(tabIndex)
                        }
                    }

                    // Back button handling
                    BackHandler(enabled = screen != 0) {
                        when {
                            screen == 14 -> {
                                screen = previousScreenBeforeSettings
                                if (previousScreenBeforeSettings == 12) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(4) }
                                } else if (previousScreenBeforeSettings == 7) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                }
                            }
                            screen == 16 -> {
                                currentResourceTopic = null
                                screen = previousScreenBeforeResources
                                if (previousScreenBeforeResources == 10) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                }
                            }
                            screen == 15 -> {
                                currentCatalogueLessonId = null
                                screen = previousScreenBeforeLesson
                                if (previousScreenBeforeLesson == 10) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                }
                            }
                            screen == 19 -> {
                                screen = 7
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            }
                            screen == 17 -> {
                                screen = 7
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            }
                            screen == 13 -> {
                                if (previousScreenBeforeQuiz == 17) {
                                    screen = 17
                                } else if (previousScreenBeforeLesson == 15) {
                                    screen = 15
                                } else {
                                    screen = 11
                                }
                            }
                            screen == 11 -> {
                                currentSubtopicId = null
                                currentCatalogueLessonId = null
                                screen = 10 // Chapter Detail -> Quest Map
                            }
                            screen in listOf(7, 10, 8, 9, 12) -> {
                                if (screen == 8 && previousScreenBeforeLesson == 15) {
                                    screen = 15
                                } else if (screen == 8 && previousScreenBeforeLesson == 11) {
                                    screen = 11
                                } else if (pagerState.currentPage != 0) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(0)
                                    }
                                    screen = 7
                                } else {
                                    finish()
                                }
                            }
                            screen == 18 -> {
                                pendingResetToken = null
                                screen = 5
                            }
                            screen == 6 -> screen = 4 // Personalize -> Create Account
                            screen in listOf(4, 5) -> screen = 1 // Auth -> Onboarding
                            screen in listOf(2, 3) -> screen = 1 // Intros -> Onboarding
                            screen == 1 -> finish()
                        }
                    }

                    when (screen) {
                        0 -> SplashScreen(
                            onFinished = {
                                if (tokenManager.isLoggedIn()) {
                                    profileViewModel.loadProfile()
                                    dashboardViewModel.loadDashboard()
                                    learningViewModel.loadTopics()
                                    if (pendingQuizLessonId != null) {
                                        currentQuizLessonId = pendingQuizLessonId!!
                                        pendingQuizLessonId = null
                                        screen = 13
                                    } else if (pendingOpenProfile) {
                                        pendingOpenProfile = false
                                        screen = 12
                                    } else {
                                        screen = 7
                                    }
                                } else {
                                    screen = 1
                                }
                            }
                        )
                        1 -> OnboardingScreen(
                            onStart = { screen = 2 },
                            onSkip = { screen = 4 },
                            onLogin = { screen = 5 }
                        )
                        2 -> VisualizeScreen(
                            onNext = { screen = 3 },
                            onSkip = { screen = 4 }
                        )
                        3 -> AiAllyScreen(onStart = { screen = 4 })
                        4 -> CreateAccountScreen(
                            authViewModel = authViewModel,
                            onCreate = { _, _, _ ->
                                ReminderScheduler.restoreEnabledReminders(applicationContext)
                                profileViewModel.loadProfile()
                                dashboardViewModel.loadDashboard()
                                learningViewModel.loadTopics()
                                screen = 6
                            },
                            onLogin = { screen = 5 }
                        )
                        5 -> LoginScreen(
                            authViewModel = authViewModel,
                            initialEmail = prefilledLoginEmail,
                            onLogin = { _, _ ->
                                ReminderScheduler.restoreEnabledReminders(applicationContext)
                                profileViewModel.loadProfile()
                                dashboardViewModel.loadDashboard()
                                learningViewModel.loadTopics()
                                screen = 7
                            },
                            onForgotPassword = {
                                screen = 18
                            },
                            onCreateAccount = { screen = 4 }
                        )
                        18 -> ForgotPasswordScreen(
                            authViewModel = authViewModel,
                            initialEmail = prefilledLoginEmail,
                            initialToken = pendingResetToken ?: "",
                            onNavigateToLogin = { email ->
                                prefilledLoginEmail = email
                                pendingResetToken = null
                                screen = 5
                            },
                            onBack = {
                                pendingResetToken = null
                                screen = 5
                            }
                        )
                        6 -> PersonalizeScreen(
                            authViewModel = authViewModel,
                            onBuildPath = { _, _, _ ->
                                profileViewModel.loadProfile()
                                dashboardViewModel.loadDashboard()
                                learningViewModel.loadTopics()
                                screen = 7
                            }
                        )
                        11 -> ChapterDetailScreen(
                            topicId = currentChapterId,
                            subtopicId = currentSubtopicId,
                            learningViewModel = learningViewModel,
                            onBack = {
                                currentSubtopicId = null
                                currentCatalogueLessonId = null
                                screen = 10
                            },
                            onStartLesson = { slug ->
                                val targetSlug = slug ?: AdventureRoadmapRepository.getPrimaryVisualizerSlugForChapter(currentChapterId)
                                currentSubtopicId = targetSlug
                                visualizerViewModel.selectTopic(targetSlug)
                                previousScreenBeforeLesson = 11
                                screen = 8
                                coroutineScope.launch { pagerState.animateScrollToPage(2) }
                            },
                            onOpenCatalogueLesson = { subId, lesId ->
                                currentSubtopicId = subId
                                currentCatalogueLessonId = lesId
                                previousScreenBeforeLesson = 11
                                screen = 15
                            },
                            onOpenLearningResources = { topicName ->
                                previousScreenBeforeResources = 11
                                currentResourceTopic = topicName
                                screen = 16
                            },
                            onOpenQuiz = { lessonId ->
                                currentQuizLessonId = lessonId
                                previousScreenBeforeLesson = 11
                                screen = 13
                            },
                            onVisualize = { slug ->
                                val targetSlug = slug ?: AdventureRoadmapRepository.getPrimaryVisualizerSlugForChapter(currentChapterId)
                                currentSubtopicId = targetSlug
                                visualizerViewModel.selectTopic(targetSlug)
                                previousScreenBeforeLesson = 11
                                screen = 8
                                coroutineScope.launch { pagerState.animateScrollToPage(2) }
                            },
                            onAskAi = { topicName ->
                                aiQuery = "Explain ${topicName ?: "Searching Algorithms and Divide & Conquer"}"
                                screen = 9
                                coroutineScope.launch { pagerState.animateScrollToPage(3) }
                            },
                            onSelectTab = ::onSelectTab
                        )
                        19 -> PuzzleScreen(
                            viewModel = puzzleViewModel,
                            onBack = {
                                screen = 7
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            },
                            onSelectTab = ::onSelectTab
                        )
                        13 -> QuizScreen(
                            lessonId = currentQuizLessonId,
                            topicSlug = currentQuizTopicSlug,
                            difficulty = currentQuizDifficulty,
                            quizViewModel = quizViewModel,
                            onBack = {
                                if (previousScreenBeforeQuiz == 17) {
                                    screen = 17
                                } else if (previousScreenBeforeLesson == 15) {
                                    screen = 15
                                } else {
                                    screen = 11
                                }
                            },
                            onQuizPassed = {
                                if (previousScreenBeforeQuiz == 17) {
                                    screen = 17
                                } else {
                                    learningViewModel.loadTopicDetail(currentChapterId)
                                    if (previousScreenBeforeLesson == 15) {
                                        screen = 15
                                    } else {
                                        screen = 11
                                    }
                                }
                            },
                            onSelectTab = ::onSelectTab
                        )
                        14 -> SettingsScreen(
                            themeMode = themeMode,
                            onSelectThemeMode = { mode ->
                                themeMode = mode
                                themePreferences.setThemeMode(mode)
                            },
                            syntaxScheme = syntaxScheme,
                            onSelectSyntaxScheme = { scheme ->
                                syntaxScheme = scheme
                                themePreferences.setSyntaxScheme(scheme)
                            },
                            editorFont = editorFont,
                            onSelectEditorFont = { font ->
                                editorFont = font
                                themePreferences.setEditorFont(font)
                            },
                            onBack = {
                                screen = previousScreenBeforeSettings
                                if (previousScreenBeforeSettings == 12) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(4) }
                                } else if (previousScreenBeforeSettings == 7) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                }
                            }
                        )
                        15 -> LessonScreen(
                            subtopicId = currentSubtopicId ?: AdventureRoadmapRepository.getPrimarySubtopicIdForChapter(currentChapterId),
                            lessonId = currentCatalogueLessonId ?: "${currentSubtopicId ?: AdventureRoadmapRepository.getPrimarySubtopicIdForChapter(currentChapterId)}_l1",
                            learningViewModel = learningViewModel,
                            onBack = {
                                currentCatalogueLessonId = null
                                screen = previousScreenBeforeLesson
                                if (previousScreenBeforeLesson == 10) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                }
                            },
                            onOpenLesson = { nextLessonId ->
                                val subId = DsaLessonContentRepository.getLessonContent(nextLessonId)?.subtopicId
                                    ?: if (nextLessonId.contains("_l")) nextLessonId.substringBeforeLast("_l") else nextLessonId
                                currentSubtopicId = subId
                                currentCatalogueLessonId = nextLessonId
                            },
                            onVisualize = { slug ->
                                currentSubtopicId = slug
                                visualizerViewModel.selectTopic(slug)
                                previousScreenBeforeLesson = 15
                                screen = 8
                                coroutineScope.launch { pagerState.animateScrollToPage(2) }
                            },
                            onOpenQuiz = { quizId ->
                                currentQuizLessonId = quizId
                                previousScreenBeforeLesson = 15
                                screen = 13
                            },
                            onAskAi = { query ->
                                aiQuery = query
                                screen = 9
                                coroutineScope.launch { pagerState.animateScrollToPage(3) }
                            },
                            onLessonCompletedSynced = {
                                dashboardViewModel.loadDashboard()
                                profileViewModel.loadProfile()
                            },
                            onSelectTab = ::onSelectTab
                        )
                        16 -> LearningResourcesScreen(
                            viewModel = learningResourceViewModel,
                            initialTopic = currentResourceTopic,
                            onBack = {
                                currentResourceTopic = null
                                screen = previousScreenBeforeResources
                                if (previousScreenBeforeResources == 10) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                }
                            },
                            onAskAi = { query ->
                                aiQuery = query
                                screen = 9
                                coroutineScope.launch { pagerState.animateScrollToPage(3) }
                            },
                            onSelectTab = ::onSelectTab,
                            questActionLabel = if (isDailyQuestMode) "Continue to Visualizer" else null,
                            onQuestAction = if (isDailyQuestMode) {
                                {
                                    dailyQuestProgress = questProgressManager.markLearnCompleted(activeDailyQuest.questId)
                                    currentResourceTopic = null
                                    currentSubtopicId = activeDailyQuest.visualizerSubtopicId
                                    visualizerViewModel.selectTopic(activeDailyQuest.visualizerSubtopicId)
                                    screen = 8
                                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                }
                            } else null
                        )
                        20 -> DailyQuestIntroScreen(
                            quest = activeDailyQuest,
                            progress = dailyQuestProgress,
                            onOpenHistory = {
                                screen = 22
                            },
                            onBack = {
                                isDailyQuestMode = false
                                screen = 7
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            },
                            onStartLearning = {
                                currentResourceTopic = activeDailyQuest.learningTopicId
                                previousScreenBeforeResources = 20
                                screen = 16
                            }
                        )
                        21 -> DailyQuestCompletionScreen(
                            quest = activeDailyQuest,
                            progress = dailyQuestProgress,
                            onReturnHome = {
                                isDailyQuestMode = false
                                screen = 7
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            }
                        )
                        22 -> DailyQuestHistoryScreen(
                            history = questProgressManager.getHistory(),
                            onBack = {
                                screen = 20
                            }
                        )
                        17 -> QuizHubScreen(
                            quizViewModel = quizViewModel,
                            onBack = {
                                screen = 7
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            },
                            onStartQuiz = { topicSlug, difficulty ->
                                currentQuizTopicSlug = topicSlug
                                currentQuizDifficulty = difficulty
                                previousScreenBeforeQuiz = 17
                                screen = 13
                            },
                            onSelectTab = ::onSelectTab
                        )
                        else -> {
                            // Main 5 Tabs managed by HorizontalPager with stationary bottom bar
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(AlgoTheme.colors.bg)
                            ) {
                                HorizontalPager(
                                    state = pagerState,
                                    beyondViewportPageCount = 4,
                                    userScrollEnabled = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) { page ->
                                    when (page) {
                                        0 -> HomeScreen(
                                            dashboardViewModel = dashboardViewModel,
                                            profileViewModel = profileViewModel,
                                            onContinueQuest = {
                                                val todaysQuest = questProgressManager.getTodaysQuest()
                                                activeDailyQuest = todaysQuest
                                                dailyQuestProgress = questProgressManager.markIntroViewed(todaysQuest.questId)
                                                isDailyQuestMode = true
                                                screen = 20
                                            },
                                            onQuestMap = {
                                                screen = 10
                                                coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                            },
                                            onOpenChapter = {
                                                currentChapterId = 3
                                                screen = 11
                                            },
                                            onOpenQuizHub = {
                                                screen = 17
                                            },
                                            onAskAi = {
                                                aiQuery = "Can you help me understand Binary Search?"
                                                screen = 9
                                                coroutineScope.launch { pagerState.animateScrollToPage(3) }
                                            },
                                            onOpenProfile = {
                                                screen = 12
                                                coroutineScope.launch { pagerState.animateScrollToPage(4) }
                                            },
                                            onOpenVisualizer = {
                                                screen = 8
                                                coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                            },
                                            onOpenPuzzles = {
                                                screen = 19
                                            },
                                            onOpenSettings = {
                                                previousScreenBeforeSettings = 7
                                                screen = 14
                                            },
                                            onSelectTab = ::onSelectTab,
                                            showBottomBar = false
                                        )
                                        1 -> QuestMapScreen(
                                            learningViewModel = learningViewModel,
                                            onBack = {
                                                screen = 7
                                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                            },
                                            onSelectChapter = { chId ->
                                                currentChapterId = chId
                                                currentSubtopicId = null
                                                screen = 11
                                            },
                                            onSelectSubtopic = { subId ->
                                                currentSubtopicId = subId
                                                currentCatalogueLessonId = "${subId}_l1"
                                                previousScreenBeforeLesson = 10
                                                screen = 15
                                            },
                                            onOpenLearningResources = { topicName ->
                                                previousScreenBeforeResources = 10
                                                currentResourceTopic = topicName
                                                screen = 16
                                            },
                                            onSelectTab = ::onSelectTab,
                                            showBottomBar = false
                                        )
                                        2 -> AlgorithmVisualizerScreen(
                                            viewModel = visualizerViewModel,
                                            subtopicId = currentSubtopicId ?: AdventureRoadmapRepository.getPrimaryVisualizerSlugForChapter(currentChapterId),
                                            onBack = {
                                                if (previousScreenBeforeLesson == 15) {
                                                    screen = 15
                                                } else if (previousScreenBeforeLesson == 11) {
                                                    screen = 11
                                                } else {
                                                    screen = 7
                                                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                                }
                                            },
                                            onAskAi = { query ->
                                                aiQuery = query
                                                screen = 9
                                                coroutineScope.launch { pagerState.animateScrollToPage(3) }
                                            },
                                            onSelectTab = ::onSelectTab,
                                            showBottomBar = false,
                                            questMode = isDailyQuestMode,
                                            onQuestComplete = if (isDailyQuestMode) {
                                                {
                                                    dailyQuestProgress = questProgressManager.markVisualizeCompleted(activeDailyQuest.questId)
                                                    if (dailyQuestProgress.questCompleted) {
                                                        screen = 21
                                                    }
                                                }
                                            } else null
                                        )
                                        3 -> QuestAiChatScreen(
                                            viewModel = aiChatViewModel,
                                            onBack = {
                                                screen = 7
                                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                            },
                                            initialQuery = aiQuery,
                                            onConsumeInitialQuery = { aiQuery = "" },
                                            onSelectTab = ::onSelectTab,
                                            showBottomBar = false
                                        )
                                        4 -> ProfileScreen(
                                            viewModel = profileViewModel,
                                            onBack = {
                                                screen = 7
                                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                            },
                                            onOpenSettings = {
                                                previousScreenBeforeSettings = 12
                                                screen = 14
                                            },
                                            onLogout = {
                                                authViewModel.logout {
                                                    ReminderScheduler.cancelAllReminders(applicationContext)
                                                    profileViewModel.clearState()
                                                    dashboardViewModel.clearState()
                                                    learningViewModel.clearState()
                                                    learningResourceViewModel.clearState()
                                                    aiChatViewModel.clearState()
                                                    quizViewModel.reset()
                                                    currentSubtopicId = null
                                                    currentCatalogueLessonId = null
                                                    currentResourceTopic = null
                                                    coroutineScope.launch {
                                                        pagerState.scrollToPage(0)
                                                    }
                                                    screen = 5
                                                }
                                            },
                                            onSelectTab = ::onSelectTab,
                                            showBottomBar = false
                                        )
                                    }
                                }

                                AlgoQuestBottomBar(
                                    selectedTab = screenToTab(screen),
                                    onSelectTab = ::onSelectTab
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
