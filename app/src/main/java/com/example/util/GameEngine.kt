package com.example.util

import android.content.Context
import com.example.data.local.BadgeEntity
import com.example.data.repository.BiographyCatalog
import com.example.model.IqbalConceptEntry
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.model.Verse
import com.example.model.bookTitleEnglishFor
import org.json.JSONObject
import java.io.File
import kotlin.random.Random

enum class GameModeId(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String,
    val subtitleUrdu: String,
    val subtitleEnglish: String,
    val tutorialUrdu: String,
    val tutorialEnglish: String,
    val xpPerCorrect: Int,
    val timeLimitSeconds: Int = 0
) {
    MISRA_COMPLETION(
        id = "misra_completion",
        titleUrdu = "تکمیلِ مصرع",
        titleEnglish = "Misra Completion",
        subtitleUrdu = "پہلے مصرعے کا درست دوسرا مصرع تلاش کریں",
        subtitleEnglish = "Match the opening hemistich with its true second line",
        tutorialUrdu = "اقبالؒ کا پہلا مصرع پڑھیں اور دیے گئے چار متبادلات میں سے مستند دوسرا مصرع منتخب کریں۔",
        tutorialEnglish = "Read the first hemistich from Iqbal and choose the authentic matching second line from four options.",
        xpPerCorrect = 15
    ),
    MISSING_WORD(
        id = "missing_word",
        titleUrdu = "گمشدہ لفظ",
        titleEnglish = "Missing Word",
        subtitleUrdu = "شعر کی خالی جگہ میں درست لفظ بھریں",
        subtitleEnglish = "Fill in the missing word from the original couplet",
        tutorialUrdu = "شعر میں سے ایک مرکزی لفظ پوشیدہ ہے؛ سیاق و سباق اور وزنِ شعر دیکھ کر درست لفظ چنیں۔",
        tutorialEnglish = "A key word is hidden in the couplet. Use context and poetic meter to select the missing word.",
        xpPerCorrect = 15
    ),
    GUESS_BOOK(
        id = "guess_book",
        titleUrdu = "کتاب کی پہچان",
        titleEnglish = "Guess the Book",
        subtitleUrdu = "شعر پڑھ کر کلیات کی درست کتاب پہچانیں",
        subtitleEnglish = "Identify which collection of Kulliyat contains the couplet",
        tutorialUrdu = "دیے گئے شعر کے مزاج اور زبان (اردو یا فارسی) سے پہچانیں کہ یہ اقبالؒ کے کس مجموعے سے ہے۔",
        tutorialEnglish = "Read the couplet and identify whether it belongs to Bang-e-Dra, Bal-e-Jibril, Asrar-e-Khudi, or another collection.",
        xpPerCorrect = 15
    ),
    GUESS_CONCEPT(
        id = "guess_concept",
        titleUrdu = "اصطلاح کی شناخت",
        titleEnglish = "Guess Concept",
        subtitleUrdu = "شعر یا تعریف سے اقبالیاتی اصطلاح چنیں",
        subtitleEnglish = "Identify Iqbal's philosophical term from its definition",
        tutorialUrdu = "اقبالؒ کی فکری اصطلاحات (خودی، شاہین، عشق، فقر وغیرہ) کو ان کے مستند اشعار و مفاہیم سے ملائیں۔",
        tutorialEnglish = "Match Iqbal's core concepts such as Khudi, Shaheen, Ishq, and Faqr with their explanations.",
        xpPerCorrect = 20
    ),
    POET_ERA_MATCH(
        id = "poet_era_match",
        titleUrdu = "عہد و دور کی پہچان",
        titleEnglish = "Poet & Era Match",
        subtitleUrdu = "تصنیف یا واقعے کو درست دور اور شہر سے ملائیں",
        subtitleEnglish = "Link works and milestones to the right city and period",
        tutorialUrdu = "اقبالؒ کی حیات اور تصانیف کے مستند تاریخی ادوار (سیالکوٹ، لاہور، یورپ، آخری دور) کی شناخت کریں۔",
        tutorialEnglish = "Identify the historical period and city associated with Iqbal's major works and life events.",
        xpPerCorrect = 20
    ),
    QAFIA_RADIF_HUNTER(
        id = "qafia_radif_hunter",
        titleUrdu = "قافیہ و ردیف کی پہچان",
        titleEnglish = "Qafia & Radif Hunter",
        subtitleUrdu = "صرف مصدقہ غزلیات سے ردیف یا قافیہ چنیں",
        subtitleEnglish = "Spot the verified rhyme (Qafia) or refrain (Radif) in ghazals",
        tutorialUrdu = "اس کھیل میں صرف مصدقہ (reviewed) غزلیات شامل ہیں؛ درست قافیہ یا ردیف کی نشاندہی کریں۔",
        tutorialEnglish = "Only reviewed ghazals are included here. Identify the exact Qafia or Radif used in the couplet.",
        xpPerCorrect = 25
    ),
    TIMELINE_SORTER(
        id = "timeline_sorter",
        titleUrdu = "ترتیبِ حیات و تصانیف",
        titleEnglish = "Chronology Sorter",
        subtitleUrdu = "تاریخی واقعات اور کتب میں اولین یا متاخر چنیں",
        subtitleEnglish = "Select the earliest or latest published work among four books",
        tutorialUrdu = "اقبالؒ کی مصدقہ کتب اور سوانحی واقعات کے سنینِ اشاعت کا موازنہ کر کے درست واقعہ منتخب کریں۔",
        tutorialEnglish = "Compare publication years of Iqbal's works and choose the earliest or most recent book.",
        xpPerCorrect = 20
    ),
    LUGHAT_SPRINT(
        id = "lughat_sprint",
        titleUrdu = "فرہنگِ تیز رفتار",
        titleEnglish = "Lughat Sprint (60s)",
        subtitleUrdu = "۶۰ سیکنڈ میں زیادہ سے زیادہ الفاظ کے معانی چنیں",
        subtitleEnglish = "Match as many lexicon words to their meanings in 60 seconds",
        tutorialUrdu = "وقت شروع ہوتے ہی ۶۰ سیکنڈ میں لغتِ اقبالؒ کے الفاظ کے درست اردو معانی پر تیزی سے ٹیپ کریں۔",
        tutorialEnglish = "As soon as the timer starts, tap the accurate Urdu meanings for words from Iqbal's lexicon within 60 seconds.",
        xpPerCorrect = 15,
        timeLimitSeconds = 60
    ),
    PERSIAN_TO_URDU(
        id = "persian_to_urdu",
        titleUrdu = "فارسی و اردو ربط",
        titleEnglish = "Persian-to-Urdu Link",
        subtitleUrdu = "فارسی شعر کا درست اردو ترجمہ شناخت کریں",
        subtitleEnglish = "Match a Persian couplet with its accurate Urdu rendering",
        tutorialUrdu = "فارسی کلامِ اقبالؒ کے شعر کا مفہوم پڑھیں اور اس کا درست اردو ترجمہ منتخب کریں۔",
        tutorialEnglish = "Read the Persian couplet from Iqbal's Kulliyat and pick its authentic Urdu translation.",
        xpPerCorrect = 20
    ),
    CONCEPT_CONTRAST(
        id = "concept_contrast",
        titleUrdu = "تضادِ مفاہیم",
        titleEnglish = "Concept Contrast",
        subtitleUrdu = "فلسفۂ اقبالؒ کے متضاد فکری قطبین ملائیں",
        subtitleEnglish = "Pair opposing philosophical poles in Iqbal's thought",
        tutorialUrdu = "اقبالؒ کے ہاں عشق و عقل، شاہین و کرگس، اور فقر و ملوکیت جیسے متقابل تصورات کی درست جوڑی چنیں۔",
        tutorialEnglish = "Match contrasting concepts in Iqbal's philosophy such as Ishq vs. Cold Reason or Shaheen vs. Vulture.",
        xpPerCorrect = 20
    ),
    BAIT_BAZI_CHAIN(
        id = "bait_bazi_chain",
        titleUrdu = "بیت بازی سلسلہ",
        titleEnglish = "First-Letter Chain",
        subtitleUrdu = "پچھلے شعر کے آخری حرف سے نیا شعر جوڑیں",
        subtitleEnglish = "Continue the poetic chain using the ending Urdu letter",
        tutorialUrdu = "دیے گئے شعر کے آخری اردو حرفِ تہجی کو دیکھیں اور اسی حرف سے شروع ہونے والا شعر منتخب کریں۔",
        tutorialEnglish = "Observe the final Urdu letter of the given couplet and choose a line beginning with that same letter.",
        xpPerCorrect = 20
    ),
    DAILY_CHALLENGE(
        id = "daily_challenge",
        titleUrdu = "آج کا چیلنج",
        titleEnglish = "Daily Challenge",
        subtitleUrdu = "آج کی تاریخ کے مقررہ ۵ سوالات حل کریں",
        subtitleEnglish = "Complete today's curated 5-question mixed challenge",
        tutorialUrdu = "آج کے دن کے لیے مخصوص مخلوط سوالات؛ روزانہ مکمل کرنے پر اضافی خودی پوائنٹس ملتے ہیں۔",
        tutorialEnglish = "A daily mixed set of 5 questions keyed to today's date, awarding bonus Khudi XP upon completion.",
        xpPerCorrect = 30
    ),
    SUDDEN_DEATH(
        id = "sudden_death",
        titleUrdu = "تسلسلِ بقا (لاخطا)",
        titleEnglish = "Sudden-Death Survival",
        subtitleUrdu = "ایک غلطی پر کھیل ختم — طویل ترین ریکارڈ بنائیں",
        subtitleEnglish = "One mistake ends the round — build your longest streak",
        tutorialUrdu = "مسلسل درست جوابات دیتے جائیں؛ پہلی غلطی پر دور ختم ہو جائے گا اور بہترین تسلسل محفوظ ہوگا۔",
        tutorialEnglish = "Keep answering accurately without error; a single wrong answer ends the survival run.",
        xpPerCorrect = 25
    )
}

