package com.aistudio.romaniandaily.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProgressEntity::class,
        CustomWordEntity::class,
        StudyDayEntity::class,
        CustomPhraseEntity::class,
        SkillMetricsEntity::class,
        NaturalItemStateEntity::class,
        NaturalLessonProgressEntity::class,
        ImportedContentPackEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_progress ADD COLUMN currentStep INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE user_progress ADD COLUMN lastScreen TEXT NOT NULL DEFAULT 'home'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `skill_metrics` (
                        `skillKey` TEXT NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `correct` INTEGER NOT NULL,
                        `lastUpdatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`skillKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `natural_item_states` (
                        `itemId` TEXT NOT NULL,
                        `state` TEXT NOT NULL,
                        `contextsSeen` INTEGER NOT NULL,
                        `contextTagsJson` TEXT NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `wrongCount` INTEGER NOT NULL,
                        `intervalMinutes` INTEGER NOT NULL,
                        `nextDueAt` INTEGER NOT NULL,
                        `lastReviewedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`itemId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `natural_lesson_progress` (
                        `lessonId` TEXT NOT NULL,
                        `completedSteps` INTEGER NOT NULL,
                        `totalSteps` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `lastScorePct` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `imported_content_packs` (
                        `packId` TEXT NOT NULL,
                        `version` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        `importedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`packId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "romanian_daily.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    // Без fallbackToDestructiveMigration(): при новой версии схемы нужна явная
                    // Migration, иначе Room упадёт при старте, а не сотрёт прогресс ученика молча.
                    // Стирание разрешено только при откате на старую версию (бывает лишь при разработке).
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
