package com.example.data.repository

import com.example.domain.model.BanglaCalendarConverter
import com.example.domain.model.CalDate
import com.example.domain.model.Holiday
import com.example.domain.model.HolidayCategory
import com.example.domain.model.HolidayDateStatus

/**
 * Provides Bangladesh government public holidays, religious observances, and cultural festivals.
 * Kept strictly separated from calendar date conversion logic so future years can be updated easily.
 *
 * Lunar/Islamic observances are explicitly tagged as [HolidayDateStatus.ESTIMATED_MOON_SIGHTING]
 * unless officially confirmed, so users are never misled about moon-sighting variance.
 */
object HolidayRepository {

  fun getHolidaysForYear(year: Int): List<Holiday> {
    val list = mutableListOf<Holiday>()
    list += fixedNationalAndCulturalHolidays(year)
    list += lunarAndSolarVariableHolidays(year)
    return list.sortedBy { it.date }
  }

  fun getHolidaysForDate(date: CalDate): List<Holiday> =
    getHolidaysForYear(date.year).filter { holiday ->
      val start = holiday.date.toEpochDay()
      val end = start + holiday.durationDays - 1
      date.toEpochDay() in start..end
    }

  fun getHolidaysForMonth(year: Int, month: Int): Map<CalDate, List<Holiday>> {
    val map = mutableMapOf<CalDate, MutableList<Holiday>>()
    for (holiday in getHolidaysForYear(year)) {
      for (offset in 0 until holiday.durationDays) {
        val d = holiday.date.plusDays(offset)
        if (d.year == year && d.month == month) {
          map.getOrPut(d) { mutableListOf() }.add(holiday)
        }
      }
    }
    return map
  }

  fun getHolidaysInRange(start: CalDate, end: CalDate): Map<CalDate, List<Holiday>> {
    val years = (start.year..end.year).toList()
    val map = mutableMapOf<CalDate, MutableList<Holiday>>()
    val startEpoch = start.toEpochDay()
    val endEpoch = end.toEpochDay()
    for (y in years) {
      for (holiday in getHolidaysForYear(y)) {
        for (offset in 0 until holiday.durationDays) {
          val d = holiday.date.plusDays(offset)
          val e = d.toEpochDay()
          if (e in startEpoch..endEpoch) {
            map.getOrPut(d) { mutableListOf() }.add(holiday)
          }
        }
      }
    }
    return map
  }