data class ProsodyCoupletSample(
    val coupletIndex: Int,
    val coupletText: String,
    val qafia: String,
    val radif: String
)

data class ProsodyEntry(
    val poemId: String,
    val titleUrdu: String,
    val bookUrdu: String,
    val radif: String,
    val qafias: List<String>,
    val samples: List<ProsodyCoupletSample>,
    val reviewStatus: String,
    val sourceId: String
)

data class GameQuestion(
    val id: String,
    val mode: GameModeId,
    val promptLabelUrdu: String,
    val mainTextUrdu: String,
    val subTextUrdu: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationUrdu: String,
    val sourcePoemId: String? = null,
    val sourceBookUrdu: String? = null,
    val promptLabelEnglish: String = promptLabelUrdu,
    val mainTextEnglish: String = mainTextUrdu,
    val subTextEnglish: String? = subTextUrdu,
    val optionsEnglish: List<String> = options,
    val explanationEnglish: String = explanationUrdu,
    val mainTextIsPoetryOrUrdu: Boolean = true,
    val optionsAreUrduPoetryOrWords: Boolean = true
)

data class KhudiLevelInfo(
    val level: Int,
    val titleUrdu: String,
    val titleEnglish: String = titleUrdu,
    val currentXp: Int,
    val nextLevelXp: Int,
    val progressFraction: Float
)

data class LughatQuizItem(
    val word: String,
    val meaning: String
)

object GameEngine {

    private data class ContrastPair(
        val leftUrdu: String,
        val leftEnglish: String,
        val rightUrdu: String,
        val rightEnglish: String,
        val noteUrdu: String,
        val noteEnglish: String,
        val poemId: String
    )

