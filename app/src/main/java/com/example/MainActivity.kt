package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.configureAppCheck
import com.example.ui.ActiveOverlay
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.BurstFxOverlay
import com.example.ui.components.tvFocusRing
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ExploreHubScreen
import com.example.ui.screens.GamePlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.TeacherPanelScreen
import com.example.ui.screens.TestsAndAssetsScreen
import com.example.ui.screens.WorkshopScreen
import com.example.ui.screens.ZekiAiTeacherScreen
import com.example.ui.theme.AkilliZekaTheme
import com.example.ui.theme.AppThemeOption

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // REQUIRED: Configure Firebase App Check with launch intent before setContent / ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val activeTheme = AppThemeOption.fromKey(settings.themeKey)
            val baseDensity = LocalDensity.current
            val effectiveDensity = remember(baseDensity, settings.largeTextEnabled, settings.dyslexiaFriendlyEnabled) {
                val scaleMult = when {
                    settings.largeTextEnabled -> 1.18f
                    settings.dyslexiaFriendlyEnabled -> 1.08f
                    else -> 1.0f
                }
                if (scaleMult > 1.0f) {
                    Density(baseDensity.density, fontScale = baseDensity.fontScale * scaleMult)
                } else {
                    baseDensity
                }
            }
            CompositionLocalProvider(LocalDensity provides effectiveDensity) {
                AkilliZekaTheme(
                    themeOption = activeTheme,
                    colorBlindFriendly = settings.colorBlindFriendly,
                ) {
                    AkilliZekaRoot(viewModel = viewModel, activeTheme = activeTheme)
                }
            }
        }
    }
}

