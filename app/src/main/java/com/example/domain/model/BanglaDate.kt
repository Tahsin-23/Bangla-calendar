package com.example.domain.model

data class BanglaDate(
  val year: Int,
  val month: Int, // 1..12 (1 = Boishakh, 12 = Chaitra)
  val day: Int,   // 1..31
  val dayOfWeekIndex: Int, // 0 = Sunday .. 6 = Saturday
  val gregorianDate: CalDate,
) {
  val monthNameBn: String
    get() = BanglaCalendarNames.monthsBn[month - 1]

  val monthNameEn: String
    get() = BanglaCalendarNames.monthsEn[month - 1]

  val seasonBn: String
    get() = BanglaCalendarNames.seasonsBn[(month - 1) / 2]

  val seasonEn: String
    get() = BanglaCalendarNames.seasonsEn[(month - 1) / 2]

  val weekdayBn: String
    get() = BanglaCalendarNames.weekdaysBn[dayOfWeekIndex]

  val weekdayEn: String
    get() = BanglaCalendarNames.weekdaysEn[dayOfWeekIndex]

  fun formattedDateBn(): String =
    "${DigitFormatter.toBanglaDigits(day)} $monthNameBn ${DigitFormatter.toBanglaDigits(year)}"

  fun formattedDateEn(): String = "$day $monthNameEn $year"
}

object BanglaCalendarNames {
  val monthsBn = listOf(
    "বৈশাখ",
    "জ্যৈষ্ঠ",
    "আষাঢ়",
    "শ্রাবণ",
    "ভাদ্র",
    "আশ্বিন",
    "কার্তিক",
    "অগ্রহায়ণ",
    "পৌষ",
    "মাঘ",
    "ফাল্গুন",
    "চৈত্র",
  )

  val monthsEn = listOf(
    "Boishakh",
    "Joishtho",
    "Asharh",
    "Srabon",
    "Bhadro",
    "Ashwin",
    "Kartik",
    "Ogrohayon",
    "Poush",
    "Magh",
    "Falgun",
    "Chaitra",
  )

  val seasonsBn = listOf("গ্রীষ্ম", "বর্ষা", "শরৎ", "হেমন্ত", "শীত", "বসন্ত")
  val seasonsEn = listOf("Summer", "Monsoon", "Autumn", "Late Autumn", "Winter", "Spring")

  val weekdaysBn = listOf(
    "রবিবার",
    "সোমবার",
    "মঙ্গলবার",
    "বুধবার",
    "বৃহস্পতিবার",
    "শুক্রবার",
    "শনিবার",
  )

  val weekdaysShortBn = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")

  val weekdaysEn = listOf(
    "Sunday",
    "Monday",
    "Tuesday",
    "Wednesday",
    "Thursday",
    "Friday",
    "Saturday",
  )

  val weekdaysShortEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

  val englishMonthsBn = listOf(
    "জানুয়ারি",
    "ফেব্রুয়ারি",
    "মার্চ",
    "এপ্রিল",
    "মে",
    "জুন",
    "জুলাই",
    "আগস্ট",
    "সেপ্টেম্বর",
    "অক্টোবর",
    "নভেম্বর",
    "ডিসেম্বর",
  )

  val englishMonthsEn = listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December",
  )

  val englishMonthsShortEn = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
  )

  val englishMonthsShortBn = listOf(
    "জানু", "ফেব্রু", "মার্চ", "এপ্রি", "মে", "জুন",
    "জুলা", "আগ", "সেপ্টে", "অক্টো", "নভে", "ডিসে",
  )
}
