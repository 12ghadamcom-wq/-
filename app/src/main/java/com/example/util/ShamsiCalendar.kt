package com.example.util

import java.util.Calendar

data class ShamsiDate(
  val year: Int,
  val month: Int,
  val day: Int,
) : Comparable<ShamsiDate> {

  val monthName: String
    get() = ShamsiCalendar.monthName(month)

  val dayOfWeekIndex: Int
    get() = ShamsiCalendar.dayOfWeekIndex(this) // 0 = شنبه ... 6 = جمعه

  val dayOfWeekName: String
    get() = ShamsiCalendar.weekdayName(dayOfWeekIndex)

  fun toKey(): String = "%04d-%02d-%02d".format(year, month, day)

  fun formattedFull(): String =
    "$dayOfWeekName، ${day.toPersianDigits()} $monthName ${year.toPersianDigits()}"

  fun formattedShort(): String = "${day.toPersianDigits()} $monthName"

  fun formattedMonthYear(): String = "$monthName ${year.toPersianDigits()}"

  fun formattedNumeric(): String =
    "${year.toPersianDigits()}/${month.toString().padStart(2, '0').toPersianDigits()}/${day.toString().padStart(2, '0').toPersianDigits()}"

  fun toEpochDays(): Long = ShamsiCalendar.shamsiToJdn(this)

  fun plusDays(days: Int): ShamsiDate = ShamsiCalendar.jdnToShamsi(toEpochDays() + days)

  fun minusDays(days: Int): ShamsiDate = plusDays(-days)

  fun previousDay(): ShamsiDate = minusDays(1)

  fun nextDay(): ShamsiDate = plusDays(1)

  fun daysUntil(other: ShamsiDate): Long = other.toEpochDays() - this.toEpochDays()

  override fun compareTo(other: ShamsiDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  companion object {
    fun fromKey(key: String): ShamsiDate? {
      val parts = key.split("-")
      if (parts.size != 3) return null
      val y = parts[0].toIntOrNull() ?: return null
      val m = parts[1].toIntOrNull() ?: return null
      val d = parts[2].toIntOrNull() ?: return null
      if (m !in 1..12 || d !in 1..31) return null
      return ShamsiDate(y, m, d)
    }
  }
}

object ShamsiCalendar {

  private val monthNames =
    listOf(
      "فروردین",
      "اردیبهشت",
      "خرداد",
      "تیر",
      "مرداد",
      "شهریور",
      "مهر",
      "آبان",
      "آذر",
      "دی",
      "بهمن",
      "اسفند",
    )

  private val weekdayNames =
    listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")

  val shortWeekdayHeaders = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

  fun monthName(month: Int): String = monthNames.getOrElse(month - 1) { "" }

  fun weekdayName(index: Int): String = weekdayNames.getOrElse(index) { "" }

  fun today(): ShamsiDate {
    val cal = Calendar.getInstance()
    return gregorianToShamsi(
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH) + 1,
      cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun isLeapYear(shamsiYear: Int): Boolean {
    val startOfYear = shamsiToJdn(ShamsiDate(shamsiYear, 1, 1))
    val startOfNextYear = shamsiToJdn(ShamsiDate(shamsiYear + 1, 1, 1))
    return (startOfNextYear - startOfYear) == 366L
  }

  fun daysInMonth(shamsiYear: Int, shamsiMonth: Int): Int =
    when (shamsiMonth) {
      in 1..6 -> 31
      in 7..11 -> 30
      12 -> if (isLeapYear(shamsiYear)) 30 else 29
      else -> 30
    }

  /**
   * Returns 0 for شنبه (Saturday) through 6 for جمعه (Friday).
   * JDN 0 corresponds to Monday (دوشنبه, index 2).
   */
  fun dayOfWeekIndex(date: ShamsiDate): Int {
    val jdn = shamsiToJdn(date)
    // JDN % 7 == 0 -> Monday (index 2).
    // Saturday is index 0, so (jdn + 2) % 7:
    // Monday (0) -> 2, Tuesday (1) -> 3, ..., Friday (4) -> 6, Saturday (5) -> 0, Sunday (6) -> 1
    return (((jdn + 2) % 7 + 7) % 7).toInt()
  }

  fun gregorianToShamsi(gy: Int, gm: Int, gd: Int): ShamsiDate {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days =
      355666 +
        (365 * gy) +
        ((gy2 + 3) / 4) -
        ((gy2 + 99) / 100) +
        ((gy2 + 399) / 400) +
        gd +
        gdm[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
      jy += (days - 1) / 365
      days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
      jm = 1 + (days / 31)
      jd = 1 + (days % 31)
    } else {
      jm = 7 + ((days - 186) / 30)
      jd = 1 + ((days - 186) % 30)
    }
    return ShamsiDate(jy, jm, jd)
  }

  fun shamsiToGregorian(date: ShamsiDate): Triple<Int, Int, Int> {
    val jyAdj = date.year + 1595
    var days =
      -355668 +
        (365 * jyAdj) +
        ((jyAdj / 33) * 8) +
        (((jyAdj % 33) + 3) / 4) +
        date.day +
        if (date.month < 7) (date.month - 1) * 31 else ((date.month - 7) * 30) + 186
    var gy = 400 * (days / 146097)
    days %= 146097
    if (days > 36524) {
      gy += 100 * (--days / 36524)
      days %= 36524
      if (days >= 365) days++
    }
    gy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
      gy += (days - 1) / 365
      days = (days - 1) % 365
    }
    var gd = days + 1
    val isGLeap = (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)
    val monthLengths = intArrayOf(0, 31, if (isGLeap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    var gm = 0
    while (gm < 13 && gd > monthLengths[gm]) {
      gd -= monthLengths[gm]
      gm++
    }
    return Triple(gy, gm, gd)
  }

  fun gregorianToJdn(gy: Int, gm: Int, gd: Int): Long {
    val a = (14L - gm) / 12L
    val y = gy + 4800L - a
    val m = gm + 12L * a - 3L
    return gd + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
  }

  fun jdnToGregorian(jdn: Long): Triple<Int, Int, Int> {
    val a = jdn + 32044L
    val b = (4L * a + 3L) / 146097L
    val c = a - (146097L * b) / 4L
    val d = (4L * c + 3L) / 1461L
    val e = c - (1461L * d) / 4L
    val m = (5L * e + 2L) / 153L
    val day = (e - (153L * m + 2L) / 5L + 1L).toInt()
    val month = (m + 3L - 12L * (m / 10L)).toInt()
    val year = (100L * b + d - 4800L + m / 10L).toInt()
    return Triple(year, month, day)
  }

  fun shamsiToJdn(date: ShamsiDate): Long {
    val (gy, gm, gd) = shamsiToGregorian(date)
    return gregorianToJdn(gy, gm, gd)
  }

  fun jdnToShamsi(jdn: Long): ShamsiDate {
    val (gy, gm, gd) = jdnToGregorian(jdn)
    return gregorianToShamsi(gy, gm, gd)
  }

  fun scoreMoodLabel(score: Int): String =
    when {
      score <= 20 -> "روز سخت"
      score <= 40 -> "کم‌انرژی"
      score <= 60 -> "معمولی و آرام"
      score <= 80 -> "خوب و امیدوار"
      else -> "درخشان و عالی"
    }
}

private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()

fun Long.toPersianDigits(): String = this.toString().toPersianDigits()

fun String.toPersianDigits(): String {
  val sb = StringBuilder(length)
  for (ch in this) {
    if (ch in '0'..'9') {
      sb.append(persianDigits[ch - '0'])
    } else {
      sb.append(ch)
    }
  }
  return sb.toString()
}
