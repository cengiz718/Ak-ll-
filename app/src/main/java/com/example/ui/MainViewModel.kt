package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AkilliZekaApp
import com.example.data.AgeGroup
import com.example.data.ContentHub
import com.example.data.GameCatalog
import com.example.data.GameModuleDescriptor
import com.example.data.GameSessionPacket
import com.example.data.local.AssignmentEntity
import com.example.data.local.AttemptMetricEntity
import com.example.data.local.CategoryRestrictionEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.ClassroomEntity
import com.example.data.local.CustomQuestionEntity
import com.example.data.local.EngineSettingsEntity
import com.example.data.local.GameProgressEntity
import com.example.data.local.ScreenFreeLogEntity
import com.example.data.local.SessionCheckpointEntity
import com.example.data.local.StoryProgressEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TelemetryEventEntity
import com.example.data.local.WorkshopCreationEntity
import com.example.engine.AiChatMessage
import com.example.engine.AssetPipelineState
import com.example.engine.BenchmarkResult
import com.example.engine.ChildDevelopmentReport
import com.example.engine.ContentUpdateManager
import com.example.engine.ContentUpdateState
import com.example.engine.DevelopmentAnalyzer
import com.example.engine.DynamicQualityState
import com.example.engine.GraphicsProfile
import com.example.engine.LiveTelemetryState
import com.example.engine.PdfExportResult
import com.example.engine.PdfReportExporter
import com.example.engine.TelemetryProfiler
import com.example.engine.ZekiAiTutorEngine
import com.example.ui.screens.ExploreSection
import com.example.ui.components.BurstEvent
import com.example.ui.components.BurstStyle
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.AppThemeOption
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOk
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val labelRes: String) {
    HOME("home"),
    CATALOG("catalog"),
    EXPLORE("explore"),
    PARENT("parent"),
    PERF("perf"),
    TESTS("tests"),
}

enum class ActiveOverlay {
    NONE,
    AI_TEACHER,
    WORKSHOP,
    TEACHER_PANEL,
}

data class ActiveGameUiState(
    val packet: GameSessionPacket,
    val sessionKey: String? = null,
    val isLoadingAssets: Boolean = true,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isCorrect: Boolean? = null,
    val score: Int = 0,
    val streak: Int = 0,
    val showHint: Boolean = false,
    val hintUsedThisQuestion: Boolean = false,
    val retryCountThisQuestion: Int = 0,
    val questionShownAtMs: Long = System.currentTimeMillis(),
    val showMemoryPreview: Boolean = false,
    val isCompleted: Boolean = false,
    val earnedStars: Int = 0,
    val zekiMessage: String = "Hazırsan başlayalım!",
    val isZekiSpeaking: Boolean = true,
)