    private val contrastPairs = listOf(
        ContrastPair(
            leftUrdu = "عشق",
            leftEnglish = "Ishq (Spiritual Passion)",
            rightUrdu = "عقلِ بے نور",
            rightEnglish = "Unlit / Calculating Reason",
            noteUrdu = "اقبالؒ کے ہاں عشق یقین و حرکت کا سرچشمہ ہے جبکہ محض مادی عقل شک میں الجھاتی ہے۔",
            noteEnglish = "In Iqbal's thought, Ishq awakens conviction and action, whereas dry material reason lingers in doubt.",
            poemId = "urdu_002_015"
        ),
        ContrastPair(
            leftUrdu = "شاہین",
            leftEnglish = "Shaheen (Falcon)",
            rightUrdu = "کرگس",
            rightEnglish = "Kargas (Vulture)",
            noteUrdu = "شاہین بلند پروازی و خودداری کی علامت ہے جبکہ کرگس مردار خوری و پستی کی۔",
            noteEnglish = "The Shaheen symbolizes high aspiration and self-respect, whereas the vulture represents dependency and decay.",
            poemId = "urdu_002_013"
        ),
        ContrastPair(
            leftUrdu = "خودی",
            leftEnglish = "Khudi (Awakened Selfhood)",
            rightUrdu = "تقلیدِ بے روح",
            rightEnglish = "Blind Imitation (Taqlid)",
            noteUrdu = "خودی اپنی ذات و مقصد کی پہچان ہے جبکہ اندھی تقلید عمل کی صلاحیت مٹا دیتی ہے۔",
            noteEnglish = "Khudi realizes creative moral agency, whereas lifeless imitation erodes originality and will.",
            poemId = "persian_asrar_khodi_001"
        ),
        ContrastPair(
            leftUrdu = "درویشی و فقر",
            leftEnglish = "Faqr (Sovereign Detachment)",
            rightUrdu = "ملوکیت و استبداد",
            rightEnglish = "Mulukiyat (Imperial Despotism)",
            noteUrdu = "مومن کا فقر بادشاہی سے بلند ہے جبکہ ملوکیت انسانوں کی محکومی کا نظام ہے۔",
            noteEnglish = "A believer's Faqr stands above worldly thrones, while imperial despotism reduces human dignity to servitude.",
            poemId = "urdu_002_013"
        ),
        ContrastPair(
            leftUrdu = "مردِ مومن",
            leftEnglish = "Mard-e-Momin (Person of Faith)",
            rightUrdu = "غلامِ عصر",
            rightEnglish = "Captive of the Age",
            noteUrdu = "مردِ مومن تقدیرِ الٰہی کا امین اور صاحبِ نظر ہوتا ہے، حالات کا محکوم نہیں۔",
            noteEnglish = "Mard-e-Momin shapes history through moral insight rather than surrendering passively to circumstance.",
            poemId = "urdu_002_010"
        ),
        ContrastPair(
            leftUrdu = "لا الہ",
            leftEnglish = "La Ilaha (Negation of False Gods)",
            rightUrdu = "بتانِ وہم و گماں",
            rightEnglish = "Idols of Illusion & Fear",
            noteUrdu = "لا الہ تمام باطل معبودوں اور جھوٹے سہاروں کی نفی کا اعلان ہے۔",
            noteEnglish = "La Ilaha sweeps away every idol of fear, ego, and false authority.",
            poemId = "urdu_002_009"
        )
    )

    private data class EraItem(
        val itemUrdu: String,
        val itemEnglish: String,
        val eraLabelUrdu: String,
        val eraLabelEnglish: String,
        val noteUrdu: String,
        val noteEnglish: String,
        val poemId: String?
    )

    private val eraItems = listOf(
        EraItem(
            itemUrdu = "نظم ہمالہ اور ابتدائی نظمیں",
            itemEnglish = "Himala and Earliest Urdu Poems",
            eraLabelUrdu = "لاہور، قبل از ۱۹۰۵ء (بانگِ درا حصہ اوّل)",
            eraLabelEnglish = "Lahore, Pre-1905 (Bang-e-Dra Part I)",
            noteUrdu = "یہ نظمیں ۱۹۰۵ء میں اقبالؒ کے یورپ جانے سے پہلے لاہور کے ابتدائی دور کی ہیں۔",
            noteEnglish = "These poems belong to Iqbal's early Lahore period before his 1905 departure for Europe.",
            poemId = "urdu_001_001"
        ),
        EraItem(
            itemUrdu = "شکوہ اور جوابِ شکوہ",
            itemEnglish = "Shikwa & Jawab-e-Shikwa",
            eraLabelUrdu = "لاہور، ۱۹۰۹ء–۱۹۱۲ء (واپسی از یورپ)",
            eraLabelEnglish = "Lahore, 1909–1912 (Post-Europe Return)",
            noteUrdu = "یورپ سے واپسی کے بعد انجمن حمایتِ اسلام کے جلسوں میں پیش کی گئیں۔",
            noteEnglish = "Recited at Anjuman-e-Himayat-e-Islam annual sessions in Lahore after Iqbal's return from Europe.",
            poemId = "urdu_001_106"
        ),
        EraItem(
            itemUrdu = "اسرارِ خودی (۱۹۱۵ء) و رموزِ بے خودی (۱۹۱۸ء)",
            itemEnglish = "Asrar-e-Khudi (1915) & Rumuz-e-Bekhudi (1918)",
            eraLabelUrdu = "لاہور، ۱۹۱۵ء–۱۹۱۸ء (مثنوی فارسی)",
            eraLabelEnglish = "Lahore, 1915–1918 (Persian Mathnawis)",
            noteUrdu = "اقبالؒ کی اولین فارسی مثنویاں لاہور میں قیام و وکالت کے دور میں شائع ہوئیں۔",
            noteEnglish = "Iqbal's foundational Persian mathnawis were published during his legal career in Lahore.",
            poemId = "persian_asrar_khodi_001"
        ),
        EraItem(
            itemUrdu = "فلسفۂ عجم (مقالۂ پی ایچ ڈی)",
            itemEnglish = "The Development of Metaphysics in Persia (Ph.D.)",
            eraLabelUrdu = "میونخ و کیمبرج، ۱۹۰۵ء–۱۹۰۸ء (دورِ یورپ)",
            eraLabelEnglish = "Munich & Cambridge, 1905–1908 (European Years)",
            noteUrdu = "اقبالؒ نے یورپ میں قیام کے دوران میونخ یونیورسٹی سے پی ایچ ڈی مکمل کی۔",
            noteEnglish = "Iqbal completed his doctoral dissertation at Ludwig Maximilian University of Munich during his European stay.",
            poemId = null
        ),
        EraItem(
            itemUrdu = "مسجدِ قرطبہ (بالِ جبریل)",
            itemEnglish = "Masjid-e-Qartaba (Bal-e-Jibril)",
            eraLabelUrdu = "ہسپانیہ و گول میز کانفرنس، ۱۹۳۱ء–۱۹۳۵ء",
            eraLabelEnglish = "Spain & Round Table Era, 1931–1935",
            noteUrdu = "لندن کی گول میز کانفرنسوں کے بعد اسپین کے سفر میں قرطبہ کی مسجد دیکھ کر لکھی۔",
            noteEnglish = "Composed during Iqbal's visit to the Great Mosque of Cordoba in Spain following the London conferences.",
            poemId = "urdu_002_119"
        ),
        EraItem(
            itemUrdu = "خطبۂ الٰہ آباد",
            itemEnglish = "The Allahabad Presidential Address",
            eraLabelUrdu = "الٰہ آباد، ۳۰ دسمبر ۱۹۳۰ء",
            eraLabelEnglish = "Allahabad, December 1930",
            noteUrdu = "آل انڈیا مسلم لیگ کے سالانہ اجلاس میں تاریخی صدارتی خطبہ پیش کیا۔",
            noteEnglish = "Iqbal delivered his historic All-India Muslim League presidential address in Allahabad in December 1930.",
            poemId = null
        ),
        EraItem(
            itemUrdu = "ارمغانِ حجاز (بعد از وفات ۱۹۳۸ء)",
            itemEnglish = "Armaghan-e-Hijaz (Posthumous, 1938)",
            eraLabelUrdu = "جاوید منزل، لاہور ۱۹۳۶ء–۱۹۳۸ء",
            eraLabelEnglish = "Javed Manzil, Lahore 1936–1938",
            noteUrdu = "اقبالؒ کی آخری تصنیف جو ان کے وصال (۲۱ اپریل ۱۹۳۸ء) کے بعد شائع ہوئی۔",
            noteEnglish = "Iqbal's final collection, composed in his last years at Javed Manzil and published after April 1938.",
            poemId = "persian_armaghan_hejaz_001"
        )
    )

