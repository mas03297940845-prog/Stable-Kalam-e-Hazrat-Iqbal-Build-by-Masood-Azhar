package com.example.util

/**
 * Canonical Urdu / Persian / Arabic & Roman-Urdu text normalizer used identically by
 * Room FTS4 indexing, search queries, and dictionary lookups.
 *
 * Rules:
 * - Strip Arabic diacritics / tashkeel & tatweel (اعراب و تطویل)
 * - Unify Yeh variants: ي / ى / ے / ۓ / ئ -> ی
 * - Unify Kaf variants: ك / ڪ -> ک (while keeping Persian گ distinct)
 * - Unify Alef variants: أ / إ / آ / ٱ -> ا
 * - Unify Heh variants: ة / ه / ھ / ۀ -> ہ
 * - Strip ZWJ (\u200D) and normalize ZWNJ (\u200C) cleanly
 */
object UrduTextNormalizer {

    private val DIACRITICS_REGEX = Regex("[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
    private val MULTISPACE_REGEX = Regex("\\s+")
    private val PUNCTUATION_REGEX = Regex("[،۔؟!؛:\u00AB\u00BB\"'()\\[\\]\\-…*.,;?!|/]+")

    fun normalize(input: String, preserveSpaces: Boolean = true): String {
        if (input.isEmpty()) return ""
        val cleaned = input
            .replace("\u200D", "") // ZWJ
            .replace("\u200C", if (preserveSpaces) " " else "") // ZWNJ
            .replace(DIACRITICS_REGEX, "")
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ے', 'ی')
            .replace('ۓ', 'ی')
            .replace('ئ', 'ی')
            .replace('ك', 'ک')
            .replace('ڪ', 'ک')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ہ')
            .replace('ه', 'ہ')
            .replace('ھ', 'ہ')
            .replace('ۀ', 'ہ')
            .replace('ؤ', 'و')

        return cleaned
            .replace(MULTISPACE_REGEX, " ")
            .trim()
    }

    /**
     * Produces a stripped/compact version where ZWNJ-separated morphemes (e.g. می گویم vs میگویم)
     * collapse without spaces for compound matching.
     */
    fun normalizeZwnjJoined(input: String): String {
        return normalize(input, preserveSpaces = false)
    }

    /**
     * Builds the FTS4 search text containing normalized words plus ZWNJ-joined forms
     * so both spaced ("می روم") and joined ("میروم") queries match instantaneously.
     */
    fun buildFtsUrduColumn(rawText: String): String {
        if (rawText.isBlank()) return ""
        val spaced = normalize(rawText, preserveSpaces = true)
            .replace(PUNCTUATION_REGEX, " ")
            .replace(MULTISPACE_REGEX, " ")
            .trim()
        if (!rawText.contains('\u200C')) return spaced

        val joined = normalize(rawText, preserveSpaces = false)
            .replace(PUNCTUATION_REGEX, " ")
            .replace(MULTISPACE_REGEX, " ")
            .trim()
        return if (joined != spaced) "$spaced $joined" else spaced
    }

    /**
     * Builds a safe FTS4 MATCH expression supporting prefix matching (`word*`) and multi-word AND.
     */
    fun buildFtsMatchQuery(rawQuery: String): String {
        val normalized = normalize(rawQuery, preserveSpaces = true)
            .replace(PUNCTUATION_REGEX, " ")
            .trim()
            .lowercase()
        if (normalized.isBlank()) return ""

        val tokens = normalized.split(MULTISPACE_REGEX)
            .map { token ->
                token.filter { ch ->
                    ch.isLetterOrDigit() || ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
                }
            }
            .filter { it.isNotEmpty() }

        if (tokens.isEmpty()) return ""
        return tokens.joinToString(" ") { "$it*" }
    }

    /**
     * Deterministic lightweight Urdu/Persian -> Roman-Urdu phonetic transliteration
     * for offline Roman-Urdu search fallback (e.g. "khudi", "shaheen", "ishq", "himalah").
     */
    fun toRomanUrduTokens(urduText: String): String {
        val norm = normalize(urduText, preserveSpaces = true)
            .replace(PUNCTUATION_REGEX, " ")
        if (norm.isBlank()) return ""
        val out = StringBuilder(norm.length * 2)
        var i = 0
        while (i < norm.length) {
            val ch = norm[i]
            val next = norm.getOrNull(i + 1)
            when {
                ch.isWhitespace() -> out.append(' ')
                ch == 'ک' && next == 'ہ' -> { out.append("kh"); i++ }
                ch == 'گ' && next == 'ہ' -> { out.append("gh"); i++ }
                ch == 'چ' && next == 'ہ' -> { out.append("chh"); i++ }
                ch == 'پ' && next == 'ہ' -> { out.append("ph"); i++ }
                ch == 'ت' && next == 'ہ' -> { out.append("th"); i++ }
                ch == 'ٹ' && next == 'ہ' -> { out.append("th"); i++ }
                ch == 'د' && next == 'ہ' -> { out.append("dh"); i++ }
                ch == 'ڈ' && next == 'ہ' -> { out.append("dh"); i++ }
                ch == 'ب' && next == 'ہ' -> { out.append("bh"); i++ }
                ch == 'ج' && next == 'ہ' -> { out.append("jh"); i++ }
                else -> out.append(romanChar(ch))
            }
            i++
        }
        return out.toString()
            .replace(MULTISPACE_REGEX, " ")
            .trim()
    }

    private fun romanChar(ch: Char): String = when (ch) {
        'ا' -> "a"
        'ب' -> "b"
        'پ' -> "p"
        'ت', 'ٹ', 'ط' -> "t"
        'ث', 'س', 'ص' -> "s"
        'ج' -> "j"
        'چ' -> "ch"
        'ح', 'ہ' -> "h"
        'خ' -> "kh"
        'د', 'ڈ' -> "d"
        'ذ', 'ز', 'ض', 'ظ' -> "z"
        'ر', 'ڑ' -> "r"
        'ژ' -> "zh"
        'ش' -> "sh"
        'ع' -> "a"
        'غ' -> "gh"
        'ف' -> "f"
        'ق' -> "q"
        'ک' -> "k"
        'گ' -> "g"
        'ل' -> "l"
        'م' -> "m"
        'ن', 'ں' -> "n"
        'و' -> "o"
        'ی' -> "i"
        else -> if (ch.isLetterOrDigit()) ch.lowercase() else ""
    }
}
