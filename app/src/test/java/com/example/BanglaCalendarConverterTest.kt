package com.example

import com.example.data.local.entity.EventEntity
import com.example.data.repository.HolidayRepository
import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.CalDate
import com.example.domain.model.DigitFormatter
import com.example.domain.model.EventCategory
import com.example.domain.model.HolidayCategory
import com.example.domain.model.HolidayDateStatus
import com.example.ui.strings.BanglaStrings
import com.example.ui.strings.EnglishStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BanglaCalendarConverterTest {

  @Test
  fun `pohela boishakh is always april 14 in bangladesh calendar`() {
    val b2026 = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 4, 14))
    assertEquals(1433, b2026.year)
    assertEquals(1, b2026.month)
    assertEquals(1, b2026.day)
    assertEquals("বৈশাখ", b2026.monthNameBn)

    val dayBefore = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 4, 13))
    assertEquals(1432, dayBefore.year)
    assertEquals(12, dayBefore.month)
    assertEquals(30, dayBefore.day)
  }

  @Test
  fun `historic bangladesh dates align accurately`() {
    // 21 February = 8 Falgun
    val ekushey = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 2, 21))
    assertEquals(1432, ekushey.year)
    assertEquals(11, ekushey.month)
    assertEquals(8, ekushey.day)

    // 26 March = 12 Chaitra
    val independence = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 3, 26))
    assertEquals(1432, independence.year)
    assertEquals(12, independence.month)
    assertEquals(12, independence.day)

    // 1 December 2026 = 16 Ogrohayon 1433
    val dec1 = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 12, 1))
    assertEquals(1433, dec1.year)
    assertEquals(8, dec1.month)
    assertEquals(16, dec1.day)

    // 16 December = 1 Poush
    val victory = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 12, 16))
    assertEquals(1433, victory.year)
    assertEquals(9, victory.month)
    assertEquals(1, victory.day)
  }

  @Test
  fun `leap year falgun has 30 days and non-leap year falgun has 29 days`() {
    assertEquals(30, BanglaCalendarConverter.daysInBanglaMonth(1430, 11))
    val feb29 = BanglaCalendarConverter.toBanglaDate(CalDate(2024, 2, 29))
    assertEquals(1430, feb29.year)
    assertEquals(11, feb29.month)
    assertEquals(16, feb29.day)

    val mar14Leap = BanglaCalendarConverter.toBanglaDate(CalDate(2024, 3, 14))
    assertEquals(30, mar14Leap.day)
    assertEquals(11, mar14Leap.month)

    assertEquals(29, BanglaCalendarConverter.daysInBanglaMonth(1432, 11))
    val mar14NonLeap = BanglaCalendarConverter.toBanglaDate(CalDate(2026, 3, 14))
    assertEquals(29, mar14NonLeap.day)
    assertEquals(11, mar14NonLeap.month)

    assertEquals(1, BanglaCalendarConverter.toBanglaDate(CalDate(2024, 3, 15)).day)
    assertEquals(12, BanglaCalendarConverter.toBanglaDate(CalDate(2024, 3, 15)).month)
    assertEquals(1, BanglaCalendarConverter.toBanglaDate(CalDate(2026, 3, 15)).day)
    assertEquals(12, BanglaCalendarConverter.toBanglaDate(CalDate(2026, 3, 15)).month)
  }

  @Test
  fun `bidirectional round trip holds for ten consecutive years`() {
    var cursor = CalDate(2020, 1, 1)
    val end = CalDate(2030, 12, 31)
    while (cursor <= end) {
      val bangla = BanglaCalendarConverter.toBanglaDate(cursor)
      val roundTrip = BanglaCalendarConverter.toGregorianDate(bangla.year, bangla.month, bangla.day)
      assertEquals("Mismatch on $cursor -> $bangla", cursor, roundTrip)
      cursor = cursor.plusDays(1)
    }
  }

  @Test
  fun `bangla and gregorian grids have valid 7-column structure and synchronized dates`() {
    val banglaGrid = BanglaCalendarConverter.buildBanglaMonthGrid(1433, 8)
    assertTrue(banglaGrid.size % 7 == 0)
    assertEquals(30, banglaGrid.count { it != null })

    val decGrid = BanglaCalendarConverter.buildGregorianMonthGrid(2026, 12)
    assertTrue(decGrid.size % 7 == 0)
    assertEquals(31, decGrid.count { it != null })
    val dec1Cell = decGrid.first { it?.gregorianDate == CalDate(2026, 12, 1) }!!
    assertEquals(16, dec1Cell.day)
    assertEquals(8, dec1Cell.month)
  }

  @Test
  fun `bangla digits and bilingual strings format accurately`() {
    assertEquals("১৪৩৩", DigitFormatter.toBanglaDigits(1433))
    assertEquals("০১৬", DigitFormatter.toBanglaDigits("016"))
    assertEquals("মঙ্গলবার, ১ ডিসেম্বর ২০২৬", BanglaStrings.formatEnglishDate(CalDate(2026, 12, 1)))
    assertEquals("Tuesday, 1 December 2026", EnglishStrings.formatEnglishDate(CalDate(2026, 12, 1)))
  }

  @Test
  fun `holiday repository separates categories and flags moon-sighting dates`() {
    val holidays2026 = HolidayRepository.getHolidaysForYear(2026)
    assertTrue(holidays2026.any { it.category == HolidayCategory.NATIONAL })
    assertTrue(holidays2026.any { it.category == HolidayCategory.RELIGIOUS })
    assertTrue(holidays2026.any { it.category == HolidayCategory.FESTIVAL })

    val eid = holidays2026.first { it.id == "eid_ul_fitr_2026" }
    assertEquals(HolidayDateStatus.ESTIMATED_MOON_SIGHTING, eid.dateStatus)

    val victory = holidays2026.first { it.id == "victory_day_2026" }
    assertEquals(HolidayDateStatus.CONFIRMED, victory.dateStatus)
  }

  @Test
  fun `event entity calculates reminder trigger timestamp accurately`() {
    val event = EventEntity(
      id = 10L,
      title = "Final Exam",
      dateIso = "2026-12-15",
      hour = 10,
      minute = 30,
      categoryName = EventCategory.EXAM.name,
      reminderMinutesBefore = 30,
      reminderEnabled = true,
    )
    val eventMillis = event.eventTimestampMillis()
    val triggerMillis = event.triggerTimestampMillis()
    assertNotNull(triggerMillis)
    assertEquals(30 * 60_000L, eventMillis - triggerMillis!!)

    val disabled = event.copy(reminderEnabled = false)
    assertNull(disabled.triggerTimestampMillis())
  }
}