    @Volatile
    private var cachedProsody: List<ProsodyEntry>? = null

    fun loadProsodyEntries(context: Context? = null): List<ProsodyEntry> {
        cachedProsody?.let { return it }
        val text = readAsset(context, "prosody.json") ?: return emptyList()
        val parsed = runCatching { parseProsodyJson(text) }.getOrDefault(emptyList())
        if (parsed.isNotEmpty()) cachedProsody = parsed
        return parsed
    }

    fun getReviewedProsodyEntries(context: Context? = null): List<ProsodyEntry> =
        loadProsodyEntries(context).filter { it.reviewStatus == "reviewed" && it.qafias.isNotEmpty() && it.samples.isNotEmpty() }

    private fun readAsset(context: Context?, name: String): String? {
        if (context != null) {
            runCatching {
                return context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
        val candidates = listOf(File("src/main/assets/$name"), File("app/src/main/assets/$name"))
        for (f in candidates) {
            if (f.exists() && f.isFile) return f.readText(Charsets.UTF_8)
        }
        return GameEngine::class.java.classLoader?.getResourceAsStream(name)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
    }

    private fun parseProsodyJson(raw: String): List<ProsodyEntry> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("entries") ?: return emptyList()
        val result = ArrayList<ProsodyEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val qArr = obj.optJSONArray("qafias") ?: continue
            val qafias = (0 until qArr.length()).mapNotNull { qArr.optString(it).takeIf { q -> q.isNotBlank() } }
            val sArr = obj.optJSONArray("coupletSamples") ?: continue
            val samples = ArrayList<ProsodyCoupletSample>(sArr.length())
            for (j in 0 until sArr.length()) {
                val sObj = sArr.getJSONObject(j)
                samples.add(
                    ProsodyCoupletSample(
                        coupletIndex = sObj.optInt("coupletIndex", j + 1),
                        coupletText = sObj.optString("coupletText"),
                        qafia = sObj.optString("qafia"),
                        radif = sObj.optString("radif")
                    )
                )
            }
            result.add(
                ProsodyEntry(
                    poemId = obj.optString("poemId"),
                    titleUrdu = obj.optString("titleUrdu"),
                    bookUrdu = obj.optString("bookUrdu"),
                    radif = obj.optString("radif"),
                    qafias = qafias,
                    samples = samples,
                    reviewStatus = obj.optString("reviewStatus", "needs_review"),
                    sourceId = obj.optString("sourceId", "kulliyat_iqbal")
                )
            )
        }
        return result
    }

    fun computeKhudiLevel(totalXp: Int): KhudiLevelInfo {
        val thresholds = listOf(
            Triple(0, "طالبِ علم", "Seeker of Knowledge"),
            Triple(100, "مسافرِ خودی", "Traveler of Khudi"),
            Triple(250, "جویائے حقیقت", "Seeker of Truth"),
            Triple(500, "شاہینِ فکر", "Falcon of Thought"),
            Triple(900, "محرمِ اسرار", "Confidant of Secrets"),
            Triple(1500, "مردِ قلندر", "Man of Qalandar Spirit"),
            Triple(2400, "عارفِ اقبالؒ", "Sage of Iqbal")
        )
        var levelIdx = 0
        for (i in thresholds.indices) {
            if (totalXp >= thresholds[i].first) levelIdx = i
        }
        val currentFloor = thresholds[levelIdx].first
        val nextCeil = thresholds.getOrNull(levelIdx + 1)?.first ?: (currentFloor + 1000)
        val frac = ((totalXp - currentFloor).toFloat() / (nextCeil - currentFloor).coerceAtLeast(1)).coerceIn(0f, 1f)
        return KhudiLevelInfo(
            level = levelIdx + 1,
            titleUrdu = thresholds[levelIdx].second,
            titleEnglish = thresholds[levelIdx].third,
            currentXp = totalXp,
            nextLevelXp = nextCeil,
            progressFraction = frac
        )
    }

    fun evaluateUnlockedBadges(
        totalXp: Int,
        gamesPlayed: Int,
        bestStreak: Int,
        modeId: String,
        score: Int,
        totalQuestions: Int,
        isDailyCompleted: Boolean
    ): List<BadgeEntity> {
        val unlocked = mutableListOf<BadgeEntity>()
        if (gamesPlayed >= 1) {
            unlocked += BadgeEntity("badge_first_step", "آغازِ سفر", "پہلی علمی مشق مکمل کرنے پر")
        }
        if (score >= totalQuestions && totalQuestions >= 5) {
            unlocked += BadgeEntity("badge_perfect_round", "نشانِ کامل", "کسی دور میں سو فیصد درست جوابات دینے پر")
        }
        if (bestStreak >= 5) {
            unlocked += BadgeEntity("badge_streak_5", "شاہینِ تسلسل", "مسلسل ۵ درست جوابات کا ریکارڈ")
        }
        if (totalXp >= 250) {
            unlocked += BadgeEntity("badge_khudi_250", "چراغِ خودی", "۲۵۰ خودی پوائنٹس حاصل کرنے پر")
        }
        if (isDailyCompleted) {
            unlocked += BadgeEntity("badge_daily_winner", "روزانہ مجاہد", "آج کا چیلنج مکمل کرنے پر")
        }
        if (modeId == GameModeId.QAFIA_RADIF_HUNTER.id && score >= 3) {
            unlocked += BadgeEntity("badge_arooz_master", "ماہرِ قافیہ و ردیف", "قافیہ و ردیف کی مشق میں نمایاں کارکردگی")
        }
        return unlocked
    }

