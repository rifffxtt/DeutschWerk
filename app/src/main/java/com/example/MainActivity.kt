package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.GermanTtsManager
import com.example.data.curriculum.CurriculumProvider
import com.example.data.local.DeutschDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.repository.LearningRepository
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.GrammarAppendixScreen
import com.example.ui.screens.GrammarLessonScreen
import com.example.ui.screens.HeuteScreen
import com.example.ui.screens.KapitelListScreen
import com.example.ui.screens.MistakeReviewScreen
import com.example.ui.screens.MockExamHubScreen
import com.example.ui.screens.MockExamRunnerScreen
import com.example.ui.screens.ProfilScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WortschatzScreen
import com.example.ui.theme.DeutschA1Theme
import com.example.ui.theme.LocalArticleColors
import com.example.viewmodel.MainViewModel

private object NavRoutes {
    const val HEUTE = "heute"
    const val KAPITEL = "kapitel"
    const val WORTSCHATZ = "wortschatz"
    const val ARENA = "arena"
    const val PROFIL = "profil"
    const val CHAPTER_DETAIL = "chapter/{chapterId}"
    const val EXAMS_HUB = "exams"
    const val EXAM_RUNNER = "exam/{examId}"
    const val APPENDIX = "appendix"
    const val GRAMMAR_LESSON = "grammar_lesson/{lessonId}"
    const val MISTAKES = "mistakes"
    const val SETTINGS = "settings"

    fun chapterDetail(id: Int) = "chapter/$id"
    fun examRunner(id: String) = "exam/$id"
    fun grammarLesson(id: String) = "grammar_lesson/$id"
}

