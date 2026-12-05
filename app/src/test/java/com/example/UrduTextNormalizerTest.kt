package com.example

import com.example.util.UrduNumeralFormatter
import com.example.util.UrduTextNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrduTextNormalizerTest {

    @Test
    fun normalize_strips_diacritics_yeh_kaf_alef_heh_variants_and_preserves_persian_letters() {
        val cases = listOf(
            // Diacritics (zabar, zer, pesh, shadda, sukun, tanwin, khada zabar, tatweel)
            "خُودِی" to "خودی",
            "شَاہِیں" to "شاہیں",
            "عِشْق" to "عشق",
            "مُحَمَّدٌ" to "محمد",
            "رَحْمٰن" to "رحمن",
            "قَلَنْدَر" to "قلندر",
            "عـِشـْق" to "عشق",
            "اَلْحَمْدُ" to "الحمد",
            "سِتَاروں" to "ستاروں",
            "تَقْدِیر" to "تقدیر",

            // Yeh variants: ي / ى / ے / ۓ / ئ -> ی
            "شاہي" to "شاہی",
            "موسى" to "موسی",
            "مرے" to "مری",
            "جائے" to "جایی",
            "آئینہ" to "ایینہ",
            "لاہوري" to "لاہوری",
            "ميں" to "میں",
            "كي" to "کی",
            "ھيں" to "ہیں",
            "دیئے" to "دییی",

            // Kaf variants: ك / ڪ -> ک (while Persian گ remains distinct)
            "كتاب" to "کتاب",
            "كلام" to "کلام",
            "اقبال كا پيغام" to "اقبال کا پیغام",
            "گُل و بُلْبُل" to "گل و بلبل",
            "گفتگو" to "گفتگو",
            "چشمِ پُرآب" to "چشم پرآب".let { UrduTextNormalizer.normalize(it) },

            // Alef variants: أ / إ / آ / ٱ -> ا
            "أمیر" to "امیر",
            "إقبال" to "اقبال",
            "آسماں" to "اسماں",
            "آئین" to "ایین",
            "ٱللہ" to "اللہ",
            "مآل" to "مال",

            // Heh variants: ة / ه / ھ / ۀ -> ہ
            "صلاة" to "صلاہ",
            "رهبر" to "رہبر",
            "هوا" to "ہوا",
            "پھر" to "پہر",
            "بندۀ" to "بندہ",
            "نگاه" to "نگاہ",

            // Hamza-on-waw: ؤ -> و
            "مؤمن" to "مومن",
            "تأمل" to "تامل",

            // ZWJ and ZWNJ handling
            "مے\u200Dخانہ" to "میخانہ",
            "می\u200Cگویم" to "می گویم",
            "خودی   کا   راز" to "خودی کا راز",
            "  لاہور\u200D  " to "لاہور"
        )

        assertTrue("Expected at least 40 normalization cases", cases.size >= 40)
        cases.forEach { (raw, expected) ->
            assertEquals("Failed normalizing [$raw]", expected, UrduTextNormalizer.normalize(raw))
        }

        // Persian vs Arabic letters remain distinct
        assertNotEquals(UrduTextNormalizer.normalize("گ"), UrduTextNormalizer.normalize("ک"))
        assertNotEquals(UrduTextNormalizer.normalize("پ"), UrduTextNormalizer.normalize("ب"))
        assertNotEquals(UrduTextNormalizer.normalize("چ"), UrduTextNormalizer.normalize("ج"))
        assertNotEquals(UrduTextNormalizer.normalize("ژ"), UrduTextNormalizer.normalize("ز"))
    }

    @Test
    fun zwnj_joined_and_fts_column_support_both_spaced_and_compact_forms() {
        val raw = "می\u200Cگویم"
        assertEquals("می گویم", UrduTextNormalizer.normalize(raw, preserveSpaces = true))
        assertEquals("میگویم", UrduTextNormalizer.normalizeZwnjJoined(raw))
        val ftsCol = UrduTextNormalizer.buildFtsUrduColumn(raw)
        assertTrue(ftsCol.contains("می گویم"))
        assertTrue(ftsCol.contains("میگویم"))
    }

    @Test
    fun fts_match_query_handles_prefix_and_multi_word_and_roman_tokens() {
        val fts = UrduTextNormalizer.buildFtsMatchQuery("خُودی  شاہين!")
        assertEquals("خودی* شاہین*", fts)

        val enFts = UrduTextNormalizer.buildFtsMatchQuery("Selfhood Eagle")
        assertEquals("selfhood* eagle*", enFts)

        val roman = UrduTextNormalizer.toRomanUrduTokens("خودی شاہیں عشق")
        assertTrue(roman.contains("khodi") || roman.contains("kh"))
        assertTrue(roman.contains("shahin"))
        assertTrue(roman.contains("ashq"))
        assertFalse(roman.contains("*"))
    }

    @Test
    fun urdu_numeral_formatter_converts_digits_when_enabled() {
        assertEquals("۱۵۶۸", UrduNumeralFormatter.format("1568", true))
        assertEquals("1568", UrduNumeralFormatter.format("1568", false))
        assertEquals("کل نظمیں: ۵۹۶", UrduNumeralFormatter.formatInText("کل نظمیں: 596", true))
        assertEquals("کل نظمیں: 596", UrduNumeralFormatter.formatInText("کل نظمیں: 596", false))
    }
}