  private fun fixedNationalAndCulturalHolidays(year: Int): List<Holiday> {
    val pohelaFalgun = BanglaCalendarConverter.toGregorianDate(year - 594, 11, 1) // 1 Falgun = Feb 14
    val pohelaBoishakh = CalDate(year, 4, 14) // 1 Boishakh = Apr 14
    val nobanno = BanglaCalendarConverter.toGregorianDate(year - 593, 8, 1) // 1 Ogrohayon = Nov 16

    return listOf(
      Holiday(
        id = "ekushey_$year",
        date = CalDate(year, 2, 21),
        titleBn = "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস",
        titleEn = "Shaheed Dibosh & International Mother Language Day",
        descriptionBn = "১৯৫২ সালের ভাষা আন্দোলনের অমর শহীদদের স্মরণে পালিত জাতীয় দিবস ও সরকারি ছুটি।",
        descriptionEn = "National public holiday honoring the martyrs of the 1952 Bengali Language Movement.",
        category = HolidayCategory.NATIONAL,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "pohela_falgun_$year",
        date = pohelaFalgun,
        titleBn = "পহেলা ফাল্গুন (বসন্ত উৎসব)",
        titleEn = "Pohela Falgun (Spring Festival)",
        descriptionBn = "বাংলা বসন্তের প্রথম দিন। বাংলাদেশে আনন্দ-উৎসবের মাধ্যমে বরণ করা হয়।",
        descriptionEn = "First day of Bengali Spring (Falgun), celebrated across Bangladesh with music and yellow attire.",
        category = HolidayCategory.FESTIVAL,
        isPublicHoliday = false,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "independence_day_$year",
        date = CalDate(year, 3, 26),
        titleBn = "স্বাধীনতা ও জাতীয় দিবস",
        titleEn = "Independence & National Day",
        descriptionBn = "বাংলাদেশের মহান স্বাধীনতা ও জাতীয় দিবস উপলক্ষে সাধারণ সরকারি ছুটি।",
        descriptionEn = "Commemorates Bangladesh's declaration of independence in 1971. Official public holiday.",
        category = HolidayCategory.NATIONAL,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "pohela_boishakh_$year",
        date = pohelaBoishakh,
        titleBn = "পহেলা বৈশাখ (বাংলা নববর্ষ)",
        titleEn = "Pohela Boishakh (Bengali New Year)",
        descriptionBn = "বাংলা নববর্ষের প্রথম দিন। সরকারি ছুটি ও বাংলাদেশের সর্বজনীন সাংস্কৃতিক উৎসব।",
        descriptionEn = "First day of the Bangla calendar year. Official public holiday and nationwide cultural celebration.",
        category = HolidayCategory.FESTIVAL,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "may_day_$year",
        date = CalDate(year, 5, 1),
        titleBn = "মহান মে দিবস",
        titleEn = "International Workers' Day (May Day)",
        descriptionBn = "আন্তর্জাতিক শ্রমিক দিবস উপলক্ষে বাংলাদেশের সাধারণ সরকারি ছুটি।",
        descriptionEn = "Official public holiday honoring workers' rights and contributions.",
        category = HolidayCategory.NATIONAL,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "rabindra_jayanti_$year",
        date = BanglaCalendarConverter.toGregorianDate(year - 593, 1, 25),
        titleBn = "রবীন্দ্র জয়ন্তী (২৫শে বৈশাখ)",
        titleEn = "Rabindra Jayanti (25th Boishakh)",
        descriptionBn = "বিশ্বকবি রবীন্দ্রনাথ ঠাকুরের জন্মবার্ষিকী উপলক্ষে সাংস্কৃতিক উৎসব।",
        descriptionEn = "Birth anniversary of Nobel laureate poet Rabindranath Tagore.",
        category = HolidayCategory.FESTIVAL,
        isPublicHoliday = false,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "nazrul_jayanti_$year",
        date = BanglaCalendarConverter.toGregorianDate(year - 593, 2, 11),
        titleBn = "নজরুল জয়ন্তী (১১ই জ্যৈষ্ঠ)",
        titleEn = "Nazrul Jayanti (11th Joishtho)",
        descriptionBn = "জাতীয় কবি কাজী নজরুল ইসলামের জন্মবার্ষিকী উপলক্ষে সাংস্কৃতিক আয়োজন।",
        descriptionEn = "Birth anniversary of Bangladesh's National Poet Kazi Nazrul Islam.",
        category = HolidayCategory.FESTIVAL,
        isPublicHoliday = false,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "july_uprising_$year",
        date = CalDate(year, 8, 5),
        titleBn = "জুলাই গণ-অভ্যুত্থান দিবস",
        titleEn = "July Mass Uprising Day",
        descriptionBn = "২০২৪ সালের জুলাই গণ-অভ্যুত্থানের স্মরণে বাংলাদেশের জাতীয় দিবস ও সরকারি ছুটি।",
        descriptionEn = "National public holiday commemorating the July 2024 Mass Uprising in Bangladesh.",
        category = HolidayCategory.NATIONAL,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "nobanno_$year",
        date = nobanno,
        titleBn = "নবান্ন উৎসব (১লা অগ্রহায়ণ)",
        titleEn = "Nobanno Festival (New Harvest)",
        descriptionBn = "নতুন আমন ধান কাটার পর বাংলার ঐতিহ্যবাহী নবান্ন উৎসব।",
        descriptionEn = "Traditional Bengali harvest celebration marking the arrival of new winter paddy.",
        category = HolidayCategory.FESTIVAL,
        isPublicHoliday = false,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "martyred_intellectuals_$year",
        date = CalDate(year, 12, 14),
        titleBn = "শহীদ বুদ্ধিজীবী দিবস",
        titleEn = "Martyred Intellectuals Day",
        descriptionBn = "১৯৭১ সালের ১৪ই ডিসেম্বর নিহত শহীদ বুদ্ধিজীবীদের স্মরণে জাতীয় শোক ও শ্রদ্ধা দিবস।",
        descriptionEn = "National observance remembering the intellectuals martyred on December 14, 1971.",
        category = HolidayCategory.NATIONAL,
        isPublicHoliday = false,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "victory_day_$year",
        date = CalDate(year, 12, 16),
        titleBn = "মহান বিজয় দিবস",
        titleEn = "Victory Day",
        descriptionBn = "১৯৭১ সালের মহান মুক্তিযুদ্ধে বিজয়ের স্মরণে বাংলাদেশের সাধারণ সরকারি ছুটি।",
        descriptionEn = "Commemorates Bangladesh's victory in the 1971 Liberation War. Official public holiday.",
        category = HolidayCategory.NATIONAL,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
      Holiday(
        id = "christmas_$year",
        date = CalDate(year, 12, 25),
        titleBn = "যীশু খ্রিস্টের জন্মদিন (বড়দিন)",
        titleEn = "Christmas Day (Borodin)",
        descriptionBn = "খ্রিস্টান ধর্মাবলম্বীদের সবচেয়ে বড় ধর্মীয় উৎসব ও বাংলাদেশের সাধারণ সরকারি ছুটি।",
        descriptionEn = "Major Christian festival celebrating the birth of Jesus Christ. Official public holiday.",
        category = HolidayCategory.RELIGIOUS,
        isPublicHoliday = true,
        dateStatus = HolidayDateStatus.CONFIRMED,
      ),
    )
  }

  private fun lunarAndSolarVariableHolidays(year: Int): List<Holiday> {
    val curated = curatedVariableHolidaysByYear[year]
    if (curated != null) return curated

    // Fallback algorithmic estimates for years outside curated table (e.g. > 2029)
    // Islamic lunar year shifts ~11 days earlier per Gregorian year from 2026 baseline.
    val yearDelta = year - 2026
    val approxShiftDays = Math.round(yearDelta * -10.875).toInt()
    return listOf(
      islamicHoliday(
        id = "shab_e_barat_$year",
        date = CalDate(2026, 2, 4).plusDays(approxShiftDays),
        titleBn = "শবে বরাত",
        titleEn = "Shab-e-Barat",
        descriptionBn = "পবিত্র শবে বরাত (আনুমানিক তারিখ — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Night of Forgiveness (estimated date, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "ramadan_start_$year",
        date = CalDate(2026, 2, 19).plusDays(approxShiftDays),
        titleBn = "পবিত্র রমজান শুরু",
        titleEn = "Start of Ramadan",
        descriptionBn = "মাহে রমজানের প্রথম দিন (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "First day of the holy month of Ramadan (estimated, subject to moon sighting).",
        isPublic = false,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "shab_e_qadr_$year",
        date = CalDate(2026, 3, 17).plusDays(approxShiftDays),
        titleBn = "পবিত্র শবে কদর (লাইলাতুল কদর)",
        titleEn = "Shab-e-Qadr (Laylatul Qadr)",
        descriptionBn = "পবিত্র লাইলাতুল কদর (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Night of Decree during Ramadan (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "eid_ul_fitr_$year",
        date = CalDate(2026, 3, 21).plusDays(approxShiftDays),
        titleBn = "পবিত্র ঈদুল ফিতর",
        titleEn = "Eid-ul-Fitr",
        descriptionBn = "মুসলমানদের প্রধান ধর্মীয় উৎসব ঈদুল ফিতর (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Festival marking the end of Ramadan (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
        durationDays = 3,
      ),
      islamicHoliday(
        id = "eid_ul_adha_$year",
        date = CalDate(2026, 5, 28).plusDays(approxShiftDays),
        titleBn = "পবিত্র ঈদুল আযহা",
        titleEn = "Eid-ul-Adha",
        descriptionBn = "পবিত্র ঈদুল আযহা বা কোরবানির ঈদ (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Festival of Sacrifice (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
        durationDays = 3,
      ),
      islamicHoliday(
        id = "ashura_$year",
        date = CalDate(2026, 6, 26).plusDays(approxShiftDays),
        titleBn = "পবিত্র আশুরা",
        titleEn = "Ashura (10th Muharram)",
        descriptionBn = "পবিত্র আশুরা দিবস (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "10th of Muharram observance (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "eid_miladunnabi_$year",
        date = CalDate(2026, 8, 26).plusDays(approxShiftDays),
        titleBn = "পবিত্র ঈদে মিলাদুন্নবী (সা.)",
        titleEn = "Eid-e-Miladunnabi (SM)",
        descriptionBn = "হযরত মুহাম্মদ (সা.)-এর জন্ম ও ওফাত দিবস (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Prophet Muhammad's (SM) birth observance (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
    ).filter { it.date.year == year }
  }

  private fun islamicHoliday(
    id: String,
    date: CalDate,
    titleBn: String,
    titleEn: String,
    descriptionBn: String,
    descriptionEn: String,
    isPublic: Boolean,
    status: HolidayDateStatus,
    durationDays: Int = 1,
  ) = Holiday(
    id = id,
    date = date,
    titleBn = titleBn,
    titleEn = titleEn,
    descriptionBn = descriptionBn,
    descriptionEn = descriptionEn,
    category = HolidayCategory.RELIGIOUS,
    isPublicHoliday = isPublic,
    dateStatus = status,
    durationDays = durationDays,
  )

  private fun religiousConfirmed(
    id: String,
    date: CalDate,
    titleBn: String,
    titleEn: String,
    descriptionBn: String,
    descriptionEn: String,
    isPublic: Boolean = true,
    durationDays: Int = 1,
  ) = Holiday(
    id = id,
    date = date,
    titleBn = titleBn,
    titleEn = titleEn,
    descriptionBn = descriptionBn,
    descriptionEn = descriptionEn,
    category = HolidayCategory.RELIGIOUS,
    isPublicHoliday = isPublic,
    dateStatus = HolidayDateStatus.CONFIRMED,
    durationDays = durationDays,
  )

  private val curatedVariableHolidaysByYear: Map<Int, List<Holiday>> = mapOf(
    2025 to listOf(
      islamicHoliday(
        id = "shab_e_barat_2025",
        date = CalDate(2025, 2, 15),
        titleBn = "শবে বরাত",
        titleEn = "Shab-e-Barat",
        descriptionBn = "পবিত্র শবে বরাত উপলক্ষে নির্বাহী আদেশে সরকারি ছুটি।",
        descriptionEn = "Night of Forgiveness — Bangladesh government executive-order holiday.",
        isPublic = true,
        status = HolidayDateStatus.CONFIRMED,
      ),
      islamicHoliday(
        id = "ramadan_start_2025",
        date = CalDate(2025, 3, 2),
        titleBn = "পবিত্র রমজান শুরু",
        titleEn = "Start of Ramadan",
        descriptionBn = "মাহে রমজানের প্রথম দিন (বাংলাদেশে চাঁদ দেখার ভিত্তিতে পালিত)।",
        descriptionEn = "First day of the holy month of Ramadan in Bangladesh.",
        isPublic = false,
        status = HolidayDateStatus.CONFIRMED,
      ),
      islamicHoliday(
        id = "shab_e_qadr_2025",
        date = CalDate(2025, 3, 28),
        titleBn = "পবিত্র শবে কদর",
        titleEn = "Shab-e-Qadr",
        descriptionBn = "হাজার মাসের চেয়ে উত্তম রজনী — লাইলাতুল কদর।",
        descriptionEn = "Night of Decree observed on 27th Ramadan night.",
        isPublic = true,
        status = HolidayDateStatus.CONFIRMED,
      ),
      islamicHoliday(
        id = "eid_ul_fitr_2025",
        date = CalDate(2025, 3, 30),
        titleBn = "পবিত্র ঈদুল ফিতর",
        titleEn = "Eid-ul-Fitr",
        descriptionBn = "রমজান শেষে মুসলমানদের প্রধান ধর্মীয় উৎসব।",
        descriptionEn = "Major Islamic festival celebrating the completion of Ramadan.",
        isPublic = true,
        status = HolidayDateStatus.CONFIRMED,
        durationDays = 3,
      ),
      religiousConfirmed(
        id = "buddha_purnima_2025",
        date = CalDate(2025, 5, 11),
        titleBn = "বুদ্ধ পূর্ণিমা (বৈশাখী পূর্ণিমা)",
        titleEn = "Buddha Purnima",
        descriptionBn = "বৌদ্ধ ধর্মাবলম্বীদের প্রধান ধর্মীয় উৎসব ও বাংলাদেশের সরকারি ছুটি।",
        descriptionEn = "Celebrates the birth, enlightenment, and passing of Gautama Buddha.",
      ),
      islamicHoliday(
        id = "eid_ul_adha_2025",
        date = CalDate(2025, 6, 6),
        titleBn = "পবিত্র ঈদুল আযহা",
        titleEn = "Eid-ul-Adha",
        descriptionBn = "কোরবানির ঈদ ও ত্যাগের মহিমায় ভাস্বর ধর্মীয় উৎসব।",
        descriptionEn = "Festival of Sacrifice observed across Bangladesh.",
        isPublic = true,
        status = HolidayDateStatus.CONFIRMED,
        durationDays = 3,
      ),
      islamicHoliday(
        id = "ashura_2025",
        date = CalDate(2025, 7, 6),
        titleBn = "পবিত্র আশুরা",
        titleEn = "Ashura",
        descriptionBn = "১০ই মহররম পবিত্র আশুরা উপলক্ষে সরকারি ছুটি।",
        descriptionEn = "10th of Muharram observance and official public holiday.",
        isPublic = true,
        status = HolidayDateStatus.CONFIRMED,
      ),
      religiousConfirmed(
        id = "janmashtami_2025",
        date = CalDate(2025, 8, 16),
        titleBn = "জন্মাষ্টমী",
        titleEn = "Shubho Janmashtami",
        descriptionBn = "ভগবান শ্রীকৃষ্ণের জন্মতিথি উপলক্ষে সরকারি ছুটি।",
        descriptionEn = "Birth anniversary of Lord Krishna. Official public holiday.",
      ),
      islamicHoliday(
        id = "eid_miladunnabi_2025",
        date = CalDate(2025, 9, 6),
        titleBn = "পবিত্র ঈদে মিলাদুন্নবী (সা.)",
        titleEn = "Eid-e-Miladunnabi (SM)",
        descriptionBn = "মহানবী হযরত মুহাম্মদ (সা.)-এর জন্ম ও ওফাত দিবস।",
        descriptionEn = "Observance of Prophet Muhammad's (SM) birth and passing.",
        isPublic = true,
        status = HolidayDateStatus.CONFIRMED,
      ),
      religiousConfirmed(
        id = "durga_puja_2025",
        date = CalDate(2025, 10, 1),
        titleBn = "শারদীয় দুর্গাপূজা (নবমী ও বিজয়া দশমী)",
        titleEn = "Durga Puja (Maha Nabami & Bijoya Dashami)",
        descriptionBn = "হিন্দু ধর্মাবলম্বীদের প্রধান উৎসব দুর্গাপূজার মহা নবমী ও বিজয়া দশমীর সরকারি ছুটি।",
        descriptionEn = "Major Hindu festival culminating in Bijoya Dashami.",
        durationDays = 2,
      ),
    ),
    2026 to listOf(
      religiousConfirmed(
        id = "saraswati_puja_2026",
        date = CalDate(2026, 1, 23),
        titleBn = "সরস্বতী পূজা",
        titleEn = "Saraswati Puja",
        descriptionBn = "বিদ্যার দেবী সরস্বতীর আরাধনা উৎসব (ঐচ্ছিক ধর্মীয় উৎসব)।",
        descriptionEn = "Hindu festival dedicated to Goddess Saraswati, patron of knowledge and arts.",
        isPublic = false,
      ),
      islamicHoliday(
        id = "shab_e_barat_2026",
        date = CalDate(2026, 2, 4),
        titleBn = "শবে বরাত",
        titleEn = "Shab-e-Barat",
        descriptionBn = "পবিত্র শবে বরাত (১৫ই শাবান)। চাঁদ দেখার উপর নির্ভর করে তারিখ পরিবর্তিত হতে পারে।",
        descriptionEn = "Night of Forgiveness (15th Sha'ban). Official date depends on moon sighting in Bangladesh.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "ramadan_start_2026",
        date = CalDate(2026, 2, 19),
        titleBn = "পবিত্র মাহে রমজান শুরু",
        titleEn = "First Day of Ramadan",
        descriptionBn = "মাহে রমজানের প্রথম রোজা (চাঁদ দেখার উপর নির্ভরশীল আনুমানিক তারিখ)।",
        descriptionEn = "Estimated first day of Ramadan fasting, subject to moon sighting.",
        isPublic = false,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "shab_e_qadr_2026",
        date = CalDate(2026, 3, 17),
        titleBn = "পবিত্র শবে কদর (লাইলাতুল কদর)",
        titleEn = "Shab-e-Qadr (Laylatul Qadr)",
        descriptionBn = "পবিত্র লাইলাতুল কদর। চাঁদ দেখার উপর নির্ভরশীল আনুমানিক তারিখ।",
        descriptionEn = "Night of Decree (27th Ramadan night). Estimated date subject to moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "jumatul_wida_2026",
        date = CalDate(2026, 3, 20),
        titleBn = "জুমাতুল বিদা",
        titleEn = "Jumatul Wida",
        descriptionBn = "পবিত্র রমজান মাসের শেষ শুক্রবার (চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Last Friday of Ramadan (subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "eid_ul_fitr_2026",
        date = CalDate(2026, 3, 21),
        titleBn = "পবিত্র ঈদুল ফিতর",
        titleEn = "Eid-ul-Fitr",
        descriptionBn = "পবিত্র ঈদুল ফিতর ও তৎসংলগ্ন ছুটি (চাঁদ দেখার উপর নির্ভরশীল আনুমানিক তারিখ)।",
        descriptionEn = "Eid-ul-Fitr holiday period. Exact start date depends on Shawwal moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
        durationDays = 3,
      ),
      religiousConfirmed(
        id = "buddha_purnima_2026",
        date = CalDate(2026, 5, 1),
        titleBn = "বুদ্ধ পূর্ণিমা (বৈশাখী পূর্ণিমা)",
        titleEn = "Buddha Purnima",
        descriptionBn = "গৌতম বুদ্ধের জন্ম, বোধিলাভ ও মহাপরিনির্বাণ দিবস উপলক্ষে সরকারি ছুটি।",
        descriptionEn = "Major Buddhist festival celebrating the birth and enlightenment of Gautama Buddha.",
      ),
      islamicHoliday(
        id = "eid_ul_adha_2026",
        date = CalDate(2026, 5, 28),
        titleBn = "পবিত্র ঈদুল আযহা",
        titleEn = "Eid-ul-Adha",
        descriptionBn = "পবিত্র ঈদুল আযহা ও কোরবানির ঈদের ছুটি (চাঁদ দেখার উপর নির্ভরশীল আনুমানিক তারিখ)।",
        descriptionEn = "Festival of Sacrifice. Exact dates are subject to Dhul Hijjah moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
        durationDays = 3,
      ),
      islamicHoliday(
        id = "ashura_2026",
        date = CalDate(2026, 6, 26),
        titleBn = "পবিত্র আশুরা",
        titleEn = "Ashura (10th Muharram)",
        descriptionBn = "১০ই মহররম পবিত্র আশুরা (চাঁদ দেখার উপর নির্ভরশীল আনুমানিক তারিখ)।",
        descriptionEn = "10th of Muharram observance (estimated date, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "eid_miladunnabi_2026",
        date = CalDate(2026, 8, 26),
        titleBn = "পবিত্র ঈদে মিলাদুন্নবী (সা.)",
        titleEn = "Eid-e-Miladunnabi (SM)",
        descriptionBn = "মহানবী হযরত মুহাম্মদ (সা.)-এর জন্ম ও ওফাত দিবস (চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Prophet Muhammad's (SM) birth observance (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      religiousConfirmed(
        id = "janmashtami_2026",
        date = CalDate(2026, 9, 4),
        titleBn = "জন্মাষ্টমী",
        titleEn = "Shubho Janmashtami",
        descriptionBn = "ভগবান শ্রীকৃষ্ণের শুভ জন্মাষ্টমী উপলক্ষে বাংলাদেশের সাধারণ সরকারি ছুটি।",
        descriptionEn = "Celebration of the birth of Lord Krishna. Official public holiday.",
      ),
      religiousConfirmed(
        id = "durga_puja_2026",
        date = CalDate(2026, 10, 19),
        titleBn = "শারদীয় দুর্গাপূজা (নবমী ও বিজয়া দশমী)",
        titleEn = "Durga Puja (Maha Nabami & Bijoya Dashami)",
        descriptionBn = "হিন্দু ধর্মাবলম্বীদের প্রধান ধর্মীয় উৎসব শারদীয় দুর্গাপূজা উপলক্ষে সরকারি ছুটি।",
        descriptionEn = "Major Bengali Hindu festival culminating on Bijoya Dashami (Oct 20).",
        durationDays = 2,
      ),
    ),
    2027 to listOf(
      islamicHoliday(
        id = "shab_e_barat_2027",
        date = CalDate(2027, 1, 24),
        titleBn = "শবে বরাত",
        titleEn = "Shab-e-Barat",
        descriptionBn = "পবিত্র শবে বরাত (আনুমানিক তারিখ — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Night of Forgiveness (estimated date, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "ramadan_start_2027",
        date = CalDate(2027, 2, 8),
        titleBn = "পবিত্র মাহে রমজান শুরু",
        titleEn = "Start of Ramadan",
        descriptionBn = "রমজান মাসের প্রথম দিন (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Estimated start of Ramadan fasting, subject to moon sighting.",
        isPublic = false,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "shab_e_qadr_2027",
        date = CalDate(2027, 3, 6),
        titleBn = "পবিত্র শবে কদর",
        titleEn = "Shab-e-Qadr",
        descriptionBn = "লাইলাতুল কদর (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Night of Decree (estimated, subject to moon sighting).",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "eid_ul_fitr_2027",
        date = CalDate(2027, 3, 10),
        titleBn = "পবিত্র ঈদুল ফিতর",
        titleEn = "Eid-ul-Fitr",
        descriptionBn = "ঈদুল ফিতর ও তৎসংলগ্ন ছুটি (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Estimated Eid-ul-Fitr holiday period, subject to moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
        durationDays = 3,
      ),
      islamicHoliday(
        id = "eid_ul_adha_2027",
        date = CalDate(2027, 5, 17),
        titleBn = "পবিত্র ঈদুল আযহা",
        titleEn = "Eid-ul-Adha",
        descriptionBn = "ঈদুল আযহা (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Estimated Eid-ul-Adha holiday period, subject to moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
        durationDays = 3,
      ),
      religiousConfirmed(
        id = "buddha_purnima_2027",
        date = CalDate(2027, 5, 20),
        titleBn = "বুদ্ধ পূর্ণিমা",
        titleEn = "Buddha Purnima",
        descriptionBn = "বৈশাখী পূর্ণিমা বা বুদ্ধ পূর্ণিমা উপলক্ষে সরকারি ছুটি।",
        descriptionEn = "Official public holiday celebrating Buddha Purnima.",
      ),
      islamicHoliday(
        id = "ashura_2027",
        date = CalDate(2027, 6, 15),
        titleBn = "পবিত্র আশুরা",
        titleEn = "Ashura",
        descriptionBn = "১০ই মহররম পবিত্র আশুরা (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Estimated Ashura date, subject to moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      islamicHoliday(
        id = "eid_miladunnabi_2027",
        date = CalDate(2027, 8, 15),
        titleBn = "পবিত্র ঈদে মিলাদুন্নবী (সা.)",
        titleEn = "Eid-e-Miladunnabi (SM)",
        descriptionBn = "১২ই রবিউল আউয়াল (আনুমানিক — চাঁদ দেখার উপর নির্ভরশীল)।",
        descriptionEn = "Estimated Eid-e-Miladunnabi date, subject to moon sighting.",
        isPublic = true,
        status = HolidayDateStatus.ESTIMATED_MOON_SIGHTING,
      ),
      religiousConfirmed(
        id = "janmashtami_2027",
        date = CalDate(2027, 8, 25),
        titleBn = "জন্মাষ্টমী",
        titleEn = "Shubho Janmashtami",
        descriptionBn = "শ্রীকৃষ্ণের জন্মাষ্টমী উপলক্ষে সরকারি ছুটি।",
        descriptionEn = "Official public holiday celebrating Janmashtami.",
      ),
      religiousConfirmed(
        id = "durga_puja_2027",
        date = CalDate(2027, 10, 9),
        titleBn = "শারদীয় দুর্গাপূজা (নবমী ও বিজয়া দশমী)",
        titleEn = "Durga Puja (Nabami & Bijoya Dashami)",
        descriptionBn = "শারদীয় দুর্গাপূজার মহা নবমী ও বিজয়া দশমী।",
        descriptionEn = "Major Hindu festival culminating on Bijoya Dashami.",
        durationDays = 2,
      ),
    ),
  )
}
