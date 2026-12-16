package com.example.data.repository

import com.example.data.local.DailyLetterDao
import com.example.data.local.DailyLetterEntity
import com.example.util.ShamsiDate
import kotlinx.coroutines.flow.Flow

class LetterRepository(private val dao: DailyLetterDao) {

  val allLettersDesc: Flow<List<DailyLetterEntity>> = dao.observeAllDesc()

  val allLettersAsc: Flow<List<DailyLetterEntity>> = dao.observeAllAsc()

  fun observeByDate(date: ShamsiDate): Flow<DailyLetterEntity?> =
    dao.observeByDateKey(date.toKey())

  suspend fun getByDate(date: ShamsiDate): DailyLetterEntity? =
    dao.getByDateKey(date.toKey())

  suspend fun saveLetter(
    date: ShamsiDate,
    title: String,
    body: String,
    score: Int,
  ): Boolean {
    val now = System.currentTimeMillis()
    val key = date.toKey()
    val existing = dao.getByDateKey(key)
    val clampedScore = score.coerceIn(0, 100)
    val entity =
      DailyLetterEntity(
        shamsiDateKey = key,
        shamsiYear = date.year,
        shamsiMonth = date.month,
        shamsiDay = date.day,
        title = title.trim(),
        body = body.trim(),
        score = clampedScore,
        createdAtMillis = existing?.createdAtMillis ?: now,
        updatedAtMillis = now,
      )
    dao.upsert(entity)
    return existing != null
  }

  suspend fun deleteLetter(dateKey: String) {
    dao.deleteByDateKey(dateKey)
  }
}
