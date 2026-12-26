package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val age: Int, // 5..10
    val avatarKey: String = "robot_cyan",
    val learningLevel: String = "Başlangıç", // Başlangıç, Gelişen, İleri, Uzman
    val dailyLimitMinutes: Int = 45,
    val todayPlayedSeconds: Int = 0,
    val lastActiveDate: String = "", // yyyy-MM-dd
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "attempt_metrics")
data class AttemptMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val gameId: Int,
    val categoryId: String,
    val domainId: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val hintUsed: Boolean,
    val retryCount: Int,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "category_restrictions", primaryKeys = ["childId", "categoryId"])
data class CategoryRestrictionEntity(
    val childId: Long,
    val categoryId: String,
    val isAllowed: Boolean = true,
)

@Entity(tableName = "game_progress")
data class GameProgressEntity(
    @PrimaryKey val gameId: Int,
    val worldId: String,
    val bestScore: Int,
    val stars: Int,
    val completedCount: Int,
    val lastPlayedAt: Long,
)

@Entity(tableName = "session_checkpoint")
data class SessionCheckpointEntity(
    @PrimaryKey val id: Int = 1,
    val gameId: Int,
    val worldId: String,
    val questionIndex: Int,
    val totalQuestions: Int,
    val currentScore: Int,
    val streak: Int,
    val savedAt: Long,
)

@Entity(tableName = "engine_settings")
data class EngineSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val autoProfile: Boolean = true,
    val manualProfileKey: String = "STANDARD",
    val dynamicScalingEnabled: Boolean = true,
    val thermalThrottleEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val voiceGuidanceEnabled: Boolean = true,
    val speechRate: Float = 1.0f,
    val largeTextEnabled: Boolean = false,
    val dyslexiaFriendlyEnabled: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val colorBlindFriendly: Boolean = false,
    val simpleModeEnabled: Boolean = false,
    val activeChildId: Long = 1L,
    val targetFpsOverride: Int = 0,
    val lastBenchmarkScore: Int = 0,
    val lastBenchmarkAt: Long = 0L,
    val themeKey: String = "CYBER_NIGHT",
    val autoUpdateEnabled: Boolean = true,
)

@Entity(tableName = "telemetry_events")
data class TelemetryEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val severity: String, // INFO, WARN, CRITICAL
    val category: String, // FPS, RAM, THERMAL, ASSET, CRASH, SCENE, BENCHMARK, UPDATE
    val title: String,
    val detail: String,
    val ramUsedMb: Int,
    val fpsSnapshot: Int,
)

@Entity(tableName = "workshop_creations")
data class WorkshopCreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val type: String, // STORY, DRAWING, ROBOT, RHYTHM, MATH_PROBLEM
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "screen_free_logs", primaryKeys = ["childId", "activityId"])
data class ScreenFreeLogEntity(
    val childId: Long,
    val activityId: String,
    val completed: Boolean = true,
    val note: String = "",
    val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "story_progress", primaryKeys = ["childId", "storyId"])
data class StoryProgressEntity(
    val childId: Long,
    val storyId: String,
    val completed: Boolean = true,
    val lastPage: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "teacher_classrooms")
data class ClassroomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gradeLabel: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "teacher_students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val name: String,
    val age: Int,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "teacher_assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val title: String,
    val categoryId: String,
    val targetCount: Int = 3,
    val completedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_questions")
data class CustomQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: String,
    val ageGroupKey: String,
    val difficulty: Int,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val correctIndex: Int,
    val explanation: String,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)
