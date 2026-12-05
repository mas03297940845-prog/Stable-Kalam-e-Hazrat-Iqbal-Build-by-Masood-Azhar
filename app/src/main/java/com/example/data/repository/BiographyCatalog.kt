package com.example.data.repository

import com.example.model.BibliographyWork
import com.example.model.BioPlacePin
import com.example.model.BioTheme
import com.example.model.BiographyEvent
import com.example.model.BiographyHighlight
import com.example.model.BiographyPerson
import com.example.model.BiographySection
import java.util.Calendar

data class TodayBioSnapshot(
    val event: BiographyEvent,
    val isExactDayMatch: Boolean
)

object BiographyCatalog {

    val events: List<BiographyEvent> = BiographyArchiveData.events
    val people: List<BiographyPerson> = BiographyArchiveData.people
    val places: List<BioPlacePin> = BiographyArchiveData.places
    val works: List<BibliographyWork> = BiographyArchiveData.works

    val sections: List<BiographySection> = listOf(
        BiographySection(
            id = "bio_ch1_sialkot",
            order = 1,
            period = "۱۸۷۷ء – ۱۸۹۵ء  |  1877 – 1895",
            yearStart = 1877,
            titleUrdu = "نسب، ولادت اور سیالکوٹ کا عہدِ طفلی",
            titleEnglish = "Ancestry & Childhood, Sialkot (1877–1895)",
            bodyUrdu = "علامہ محمد اقبالؒ کے آباؤ اجداد کا تعلق کشمیر کے ایک برہمن (سپرو) خاندان سے تھا جنہوں نے کئی نسلیں قبل اسلام قبول کر کے پنجاب کے شہر سیالکوٹ میں سکونت اختیار کی۔ آپ کے والد شیخ نور محمد ایک متقی، صاحبِ دل اور صوفی منش بزرگ تھے جبکہ والدہ امام بی بی اپنی دیانت، شفقت اور عبادت گزاری کے لیے معروف تھیں۔\n\nآپ کی ولادت سیالکوٹ میں ۹ نومبر ۱۸۷۷ء کو ہوئی (بعض سوانحی تحریروں میں ۳ نومبر ۱۸۷۷ء کی روایت کا بھی ذکر ملتا ہے؛ حتمی تقابل 'زندہ رود' کے فراہم کردہ متن سے باقی ہے)۔ محلے کی مسجد و مکتب میں قرآنِ مجید کی ابتدائی تعلیم کے بعد آپ نے اسکاچ مشن اسکول اور اسکاچ مشن کالج (سیالکوٹ) میں داخلہ لیا، جہاں شمس العلماء مولانا سید میر حسن نے آپ کے دل میں عربی، فارسی اور اسلامی ادبیات کا گہرا ذوق بیدار کیا۔\n\nسیالکوٹ ہی کے زمانۂ طالب علمی میں ابتدائی شعر گوئی کا آغاز ہوا، نواب مرزا داغ دہلوی سے اصلاحِ سخن کے لیے خط و کتابت کا ذکر ملتا ہے، اور کم عمری میں پہلی شادی کا تذکرہ بھی سوانح میں آتا ہے جن کی دقیق تفصیلات 'زندہ رود' سے تصدیق کے لیے زیرِ نظر رکھی گئی ہیں۔",
            bodyEnglish = "Allama Iqbal's ancestors belonged to a Kashmiri Pandit (Sapru) family who embraced Islam generations earlier and settled in Sialkot. His father, Sheikh Noor Muhammad, was revered for spiritual contemplation, and his mother, Imam Bibi, for gentle piety.\n\nIqbal was born in Sialkot on 9 November 1877 (with a recorded 3 November variant noted for archival cross-checking). After early Qur'anic instruction at the local mosque, he studied at Scotch Mission School and College under Maulana Syed Mir Hasan, who shaped his mastery of Arabic and Persian. Early verses, correspondence with Daagh Dehlvi, and his youthful marriage are recorded with exact particulars flagged for verification against supplied Zinda Rud text.",
            highlights = listOf(
                BiographyHighlight("تاریخِ ولادت", "۹ نومبر ۱۸۷۷ء (متبادل روایت: ۳ نومبر)", "Birth: 9 Nov 1877 (3 Nov variant noted)"),
                BiographyHighlight("والدین", "شیخ نور محمد و امام بی بی (سیالکوٹ)", "Parents: Sheikh Noor Muhammad & Imam Bibi"),
                BiographyHighlight("مرشد و استاد", "مولانا سید میر حسن (اسکاچ مشن کالج)", "Mentor: Maulana Syed Mir Hasan")
            ),
            linkedBookUrdu = "بانگِ درا",
            themes = setOf(BioTheme.FAMILY, BioTheme.EDUCATION, BioTheme.POETRY),
            sources = listOf(BiographySourceRefs.zindaRud, BiographySourceRefs.biographyCompiled),
            needsReview = true
        ),
        BiographySection(
            id = "bio_ch2_gc_lahore",
            order = 2,
            period = "۱۸۹۵ء – ۱۹۰۵ء  |  1895 – 1905",
            yearStart = 1895,
            titleUrdu = "گورنمنٹ کالج لاہور، تدریس اور ابتدائی شہرت",
            titleEnglish = "Government College Lahore (1895–1905)",
            bodyUrdu = "۱۸۹۵ء میں اقبالؒ اعلیٰ تعلیم کے لیے لاہور تشریف لائے اور گورنمنٹ کالج لاہور میں داخلہ لیا۔ ۱۸۹۷ء میں بی اے اور ۱۸۹۹ء میں فلسفے میں ایم اے کی ڈگری ممتاز اعزاز کے ساتھ حاصل کی۔ یہاں پروفیسر سر تھامس واکر آرنلڈ نے آپ کی علمی صلاحیتوں کو سراہا اور آپ کو جدید مغربی فلسفے سے متعارف کرایا۔\n\nتعلیم کی تکمیل کے بعد آپ نے اورینٹل کالج اور گورنمنٹ کالج لاہور میں عربی، فلسفہ اور انگریزی کی تدریس انجام دی اور ۱۹۰۳ء میں معاشیات پر اردو کی اولین کتب میں سے ایک 'علم الاقتصاد' تصنیف کی۔ اسی زمانے میں انجمن حمایتِ اسلام لاہور کے سالانہ جلسوں میں 'نالۂ یتیم' (روایتی سن ۱۸۹۹ء) اور دیگر قومی نظمیں پڑھ کر آپ نے ملک گیر مقبولیت پائی۔ اس دور کی مشہور نظمیں جیسے 'ہمالہ' اور 'ترانۂ ہندی' بعد ازاں 'بانگِ درا' کے پہلے حصے میں شامل ہوئیں (نظموں کی دقیق تاریخِ تصنیف مستند حواشی سے مزید تصدیق کے لیے نشان زد ہے)۔",
            bodyEnglish = "Moving to Lahore in 1895, Iqbal studied at Government College, earning his B.A. (1897) and M.A. in Philosophy (1899). Sir Thomas Arnold became his key intellectual mentor there. Iqbal subsequently taught at Oriental College and Government College Lahore and published Ilm-ul-Iqtisad (1903).\n\nHe rose to public acclaim reciting at Anjuman-e-Himayat-e-Islam gatherings (including Nala-e-Yateem) and composing early poems such as Himala and Tarana-e-Hindi later gathered in Bang-e-Dra Part I (exact composition dates marked for cross-check).",
            highlights = listOf(
                BiographyHighlight("تعلیم", "بی اے (۱۸۹۷ء) اور ایم اے فلسفہ (۱۸۹۹ء)", "B.A. (1897) & M.A. Philosophy (1899)"),
                BiographyHighlight("مغربی استاد", "پروفیسر سر تھامس واکر آرنلڈ", "Mentored by Sir Thomas Arnold"),
                BiographyHighlight("ابتدائی کلام", "انجمن کے جلسے، ہمالہ، ترانۂ ہندی و علم الاقتصاد", "Anjuman recitations & Ilm-ul-Iqtisad (1903)")
            ),
            linkedBookUrdu = "بانگِ درا",
            themes = setOf(BioTheme.EDUCATION, BioTheme.POETRY),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.biographyCompiled, BiographySourceRefs.zindaRud),
            needsReview = true,
            linkedPoemIds = listOf("urdu_001_001", "urdu_001_039")
        ),
        BiographySection(
            id = "bio_ch3_europe",
            order = 3,
            period = "۱۹۰۵ء – ۱۹۰۸ء  |  1905 – 1908",
            yearStart = 1905,
            titleUrdu = "سفرِ یورپ: کیمبرج، لنکنز ان اور میونخ",
            titleEnglish = "Europe: Cambridge, London & Munich (1905–1908)",
            bodyUrdu = "۱۹۰۵ء میں اقبالؒ اعلیٰ تعلیم کے لیے انگلستان روانہ ہوئے اور ٹرینٹی کالج، کیمبرج یونیورسٹی میں فلسفہ و اخلاقیات کا مطالعہ کیا، جہاں پروفیسر میک ٹیگرٹ سمیت ممتاز مفکرین کے حلقے سے آپ کے علمی مباحث ہوئے۔ اس دوران پروفیسر آرنلڈ کی علمی رہنمائی اور لندن میں آپ کے فکری لیکچرز کا سلسلہ بھی جاری رہا۔\n\nلندن کی معروف درسگاہ لنکنز ان (Lincoln's Inn) سے آپ نے قانون کی تعلیم مکمل کی اور جولائی ۱۹۰۸ء میں بیرسٹر ایٹ لاء بنے۔ جرمنی میں ہائیڈل برگ کے علمی قیام کے بعد میونخ یونیورسٹی میں 'ایران میں مابعدالطبیعیات کا ارتقا' (The Development of Metaphysics in Persia) کے عنوان سے تحقیقی مقالہ پیش کر کے پی ایچ ڈی کی سند حاصل کی (نگرانِ تحقیق و دقیق تاریخ کی توثیق زیرِ نظر ہے)۔ یورپ کے مشاہدات نے آپ کی شاعری کو قومی دائرے سے نکال کر عالمگیر انسانی و اسلامی آفاق عطا کیے، جس کا عکس 'بانگِ درا' کے دوسرے حصے میں نمایاں ہے۔",
            bodyEnglish = "In 1905 Iqbal sailed to England, studying philosophy at Trinity College, Cambridge (engaging with McTaggart and contemporary thinkers) while qualifying as a Barrister at Lincoln's Inn (1908). He also researched in Germany, earning a Ph.D. at Munich for 'The Development of Metaphysics in Persia' (supervisor verification noted for review).\n\nSupported by Thomas Arnold and delivering lectures in London, Iqbal witnessed European modernity firsthand—deepening his critique of materialism as reflected in Bang-e-Dra Part II.",
            highlights = listOf(
                BiographyHighlight("کیمبرج و لندن", "ٹرینٹی کالج، لندن لیکچرز و لنکنز ان (بیرسٹر ۱۹۰۸ء)", "Trinity College Cambridge & Lincoln's Inn Bar (1908)"),
                BiographyHighlight("میونخ پی ایچ ڈی", "مقالہ: فلسفۂ عجم / میٹافزکس ان پرشیا (۱۹۰۸ء)", "Munich Ph.D. Thesis (1908)"),
                BiographyHighlight("فکری ارتقا", "بانگِ درا حصہ دوم اور آفاقی پیام", "Poetic shift in Bang-e-Dra Part II")
            ),
            linkedBookUrdu = "بانگِ درا",
            themes = setOf(BioTheme.EDUCATION, BioTheme.TRAVEL, BioTheme.PHILOSOPHY),
            sources = listOf(BiographySourceRefs.metaphysicsPersia, BiographySourceRefs.zindaRud, BiographySourceRefs.biographyCompiled),
            needsReview = true,
            linkedPoemIds = listOf("urdu_001_049")
        ),
        BiographySection(
            id = "bio_ch4_return_lahore",
            order = 4,
            period = "۱۹۰۸ء – ۱۹۲۰ء  |  1908 – 1920",
            yearStart = 1908,
            titleUrdu = "لاہور واپسی اور مفکر شاعر کا ظہور",
            titleEnglish = "Return to Lahore & the Poet-Thinker (1908–1920)",
            bodyUrdu = "۱۹۰۸ء میں لاہور واپسی پر علامہ اقبالؒ نے لاہور ہائی کورٹ میں وکالت کے ساتھ ساتھ تدریس اور انجمن حمایتِ اسلام کی خدمات کو جاری رکھا۔ اس دہائی میں والدہ محترمہ امام بی بی کی وفات سمیت ذاتی و خاندانی صدمات نے آپ کے قلب پر گہرا اثر چھوڑا (تاریخی تفصیلات 'زندہ رود' سے تقابل کے لیے نشان زد ہیں)۔\n\n۱۹۱۵ء میں آپ کی اولین فارسی مثنوی 'اسرارِ خودی' اور ۱۹۱۸ء میں 'رموزِ بے خودی' شائع ہوئی، جنہوں نے برصغیر اور عالمِ اسلام میں فکری انقلاب برپا کر دیا۔ اسرارِ خودی کی اشاعت کے بعد خواجہ حافظ شیرازی اور تصوف کی تعبیر پر ایک شدید علمی و ادبی بحث نے جنم لیا۔ ۱۹۲۰ء میں کیمبرج کے مستشرق پروفیسر آر اے نکلسن نے 'اسرارِ خودی' کا انگریزی ترجمہ شائع کیا، جس سے یورپ میں اقبالؒ کی فکر کا تعارف ہوا۔",
            bodyEnglish = "Returning to Lahore in 1908, Iqbal practiced law, taught, and remained active in the Anjuman while enduring personal family losses (details marked for Zinda Rud cross-check).\n\nHe published Asrar-e-Khudi (1915) and Rumuz-e-Bekhudi (1918), sparking both profound admiration and intense literary debate over Sufism and Hafiz. R. A. Nicholson's 1920 English translation introduced Iqbal's philosophy of Khudi to international readership.",
            highlights = listOf(
                BiographyHighlight("اہم تصانیف", "اسرارِ خودی (۱۹۱۵ء) و رموزِ بے خودی (۱۹۱۸ء)", "Asrar-e-Khudi (1915) & Rumuz-e-Bekhudi (1918)"),
                BiographyHighlight("فکری بحث", "تصوف اور حافظ شیرازی سے متعلق علمی مباحث", "Sufism & Hafiz literary debate (review flagged)"),
                BiographyHighlight("عالمی تعارف", "نکلسن کا انگریزی ترجمہ (۱۹۲۰ء)", "R. A. Nicholson English translation (1920)")
            ),
            linkedBookUrdu = "اسرارِ خودی",
            themes = setOf(BioTheme.PHILOSOPHY, BioTheme.POETRY, BioTheme.FAMILY),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.zindaRud),
            needsReview = true,
            linkedPoemIds = listOf("persian_asrar_khodi_001", "persian_romooz_bikhodi_001")
        ),
        BiographySection(
            id = "bio_ch5_ummah_world",
            order = 5,
            period = "۱۹۲۰ء – ۱۹۲۸ء  |  1920 – 1928",
            yearStart = 1920,
            titleUrdu = "شاعرِ ملت، عالمی پذیرائی اور عوامی کردار",
            titleEnglish = "Poet of the Ummah & the World (1920–1928)",
            bodyUrdu = "اس زمانے میں 'شکوہ' اور 'جوابِ شکوہ' کی تاریخ ساز مقبولیت سے لے کر ۱۹۲۴ء میں اولین اردو شعری مجموعے 'بانگِ درا' کی اشاعت تک اقبالؒ ملتِ اسلامیہ کی سب سے توانا آواز بن چکے تھے۔ ۱۹۲۳ء میں آپ کا عظیم فارسی مجموعہ 'پیامِ مشرق' شائع ہوا اور اسی سال ادبی و علمی خدمات پر آپ کو 'سر' (Knighthood) کا خطاب عطا ہوا۔\n\n۱۹۲۶ء میں آپ پنجاب لیجسلیٹو کونسل کے رکن منتخب ہوئے اور تعلیمی، زرعی و مالیاتی اصلاحات پر مدلل تقاریر کیں۔ ۱۹۲۷ء میں فارسی مجموعہ 'زبورِ عجم' منظرِ عام پر آیا۔ اسی دہائی میں آپ کے ہاں صاحبزادے جاوید اقبال اور صاحبزادی منیرہ بانو کی ولادت ہوئی (نظموں کی دقیق تاریخِ خواندگی، خطابِ سر اور کونسل کی تفصیلات مصدقہ سوانح سے مزید توثیق کے لیے نشان زد ہیں)۔",
            bodyEnglish = "From the enduring resonance of Shikwa and Jawab-e-Shikwa to the publication of Bang-e-Dra (1924), Iqbal emerged as the preeminent poetic voice of the Ummah. He published Payam-e-Mashriq (1923) and Zabur-e-Ajam (1927), received a Knighthood (1923), and was elected to the Punjab Legislative Council (1926).\n\nThis decade also brought the birth of his children Javid Iqbal and Muneera Bano (exact event dates marked for cross-check against Zinda Rud).",
            highlights = listOf(
                BiographyHighlight("کلیات کی تکمیل", "پیامِ مشرق (۱۹۲۳ء)، بانگِ درا (۱۹۲۴ء)، زبورِ عجم (۱۹۲۷ء)", "Payam (1923), Bang-e-Dra (1924), Zabur (1927)"),
                BiographyHighlight("اعزاز و سیاست", "خطابِ سر (۱۹۲۳ء) و پنجاب کونسل (۱۹۲۶ء)", "Knighthood (1923) & Punjab Legislative Council (1926)"),
                BiographyHighlight("خاندان", "جاوید اقبال و منیرہ بانو کی ولادت", "Birth of children Javid and Muneera")
            ),
            linkedBookUrdu = "پیامِ مشرق",
            themes = setOf(BioTheme.POETRY, BioTheme.POLITICS, BioTheme.FAMILY),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.zindaRud, BiographySourceRefs.zikrEIqbal),
            needsReview = true,
            linkedPoemIds = listOf("urdu_001_106", "urdu_001_121", "urdu_001_163", "persian_payam_mashregh_001", "persian_zaboor_ajam_001")
        ),
        BiographySection(
            id = "bio_ch6_madras_lectures",
            order = 6,
            period = "۱۹۲۸ء – ۱۹۳۰ء  |  1928 – 1930",
            yearStart = 1928,
            titleUrdu = "خطباتِ مدراس اور فلسفۂ تجدیدِ دینی",
            titleEnglish = "The Madras Lectures & Philosophy (1928–1930)",
            bodyUrdu = "۱۹۲۸ء سے ۱۹۳۰ء کے دوران علامہ اقبالؒ نے مدراس مسلم ایسوسی ایشن کی دعوت پر مدراس، حیدرآباد (دکن) اور علی گڑھ میں اسلامی فکر اور جدید سائنسی و فلسفیانہ علوم کے تعلق پر شہرۂ آفاق انگریزی خطبات دیے۔\n\nان خطبات کی کتابی اشاعت 'تجدیدِ فکریاتِ اسلام' (The Reconstruction of Religious Thought in Islam) کے نام سے ہوئی (۱۹۳۰ء لاہور ایڈیشن میں ۶ خطبات، اور ۱۹۳۴ء آکسفورڈ یونیورسٹی پریس ایڈیشن میں ساتواں خطبہ شامل ہوا؛ اشاعتی تفصیلات حوالہ جاتی اندراج میں محفوظ ہیں)۔ ساتوں خطبات کے موضوعات بالترتیب یہ ہیں:\n۱۔ علم اور مذہبی تجربہ (Knowledge and Religious Experience)\n۲۔ مذہبی تجربات کے بیانات کا فلسفیانہ امتحان (The Philosophical Test of the Revelations of Religious Experience)\n۳۔ ذاتِ الٰہی کا تصور اور دعا کا مفہوم (The Conception of God and the Meaning of Prayer)\n۴۔ انسانی خودی: اس کی آزادی اور دوام (The Human Ego — His Freedom and Immortality)\n۵۔ اسلامی ثقافت کی روح (The Spirit of Muslim Culture)\n۶۔ اسلام میں حرکت کا اصول یعنی اجتہاد (The Principle of Movement in the Structure of Islam)\n۷۔ کیا مذہب ممکن ہے؟ (Is Religion Possible?)",
            bodyEnglish = "Between 1928 and 1930, Iqbal delivered landmark English lectures in Madras, Hyderabad, and Aligarh, published as The Reconstruction of Religious Thought in Islam (six lectures in 1930; expanded to seven in the 1934 Oxford University Press edition).\n\nThe seven lectures are:\n1. Knowledge and Religious Experience\n2. The Philosophical Test of the Revelations of Religious Experience\n3. The Conception of God and the Meaning of Prayer\n4. The Human Ego — His Freedom and Immortality\n5. The Spirit of Muslim Culture\n6. The Principle of Movement in the Structure of Islam\n7. Is Religion Possible?",
            highlights = listOf(
                BiographyHighlight("مقاماتِ خطبات", "مدراس، حیدرآباد (دکن) اور علی گڑھ (۱۹۲۸ء–۱۹۳۰ء)", "Madras, Hyderabad & Aligarh Lecture Series"),
                BiographyHighlight("بنیادی تصنیف", "تجدیدِ فکریاتِ اسلام (۱۹۳۰ء / ۱۹۳۴ء)", "Reconstruction of Religious Thought in Islam"),
                BiographyHighlight("موضوعات", "سات مکمل علمی و فلسفیانہ خطبات", "All 7 lectures catalogued cleanly")
            ),
            themes = setOf(BioTheme.PHILOSOPHY, BioTheme.EDUCATION, BioTheme.TRAVEL),
            sources = listOf(BiographySourceRefs.reconstruction, BiographySourceRefs.biographyCompiled),
            needsReview = false
        ),
        BiographySection(
            id = "bio_ch7_allahabad_politics",
            order = 7,
            period = "۱۹۳۰ء – ۱۹۳۲ء  |  1930 – 1932",
            yearStart = 1930,
            titleUrdu = "خطبۂ الٰہ آباد، گول میز کانفرنسیں اور سیاسی بصیرت",
            titleEnglish = "Allahabad Address & Political Vision (1930–1932)",
            bodyUrdu = "آل انڈیا مسلم لیگ کے سالانہ اجلاس الٰہ آباد (دسمبر ۱۹۳۰ء) کی صدارت کرتے ہوئے علامہ اقبالؒ نے برصغیر کے شمال مغربی مسلم اکثریتی خطوں (پنجاب، سرحد، سندھ اور بلوچستان) پر مشتمل ایک متحدہ مسلم ریاست یا خودمختار وحدت کا تاریخی تصور پیش کیا۔ تذکروں میں خطبۂ صدارت کی تاریخ ۲۹ اور ۳۰ دسمبر ۱۹۳۰ء دونوں صورتوں میں نقل ہوتی ہے کیونکہ اجلاس ۲۹–۳۰ دسمبر کو منعقد ہوا۔\n\n۱۹۳۱ء اور ۱۹۳۲ء میں آپ نے لندن میں دوسری اور تیسری گول میز کانفرنسوں میں برصغیر کے مسلمانوں کی نمائندگی کی، اور ۱۹۳۱ء میں موتمر عالمِ اسلامی یروشلم میں شرکت کی۔ ۱۹۳۰ء کی دہائی میں قائداعظم محمد علی جناح اور دیگر زعماء کے ساتھ آپ کی خط و کتابت (خصوصاً مکاتیبِ اقبالؒ بنام جناح) برصغیر کی آئینی تاریخ کا اہم باب ہے (مکاتیب کے مستند متن کی شمولیت و تقابل زیرِ نظر ہے)۔",
            bodyEnglish = "Presiding over the All-India Muslim League session at Allahabad in December 1930 (dated 29 or 30 December across historical compilations), Iqbal articulated the vision of a consolidated Muslim polity in northwestern India.\n\nHe participated in the Second (1931) and Third (1932) Round Table Conferences in London and the 1931 Islamic Congress in Jerusalem. His documented 1930s correspondence with Quaid-e-Azam Jinnah and contemporaries remains foundational (Letters of Iqbal to Jinnah flagged for supplied-text verification).",
            highlights = listOf(
                BiographyHighlight("خطبۂ الٰہ آباد", "۲۹ / ۳۰ دسمبر ۱۹۳۰ء — تصورِ مملکتِ اسلامیہ", "Allahabad Address: 29 / 30 Dec 1930 (variant noted)"),
                BiographyHighlight("گول میز کانفرنسیں", "دوسری (۱۹۳۱ء) و تیسری (۱۹۳۲ء) کانفرنس، لندن", "Round Table Conferences (1931, 1932)"),
                BiographyHighlight("مکاتیبِ جناح", "۱۹۳۰ء کی دہائی کی تاریخی خط و کتابت", "Letters of Iqbal to Jinnah (1936–1937)")
            ),
            themes = setOf(BioTheme.POLITICS, BioTheme.TRAVEL),
            sources = listOf(BiographySourceRefs.lettersToJinnah, BiographySourceRefs.zindaRud, BiographySourceRefs.biographyCompiled),
            needsReview = true
        ),
        BiographySection(
            id = "bio_ch8_journeys_javidnama",
            order = 8,
            period = "۱۹۳۲ء – ۱۹۳۳ء  |  1932 – 1933",
            yearStart = 1932,
            titleUrdu = "اسفارِ قرطبہ و کابل اور جاوید نامہ کی تخلیق",
            titleEnglish = "Journeys and Javid Nama (1932–1933)",
            bodyUrdu = "۱۹۳۲ء میں علامہ اقبالؒ کی عظیم فارسی مثنوی 'جاوید نامہ' شائع ہوئی، جس میں آپ نے پیرِ رومی کی معیت میں قمر، عطارد، زہرہ، مریخ، مشتری، زحل اور ماورائے افلاک کا روحانی سفر بیان کیا اور مشرق و مغرب کے مفکرین سے مکالمہ کیا۔\n\nتیسری گول میز کانفرنس کے بعد ۱۹۳۳ء کے اوائل میں آپ نے اسپین کا سفر کیا اور جامع مسجدِ قرطبہ میں حاضری دی، جہاں 'مسجدِ قرطبہ' اور مشہور 'دعا' جیسی لازوال نظمیں وجود میں آئیں (اسپین کے سفر کی دقیق تاریخیں تقابل کے لیے نشان زد ہیں)۔ اسی سال ۱۹۳۳ء میں آپ نواب سر راس مسعود اور علامہ سید سلیمان ندوی کے ہمراہ تعلیمی مشاورت کے لیے افغانستان تشریف لے گئے، کابل میں بابر اور قندھار میں احمد شاہ ابدالی کے مزارات پر حاضری دی، جس کی روداد فارسی مثنوی 'مسافر' کی صورت میں محفوظ ہوئی۔",
            bodyEnglish = "In 1932 Iqbal published Javid Nama, depicting a celestial ascent with Maulana Rumi across planetary spheres. Following the London conferences, he travelled to Spain in early 1933—visiting the Great Mosque of Cordoba and composing Masjid-e-Qartaba (exact itinerary dates marked for cross-check).\n\nLater in 1933 he journeyed to Afghanistan alongside Sir Ross Masood and Syed Sulaiman Nadvi, visiting the tombs of Babur in Kabul and Ahmad Shah Abdali in Kandahar, memorialized in the mathnawi Musafir.",
            highlights = listOf(
                BiographyHighlight("جاوید نامہ (۱۹۳۲ء)", "پیرِ رومی کے ہمراہ افلاک کا روحانی سفر", "Javid Nama (1932): Celestial voyage with Rumi"),
                BiographyHighlight("اسپین (۱۹۳۳ء)", "جامع مسجدِ قرطبہ میں حاضری اور دعا", "Spain & Mosque of Cordoba (1933)"),
                BiographyHighlight("افغانستان (۱۹۳۳ء)", "راس مسعود و سلیمان ندوی کے ہمراہ سفرِ کابل و قندھار", "Afghanistan (1933) with Ross Masood & Nadvi")
            ),
            linkedBookUrdu = "جاوید نامہ",
            themes = setOf(BioTheme.TRAVEL, BioTheme.POETRY, BioTheme.PHILOSOPHY),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.zindaRud),
            needsReview = true,
            linkedPoemIds = listOf("persian_javidname_001", "urdu_002_120", "urdu_002_119", "persian_pas_che_bayad_kard_016")
        ),
        BiographySection(
            id = "bio_ch9_late_works",
            order = 9,
            period = "۱۹۳۴ء – ۱۹۳۸ء  |  1934 – 1938",
            yearStart = 1934,
            titleUrdu = "آخری تصانیف، جاوید منزل اور علالت کے سال",
            titleEnglish = "Late Works & Decline in Health (1934–1938)",
            bodyUrdu = "۱۹۳۴ء کے بعد شدید علالت اور گلے کی بیماری کے باعث اقبالؒ کی آواز متاثر ہوئی اور آپ کو عملی وکالت ترک کرنا پڑی۔ ۱۹۳۵ء میں اہلیہ سردار بیگم کے انتقال کے غم کے باوجود اور 'جاوید منزل' لاہور منتقلی کے بعد بھی آپ کا تخلیقی و فکری فیضان جاری رہا (جاوید منزل منتقلی کی دقیق تاریخ زیرِ تصدیق ہے)۔\n\nاسی دورِ علالت میں اردو و فارسی ادب کے بے مثال جواہر پارے منظرِ عام پر آئے: 'مسافر' (۱۹۳۴ء)، 'بالِ جبریل' (۱۹۳۵ء)، 'ضربِ کلیم' (۱۹۳۶ء)، 'پس چہ باید کرد اے اقوامِ شرق' (۱۹۳۶ء)، اور آپ کی وفات کے بعد شائع ہونے والی آخری کتاب 'ارمغانِ حجاز' (۱۹۳۸ء، اردو و فارسی حصے)۔",
            bodyEnglish = "From 1934 onward, throat illness forced Iqbal to retire from legal practice, and 1935 brought the grief of losing his wife Sardar Begum alongside the move to Javed Manzil (exact 1935 move details marked for verification).\n\nDespite physical decline, these final years yielded monumental works: Musafir (1934), Bal-e-Jibril (1935), Zarb-e-Kalim (1936), Pas Cheh Bayad Kard (1936), and the posthumous Armaghan-e-Hijaz (1938).",
            highlights = listOf(
                BiographyHighlight("آخری شاہکار", "مسافر، بالِ جبریل (۱۹۳۵ء)، ضربِ کلیم (۱۹۳۶ء)", "Musafir, Bal-e-Jibril (1935), Zarb-e-Kalim (1936)"),
                BiographyHighlight("پس چہ و ارمغان", "پس چہ باید کرد (۱۹۳۶ء) و ارمغانِ حجاز (۱۹۳۸ء)", "Pas Cheh Bayad Kard & Armaghan-e-Hijaz (1938)"),
                BiographyHighlight("قیام گاہ", "جاوید منزل، لاہور (۱۹۳۵ء منتقلی — زیرِ تصدیق)", "Move to Javed Manzil, Lahore (c. 1935)")
            ),
            linkedBookUrdu = "بالِ جبریل",
            themes = setOf(BioTheme.POETRY, BioTheme.FAMILY),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.zindaRud),
            needsReview = true,
            linkedPoemIds = listOf("urdu_002_137", "urdu_003_001", "persian_pas_che_bayad_kard_001")
        ),
        BiographySection(
            id = "bio_ch10_final_days",
            order = 10,
            period = "اپریل ۱۹۳۸ء  |  April 1938",
            yearStart = 1938,
            titleUrdu = "ایامِ آخر، وصال اور تدفین (۲۱ اپریل ۱۹۳۸ء)",
            titleEnglish = "Final Days & Death (April 1938)",
            bodyUrdu = "اپریل ۱۹۳۸ء میں علامہ اقبالؒ کی علالت شدت اختیار کر گئی۔ بالآخر ۲۱ اپریل ۱۹۳۸ء کو صبح کے وقت لاہور میں آپ کا وصال ہوا۔ برصغیر اور عالمِ اسلام میں گہرے رنج و غم کی لہر دوڑ گئی اور مختلف علمی و سیاسی شخصیات کی جانب سے تعزیتی پیغامات موصول ہوئے۔\n\nآپ کی نمازِ جنازہ لاہور کی تاریخی بادشاہی مسجد کے وسیع صحن میں ادا کی گئی اور مسجد کے پہلو میں حضوری باغ میں آپ کو سپردِ خاک کیا گیا۔ وفات کے دقیق ساعت، علاج معالجے اور معالجین کی جزئیات بغیر مصدقہ کتابی حوالے کے درج نہیں کی گئیں اور 'زندہ رود' و 'ذکرِ اقبال' کے فراہم کردہ متن سے تصدیق کے لیے محفوظ ہیں۔",
            bodyEnglish = "In April 1938 Iqbal's health critically deteriorated, and he passed away in Lahore early on the morning of 21 April 1938. Deep mourning and condolences poured in from scholars and leaders across the world.\n\nHis funeral prayer was offered at the Badshahi Mosque and he was buried in the adjacent courtyard of Hazuri Bagh. Exact clock time and clinical/physician records are deliberately marked needs_review until cross-checked against supplied Zinda Rud and Zikr-e-Iqbal texts.",
            highlights = listOf(
                BiographyHighlight("تاریخِ وصال", "۲۱ اپریل ۱۹۳۸ء (صبح، لاہور)", "Died: Morning of 21 April 1938, Lahore"),
                BiographyHighlight("جنازہ و مدفن", "بادشاہی مسجد اور حضوری باغ، لاہور", "Funeral at Badshahi Mosque; buried at Hazuri Bagh"),
                BiographyHighlight("سوانحی احتیاط", "علاج و دقیق وقت کی تفصیل مستند متن سے تصدیق کے لیے محفوظ", "Medical & exact-hour details flagged needs_review")
            ),
            linkedBookUrdu = "ارمغانِ حجاز (اردو)",
            themes = setOf(BioTheme.FAMILY),
            sources = listOf(BiographySourceRefs.zindaRud, BiographySourceRefs.zikrEIqbal),
            needsReview = true,
            linkedPoemIds = listOf("urdu_004_001", "persian_armaghan_hejaz_001")
        ),
        BiographySection(
            id = "bio_ch11_family",
            order = 11,
            period = "اہلِ خانہ و احباب  |  Family & Companions",
            yearStart = 1877,
            titleUrdu = "خاندان، اولاد اور تاعمر رفقائے حیات",
            titleEnglish = "Family & Personal Life",
            bodyUrdu = "علامہ اقبالؒ کے والد شیخ نور محمد اور والدہ امام بی بی کے علاوہ آپ کے بھائی شیخ عطا محمد اور دیگر بہن بھائی خاندانی روایت کا حصہ تھے۔ آپ کی ازدواجی زندگی میں کریم بی بی، سردار بیگم اور مختار بیگم شامل رہیں۔ آپ کی اولاد میں آفتاب اقبال، جسٹس (ر) ڈاکٹر جاوید اقبال اور صاحبزادی منیرہ بانو شامل ہیں۔\n\nآپ کے وفادار خادم علی بخش، قریبی رفیق چودھری محمد حسین، ممتاز طبیب و رہنما حکیم اجمل خان اور نواب سر راس مسعود جیسے مخلص احباب آپ کی نجی و علمی زندگی کا اہم سہارا رہے۔ خاندانی سنین، برادران اور رفقا کے متعلق دقیق تاریخی جزئیات کی مکمل تصدیق 'زندہ رود' کے فراہم کردہ متن سے مشروط رکھی گئی ہے۔",
            bodyEnglish = "Iqbal's immediate family included his parents Sheikh Noor Muhammad and Imam Bibi, elder brother Sheikh Atta Muhammad and siblings, his wives (Karim Bibi, Sardar Begum, Mukhtar Begum), and children Aftab Iqbal, Dr. Javid Iqbal, and Muneera Bano.\n\nDevoted lifelong attendant Ali Bakhsh and close companions Chaudhry Muhammad Hussain, Hakim Ajmal Khan, and Sir Ross Masood formed his inner circle. Detailed genealogical and personal particulars remain flagged for verification against Zinda Rud.",
            highlights = listOf(
                BiographyHighlight("والدین و برادران", "شیخ نور محمد، امام بی بی، شیخ عطا محمد و دیگر", "Parents & Siblings (Atta Muhammad etc.)"),
                BiographyHighlight("اولادِ اقبالؒ", "آفتاب اقبال، جاوید اقبال، منیرہ بانو", "Children: Aftab, Javid Iqbal, Muneera Bano"),
                BiographyHighlight("مخلص احباب", "علی بخش، چودھری محمد حسین، حکیم اجمل خان، راس مسعود", "Companions: Ali Bakhsh, Ch. M. Hussain, Ajmal Khan, Ross Masood")
            ),
            themes = setOf(BioTheme.FAMILY),
            sources = listOf(BiographySourceRefs.zindaRud, BiographySourceRefs.zikrEIqbal),
            needsReview = true
        ),
        BiographySection(
            id = "bio_ch12_influences",
            order = 12,
            period = "فکری روابط  |  Intellectual World",
            yearStart = 1899,
            titleUrdu = "اساتذہ، روحانی مرشد اور مشرق و مغرب کے اثرات",
            titleEnglish = "Teachers, Influences & Intellectual World",
            bodyUrdu = "اقبالؒ کا فکری کینوس مشرق و مغرب کی عظیم روایات کے تخلیقی مکالمے پر مبنی ہے: ابتدائی دور میں مولانا سید میر حسن نے عربی و فارسی ادبیات کی روح بیدار کی، اور گورنمنٹ کالج میں سر تھامس آرنلڈ نے تحقیقی منہج سکھایا۔ روحانی سطح پر مولانا جلال الدین رومیؒ کی 'مثنوی معنوی' اقبالؒ کی فکر کا سرچشمہ رہی، جبکہ اردو شاعری میں مرزا غالب کے فکری عمق کا گہرا احترام آپ کے کلام میں ملتا ہے۔\n\nمغربی فلسفہ و ادب میں گوئٹے کے تخلیقی تخیل کو 'پیامِ مشرق' میں خراجِ تحسین پیش کیا گیا، اور نطشے، برگساں، ہیگل اور میک ٹیگرٹ کے افکار کا تنقیدی و تحقیقی مطالعہ کیا گیا—جہاں اقبالؒ نے ان کے متحرک تصورات سے مکالمہ کیا اور الحاد یا جمود سے دوٹوک اختلاف بھی کیا۔ تمام براہِ راست اقتباسات کی شمولیت مستند نصوص کی فراہمی تک موقوف رکھی گئی ہے۔",
            bodyEnglish = "Iqbal's intellectual universe bridged East and West: Syed Mir Hasan shaped his classical foundations and Sir Thomas Arnold guided his modern philosophical method. Spiritually, Rumi's Mathnawi served as his lifelong beacon, alongside deep admiration for Mirza Ghalib.\n\nIn European thought, Iqbal engaged critically with Goethe, Nietzsche, Bergson, Hegel, and McTaggart—appreciating dynamism and willpower while rejecting materialism and unbelief. Verbatim comparative quotations remain withheld until verified from supplied primary texts.",
            highlights = listOf(
                BiographyHighlight("اساتذہ و مرشد", "مولانا سید میر حسن، تھامس آرنلڈ، پیرِ رومیؒ", "Mir Hasan, Arnold, Maulana Rumi (Mathnawi)"),
                BiographyHighlight("ادبی و فلسفیانہ مطالعہ", "غالب، گوئٹے، نطشے، برگساں، ہیگل، میک ٹیگرٹ", "Ghalib, Goethe, Nietzsche, Bergson, Hegel, McTaggart"),
                BiographyHighlight("منہجِ تحقیق", "مکالمہ اور تنقیدی اجتہاد (بلا جعلی اقتباس)", "Critical engagement without fabricated quotes")
            ),
            linkedBookUrdu = "پیامِ مشرق",
            themes = setOf(BioTheme.PHILOSOPHY, BioTheme.EDUCATION),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.reconstruction, BiographySourceRefs.zindaRud),
            needsReview = true,
            linkedPoemIds = listOf("persian_payam_mashregh_003")
        ),
        BiographySection(
            id = "bio_ch13_legacy",
            order = 13,
            period = "۱۹۳۸ء تا حال  |  1938 – Present",
            yearStart = 1938,
            titleUrdu = "عالمی ورثہ، ادارے اور خراجِ عقیدت",
            titleEnglish = "Legacy, Tributes & Institutions",
            bodyUrdu = "علامہ اقبالؒ کے وصال کے بعد آپ کے فکری و ادبی ورثے کے تحفظ اور اشاعت کے لیے پاکستان میں 'اقبال اکادمی پاکستان' (لاہور) قائم ہوئی اور آپ کی آخری رہائش گاہ 'جاوید منزل' کو قومی میوزیم کا درجہ دیا گیا۔ ہر سال ۹ نومبر کو 'یومِ اقبال' اور ۲۱ اپریل کو 'یومِ وفات' علمی مجالس، مشاعروں اور تحقیقی کانفرنسوں کے ساتھ منایا جاتا ہے۔\n\nآپ کی اردو، فارسی اور انگریزی تصانیف کے تراجم عربی، ترکی، جرمن، فرانسیسی، انگریزی اور دیگر عالمی زبانوں میں شائع ہوئے اور آج بھی برصغیر، مشرقِ وسطیٰ اور مغربی جامعات میں اقبالیات ایک مستقل علمی شعبہ ہے۔",
            bodyEnglish = "Following Iqbal's passing, institutions including Iqbal Academy Pakistan and the Javed Manzil Museum in Lahore were established to preserve his manuscripts and scholarship. Each year, Iqbal Day (9 November) and his anniversary (21 April) are commemorated globally.\n\nTranslated into Arabic, Turkish, Persian, German, French, and English, Iqbal's poetry and philosophical lectures continue to inspire academic research and ethical reflection worldwide.",
            highlights = listOf(
                BiographyHighlight("علمی ادارے", "اقبال اکادمی پاکستان اور جاوید منزل میوزیم", "Iqbal Academy Pakistan & Javed Manzil Museum"),
                BiographyHighlight("ایامِ اقبالؒ", "۹ نومبر (یومِ ولادت) و ۲۱ اپریل (یومِ وصال)", "Commemorated 9 November & 21 April"),
                BiographyHighlight("عالمی اثرات", "عربی، ترکی، جرمن و انگریزی تراجم و تحقیق", "Translated & studied internationally")
            ),
            themes = setOf(BioTheme.PHILOSOPHY, BioTheme.POETRY),
            sources = listOf(BiographySourceRefs.biographyCompiled, BiographySourceRefs.kulliyat),
            needsReview = false
        ),
        BiographySection(
            id = "bio_ch14_bibliography",
            order = 14,
            period = "۱۹۰۳ء – ۱۹۳۸ء  |  Complete Bibliography",
            yearStart = 1903,
            titleUrdu = "مکمل فہرستِ تصانیف (اردو، فارسی و نثری کتب)",
            titleEnglish = "Complete Bibliography",
            bodyUrdu = "علامہ محمد اقبالؒ کی مکمل شعری و نثری تصانیف درج ذیل ہیں؛ شعری کتب براہِ راست ایپ میں موجود کلیات سے منسلک ہیں:\n\n• اردو شعری مجموعے: بانگِ درا (۱۹۲۴ء)، بالِ جبریل (۱۹۳۵ء)، ضربِ کلیم (۱۹۳۶ء)، ارمغانِ حجاز — اردو حصہ (۱۹۳۸ء)۔\n• فارسی شعری تصانیف: اسرارِ خودی (۱۹۱۵ء)، رموزِ بے خودی (۱۹۱۸ء)، پیامِ مشرق (۱۹۲۳ء)، زبورِ عجم (۱۹۲۷ء)، جاوید نامہ (۱۹۳۲ء)، مسافر (۱۹۳۴ء)، پس چہ باید کرد اے اقوامِ شرق (۱۹۳۶ء)، ارمغانِ حجاز — فارسی حصہ (۱۹۳۸ء)۔\n• نثری و علمی کتب: علم الاقتصاد (۱۹۰۳ء)، فلسفۂ عجم (The Development of Metaphysics in Persia، ۱۹۰۸ء)، تجدیدِ فکریاتِ اسلام (The Reconstruction of Religious Thought in Islam، ۱۹۳۰ء/۱۹۳۴ء) اور مکاتیبِ اقبالؒ۔",
            bodyEnglish = "Allama Iqbal's complete bibliography of poetry and prose:\n\n• Urdu Verse: Bang-e-Dra (1924), Bal-e-Jibril (1935), Zarb-e-Kalim (1936), Armaghan-e-Hijaz Urdu section (1938).\n• Persian Verse: Asrar-e-Khudi (1915), Rumuz-e-Bekhudi (1918), Payam-e-Mashriq (1923), Zabur-e-Ajam (1927), Javid Nama (1932), Musafir (1934), Pas Cheh Bayad Kard (1936), Armaghan-e-Hijaz Persian section (1938).\n• Prose & Letters: Ilm-ul-Iqtisad (1903), The Development of Metaphysics in Persia (1908), The Reconstruction of Religious Thought in Islam (1930/1934), and collected letters.",
            highlights = listOf(
                BiographyHighlight("اردو کلیات", "۴ مکمل شعری مجموعے (۱۹۲۴ء–۱۹۳۸ء)", "4 Urdu Collections in bundled Kulliyat"),
                BiographyHighlight("فارسی کلیات", "۷/۸ فارسی کتب مع اردو و انگریزی ترجمہ", "Persian Collections bundled with Urdu/English"),
                BiographyHighlight("علمی نثر", "علم الاقتصاد، میونخ مقالہ، خطباتِ مدراس", "Ilm-ul-Iqtisad, Munich Thesis, Reconstruction")
            ),
            linkedBookUrdu = "ضربِ کلیم",
            themes = setOf(BioTheme.POETRY, BioTheme.PHILOSOPHY),
            sources = listOf(BiographySourceRefs.kulliyat, BiographySourceRefs.reconstruction, BiographySourceRefs.metaphysicsPersia),
            needsReview = false
        )
    )

    fun eventsForSection(sectionId: String): List<BiographyEvent> =
        events.filter { it.sectionId == sectionId }

    fun peopleForIds(ids: List<String>): List<BiographyPerson> =
        ids.mapNotNull { id -> people.firstOrNull { it.id == id } }

    fun eventsForPlace(place: BioPlacePin): List<BiographyEvent> =
        place.eventIds.mapNotNull { id -> events.firstOrNull { it.id == id } }

    /**
     * Returns an event matching today's calendar month & day if available;
     * otherwise returns a clearly flagged representative milestone selected deterministically by day-of-year.
     */
    fun getEventForDate(
        monthOneBased: Int,
        dayOfMonth: Int,
        dayOfYear: Int = 1
    ): TodayBioSnapshot {
        val exactMatch = events.firstOrNull { it.monthDay == (monthOneBased to dayOfMonth) }
        if (exactMatch != null) {
            return TodayBioSnapshot(event = exactMatch, isExactDayMatch = true)
        }
        val orderedMilestones = events.filter { it.linkedPoemIds.isNotEmpty() || it.datePrecision == com.example.model.DatePrecision.EXACT }
            .ifEmpty { events }
        val chosen = orderedMilestones[Math.floorMod(dayOfYear, orderedMilestones.size)]
        return TodayBioSnapshot(event = chosen, isExactDayMatch = false)
    }

    fun getTodayOrNearestMilestone(calendar: Calendar = Calendar.getInstance()): TodayBioSnapshot {
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return getEventForDate(month, day, dayOfYear)
    }
}