private data class TopTabDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val topTabs = listOf(
    TopTabDestination(NavRoutes.HEUTE, "Today", Icons.Rounded.Home, Icons.Outlined.Home),
    TopTabDestination(NavRoutes.KAPITEL, "Chapters", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TopTabDestination(NavRoutes.WORTSCHATZ, "Vocab", Icons.Rounded.Translate, Icons.Outlined.Translate),
    TopTabDestination(NavRoutes.ARENA, "Arena", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    TopTabDestination(NavRoutes.PROFIL, "Profile", Icons.Rounded.Person, Icons.Outlined.Person),
)

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: GermanTtsManager
    private lateinit var repository: LearningRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = DeutschDatabase.getInstance(applicationContext)
        val prefs = UserPreferencesDataStore(applicationContext)
        repository = LearningRepository(applicationContext, db.progressDao(), prefs)
        ttsManager = GermanTtsManager(applicationContext)

        setContent {
            DeutschA1Theme {
                val mainViewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(repository, ttsManager),
                )
                DeutschA1AppShell(viewModel = mainViewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::ttsManager.isInitialized) {
            ttsManager.shutdown()
        }
    }
}

@Composable
private fun DeutschA1AppShell(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val wortschatzFilter by viewModel.wortschatzState.collectAsStateWithLifecycle()
    val arenaState by viewModel.arenaState.collectAsStateWithLifecycle()
    val examState by viewModel.examSessionState.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val isTopLevelRoute = currentRoute in topTabs.map { it.route }

    val navigateToTab: (String) -> Unit = { route ->
        viewModel.stopSpeech()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    Column {
                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = LocalArticleColors.current.hairline,
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            topTabs.forEach { tab ->
                                val selected = backStackEntry?.destination?.hierarchy?.any {
                                    it.route == tab.route
                                } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTopLevelRoute && useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .safeDrawingPadding(),
                    ) {
                        topTabs.forEach { tab ->
                            val selected = backStackEntry?.destination?.hierarchy?.any {
                                it.route == tab.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp),
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(
                            if (!isTopLevelRoute || useNavRail) Modifier.navigationBarsPadding() else Modifier,
                        ),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.HEUTE,
                    ) {
                        composable(NavRoutes.HEUTE) {
                            HeuteScreen(
                                chapters = viewModel.chapters,
                                mockExams = viewModel.mockExams,
                                progress = uiState.progress,
                                vocabCount = uiState.vocabulary.size,
                                onOpenChapter = { chId ->
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.chapterDetail(chId))
                                },
                                onOpenExamsHub = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.EXAMS_HUB)
                                },
                                onOpenExam = { examId ->
                                    viewModel.startExamSession(examId)
                                    navController.navigate(NavRoutes.examRunner(examId))
                                },
                                onOpenAppendix = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.APPENDIX)
                                },
                                onOpenGrammarLesson = { lessonId ->
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.grammarLesson(lessonId))
                                },
                                onOpenMistakes = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.MISTAKES)
                                },
                                onOpenArena = { navigateToTab(NavRoutes.ARENA) },
                                onOpenWortschatz = { navigateToTab(NavRoutes.WORTSCHATZ) },
                            )
                        }

                        composable(NavRoutes.KAPITEL) {
                            KapitelListScreen(
                                chapters = viewModel.chapters,
                                plattformen = viewModel.plattformen,
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onSpeakGerman = viewModel::speakGerman,
                                onSubmitPractice = viewModel::submitPracticeExercise,
                                onOpenChapter = { chId ->
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.chapterDetail(chId))
                                },
                                onOpenAppendix = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.APPENDIX)
                                },
                            )
                        }

                        composable(NavRoutes.WORTSCHATZ) {
                            val filtered = remember(
                                uiState.vocabulary,
                                wortschatzFilter.query,
                                wortschatzFilter.selectedChapter,
                                wortschatzFilter.articleFilter,
                                wortschatzFilter.selectedTheme,
                                wortschatzFilter.bookmarkedOnly,
                                uiState.progress.vocabMasteryMap,
                            ) {
                                viewModel.filteredVocabulary()
                            }
                            WortschatzScreen(
                                allVocab = uiState.vocabulary,
                                filteredVocab = filtered,
                                filterState = wortschatzFilter,
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onQueryChange = viewModel::updateVocabQuery,
                                onSelectChapter = viewModel::selectVocabChapter,
                                onSelectArticle = viewModel::selectArticleFilter,
                                onToggleBookmarkedOnly = viewModel::toggleBookmarkedOnly,
                                onSelectStudyMode = viewModel::selectVocabStudyMode,
                                onStartQuickQuiz = viewModel::startVocabQuickQuiz,
                                onAnswerQuickQuiz = viewModel::answerVocabQuickQuiz,
                                onNextQuickQuiz = viewModel::nextVocabQuickQuiz,
                                onFlipFlashcard = viewModel::flipFlashcard,
                                onStepFlashcard = viewModel::stepFlashcard,
                                onCycleMastery = viewModel::cycleVocabMastery,
                                onSetMastery = viewModel::setVocabMastery,
                                onToggleBookmark = viewModel::toggleVocabBookmark,
                                onSpeakGerman = viewModel::speakGerman,
                            )
                        }

                        composable(NavRoutes.ARENA) {
                            ArenaScreen(
                                arenaState = arenaState,
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onStartMode = viewModel::startArenaMode,
                                onExitMode = viewModel::exitArenaMode,
                                onSubmitArticle = viewModel::submitArticleBlitzAnswer,
                                onToggleSentenceToken = viewModel::toggleSentenceToken,
                                onClearSentenceTokens = viewModel::clearSentenceTokens,
                                onSubmitSentence = viewModel::submitSentenceBuilder,
                                onSubmitOption = viewModel::submitArenaOption,
                                onAdvanceQuestion = viewModel::advanceArenaQuestion,
                                onSpeakGerman = viewModel::speakGerman,
                            )
                        }

                        composable(NavRoutes.PROFIL) {
                            ProfilScreen(
                                progress = uiState.progress,
                                totalVocabCount = uiState.vocabulary.size,
                                onOpenSettings = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.SETTINGS)
                                },
                                onOpenExamsHub = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.EXAMS_HUB)
                                },
                                onOpenAppendix = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.APPENDIX)
                                },
                            )
                        }

                        composable(NavRoutes.SETTINGS) {
                            SettingsScreen(
                                progress = uiState.progress,
                                ttsReady = uiState.ttsReady,
                                ttsStatusMessage = uiState.ttsStatusMessage,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onSaveSettings = viewModel::updateProfileSettings,
                                onTestTts = {
                                    viewModel.speakGerman(
                                        "Guten Tag! Willkommen bei DeutschWerk. Viel Erfolg beim Deutschlernen!",
                                        "profile_test_tts",
                                    )
                                },
                                onResetProgress = viewModel::resetAllProgress,
                            )
                        }

                        composable(
                            route = NavRoutes.CHAPTER_DETAIL,
                            arguments = listOf(navArgument("chapterId") { type = NavType.IntType }),
                        ) { entry ->
                            val chId = entry.arguments?.getInt("chapterId") ?: 1
                            val chapter = CurriculumProvider.getChapter(chId)
                            ChapterDetailScreen(
                                chapter = chapter,
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onSpeakGerman = viewModel::speakGerman,
                                onMarkLearnCompleted = viewModel::markLearnSectionCompleted,
                                onSubmitPractice = viewModel::submitPracticeExercise,
                            )
                        }

                        composable(NavRoutes.EXAMS_HUB) {
                            MockExamHubScreen(
                                exams = viewModel.mockExams,
                                progress = uiState.progress,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onOpenExam = { examId ->
                                    viewModel.startExamSession(examId)
                                    navController.navigate(NavRoutes.examRunner(examId))
                                },
                            )
                        }

                        composable(
                            route = NavRoutes.EXAM_RUNNER,
                            arguments = listOf(navArgument("examId") { type = NavType.StringType }),
                        ) { entry ->
                            val examId = entry.arguments?.getString("examId") ?: viewModel.mockExams.first().id
                            val exam = viewModel.mockExams.firstOrNull { it.id == examId } ?: viewModel.mockExams.first()
                            MockExamRunnerScreen(
                                exam = exam,
                                sessionState = examState,
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onPlayExamAudio = viewModel::playExamAudioPrompt,
                                onSelectAndSubmitQuestion = viewModel::selectAndSubmitExamQuestion,
                                onFinishQuestionExam = viewModel::finishQuestionBasedExam,
                                onUpdateFormField = viewModel::updateExamFormField,
                                onCheckFormExam = viewModel::checkFormExam,
                                onUpdateEmailDraft = viewModel::updateEmailDraft,
                                onEvaluateEmail = viewModel::evaluateAndSaveEmail,
                                onMarkSpeakingPracticed = viewModel::markSpeakingPracticed,
                                onSpeakGerman = viewModel::speakGerman,
                            )
                        }

                        composable(NavRoutes.APPENDIX) {
                            GrammarAppendixScreen(
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onSpeakGerman = viewModel::speakGerman,
                                onOpenLesson = { lessonId ->
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.grammarLesson(lessonId))
                                },
                            )
                        }

                        composable(
                            route = NavRoutes.GRAMMAR_LESSON,
                            arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
                        ) { entry ->
                            val lessonId = entry.arguments?.getString("lessonId") ?: viewModel.grammarLessons.first().id
                            val lesson = CurriculumProvider.getGrammarLesson(lessonId)
                            GrammarLessonScreen(
                                lesson = lesson,
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onSpeakGerman = viewModel::speakGerman,
                                onMarkLearned = viewModel::markGrammarLessonLearned,
                                onSubmitPractice = viewModel::submitPracticeExercise,
                                onOpenNextLesson = { nextId ->
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.grammarLesson(nextId)) {
                                        popUpTo(NavRoutes.GRAMMAR_LESSON) { inclusive = true }
                                    }
                                },
                            )
                        }

                        composable(NavRoutes.MISTAKES) {
                            MistakeReviewScreen(
                                progress = uiState.progress,
                                activeUtteranceKey = uiState.activeUtteranceKey,
                                onBack = {
                                    viewModel.stopSpeech()
                                    navController.popBackStack()
                                },
                                onSpeakGerman = viewModel::speakGerman,
                                onSubmitPractice = viewModel::submitPracticeExercise,
                                onOpenGrammarLab = {
                                    viewModel.stopSpeech()
                                    navController.navigate(NavRoutes.APPENDIX)
                                },
                                onOpenArena = { navigateToTab(NavRoutes.ARENA) },
                            )
                        }
                    }
                }
            }
        }
    }
}
