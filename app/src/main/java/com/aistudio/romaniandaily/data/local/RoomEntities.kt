package com.aistudio.romaniandaily.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_progress")
data class ProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentDay: Int = 1,
    val currentStep: Int = 1,
    val lastScreen: String = "home",
    val streak: Int = 0,
    val lastStudyDate: String? = null,
    val attempts: Int = 0,
    val correct: Int = 0,
    val learnedIdsJson: String = "[]",
    val wrongIdsJson: String = "[]",
    val exampleMarksJson: String = "{}",
    val srsMapJson: String = "{}",
    val hardStreakJson: String = "{}"
)

@Entity(tableName = "custom_words")
data class CustomWordEntity(
    @PrimaryKey val id: String,
    val word: String,
    val translation: String,
    val transcription: String = "",
    val day: Int = 1
)

@Entity(tableName = "study_days")
data class StudyDayEntity(
    @PrimaryKey val dateIso: String
)

@Entity(tableName = "custom_phrases")
data class CustomPhraseEntity(
    @PrimaryKey val id: String,
    val place: String,
    val ro: String,
    val ru: String
)

@Entity(tableName = "skill_metrics")
data class SkillMetricsEntity(
    @PrimaryKey val skillKey: String,
    val attempts: Int = 0,
    val correct: Int = 0,
    val lastUpdatedAt: Long = 0L
)

@Entity(tableName = "natural_item_states")
data class NaturalItemStateEntity(
    @PrimaryKey val itemId: String,
    val state: String = "NEW",
    val contextsSeen: Int = 0,
    val contextTagsJson: String = "[]",
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val intervalMinutes: Int = 5,
    val nextDueAt: Long = 0L,
    val lastReviewedAt: Long = 0L
)

@Entity(tableName = "natural_lesson_progress")
data class NaturalLessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completedSteps: Int = 0,
    val totalSteps: Int = 0,
    val isCompleted: Boolean = false,
    val lastScorePct: Int = 0,
    val completedAt: Long = 0L
)

@Entity(tableName = "imported_content_packs")
data class ImportedContentPackEntity(
    @PrimaryKey val packId: String,
    val version: Int = 1,
    val title: String,
    val jsonContent: String,
    val importedAt: Long = 0L
)

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = :id")
    fun getProgressFlow(id: Int = 1): Flow<ProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = :id")
    suspend fun getProgress(id: Int = 1): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: ProgressEntity)

    @Query("SELECT dateIso FROM study_days")
    fun getAllStudyDaysFlow(): Flow<List<String>>

    @Query("SELECT dateIso FROM study_days")
    suspend fun getAllStudyDays(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStudyDay(day: StudyDayEntity)

    @Query("DELETE FROM study_days")
    suspend fun clearStudyDays()

    @Query("SELECT * FROM custom_words")
    fun getCustomWordsFlow(): Flow<List<CustomWordEntity>>

    @Query("SELECT * FROM custom_words")
    suspend fun getCustomWords(): List<CustomWordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWords(words: List<CustomWordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWord(word: CustomWordEntity)

    @Query("DELETE FROM custom_words WHERE id = :id")
    suspend fun deleteCustomWord(id: String)

    @Query("DELETE FROM custom_words")
    suspend fun clearCustomWords()

    @Query("SELECT * FROM custom_phrases")
    fun getCustomPhrasesFlow(): Flow<List<CustomPhraseEntity>>

    @Query("SELECT * FROM custom_phrases")
    suspend fun getCustomPhrases(): List<CustomPhraseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomPhrase(phrase: CustomPhraseEntity)

    @Query("DELETE FROM custom_phrases")
    suspend fun clearCustomPhrases()

    // Romanian Naturally: 5 Skills
    @Query("SELECT * FROM skill_metrics")
    fun getSkillMetricsFlow(): Flow<List<SkillMetricsEntity>>

    @Query("SELECT * FROM skill_metrics")
    suspend fun getSkillMetrics(): List<SkillMetricsEntity>

    @Query("SELECT * FROM skill_metrics WHERE skillKey = :skillKey")
    suspend fun getSkillMetric(skillKey: String): SkillMetricsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillMetric(metric: SkillMetricsEntity)

    @Query("DELETE FROM skill_metrics")
    suspend fun clearSkillMetrics()

    // Romanian Naturally: 6-State Item Tracking
    @Query("SELECT * FROM natural_item_states")
    fun getAllItemStatesFlow(): Flow<List<NaturalItemStateEntity>>

    @Query("SELECT * FROM natural_item_states")
    suspend fun getAllItemStates(): List<NaturalItemStateEntity>

    @Query("SELECT * FROM natural_item_states WHERE itemId = :itemId")
    suspend fun getItemState(itemId: String): NaturalItemStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItemState(state: NaturalItemStateEntity)

    @Query("DELETE FROM natural_item_states")
    suspend fun clearItemStates()

    // Romanian Naturally: Lesson Progress
    @Query("SELECT * FROM natural_lesson_progress")
    fun getAllLessonProgressFlow(): Flow<List<NaturalLessonProgressEntity>>

    @Query("SELECT * FROM natural_lesson_progress")
    suspend fun getAllLessonProgress(): List<NaturalLessonProgressEntity>

    @Query("SELECT * FROM natural_lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): NaturalLessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: NaturalLessonProgressEntity)

    @Query("DELETE FROM natural_lesson_progress")
    suspend fun clearLessonProgress()

    // Romanian Naturally: Imported Content Packs
    @Query("SELECT * FROM imported_content_packs ORDER BY importedAt DESC")
    suspend fun getImportedPacks(): List<ImportedContentPackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedPack(pack: ImportedContentPackEntity)

    @Query("DELETE FROM imported_content_packs WHERE packId = :packId")
    suspend fun deleteImportedPack(packId: String)
}
