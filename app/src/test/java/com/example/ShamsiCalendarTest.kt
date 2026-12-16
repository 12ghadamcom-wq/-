package com.example

import com.example.util.ShamsiCalendar
import com.example.util.ShamsiDate
import com.example.util.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShamsiCalendarTest {

  @Test
  fun `known gregorian to shamsi conversions are exact`() {
    assertEquals(ShamsiDate(1405, 9, 7), ShamsiCalendar.gregorianToShamsi(2026, 11, 28))
    assertEquals(ShamsiDate(1405, 1, 1), ShamsiCalendar.gregorianToShamsi(2026, 3, 21))
    assertEquals(ShamsiDate(1404, 1, 1), ShamsiCalendar.gregorianToShamsi(2025, 3, 21))
    assertEquals(ShamsiDate(1403, 12, 30), ShamsiCalendar.gregorianToShamsi(2025, 3, 20))
  }

  @Test
  fun `shamsi to gregorian round trip matches`() {
    val testDate = ShamsiDate(1405, 9, 7)
    val (gy, gm, gd) = ShamsiCalendar.shamsiToGregorian(testDate)
    assertEquals(Triple(2026, 11, 28), Triple(gy, gm, gd))
    assertEquals(testDate, ShamsiCalendar.gregorianToShamsi(gy, gm, gd))
  }

  @Test
  fun `leap year and month lengths are accurate`() {
    assertTrue(ShamsiCalendar.isLeapYear(1403))
    assertFalse(ShamsiCalendar.isLeapYear(1404))
    assertFalse(ShamsiCalendar.isLeapYear(1405))
    assertEquals(30, ShamsiCalendar.daysInMonth(1403, 12))
    assertEquals(29, ShamsiCalendar.daysInMonth(1405, 12))
    assertEquals(31, ShamsiCalendar.daysInMonth(1405, 1))
    assertEquals(30, ShamsiCalendar.daysInMonth(1405, 9))
  }

  @Test
  fun `weekday and date arithmetic work correctly`() {
    val az7 = ShamsiDate(1405, 9, 7) // 2026-11-28 is Saturday (شنبه)
    assertEquals("شنبه", az7.dayOfWeekName)
    assertEquals("شنبه، ۷ آذر ۱۴۰۵", az7.formattedFull())
    assertEquals(ShamsiDate(1405, 9, 6), az7.previousDay())
    assertEquals(ShamsiDate(1405, 9, 8), az7.nextDay())
    assertEquals("۱۰۵", 105.toPersianDigits())
  }
}