@Composable
private fun AkilliZekaRoot(
    viewModel: MainViewModel,
    activeTheme: AppThemeOption,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.startTelemetry()
                Lifecycle.Event.ON_PAUSE -> viewModel.stopTelemetry()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopTelemetry()
        }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeOverlay by viewModel.activeOverlay.collectAsStateWithLifecycle()
    val exploreInitialSection by viewModel.exploreInitialSection.collectAsStateWithLifecycle()
    val aiTeacherMessages by viewModel.aiTeacherMessages.collectAsStateWithLifecycle()
    val aiTeacherLoading by viewModel.aiTeacherLoading.collectAsStateWithLifecycle()
    val aiTeacherStreaming by viewModel.aiTeacherStreaming.collectAsStateWithLifecycle()
    val parentAssistantReply by viewModel.parentAssistantReply.collectAsStateWithLifecycle()
    val parentAssistantError by viewModel.parentAssistantError.collectAsStateWithLifecycle()
    val parentAssistantLoading by viewModel.parentAssistantLoading.collectAsStateWithLifecycle()
    val workshopCreations by viewModel.workshopCreations.collectAsStateWithLifecycle()
    val screenFreeLogs by viewModel.screenFreeLogs.collectAsStateWithLifecycle()
    val storyProgress by viewModel.storyProgress.collectAsStateWithLifecycle()
    val classrooms by viewModel.classrooms.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allAssignments by viewModel.allAssignments.collectAsStateWithLifecycle()
    val customQuestions by viewModel.customQuestions.collectAsStateWithLifecycle()
    val quality by viewModel.qualityState.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetryState.collectAsStateWithLifecycle()
    val assetState by viewModel.assetPipelineState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val benchmarkResult by viewModel.benchmarkResult.collectAsStateWithLifecycle()
    val isBenchmarking by viewModel.isBenchmarking.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
    val completedCount by viewModel.completedCount.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val totalScore by viewModel.totalScore.collectAsStateWithLifecycle()
    val bestStreak by viewModel.bestStreak.collectAsStateWithLifecycle()
    val factIndex by viewModel.factIndex.collectAsStateWithLifecycle()
    val homeZekiSpeaking by viewModel.homeZekiSpeaking.collectAsStateWithLifecycle()
    val homeZekiMood by viewModel.homeZekiMood.collectAsStateWithLifecycle()
    val burstEvent by viewModel.burstEvent.collectAsStateWithLifecycle()
    val checkpoint by viewModel.checkpoint.collectAsStateWithLifecycle()
    val telemetryEvents by viewModel.telemetryEvents.collectAsStateWithLifecycle()
    val purgeToast by viewModel.lastPurgeToast.collectAsStateWithLifecycle()
    val childProfiles by viewModel.childProfiles.collectAsStateWithLifecycle()
    val activeChild by viewModel.activeChild.collectAsStateWithLifecycle()
    val restrictions by viewModel.restrictions.collectAsStateWithLifecycle()
    val developmentReport by viewModel.developmentReport.collectAsStateWithLifecycle()
    val lastPdfResult by viewModel.lastPdfResult.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(purgeToast) {
        if (purgeToast != null) {
            snackbarHostState.showSnackbar(purgeToast!!)
            viewModel.clearPurgeToast()
        }
    }

    val progressMap = remember(allProgress) { allProgress.associateBy { it.gameId } }

    Box(modifier = Modifier.fillMaxSize()) {
        if (activeGame != null) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    GamePlayerScreen(
                        game = activeGame!!,
                        quality = quality,
                        telemetry = telemetry,
                        assetState = assetState,
                        onAnswer = viewModel::answerQuestion,
                        onRetry = viewModel::retryCurrentQuestion,
                        onReadAloud = viewModel::readCurrentQuestionAloud,
                        onToggleHint = viewModel::toggleHint,
                        onNext = viewModel::nextQuestion,
                        onNextGame = { nextId -> viewModel.startGame(nextId) },
                        onExit = viewModel::exitActiveGame,
                        modifier = Modifier.widthIn(max = 780.dp),
                    )
                }
            }
        } else if (activeOverlay != ActiveOverlay.NONE) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when (activeOverlay) {
                        ActiveOverlay.AI_TEACHER -> ZekiAiTeacherScreen(
                            activeChild = activeChild,
                            quality = quality,
                            messages = aiTeacherMessages,
                            isLoading = aiTeacherLoading,
                            streamingText = aiTeacherStreaming,
                            onSendMessage = viewModel::sendAiTeacherMessage,
                            onSpeakText = { txt -> viewModel.voiceEngine.speak(txt) },
                            onClearChat = viewModel::clearAiTeacherChat,
                            onBack = viewModel::closeOverlay,
                            modifier = Modifier.widthIn(max = 860.dp),
                        )
                        ActiveOverlay.WORKSHOP -> WorkshopScreen(
                            creations = workshopCreations,
                            onSaveCreation = viewModel::saveWorkshopCreation,
                            onDeleteCreation = viewModel::deleteWorkshopCreation,
                            onPlayBeatTone = { step -> viewModel.soundFx.playBeatTone(step) },
                            onBack = viewModel::closeOverlay,
                            modifier = Modifier.widthIn(max = 860.dp),
                        )
                        ActiveOverlay.TEACHER_PANEL -> TeacherPanelScreen(
                            classrooms = classrooms,
                            students = allStudents,
                            assignments = allAssignments,
                            onAddClassroom = viewModel::addClassroom,
                            onDeleteClassroom = viewModel::deleteClassroom,
                            onAddStudent = viewModel::addStudent,
                            onDeleteStudent = viewModel::deleteStudent,
                            onAddAssignment = viewModel::addAssignment,
                            onIncrementAssignment = viewModel::incrementAssignment,
                            onDeleteAssignment = viewModel::deleteAssignment,
                            onBack = viewModel::closeOverlay,
                            modifier = Modifier.widthIn(max = 860.dp),
                        )
                        ActiveOverlay.NONE -> Unit
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                val navItems = listOf(
                    NavItemData(AppTab.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home, Icons.Outlined.Home),
                    NavItemData(AppTab.CATALOG, stringResource(R.string.nav_catalog), Icons.Rounded.Games, Icons.Outlined.Games),
                    NavItemData(AppTab.EXPLORE, stringResource(R.string.nav_explore), Icons.Rounded.Explore, Icons.Outlined.Explore),
                    NavItemData(AppTab.PARENT, stringResource(R.string.nav_parent), Icons.Rounded.SupervisorAccount, Icons.Outlined.SupervisorAccount),
                    NavItemData(AppTab.PERF, stringResource(R.string.nav_perf), Icons.Rounded.Speed, Icons.Outlined.Speed),
                    NavItemData(AppTab.TESTS, stringResource(R.string.nav_tests), Icons.Rounded.BugReport, Icons.Outlined.BugReport),
                )

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                            ) {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier
                                            .tvFocusRing(RoundedCornerShape(12.dp))
                                            .testTag("nav_${item.tab.labelRes}"),
                                    )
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
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets(0)),
                            ) {
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier
                                            .tvFocusRing(RoundedCornerShape(12.dp))
                                            .testTag("rail_${item.tab.labelRes}"),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            val contentMod = Modifier.widthIn(max = 920.dp)
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + slideInVertically { it / 28 }) togetherWith
                                        fadeOut(tween(150))
                                },
                                label = "tab_transition",
                            ) { tab ->
                                when (tab) {
                                    AppTab.HOME -> HomeScreen(
                                        activeChild = activeChild,
                                        developmentReport = developmentReport,
                                        simpleModeEnabled = settings.simpleModeEnabled,
                                        quality = quality,
                                        telemetry = telemetry,
                                        assetState = assetState,
                                        checkpoint = checkpoint,
                                        allProgress = allProgress,
                                        completedCount = completedCount,
                                        totalStars = totalStars,
                                        totalScore = totalScore,
                                        bestStreak = bestStreak,
                                        hasRunBenchmark = settings.lastBenchmarkScore > 0,
                                        soundEnabled = settings.soundEffectsEnabled,
                                        activeTheme = activeTheme,
                                        factIndex = factIndex,
                                        homeZekiSpeaking = homeZekiSpeaking,
                                        homeZekiMood = homeZekiMood,
                                        onQuickPlay = { viewModel.startGame(checkpoint?.gameId ?: 1) },
                                        onRandomChallenge = viewModel::startRandomChallenge,
                                        onResumeCheckpoint = viewModel::resumeCheckpoint,
                                        onOpenWorld = { worldId ->
                                            viewModel.soundFx.playClick()
                                            viewModel.setWorldFilter(worldId)
                                            viewModel.selectTab(AppTab.CATALOG)
                                        },
                                        onOpenParent = { viewModel.selectTab(AppTab.PARENT) },
                                        onOpenPerf = { viewModel.selectTab(AppTab.PERF) },
                                        onOpenAiTeacher = { viewModel.openOverlay(ActiveOverlay.AI_TEACHER) },
                                        onOpenWorkshop = { viewModel.openOverlay(ActiveOverlay.WORKSHOP) },
                                        onOpenTeacherPanel = { viewModel.openOverlay(ActiveOverlay.TEACHER_PANEL) },
                                        onOpenExplore = { section -> viewModel.openExploreSection(section) },
                                        onOpenCatalog = { viewModel.selectTab(AppTab.CATALOG) },
                                        onToggleSound = { viewModel.setSoundEffects(!settings.soundEffectsEnabled) },
                                        onSelectTheme = viewModel::selectTheme,
                                        onPokeZeki = viewModel::pokeHomeZeki,
                                        onPrevFact = viewModel::prevFactCard,
                                        onNextFact = viewModel::nextFactCard,
                                        modifier = contentMod,
                                    )
                                    AppTab.EXPLORE -> ExploreHubScreen(
                                        totalStars = totalStars,
                                        initialSection = exploreInitialSection,
                                        screenFreeLogs = screenFreeLogs,
                                        storyProgress = storyProgress,
                                        onOpenWorld = { wId ->
                                            viewModel.soundFx.playClick()
                                            viewModel.setWorldFilter(wId)
                                            viewModel.selectTab(AppTab.CATALOG)
                                        },
                                        onStartAssessment = { _, gameId -> viewModel.startGame(gameId) },
                                        onOpenAiTeacher = { viewModel.openOverlay(ActiveOverlay.AI_TEACHER) },
                                        onOpenWorkshop = { viewModel.openOverlay(ActiveOverlay.WORKSHOP) },
                                        onReadStoryAloud = { txt -> viewModel.voiceEngine.speak(txt) },
                                        onCompleteStory = viewModel::completeStory,
                                        onToggleScreenFree = viewModel::toggleScreenFreeActivity,
                                        modifier = contentMod,
                                    )
                                    AppTab.CATALOG -> CatalogScreen(
                                        state = catalogState,
                                        progressMap = progressMap,
                                        activeResidentCount = assetState.activeEntries.size,
                                        onQueryChange = viewModel::setCatalogQuery,
                                        onSelectWorld = { id ->
                                            viewModel.soundFx.playClick()
                                            viewModel.setWorldFilter(id)
                                        },
                                        onSelectAgeGroup = viewModel::setAgeFilter,
                                        onSelectDifficulty = viewModel::setDifficultyFilter,
                                        onLoadMore = {
                                            viewModel.soundFx.playClick()
                                            viewModel.loadMoreCatalogGames()
                                        },
                                        onPlayGame = { id -> viewModel.startGame(id) },
                                        modifier = contentMod,
                                    )
                                    AppTab.PARENT -> ParentDashboardScreen(
                                        profiles = childProfiles,
                                        activeChild = activeChild,
                                        report = developmentReport,
                                        restrictions = restrictions,
                                        settings = settings,
                                        lastPdfResult = lastPdfResult,
                                        assistantReply = parentAssistantReply,
                                        assistantError = parentAssistantError,
                                        assistantLoading = parentAssistantLoading,
                                        customQuestions = customQuestions,
                                        onSelectChild = viewModel::selectChildProfile,
                                        onAddChild = viewModel::addChildProfile,
                                        onDeleteChild = viewModel::deleteChildProfile,
                                        onUpdateDailyLimit = viewModel::updateChildDailyLimit,
                                        onToggleCategoryAllowed = viewModel::setCategoryAllowed,
                                        onStartWorld = { wId ->
                                            viewModel.soundFx.playClick()
                                            viewModel.setWorldFilter(wId)
                                            viewModel.selectTab(AppTab.CATALOG)
                                        },
                                        onExportPdf = { viewModel.exportPdfReport(context) },
                                        onSharePdf = { viewModel.shareLastPdf(context) },
                                        onAskAssistant = viewModel::askParentAssistant,
                                        onOpenTeacherPanel = { viewModel.openOverlay(ActiveOverlay.TEACHER_PANEL) },
                                        onAddCustomQuestion = viewModel::addCustomQuestion,
                                        onToggleCustomQuestionPublished = viewModel::toggleCustomQuestionPublished,
                                        onDeleteCustomQuestion = viewModel::deleteCustomQuestion,
                                        onWipeChildData = viewModel::wipeActiveChildData,
                                        onSetVoiceGuidance = viewModel::setVoiceGuidance,
                                        onSetSpeechRate = viewModel::setSpeechRate,
                                        onSetLargeText = viewModel::setLargeText,
                                        onSetDyslexiaFriendly = viewModel::setDyslexiaFriendly,
                                        onSetAnimationSpeed = viewModel::setAnimationSpeed,
                                        onSetColorBlindFriendly = viewModel::setColorBlindFriendly,
                                        onSetSimpleMode = viewModel::setSimpleMode,
                                        modifier = contentMod,
                                    )
                                    AppTab.PERF -> PerformanceScreen(
                                        quality = quality,
                                        telemetry = telemetry,
                                        settings = settings,
                                        benchmarkResult = benchmarkResult,
                                        updateState = updateState,
                                        isBenchmarking = isBenchmarking,
                                        onSetAutoProfile = viewModel::setAutoProfile,
                                        onSelectProfile = viewModel::selectManualProfile,
                                        onSetDynamicScaling = viewModel::setDynamicScaling,
                                        onSetThermalThrottle = viewModel::setThermalThrottle,
                                        onSetSoundEffects = viewModel::setSoundEffects,
                                        onSetAutoUpdate = viewModel::setAutoUpdateEnabled,
                                        onCheckUpdates = viewModel::checkForUpdatesManual,
                                        onOpenStore = { viewModel.updateManager.openStoreListing(context) },
                                        onSetTargetFpsOverride = viewModel::setTargetFpsOverride,
                                        onRunBenchmark = viewModel::runBenchmark,
                                        onToggleStressTest = viewModel::toggleStressTest,
                                        onPurgeCache = { viewModel.purgeCacheNow(aggressive = false) },
                                        onResetDqs = viewModel::resetDegradationStep,
                                        modifier = contentMod,
                                    )
                                    AppTab.TESTS -> TestsAndAssetsScreen(
                                        assetState = assetState,
                                        telemetry = telemetry,
                                        events = telemetryEvents,
                                        onAggressivePurge = { viewModel.purgeCacheNow(aggressive = true) },
                                        onClearLogs = viewModel::clearTelemetryLogs,
                                        modifier = contentMod,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Global zero-allocation dynamic confetti/spark burst overlay
        BurstFxOverlay(
            event = burstEvent,
            maxParticles = quality.effectiveMaxParticles.coerceAtLeast(14),
        )
    }
}

private data class NavItemData(
    val tab: AppTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
)
