package com.example.data.repository

import android.content.Context
import org.json.JSONObject
import java.io.File

data class CourseLesson(
    val id: String,
    val order: Int,
    val titleUrdu: String,
    val titleEnglish: String,
    val summaryUrdu: String,
    val poemId: String,
    val reflectionUrdu: String,
    val summaryEnglish: String = "",
    val reflectionEnglish: String = ""
)

data class GuidedCourse(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String,
    val subtitleUrdu: String,
    val durationUrdu: String,
    val lessons: List<CourseLesson>,
    val subtitleEnglish: String = "",
    val durationEnglish: String = ""
)

data class JavidSphereNode(
    val id: String,
    val order: Int,
    val nameUrdu: String,
    val nameEnglish: String,
    val themeUrdu: String,
    val encountersUrdu: String,
    val encounterSummaryUrdu: String,
    val colorHex: Long,
    val poemIds: List<String>,
    val needsReview: Boolean = false,
    val sourceNoteUrdu: String = "ماخذ: جاوید نامہ (کلیاتِ اقبالؒ)",
    val themeEnglish: String = "",
    val encountersEnglish: String = "",
    val encounterSummaryEnglish: String = "",
    val sourceNoteEnglish: String = "Source: Javid Nama (Kulliyat-e-Iqbal)"
)

object CourseAndSpheresCatalog {

    @Volatile
    private var cachedCourses: List<GuidedCourse>? = null

    fun loadCourses(context: Context? = null): List<GuidedCourse> {
        cachedCourses?.let { return it }
        val jsonText = readAssetText(context, "courses.json") ?: return emptyList()
        val parsed = runCatching { parseCoursesJson(jsonText) }.getOrDefault(emptyList())
        if (parsed.isNotEmpty()) cachedCourses = parsed
        return parsed
    }

