package com.example.domain.model

/**
 * Official Bangladesh Bangla Academy (2019 Revised) Calendar Converter.
 *
 * Rules:
 * - Pohela Boishakh (1st Boishakh) is fixed to April 14 in the Gregorian calendar.
 * - Bangla year starts on April 14: gregorianYear - 593 (Apr 14..Dec 31),
 *   and gregorianYear - 594 (Jan 1..Apr 13).
 * - Months 1..6 (Boishakh..Ashwin): 31 days each.
 * - Months 7..10 (Kartik..Magh): 30 days each.
 * - Month 11 (Falgun): 29 days in a regular year, 30 days when the corresponding
 *   Gregorian year (banglaYear + 594) is a leap year.
 * - Month 12 (Chaitra): 30 days.
 */
object BanglaCalendarConverter {

  private const val YEAR_OFFSET_APR_TO_DEC = 593
  private const val YEAR_OFFSET_JAN_TO_APR = 594

  fun isBanglaLeapYear(banglaYear: Int): Boolean {
    val correspondingGregorianYear = banglaYear + YEAR_OFFSET_JAN_TO_APR
    return CalDate.isGregorianLeapYear(correspondingGregorianYear)
  }

  fun daysInBanglaMonth(banglaYear: Int, banglaMonth: Int): Int {
    require(banglaMonth in 1..12) { "Bangla month must be 1..12, got $banglaMonth" }
    return when (banglaMonth) {
      in 1..6 -> 31
      in 7..10 -> 30
      11 -> if (isBanglaLeapYear(banglaYear)) 30 else 29
      12 -> 30
      else -> throw IllegalArgumentException("Invalid Bangla month: $banglaMonth")
    }
  }

  fun toBanglaDate(date: CalDate): BanglaDate {
    val isBeforePohelaBoishakh =
      date.month < 4 || (date.month == 4 && date.day < 14)

    val banglaYear =
      if (isBeforePohelaBoishakh) {
        date.year - YEAR_OFFSET_JAN_TO_APR
      } else {
        date.year - YEAR_OFFSET_APR_TO_DEC
      }

    val startGregorianYear = banglaYear + YEAR_OFFSET_APR_TO_DEC
    val pohelaBoishakh = CalDate(startGregorianYear, 4, 14)
    var remainingDays = (date.toEpochDay() - pohelaBoishakh.toEpochDay()).toInt()

    var month = 1
    while (month <= 12) {
      val monthDays = daysInBanglaMonth(banglaYear, month)
      if (remainingDays < monthDays) {
        break
      }
      remainingDays -= monthDays
      month++
    }

    val banglaDay = remainingDays + 1
    return BanglaDate(
      year = banglaYear,
      month = month,
      day = banglaDay,
      dayOfWeekIndex = date.dayOfWeekIndex,
      gregorianDate = date,
    )
  }

  fun toGregorianDate(banglaYear: Int, banglaMonth: Int, banglaDay: Int): CalDate {
    require(banglaMonth in 1..12) { "Bangla month must be 1..12, got $banglaMonth" }
    val maxDay = daysInBanglaMonth(banglaYear, banglaMonth)
    require(banglaDay in 1..maxDay) {
      "Bangla day must be 1..$maxDay for $banglaYear-$banglaMonth, got $banglaDay"
    }

    val startGregorianYear = banglaYear + YEAR_OFFSET_APR_TO_DEC
    val pohelaBoishakh = CalDate(startGregorianYear, 4, 14)

    var daysOffset = 0
    for (m in 1 until banglaMonth) {
      daysOffset += daysInBanglaMonth(banglaYear, m)
    }
    daysOffset += (banglaDay - 1)

    return pohelaBoishakh.plusDays(daysOffset)
  }

  fun nextBanglaMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month == 12) (year + 1) to 1 else year to (month + 1)

  fun previousBanglaMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month == 1) (year - 1) to 12 else year to (month - 1)

  fun nextGregorianMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month == 12) (year + 1) to 1 else year to (month + 1)

  fun previousGregorianMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month == 1) (year - 1) to 12 else year to (month - 1)

  /**
   * Builds a 7-column calendar grid (Sunday=0 .. Saturday=6) for a Bangla month,
   * padded with null cells before day 1 and after the last day of the month.
   */
  fun buildBanglaMonthGrid(banglaYear: Int, banglaMonth: Int): List<BanglaDate?> {
    val totalDays = daysInBanglaMonth(banglaYear, banglaMonth)
    val firstDayGregorian = toGregorianDate(banglaYear, banglaMonth, 1)
    val leadingBlanks = firstDayGregorian.dayOfWeekIndex

    val cells = ArrayList<BanglaDate?>(42)
    repeat(leadingBlanks) { cells.add(null) }
    for (day in 1..totalDays) {
      val greg = firstDayGregorian.plusDays(day - 1)
      cells.add(
        BanglaDate(
          year = banglaYear,
          month = banglaMonth,
          day = day,
          dayOfWeekIndex = greg.dayOfWeekIndex,
          gregorianDate = greg,
        )
      )
    }
    while (cells.size % 7 != 0) {
      cells.add(null)
    }
    return cells
  }

  /**
   * Builds a 7-column calendar grid (Sunday=0 .. Saturday=6) for a Gregorian month,
   * paired with its exact BanglaDate conversion for each day.
   */
  fun buildGregorianMonthGrid(year: Int, month: Int): List<BanglaDate?> {
    val totalDays = CalDate.daysInGregorianMonth(year, month)
    val firstDay = CalDate(year, month, 1)
    val leadingBlanks = firstDay.dayOfWeekIndex

    val cells = ArrayList<BanglaDate?>(42)
    repeat(leadingBlanks) { cells.add(null) }
    for (day in 1..totalDays) {
      val greg = CalDate(year, month, day)
      cells.add(toBanglaDate(greg))
    }
    while (cells.size % 7 != 0) {
      cells.add(null)
    }
    return cells
  }
}
