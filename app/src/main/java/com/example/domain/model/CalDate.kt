package com.example.domain.model

import java.util.Calendar
import java.util.TimeZone

/**
 * Lightweight, immutable Gregorian date compatible with Android API 24+ without desugaring.
 */
data class CalDate(
  val year: Int,
  val month: Int, // 1..12
  val day: Int,   // 1..31
) : Comparable<CalDate> {

  init {
    require(month in 1..12) { "Month must be 1..12, got $month" }
    val maxDay = daysInGregorianMonth(year, month)
    require(day in 1..maxDay) { "Day must be 1..$maxDay for $year-$month, got $day" }
  }

  override fun compareTo(other: CalDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  /** Returns 0 = Sunday, 1 = Monday, ..., 6 = Saturday using Sakamoto's algorithm. */
  val dayOfWeekIndex: Int
    get() {
      val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
      var y = year
      if (month < 3) y -= 1
      return (y + y / 4 - y / 100 + y / 400 + t[month - 1] + day) % 7
    }

  fun toEpochDay(): Long {
    // Civil date to days since 1970-01-01 (Howard Hinnant's algorithm)
    val y = year - if (month <= 2) 1 else 0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return (era * 146097 + doe - 719468).toLong()
  }

  fun plusDays(days: Int): CalDate = fromEpochDay(toEpochDay() + days.toLong())

  fun minusDays(days: Int): CalDate = plusDays(-days)

  fun toIsoString(): String {
    val m = month.toString().padStart(2, '0')
    val d = day.toString().padStart(2, '0')
    return "$year-$m-$d"
  }

  fun toMillisAt(hour: Int, minute: Int, timeZone: TimeZone = TimeZone.getDefault()): Long {
    val cal = Calendar.getInstance(timeZone)
    cal.set(year, month - 1, day, hour, minute, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
  }

  companion object {
    fun today(): CalDate {
      val cal = Calendar.getInstance()
      return CalDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun fromMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): CalDate {
      val cal = Calendar.getInstance(timeZone)
      cal.timeInMillis = millis
      return CalDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun fromIsoString(iso: String): CalDate {
      val parts = iso.split("-")
      require(parts.size == 3) { "Invalid ISO date: $iso" }
      return CalDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    }

    fun fromEpochDay(epochDay: Long): CalDate {
      val z = epochDay + 719468
      val era = (if (z >= 0) z else z - 146096) / 146097
      val doe = (z - era * 146097).toInt()
      val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
      val y = yoe + era * 400
      val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
      val mp = (5 * doy + 2) / 153
      val d = doy - (153 * mp + 2) / 5 + 1
      val m = mp + if (mp < 10) 3 else -9
      val finalYear = (y + if (m <= 2) 1 else 0).toInt()
      return CalDate(finalYear, m, d)
    }

    fun isGregorianLeapYear(year: Int): Boolean =
      (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInGregorianMonth(year: Int, month: Int): Int =
      when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> throw IllegalArgumentException("Invalid month: $month")
      }
  }
}

object DigitFormatter {
  private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

  fun toBanglaDigits(number: Int): String = toBanglaDigits(number.toString())

  fun toBanglaDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(banglaDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }
}
