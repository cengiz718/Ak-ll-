package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Child Profiles
    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    fun observeChildProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    suspend fun getChildProfilesOnce(): List<ChildProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildProfile(profile: ChildProfileEntity): Long

    @Update
    suspend fun updateChildProfile(profile: ChildProfileEntity)

    @Query("DELETE FROM child_profiles WHERE id = :childId")
    suspend fun deleteChildProfile(childId: Long)

    // Development Attempt Metrics
    @Query("SELECT * FROM attempt_metrics WHERE childId = :childId ORDER BY timestamp DESC LIMIT 2000")
    fun observeMetricsForChild(childId: Long): Flow<List<AttemptMetricEntity>>

    @Query("SELECT * FROM attempt_metrics WHERE childId = :childId ORDER BY timestamp DESC LIMIT 2000")
    suspend fun getMetricsForChildOnce(childId: Long): List<AttemptMetricEntity>

    @Insert
    suspend fun insertAttemptMetric(metric: AttemptMetricEntity)

    // Category Restrictions
    @Query("SELECT * FROM category_restrictions WHERE childId = :childId")
    fun observeRestrictionsForChild(childId: Long): Flow<List<CategoryRestrictionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRestriction(restriction: CategoryRestrictionEntity)

    // Game Progress
    @Query("SELECT * FROM game_progress ORDER BY lastPlayedAt DESC")
    fun observeAllProgress(): Flow<List<GameProgressEntity>>

    @Query("SELECT * FROM game_progress WHERE gameId = :gameId LIMIT 1")
    suspend fun getProgress(gameId: Int): GameProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: GameProgressEntity)

    @Query("SELECT COUNT(*) FROM game_progress WHERE stars > 0")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(stars), 0) FROM game_progress")
    fun observeTotalStars(): Flow<Int>

    @Query("SELECT COALESCE(SUM(bestScore), 0) FROM game_progress")
    fun observeTotalScore(): Flow<Int>

    // Recovery Checkpoint
    @Query("SELECT * FROM session_checkpoint WHERE id = 1 LIMIT 1")
    fun observeCheckpoint(): Flow<SessionCheckpointEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCheckpoint(checkpoint: SessionCheckpointEntity)

    @Query("DELETE FROM session_checkpoint WHERE id = 1")
    suspend fun clearCheckpoint()

    // Engine Settings
    @Query("SELECT * FROM engine_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<EngineSettingsEntity?>

    @Query("SELECT * FROM engine_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): EngineSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: EngineSettingsEntity)

    // Telemetry Event Log (capped to latest 80 rows)
    @Query("SELECT * FROM telemetry_events ORDER BY timestamp DESC LIMIT 80")
    fun observeTelemetryEvents(): Flow<List<TelemetryEventEntity>>

    @Insert
    suspend fun insertTelemetryEvent(event: TelemetryEventEntity)

    @Query(
        "DELETE FROM telemetry_events WHERE id NOT IN " +
            "(SELECT id FROM telemetry_events ORDER BY timestamp DESC LIMIT 80)"
    )
    suspend fun trimTelemetryEvents()

    @Query("DELETE FROM telemetry_events")
    suspend fun clearTelemetryEvents()

    @Transaction
    suspend fun logEventCapped(event: TelemetryEventEntity) {
        insertTelemetryEvent(event)
        trimTelemetryEvents()
    }

    // Workshop Creations
    @Query("SELECT * FROM workshop_creations WHERE childId = :childId ORDER BY createdAt DESC LIMIT 100")
    fun observeWorkshopCreations(childId: Long): Flow<List<WorkshopCreationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkshopCreation(item: WorkshopCreationEntity): Long

    @Query("DELETE FROM workshop_creations WHERE id = :id")
    suspend fun deleteWorkshopCreation(id: Long)

    // Screen-Free Activity Logs
    @Query("SELECT * FROM screen_free_logs WHERE childId = :childId")
    fun observeScreenFreeLogs(childId: Long): Flow<List<ScreenFreeLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScreenFreeLog(log: ScreenFreeLogEntity)

    // Story Progress
    @Query("SELECT * FROM story_progress WHERE childId = :childId")
    fun observeStoryProgress(childId: Long): Flow<List<StoryProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoryProgress(progress: StoryProgressEntity)

    // Teacher Panel
    @Query("SELECT * FROM teacher_classrooms ORDER BY id DESC")
    fun observeClassrooms(): Flow<List<ClassroomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassroom(classroom: ClassroomEntity): Long

    @Query("DELETE FROM teacher_classrooms WHERE id = :classroomId")
    suspend fun deleteClassroom(classroomId: Long)

    @Query("SELECT * FROM teacher_students ORDER BY name ASC")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Query("DELETE FROM teacher_students WHERE id = :studentId")
    suspend fun deleteStudent(studentId: Long)

    @Query("SELECT * FROM teacher_assignments ORDER BY createdAt DESC")
    fun observeAllAssignments(): Flow<List<AssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity): Long

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    @Query("DELETE FROM teacher_assignments WHERE id = :assignmentId")
    suspend fun deleteAssignment(assignmentId: Long)

    // Local Content Management (Custom Questions)
    @Query("SELECT * FROM custom_questions ORDER BY createdAt DESC")
    fun observeCustomQuestions(): Flow<List<CustomQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuestion(q: CustomQuestionEntity): Long

    @Update
    suspend fun updateCustomQuestion(q: CustomQuestionEntity)

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteCustomQuestion(id: Long)

    // Privacy: full child data wipe helper
    @Query("DELETE FROM attempt_metrics WHERE childId = :childId")
    suspend fun deleteMetricsForChild(childId: Long)

    @Query("DELETE FROM workshop_creations WHERE childId = :childId")
    suspend fun deleteCreationsForChild(childId: Long)
}