    private fun readAssetText(context: Context?, name: String): String? {
        if (context != null) {
            runCatching {
                return context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }
        val files = listOf(File("src/main/assets/$name"), File("app/src/main/assets/$name"))
        for (f in files) {
            if (f.exists() && f.isFile) return f.readText(Charsets.UTF_8)
        }
        return CourseAndSpheresCatalog::class.java.classLoader?.getResourceAsStream(name)
            ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
    }

    private fun parseCoursesJson(raw: String): List<GuidedCourse> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("courses") ?: return emptyList()
        val list = ArrayList<GuidedCourse>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val lArr = obj.optJSONArray("lessons")
            val lessons = ArrayList<CourseLesson>()
            if (lArr != null) {
                for (j in 0 until lArr.length()) {
                    val lObj = lArr.getJSONObject(j)
                    lessons.add(
                        CourseLesson(
                            id = lObj.optString("id"),
                            order = lObj.optInt("order", j + 1),
                            titleUrdu = lObj.optString("titleUrdu"),
                            titleEnglish = lObj.optString("titleEnglish"),
                            summaryUrdu = lObj.optString("summaryUrdu"),
                            poemId = lObj.optString("poemId"),
                            reflectionUrdu = lObj.optString("reflectionUrdu"),
                            summaryEnglish = lObj.optString("summaryEnglish"),
                            reflectionEnglish = lObj.optString("reflectionEnglish")
                        )
                    )
                }
            }
            list.add(
                GuidedCourse(
                    id = obj.optString("id"),
                    titleUrdu = obj.optString("titleUrdu"),
                    titleEnglish = obj.optString("titleEnglish"),
                    subtitleUrdu = obj.optString("subtitleUrdu"),
                    durationUrdu = obj.optString("durationUrdu"),
                    lessons = lessons,
                    subtitleEnglish = obj.optString("subtitleEnglish"),
                    durationEnglish = obj.optString("durationEnglish")
                )
            )
        }
        return list
    }

    val javidSpheres: List<JavidSphereNode> = listOf(
        JavidSphereNode(
            id = "sphere_earth_rumi",
            order = 1,
            nameUrdu = "تمہیدِ زمینی و دیدارِ پیرِ رومیؒ",
            nameEnglish = "Prologue & Appearance of Rumi",
            themeUrdu = "سفر کا آغاز اور زروانِ زمان و مکان",
            encountersUrdu = "مولانا جلال الدین رومیؒ اور فرشتۂ زروان",
            encounterSummaryUrdu = "جاوید نامہ کے آغاز میں حضرت رومیؒ کی روحِ پُرانوار زندہ رود (اقبالؒ) کو معراجِ فکر و روحانیت کے اسرار بتاتی ہے اور زروان کے ہمراہ عالمِ علوی کا سفر شروع ہوتا ہے۔",
            colorHex = 0xFF1F7A68,
            poemIds = listOf("persian_javidname_005", "persian_javidname_006"),
            themeEnglish = "Beginning of the Ascent & Zurvan (Time & Space)",
            encountersEnglish = "Maulana Jalaluddin Rumi & the Spirit of Zurvan",
            encounterSummaryEnglish = "At the outset of Javid Nama, Maulana Rumi illuminates the secrets of spiritual ascent to Zinda Rud (Iqbal), launching the celestial voyage alongside Zurvan."
        ),
        JavidSphereNode(
            id = "sphere_moon",
            order = 2,
            nameUrdu = "فلکِ قمر",
            nameEnglish = "Sphere of the Moon",
            themeUrdu = "وادیِ طواسین و عارفِ ہندی",
            encountersUrdu = "عارفِ ہندی (جہان دوست)، طاسینِ گوتم، زرتشت، مسیح و محمدﷺ",
            encounterSummaryUrdu = "چاند کے غار میں ہند کے حکیم سے گفتگو اور وادیِ یرغمید میں انبیاء و حکماء کی تعلیماتِ طواسین کا بیان۔",
            colorHex = 0xFF5D768E,
            poemIds = listOf("persian_javidname_008", "persian_javidname_009", "persian_javidname_013"),
            needsReview = true,
            sourceNoteUrdu = "ماخذ: جاوید نامہ — تاریخی تعبیر و حواشی مزید شرح سے تصدیق کے لیے زیرِ نظر۔",
            themeEnglish = "Valley of Tawasin & the Sage of India",
            encountersEnglish = "Jahan-Dost (Indian Sage) & Tawasin of Gautama, Zoroaster, Christ & Muhammad ﷺ",
            encounterSummaryEnglish = "Dialogue with the Indian sage in a lunar cave followed by the Tawasin meditations on prophetic wisdom in the Valley of Yarghamid.",
            sourceNoteEnglish = "Source: Javid Nama — historical annotations flagged for further scholarly review."
        ),
        JavidSphereNode(
            id = "sphere_mercury",
            order = 3,
            nameUrdu = "فلکِ عطارد",
            nameEnglish = "Sphere of Mercury",
            themeUrdu = "دین و وطن اور خلافتِ آدم",
            encountersUrdu = "سید جمال الدین افغانیؒ اور سعید حلیم پاشاؒ",
            encounterSummaryUrdu = "عالمِ اسلام کے دو عظیم مفکرین سے دین و سیاست، اشتراکیت و ملوکیت، اور قرآنی نظامِ عالم پر گہرا مکالمہ۔",
            colorHex = 0xFF3E6B9C,
            poemIds = listOf("persian_javidname_018", "persian_javidname_024", "persian_javidname_027"),
            themeEnglish = "Faith, Nationhood & Vicegerency of Humanity",
            encountersEnglish = "Syed Jamaluddin Afghani & Said Halim Pasha",
            encounterSummaryEnglish = "Deep discourse with two major thinkers of the Muslim world on religion, politics, materialism, and Qur'anic world order."
        ),
        JavidSphereNode(
            id = "sphere_venus",
            order = 4,
            nameUrdu = "فلکِ زہرہ",
            nameEnglish = "Sphere of Venus",
            themeUrdu = "تخریبِ بتانِ عصر و درویشِ سودانی",
            encountersUrdu = "قدیم اقوام کے بت، فرعون، لارڈ کچنر اور درویشِ سودانی",
            encounterSummaryUrdu = "استعمار اور باطل معبودوں کی مجلس کا منظر اور درویشِ سودانی کی بیداری کا پیغام۔",
            colorHex = 0xFF7B5EA7,
            poemIds = listOf("persian_javidname_028", "persian_javidname_031", "persian_javidname_032"),
            needsReview = true,
            themeEnglish = "Shattering Modern Idols & the Sudanese Dervish",
            encountersEnglish = "Ancient Deities, Pharaoh, Lord Kitchener & the Sudanese Dervish",
            encounterSummaryEnglish = "An assembly of ancient idols and colonial arrogance contrasted with the awakening call of the Sudanese Dervish."
        ),
        JavidSphereNode(
            id = "sphere_mars",
            order = 5,
            nameUrdu = "فلکِ مریخ",
            nameEnglish = "Sphere of Mars",
            themeUrdu = "شہرِ مرغدین کا مثالی معاشرہ",
            encountersUrdu = "مریخ کا ہیئت دان اور شہرِ مرغدین",
            encounterSummaryUrdu = "ایک مثالی فلاحی بستی کا تخیل جہاں علم و اخلاق میں توازن ہے اور استحصال کا وجود نہیں۔",
            colorHex = 0xFFB85642,
            poemIds = listOf("persian_javidname_033", "persian_javidname_035"),
            themeEnglish = "The Ideal City of Marghadin",
            encountersEnglish = "The Martian Astronomer & the City of Marghadin",
            encounterSummaryEnglish = "Vision of a just society where science and ethics harmonize and economic exploitation does not exist."
        ),
        JavidSphereNode(
            id = "sphere_jupiter",
            order = 6,
            nameUrdu = "فلکِ مشتری",
            nameEnglish = "Sphere of Jupiter",
            themeUrdu = "انقلابِ عشق و سوزِ حیات",
            encountersUrdu = "منصور حلاجؒ، مرزا غالبؒ اور قرۃ العین طاہرہ (مع خواجۂ اہلِ فراق ابلیس)",
            encounterSummaryUrdu = "تین عظیم صاحبِ سوز ارواح کی نوا اور ابلیس کا پُراثر بیان۔",
            colorHex = 0xFFD08C3E,
            poemIds = listOf("persian_javidname_038", "persian_javidname_040", "persian_javidname_043"),
            themeEnglish = "Revolution of Love & Creative Passion",
            encountersEnglish = "Mansur Hallaj, Mirza Ghalib & Tahira (with Iblis)",
            encounterSummaryEnglish = "Songs of three passionate spirits devoted to love and longing, followed by a dramatic monologue of Iblis."
        ),
        JavidSphereNode(
            id = "sphere_saturn",
            order = 7,
            nameUrdu = "فلکِ زحل",
            nameEnglish = "Sphere of Saturn",
            themeUrdu = "ملک و ملت سے غداری کا عبرت ناک انجام",
            encountersUrdu = "قلزمِ خونین اور روحِ ہندوستان کی فریاد",
            encounterSummaryUrdu = "قوم سے بے وفائی کرنے والوں کے لیے عبرت اور مادرِ وطن کی تڑپ بھری فریاد۔",
            colorHex = 0xFF4F5D6B,
            poemIds = listOf("persian_javidname_045", "persian_javidname_048"),
            needsReview = true,
            themeEnglish = "Fate of Betrayal of Nation & Trust",
            encountersEnglish = "Sea of Blood & the Lament of the Soul of India",
            encounterSummaryEnglish = "A stern portrayal of traitors rejected by earth and heaven, alongside the poignant lament of the Spirit of India."
        ),
        JavidSphereNode(
            id = "sphere_beyond",
            order = 8,
            nameUrdu = "آنسوئے افلاک و جنت الفردوس",
            nameEnglish = "Beyond the Spheres & Paradise",
            themeUrdu = "حضورِ حق اور خطاب بہ جاوید",
            encountersUrdu = "حکیم نطشے، حضرت شاہ ہمدانؒ، سلطان شہیدؒ اور خطاب بہ جاوید",
            encounterSummaryUrdu = "افلاک سے ماورا منزل، جنت الفردوس میں بزرگانِ مشرق سے ملاقات اور کتاب کے اختتام پر نئی نسل (جاوید) کے نام پیغام۔",
            colorHex = 0xFF0E7C66,
            poemIds = listOf("persian_javidname_050", "persian_javidname_053", "persian_javidname_058", "persian_javidname_062"),
            themeEnglish = "Divine Presence & Address to Javid",
            encountersEnglish = "Nietzsche, Shah Hamadan, Tipu Sultan & Address to Javid",
            encounterSummaryEnglish = "Station beyond the spheres, encounters with Eastern luminaries in Paradise, and the closing counsel to Javid and the rising generation."
        )
    )
}
