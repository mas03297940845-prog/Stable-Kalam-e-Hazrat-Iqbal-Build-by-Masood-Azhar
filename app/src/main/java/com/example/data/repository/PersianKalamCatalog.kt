package com.example.data.repository

import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.model.Verse

object PersianKalamCatalog {
    val poems: List<Poem> = listOf(
        Poem(
            id = "persian_choon_charagh_e_lala",
            language = KalamLanguage.PERSIAN,
            category = KalamCategory.YOUTH,
            titleUrdu = "چوں چراغِ لالہ سوزم در خیابانِ شما",
            titleEnglish = "Like the Tulip's Lamp I Burn",
            bookUrdu = "زبورِ عجم",
            bookEnglish = "Zabur-e-Ajam (Persian Psalms)",
            year = "1927",
            meterOrForm = "غزل — بحرِ رمل مثمن محذوف",
            aboutUrdu = "'زبورِ عجم' (۱۹۲۷ء) کی یہ انقلاب آفریں فارسی غزل اقبال نے ملت کے نوجوانوں کے نام فرمائی۔ اس میں علامہ اقبال خود کو صحرا کے لالے کی شمع سے تشبیہ دیتے ہوئے فرماتے ہیں کہ میری فکر نے زندگی کی گہرائیوں میں غوطہ لگا کر تمہارے اسلاف کے سوز کو اپنے سینے میں سمیٹ رکھا ہے؛ پس میرے گرد جمع ہو جاؤ کیونکہ میں دیکھ رہا ہوں کہ غلامی کی زنجیریں توڑنے والا مردِ حق آنے والا ہے۔",
            aboutEnglish = "One of the most celebrated Persian ghazals from Zabur-e-Ajam (1927), addressed directly to the youth of the East. Iqbal declares that his poetry carries the latent spiritual fire of their ancestors and prophesies the rise of a free soul who will shatter the chains of servitude.",
            verses = listOf(
                Verse(
                    id = "pccl_1",
                    poemId = "persian_choon_charagh_e_lala",
                    index = 1,
                    originalLines = listOf(
                        "چوں چراغِ لالہ سوزم در خیابانِ شما",
                        "اے جوانانِ عجم جانِ من و جانِ شما"
                    ),
                    urduTranslation = listOf(
                        "میں تمہارے چمن کی روشوں میں لالے کے چراغ کی مانند جل رہا ہوں،",
                        "اے عجم کے نوجوانو! میری جان اور تمہاری جان ایک ہی ہے۔"
                    ),
                    englishTranslation = listOf(
                        "Like the lamp of the tulip I burn along your garden paths;",
                        "O youth of the East, my soul and your soul are bound as one."
                    )
                ),
                Verse(
                    id = "pccl_2",
                    poemId = "persian_choon_charagh_e_lala",
                    index = 2,
                    originalLines = listOf(
                        "غوطہ ہا زد در ضمیرِ زندگی اندیشہ ام",
                        "تا بدست آورده ام افکارِ پنہانِ شما"
                    ),
                    urduTranslation = listOf(
                        "میری فکر نے زندگی کی تہوں میں بارہا غوطے لگائے ہیں،",
                        "تب جا کر میں نے تمہارے پوشیدہ خیالات و آرزوؤں کو پایا ہے۔"
                    ),
                    englishTranslation = listOf(
                        "My thought plunged deep into the inner conscience of life,",
                        "Until I uncovered the hidden aspirations sleeping within you."
                    )
                ),
                Verse(
                    id = "pccl_3",
                    poemId = "persian_choon_charagh_e_lala",
                    index = 3,
                    originalLines = listOf(
                        "می رسد مردے کہ زنجیرِ غلاماں بشکند",
                        "دیده ام از روزنِ دیوارِ زندانِ شما"
                    ),
                    urduTranslation = listOf(
                        "وہ مردِ مجاہد آنے والا ہے جو غلاموں کی زنجیر توڑ ڈالے گا،",
                        "میں نے تمہارے قید خانے کی دیوار کے روزن سے یہ منظر دیکھ لیا ہے۔"
                    ),
                    englishTranslation = listOf(
                        "A deliverer is arriving who will shatter the chains of the enslaved—",
                        "I have glimpsed him through the window of your prison wall."
                    )
                ),
                Verse(
                    id = "pccl_4",
                    poemId = "persian_choon_charagh_e_lala",
                    index = 4,
                    originalLines = listOf(
                        "حلقہ گردِ من زنید اے پیکرانِ آب و گل",
                        "آتشے در سینہ دارم از نیاگانِ شما"
                    ),
                    urduTranslation = listOf(
                        "اے آب و گل کے پیکرو! میرے گرد حلقہ بنا کر بیٹھ جاؤ،",
                        "کہ میں اپنے سینے میں تمہارے بزرگوں کی وہی ایمانی آگ لیے ہوئے ہوں۔"
                    ),
                    englishTranslation = listOf(
                        "Gather in a circle around me, O beings fashioned of clay and water,",
                        "For I carry within my breast a sacred fire inherited from your forebears."
                    )
                )
            )
        ),
        Poem(
            id = "persian_dialogue_god_man",
            language = KalamLanguage.PERSIAN,
            category = KalamCategory.PHILOSOPHY,
            titleUrdu = "محاورہ مابینِ خدا و انسان (تو شب آفریدی، چراغ آفریدم)",
            titleEnglish = "Dialogue Between God and Man",
            bookUrdu = "پیامِ مشرق",
            bookEnglish = "Payam-e-Mashriq (Message of the East)",
            year = "1923",
            meterOrForm = "نظم — بحرِ متقارب مثمن مقصور",
            aboutUrdu = "'پیامِ مشرق' (۱۹۲۳ء) کی یہ شہرۂ آفاق نظم خدا اور انسان کے درمیان تخلیقی مکالمے پر مبنی ہے۔ اس میں انسان باری تعالیٰ کی عطا کردہ تخلیقی صلاحیتوں کا اظہار کرتا ہے کہ اگر تو نے رات بنائی تو میں نے چراغ بنایا، تو نے پتھر بنایا تو میں نے آئینہ تراشا۔ اقبال کے نزدیک یہی انسانی تسخیرِ کائنات اور خلاقانہ عمل خلافتِ الٰہی کا مظہر ہے۔",
            aboutEnglish = "A famous dialogue from Payam-e-Mashriq (1923) illustrating Iqbal's concept of humanity as God's active co-worker in creation. While God supplies raw elements—night, clay, mountains, and poison—human creativity transforms them into lamps, goblets, gardens, mirrors, and healing elixirs.",
            verses = listOf(
                Verse(
                    id = "pdgm_1",
                    poemId = "persian_dialogue_god_man",
                    index = 1,
                    originalLines = listOf(
                        "تو شب آفریدی، چراغ آفریدم",
                        "سفال آفریدی، ایاغ آفریدم"
                    ),
                    urduTranslation = listOf(
                        "(انسان نے کہا:) تو نے شبِ تاریک پیدا کی تو میں نے چراغ ایجاد کیا،",
                        "تو نے مٹی پیدا کی تو میں نے اس سے پیالہ بنایا۔"
                    ),
                    englishTranslation = listOf(
                        "(Man spoke:) You created the dark night, and I crafted the lamp;",
                        "You created raw clay, and I fashioned the drinking goblet."
                    )
                ),
                Verse(
                    id = "pdgm_2",
                    poemId = "persian_dialogue_god_man",
                    index = 2,
                    originalLines = listOf(
                        "بیابان و کہسار و راغ آفریدی",
                        "خیابان و گلزار و باغ آفریدم"
                    ),
                    urduTranslation = listOf(
                        "تو نے ویران صحرا، پہاڑ اور دامنِ کوہ بنائے،",
                        "اور میں نے ان میں روشیں، گلزار اور باغات آباد کیے۔"
                    ),
                    englishTranslation = listOf(
                        "You created barren deserts, mountains, and rugged plains;",
                        "I cultivated avenues, rose-gardens, and verdant orchards."
                    )
                ),
                Verse(
                    id = "pdgm_3",
                    poemId = "persian_dialogue_god_man",
                    index = 3,
                    originalLines = listOf(
                        "من آنم کہ از سنگ آئینہ سازم",
                        "من آنم کہ از زہر نوشینہ سازم"
                    ),
                    urduTranslation = listOf(
                        "میں وہ ہوں جو پتھر کو تراش کر آئینہ بنا دیتا ہے،",
                        "میں وہ ہوں جو زہر سے بھی تریاق و شربتِ حیات تیار کر لیتا ہے۔"
                    ),
                    englishTranslation = listOf(
                        "I am the one who shapes clear mirrors out of rough stone;",
                        "I am the one who distills sweet elixir even out of poison."
                    )
                )
            )
        ),
        Poem(
            id = "persian_asrar_e_khudi",
            language = KalamLanguage.PERSIAN,
            category = KalamCategory.KHUDI,
            titleUrdu = "حقیقتِ خودی (پیکرِ ہستی ز آثارِ خودی است)",
            titleEnglish = "The Reality of Selfhood (Asrar-e-Khudi)",
            bookUrdu = "اسرارِ خودی",
            bookEnglish = "Asrar-e-Khudi (The Secrets of the Self)",
            year = "1915",
            meterOrForm = "مثنوی — بحرِ رمل مسدس محذوف",
            aboutUrdu = "علامہ اقبال کی پہلی فارسی مثنوی 'اسرارِ خودی' (۱۹۱۵ء) میں پیش کی گئی یہ تمہیدی ابیات کائنات کی اساس کو 'خودی' سے تعبیر کرتی ہیں۔ اقبال بیان کرتے ہیں کہ ہر وجود کا ظہور خودی کے آثار سے ہے اور جب ایک حقیر قطرہ بھی خودی کا سبق یاد کر لے تو وہ بے مایہ ہستی سے قیمتی موتی بن جاتا ہے۔",
            aboutEnglish = "From Iqbal's groundbreaking 1915 Persian mathnawi Asrar-e-Khudi, these foundational verses define Khudi (Selfhood) as the organizing principle of all existence—capable of turning a transient drop into an enduring pearl.",
            verses = listOf(
                Verse(
                    id = "paek_1",
                    poemId = "persian_asrar_e_khudi",
                    index = 1,
                    originalLines = listOf(
                        "پیکرِ ہستی ز آثارِ خودی است",
                        "ہر چہ می بینی ز اسرارِ خودی است"
                    ),
                    urduTranslation = listOf(
                        "ہستی کا سارا ڈھانچہ خودی کے آثار سے قائم ہے،",
                        "تم کائنات میں جو کچھ دیکھتے ہو وہ خودی کے اسرار کا ظہور ہے۔"
                    ),
                    englishTranslation = listOf(
                        "The entire fabric of existence rests upon the imprint of the Self;",
                        "Whatever you behold is a manifestation of the secrets of Khudi."
                    )
                ),
                Verse(
                    id = "paek_2",
                    poemId = "persian_asrar_e_khudi",
                    index = 2,
                    originalLines = listOf(
                        "خویشتن را چوں خودی بیدار کرد",
                        "آشکارا عالمِ پندار کرد"
                    ),
                    urduTranslation = listOf(
                        "خودی نے جب اپنے آپ کو بیدار کیا،",
                        "تو اس نے تخیل و شعور کی پوری دنیا کو ظاہر کر دیا۔"
                    ),
                    englishTranslation = listOf(
                        "When the Self awakened its own awareness,",
                        "It brought forth the entire world of thought and perception."
                    )
                ),
                Verse(
                    id = "paek_3",
                    poemId = "persian_asrar_e_khudi",
                    index = 3,
                    originalLines = listOf(
                        "صد جہاں پوشیدہ اندر ذاتِ او",
                        "غیرِ او پیداست از اثباتِ او"
                    ),
                    urduTranslation = listOf(
                        "اس خودی کی ذات میں سینکڑوں جہاں پوشیدہ ہیں،",
                        "اور غیر کا وجود بھی اسی خودی کے اثبات سے نمایاں ہوتا ہے۔"
                    ),
                    englishTranslation = listOf(
                        "A hundred worlds lie concealed within its inner essence;",
                        "All 'otherness' emerges only through its self-affirmation."
                    )
                ),
                Verse(
                    id = "paek_4",
                    poemId = "persian_asrar_e_khudi",
                    index = 4,
                    originalLines = listOf(
                        "قطرہ چوں حرفِ خودی از بر کند",
                        "ہستیِ بے مایہ را گوہر کند"
                    ),
                    urduTranslation = listOf(
                        "جب پانی کا قطرہ خودی کا سبق ازبر کر لیتا ہے،",
                        "تو اپنی بے حیثیت ہستی کو گوہرِ نایاب بنا لیتا ہے۔"
                    ),
                    englishTranslation = listOf(
                        "When a mere drop learns by heart the lesson of the Self,",
                        "It transforms its fragile being into a priceless pearl."
                    )
                )
            )
        ),
        Poem(
            id = "persian_az_khwab_e_garan_khez",
            language = KalamLanguage.PERSIAN,
            category = KalamCategory.UMMAH,
            titleUrdu = "بیداریِ مشرق (از خوابِ گراں خیز)",
            titleEnglish = "Awaken from Heavy Slumber",
            bookUrdu = "زبورِ عجم",
            bookEnglish = "Zabur-e-Ajam (Persian Psalms)",
            year = "1927",
            meterOrForm = "نظم — بحرِ ہزج مثمن اخرب مکفوف",
            aboutUrdu = "'زبورِ عجم' کی یہ ولولہ انگیز نظم تمام مشرقی اقوام—ہند، سمرقند، عراق اور ہمدان—کو غفلت کی گہری نیند سے بیدار ہونے کی دعوت دیتی ہے۔ اقبال فرماتے ہیں کہ مشرق اس وقت سرِ راہ کی دھول اور ایک بے اثر آہ کی مانند پڑا ہے؛ اب وقت آ گیا ہے کہ خوابِ گراں ترک کر کے حرکت و عمل کی طرف قدم بڑھایا جائے۔",
            aboutEnglish = "A rousing call to awakening from Zabur-e-Ajam (1927), summoning the historic lands of the East—from India and Samarkand to Iraq and Hamadan—to rise from centuries of lethargy and reclaim active moral agency.",
            verses = listOf(
                Verse(
                    id = "pakgk_1",
                    poemId = "persian_az_khwab_e_garan_khez",
                    index = 1,
                    originalLines = listOf(
                        "خاور ہمہ مانندِ غبارِ سرِ راہ است",
                        "یک نالۂ خاموش و اثر باختہ آہ است"
                    ),
                    urduTranslation = listOf(
                        "پورا مشرق اس وقت راستے کی گرد و غبار کی مانند بے وقعت ہو چکا ہے،",
                        "وہ گویا ایک خاموش فریاد اور بے اثر آہ بن کر رہ گیا ہے۔"
                    ),
                    englishTranslation = listOf(
                        "The entire East lies scattered like dust along the roadside,",
                        "Become a silent lament and a sigh that has lost its force."
                    )
                ),
                Verse(
                    id = "pakgk_2",
                    poemId = "persian_az_khwab_e_garan_khez",
                    index = 2,
                    originalLines = listOf(
                        "ہر ذرۂ ایں خاک گرہ خوردہ نگاہ است",
                        "از ہند و سمرقند و عراق و ہمداں خیز"
                    ),
                    urduTranslation = listOf(
                        "اس سرزمین کا ہر ذرہ منتظر اور بندھی ہوئی نگاہ رکھتا ہے؛",
                        "پس اے اہلِ مشرق! ہند، سمرقند، عراق اور ہمدان سے اٹھ کھڑے ہو۔"
                    ),
                    englishTranslation = listOf(
                        "Every grain of this earth is an expectant, poised gaze—",
                        "Rise up from India, Samarkand, Iraq, and Hamadan!"
                    )
                ),
                Verse(
                    id = "pakgk_3",
                    poemId = "persian_az_khwab_e_garan_khez",
                    index = 3,
                    originalLines = listOf(
                        "از خوابِ گراں، خوابِ گراں، خوابِ گراں خیز",
                        "از خوابِ گراں خیز!"
                    ),
                    urduTranslation = listOf(
                        "گہری نیند سے، غفلت کی بھاری نیند سے، خوابِ گراں سے جاگ اٹھ!",
                        "اے غافل، خوابِ گراں سے بیدار ہو جا!"
                    ),
                    englishTranslation = listOf(
                        "From heavy slumber, from deep slumber, from heavy slumber arise!",
                        "Arise from your heavy sleep!"
                    )
                )
            )
        ),
        Poem(
            id = "persian_rumuz_mustafa",
            language = KalamLanguage.PERSIAN,
            category = KalamCategory.ISHQ,
            titleUrdu = "در دلِ مسلم مقامِ مصطفیٰؐ است",
            titleEnglish = "In the Believer's Heart Dwells Mustafa",
            bookUrdu = "رموزِ بے خودی",
            bookEnglish = "Rumuz-e-Bekhudi (Mysteries of Selflessness)",
            year = "1918",
            meterOrForm = "مثنوی — بحرِ رمل مسدس محذوف",
            aboutUrdu = "مثنوی 'رموزِ بے خودی' (۱۹۱۸ء) میں علامہ اقبال فرد کے بجائے اجتماعی ملی وحدت کا راز بیان کرتے ہیں۔ ان ابیات میں عشقِ رسول ﷺ کو امتِ مسلمہ کی روحانی وحدت، عزت و ناموس اور عالمگیر اخوت کا اصل سرچشمہ قرار دیا گیا ہے۔",
            aboutEnglish = "From Rumuz-e-Bekhudi (1918), the sequel to Asrar-e-Khudi that examines communal harmony, these verses affirm that devotion to Prophet Muhammad (peace be upon him) is the spiritual anchor uniting the global community.",
            verses = listOf(
                Verse(
                    id = "prm_1",
                    poemId = "persian_rumuz_mustafa",
                    index = 1,
                    originalLines = listOf(
                        "در دلِ مسلم مقامِ مصطفیٰؐ است",
                        "آبروئے ما ز نامِ مصطفیٰؐ است"
                    ),
                    urduTranslation = listOf(
                        "مسلمان کے دل میں حضرت محمد مصطفیٰ ﷺ کا بلند مقام ہے،",
                        "ہماری تمام عزت و آبرو آپ ﷺ ہی کے نامِ مبارک سے قائم ہے۔"
                    ),
                    englishTranslation = listOf(
                        "Within the believer's heart is the dwelling place of Mustafa;",
                        "All our honor and dignity flows from the blessed name of Mustafa."
                    )
                ),
                Verse(
                    id = "prm_2",
                    poemId = "persian_rumuz_mustafa",
                    index = 2,
                    originalLines = listOf(
                        "طور موجے از غبارِ خانہ اش",
                        "کعبہ را بیت الحرم کاشانہ اش"
                    ),
                    urduTranslation = listOf(
                        "کوہِ طور کا نور آپ ﷺ کے کاشانۂ اقدس کے غبار کی ایک موج ہے،",
                        "اور کعبۃ اللہ کے حرم کو بھی آپ ﷺ ہی کے آستانے سے شرف حاصل ہے۔"
                    ),
                    englishTranslation = listOf(
                        "Mount Sinai is but a wave rising from the dust of his dwelling;",
                        "And the sacred sanctuary of the Ka'bah itself is his abode."
                    )
                )
            )
        ),
        Poem(
            id = "persian_armaghan_rubaiyat",
            language = KalamLanguage.PERSIAN,
            category = KalamCategory.PHILOSOPHY,
            titleUrdu = "ز من بر صوفی و ملا سلامے (رباعیاتِ ارمغانِ حجاز)",
            titleEnglish = "Convey My Greeting to Sufi and Mulla",
            bookUrdu = "ارمغانِ حجاز",
            bookEnglish = "Armaghan-e-Hijaz (Gift of the Hijaz)",
            year = "1938",
            meterOrForm = "رباعی — بحرِ ہزج اخرب",
            aboutUrdu = "'ارمغانِ حجاز' علامہ اقبال کی آخری تصنیف ہے جو ان کے وصال کے بعد ۱۹۳۸ء میں شائع ہوئی۔ ان فارسی رباعیات میں اقبال نے خشک تاویل پرستی پر لطیف تنقید کرتے ہوئے قرآن و سنت کے سادہ، زندہ اور سوز سے بھرپور فہم کی طرف واپسی کی دعوت دی ہے۔",
            aboutEnglish = "Published posthumously in 1938 in Armaghan-e-Hijaz, these pointed Persian quatrains critique sterile scholastic hair-splitting and urge a return to heartfelt spiritual sincerity.",
            verses = listOf(
                Verse(
                    id = "par_1",
                    poemId = "persian_armaghan_rubaiyat",
                    index = 1,
                    originalLines = listOf(
                        "ز من بر صوفی و ملا سلامے",
                        "کہ پیغامِ خدا گفتند ما را"
                    ),
                    urduTranslation = listOf(
                        "میری طرف سے صوفی اور مُلا دونوں کو سلام کہہ دیجیے،",
                        "کہ انہوں نے ہم تک خدا کا پیغام تو پہنچا دیا۔"
                    ),
                    englishTranslation = listOf(
                        "Convey my greetings to both the Sufi and the Mulla,",
                        "For they have faithfully recited God's message to us."
                    )
                ),
                Verse(
                    id = "par_2",
                    poemId = "persian_armaghan_rubaiyat",
                    index = 2,
                    originalLines = listOf(
                        "ولی تاویلِ شاں در حیرت انداخت",
                        "خدا و جبرئیل و مصطفیٰؐ را"
                    ),
                    urduTranslation = listOf(
                        "مگر ان کی پیچیدہ تاویلوں اور موشگافیوں نے تو خود",
                        "خدا، جبریلؑ اور محمد مصطفیٰ ﷺ کو بھی حیرت میں ڈال دیا۔"
                    ),
                    englishTranslation = listOf(
                        "Yet their convoluted interpretations have left astonished",
                        "God, Gabriel, and Mustafa alike!"
                    )
                )
            )
        )
    )
}