data class CatalogUiState(
    val selectedWorldId: String? = null,
    val selectedAgeGroup: AgeGroup = AgeGroup.ALL,
    val selectedDifficulty: Int = 0, // 0 = all
    val query: String = "",
    val items: List<GameModuleDescriptor> = emptyList(),
    val hasMore: Boolean = true,
    val loadedCount: Int = 0,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkilliZekaApp
    private val repository = app.repository
    private val memoryProfiler = app.memoryProfiler
    private val assetPipeline = app.assetPipeline
    val soundFx = app.soundFx
    val voiceEngine = app.voiceEngine
    val updateManager = ContentUpdateManager()
    val updateState: StateFlow<ContentUpdateState> = updateManager.state
    private val aiTutorEngine = ZekiAiTutorEngine()

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _activeOverlay = MutableStateFlow(ActiveOverlay.NONE)
    val activeOverlay: StateFlow<ActiveOverlay> = _activeOverlay.asStateFlow()

    private val _exploreInitialSection = MutableStateFlow(ExploreSection.CITY)
    val exploreInitialSection: StateFlow<ExploreSection> = _exploreInitialSection.asStateFlow()

    private val _aiTeacherMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiTeacherMessages: StateFlow<List<AiChatMessage>> = _aiTeacherMessages.asStateFlow()

    private val _aiTeacherLoading = MutableStateFlow(false)
    val aiTeacherLoading: StateFlow<Boolean> = _aiTeacherLoading.asStateFlow()

    private val _aiTeacherStreaming = MutableStateFlow("")
    val aiTeacherStreaming: StateFlow<String> = _aiTeacherStreaming.asStateFlow()

    private val _parentAssistantReply = MutableStateFlow("")
    val parentAssistantReply: StateFlow<String> = _parentAssistantReply.asStateFlow()

    private val _parentAssistantError = MutableStateFlow<String?>(null)
    val parentAssistantError: StateFlow<String?> = _parentAssistantError.asStateFlow()

    private val _parentAssistantLoading = MutableStateFlow(false)
    val parentAssistantLoading: StateFlow<Boolean> = _parentAssistantLoading.asStateFlow()

    private val _workshopCreations = MutableStateFlow<List<WorkshopCreationEntity>>(emptyList())
    val workshopCreations: StateFlow<List<WorkshopCreationEntity>> = _workshopCreations.asStateFlow()

    private val _screenFreeLogs = MutableStateFlow<List<ScreenFreeLogEntity>>(emptyList())
    val screenFreeLogs: StateFlow<List<ScreenFreeLogEntity>> = _screenFreeLogs.asStateFlow()

    private val _storyProgress = MutableStateFlow<List<StoryProgressEntity>>(emptyList())
    val storyProgress: StateFlow<List<StoryProgressEntity>> = _storyProgress.asStateFlow()

    val classrooms: StateFlow<List<ClassroomEntity>> = repository.classrooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allStudents: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allAssignments: StateFlow<List<AssignmentEntity>> = repository.allAssignments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val customQuestions: StateFlow<List<CustomQuestionEntity>> = repository.customQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _settings = MutableStateFlow(EngineSettingsEntity())
    val settings: StateFlow<EngineSettingsEntity> = _settings.asStateFlow()

    private val _childProfiles = MutableStateFlow<List<ChildProfileEntity>>(emptyList())
    val childProfiles: StateFlow<List<ChildProfileEntity>> = _childProfiles.asStateFlow()

    private val _activeChild = MutableStateFlow(
        ChildProfileEntity(id = 1, name = "Minik Kâşif", age = 7)
    )
    val activeChild: StateFlow<ChildProfileEntity> = _activeChild.asStateFlow()

    private val _activeMetrics = MutableStateFlow<List<AttemptMetricEntity>>(emptyList())
    private val _restrictions = MutableStateFlow<List<CategoryRestrictionEntity>>(emptyList())
    val restrictions: StateFlow<List<CategoryRestrictionEntity>> = _restrictions.asStateFlow()

    val developmentReport: StateFlow<ChildDevelopmentReport> = combine(
        _activeChild,
        _activeMetrics,
    ) { child, metrics ->
        DevelopmentAnalyzer.analyze(child, metrics)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        DevelopmentAnalyzer.analyze(_activeChild.value, emptyList()),
    )

    private val _lastPdfResult = MutableStateFlow<PdfExportResult?>(null)
    val lastPdfResult: StateFlow<PdfExportResult?> = _lastPdfResult.asStateFlow()

    private val _burstEvent = MutableStateFlow<BurstEvent?>(null)
    val burstEvent: StateFlow<BurstEvent?> = _burstEvent.asStateFlow()

    private val _factIndex = MutableStateFlow(0)
    val factIndex: StateFlow<Int> = _factIndex.asStateFlow()

    private val _bestStreak = MutableStateFlow(0)
    val bestStreak: StateFlow<Int> = _bestStreak.asStateFlow()

    private val _homeZekiSpeaking = MutableStateFlow(false)
    val homeZekiSpeaking: StateFlow<Boolean> = _homeZekiSpeaking.asStateFlow()

    private val _homeZekiMood = MutableStateFlow("Merhaba! Bana dokunabilirsin.")
    val homeZekiMood: StateFlow<String> = _homeZekiMood.asStateFlow()

    private val _qualityState = MutableStateFlow(
        DynamicQualityState.compute(
            base = memoryProfiler.captureSnapshot().recommendedProfile,
            step = 0,
            reason = "Başlangıç RAM analizi",
        )
    )
    val qualityState: StateFlow<DynamicQualityState> = _qualityState.asStateFlow()

    private val _benchmarkResult = MutableStateFlow<BenchmarkResult?>(null)
    val benchmarkResult: StateFlow<BenchmarkResult?> = _benchmarkResult.asStateFlow()

    private val _isBenchmarking = MutableStateFlow(false)
    val isBenchmarking: StateFlow<Boolean> = _isBenchmarking.asStateFlow()

    private val _catalogState = MutableStateFlow(
        CatalogUiState(
            items = GameCatalog.loadPage(null, AgeGroup.ALL, 0, "", null, 0, GameCatalog.PAGE_SIZE),
            hasMore = true,
            loadedCount = GameCatalog.PAGE_SIZE,
        )
    )
    val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

    private val _activeGame = MutableStateFlow<ActiveGameUiState?>(null)
    val activeGame: StateFlow<ActiveGameUiState?> = _activeGame.asStateFlow()

    private val _lastPurgeToast = MutableStateFlow<String?>(null)
    val lastPurgeToast: StateFlow<String?> = _lastPurgeToast.asStateFlow()

    val assetPipelineState: StateFlow<AssetPipelineState> = assetPipeline.state
    val allProgress: StateFlow<List<GameProgressEntity>> = repository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val completedCount: StateFlow<Int> = repository.completedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val totalStars: StateFlow<Int> = repository.totalStars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val totalScore: StateFlow<Int> = repository.totalScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val checkpoint: StateFlow<SessionCheckpointEntity?> = repository.checkpoint
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val telemetryEvents: StateFlow<List<TelemetryEventEntity>> = repository.telemetryEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val telemetryProfiler = TelemetryProfiler(
        context = application,
        memoryProfiler = memoryProfiler,
        onBottleneck = { record ->
            viewModelScope.launch {
                repository.logTelemetry(
                    severity = record.severity,
                    category = record.category,
                    title = record.title,
                    detail = record.detail,
                    ramUsedMb = record.ramUsedMb,
                    fpsSnapshot = record.fpsSnapshot,
                )
            }
        },
        onRequestDegrade = { reason, delta ->
            adjustDegradationStep(delta, reason)
        },
    )
    val telemetryState: StateFlow<LiveTelemetryState> = telemetryProfiler.state

    private var metricsObserverJob: Job? = null
    private var restrictionsObserverJob: Job? = null
    private var workshopObserverJob: Job? = null
    private var screenFreeObserverJob: Job? = null
    private var storyObserverJob: Job? = null
    private var speechJob: Job? = null
    private var streamJob: Job? = null
    private var memoryHideJob: Job? = null
    private var sessionNonce = 0
    private var gameOpenedAtMs = 0L

    init {
        val snap = memoryProfiler.captureSnapshot()
        assetPipeline.configure(snap.recommendedProfile, snap.textureCompressionLabel)

        viewModelScope.launch {
            val defaultChild = repository.ensureDefaultChildProfile()
            val saved = repository.getSettingsOrDefault()
            val resolvedSettings = if (saved.activeChildId <= 0L) saved.copy(activeChildId = defaultChild.id) else saved
            _settings.value = resolvedSettings
            syncQualityFromSettings(resolvedSettings)

            repository.childProfiles.collect { list ->
                if (list.isEmpty()) return@collect
                _childProfiles.value = list
                val picked = list.firstOrNull { it.id == _settings.value.activeChildId } ?: list.first()
                if (_activeChild.value.id != picked.id || _activeChild.value != picked) {
                    val childChanged = _activeChild.value.id != picked.id
                    _activeChild.value = picked
                    if (childChanged || metricsObserverJob == null) {
                        attachChildObservers(picked.id)
                    }
                }
            }
        }

        viewModelScope.launch {
            repository.settings.collect { entity ->
                val resolved = entity ?: EngineSettingsEntity()
                _settings.value = resolved
                syncQualityFromSettings(resolved)
                val picked = _childProfiles.value.firstOrNull { it.id == resolved.activeChildId }
                if (picked != null && picked.id != _activeChild.value.id) {
                    _activeChild.value = picked
                    attachChildObservers(picked.id)
                }
            }
        }

        viewModelScope.launch {
            val saved = repository.getSettingsOrDefault()
            updateManager.setAutoCheckEnabled(saved.autoUpdateEnabled)
            if (saved.autoUpdateEnabled) {
                val res = updateManager.checkForUpdates(autoTriggered = true, enabled = true)
                repository.logTelemetry(
                    severity = "INFO",
                    category = "UPDATE",
                    title = "Otomatik İçerik Kontrolü",
                    detail = res.message,
                    ramUsedMb = snap.appHeapUsedMb,
                    fpsSnapshot = snap.recommendedProfile.targetFps,
                )
            }
        }
    }

    private fun attachChildObservers(childId: Long) {
        metricsObserverJob?.cancel()
        restrictionsObserverJob?.cancel()
        workshopObserverJob?.cancel()
        screenFreeObserverJob?.cancel()
        storyObserverJob?.cancel()
        metricsObserverJob = viewModelScope.launch {
            repository.observeMetricsForChild(childId).collect { list ->
                _activeMetrics.value = list
            }
        }
        restrictionsObserverJob = viewModelScope.launch {
            repository.observeRestrictionsForChild(childId).collect { list ->
                _restrictions.value = list
                refreshCatalogPage()
            }
        }
        workshopObserverJob = viewModelScope.launch {
            repository.observeWorkshopCreations(childId).collect { _workshopCreations.value = it }
        }
        screenFreeObserverJob = viewModelScope.launch {
            repository.observeScreenFreeLogs(childId).collect { _screenFreeLogs.value = it }
        }
        storyObserverJob = viewModelScope.launch {
            repository.observeStoryProgress(childId).collect { _storyProgress.value = it }
        }
    }

    fun startTelemetry() {
        telemetryProfiler.start()
    }

    fun stopTelemetry() {
        telemetryProfiler.stop()
    }

    fun selectTab(tab: AppTab) {
        if (_selectedTab.value != tab) {
            soundFx.playTabSwitch()
        }
        _activeOverlay.value = ActiveOverlay.NONE
        _selectedTab.value = tab
    }

    fun openExploreSection(section: ExploreSection) {
        soundFx.playTabSwitch()
        _exploreInitialSection.value = section
        _activeOverlay.value = ActiveOverlay.NONE
        _selectedTab.value = AppTab.EXPLORE
    }

    fun openOverlay(overlay: ActiveOverlay) {
        soundFx.playTabSwitch()
        _activeOverlay.value = overlay
    }

    fun closeOverlay() {
        soundFx.playClick()
        _activeOverlay.value = ActiveOverlay.NONE
    }

    // --- Real Gemini AI Teacher & Parent Assistant ---

    fun sendAiTeacherMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _aiTeacherLoading.value) return
        val child = _activeChild.value
        val currentHistory = _aiTeacherMessages.value
        _aiTeacherMessages.value = currentHistory + AiChatMessage(role = "user", text = trimmed)
        _aiTeacherLoading.value = true
        _aiTeacherStreaming.value = ""

        viewModelScope.launch {
            val result = aiTutorEngine.streamChildTutorReply(
                childName = child.name,
                childAge = child.age,
                history = currentHistory,
                userMessage = trimmed,
                onChunk = { partial -> _aiTeacherStreaming.value = partial },
            )
            _aiTeacherLoading.value = false
            _aiTeacherStreaming.value = ""
            result.onSuccess { reply ->
                _aiTeacherMessages.update { it + AiChatMessage(role = "model", text = reply) }
                voiceEngine.speak(reply.take(260))
            }.onFailure { err ->
                _aiTeacherMessages.update {
                    it + AiChatMessage(
                        role = "model",
                        text = err.message ?: "Yapay zekâ öğretmenine şu an ulaşılamıyor.",
                        isError = true,
                    )
                }
            }
        }
    }

    fun clearAiTeacherChat() {
        soundFx.playClick()
        _aiTeacherMessages.value = emptyList()
        _aiTeacherStreaming.value = ""
    }

    fun askParentAssistant(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _parentAssistantLoading.value) return
        val report = developmentReport.value
        _parentAssistantLoading.value = true
        _parentAssistantError.value = null
        _parentAssistantReply.value = ""

        viewModelScope.launch {
            val result = aiTutorEngine.streamParentAssistantReply(
                report = report,
                question = trimmed,
                onChunk = { partial -> _parentAssistantReply.value = partial },
            )
            _parentAssistantLoading.value = false
            result.onSuccess { reply ->
                _parentAssistantReply.value = reply
            }.onFailure { err ->
                _parentAssistantError.value = err.message ?: "Veli asistanına şu an ulaşılamıyor."
            }
        }
    }

    // --- Workshop, Stories, Screen-Free, Teacher, Content Manager ---

    fun saveWorkshopCreation(type: String, title: String, content: String) {
        soundFx.playCorrect(2)
        triggerBurst(BurstStyle.SPARK, AmberSecondary)
        val cid = _activeChild.value.id
        viewModelScope.launch {
            repository.saveWorkshopCreation(cid, type, title, content)
            _lastPurgeToast.value = "Çalışman atölyeye kaydedildi!"
        }
    }

    fun deleteWorkshopCreation(id: Long) {
        soundFx.playClick()
        viewModelScope.launch { repository.deleteWorkshopCreation(id) }
    }

    fun toggleScreenFreeActivity(activityId: String, completed: Boolean) {
        soundFx.playClick()
        val cid = _activeChild.value.id
        viewModelScope.launch { repository.setScreenFreeCompleted(cid, activityId, completed) }
    }

    fun completeStory(storyId: String, lastPage: Int) {
        soundFx.playLevelUp()
        triggerBurst(BurstStyle.SPARK, EmeraldOk)
        val cid = _activeChild.value.id
        viewModelScope.launch {
            repository.markStoryCompleted(cid, storyId, lastPage)
            _lastPurgeToast.value = "Harika! Hikâyeyi tamamladın."
        }
    }

    fun addClassroom(name: String, grade: String) {
        viewModelScope.launch { repository.addClassroom(name, grade) }
    }

    fun deleteClassroom(id: Long) {
        viewModelScope.launch { repository.deleteClassroom(id) }
    }

    fun addStudent(classroomId: Long, name: String, age: Int, notes: String) {
        viewModelScope.launch { repository.addStudent(classroomId, name, age, notes) }
    }

    fun deleteStudent(id: Long) {
        viewModelScope.launch { repository.deleteStudent(id) }
    }

    fun addAssignment(classroomId: Long, title: String, categoryId: String, targetCount: Int) {
        viewModelScope.launch { repository.addAssignment(classroomId, title, categoryId, targetCount) }
    }

    fun incrementAssignment(item: AssignmentEntity) {
        soundFx.playClick()
        viewModelScope.launch { repository.incrementAssignmentProgress(item) }
    }

    fun deleteAssignment(id: Long) {
        viewModelScope.launch { repository.deleteAssignment(id) }
    }

    fun addCustomQuestion(
        categoryId: String,
        prompt: String,
        optA: String,
        optB: String,
        optC: String,
        correctIdx: Int,
        explanation: String,
    ) {
        val opts = listOf(optA.trim(), optB.trim(), optC.trim())
        if (prompt.isBlank() || opts.any { it.isBlank() } || opts.toSet().size < 3) {
            _lastPurgeToast.value = "Soru ve 3 farklı seçenek girilmelidir (hatalı soru engellendi)."
            return
        }
        soundFx.playCorrect(1)
        viewModelScope.launch {
            repository.saveCustomQuestion(
                CustomQuestionEntity(
                    categoryId = categoryId,
                    ageGroupKey = "ALL",
                    difficulty = 1,
                    prompt = prompt.trim(),
                    optionA = opts[0],
                    optionB = opts[1],
                    optionC = opts[2],
                    correctIndex = correctIdx.coerceIn(0, 2),
                    explanation = explanation.trim().ifBlank { "Harika düşündün!" },
                )
            )
            _lastPurgeToast.value = "Özgün soru doğrulandı ve eklendi!"
        }
    }

    fun toggleCustomQuestionPublished(q: CustomQuestionEntity) {
        viewModelScope.launch { repository.toggleCustomQuestionPublished(q) }
    }

    fun deleteCustomQuestion(id: Long) {
        viewModelScope.launch { repository.deleteCustomQuestion(id) }
    }

    fun wipeActiveChildData() {
        soundFx.playPurge()
        val cid = _activeChild.value.id
        viewModelScope.launch {
            repository.wipeChildActivityData(cid)
            _lastPurgeToast.value = "${_activeChild.value.name} etkinlik verileri temizlendi."
        }
    }

    private fun allowedCategoriesSet(): Set<String>? {
        val blocked = _restrictions.value.filter { !it.isAllowed }.map { it.categoryId }.toSet()
        if (blocked.isEmpty()) return null
        return GameCatalog.worlds.map { it.id }.filter { it !in blocked }.toSet()
    }

    private fun syncQualityFromSettings(cfg: EngineSettingsEntity) {
        val snap = memoryProfiler.captureSnapshot(cfg.lastBenchmarkScore)
        val base = if (cfg.autoProfile) snap.recommendedProfile else GraphicsProfile.fromKey(cfg.manualProfileKey)
        val currentStep = if (cfg.dynamicScalingEnabled) _qualityState.value.degradationStep else 0
        val computed = DynamicQualityState.compute(
            base = base,
            step = currentStep,
            targetFpsOverride = cfg.targetFpsOverride,
            reason = if (cfg.autoProfile) "Otomatik RAM + test profili" else "Manuel seçim",
        )
        _qualityState.value = computed
        soundFx.enabled = cfg.soundEffectsEnabled
        voiceEngine.enabled = cfg.voiceGuidanceEnabled
        voiceEngine.speechRate = cfg.speechRate
        assetPipeline.configure(base, snap.textureCompressionLabel)
        telemetryProfiler.updatePolicy(
            targetFps = computed.effectiveTargetFps,
            dynamicScaling = cfg.dynamicScalingEnabled,
            thermalThrottle = cfg.thermalThrottleEnabled,
        )
    }

    fun triggerBurst(style: BurstStyle, color: Color = CyanPrimary) {
        _burstEvent.value = BurstEvent(id = System.nanoTime(), style = style, color = color)
    }

    fun pokeHomeZeki() {
        val childName = _activeChild.value.name
        soundFx.playPoke()
        triggerBurst(BurstStyle.SPARK, AmberSecondary)
        val lines = listOf(
            "Merhaba $childName! Bugün hangi oyunu keşfedelim?",
            "Harikasın $childName! 1.000 özgün oyun seni bekliyor.",
            "Süpersin $childName! Hazırsan kısa bir hafıza turu yapalım.",
            "Unutma $childName, her deneme bizi daha güçlü yapar!",
        )
        val line = lines.random()
        _homeZekiMood.value = line
        _homeZekiSpeaking.value = true
        voiceEngine.speak(line)
        viewModelScope.launch {
            delay(2800L)
            _homeZekiSpeaking.value = false
        }
    }

    fun readCurrentQuestionAloud() {
        val game = _activeGame.value ?: return
        val q = game.packet.questions.getOrNull(game.currentIndex) ?: return
        voiceEngine.speak(q.prompt)
        _activeGame.update { it?.copy(isZekiSpeaking = true) }
        scheduleStopSpeaking(2800L)
    }

    fun nextFactCard() {
        soundFx.playClick()
        _factIndex.update { (it + 1) % ContentHub.factCards.size }
    }

    fun prevFactCard() {
        soundFx.playClick()
        _factIndex.update { (it - 1 + ContentHub.factCards.size) % ContentHub.factCards.size }
    }

    // --- Child Profile & Parent Controls ---

    fun selectChildProfile(childId: Long) {
        soundFx.playTabSwitch()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(activeChildId = childId))
            val child = _childProfiles.value.firstOrNull { it.id == childId }
            if (child != null) {
                _homeZekiMood.value = "Hoş geldin ${child.name}!"
                voiceEngine.speak("Hoş geldin ${child.name}!")
            }
        }
    }

    fun addChildProfile(name: String, age: Int, avatarKey: String, dailyLimitMinutes: Int) {
        soundFx.playCorrect(2)
        viewModelScope.launch {
            val newId = repository.addChildProfile(name, age, avatarKey, dailyLimitMinutes)
            repository.saveSettings(settings.value.copy(activeChildId = newId))
            _lastPurgeToast.value = "$name profili eklendi!"
        }
    }

    fun updateChildDailyLimit(child: ChildProfileEntity, minutes: Int) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.updateChildProfile(child.copy(dailyLimitMinutes = minutes.coerceIn(10, 180)))
        }
    }

    fun deleteChildProfile(childId: Long) {
        if (_childProfiles.value.size <= 1) {
            _lastPurgeToast.value = "En az bir çocuk profili kalmalıdır."
            return
        }
        soundFx.playClick()
        viewModelScope.launch {
            repository.deleteChildProfile(childId)
            val fallback = _childProfiles.value.firstOrNull { it.id != childId }
            if (fallback != null) {
                repository.saveSettings(settings.value.copy(activeChildId = fallback.id))
            }
        }
    }

    fun setCategoryAllowed(categoryId: String, allowed: Boolean) {
        soundFx.playClick()
        val cid = _activeChild.value.id
        viewModelScope.launch {
            repository.setCategoryAllowed(cid, categoryId, allowed)
        }
    }

    fun exportPdfReport(context: Context) {
        soundFx.playStartGame()
        val report = developmentReport.value
        val result = PdfReportExporter.exportReport(context, report)
        _lastPdfResult.value = result
        _lastPurgeToast.value = result.message
        if (result.success) triggerBurst(BurstStyle.SPARK, EmeraldOk)
    }

    fun shareLastPdf(context: Context) {
        val file = _lastPdfResult.value?.shareFile ?: return
        PdfReportExporter.sharePdf(context, file)
    }

    // --- Settings & Accessibility ---

    private fun adjustDegradationStep(delta: Int, reason: String) {
        val cfg = settings.value
        if (!cfg.dynamicScalingEnabled && delta != 0) return
        _qualityState.update { current ->
            val nextStep = (current.degradationStep + delta).coerceIn(0, 5)
            if (nextStep == current.degradationStep) return@update current
            DynamicQualityState.compute(
                base = current.baseProfile,
                step = nextStep,
                targetFpsOverride = cfg.targetFpsOverride,
                reason = reason,
            )
        }
        val qs = _qualityState.value
        telemetryProfiler.updatePolicy(qs.effectiveTargetFps, cfg.dynamicScalingEnabled, cfg.thermalThrottleEnabled)
    }

    fun setAutoProfile(auto: Boolean) {
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(autoProfile = auto))
            resetDegradationStep()
        }
    }

    fun selectManualProfile(profile: GraphicsProfile) {
        viewModelScope.launch {
            val updated = settings.value.copy(autoProfile = false, manualProfileKey = profile.key)
            repository.saveSettings(updated)
            _qualityState.value = DynamicQualityState.compute(
                base = profile,
                step = 0,
                targetFpsOverride = updated.targetFpsOverride,
                reason = "Manuel profil: ${profile.displayName}",
            )
        }
    }

    fun setDynamicScaling(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(dynamicScalingEnabled = enabled))
            if (!enabled) resetDegradationStep()
        }
    }

    fun setThermalThrottle(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(thermalThrottleEnabled = enabled))
        }
    }

    fun setSoundEffects(enabled: Boolean) {
        soundFx.enabled = enabled
        if (enabled) soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(soundEffectsEnabled = enabled))
        }
    }

    fun setVoiceGuidance(enabled: Boolean) {
        voiceEngine.enabled = enabled
        if (enabled) voiceEngine.speak("Sesli rehber açık!") else voiceEngine.stop()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(voiceGuidanceEnabled = enabled))
        }
    }

    fun setSpeechRate(rate: Float) {
        val safe = rate.coerceIn(0.7f, 1.3f)
        voiceEngine.speechRate = safe
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(speechRate = safe))
        }
    }

    fun setLargeText(enabled: Boolean) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(largeTextEnabled = enabled))
        }
    }

    fun setColorBlindFriendly(enabled: Boolean) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(colorBlindFriendly = enabled))
        }
    }

    fun setSimpleMode(enabled: Boolean) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(simpleModeEnabled = enabled))
        }
    }

    fun setDyslexiaFriendly(enabled: Boolean) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(dyslexiaFriendlyEnabled = enabled))
        }
    }

    fun setAnimationSpeed(speed: Float) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(animationSpeed = speed.coerceIn(0.5f, 1.5f)))
        }
    }

    fun selectTheme(option: AppThemeOption) {
        soundFx.playTabSwitch()
        triggerBurst(BurstStyle.SPARK, option.swatchPrimary)
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(themeKey = option.key))
        }
    }

    fun setAutoUpdateEnabled(enabled: Boolean) {
        soundFx.playClick()
        updateManager.setAutoCheckEnabled(enabled)
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(autoUpdateEnabled = enabled))
        }
    }

    fun checkForUpdatesManual() {
        soundFx.playClick()
        viewModelScope.launch {
            val result = updateManager.checkForUpdates(autoTriggered = false, enabled = true)
            _lastPurgeToast.value = result.message
        }
    }

    fun setTargetFpsOverride(fps: Int) {
        soundFx.playClick()
        viewModelScope.launch {
            repository.saveSettings(settings.value.copy(targetFpsOverride = fps))
        }
    }

    fun resetDegradationStep() {
        val cfg = settings.value
        _qualityState.update { current ->
            DynamicQualityState.compute(current.baseProfile, 0, cfg.targetFpsOverride, "Kalite sıfırlandı")
        }
    }

    fun runBenchmark() {
        if (_isBenchmarking.value) return
        soundFx.playStartGame()
        _isBenchmarking.value = true
        viewModelScope.launch {
            val result = memoryProfiler.runCalibrationBenchmark()
            _benchmarkResult.value = result
            repository.saveSettings(settings.value.copy(lastBenchmarkScore = result.score, lastBenchmarkAt = System.currentTimeMillis()))
            val snap = memoryProfiler.captureSnapshot(result.score)
            repository.logTelemetry("INFO", "BENCHMARK", "Mikro-Test Tamamlandı", result.summary, snap.appHeapUsedMb, telemetryState.value.currentFps)
            soundFx.playCorrect(2)
            triggerBurst(BurstStyle.SPARK, EmeraldOk)
            _isBenchmarking.value = false
        }
    }

    fun toggleStressTest() {
        soundFx.playClick()
        val next = !telemetryState.value.simulatedStressActive
        telemetryProfiler.setSimulatedStress(next)
        if (!next) resetDegradationStep()
    }

    fun purgeCacheNow(aggressive: Boolean = false) {
        soundFx.playPurge()
        triggerBurst(BurstStyle.SPARK, CyanPrimary)
        val report = assetPipeline.purgeAllNonEssential(aggressive = aggressive)
        _lastPurgeToast.value = "${report.releasedCount} varlık temizlendi (${report.freedKb} KB boşaltıldı)"
    }

    fun clearPurgeToast() {
        _lastPurgeToast.value = null
    }

    fun clearTelemetryLogs() {
        viewModelScope.launch {
            repository.clearTelemetry()
            telemetryProfiler.resetSessionStats()
        }
    }

    // --- 1,000-Game Catalog Filtering ---

    private fun refreshCatalogPage() {
        val st = _catalogState.value
        val page = GameCatalog.loadPage(
            worldFilterId = st.selectedWorldId,
            ageFilter = st.selectedAgeGroup,
            difficultyFilter = st.selectedDifficulty,
            query = st.query,
            allowedCategoryIds = allowedCategoriesSet(),
            offset = 0,
            limit = GameCatalog.PAGE_SIZE,
        )
        _catalogState.value = st.copy(items = page, hasMore = page.size >= GameCatalog.PAGE_SIZE, loadedCount = page.size)
    }

    fun setWorldFilter(worldId: String?) {
        _catalogState.update { it.copy(selectedWorldId = worldId) }
        refreshCatalogPage()
    }

    fun setAgeFilter(ageGroup: AgeGroup) {
        soundFx.playClick()
        _catalogState.update { it.copy(selectedAgeGroup = ageGroup) }
        refreshCatalogPage()
    }

    fun setDifficultyFilter(difficulty: Int) {
        soundFx.playClick()
        _catalogState.update { it.copy(selectedDifficulty = difficulty) }
        refreshCatalogPage()
    }

    fun setCatalogQuery(query: String) {
        _catalogState.update { it.copy(query = query) }
        refreshCatalogPage()
    }

    fun loadMoreCatalogGames() {
        val st = _catalogState.value
        if (!st.hasMore) return
        val next = GameCatalog.loadPage(
            worldFilterId = st.selectedWorldId,
            ageFilter = st.selectedAgeGroup,
            difficultyFilter = st.selectedDifficulty,
            query = st.query,
            allowedCategoryIds = allowedCategoriesSet(),
            offset = st.items.size,
            limit = GameCatalog.PAGE_SIZE,
        )
        _catalogState.value = st.copy(items = st.items + next, hasMore = next.size >= GameCatalog.PAGE_SIZE, loadedCount = st.items.size + next.size)
    }

    // --- Active Single-Scene Game ---

    fun startRandomChallenge() {
        val allowed = allowedCategoriesSet() ?: GameCatalog.worlds.map { it.id }.toSet()
        val chosenWorld = allowed.randomOrNull() ?: "math"
        val w = GameCatalog.worldById(chosenWorld)
        val id = (w.rangeStart..w.rangeEnd).random()
        startGame(id)
    }

    fun startGame(
        gameId: Int,
        resumeQuestionIndex: Int = 0,
        resumeScore: Int = 0,
        resumeStreak: Int = 0,
    ) {
        val desc = GameCatalog.descriptorFor(gameId)
        val allowed = allowedCategoriesSet()
        if (allowed != null && desc.worldId !in allowed) {
            _lastPurgeToast.value = "Bu kategori Veli Paneli tarafından kısıtlandı."
            return
        }

        val child = _activeChild.value
        sessionNonce += 1
        streamJob?.cancel()
        memoryHideJob?.cancel()
        soundFx.playStartGame()

        val packet = GameCatalog.createGamePacket(gameId, child.age, sessionNonce)
        val safeIdx = resumeQuestionIndex.coerceIn(0, packet.questions.lastIndex)
        gameOpenedAtMs = System.currentTimeMillis()
        val firstQ = packet.questions[safeIdx]

        _activeGame.value = ActiveGameUiState(
            packet = packet,
            sessionKey = null,
            isLoadingAssets = true,
            currentIndex = safeIdx,
            score = resumeScore,
            streak = resumeStreak,
            zekiMessage = "${child.name}, oyun yükleniyor!",
            isZekiSpeaking = true,
        )
        streamJob = viewModelScope.launch {
            val activeProfile = _qualityState.value.baseProfile
            val sessionKey = assetPipeline.streamSessionAssets(desc.worldId, desc.id, activeProfile)
            _activeGame.update {
                it?.copy(
                    sessionKey = sessionKey,
                    isLoadingAssets = false,
                    questionShownAtMs = System.currentTimeMillis(),
                    showMemoryPreview = firstQ.memoryPreviewSequence != null,
                    zekiMessage = "Başarılar ${child.name}! ${firstQ.mechanicTag} zamanı.",
                )
            }
            voiceEngine.speak("Başarılar ${child.name}! ${firstQ.prompt}")
            if (firstQ.memoryPreviewSequence != null) {
                scheduleHideMemoryPreview()
            }
            saveActiveCheckpoint()
            scheduleStopSpeaking(2400L)
        }
    }

    private fun scheduleHideMemoryPreview() {
        memoryHideJob?.cancel()
        memoryHideJob = viewModelScope.launch {
            delay(3600L)
            _activeGame.update { it?.copy(showMemoryPreview = false) }
        }
    }

    fun resumeCheckpoint() {
        val cp = checkpoint.value ?: return
        startGame(cp.gameId, cp.questionIndex, cp.currentScore, cp.streak)
    }

    fun answerQuestion(optionIdx: Int) {
        val game = _activeGame.value ?: return
        if (game.isLoadingAssets || game.selectedOptionIndex != null || game.isCompleted) return
        val child = _activeChild.value
        val q = game.packet.questions[game.currentIndex]
        val responseMs = (System.currentTimeMillis() - game.questionShownAtMs).coerceIn(250L, 120_000L)
        val correct = optionIdx == q.correctIndex
        val newStreak = if (correct) game.streak + 1 else 0
        if (newStreak > _bestStreak.value) _bestStreak.value = newStreak
        val bonus = if (correct) 20 + (newStreak * 5) else 0
        val newScore = game.score + bonus

        if (correct) {
            soundFx.playCorrect(newStreak)
            triggerBurst(if (newStreak >= 3) BurstStyle.CONFETTI else BurstStyle.SPARK, EmeraldOk)
        } else {
            soundFx.playWrong()
            triggerBurst(BurstStyle.ERROR_RING, CrimsonAlert)
        }

        val msg = if (correct) {
            if (newStreak >= 3) "Harikasın ${child.name}! $newStreak'lü seri!" else "Bravo ${child.name}, doğru cevap!"
        } else {
            "Çok yaklaştın ${child.name}! ${q.explanation}"
        }
        voiceEngine.speak(msg)

        // Log REAL attempt observation into Room for authentic Development Analytics
        viewModelScope.launch {
            repository.recordAttempt(
                AttemptMetricEntity(
                    childId = child.id,
                    gameId = game.packet.descriptor.id,
                    categoryId = game.packet.descriptor.worldId,
                    domainId = game.packet.descriptor.domainId,
                    isCorrect = correct,
                    responseTimeMs = responseMs,
                    hintUsed = game.hintUsedThisQuestion,
                    retryCount = game.retryCountThisQuestion,
                )
            )
        }

        _activeGame.value = game.copy(
            selectedOptionIndex = optionIdx,
            isCorrect = correct,
            score = newScore,
            streak = newStreak,
            showMemoryPreview = false,
            zekiMessage = msg,
            isZekiSpeaking = true,
        )
        scheduleStopSpeaking(2600L)
    }

    fun retryCurrentQuestion() {
        soundFx.playClick()
        _activeGame.update { game ->
            if (game == null || game.isCompleted) return@update game
            val q = game.packet.questions[game.currentIndex]
            game.copy(
                selectedOptionIndex = null,
                isCorrect = null,
                retryCountThisQuestion = game.retryCountThisQuestion + 1,
                questionShownAtMs = System.currentTimeMillis(),
                showMemoryPreview = q.memoryPreviewSequence != null,
                zekiMessage = "Harika cesaret! Tekrar deneyelim.",
                isZekiSpeaking = true,
            )
        }
        val q = _activeGame.value?.let { it.packet.questions[it.currentIndex] }
        if (q?.memoryPreviewSequence != null) scheduleHideMemoryPreview()
    }

    fun toggleHint() {
        soundFx.playHint()
        _activeGame.update { game ->
            if (game == null || game.isCompleted) return@update game
            val next = !game.showHint
            val hintMsg = if (next) game.packet.questions[game.currentIndex].hint else "Düşünmeye devam!"
            if (next) voiceEngine.speak(hintMsg)
            game.copy(
                showHint = next,
                hintUsedThisQuestion = game.hintUsedThisQuestion || next,
                zekiMessage = hintMsg,
                isZekiSpeaking = true,
            )
        }
        scheduleStopSpeaking(2200L)
    }

    fun nextQuestion() {
        val game = _activeGame.value ?: return
        val child = _activeChild.value
        if (game.currentIndex >= game.packet.questions.lastIndex) {
            val stars = when {
                game.score >= 125 -> 3
                game.score >= 70 -> 2
                else -> 1
            }
            soundFx.playLevelUp()
            triggerBurst(BurstStyle.CONFETTI, AmberSecondary)
            val celeb = "Tebrikler ${child.name}! $stars yıldız kazandın!"
            voiceEngine.speak(celeb)
            _activeGame.value = game.copy(
                isCompleted = true,
                earnedStars = stars,
                zekiMessage = celeb,
                isZekiSpeaking = true,
            )
            viewModelScope.launch {
                repository.recordGameCompletion(game.packet.descriptor.id, game.packet.descriptor.worldId, game.score, stars)
                val playedSec = ((System.currentTimeMillis() - gameOpenedAtMs) / 1000L).toInt().coerceAtLeast(10)
                repository.addPlaySeconds(child, playedSec)
            }
            scheduleStopSpeaking(3000L)
        } else {
            soundFx.playClick()
            val nextIdx = game.currentIndex + 1
            val nextQ = game.packet.questions[nextIdx]
            _activeGame.value = game.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
                isCorrect = null,
                showHint = false,
                hintUsedThisQuestion = false,
                retryCountThisQuestion = 0,
                questionShownAtMs = System.currentTimeMillis(),
                showMemoryPreview = nextQ.memoryPreviewSequence != null,
                zekiMessage = "Sıradaki soru geldi ${child.name}!",
                isZekiSpeaking = true,
            )
            if (nextQ.memoryPreviewSequence != null) scheduleHideMemoryPreview()
            saveActiveCheckpoint()
            scheduleStopSpeaking(1800L)
        }
    }

    fun exitActiveGame() {
        streamJob?.cancel()
        speechJob?.cancel()
        memoryHideJob?.cancel()
        voiceEngine.stop()
        soundFx.playPurge()
        val game = _activeGame.value
        val sessionKey = game?.sessionKey
        val gameId = game?.packet?.descriptor?.id
        if (game != null && !game.isCompleted) {
            saveActiveCheckpoint()
        }
        if (sessionKey != null) {
            val report = assetPipeline.releaseSession(sessionKey)
            _lastPurgeToast.value = "Oyun #$gameId kapatıldı • ${report.freedKb} KB boşaltıldı"
        }
        _activeGame.value = null
    }

    private fun saveActiveCheckpoint() {
        val game = _activeGame.value ?: return
        viewModelScope.launch {
            repository.saveCheckpoint(
                SessionCheckpointEntity(
                    id = 1,
                    gameId = game.packet.descriptor.id,
                    worldId = game.packet.descriptor.worldId,
                    questionIndex = game.currentIndex,
                    totalQuestions = game.packet.questions.size,
                    currentScore = game.score,
                    streak = game.streak,
                    savedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    private fun scheduleStopSpeaking(durationMs: Long) {
        speechJob?.cancel()
        speechJob = viewModelScope.launch {
            delay(durationMs)
            _activeGame.update { it?.copy(isZekiSpeaking = false) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        telemetryProfiler.stop()
        assetPipeline.purgeAllNonEssential(aggressive = true)
    }
}
