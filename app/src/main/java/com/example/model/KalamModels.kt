package com.example.model

import androidx.annotation.FontRes
import com.example.R

enum class AppLanguage(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String
) {
    URDU("ur", "اردو", "Urdu"),
    ENGLISH("en", "انگریزی", "English");

    companion object {
        fun fromId(id: String?): AppLanguage =
            entries.firstOrNull { it.id == id } ?: URDU
    }
}

enum class KalamLanguage(
    val titleUrdu: String,
    val titleEnglish: String
) {
    URDU("اردو کلام", "Urdu Kalam"),
    PERSIAN("فارسی کلام", "Persian Kalam")
}

enum class KalamCategory(
    val titleUrdu: String,
    val titleEnglish: String
) {
    KHUDI("خودی و عمل", "Khudi & Action"),
    ISHQ("عشق و مستی", "Love & Ecstasy"),
    UMMAH("ملتِ اسلامیہ", "Islamic Heritage"),
    YOUTH("نوجوانانِ ملت", "Youth & Shaheen"),
    PHILOSOPHY("فلسفہ و حکمت", "Philosophy & Wisdom"),
    DUA("دعا و مناجات", "Prayer & Devotion")
}

enum class MoodCuration(
    val id: String,
    val titleUrdu: String,
    val subtitleUrdu: String,
    val categories: Set<KalamCategory>,
    val titleEnglish: String = "",
    val subtitleEnglish: String = ""
) {
    ALL(
        "all",
        "سب اشعار",
        "کلیاتِ اقبالؒ کا منتخب خزانہ",
        KalamCategory.entries.toSet(),
        "All Couplets",
        "Selected treasury from Kulliyat-e-Iqbal"
    ),
    KHUDI_POWER(
        "khudi",
        "خودی و عزم",
        "عمل، شاہین اور تعمیرِ ذات",
        setOf(KalamCategory.KHUDI, KalamCategory.YOUTH),
        "Khudi & Resolve",
        "Action, Shaheen, and self-awakening"
    ),
    ISHQ_ECSTASY(
        "ishq",
        "عشق و مستی",
        "دل، سوزِ دروں اور وجد",
        setOf(KalamCategory.ISHQ),
        "Love & Ecstasy",
        "Heart, inner fire, and spiritual devotion"
    ),
    AWAKENING(
        "awakening",
        "بیداری و پیام",
        "فلسفہ، حکمت اور ملتِ اسلامیہ",
        setOf(KalamCategory.PHILOSOPHY, KalamCategory.UMMAH),
        "Awakening & Wisdom",
        "Philosophy, reflection, and heritage"
    ),
    PEACE_DUA(
        "dua",
        "سکون و دعا",
        "مناجات، التجا اور باطنی سکون",
        setOf(KalamCategory.DUA),
        "Peace & Prayer",
        "Supplication, devotion, and inner calm"
    )
}