    fun buildQuestions(
        mode: GameModeId,
        poems: List<Poem>,
        concepts: List<IqbalConceptEntry>,
        lughatQuizPool: List<LughatQuizItem>,
        reviewedProsody: List<ProsodyEntry>,
        epochDay: Long = Sm2Scheduler.currentEpochDay(),
        questionCount: Int = 5
    ): List<GameQuestion> {
        val rng = if (mode == GameModeId.DAILY_CHALLENGE) {
            Random(epochDay * 313L + 7L)
        } else {
            Random(System.nanoTime())
        }

        return when (mode) {
            GameModeId.MISRA_COMPLETION -> buildMisraCompletion(poems, questionCount, rng)
            GameModeId.MISSING_WORD -> buildMissingWord(poems, questionCount, rng)
            GameModeId.GUESS_BOOK -> buildGuessBook(poems, questionCount, rng)
            GameModeId.GUESS_CONCEPT -> buildGuessConcept(concepts, poems, questionCount, rng)
            GameModeId.POET_ERA_MATCH -> buildEraMatch(questionCount, rng)
            GameModeId.QAFIA_RADIF_HUNTER -> buildQafiaRadif(reviewedProsody, questionCount, rng)
            GameModeId.TIMELINE_SORTER -> buildTimelineSorter(questionCount, rng)
            GameModeId.LUGHAT_SPRINT -> buildLughatSprint(lughatQuizPool, 15, rng)
            GameModeId.PERSIAN_TO_URDU -> buildPersianToUrdu(poems, questionCount, rng)
            GameModeId.CONCEPT_CONTRAST -> buildConceptContrast(questionCount, rng)
            GameModeId.BAIT_BAZI_CHAIN -> buildBaitBaziChain(poems, questionCount, rng)
            GameModeId.DAILY_CHALLENGE -> buildMixedSuite(GameModeId.DAILY_CHALLENGE, poems, concepts, lughatQuizPool, reviewedProsody, 5, rng)
            GameModeId.SUDDEN_DEATH -> buildMixedSuite(GameModeId.SUDDEN_DEATH, poems, concepts, lughatQuizPool, reviewedProsody, 15, rng)
        }
    }

    private fun buildMisraCompletion(poems: List<Poem>, count: Int, rng: Random): List<GameQuestion> {
        val pool = poems.filter { it.language == KalamLanguage.URDU }
            .flatMap { p -> p.verses.map { v -> v to p } }
            .filter { (v, _) -> v.originalLines.size >= 2 && v.originalLines[0].length > 10 && v.originalLines[1].length > 10 }
        if (pool.size < 4) return emptyList()
        val chosen = pool.shuffled(rng).take(count)
        return chosen.mapIndexed { idx, (verse, poem) ->
            val correctSecond = verse.originalLines[1]
            val distractors = pool.asSequence()
                .filter { it.first.id != verse.id }
                .map { it.first.originalLines[1] }
                .distinct()
                .filter { it != correctSecond }
                .shuffled(rng)
                .take(3)
                .toList()
            val (options, correctIdx) = shuffleOptions(correctSecond, distractors, rng)
            GameQuestion(
                id = "misra_${verse.id}_$idx",
                mode = GameModeId.MISRA_COMPLETION,
                promptLabelUrdu = "پہلے مصرعے کی تکمیل کیجیے:",
                mainTextUrdu = verse.originalLines[0],
                subTextUrdu = "${poem.titleUrdu} • ${poem.bookUrdu}",
                options = options,
                correctIndex = correctIdx,
                explanationUrdu = "مکمل شعر: ${verse.originalLines.joinToString(" / ")}",
                sourcePoemId = poem.id,
                sourceBookUrdu = poem.bookUrdu,
                promptLabelEnglish = "Complete the opening hemistich:",
                subTextEnglish = "${poem.titleEnglish} • ${bookTitleEnglishFor(poem.bookUrdu)}",
                explanationEnglish = "Complete couplet: ${verse.originalLines.joinToString(" / ")}",
                mainTextIsPoetryOrUrdu = true,
                optionsAreUrduPoetryOrWords = true
            )
        }
    }

    private fun buildMissingWord(poems: List<Poem>, count: Int, rng: Random): List<GameQuestion> {
        val urduCouplets = poems.filter { it.language == KalamLanguage.URDU }
            .flatMap { p -> p.verses.map { v -> v to p } }
            .filter { (v, _) -> v.originalLines.size >= 2 }
        val wordBank = listOf("خودی", "شاہیں", "عشق", "دل", "چمن", "آسماں", "ساقی", "مومن", "قلندر", "ستاروں", "جنوں", "چراغ")
        val questions = mutableListOf<GameQuestion>()
        for ((verse, poem) in urduCouplets.shuffled(rng)) {
            if (questions.size >= count) break
            val tokens = verse.originalLines.joinToString(" ").split(Regex("\\s+")).filter { it.length >= 4 }
            val target = tokens.firstOrNull { tok -> wordBank.any { tok.contains(it) } } ?: tokens.getOrNull(tokens.size / 2) ?: continue
            val maskedLines = verse.originalLines.map { line -> line.replaceFirst(target, "______") }
            if (maskedLines == verse.originalLines) continue
            val distractors = (wordBank + tokens).distinct().filter { it != target && it.length >= 3 }.shuffled(rng).take(3)
            if (distractors.size < 3) continue
            val (options, correctIdx) = shuffleOptions(target, distractors, rng)
            questions += GameQuestion(
                id = "missing_${verse.id}",
                mode = GameModeId.MISSING_WORD,
                promptLabelUrdu = "خالی جگہ کے لیے درست لفظ منتخب کریں:",
                mainTextUrdu = maskedLines.joinToString("\n"),
                subTextUrdu = "${poem.titleUrdu} • ${poem.bookUrdu}",
                options = options,
                correctIndex = correctIdx,
                explanationUrdu = "درست لفظ: $target (${poem.bookUrdu})",
                sourcePoemId = poem.id,
                sourceBookUrdu = poem.bookUrdu,
                promptLabelEnglish = "Choose the missing word for the blank:",
                subTextEnglish = "${poem.titleEnglish} • ${bookTitleEnglishFor(poem.bookUrdu)}",
                explanationEnglish = "Missing word: $target (${bookTitleEnglishFor(poem.bookUrdu)})",
                mainTextIsPoetryOrUrdu = true,
                optionsAreUrduPoetryOrWords = true
            )
        }
        return questions
    }

