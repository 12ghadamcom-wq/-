package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.util.ShamsiDate

@Entity(tableName = "daily_letters")
data class DailyLetterEntity(
  @PrimaryKey val shamsiDateKey: String, // Format: YYYY-MM-DD (Shamsi)
  val shamsiYear: Int,
  val shamsiMonth: Int,
  val shamsiDay: Int,
  val title: String,
  val body: String,
  val score: Int, // 0..100
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
) {
  fun toShamsiDate(): ShamsiDate = ShamsiDate(shamsiYear, shamsiMonth, shamsiDay)
}
