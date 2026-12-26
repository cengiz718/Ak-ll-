package com.example.data.local

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppRepository(private val dao: AppDao) {
    val childProfiles: Flow<List<ChildProfileEntity>> = dao.observeChildProfiles()
    val allProgress: Flow<List<GameProgressEntity>> = dao.observeAllProgress()
    val completedCount: Flow<Int> = dao.observeCompletedCount()
    val totalStars: Flow<Int> = dao.observeTotalStars()
    val totalScore: Flow<Int> = dao.observeTotalScore()
    val checkpoint: Flow<SessionCheckpointEntity?> = dao.observeCheckpoint()
    val settings: Flow<EngineSettingsEntity?> = dao.observeSettings()
    val telemetryEvents: Flow<List<TelemetryEventEntity>> = dao.observeTelemetryEvents()

    fun observeMetricsForChild(childId: Long): Flow<List<AttemptMetricEntity>> =
        dao.observeMetricsForChild(childId)

    fun observeRestrictionsForChild(childId: Long): Flow<List<CategoryRestrictionEntity>> =
        dao.observeRestrictionsForChild(childId)

    suspend fun ensureDefaultChildProfile(): ChildProfileEntity {
        val existing = dao.getChildProfilesOnce()
        if (existing.isNotEmpty()) return existing.first()
        val today = todayDateKey()
        val default = ChildProfileEntity(
            name = "Minik Kâşif",
            age = 7,
            avatarKey = "robot_cyan",
            learningLevel = "Başlangıç",
            dailyLimitMinutes = 45,
            todayPlayedSeconds = 0,
            lastActiveDate = today,
        )
        val id = dao.insertChildProfile(default)
        return default.copy(id = id)
    }

    suspend fun addChildProfile(name: String, age: Int, avatarKey: String, dailyLimitMinutes: Int): Long {
        return dao.insertChildProfile(
            ChildProfileEntity(
                name = name.trim().ifEmpty { "Öğrenci" },
                age = age.coerceIn(5, 10),
                avatarKey = avatarKey,
                dailyLimitMinutes = dailyLimitMinutes.coerceIn(10, 180),
                lastActiveDate = todayDateKey(),
            )
        )
    }

    suspend fun updateChildProfile(profile: ChildProfileEntity) {
        dao.updateChildProfile(profile)
    }

    suspend fun deleteChildProfile(childId: Long) {
        dao.deleteChildProfile(childId)
    }

    suspend fun recordAttempt(metric: AttemptMetricEntity) {
        dao.insertAttemptMetric(metric)
    }

    suspend fun addPlaySeconds(profile: ChildProfileEntity, secondsToAdd: Int) {
        val today = todayDateKey()
        val base = if (profile.lastActiveDate == today) profile.todayPlayedSeconds else 0
        dao.updateChildProfile(
            profile.copy(
                todayPlayedSeconds = base + secondsToAdd.coerceAtLeast(0),
                lastActiveDate = today,
            )
        )
    }

    suspend fun setCategoryAllowed(childId: Long, categoryId: String, allowed: Boolean) {
        dao.upsertRestriction(
            CategoryRestrictionEntity(
                childId = childId,
                categoryId = categoryId,
                isAllowed = allowed,
            )
        )
    }

    suspend fun getSettingsOrDefault(): EngineSettingsEntity {
        return dao.getSettingsOnce() ?: EngineSettingsEntity()
    }

    suspend fun saveSettings(settings: EngineSettingsEntity) {
        dao.saveSettings(settings)
    }

    suspend fun saveCheckpoint(checkpoint: SessionCheckpointEntity) {
        dao.saveCheckpoint(checkpoint)
    }

    suspend fun clearCheckpoint() {
        dao.clearCheckpoint()
    }

    suspend fun recordGameCompletion(
        gameId: Int,
        worldId: String,
        score: Int,
        stars: Int,
    ) {
        val prev = dao.getProgress(gameId)
        val merged = GameProgressEntity(
            gameId = gameId,
            worldId = worldId,
            bestScore = maxOf(prev?.bestScore ?: 0, score),
            stars = maxOf(prev?.stars ?: 0, stars),
            completedCount = (prev?.completedCount ?: 0) + 1,
            lastPlayedAt = System.currentTimeMillis(),
        )
        dao.upsertProgress(merged)
        dao.clearCheckpoint()
    }

    suspend fun logTelemetry(
        severity: String,
        category: String,
        title: String,
        detail: String,
        ramUsedMb: Int,
        fpsSnapshot: Int,
    ) {
        dao.logEventCapped(
            TelemetryEventEntity(
                timestamp = System.currentTimeMillis(),
                severity = severity,
                category = category,
                title = title,
                detail = detail,
                ramUsedMb = ramUsedMb,
                fpsSnapshot = fpsSnapshot,
            )
        )
    }

    suspend fun clearTelemetry() {
        dao.clearTelemetryEvents()
    }

    // Workshop Creations
    fun observeWorkshopCreations(childId: Long): Flow<List<WorkshopCreationEntity>> =
        dao.observeWorkshopCreations(childId)

    suspend fun saveWorkshopCreation(childId: Long, type: String, title: String, content: String): Long =
        dao.insertWorkshopCreation(
            WorkshopCreationEntity(
                childId = childId,
                type = type,
                title = title.trim().ifEmpty { "Çalışmam" },
                content = content.trim(),
            )
        )

    suspend fun deleteWorkshopCreation(id: Long) = dao.deleteWorkshopCreation(id)

    // Screen-Free Activities
    fun observeScreenFreeLogs(childId: Long): Flow<List<ScreenFreeLogEntity>> =
        dao.observeScreenFreeLogs(childId)

    suspend fun setScreenFreeCompleted(childId: Long, activityId: String, completed: Boolean, note: String = "") {
        dao.upsertScreenFreeLog(
            ScreenFreeLogEntity(
                childId = childId,
                activityId = activityId,
                completed = completed,
                note = note,
                completedAt = System.currentTimeMillis(),
            )
        )
    }

    // Story Progress
    fun observeStoryProgress(childId: Long): Flow<List<StoryProgressEntity>> =
        dao.observeStoryProgress(childId)

    suspend fun markStoryCompleted(childId: Long, storyId: String, lastPage: Int) {
        dao.upsertStoryProgress(
            StoryProgressEntity(
                childId = childId,
                storyId = storyId,
                completed = true,
                lastPage = lastPage,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    // Teacher Panel
    val classrooms: Flow<List<ClassroomEntity>> = dao.observeClassrooms()
    val allStudents: Flow<List<StudentEntity>> = dao.observeAllStudents()
    val allAssignments: Flow<List<AssignmentEntity>> = dao.observeAllAssignments()

    suspend fun addClassroom(name: String, gradeLabel: String): Long =
        dao.insertClassroom(ClassroomEntity(name = name.trim().ifEmpty { "Sınıf" }, gradeLabel = gradeLabel))

    suspend fun deleteClassroom(id: Long) = dao.deleteClassroom(id)

    suspend fun addStudent(classroomId: Long, name: String, age: Int, notes: String): Long =
        dao.insertStudent(StudentEntity(classroomId = classroomId, name = name.trim().ifEmpty { "Öğrenci" }, age = age.coerceIn(5, 10), notes = notes.trim()))

    suspend fun deleteStudent(id: Long) = dao.deleteStudent(id)

    suspend fun addAssignment(classroomId: Long, title: String, categoryId: String, targetCount: Int): Long =
        dao.insertAssignment(AssignmentEntity(classroomId = classroomId, title = title.trim().ifEmpty { "Ödev" }, categoryId = categoryId, targetCount = targetCount.coerceIn(1, 20)))

    suspend fun incrementAssignmentProgress(item: AssignmentEntity) {
        val next = (item.completedCount + 1).coerceAtMost(item.targetCount)
        dao.updateAssignment(item.copy(completedCount = next))
    }

    suspend fun deleteAssignment(id: Long) = dao.deleteAssignment(id)

    // Local Content Management
    val customQuestions: Flow<List<CustomQuestionEntity>> = dao.observeCustomQuestions()

    suspend fun saveCustomQuestion(q: CustomQuestionEntity): Long = dao.insertCustomQuestion(q)
    suspend fun toggleCustomQuestionPublished(q: CustomQuestionEntity) =
        dao.updateCustomQuestion(q.copy(isPublished = !q.isPublished))
    suspend fun deleteCustomQuestion(id: Long) = dao.deleteCustomQuestion(id)

    // Privacy cleanup
    suspend fun wipeChildActivityData(childId: Long) {
        dao.deleteMetricsForChild(childId)
        dao.deleteCreationsForChild(childId)
    }

    companion object {
        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