    private fun buildGuessBook(poems: List<Poem>, count: Int, rng: Random): List<GameQuestion> {
        val books = poems.map { it.bookUrdu }.distinct()
        if (books.size < 4) return emptyList()
        val chosenPoems = poems.filter { it.verses.isNotEmpty() }.shuffled(rng).take(count)
        return chosenPoems.mapIndexed { idx, poem ->
            val verse = poem.verses[rng.nextInt(poem.verses.size)]
            val distractors = books.filter { it != poem.bookUrdu }.shuffled(rng).take(3)
            val (options, correctIdx) = shuffleOptions(poem.bookUrdu, distractors, rng)
            GameQuestion(
                id = "book_${poem.id}_$idx",
                mode = GameModeId.GUESS_BOOK,
                promptLabelUrdu = "یہ شعر اقبالؒ کی کس کتاب سے لیا گیا ہے؟",
                mainTextUrdu = verse.originalLines.joinToString("\n"),
                subTextUrdu = "زبان: ${poem.language.titleUrdu}",
                options = options,
                correctIndex = correctIdx,
                explanationUrdu = "یہ شعر ${poem.titleUrdu} (${poem.bookUrdu}، ${poem.year}) سے ہے۔",
                sourcePoemId = poem.id,
                sourceBookUrdu = poem.bookUrdu,
                promptLabelEnglish = "Which collection of Iqbal contains this couplet?",
                subTextEnglish = "Language: ${poem.language.titleEnglish}",
                optionsEnglish = options.map { bookTitleEnglishFor(it) },
                explanationEnglish = "From ${poem.titleEnglish} (${bookTitleEnglishFor(poem.bookUrdu)}, ${poem.year}).",
                mainTextIsPoetryOrUrdu = true,
                optionsAreUrduPoetryOrWords = false
            )
        }
    }

    private fun buildGuessConcept(
        concepts: List<IqbalConceptEntry>,
        poems: List<Poem>,
        count: Int,
        rng: Random
    ): List<GameQuestion> {
        if (concepts.size < 4) return emptyList()
        return concepts.shuffled(rng).take(count).mapIndexed { idx, concept ->
            val distractors = concepts.filter { it.id != concept.id }.shuffled(rng).take(3)
            val paired = (listOf(concept) + distractors).shuffled(rng)
            val correctIdx = paired.indexOf(concept)
            val linkedPoemId = poems.firstOrNull { poem ->
                poem.verses.any { it.id in concept.uniqueCoupletIds }
            }?.id
            GameQuestion(
                id = "concept_${concept.id}_$idx",
                mode = GameModeId.GUESS_CONCEPT,
                promptLabelUrdu = "درج ذیل تعریف کس اقبالیاتی اصطلاح کی ہے؟",
                mainTextUrdu = concept.subtitleUrdu,
                subTextUrdu = concept.overviewUrdu.take(140),
                options = paired.map { it.termUrdu },
                correctIndex = correctIdx,
                explanationUrdu = "${concept.termUrdu}: ${concept.subtitleUrdu}",
                sourcePoemId = linkedPoemId,
                promptLabelEnglish = "Which concept in Iqbal's philosophy matches this description?",
                mainTextEnglish = concept.overviewEnglish.take(160),
                subTextEnglish = null,
                optionsEnglish = paired.map { it.termEnglish },
                explanationEnglish = "${concept.termEnglish}: ${concept.overviewEnglish.take(180)}",
                mainTextIsPoetryOrUrdu = false,
                optionsAreUrduPoetryOrWords = false
            )
        }
    }

    private fun buildEraMatch(count: Int, rng: Random): List<GameQuestion> {
        val uniqueEras = eraItems.distinctBy { it.eraLabelUrdu }
        return eraItems.shuffled(rng).take(count).mapIndexed { idx, item ->
            val distractorEras = uniqueEras.filter { it.eraLabelUrdu != item.eraLabelUrdu }.shuffled(rng).take(3)
            val paired = (listOf(item) + distractorEras).shuffled(rng)
            val correctIdx = paired.indexOf(item)
            GameQuestion(
                id = "era_${idx}_${item.itemUrdu.hashCode()}",
                mode = GameModeId.POET_ERA_MATCH,
                promptLabelUrdu = "یہ تصنیف یا واقعہ اقبالؒ کے کس دور و شہر سے متعلق ہے؟",
                mainTextUrdu = item.itemUrdu,
                options = paired.map { it.eraLabelUrdu },
                correctIndex = correctIdx,
                explanationUrdu = item.noteUrdu,
                sourcePoemId = item.poemId,
                promptLabelEnglish = "Which era and city correspond to this work or milestone?",
                mainTextEnglish = item.itemEnglish,
                optionsEnglish = paired.map { it.eraLabelEnglish },
                explanationEnglish = item.noteEnglish,
                mainTextIsPoetryOrUrdu = false,
                optionsAreUrduPoetryOrWords = false
            )
        }
    }

