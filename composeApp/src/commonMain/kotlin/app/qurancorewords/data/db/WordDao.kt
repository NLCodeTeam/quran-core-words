package app.qurancorewords.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Query("SELECT COUNT(*) FROM words")
    suspend fun wordCount(): Int

    @Query("SELECT * FROM words ORDER BY id ASC")
    fun observeWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun wordById(id: Int): WordEntity?

    @Query(
        "SELECT w.* FROM words w WHERE w.id NOT IN (SELECT p.wordId FROM word_progress p) " +
            "ORDER BY w.id ASC LIMIT :limit"
    )
    suspend fun newWords(limit: Int): List<WordEntity>

    @Query(
        "SELECT w.* FROM words w INNER JOIN word_progress p ON p.wordId = w.id " +
            "WHERE p.dueAt <= :now ORDER BY p.dueAt ASC, w.id ASC LIMIT :limit"
    )
    suspend fun dueWords(now: Long, limit: Int): List<WordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: WordProgressEntity)

    @Query("SELECT * FROM word_progress")
    fun observeAllProgress(): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE wordId = :wordId")
    suspend fun progressById(wordId: Int): WordProgressEntity?

    @Query("SELECT COUNT(*) FROM word_progress WHERE dueAt <= :now")
    suspend fun dueCount(now: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStat(stat: DailyStatEntity)

    @Query("SELECT * FROM daily_stat WHERE date = :date")
    suspend fun dailyStat(date: String): DailyStatEntity?

    @Query("SELECT * FROM daily_stat")
    fun observeDailyStats(): Flow<List<DailyStatEntity>>

    @Query("DELETE FROM word_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM daily_stat")
    suspend fun clearDailyStats()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: List<WordProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStats(stats: List<DailyStatEntity>)

    @Transaction
    suspend fun restoreProgress(progress: List<WordProgressEntity>, stats: List<DailyStatEntity>) {
        clearProgress()
        clearDailyStats()
        insertProgress(progress)
        insertDailyStats(stats)
    }
}
