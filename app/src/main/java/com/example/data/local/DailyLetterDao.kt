package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLetterDao {

  @Query("SELECT * FROM daily_letters ORDER BY shamsiDateKey DESC")
  fun observeAllDesc(): Flow<List<DailyLetterEntity>>

  @Query("SELECT * FROM daily_letters ORDER BY shamsiDateKey ASC")
  fun observeAllAsc(): Flow<List<DailyLetterEntity>>

  @Query("SELECT * FROM daily_letters WHERE shamsiDateKey = :dateKey LIMIT 1")
  fun observeByDateKey(dateKey: String): Flow<DailyLetterEntity?>

  @Query("SELECT * FROM daily_letters WHERE shamsiDateKey = :dateKey LIMIT 1")
  suspend fun getByDateKey(dateKey: String): DailyLetterEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(letter: DailyLetterEntity)

  @Query("DELETE FROM daily_letters WHERE shamsiDateKey = :dateKey")
  suspend fun deleteByDateKey(dateKey: String)
}