    private fun buildQafiaRadif(reviewedProsody: List<ProsodyEntry>, count: Int, rng: Random): List<GameQuestion> {
        if (reviewedProsody.isEmpty()) return emptyList()
        val allQafias = reviewedProsody.flatMap { it.qafias }.distinct()
        val allRadifs = reviewedProsody.map { it.radif.ifBlank { "غیر مردف (بغیر ردیف)" } }.distinct()
        val result = mutableListOf<GameQuestion>()
        var attempts = 0
        while (result.size < count && attempts < count * 5) {
            attempts++
            val entry = reviewedProsody[rng.nextInt(reviewedProsody.size)]
            val sample = entry.samples[rng.nextInt(entry.samples.size)]
            val askRadif = attempts % 2 == 0 && entry.radif.isNotBlank() && allRadifs.size >= 4
            if (askRadif) {
                val correct = entry.radif
                val distractors = allRadifs.filter { it != correct }.shuffled(rng).take(3)
                if (distractors.size == 3) {
                    val (options, correctIdx) = shuffleOptions(correct, distractors, rng)
                    result += GameQuestion(
                        id = "radif_${entry.poemId}_${sample.coupletIndex}_$attempts",
                        mode = GameModeId.QAFIA_RADIF_HUNTER,
                        promptLabelUrdu = "مصدقہ غزل کے اس شعر میں ردیف کیا ہے؟",
                        mainTextUrdu = sample.coupletText.replace(" / ", "\n"),
                        subTextUrdu = "${entry.titleUrdu} • ${entry.bookUrdu}",
                        options = options,
                        correctIndex = correctIdx,
                        explanationUrdu = "اس غزل کی مصدقہ ردیف $correct اور اس شعر کا قافیہ ${sample.qafia} ہے۔",
                        sourcePoemId = entry.poemId,
                        sourceBookUrdu = entry.bookUrdu,
                        promptLabelEnglish = "What is the refrain (Radif) in this reviewed ghazal couplet?",
                        subTextEnglish = "${entry.titleUrdu} • ${bookTitleEnglishFor(entry.bookUrdu)}",
                        explanationEnglish = "Verified Radif: $correct • Qafia in this couplet: ${sample.qafia}",
                        mainTextIsPoetryOrUrdu = true,
                        optionsAreUrduPoetryOrWords = true
                    )
                }
            } else {
                val correct = sample.qafia
                val distractors = allQafias.filter { it !in entry.qafias && it != correct }.shuffled(rng).take(3)
                if (distractors.size == 3) {
                    val (options, correctIdx) = shuffleOptions(correct, distractors, rng)
                    result += GameQuestion(
                        id = "qafia_${entry.poemId}_${sample.coupletIndex}_$attempts",
                        mode = GameModeId.QAFIA_RADIF_HUNTER,
                        promptLabelUrdu = "اس مصدقہ شعر میں درست قافیہ منتخب کریں:",
                        mainTextUrdu = sample.coupletText.replace(" / ", "\n"),
                        subTextUrdu = if (entry.radif.isBlank()) "غیر مردف غزل • ${entry.bookUrdu}" else "ردیف: ${entry.radif} • ${entry.bookUrdu}",
                        options = options,
                        correctIndex = correctIdx,
                        explanationUrdu = "اس شعر کا قافیہ $correct ہے۔",
                        sourcePoemId = entry.poemId,
                        sourceBookUrdu = entry.bookUrdu,
                        promptLabelEnglish = "Identify the rhyme word (Qafia) in this reviewed couplet:",
                        subTextEnglish = if (entry.radif.isBlank()) {
                            "No Radif • ${bookTitleEnglishFor(entry.bookUrdu)}"
                        } else {
                            "Radif: ${entry.radif} • ${bookTitleEnglishFor(entry.bookUrdu)}"
                        },
                        explanationEnglish = "Verified Qafia for this couplet: $correct",
                        mainTextIsPoetryOrUrdu = true,
                        optionsAreUrduPoetryOrWords = true
                    )
                }
            }
        }
        return result
    }

    private fun buildTimelineSorter(count: Int, rng: Random): List<GameQuestion> {
        val works = BiographyCatalog.works
        if (works.size < 4) return emptyList()
        return (0 until count).map { idx ->
            val group = works.shuffled(rng).take(4)
            val askEarliest = idx % 2 == 0
            val target = if (askEarliest) group.minBy { it.yearInt } else group.maxBy { it.yearInt }
            val optionStrings = group.map { it.titleUrdu }
            val optionStringsEng = group.map { it.titleEnglish }
            val correctIdx = group.indexOf(target)
            GameQuestion(
                id = "timeline_$idx",
                mode = GameModeId.TIMELINE_SORTER,
                promptLabelUrdu = if (askEarliest) {
                    "ان چار تصانیف میں سے سب سے پہلے کون سی کتاب شائع ہوئی؟"
                } else {
                    "ان چار تصانیف میں سے سب سے آخر میں کون سی کتاب شائع ہوئی؟"
                },
                mainTextUrdu = if (askEarliest) "تاریخی ترتیب (قدیم ترین انتخاب)" else "تاریخی ترتیب (جدید ترین انتخاب)",
                subTextUrdu = "ماخذ: سوانح و تصانیفِ اقبالؒ",
                options = optionStrings,
                correctIndex = correctIdx,
                explanationUrdu = "${target.titleUrdu} کی اشاعت ${target.yearLabelUrdu} میں ہوئی۔",
                sourcePoemId = target.samplePoemIds.firstOrNull(),
                promptLabelEnglish = if (askEarliest) {
                    "Which of these four works was published earliest?"
                } else {
                    "Which of these four works was published latest?"
                },
                mainTextEnglish = if (askEarliest) "Chronological Order (Earliest Publication)" else "Chronological Order (Latest Publication)",
                subTextEnglish = "Source: Iqbal's Works & Bibliography",
                optionsEnglish = optionStringsEng,
                explanationEnglish = "${target.titleEnglish} was published in ${target.yearInt}.",
                mainTextIsPoetryOrUrdu = false,
                optionsAreUrduPoetryOrWords = false
            )
        }
    }

    private fun buildLughatSprint(pool: List<LughatQuizItem>, count: Int, rng: Random): List<GameQuestion> {
        if (pool.size < 4) return emptyList()
        val chosen = pool.shuffled(rng).take(count)
        return chosen.mapIndexed { idx, item ->
            val distractors = pool.filter { it.word != item.word }.map { it.meaning }.distinct().shuffled(rng).take(3)
            val (options, correctIdx) = shuffleOptions(item.meaning, distractors, rng)
            GameQuestion(
                id = "lughat_sprint_${idx}_${item.word}",
                mode = GameModeId.LUGHAT_SPRINT,
                promptLabelUrdu = "اس لفظ کے درست اردو معنی چنیں:",
                mainTextUrdu = item.word,
                options = options,
                correctIndex = correctIdx,
                explanationUrdu = "${item.word}: ${item.meaning}",
                promptLabelEnglish = "Select the accurate Urdu lexicon meaning for this word:",
                mainTextIsPoetryOrUrdu = true,
                optionsAreUrduPoetryOrWords = true
            )
        }
    }

    private fun buildPersianToUrdu(poems: List<Poem>, count: Int, rng: Random): List<GameQuestion> {
        val pool = poems.filter { it.language == KalamLanguage.PERSIAN }
            .flatMap { p -> p.verses.map { v -> v to p } }
            .filter { (v, _) -> v.originalLines.isNotEmpty() && !v.urduTranslation.isNullOrEmpty() }
        if (pool.size < 4) return emptyList()
        return pool.shuffled(rng).take(count).mapIndexed { idx, (verse, poem) ->
            val correctUrdu = verse.urduTranslation!!.joinToString("\n")
            val distractors = pool.asSequence()
                .filter { it.first.id != verse.id }
                .map { it.first.urduTranslation!!.joinToString("\n") }
                .distinct()
                .filter { it != correctUrdu }
                .shuffled(rng)
                .take(3)
                .toList()
            val (options, correctIdx) = shuffleOptions(correctUrdu, distractors, rng)
            GameQuestion(
                id = "persian_urdu_${verse.id}_$idx",
                mode = GameModeId.PERSIAN_TO_URDU,
                promptLabelUrdu = "اس فارسی شعر کا درست اردو ترجمہ منتخب کریں:",
                mainTextUrdu = verse.originalLines.joinToString("\n"),
                subTextUrdu = "${poem.titleUrdu} • ${poem.bookUrdu}",
                options = options,
                correctIndex = correctIdx,
                explanationUrdu = "اردو ترجمہ: ${correctUrdu.replace('\n', ' ')}",
                sourcePoemId = poem.id,
                sourceBookUrdu = poem.bookUrdu,
                promptLabelEnglish = "Choose the accurate Urdu rendering of this Persian couplet:",
                subTextEnglish = "${poem.titleEnglish} • ${bookTitleEnglishFor(poem.bookUrdu)}",
                explanationEnglish = "Urdu rendering: ${correctUrdu.replace('\n', ' ')}",
                mainTextIsPoetryOrUrdu = true,
                optionsAreUrduPoetryOrWords = true
            )
        }
    }

