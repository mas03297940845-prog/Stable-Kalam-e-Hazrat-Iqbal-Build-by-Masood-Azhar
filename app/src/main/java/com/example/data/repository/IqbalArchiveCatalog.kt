package com.example.data.repository

import com.example.model.HistoricalPoemStory
import com.example.model.IqbalConceptEntry
import com.example.model.Poem
import com.example.model.VerifiedYoutubeLink

/**
 * Curated archive catalog:
 * - Conditional historical poem intros (shown ONLY when a famous historical event/story exists)
 * - Khurram Ellahi-inspired Iqbal Concept Lexicon with unique, non-cliché couplets
 * - Verified YouTube links (AadhiBaat priority 1, MukammalBaat priority 2)
 * - Contemplative closing reflection prompts saving directly to ذاتی تاثر
 */
object IqbalArchiveCatalog {

    private val historicalStoriesById: Map<String, HistoricalPoemStory> = listOf(
        HistoricalPoemStory(
            poemId = "urdu_001_001",
            headlineUrdu = "تاریخی پس منظر: پہلی مطبوعہ نظمِ اقبال (۱۹۰۱ء)",
            yearAndPlaceUrdu = "۱۹۰۱ء • مخزن، لاہور",
            storyUrdu = "'ہمالہ' علامہ اقبالؒ کی پہلی باقاعدہ مطبوعہ اردو نظم ہے جو سر شیخ عبدالقادر کے ادبی رسالے 'مخزن' کے اولین شمارے (اپریل ۱۹۰۱ء) میں شائع ہوئی۔ خود اقبالؒ نے اپنے ابتدائی مجموعے 'بانگِ درا' کا آغاز بھی اسی نظم سے فرمایا، جس نے برصغیر میں جدید فطرت نگاری اور وطنی رومانویت کا نیا باب کھولا۔",
            storyEnglish = "Composed around 1901, 'Himala' was Allama Iqbal's first published poem, appearing in the inaugural April 1901 issue of Sir Abdul Qadir's literary journal Makhzan in Lahore. Iqbal deliberately placed it first in Bang-e-Dra."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_034",
            headlineUrdu = "تاریخی پس منظر: انیسویں صدی کے اختتام پر دردِ ملت",
            yearAndPlaceUrdu = "۱۹۰۴ء • انارکلی، لاہور",
            storyUrdu = "۱۹۰۴ء میں انجمن حمایتِ اسلام لاہور کے سالانہ جلسے سے قبل، جب ہندوستان میں فرقہ وارانہ کشیدگی ابھر رہی تھی، علامہ اقبالؒ نے 'تصویرِ درد' تحریر فرمائی اور نہایت سوز و گداز کے ساتھ پڑھ کر مجمع کو اشکبار کر دیا۔",
            storyEnglish = "Recited in 1904 before the Anjuman-e-Himayat-e-Islam in Lahore amidst rising communal tensions, 'Tasveer-e-Dard' moved the audience to tears with its plea for unity and awakening."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_035",
            headlineUrdu = "تاریخی پس منظر: پروفیسر آرنلڈ کی جدائی",
            yearAndPlaceUrdu = "۱۹۰۴ء • گورنمنٹ کالج لاہور",
            storyUrdu = "جب گورنمنٹ کالج لاہور کے مشفق استاد پروفیسر سر تھامس واکر آرنلڈ ۱۹۰۴ء میں انگلستان واپس لوٹے تو اقبالؒ نے اپنے استاد سے عقیدت میں 'نالۂ فراق' لکھی اور عہد کیا کہ وہ بھی علم کی جستجو میں یورپ کے بحرِ ظلمات کو عبور کریں گے۔",
            storyEnglish = "Written when Iqbal's beloved philosophy mentor Sir Thomas Walker Arnold departed Lahore for England in 1904, this elegy records Iqbal's vow to follow his teacher across the seas in pursuit of knowledge."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_039",
            headlineUrdu = "تاریخی پس منظر: اتحاد و محبت کا تاریخی ترانہ",
            yearAndPlaceUrdu = "۱۹۰۴ء • لاہور (رسالہ اتحاد)",
            storyUrdu = "لالہ ہردیال کی فرمائش پر اور مشہور ادبی رسالے 'اتحاد' کے لیے ۱۹۰۴ء میں تحریر کی گئی یہ نظم سب سے پہلے گورنمنٹ کالج لاہور کی ایک تقریب میں اقبالؒ نے خود ترنم سے سنائی، جو دیکھتے ہی دیکھتے پورے برصغیر کی زبان پر چڑھ گئی۔",
            storyEnglish = "Composed in 1904 for the journal Ittehad and first sung by Iqbal himself at Government College Lahore, 'Tarana-e-Hindi' quickly became one of the most celebrated anthems of the subcontinent."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_102",
            headlineUrdu = "تاریخی پس منظر: یورپ سے واپسی اور آفاقی ملّی شعور",
            yearAndPlaceUrdu = "۱۹۱۰ء • لاہور (یورپ سے واپسی کے بعد)",
            storyUrdu = "۱۹۰۵ء تا ۱۹۰۸ء کے قیامِ یورپ کے دوران تنگ نظر جغرافیائی قوم پرستی کے تباہ کن اثرات دیکھنے کے بعد، اقبالؒ نے ۱۹۱۰ء میں 'ترانۂ ملّی' تخلیق کیا اور واضح کیا کہ ایمان و اخوت کسی ایک خطے کی سرحدوں میں قید نہیں ہو سکتے۔",
            storyEnglish = "After witnessing narrow territorial nationalism in Europe (1905–1908), Iqbal composed 'Tarana-e-Milli' around 1910 to articulate a universal spiritual brotherhood transcending geography."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_106",
            headlineUrdu = "تاریخی پس منظر: انجمن حمایتِ اسلام کا یادگار جلسہ (۱۹۱۱ء)",
            yearAndPlaceUrdu = "اپریل ۱۹۱۱ء • اسلامیہ کالج لاہور",
            storyUrdu = "اپریل ۱۹۱۱ء میں انجمن حمایتِ اسلام لاہور کے سالانہ اجلاس میں، جب طرابلس اور بلقان کے بحرانوں سے عالمِ اسلام بے چین تھا، اقبالؒ نے عین جلسہ گاہ میں 'شکوہ' پڑھ کر سنایا۔ اس کی بے باک عقیدت پر روایت پرست حلقوں میں شدید بحث چھڑ گئی جس کا جواب اقبالؒ نے دو برس بعد 'جوابِ شکوہ' میں دیا۔",
            storyEnglish = "Delivered at the April 1911 session of Anjuman-e-Himayat-e-Islam in Lahore during crises across the Muslim world, 'Shikwa' sparked fierce debate for its bold intimacy with God—leading Iqbal to compose 'Jawab-e-Shikwa' two years later."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_117",
            headlineUrdu = "تاریخی پس منظر: فروری ۱۹۱۲ء کا پرجوش منظر",
            yearAndPlaceUrdu = "فروری ۱۹۱۲ء • لاہور",
            storyUrdu = "فروری ۱۹۱۲ء میں لکھی گئی نظم 'شمع اور شاعر' میں علامہ اقبالؒ نے جنگِ بلقان و طرابلس کے سیاق میں ملت کو بیدار کرنے کے لیے شاعر اور شمع کا وہ لازوال مکالمہ باندھا جو بانگِ درا کی فکری چوٹی سمجھا جاتا ہے۔",
            storyEnglish = "Written in February 1912 amidst the Balkan and Tripolitanian upheavals, 'Shama aur Shair' captures an intense midnight dialogue between the candle and the poet as an awakening call."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_121",
            headlineUrdu = "تاریخی پس منظر: موچی دروازہ لاہور اور فنڈ ریزنگ جلسہ (۱۹۱۳ء)",
            yearAndPlaceUrdu = "۱۹۱۳ء • موچی دروازہ، لاہور",
            storyUrdu = "۱۹۱۳ء میں موچی دروازہ لاہور کے باہر بلغاریہ کے مظلوم و مجروح مسلمانوں کی امداد کے لیے ہونے والے عظیم الشان جلسے میں اقبالؒ نے 'جوابِ شکوہ' سنایا۔ جلسے کے فوراً بعد اس نظم کے مطبوعہ نسخے ہاتھوں ہاتھ فروخت کیے گئے اور حاصل ہونے والی خطیر رقم ترک مجاہدین و متاثرین کی امداد کے لیے بھیجی گئی۔",
            storyEnglish = "First recited in 1913 at a massive relief gathering outside Mochi Gate, Lahore to raise funds for war-affected Muslims in the Balkans. Printed copies sold out on the spot, raising substantial relief funds."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_129",
            headlineUrdu = "تاریخی پس منظر: جنگِ طرابلس کی عرب شہید بیٹی (۱۹۱۲ء)",
            yearAndPlaceUrdu = "۱۹۱۲ء • جنگِ طرابلس (لیبیا)",
            storyUrdu = "یہ مرثیہ لیبیا کی ایک چودہ سالہ عرب مجاہدہ بچی فاطمہ بنتِ عبداللہ کے نام ہے جو ۱۹۱۲ء میں اطالوی حملہ آوروں کے خلاف جنگِ طرابلس کے محاذ پر زخمی مجاہدین کو مشکیزے سے پانی پلاتے ہوئے شہید ہو گئیں۔",
            storyEnglish = "An elegy for fourteen-year-old Fatima bint Abdullah, who was martyred in 1912 during the Italo-Turkish War in Tripoli while carrying water to wounded defenders on the front lines."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_140",
            headlineUrdu = "تاریخی پس منظر: والدہ محترمہ امام بی بی کا وصال (۱۹۱۴ء)",
            yearAndPlaceUrdu = "نومبر ۱۹۱۴ء • سیالکوٹ و لاہور",
            storyUrdu = "۹ نومبر ۱۹۱۴ء کو علامہ اقبالؒ کی شفیق والدہ محترمہ امام بی بی سیالکوٹ میں انتقال فرما گئیں۔ اپنی والدہ کی جدائی اور سیالکوٹ کی یادوں کے سوز میں اقبالؒ نے اردو ادب کا یہ عظیم ترین مرثیہ قلمبند فرمایا۔",
            storyEnglish = "Composed following the passing of Iqbal's deeply devout mother, Imam Bibi, in Sialkot on 9 November 1914, this elegy remains one of the most moving personal poems in Urdu literature."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_162",
            headlineUrdu = "تاریخی پس منظر: پہلی جنگِ عظیم کے بعد کی دنیا (۱۹۲۲ء)",
            yearAndPlaceUrdu = "اپریل ۱۹۲۲ء • انجمن حمایتِ اسلام، لاہور",
            storyUrdu = "اپریل ۱۹۲۲ء میں، جب پہلی جنگِ عظیم کے بعد خلافتِ عثمانیہ ٹوٹ رہی تھی اور استعماری طاقتیں مشرق پر قبضہ جما رہی تھیں، اقبالؒ نے دریائے راوی کے کنارے کی شام کے استعارے میں 'خضرِ راہ' تخلیق کی۔ انجمن کے جلسے میں اس کا ایک ایک شعر تاریخ کا آئینہ بن گیا۔",
            storyEnglish = "Presented in April 1922 at Anjuman-e-Himayat-e-Islam after World War I reshaped the Middle East, 'Khizr-e-Rah' begins on the quiet banks of the Ravi and unfolds into a searing meditation on empire, labor, and Muslim sovereignty."
        ),
        HistoricalPoemStory(
            poemId = "urdu_001_163",
            headlineUrdu = "تاریخی پس منظر: ترک آزادی اور طلوعِ سحر کا پیغام (۱۹۲۳ء)",
            yearAndPlaceUrdu = "۱۹۲۳ء • لاہور",
            storyUrdu = "۱۹۲۳ء میں ترکی کی جنگِ آزادی میں فتح اور مشرق میں بیداری کی نئی لہر کے موقع پر علامہ اقبالؒ نے 'طلوعِ اسلام' لکھی اور 'بانگِ درا' کے آخر میں اسے امید و تجدید کے منشور کے طور پر شامل فرمایا۔",
            storyEnglish = "Written in 1923 in celebration of Turkish resurgence and Eastern awakening, 'Tulu-e-Islam' closes Bang-e-Dra on a triumphant note of spiritual renewal."
        ),
        HistoricalPoemStory(
            poemId = "urdu_002_119",
            headlineUrdu = "تاریخی پس منظر: مسجدِ قرطبہ میں سات سو برس بعد پہلی اذان و نماز",
            yearAndPlaceUrdu = "۱۹۳۳ء • قرطبہ، اسپین",
            storyUrdu = "تیسری گول میز کانفرنس کے بعد ۱۹۳۳ء میں اقبالؒ اسپین تشریف لے گئے اور ہسپانوی حکومت سے خصوصی اجازت لے کر تقریباً سات صدیوں کے بعد مسجدِ قرطبہ کے اندر نماز ادا فرمائی۔ اس روح پرور لمحے کی دعا اور گریہ 'بالِ جبریل' میں 'دعا (مسجدِ قرطبہ میں لکھی گئی)' کی صورت محفوظ ہے۔",
            storyEnglish = "Returning from the 1932–33 Round Table Conference, Iqbal visited Spain and obtained special permission to pray inside the Great Mosque of Córdoba—nearly seven centuries after its fall—composing this heartfelt supplication on site."
        ),
        HistoricalPoemStory(
            poemId = "urdu_002_120",
            headlineUrdu = "تاریخی پس منظر: وادیِ گوادالکویور کے کنارے تخلیقِ شاہکار",
            yearAndPlaceUrdu = "۱۹۳۳ء • قرطبہ، اسپین",
            storyUrdu = "۱۹۳۳ء میں قرطبہ کی تاریخی عظیم الشان مسجد اور دریائے کبیر (Guadalquivir) کے مشاہدے نے اقبالؒ پر وہ وجد طاری کیا جس سے اردو شاعری کی عظیم ترین نظم 'مسجدِ قرطبہ' وجود میں آئی—جس میں وقت، فن، عشق اور تاریخِ انسانی کا عمیق فلسفہ بیان ہوا ہے۔",
            storyEnglish = "Inspired during Iqbal's 1933 visit to Córdoba and the banks of the Guadalquivir River, 'Masjid-e-Qartaba' is widely regarded as the pinnacle of Urdu philosophical poetry on time, art, and undying faith."
        ),
        HistoricalPoemStory(
            poemId = "urdu_002_127",
            headlineUrdu = "تاریخی پس منظر: فلسطین کی سرزمین پر تخلیق (۱۹۳۱ء)",
            yearAndPlaceUrdu = "۱۹۳۱ء • بیت المقدس و لاہور",
            storyUrdu = "'ذوق و شوق' کے ابتدائی اشعار علامہ اقبالؒ نے ۱۹۳۱ء میں فلسطین (بیت المقدس) کے تاریخی سفر اور موتمرِ عالمِ اسلامی کے موقع پر صحرائے عرب و قدس کی فضا میں رقم فرمائے تھے۔",
            storyEnglish = "The opening stanzas of 'Zauq-o-Shauq' were written in Palestine during Iqbal's 1931 journey to Jerusalem for the World Islamic Congress."
        ),
        HistoricalPoemStory(
            poemId = "urdu_002_137",
            headlineUrdu = "تاریخی پس منظر: وادیِ کشمیر کا تاریخی سفر (۱۹۳۱ء)",
            yearAndPlaceUrdu = "۱۹۳۱ء • نشاط باغ، کشمیر",
            storyUrdu = "۱۹۳۱ء میں جب اقبالؒ طویل عرصے بعد اپنے آبائی خطے کشمیر تشریف لے گئے تو نشاط باغ کی سرسبز وادیوں اور چشموں کو دیکھ کر 'ساقی نامہ' تخلیق فرمایا، جس میں فطرت کا حسن فلسفۂ حیات و خودی میں ڈھل گیا۔",
            storyEnglish = "Composed during Iqbal's memorable visit to his ancestral homeland Kashmir in 1931 amidst the gardens and springs of Nishat Bagh, weaving natural beauty into his philosophy of cosmic motion."
        ),
        HistoricalPoemStory(
            poemId = "persian_payam_mashregh_187",
            headlineUrdu = "تاریخی پس منظر: گوئٹے کے دیوانِ مغرب کے جواب میں تخلیقی مکالمہ",
            yearAndPlaceUrdu = "۱۹۲۳ء • پیامِ مشرق، لاہور",
            storyUrdu = "جرمن مفکر و شاعر گوئٹے (Goethe) کے 'مغربی مشرقی دیوان' کے جواب میں اقبالؒ نے ۱۹۲۳ء میں 'پیامِ مشرق' تصنیف کی۔ اسی مجموعے کا یہ مشہور مکالمہ انسان کی تخلیقی خلافت اور تسخیرِ کائنات کو عروج پر پہنچاتا ہے۔",
            storyEnglish = "Written in Payam-e-Mashriq (1923) as Iqbal's Persian response to Johann Wolfgang von Goethe's West-östlicher Divan, this dialogue celebrates human creativity as a sacred trust."
        )
    ).associateBy { it.poemId }

