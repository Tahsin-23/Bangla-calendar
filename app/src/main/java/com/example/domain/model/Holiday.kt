package com.example.domain.model

enum class HolidayCategory {
  NATIONAL,
  RELIGIOUS,
  FESTIVAL,
}

enum class HolidayDateStatus {
  CONFIRMED,
  ESTIMATED_MOON_SIGHTING,
}

data class Holiday(
  val id: String,
  val date: CalDate,
  val titleBn: String,
  val titleEn: String,
  val descriptionBn: String,
  val descriptionEn: String,
  val category: HolidayCategory,
  val isPublicHoliday: Boolean,
  val dateStatus: HolidayDateStatus = HolidayDateStatus.CONFIRMED,
  val durationDays: Int = 1,
) {
  val banglaDate: BanglaDate
    get() = BanglaCalendarConverter.toBanglaDate(date)
}
