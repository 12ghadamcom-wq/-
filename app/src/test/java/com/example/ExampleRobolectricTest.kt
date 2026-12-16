package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.LetterRepository
import com.example.util.ShamsiDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("نامه به خود", appName)
  }

  @Test
  fun `save and retrieve shamsi daily letter in room`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db =
      androidx.room.Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    try {
      val repo = LetterRepository(db.dailyLetterDao())
      val date = ShamsiDate(1405, 9, 7)

      val wasUpdate =
        repo.saveLetter(
          date = date,
          title = "سلام به خودم",
          body = "امروز روز پرباری بود و خیلی آرامش داشتم.",
          score = 88,
        )
      assertEquals(false, wasUpdate)

      val loaded = repo.getByDate(date)
      assertNotNull(loaded)
      assertEquals(88, loaded!!.score)
      assertEquals("سلام به خودم", loaded.title)

      val all = repo.allLettersAsc.first()
      assertEquals(1, all.size)
      assertEquals("1405-09-07", all.first().shamsiDateKey)
    } finally {
      db.close()
    }
  }
}