    private fun buildConceptContrast(count: Int, rng: Random): List<GameQuestion> {
        return contrastPairs.shuffled(rng).take(count).mapIndexed { idx, pair ->
            val distractors = contrastPairs.filter { it.rightUrdu != pair.rightUrdu }.shuffled(rng).take(3)
            val paired = (listOf(pair) + distractors).shuffled(rng)
            val correctIdx = paired.indexOf(pair)
            GameQuestion(
                id = "contrast_$idx",
                mode = GameModeId.CONCEPT_CONTRAST,
                promptLabelUrdu = "اقبالؒ کے فکر میں اس تصور کا متضاد یا مقابل کون سا ہے؟",
                mainTextUrdu = pair.leftUrdu,
                options = paired.map { it.rightUrdu },
                correctIndex = correctIdx,
                explanationUrdu = pair.noteUrdu,
                sourcePoemId = pair.poemId,
                promptLabelEnglish = "Which concept stands in contrast to this idea in Iqbal's thought?",
                mainTextEnglish = pair.leftEnglish,
                optionsEnglish = paired.map { it.rightEnglish },
                explanationEnglish = pair.noteEnglish,
                mainTextIsPoetryOrUrdu = false,
                optionsAreUrduPoetryOrWords = false
            )
        }
    }

    private fun buildBaitBaziChain(poems: List<Poem>, count: Int, rng: Random): List<GameQuestion> {
        val pool = poems.filter { it.language == KalamLanguage.URDU }
            .flatMap { p -> p.verses.map { v -> v to p } }
            .filter { (v, _) -> v.originalLines.size >= 2 }
        if (pool.size < 8) return emptyList()
        val questions = mutableListOf<GameQuestion>()
        val anchors = pool.shuffled(rng).take(count * 3)
        for ((anchorVerse, anchorPoem) in anchors) {
            if (questions.size >= count) break
            val lastLetter = extractLastUrduLetter(anchorVerse.originalLines.last()) ?: continue
            val match = pool.firstOrNull { (v, _) ->
                v.id != anchorVerse.id && extractFirstUrduLetter(v.originalLines.first()) == lastLetter
            } ?: continue
            val distractors = pool.asSequence()
                .filter { (v, _) ->
                    v.id != anchorVerse.id && v.id != match.first.id && extractFirstUrduLetter(v.originalLines.first()) != lastLetter
                }
                .map { it.first.originalLines.first() }
                .distinct()
                .shuffled(rng)
                .take(3)
                .toList()
            if (distractors.size < 3) continue
            val (options, correctIdx) = shuffleOptions(match.first.originalLines.first(), distractors, rng)
            questions += GameQuestion(
                id = "chain_${anchorVerse.id}",
                mode = GameModeId.BAIT_BAZI_CHAIN,
                promptLabelUrdu = "حرفِ آخر ($lastLetter) سے شروع ہونے والا شعر منتخب کریں:",
                mainTextUrdu = anchorVerse.originalLines.joinToString("\n"),
                subTextUrdu = "${anchorPoem.titleUrdu} • حرف: $lastLetter",
                options = options,
                correctIndex = correctIdx,
                explanationUrdu = "جوابی شعر: ${match.first.originalLines.joinToString(" / ")} (${match.second.bookUrdu})",
                sourcePoemId = match.second.id,
                sourceBookUrdu = match.second.bookUrdu,
                promptLabelEnglish = "Select a line beginning with the ending Urdu letter ($lastLetter):",
                subTextEnglish = "${anchorPoem.titleEnglish} • Letter: $lastLetter",
                explanationEnglish = "Matching couplet: ${match.first.originalLines.joinToString(" / ")} (${bookTitleEnglishFor(match.second.bookUrdu)})",
                mainTextIsPoetryOrUrdu = true,
                optionsAreUrduPoetryOrWords = true
            )
        }
        return questions
    }

    private fun buildMixedSuite(
        mode: GameModeId,
        poems: List<Poem>,
        concepts: List<IqbalConceptEntry>,
        lughatQuizPool: List<LughatQuizItem>,
        reviewedProsody: List<ProsodyEntry>,
        count: Int,
        rng: Random
    ): List<GameQuestion> {
        val bucket = mutableListOf<GameQuestion>()
        bucket += buildMisraCompletion(poems, 4, rng)
        bucket += buildGuessBook(poems, 4, rng)
        bucket += buildGuessConcept(concepts, poems, 3, rng)
        bucket += buildPersianToUrdu(poems, 3, rng)
        bucket += buildLughatSprint(lughatQuizPool, 3, rng)
        bucket += buildQafiaRadif(reviewedProsody, 2, rng)
        return bucket.shuffled(rng).take(count).map { it.copy(mode = mode) }
    }

    private fun shuffleOptions(
        correct: String,
        distractors: List<String>,
        rng: Random
    ): Pair<List<String>, Int> {
        val list = (listOf(correct) + distractors).shuffled(rng)
        return list to list.indexOf(correct)
    }

    fun extractFirstUrduLetter(text: String): Char? {
        return text.firstOrNull { it in '\u0621'..'\u06D2' }?.let { normalizeBaitChar(it) }
    }

    fun extractLastUrduLetter(text: String): Char? {
        return text.lastOrNull { it in '\u0621'..'\u06D2' }?.let { normalizeBaitChar(it) }
    }

    private fun normalizeBaitChar(ch: Char): Char = when (ch) {
        'أ', 'إ', 'آ', 'ٱ' -> 'ا'
        'ي', 'ى', 'ے', 'ئ' -> 'ی'
        'ة', 'ه', 'ھ' -> 'ہ'
        'ك' -> 'ک'
        else -> ch
    }
}