    fun getHistoricalStory(poemId: String): HistoricalPoemStory? = historicalStoriesById[poemId]

    /**
     * Khurram Ellahi Official-inspired deep, user-friendly conceptual encyclopedia
     * paired ONLY with unique, less-repeated couplets (no cliché overuse).
     */
    val conceptsLexicon: List<IqbalConceptEntry> = listOf(
        IqbalConceptEntry(
            id = "concept_khudi",
            termUrdu = "خودی",
            termEnglish = "Khudi (Self-Realization & Creative Agency)",
            subtitleUrdu = "اپنی باطنی حقیقت کی دریافت، عزتِ نفس اور امانتِ الٰہی کا شعور",
            overviewUrdu = "اقبالؒ کے نزدیک 'خودی' تکبر یا خود غرضی کا نام ہرگز نہیں، بلکہ یہ اس بات کا زندہ احساس ہے کہ کائنات میں انسان کی ہستی محض حادثہ نہیں بلکہ اللہ تعالیٰ کا نائب ہے۔ خودی تب مضبوط ہوتی ہے جب انسان اپنی خواہشات کو بلند مقصد کا پابند کرے، مشقت قبول کرے اور مادی خوف و لالچ سے آزاد ہو۔",
            overviewEnglish = "In Iqbal's thought, Khudi does not mean egoism or arrogance. It signifies awakened self-worth, moral agency, and conscious stewardship of divine trust—strengthened through purposeful desire, self-discipline, and fearless action.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم (خرم الٰہی اسلوبِ تشریح): خرم الٰہی اقبال کی خودی کو سمجھاتے ہوئے واضح کرتے ہیں کہ خودی دراصل 'اپنے اندر چھپے ہوئے انسانِ کامل کو بیدار کرنے' کا نام ہے۔ عام انسان خود کو جسم اور حالات کا قیدی سمجھ لیتا ہے، جبکہ صاحبِ خودی جانتا ہے کہ وہ خود ایک جہانِ معنی ہے اور اس کی تخلیقی نیت کائنات میں نئے رنگ بھر سکتی ہے۔",
            uniqueCoupletIds = listOf("001_016_005", "persian_asrar_khodi_003_v25", "persian_asrar_khodi_004_v9")
        ),
        IqbalConceptEntry(
            id = "concept_ishq",
            termUrdu = "عشق",
            termEnglish = "Ishq (Transformative Love & Direct Intuition)",
            subtitleUrdu = "بے خوف لگن، سوزِ یقین اور عقل کی رہبری کرنے والا وجدان",
            overviewUrdu = "اقبالؒ کی شاعری میں 'عشق' عام مجازی محبت سے بہت بلند ایک تخلیقی و ایمانی قوت ہے۔ عقل حساب کتاب کرتی ہے اور خطرات سے ڈرتی ہے، جبکہ عشق حق و صداقت کی خاطر بے خطر آگ میں کود پڑنے کا حوصلہ دیتا ہے اور خودی کو پائیداری بخشتا ہے۔",
            overviewEnglish = "For Iqbal, Ishq is cosmic, fearless devotion to Truth and Beauty. While calculative reason hesitates before risk, Ishq leaps forward, giving meaning to intellect and permanence to human selfhood.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: خرم الٰہی اس نکتے پر خاص زور دیتے ہیں کہ اقبالؒ عقل کے دشمن نہیں بلکہ 'بے عشق عقل' (بے روح منطق) پر تنقید کرتے ہیں۔ جب عقلِ سائنس کو عشقِ اخلاق و مقصد میسر آ جائے تو دنیا جنتِ تعمیر بنتی ہے، ورنہ محض عقل ایٹم بم اور استحصال پیدا کرتی ہے۔",
            uniqueCoupletIds = listOf("001_100_015", "001_151_006")
        ),
        IqbalConceptEntry(
            id = "concept_faqr",
            termUrdu = "فقر و استغنا",
            termEnglish = "Faqr (Sovereign Detachment & Moral Independence)",
            subtitleUrdu = "تاج و تخت سے بے نیازی اور صرف خالق کے سامنے جھکنے کی عظمت",
            overviewUrdu = "اقبالؒ کا 'فقر' رہبانیت یا تنگ دستی میں ہاتھ پھیلانے کا نام نہیں، بلکہ فقرِ غیور سے مراد وہ شاہانہ استغنا ہے جس میں انسان دنیا کی دولت، منصب اور ملوکیت کا محتاج نہیں رہتا۔ ایسا فقیر خود دار ہوتا ہے اور اس کے سامنے زمانے کی سلطنتیں ہیچ نظر آتی ہیں۔",
            overviewEnglish = "Iqbal's Faqr is never passive poverty or monastic withdrawal; it is spiritual sovereignty—possessing the world without letting the world possess your conscience.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: اقبالؒ بار بار 'فقرِ غیور' اور 'فقرِ کافرانہ' (بے عملی و گداگری) کا فرق بیان کرتے ہیں۔ حقیقی فقر انسان کو بادشاہوں کے دربار میں جھکنے نہیں دیتا بلکہ اسے تاریخ ساز جرأت عطا کرتا ہے۔",
            uniqueCoupletIds = listOf("003_160_002", "003_192_004", "persian_romooz_bikhodi_017_v31")
        ),
        IqbalConceptEntry(
            id = "concept_shaheen",
            termUrdu = "شاہین",
            termEnglish = "Shaheen (The Mountain Falcon of Youthful Idealism)",
            subtitleUrdu = "بلند پروازی، پاکبازی، خلوت پسندی اور شکارِ مردار سے پرہیز",
            overviewUrdu = "اقبالؒ نے بلبل اور طوطے جیسی روایتی تشبیہات چھوڑ کر نوجوانِ ملت کے لیے 'شاہین' کا استعارہ چنا۔ شاہین اپنا گھونسلا نہیں بناتا، مردار نہیں کھاتا، بلندیوں میں اڑتا ہے اور تیز نگاہ رکھتا ہے—جو خوددار اور متحرک نوجوان کی صفات ہیں۔",
            overviewEnglish = "Replacing passive nightingale tropes, Iqbal chose the mountain falcon (Shaheen) to symbolize youth: tireless flight, keen vision, refusal to scavenge, and freedom from attachment to comfort.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: خرم الٰہی کے بیان کے مطابق شاہین کی سب سے اہم علامتی صفت 'آشیانہ نہ بنانا' ہے—یعنی مومن کبھی ایک عیش و آرام کے دائرے (Comfort Zone) میں قید ہو کر اپنی پرواز نہیں بھولتا۔",
            uniqueCoupletIds = listOf("001_163_027", "002_010_004")
        ),
        IqbalConceptEntry(
            id = "concept_mard_e_momin",
            termUrdu = "مردِ مومن",
            termEnglish = "Mard-e-Momin (The Awakened Ideal Human)",
            subtitleUrdu = "نرمی و شجاعت، عبادت و جہادِ حیات اور کردارِ قرآنی کا جامع نمونہ",
            overviewUrdu = "مردِ مومن یا مردِ قلندر وہ مثالی شخصیت ہے جس میں موم کی نرمی اور فولاد کی صلابت بیک وقت جمع ہوں۔ وہ محفلِ دوستاں میں شبنم کی طرح نرم اور معرکۂ حق و باطل میں تلوار کی مانند کاٹ دار ہوتا ہے۔",
            overviewEnglish = "Mard-e-Momin embodies harmony between compassion and courage: gentle as morning dew among companions, yet unyielding as steel against injustice.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: اقبالؒ کا مردِ مومن آسمان سے اترا کوئی مافوق الفطرت دیوتا نہیں بلکہ یہی عام انسان ہے جب وہ یقینِ محکم، عملِ پیہم اور سحرگاہی کے سوز سے اپنے کردار کو تراش لے۔",
            uniqueCoupletIds = listOf("001_163_034", "002_028_004", "002_051_002")
        ),
        IqbalConceptEntry(
            id = "concept_bekhudi",
            termUrdu = "بے خودی اور ملت",
            termEnglish = "Bekhudi (Communal Harmony & Collective Purpose)",
            subtitleUrdu = "انفرادی خودی کا اجتماعی اخوت اور تمدنِ ملت میں جذب و ارتقا",
            overviewUrdu = "'اسرارِ خودی' میں فرد کی تعمیر کے بعد اقبالؒ نے 'رموزِ بے خودی' میں واضح کیا کہ فرد تنہا شاخِ بریدہ کی مانند ہے؛ اس کی خودی کا اصل کمال تب ظاہر ہوتا ہے جب وہ اپنی ذات کو ایک بااصول ملت اور انسانیت کی فلاح میں شامل کر دے۔",
            overviewEnglish = "Following Khudi (individual realization), Bekhudi balances the self within the ethical community (Millat), teaching that a solitary individual finds lasting immortality only by serving a shared moral civilization.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: جس طرح ایک موج سمندر سے کٹ جائے تو مٹ جاتی ہے مگر سمندر سے جڑ کر طوفانِ حیات بنتی ہے، اسی طرح فرد اور ملت کا باہمی ربط ہی تہذیب کو زندہ رکھتا ہے۔",
            uniqueCoupletIds = listOf("001_083_006", "001_117_053")
        ),
        IqbalConceptEntry(
            id = "concept_amal_paiham",
            termUrdu = "عملِ پیہم",
            termEnglish = "Amal-e-Paiham (Relentless Creative Action)",
            subtitleUrdu = "حرکت، تسخیرِ فطرت اور جمود سے مسلسل بغاوت کا قانونِ حیات",
            overviewUrdu = "فلسفۂ اقبال میں موت کا اصل نام سانس رکنا نہیں بلکہ جمود اور ٹھہراؤ ہے۔ زندگی کی بقا صرف مسلسل حرکت، نئی منزلوں کی جستجو اور اپنے ہاتھوں سے اپنی تقدیر تراشنے میں مضمر ہے۔",
            overviewEnglish = "In Iqbal's universe, stagnation is death and motion is life. Every plateau is merely a basecamp for the next ascent.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: اقبالؒ مایوسی اور تقدیر پرستی کے اس غلط تصور پر ضرب لگاتے ہیں جو کاہلی کا بہانہ بن جائے—عمل کی تپش ہی انسان کو راکھ سے ستارہ بناتی ہے۔",
            uniqueCoupletIds = listOf("001_076_006", "001_166_007", "003_031_002")
        ),
        IqbalConceptEntry(
            id = "concept_ijtihad",
            termUrdu = "اجتہاد و تجدید",
            termEnglish = "Ijtihad (Dynamic Intellectual Renewal)",
            subtitleUrdu = "تقلیدِ جامد سے آزادی اور بدلتے زمانے کے تقاضوں کا قرآنی فہم",
            overviewUrdu = "اقبالؒ اندھی تقلید کے مقابلے میں 'اجتہاد' کو اسلام میں حرکت کا اصول قرار دیتے ہیں۔ ان کے نزدیک پرانے سانچوں میں قید رہنے کے بجائے علم و حکمت اور روحِ شریعت کی روشنی میں عصرِ حاضر کے نئے مسائل کا حل تلاش کرنا زندہ قوموں کی علامت ہے۔",
            overviewEnglish = "Iqbal called Ijtihad 'the principle of movement in the structure of Islam'—warning against blind imitation and urging creative, faithful engagement with modern science and history.",
            khurramEllahiPerspectiveUrdu = "فکری تفہیم: جب اقبالؒ نئے دور کے نئے تقاضوں پر غور کرتے ہیں تو ان کا پیغام یہ ہوتا ہے کہ اصولِ حق ابدی ہیں مگر ان کا علمی و عملی اطلاق ہر زمانے میں تازہ فکر کا متقاضی ہے۔",
            uniqueCoupletIds = listOf("001_109_011")
        )
    )

