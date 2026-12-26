package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        AttemptMetricEntity::class,
        CategoryRestrictionEntity::class,
        GameProgressEntity::class,
        SessionCheckpointEntity::class,
        EngineSettingsEntity::class,
        TelemetryEventEntity::class,
        WorkshopCreationEntity::class,
        ScreenFreeLogEntity::class,
        StoryProgressEntity::class,
        ClassroomEntity::class,
        StudentEntity::class,
        AssignmentEntity::class,
        CustomQuestionEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "akilli_zeka_platform.db",
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
