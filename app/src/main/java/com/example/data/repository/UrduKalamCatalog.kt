package com.example.data.repository

import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.model.Verse

object UrduKalamCatalog {
    val poems: List<Poem> = listOf(
        Poem(
            id = "urdu_khudi_buland",
            language = KalamLanguage.URDU,
            category = KalamCategory.KHUDI,
            titleUrdu = "خودی کو کر بلند اتنا",
            titleEnglish = "Elevate Your Selfhood (Khudi)",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril (Gabriel's Wing)",
            year = "1935",
            meterOrForm = "غزل — بحرِ ہزج مثمن سالم",
            aboutUrdu = "یہ مشہورِ زمانہ غزل علامہ اقبال کے عظیم اردو مجموعے 'بالِ جبریل' (۱۹۳۵ء) میں شامل ہے۔ اس میں اقبال نے اپنے مرکزی فلسفے 'خودی' یعنی انسانی شخصیت کی معنوی بلندی، خود اعتمادی اور ارادے کی پختگی کو نہایت سادہ مگر پُراثر انداز میں بیان کیا ہے۔ علامہ کے نزدیک جب بندۂ مومن اپنی خودی کو عبودیت، عشق اور عملِ پیہم سے سنوار لیتا ہے تو وہ کائنات کی تقدیر میں شریک ہو جاتا ہے۔",
            aboutEnglish = "Published in Bal-e-Jibril (1935), this iconic ghazal distills Iqbal's core philosophy of Khudi (selfhood). He teaches that spiritual dignity, inner discipline, and purposeful action elevate humanity from passive fatalism to co-creators of destiny under Divine will.",
            verses = listOf(
                Verse(
                    id = "ukb_1",
                    poemId = "urdu_khudi_buland",
                    index = 1,
                    originalLines = listOf(
                        "خودی کو کر بلند اتنا کہ ہر تقدیر سے پہلے",
                        "خدا بندے سے خود پوچھے، بتا تیری رضا کیا ہے"
                    ),
                    englishTranslation = listOf(
                        "Elevate your selfhood so high that before every decree of fate,",
                        "God Himself asks His servant: 'Tell Me, what is your will?'"
                    )
                ),
                Verse(
                    id = "ukb_2",
                    poemId = "urdu_khudi_buland",
                    index = 2,
                    originalLines = listOf(
                        "مقامِ گفتگو کیا ہے اگر میں کیمیا گر ہوں",
                        "یہی سوزِ نفس ہے، اور میری کیمیا کیا ہے"
                    ),
                    englishTranslation = listOf(
                        "What need is there for words if I am an alchemist of the soul?",
                        "This burning passion within my breath—what else is my alchemy?"
                    )
                ),
                Verse(
                    id = "ukb_3",
                    poemId = "urdu_khudi_buland",
                    index = 3,
                    originalLines = listOf(
                        "نظر آئیں مجھے تقدیر کی گہرائیاں اس میں",
                        "نہ پوچھ اے ہمنشیں مجھ سے وہ چشمِ سرمہ سا کیا ہے"
                    ),
                    englishTranslation = listOf(
                        "Within it I beheld the deepest mysteries of destiny,",
                        "Ask me not, O companion, what lies in that kohl-lined gaze."
                    )
                ),
                Verse(
                    id = "ukb_4",
                    poemId = "urdu_khudi_buland",
                    index = 4,
                    originalLines = listOf(
                        "اگر ہوتا وہ مجذوبِ فرنگی اس زمانے میں",
                        "تو اقبال اس کو سمجھاتا مقامِ کبریا کیا ہے"
                    ),
                    englishTranslation = listOf(
                        "Had that ecstatic European thinker (Nietzsche) lived in this age,",
                        "Iqbal would have unveiled to him the true station of Divine Majesty."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_sitaron_se_aage",
            language = KalamLanguage.URDU,
            category = KalamCategory.YOUTH,
            titleUrdu = "ستاروں سے آگے جہاں اور بھی ہیں",
            titleEnglish = "Beyond the Stars Lie Other Worlds",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril (Gabriel's Wing)",
            year = "1935",
            meterOrForm = "غزل — بحرِ متقارب مثمن سالم",
            aboutUrdu = "'بالِ جبریل' کی یہ غزل نوجوانوں اور اہلِ شوق کے لیے حوصلہ، جستجو اور مسلسل پرواز کا پیغام ہے۔ علامہ اقبال انسان کو یاد دلاتے ہیں کہ دنیاوی کامیابیوں یا محدود سرحدوں پر قناعت نہ کرے؛ کیونکہ عشق و عمل کے امتحان ابھی باقی ہیں اور ستاروں سے آگے بھی لامحدود جہاں موجود ہیں۔",
            aboutEnglish = "A stirring ghazal from Bal-e-Jibril (1935) calling upon seekers and youth never to settle for stagnant comfort. Using the falcon (Shaheen) and endless cosmic horizons as symbols, Iqbal portrays life as perpetual spiritual and intellectual striving.",
            verses = listOf(
                Verse(
                    id = "usa_1",
                    poemId = "urdu_sitaron_se_aage",
                    index = 1,
                    originalLines = listOf(
                        "ستاروں سے آگے جہاں اور بھی ہیں",
                        "ابھی عشق کے امتحاں اور بھی ہیں"
                    ),
                    englishTranslation = listOf(
                        "Beyond the stars there are still other worlds,",
                        "Ahead lie yet more trials of love and devotion."
                    )
                ),
                Verse(
                    id = "usa_2",
                    poemId = "urdu_sitaron_se_aage",
                    index = 2,
                    originalLines = listOf(
                        "تہی زندگی سے نہیں یہ فضائیں",
                        "یہاں سینکڑوں کارواں اور بھی ہیں"
                    ),
                    englishTranslation = listOf(
                        "These vast expanses are not devoid of life,",
                        "Hundreds of other caravans are journeying here too."
                    )
                ),
                Verse(
                    id = "usa_3",
                    poemId = "urdu_sitaron_se_aage",
                    index = 3,
                    originalLines = listOf(
                        "قناعت نہ کر عالمِ رنگ و بو پر",
                        "چمن اور بھی، آشیاں اور بھی ہیں"
                    ),
                    englishTranslation = listOf(
                        "Do not rest content with this fleeting world of color and scent,",
                        "There are other gardens, and other nests awaiting you."
                    )
                ),
                Verse(
                    id = "usa_4",
                    poemId = "urdu_sitaron_se_aage",
                    index = 4,
                    originalLines = listOf(
                        "اگر کھو گیا اک نشیمن تو کیا غم",
                        "مقاماتِ آہ و فغاں اور بھی ہیں"
                    ),
                    englishTranslation = listOf(
                        "If one dwelling is lost, why grieve over it?",
                        "There are many higher stations of yearning and ascent."
                    )
                ),
                Verse(
                    id = "usa_5",
                    poemId = "urdu_sitaron_se_aage",
                    index = 5,
                    originalLines = listOf(
                        "تو شاہیں ہے، پرواز ہے کام تیرا",
                        "ترے سامنے آسماں اور بھی ہیں"
                    ),
                    englishTranslation = listOf(
                        "You are a falcon; soaring in flight is your true vocation,",
                        "Before you stretch countless skies yet to be crossed."
                    )
                ),
                Verse(
                    id = "usa_6",
                    poemId = "urdu_sitaron_se_aage",
                    index = 6,
                    originalLines = listOf(
                        "اسی روز و شب میں الجھ کر نہ رہ جا",
                        "کہ تیرے زمان و مکاں اور بھی ہیں"
                    ),
                    englishTranslation = listOf(
                        "Do not remain entangled within this mere cycle of days and nights,",
                        "For other realms of time and space belong to you."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_lab_pe_aati_hai_dua",
            language = KalamLanguage.URDU,
            category = KalamCategory.DUA,
            titleUrdu = "بچے کی دعا (لب پہ آتی ہے دعا)",
            titleEnglish = "A Child's Prayer (Lab Pe Aati Hai Dua)",
            bookUrdu = "بانگِ درا",
            bookEnglish = "Bang-e-Dra (The Call of the Marching Bell)",
            year = "1902 / 1924",
            meterOrForm = "نظم — بحرِ رمل مثمن مخبون محذوف",
            aboutUrdu = "یہ معصوم اور سدا بہار دعا علامہ اقبال نے ۱۹۰۲ء کے لگ بھگ بچوں کے لیے لکھی جو بعد ازاں 'بانگِ درا' (۱۹۲۴ء) میں شائع ہوئی۔ اس نظم میں انسانیت کی خدمت، علم سے محبت، غریبوں اور کمزوروں کی حمایت اور سچائی کے راستے پر چلنے کی پاکیزہ تمنا نہایت سادہ اردو میں بیان کی گئی ہے۔",
            aboutEnglish = "Composed around 1902 and collected in Bang-e-Dra (1924), this beloved prayer gives voice to a child's noble aspiration: to illuminate the world like a candle, serve the poor and suffering, love knowledge, and remain steadfast on the path of righteousness.",
            verses = listOf(
                Verse(
                    id = "ulpad_1",
                    poemId = "urdu_lab_pe_aati_hai_dua",
                    index = 1,
                    originalLines = listOf(
                        "لب پہ آتی ہے دعا بن کے تمنا میری",
                        "زندگی شمع کی صورت ہو خدایا میری"
                    ),
                    englishTranslation = listOf(
                        "My longing comes to my lips as a heartfelt prayer:",
                        "May my life, O Lord, shine forth like a candle's light."
                    )
                ),
                Verse(
                    id = "ulpad_2",
                    poemId = "urdu_lab_pe_aati_hai_dua",
                    index = 2,
                    originalLines = listOf(
                        "دور دنیا کا مرے دم سے اندھیرا ہو جائے",
                        "ہر جگہ میرے چمکنے سے اجالا ہو جائے"
                    ),
                    englishTranslation = listOf(
                        "Through my breath may the darkness of the world be dispelled,",
                        "And every corner grow bright with my radiance."
                    )
                ),
                Verse(
                    id = "ulpad_3",
                    poemId = "urdu_lab_pe_aati_hai_dua",
                    index = 3,
                    originalLines = listOf(
                        "ہو مرے دم سے یونہی میرے وطن کی زینت",
                        "جس طرح پھول سے ہوتی ہے چمن کی زینت"
                    ),
                    englishTranslation = listOf(
                        "May my homeland flourish and be adorned through me,",
                        "Just as a garden is graced by the blooming of a flower."
                    )
                ),
                Verse(
                    id = "ulpad_4",
                    poemId = "urdu_lab_pe_aati_hai_dua",
                    index = 4,
                    originalLines = listOf(
                        "زندگی ہو مری پروانے کی صورت یا رب",
                        "علم کی شمع سے ہو مجھ کو محبت یا رب"
                    ),
                    englishTranslation = listOf(
                        "May my life be like that of the devoted moth, O Lord,",
                        "Grant me ardent love for the flame of knowledge, O Lord."
                    )
                ),
                Verse(
                    id = "ulpad_5",
                    poemId = "urdu_lab_pe_aati_hai_dua",
                    index = 5,
                    originalLines = listOf(
                        "ہو مرا کام غریبوں کی حمایت کرنا",
                        "درد مندوں سے ضعیفوں سے محبت کرنا"
                    ),
                    englishTranslation = listOf(
                        "May my lifelong mission be to champion the poor,",
                        "And to love the afflicted, the elderly, and the weak."
                    )
                ),
                Verse(
                    id = "ulpad_6",
                    poemId = "urdu_lab_pe_aati_hai_dua",
                    index = 6,
                    originalLines = listOf(
                        "مرے اللہ! برائی سے بچانا مجھ کو",
                        "نیک جو راہ ہو اس رہ پہ چلانا مجھ کو"
                    ),
                    englishTranslation = listOf(
                        "My Allah, shield me from all evil and wrong,",
                        "And guide my steps upon the path that is virtuous and true."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_shaheen_nasheman",
            language = KalamLanguage.URDU,
            category = KalamCategory.YOUTH,
            titleUrdu = "نہیں تیرا نشیمن قصرِ سلطانی کے گنبد پر",
            titleEnglish = "Not on Royal Domes Is Your Nest",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril (Gabriel's Wing)",
            year = "1935",
            meterOrForm = "قطعه / رباعی نما نظم — بحرِ ہزج مثمن سالم",
            aboutUrdu = "'بالِ جبریل' کے اس مختصر مگر لازوال شعر میں اقبال نے 'شاہین' کے استعارے کو اپنی بلند ترین معنوی شکل دی ہے۔ شاہین اقتدار و جاہ کی عمارتوں میں قید نہیں ہوتا بلکہ آزاد پہاڑوں کی چٹانوں پر بسیرا کرتا ہے۔ یہ نوجوانانِ ملت کے لیے خودداری، آزادیِ فکر اور فقرِ غیور کا استعارہ ہے۔",
            aboutEnglish = "In this famous stanza from Bal-e-Jibril (1935), Iqbal employs his signature symbol of the Shaheen (mountain falcon) to remind believers that true nobility rejects gilded servitude in royal palaces in favor of austere freedom on lofty peaks.",
            verses = listOf(
                Verse(
                    id = "usn_1",
                    poemId = "urdu_shaheen_nasheman",
                    index = 1,
                    originalLines = listOf(
                        "نہیں تیرا نشیمن قصرِ سلطانی کے گنبد پر",
                        "تو شاہیں ہے، بسیرا کر پہاڑوں کی چٹانوں میں"
                    ),
                    englishTranslation = listOf(
                        "Your nest is not atop the domes of royal palaces;",
                        "You are a falcon—make your abode upon the crags of high mountains."
                    )
                ),
                Verse(
                    id = "usn_2",
                    poemId = "urdu_shaheen_nasheman",
                    index = 2,
                    originalLines = listOf(
                        "جھپٹنا، پلٹنا، پلٹ کر جھپٹنا",
                        "لہو گرم رکھنے کا ہے اک بہانہ"
                    ),
                    englishTranslation = listOf(
                        "Swooping down, turning back, and swooping once again—",
                        "This is merely a pretext to keep the blood warm and alive."
                    )
                ),
                Verse(
                    id = "usn_3",
                    poemId = "urdu_shaheen_nasheman",
                    index = 3,
                    originalLines = listOf(
                        "پرندوں کی دنیا کا درویش ہوں میں",
                        "کہ شاہیں بناتا نہیں آشیانہ"
                    ),
                    englishTranslation = listOf(
                        "I am the ascetic dervish among the realm of birds,",
                        "For the falcon never settles down to build a fixed nest."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_tulu_e_islam",
            language = KalamLanguage.URDU,
            category = KalamCategory.UMMAH,
            titleUrdu = "طلوعِ اسلام (منتخب اشعار)",
            titleEnglish = "The Dawn of Islam (Selected Verses)",
            bookUrdu = "بانگِ درا",
            bookEnglish = "Bang-e-Dra (The Call of the Marching Bell)",
            year = "1923",
            meterOrForm = "نظم — بحرِ ہزج مثمن سالم",
            aboutUrdu = "'طلوعِ اسلام' بانگِ درا کی آخری اور نہایت پُرامید نظم ہے جو ۱۹۲۳ء میں انجمن حمایتِ اسلام کے جلسے میں پڑھی گئی۔ پہلی جنگِ عظیم کے بعد مسلمانوں کی بیداری کے تناظر میں علامہ اقبال نے اس نظم میں صداقت، عدالت، شجاعت اور روحانی تجدید کا بلیغ پیغام دیا ہے۔",
            aboutEnglish = "Composed in 1923 as the culminating poem of Bang-e-Dra, Tulu-e-Islam heralds spiritual awakening after global turmoil. Iqbal calls for the renewal of truthfulness, justice, and courage as the timeless pillars of moral leadership.",
            verses = listOf(
                Verse(
                    id = "ute_1",
                    poemId = "urdu_tulu_e_islam",
                    index = 1,
                    originalLines = listOf(
                        "دلیلِ صبحِ روشن ہے ستاروں کی تنک تابی",
                        "افق سے آفتاب ابھرا، گیا دورِ گراں خوابی"
                    ),
                    englishTranslation = listOf(
                        "The fading glimmer of the stars heralds the bright dawn;",
                        "The sun has risen from the horizon—the age of heavy slumber is past."
                    )
                ),
                Verse(
                    id = "ute_2",
                    poemId = "urdu_tulu_e_islam",
                    index = 2,
                    originalLines = listOf(
                        "سبق پھر پڑھ صداقت کا، عدالت کا، شجاعت کا",
                        "لیا جائے گا تجھ سے کام دنیا کی امامت کا"
                    ),
                    englishTranslation = listOf(
                        "Learn once again the lesson of truth, of justice, and of courage;",
                        "For you shall be entrusted with the moral leadership of the world."
                    )
                ),
                Verse(
                    id = "ute_3",
                    poemId = "urdu_tulu_e_islam",
                    index = 3,
                    originalLines = listOf(
                        "نگہ بلند، سخن دلنواز، جاں پُرسوز",
                        "یہی ہے رختِ سفر میرِ کارواں کے لیے"
                    ),
                    englishTranslation = listOf(
                        "Lofty vision, gracious speech, and a passionately ardent soul—",
                        "This is the sole provision needed by the leader of the caravan."
                    )
                ),
                Verse(
                    id = "ute_4",
                    poemId = "urdu_tulu_e_islam",
                    index = 4,
                    originalLines = listOf(
                        "یقیں محکم، عمل پیہم، محبت فاتحِ عالم",
                        "جہادِ زندگانی میں ہیں یہ مردوں کی شمشیریں"
                    ),
                    englishTranslation = listOf(
                        "Unshakable faith, unceasing action, and love that conquers the world—",
                        "In the struggle of life, these are the swords of true souls."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_masjid_e_qurtuba",
            language = KalamLanguage.URDU,
            category = KalamCategory.ISHQ,
            titleUrdu = "مسجدِ قرطبہ (منتخب بند)",
            titleEnglish = "The Mosque of Cordoba (Selected Stanzas)",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril (Gabriel's Wing)",
            year = "1933 / 1935",
            meterOrForm = "نظم (ترکیب بند) — بحرِ رمل مثمن مخبون مقطوع",
            aboutUrdu = "یہ شاہکار نظم علامہ اقبال نے ۱۹۳۳ء میں اسپین کے شہر قرطبہ کی تاریخی جامع مسجد کی زیارت کے موقع پر لکھی اور اسے 'بالِ جبریل' میں شامل کیا۔ اس نظم میں وقت کے تسلسل، فنا و بقا، عشقِ حقیقی اور فنِ تعمیر میں ایمان کے جلوے پر گہرا فلسفیانہ غور و فکر کیا گیا ہے۔ اردو ادب میں اسے اقبال کی بلند ترین نظموں میں شمار کیا جاتا ہے۔",
            aboutEnglish = "Written in 1933 when Iqbal visited Spain's historic Great Mosque of Cordoba, this masterpiece in Bal-e-Jibril meditates on time, mortality, and how sincere Ishq (spiritual love) immortalizes human craftsmanship against the relentless tide of centuries.",
            verses = listOf(
                Verse(
                    id = "umq_1",
                    poemId = "urdu_masjid_e_qurtuba",
                    index = 1,
                    originalLines = listOf(
                        "سلسلۂ روز و شب، نقش گرِ حادثات",
                        "سلسلۂ روز و شب، اصلِ حیات و ممات"
                    ),
                    englishTranslation = listOf(
                        "The succession of day and night is the sculptor of all events;",
                        "The succession of day and night is the root of life and death."
                    )
                ),
                Verse(
                    id = "umq_2",
                    poemId = "urdu_masjid_e_qurtuba",
                    index = 2,
                    originalLines = listOf(
                        "تیرے شب و روز کی اور حقیقت ہے کیا",
                        "ایک زمانے کی رَو جس میں نہ دن ہے نہ رات"
                    ),
                    englishTranslation = listOf(
                        "What else is the reality behind your nights and days,",
                        "But a single stream of Time in which there is neither day nor night?"
                    )
                ),
                Verse(
                    id = "umq_3",
                    poemId = "urdu_masjid_e_qurtuba",
                    index = 3,
                    originalLines = listOf(
                        "موت کی تجدید سے ہے تجھ کو بقا کا دوام",
                        "عشق ہے اصلِ حیات، موت ہے اس پر حرام"
                    ),
                    englishTranslation = listOf(
                        "Your permanence endures beyond every passing renewal of decay;",
                        "Love (Ishq) is the very essence of life, upon which death is forbidden."
                    )
                ),
                Verse(
                    id = "umq_4",
                    poemId = "urdu_masjid_e_qurtuba",
                    index = 4,
                    originalLines = listOf(
                        "اے حرمِ قرطبہ! عشق سے تیرا وجود",
                        "عشق سراپا دوام جس میں نہیں رفت و بود"
                    ),
                    englishTranslation = listOf(
                        "O Sanctuary of Cordoba! From Love springs your very existence—",
                        "Love that is wholly eternal, untouched by coming or passing away."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_haqiqat_e_muntazar",
            language = KalamLanguage.URDU,
            category = KalamCategory.ISHQ,
            titleUrdu = "کبھی اے حقیقتِ منتظر نظر آ لباسِ مجاز میں",
            titleEnglish = "O Awaited Truth, Appear in Form",
            bookUrdu = "بانگِ درا",
            bookEnglish = "Bang-e-Dra (The Call of the Marching Bell)",
            year = "1924",
            meterOrForm = "غزل — بحرِ کامل مثمن سالم",
            aboutUrdu = "'بانگِ درا' کی یہ وجدانی غزل انسان کے باطنی اضطراب، تجلیِ حق کی تڑپ اور عقل و عشق کے فرق کو بیان کرتی ہے۔ اقبال کے نزدیک سجدوں کی کثرت کے بجائے قلبی خلوص اور جذبِ دروں ہی وہ شے ہے جو انسان کو قربِ الٰہی عطا کرتی ہے۔",
            aboutEnglish = "A deeply mystical ghazal from Bang-e-Dra expressing the soul's longing to witness Ultimate Reality. Iqbal contrasts empty outward ritual with heartfelt inner devotion and ecstatic yearning.",
            verses = listOf(
                Verse(
                    id = "uhm_1",
                    poemId = "urdu_haqiqat_e_muntazar",
                    index = 1,
                    originalLines = listOf(
                        "کبھی اے حقیقتِ منتظر نظر آ لباسِ مجاز میں",
                        "کہ ہزاروں سجدے تڑپ رہے ہیں مری جبینِ نیاز میں"
                    ),
                    englishTranslation = listOf(
                        "O long-awaited Reality, appear once in the garment of visible form,",
                        "For a thousand prostrations lie trembling upon my humble brow."
                    )
                ),
                Verse(
                    id = "uhm_2",
                    poemId = "urdu_haqiqat_e_muntazar",
                    index = 2,
                    originalLines = listOf(
                        "نہ تو زمیں کے لیے ہے نہ آسماں کے لیے",
                        "جہاں ہے تیرے لیے، تو نہیں جہاں کے لیے"
                    ),
                    englishTranslation = listOf(
                        "You were not created merely for the earth nor for the sky;",
                        "The universe exists for you—you do not exist to be enslaved by the world."
                    )
                ),
                Verse(
                    id = "uhm_3",
                    poemId = "urdu_haqiqat_e_muntazar",
                    index = 3,
                    originalLines = listOf(
                        "جو میں سر بسجدہ ہوا کبھی تو زمیں سے آنے لگی صدا",
                        "ترا دل تو ہے صنم آشنا، تجھے کیا ملے گا نماز میں"
                    ),
                    englishTranslation = listOf(
                        "Whenever I bowed my head in prostration, a voice rose from the earth:",
                        "'Your heart is enamored of idols—what shall you gain from mere prayer?'"
                    )
                )
            )
        ),
        Poem(
            id = "urdu_tarana_e_milli",
            language = KalamLanguage.URDU,
            category = KalamCategory.UMMAH,
            titleUrdu = "ترانۂ ملی (چین و عرب ہمارا)",
            titleEnglish = "Anthem of the Community (Tarana-e-Milli)",
            bookUrdu = "بانگِ درا",
            bookEnglish = "Bang-e-Dra (The Call of the Marching Bell)",
            year = "1910",
            meterOrForm = "نظم — بحرِ مضارع مثمن اخرب",
            aboutUrdu = "'ترانۂ ملی' علامہ اقبال نے ۱۹۱۰ء میں لکھا جو 'بانگِ درا' میں شامل ہے۔ اس نظم میں اقبال نے جغرافیائی تعصبات سے بالاتر ہو کر عالمگیر اسلامی اخوت اور توحید کی بنیاد پر ملتِ واحدہ کا تصور پیش کیا ہے۔",
            aboutEnglish = "Written in 1910 and included in Bang-e-Dra, Tarana-e-Milli celebrates a spiritual brotherhood transcending narrow territorial borders, rooted in shared faith, moral responsibility, and universal compassion.",
            verses = listOf(
                Verse(
                    id = "utm_1",
                    poemId = "urdu_tarana_e_milli",
                    index = 1,
                    originalLines = listOf(
                        "چین و عرب ہمارا، ہندوستاں ہمارا",
                        "مسلم ہیں ہم، وطن ہے سارا جہاں ہمارا"
                    ),
                    englishTranslation = listOf(
                        "China and Arabia are ours, Hindustan is ours;",
                        "We are Muslims—the entire world is our homeland."
                    )
                ),
                Verse(
                    id = "utm_2",
                    poemId = "urdu_tarana_e_milli",
                    index = 2,
                    originalLines = listOf(
                        "توحید کی امانت سینوں میں ہے ہمارے",
                        "آساں نہیں مٹانا نام و نشاں ہمارا"
                    ),
                    englishTranslation = listOf(
                        "The sacred trust of Divine Oneness rests within our hearts;",
                        "It is not easy to erase our name and legacy from history."
                    )
                ),
                Verse(
                    id = "utm_3",
                    poemId = "urdu_tarana_e_milli",
                    index = 3,
                    originalLines = listOf(
                        "اے گلستانِ اندلس! وہ دن ہیں یاد تجھ کو",
                        "تھا تیری ڈالیوں پر جب آشیاں ہمارا"
                    ),
                    englishTranslation = listOf(
                        "O Rose-Garden of Andalusia! Do you still remember those days,",
                        "When our nest rested high upon your flourishing branches?"
                    )
                )
            )
        ),
        Poem(
            id = "urdu_shikwa_jawab",
            language = KalamLanguage.URDU,
            category = KalamCategory.PHILOSOPHY,
            titleUrdu = "شکوہ و جوابِ شکوہ (منتخب بند)",
            titleEnglish = "The Complaint & The Answer (Selected Stanzas)",
            bookUrdu = "بانگِ درا",
            bookEnglish = "Bang-e-Dra (The Call of the Marching Bell)",
            year = "1909 / 1913",
            meterOrForm = "مسدس — بحرِ رمل مثمن مخبون مقطوع",
            aboutUrdu = "'شکوہ' (۱۹۰۹ء) اور 'جوابِ شکوہ' (۱۹۱۳ء) اردو شاعری کی تاریخ میں ایک منفرد مکالماتی شاہکار ہیں۔ 'شکوہ' میں امتِ مسلمہ کے زوال کا درد مندانہ شکوہ بارگاہِ الٰہی میں پیش کیا گیا، جبکہ 'جوابِ شکوہ' میں خود احتسابی کا آئینہ دکھایا گیا کہ قومیں اپنی کوتاہیوں اور عمل سے دوری کے باعث زوال پذیر ہوتی ہیں، اور وفاداریٔ محمدؐ ہی کامیابی کی کنجی ہے۔",
            aboutEnglish = "Written in 1909 and 1913 respectively, Shikwa and Jawab-e-Shikwa form a celebrated poetic dialogue. Shikwa voices anguish over Muslim decline, while Jawab-e-Shikwa responds with a call to moral self-examination, sincerity, and renewed fidelity.",
            verses = listOf(
                Verse(
                    id = "usj_1",
                    poemId = "urdu_shikwa_jawab",
                    index = 1,
                    originalLines = listOf(
                        "تھے تو آبا وہ تمہارے ہی، مگر تم کیا ہو",
                        "ہاتھ پر ہاتھ دھرے منتظرِ فردا ہو"
                    ),
                    englishTranslation = listOf(
                        "Those noble forebears were indeed yours—but what are you today?",
                        "Sitting with folded hands, passively waiting for tomorrow."
                    )
                ),
                Verse(
                    id = "usj_2",
                    poemId = "urdu_shikwa_jawab",
                    index = 2,
                    originalLines = listOf(
                        "عقل ہے تیری سپر، عشق ہے شمشیر تری",
                        "مرے درویش! خلافت ہے جہانگیر تری"
                    ),
                    englishTranslation = listOf(
                        "Reason is your shield, and Love (Ishq) is your gleaming sword;",
                        "O My dervish, your spiritual stewardship encompasses the world."
                    )
                ),
                Verse(
                    id = "usj_3",
                    poemId = "urdu_shikwa_jawab",
                    index = 3,
                    originalLines = listOf(
                        "کی محمدؐ سے وفا تو نے تو ہم تیرے ہیں",
                        "یہ جہاں چیز ہے کیا، لوح و قلم تیرے ہیں"
                    ),
                    englishTranslation = listOf(
                        "If you remain faithful to Muhammad (peace be upon him), We are yours;",
                        "What is this mere world? Even the Tablet and Pen of destiny are yours."
                    )
                )
            )
        ),
        Poem(
            id = "urdu_dua_dil_e_muslim",
            language = KalamLanguage.URDU,
            category = KalamCategory.DUA,
            titleUrdu = "یا رب دلِ مسلم کو وہ زندہ تمنا دے",
            titleEnglish = "O Lord, Grant the Believer's Heart a Living Yearning",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril (Gabriel's Wing)",
            year = "1935",
            meterOrForm = "نظم / مناجات — بحرِ ہزج مثمن اخرب مکفوف محذوف",
            aboutUrdu = "'بالِ جبریل' کی یہ مختصر مگر نہایت رقت انگیز دعا دلوں کو گرمانے اور روحانی بیداری پیدا کرنے کی التجا ہے۔ اس میں اقبال اللہ تعالیٰ سے ایسی زندہ تمنا اور سوزِ دروں مانگتے ہیں جو قلوب کو منور اور روحوں کو تڑپا دے، اور نوجوانوں کو اسلاف کے علم و بصیرت سے روشناس کر دے۔",
            aboutEnglish = "A luminous prayer from Bal-e-Jibril beseeching God to rekindle living spiritual yearning in hearts grown cold, and to awaken young seekers to the wisdom and inner fire of past sages.",
            verses = listOf(
                Verse(
                    id = "udm_1",
                    poemId = "urdu_dua_dil_e_muslim",
                    index = 1,
                    originalLines = listOf(
                        "یا رب دلِ مسلم کو وہ زندہ تمنا دے",
                        "جو قلب کو گرما دے، جو روح کو تڑپا دے"
                    ),
                    englishTranslation = listOf(
                        "O Lord, grant the believer's heart that living yearning,",
                        "Which warms the breast and stirs the soul to life."
                    )
                ),
                Verse(
                    id = "udm_2",
                    poemId = "urdu_dua_dil_e_muslim",
                    index = 2,
                    originalLines = listOf(
                        "پھر وادیِ فاراں کے ہر ذرے کو چمکا دے",
                        "پھر شوقِ تماشا دے، پھر ذوقِ تقاضا دے"
                    ),
                    englishTranslation = listOf(
                        "Illuminate once more every grain of the valley of Faran,",
                        "Restore the ardor of vision, restore the passion of quest."
                    )
                ),
                Verse(
                    id = "udm_3",
                    poemId = "urdu_dua_dil_e_muslim",
                    index = 3,
                    originalLines = listOf(
                        "اس دور کی ظلمت میں ہر قلبِ پریشاں کو",
                        "وہ داغِ محبت دے جو چاند کو شرما دے"
                    ),
                    englishTranslation = listOf(
                        "In the darkness of this age, grant every troubled heart",
                        "Such a radiant mark of love that puts the full moon to shame."
                    )
                ),
                Verse(
                    id = "udm_4",
                    poemId = "urdu_dua_dil_e_muslim",
                    index = 4,
                    originalLines = listOf(
                        "احساس عنایت کر آثارِ مصیبت کا",
                        "امروز کی شورش میں اندیشۂ فردا دے"
                    ),
                    englishTranslation = listOf(
                        "Bestow awareness of the signs of impending trial,",
                        "And amid today's tumult, grant foresight for tomorrow."
                    )
                ),
                Verse(
                    id = "udm_5",
                    poemId = "urdu_dua_dil_e_muslim",
                    index = 5,
                    originalLines = listOf(
                        "میں بلبلِ نالاں ہوں اک اجڑے گلستاں کا",
                        "تاثیر کا سائل ہوں، محتاج کو داتا دے"
                    ),
                    englishTranslation = listOf(
                        "I am the lamenting nightingale of a desolate garden;",
                        "I beg for efficacy in my song—grant the needy one Your bounty."
                    )
                )
            )
        )
    )
}