    /**
     * Verified YouTube links preferring AadhiBaat (priority = 1) over MukammalBaat (priority = 2).
     * Never invents video IDs or YouTube search fallback URLs.
     */
    private val verifiedYoutubeLinksByPoemId: Map<String, List<VerifiedYoutubeLink>> = listOf(
        VerifiedYoutubeLink(
            poemId = "urdu_001_106",
            videoId = "tdyQR5U4yCA",
            channelLabel = "AadhiBaat",
            priority = 1
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_001_121",
            videoId = "6q2YiJxKrNY",
            channelLabel = "MukammalBaat",
            priority = 2
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_002_120",
            videoId = "2D9MRSVdWF4",
            channelLabel = "AadhiBaat",
            priority = 1
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_002_137",
            videoId = "nDH_wZitNSo",
            channelLabel = "AadhiBaat",
            priority = 1
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_001_163",
            videoId = "QxneA8rnoNE",
            channelLabel = "AadhiBaat",
            priority = 1
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_001_162",
            videoId = "CdguREe_ECw",
            channelLabel = "AadhiBaat",
            priority = 1
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_002_127",
            videoId = "VLKgNUGEBuE",
            channelLabel = "AadhiBaat",
            priority = 1
        ),
        VerifiedYoutubeLink(
            poemId = "urdu_001_034",
            videoId = "DAvHHaELE8w",
            channelLabel = "AadhiBaat",
            priority = 1
        )
    ).groupBy { it.poemId }