enum class ReadingSurfaceMode(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String = titleUrdu
) {
    SYSTEM("system", "نظام کے مطابق", "System"),
    LIGHT("light", "کاغذی سفید", "Paper Light"),
    SEPIA("sepia", "کلاسیکی سیپیا", "Classic Sepia"),
    DARK("dark", "شبِ تاریک", "Night Dark");

    companion object {
        fun fromId(id: String?): ReadingSurfaceMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class NavDockPosition(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String = titleUrdu
) {
    TOP("top", "اوپر", "Top"),
    BOTTOM("bottom", "نیچے", "Bottom");

    companion object {
        fun fromId(id: String?): NavDockPosition =
            entries.firstOrNull { it.id == id } ?: TOP
    }
}

/**
 * 10 verified, zero-Naskh calligraphic Urdu & Persian fonts (Nastaliq variations, Thuluth, Urdu Pencil, and Noto Nastaliq Urdu).
 */
enum class UrduFontOption(
    val id: String,
    val displayNameUrdu: String,
    val displayNameEnglish: String,
    val styleNoteUrdu: String,
    @FontRes val fontResId: Int,
    val lineHeightMultiplier: Float
) {
    JAMEEL_NOORI_NASTALEEQ(
        id = "jameel_noori_nastaleeq",
        displayNameUrdu = "جمیل نوری نستعلیق",
        displayNameEnglish = "Jameel Noori Nastaleeq",
        styleNoteUrdu = "مستند لاہوری نستعلیق اور کلاسیکی شعری خط",
        fontResId = R.font.jameel_noori_nastaleeq,
        lineHeightMultiplier = 2.05f
    ),
    NOTO_NASTALEEQ(
        id = "noto_nastaliq_urdu",
        displayNameUrdu = "نوٹو نستعلیق اردو",
        displayNameEnglish = "Noto Nastaliq Urdu",
        styleNoteUrdu = "گوگل کا جدید، واضح اور عالمی خطِ نستعلیق",
        fontResId = R.font.noto_nastaliq_urdu,
        lineHeightMultiplier = 2.12f
    ),
    JAMEEL_KASHEEDA(
        id = "jameel_kasheeda",
        displayNameUrdu = "جمیل کشیدہ نستعلیق",
        displayNameEnglish = "Jameel Noori Kasheeda",
        styleNoteUrdu = "دراز کشیدہ اور شاہانہ مطبوعہ نستعلیق",
        fontResId = R.font.jameel_kasheeda,
        lineHeightMultiplier = 2.08f
    ),
    IRAN_NASTALIQ(
        id = "iran_nastaliq",
        displayNameUrdu = "ایران نستعلیق",
        displayNameEnglish = "Iran Nastaliq",
        styleNoteUrdu = "صفوی و فارسی روایت کا نفیس خطِ نستعلیق",
        fontResId = R.font.iran_nastaliq,
        lineHeightMultiplier = 2.12f
    ),
    GULZAR(
        id = "gulzar",
        displayNameUrdu = "گلزارِ نستعلیق",
        displayNameEnglish = "Gulzar Nastaliq",
        styleNoteUrdu = "جدید و دلکش لاہوری نستعلیق خط",
        fontResId = R.font.gulzar,
        lineHeightMultiplier = 2.02f
    ),
    NAFEES_NASTALEEQ(
        id = "nafees_nastaleeq",
        displayNameUrdu = "نفیس نستعلیق",
        displayNameEnglish = "Nafees Nastaliq",
        styleNoteUrdu = "قدیم مطبعی اور نازک نستعلیقی آہنگ",
        fontResId = R.font.nafees_nastaleeq,
        lineHeightMultiplier = 2.06f
    ),
    FAJER_NOORI_NASTALEEQ(
        id = "fajer_noori_nastaleeq",
        displayNameUrdu = "فجر نوری نستعلیق",
        displayNameEnglish = "Fajer Noori Nastaleeq",
        styleNoteUrdu = "روشن، متوازن اور کشادہ نستعلیق خط",
        fontResId = R.font.fajer_noori_nastaleeq,
        lineHeightMultiplier = 2.08f
    ),
    QANDHARI_THULUTH(
        id = "gandhara_suls",
        displayNameUrdu = "قندھاری و گندھارا ثلث",
        displayNameEnglish = "Qandhari / Gandhara Thuluth",
        styleNoteUrdu = "قندھاری و جنوبی ایشیائی شاہانہ خطِ ثلث",
        fontResId = R.font.gandhara_suls,
        lineHeightMultiplier = 1.92f
    ),
    CLASSICAL_THULUTH(
        id = "thuluth_classical",
        displayNameUrdu = "کلاسیکی خطِ ثلث",
        displayNameEnglish = "Classical Thuluth",
        styleNoteUrdu = "محرابی و روایتی طرز کا بارعب خطِ ثلث",
        fontResId = R.font.thuluth_classical,
        lineHeightMultiplier = 1.90f
    ),
    URDU_PENCIL(
        id = "urdu_pencil_nafees",
        displayNameUrdu = "اردو پنسل خط",
        displayNameEnglish = "Urdu Pencil Script",
        styleNoteUrdu = "دستی قلم و پنسل کی قدرتی تحریر کا انداز",
        fontResId = R.font.urdu_pencil_nafees,
        lineHeightMultiplier = 1.96f
    );

    companion object {
        fun fromId(id: String?): UrduFontOption =
            entries.firstOrNull { it.id == id } ?: NOTO_NASTALEEQ
    }
}

data class Verse(
    val id: String,
    val poemId: String,
    val index: Int,
    val originalLines: List<String>,
    val urduTranslation: List<String>? = null,
    val englishTranslation: List<String>
)

data class Poem(
    val id: String,
    val language: KalamLanguage,
    val category: KalamCategory,
    val titleUrdu: String,
    val titleEnglish: String,
    val bookUrdu: String,
    val bookEnglish: String,
    val year: String,
    val meterOrForm: String,
    val aboutUrdu: String,
    val aboutEnglish: String,
    val verses: List<Verse>
)

data class KalamBook(
    val id: String,
    val language: KalamLanguage,
    val titleUrdu: String,
    val titleEnglish: String,
    val spineTitleUrdu: String,
    val year: String,
    val poemCount: Int,
    val verseCount: Int
)

enum class DatePrecision(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    EXACT("exact", "قطعی تاریخ", "Exact Date"),
    MONTH("month", "ماہ و سال", "Month & Year"),
    YEAR("year", "سال", "Year"),
    APPROXIMATE("approximate", "تقریباً", "Approximate")
}

enum class BioConfidence(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    HIGH("high", "مستند", "Established"),
    MEDIUM("medium", "زیرِ تصدیق", "Needs Cross-Check"),
    DISPUTED("disputed", "اختلافی روایات", "Variant Dates")
}

enum class BioTheme(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    EDUCATION("education", "تعلیم", "Education"),
    POETRY("poetry", "شاعری", "Poetry"),
    PHILOSOPHY("philosophy", "فلسفہ", "Philosophy"),
    POLITICS("politics", "سیاست", "Politics"),
    FAMILY("family", "خاندان", "Family"),
    TRAVEL("travel", "اسفار", "Travel")
}

data class BioSourceRef(
    val manifestSourceId: String,
    val bookTitleUrdu: String,
    val bookTitleEnglish: String,
    val sectionNoteUrdu: String
)

data class BiographyHighlight(
    val labelUrdu: String,
    val valueUrdu: String,
    val detailEnglish: String
)

data class BiographyEvent(
    val id: String,
    val sectionId: String,
    val monthDay: Pair<Int, Int>? = null, // Pair(Calendar.MONTH 1..12, dayOfMonth 1..31)
    val dateLabelUrdu: String,
    val dateLabelEnglish: String,
    val yearStart: Int,
    val datePrecision: DatePrecision,
    val placeUrdu: String,
    val placeEnglish: String,
    val summaryUrdu: String,
    val summaryEnglish: String,
    val peopleIds: List<String> = emptyList(),
    val theme: BioTheme,
    val sources: List<BioSourceRef>,
    val confidence: BioConfidence,
    val needsReview: Boolean = false,
    val disputedNoteUrdu: String? = null,
    val disputedNoteEnglish: String? = null,
    val linkedPoemIds: List<String> = emptyList()
)

data class BiographyPerson(
    val id: String,
    val nameUrdu: String,
    val nameEnglish: String,
    val relationUrdu: String,
    val yearsLabelUrdu: String,
    val roleSummaryUrdu: String,
    val roleSummaryEnglish: String,
    val relatedSectionIds: List<String>,
    val relatedEventIds: List<String>,
    val sources: List<BioSourceRef>,
    val needsReview: Boolean = false
)

data class BioPlacePin(
    val id: String,
    val cityUrdu: String,
    val cityEnglish: String,
    val countryUrdu: String,
    val xFraction: Float, // 0f..1f west-to-east stylized map position
    val yFraction: Float, // 0f..1f north-to-south stylized map position
    val yearsLabelUrdu: String,
    val descriptionUrdu: String,
    val descriptionEnglish: String,
    val sectionIds: List<String>,
    val eventIds: List<String>,
    val needsReview: Boolean = false
)

data class BibliographyWork(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String,
    val yearLabelUrdu: String,
    val yearInt: Int,
    val languageLabelUrdu: String,
    val summaryUrdu: String,
    val summaryEnglish: String,
    val inAppBookTitleUrdu: String? = null,
    val samplePoemIds: List<String> = emptyList()
)

data class BiographySection(
    val id: String,
    val order: Int,
    val period: String,
    val yearStart: Int = 1877,
    val titleUrdu: String,
    val titleEnglish: String,
    val bodyUrdu: String,
    val bodyEnglish: String,
    val highlights: List<BiographyHighlight>,
    val linkedBookUrdu: String? = null,
    val themes: Set<BioTheme> = emptySet(),
    val sources: List<BioSourceRef> = emptyList(),
    val needsReview: Boolean = false,
    val linkedPoemIds: List<String> = emptyList()
)

/**
 * Historical story card shown ONLY for poems with a documented, famous background event.
 */
data class HistoricalPoemStory(
    val poemId: String,
    val headlineUrdu: String,
    val yearAndPlaceUrdu: String,
    val storyUrdu: String,
    val storyEnglish: String
)

/**
 * Represents a single lexicon record from a named & credited dictionary dataset.
 */
data class LughatDictionaryRecord(
    val headword: String,
    val sourceId: String,
    val dictLabel: String,
    val origin: String,
    val language: KalamLanguage,
    val meaningsUrdu: List<String>,
    val exampleUsage: String = "",
    val nuanceNote: String = ""
)

/**
 * Multi-dictionary Urdu & Persian lexicon lookup result.
 * When isFound == false, callers MUST display the missing-word prompt with a correction report button
 * rather than fabricated filler definitions.
 */
data class LughatEntry(
    val word: String,
    val normalizedKey: String,
    val origin: String,
    val meaningsUrdu: List<String>,
    val nuanceNote: String = "",
    val matchedFromForm: String? = null,
    val isExactLexiconMatch: Boolean = true,
    val relatedWordsInVerse: List<String> = emptyList(),
    val dictionaryRecords: List<LughatDictionaryRecord> = emptyList(),
    val isFound: Boolean = meaningsUrdu.isNotEmpty() || dictionaryRecords.isNotEmpty()
)

data class SourceDataset(
    val id: String,
    val title: String,
    val titleUrdu: String,
    val author: String,
    val edition: String,
    val year: String,
    val licence: String,
    val proofRef: String,
    val url: String,
    val bundledInApp: Boolean,
    val datasetNoteUrdu: String
)

data class SourcesManifest(
    val manifestVersion: Int,
    val appUrduName: String,
    val appEnglishName: String,
    val kulliyatSourceEditionNote: String,
    val datasets: List<SourceDataset>
) {
    fun findById(sourceId: String): SourceDataset? = datasets.firstOrNull { it.id == sourceId }
}

enum class SharhReviewStatus(
    val raw: String,
    val badgeUrdu: String,
    val isAuthoritative: Boolean,
    val badgeEnglish: String = badgeUrdu
) {
    DRAFT("draft", "مسودہ — زیرِ تکمیل", false, "Draft — In Progress"),
    NEEDS_REVIEW("needs_review", "زیرِ نظرِ محقّق — مستند ماخذ درکار", false, "Under Scholar Review"),
    REVIEWED("reviewed", "مراجعہ شدہ", true, "Reviewed"),
    SCHOLAR_APPROVED("scholar_approved", "✓ مستند", true, "Verified");

    companion object {
        fun fromRaw(raw: String?): SharhReviewStatus =
            entries.firstOrNull { it.raw.equals(raw?.trim(), ignoreCase = true) } ?: NEEDS_REVIEW
    }
}

data class SharhWord(
    val word: String,
    val meaning: String,
    val origin: String = ""
)

data class QuranRef(
    val id: String,
    val surah: String,
    val ayah: String,
    val arabicText: String,
    val urduMeaning: String,
    val sourceId: String
)

data class HistoricalRefLink(
    val sectionId: String,
    val label: String
)

data class SharhEntry(
    val id: String,
    val poemId: String,
    val coupletIndex: Int, // -1 = whole poem overview
    val language: String,
    val mafhoom: String,
    val tashreeh: String,
    val background: String,
    val words: List<SharhWord>,
    val quranicRefs: List<QuranRef>,
    val historicalRefs: List<HistoricalRefLink>,
    val conceptIds: List<String>,
    val sourceId: String,
    val authorLabel: String,
    val reviewStatus: SharhReviewStatus,
    val sourceTitleUrdu: String = "",
    val sourceUrl: String = "",
    val mafhoomEnglish: String = ""
)

data class PoemSearchResult(
    val poem: Poem,
    val snippetUrdu: String = "",
    val matchedFieldUrdu: String = ""
)

data class BookSharhCoverage(
    val bookUrdu: String,
    val totalPoems: Int,
    val poemsWithSharh: Int,
    val authoritativeCount: Int,
    val draftOrReviewCount: Int
) {
    val coveragePercent: Float
        get() = if (totalPoems <= 0) 0f else (poemsWithSharh * 100f / totalPoems.toFloat())
}

/**
 * Verified YouTube link for a poem (AadhiBaat priority 1, MukammalBaat priority 2).
 */
data class VerifiedYoutubeLink(
    val poemId: String,
    val videoId: String,
    val channelLabel: String,
    val priority: Int
) {
    val youtubeAppUrl: String get() = "vnd.youtube:$videoId"
    val youtubeWebUrl: String get() = "https://www.youtube.com/watch?v=$videoId"
}

data class IqbalConceptEntry(
    val id: String,
    val termUrdu: String,
    val termEnglish: String,
    val subtitleUrdu: String,
    val overviewUrdu: String,
    val overviewEnglish: String,
    val khurramEllahiPerspectiveUrdu: String,
    val uniqueCoupletIds: List<String>
)

data class StreakStatus(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val readToday: Boolean,
    val totalPoemsRead: Int,
    val rankTitleUrdu: String,
    val nextRankTitleUrdu: String?,
    val poemsNeededForNextRank: Int
)

data class BookProgress(
    val book: KalamBook,
    val readPoemCount: Int
) {
    val progressFraction: Float
        get() = if (book.poemCount <= 0) 0f else (readPoemCount.toFloat() / book.poemCount.toFloat()).coerceIn(0f, 1f)
}

data class BaitBaziQuestion(
    val poemId: String,
    val poemTitleUrdu: String,
    val bookUrdu: String,
    val verseId: String,
    val firstHemistich: String,
    val options: List<String>,
    val correctIndex: Int
)

/**
 * Formats a formal copy string containing ONLY the couplet, poem title, book name, and Iqbal's name.
 */
fun formatFormalCoupletReference(verse: Verse, poem: Poem): String = buildString {
    append(verse.originalLines.joinToString("\n"))
    append("\n\n")
    append(poem.titleUrdu)
    append(" — ")
    append(poem.bookUrdu)
    append("\n")
    append("علامہ محمد اقبال")
}

fun bookTitleEnglishFor(bookUrdu: String): String = when (bookUrdu.trim()) {
    "بانگِ درا" -> "Bang-e-Dra"
    "بالِ جبریل" -> "Bal-e-Jibril"
    "ضربِ کلیم" -> "Zarb-e-Kalim"
    "ارمغانِ حجاز (اردو)" -> "Armaghan-e-Hijaz (Urdu)"
    "ارمغانِ حجاز (فارسی)" -> "Armaghan-e-Hijaz (Persian)"
    "اسرارِ خودی" -> "Asrar-e-Khudi"
    "رموزِ بے خودی" -> "Rumuz-e-Bekhudi"
    "پیامِ مشرق" -> "Payam-e-Mashriq"
    "زبورِ عجم" -> "Zabur-e-Ajam"
    "جاوید نامہ" -> "Javid Nama"
    "پس چہ باید کرد" -> "Pas Cheh Bayad Kard"
    "مثنوی مسافر" -> "Masnavi Musafir"
    else -> bookUrdu
}
