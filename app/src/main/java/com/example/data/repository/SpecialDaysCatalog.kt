package com.example.data.repository

import java.util.Calendar

data class SpecialDayEvent(
    val id: String,
    val titleUrdu: String,
    val subtitleUrdu: String,
    val badgeUrdu: String,
    val calendarBasisUrdu: String,
    val poemId: String,
    val month1Based: Int? = null,
    val dayOfMonth: Int? = null,
    val isFridayCurated: Boolean = false,
    val titleEnglish: String = titleUrdu,
    val subtitleEnglish: String = subtitleUrdu,
    val badgeEnglish: String = badgeUrdu,
    val calendarBasisEnglish: String = calendarBasisUrdu
)

/**
 * 100% offline curated special dates & weekly Friday spiritual reflection.
 * Only states verified solar dates (9 Nov, 21 Apr, 30 Dec) without fabricating Hijri lunar conversions.
 */
object SpecialDaysCatalog {

    val specialDays: List<SpecialDayEvent> = listOf(
        SpecialDayEvent(
            id = "yaum_e_iqbal",
            titleUrdu = "یومِ ولادتِ حضرت اقبالؒ (۹ نومبر)",
            subtitleUrdu = "۹ نومبر ۱۸۷۷ء کو سیالکوٹ میں شاعرِ مشرق علامہ محمد اقبالؒ کی ولادت ہوئی۔",
            badgeUrdu = "یومِ اقبالؒ",
            calendarBasisUrdu = "شمسی تاریخ: ۹ نومبر",
            poemId = "urdu_001_001",
            month1Based = 11,
            dayOfMonth = 9,
            titleEnglish = "Iqbal Day — Birth Anniversary (9 November)",
            subtitleEnglish = "Allama Muhammad Iqbal was born in Sialkot on 9 November 1877.",
            badgeEnglish = "Iqbal Day",
            calendarBasisEnglish = "Solar Date: 9 November"
        ),
        SpecialDayEvent(
            id = "yaum_e_wisaal",
            titleUrdu = "یومِ وصالِ حضرت اقبالؒ (۲۱ اپریل)",
            subtitleUrdu = "۲۱ اپریل ۱۹۳۸ء کو لاہور میں مفکرِ اسلام نے وفات پائی اور بادشاہی مسجد کے پہلو میں آسودۂ خاک ہوئے۔",
            badgeUrdu = "یومِ وصال",
            calendarBasisUrdu = "شمسی تاریخ: ۲۱ اپریل",
            poemId = "urdu_002_009",
            month1Based = 4,
            dayOfMonth = 21,
            titleEnglish = "Allama Iqbal Remembrance Day (21 April)",
            subtitleEnglish = "On 21 April 1938, Allama Iqbal passed away in Lahore and was laid to rest beside Badshahi Mosque.",
            badgeEnglish = "Remembrance",
            calendarBasisEnglish = "Solar Date: 21 April"
        ),
        SpecialDayEvent(
            id = "allahabad_address_day",
            titleUrdu = "یادگارِ خطبۂ الٰہ آباد (۳۰ دسمبر)",
            subtitleUrdu = "۳۰ دسمبر ۱۹۳۰ء کو علامہ اقبالؒ نے الٰہ آباد میں تاریخی صدارتی خطبہ ارشاد فرمایا۔",
            badgeUrdu = "تاریخی دن",
            calendarBasisUrdu = "شمسی تاریخ: ۳۰ دسمبر",
            poemId = "urdu_003_001",
            month1Based = 12,
            dayOfMonth = 30,
            titleEnglish = "Allahabad Address Anniversary (30 December)",
            subtitleEnglish = "On 30 December 1930, Allama Iqbal delivered his historic Presidential Address at Allahabad.",
            badgeEnglish = "Historic Day",
            calendarBasisEnglish = "Solar Date: 30 December"
        ),
        SpecialDayEvent(
            id = "friday_dua",
            titleUrdu = "جمعۃ المبارک — دعا و مناجاتِ اقبالؒ",
            subtitleUrdu = "آج کے بابرکت دن اقبالؒ کی معروف مناجات اور دعا کا مطالعہ کیجیے۔",
            badgeUrdu = "جمعہ انتخاب",
            calendarBasisUrdu = "ہفتہ وار انتخاب (جمعہ)",
            poemId = "urdu_002_001",
            isFridayCurated = true,
            titleEnglish = "Friday Reflection — Iqbal's Supplication",
            subtitleEnglish = "Read a renowned prayer and spiritual reflection from Allama Iqbal on this blessed Friday.",
            badgeEnglish = "Friday Selection",
            calendarBasisEnglish = "Weekly Selection (Friday)"
        )
    )

    fun resolveActiveSpecialDay(calendar: Calendar = Calendar.getInstance()): SpecialDayEvent? {
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val exactSolar = specialDays.firstOrNull {
            !it.isFridayCurated && it.month1Based == month && it.dayOfMonth == day
        }
        if (exactSolar != null) return exactSolar
        if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
            return specialDays.firstOrNull { it.isFridayCurated }
        }
        return null
    }
}