    fun getVerifiedYoutubeLink(poemId: String): VerifiedYoutubeLink? =
        verifiedYoutubeLinksByPoemId[poemId]?.minByOrNull { it.priority }

    /**
     * Generates a single contemplative closing reflection question ("اختتامی سوالِ فکر")
     * tailored to the poem's category & spirit. Answers save into ذاتی تاثر.
     */
    fun getClosingReflectionQuestion(poem: Poem): String {
        return when (poem.id) {
            "urdu_001_106" -> "اس نظم کے کس شعر میں آپ کو ملت کے ماضی و حال کا سب سے گہرا شکوہ محسوس ہوا، اور کیوں؟"
            "urdu_001_121" -> "جوابِ شکوہ کا کون سا پیغام آج کی نسل کے لیے سب سے زیادہ فوری اہمیت رکھتا ہے؟"
            "urdu_002_120" -> "مسجدِ قرطبہ کے مطالعے کے بعد آپ کے نزدیک انسانی عمل اور وقت کے درمیان کیا تعلق ابھرتا ہے؟"
            "urdu_002_137" -> "ساقی نامہ کے کس مصرعے نے آپ کے اندر زندگی اور حرکت کا نیا جذبہ بیدار کیا؟"
            "urdu_001_140" -> "اپنی والدہ یا کسی عزیز بزرگ کی کون سی دعا و یاد اس مرثیے کو پڑھتے ہوئے آپ کے دل میں جاگی؟"
            else -> when (poem.category.name) {
                "KHUDI" -> "اس کلام کا کون سا خیال آپ کی اپنی 'خودی' اور روزمرہ کردار کی تعمیر کے لیے مشعلِ راہ بن سکتا ہے؟"
                "ISHQ" -> "اس نظم یا غزل میں عقل اور عشق کے درمیان کیا لطیف ربط یا فرق آپ کے دل کو چھو گیا؟"
                "UMMAH" -> "امت اور معاشرے کی بیداری کے لیے اس کلام سے آپ کو کیا سب سے اہم فکری پیغام ملا؟"
                "YOUTH" -> "شاہین کی صفتِ بلند پروازی میں سے کون سی ایک خوبی آپ آج اپنی زندگی میں اپنانا چاہیں گے؟"
                "DUA" -> "اس مناجات یا دعا کا کون سا جملہ آپ کے اپنے قلبی احساسات کا سب سے قریب تر ترجمان لگا؟"
                else -> "اس کلام کو مکمل پڑھنے کے بعد آپ کے ذہن میں سب سے گہرا فکری نکتہ یا سوال کیا ابھرا؟"
            }
        }
    }
}
