package com.example.data.repository

import android.content.Context
import com.example.model.KalamLanguage
import com.example.model.LughatDictionaryRecord
import com.example.model.LughatEntry
import com.example.model.Verse
import com.example.util.UrduTextNormalizer
import org.json.JSONArray
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader

/**
 * Multi-dictionary Urdu & Persian lexicon repository.
 * Reads indexed multi-dictionary records from assets/urdu_lughat_v2.dat (falling back to urdu_lughat.dat)
 * using identical normalization rules as search.
 * Never fabricates meanings for missing words: returns isFound = false so UI can show the honest missing-word prompt.
 */
class LughatRepository(private val context: Context? = null) {

    private companion object {
        const val ASSET_V2 = "urdu_lughat_v2.dat"
        const val ASSET_V1 = "urdu_lughat.dat"
        val SPLIT_TOKENS = Regex("[\\s،۔؟!؛:\u00AB\u00BB\"'()\\[\\]\\-…*\\u200C]+")
    }

    private val dictionaryRecordsByKey: Map<String, List<LughatDictionaryRecord>> by lazy {
        loadDictionary()
    }

    fun warmup() {
        dictionaryRecordsByKey.size
    }

    fun getQuizItems(limit: Int = 80): List<com.example.util.LughatQuizItem> {
        return dictionaryRecordsByKey.values.asSequence()
            .mapNotNull { recs ->
                val rec = recs.firstOrNull() ?: return@mapNotNull null
                val meaning = rec.meaningsUrdu.firstOrNull()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                if (rec.headword.isBlank() || rec.headword.length < 2) return@mapNotNull null
                com.example.util.LughatQuizItem(word = rec.headword, meaning = meaning)
            }
            .take(limit)
            .toList()
    }

    private fun loadDictionary(): Map<String, List<LughatDictionaryRecord>> {
        openAssetStream(context, ASSET_V2)?.let { stream ->
            val parsedV2 = parseV2(stream)
            if (parsedV2.isNotEmpty()) return parsedV2
        }
        val streamV1 = openAssetStream(context, ASSET_V1) ?: return emptyMap()
        return parseV1(streamV1)
    }

    private fun parseV2(stream: InputStream): Map<String, List<LughatDictionaryRecord>> {
        val map = LinkedHashMap<String, List<LughatDictionaryRecord>>(1200)
        stream.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    if (line.isNotBlank() && !line.startsWith("#KALAM_LUGHAT_V2")) {
                        val tabIdx = line.indexOf('\t')
                        if (tabIdx > 0) {
                            val key = normalizeWord(line.substring(0, tabIdx))
                            val jsonStr = line.substring(tabIdx + 1).trim()
                            runCatching {
                                val arr = JSONArray(jsonStr)
                                val recs = ArrayList<LughatDictionaryRecord>(arr.length())
                                for (i in 0 until arr.length()) {
                                    val obj = arr.optJSONObject(i) ?: continue
                                    val mArr = obj.optJSONArray("m")
                                    val meanings = buildList {
                                        if (mArr != null) {
                                            for (j in 0 until mArr.length()) {
                                                val s = mArr.optString(j).trim()
                                                if (s.isNotEmpty()) add(s)
                                            }
                                        }
                                    }
                                    if (meanings.isNotEmpty()) {
                                        val lang = if (obj.optString("l") == "PERSIAN") {
                                            KalamLanguage.PERSIAN
                                        } else {
                                            KalamLanguage.URDU
                                        }
                                        recs.add(
                                            LughatDictionaryRecord(
                                                headword = obj.optString("w").trim(),
                                                sourceId = obj.optString("s").trim().ifBlank { "urdu_lughat_builtin" },
                                                dictLabel = obj.optString("d").trim().ifBlank { "بنیادی فرہنگ" },
                                                origin = obj.optString("o").trim(),
                                                language = lang,
                                                meaningsUrdu = meanings,
                                                exampleUsage = obj.optString("e").trim(),
                                                nuanceNote = obj.optString("n").trim()
                                            )
                                        )
                                    }
                                }
                                if (key.isNotEmpty() && recs.isNotEmpty()) {
                                    map[key] = recs
                                }
                            }
                        }
                    }
                    line = reader.readLine()
                }
            }
        }
        return map
    }

    private fun parseV1(stream: InputStream): Map<String, MutableList<LughatDictionaryRecord>> {
        val map = LinkedHashMap<String, MutableList<LughatDictionaryRecord>>(1200)
        stream.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    if (line.isNotBlank()) {
                        val parts = line.split('\t')
                        if (parts.size >= 7) {
                            val headword = parts[1].trim()
                            val key = normalizeWord(headword.ifBlank { parts[0].trim() })
                            val meanings = parseConciseMeanings(parts[4], parts[5])
                            if (key.isNotEmpty() && meanings.isNotEmpty()) {
                                val origin = parts[2].trim()
                                map.getOrPut(key) { mutableListOf() }.add(
                                    LughatDictionaryRecord(
                                        headword = headword,
                                        sourceId = "urdu_lughat_builtin",
                                        dictLabel = "بنیادی فرہنگ",
                                        origin = origin,
                                        language = if (origin.contains("فارسی")) KalamLanguage.PERSIAN else KalamLanguage.URDU,
                                        meaningsUrdu = meanings,
                                        exampleUsage = "",
                                        nuanceNote = parts[6].trim()
                                    )
                                )
                            }
                        }
                    }
                    line = reader.readLine()
                }
            }
        }
        return map
    }

    private fun parseConciseMeanings(primaryRaw: String, secondaryRaw: String): List<String> {
        val result = LinkedHashSet<String>()
        listOf(primaryRaw, secondaryRaw).forEach { block ->
            block.split('،', '؛', ';')
                .map { it.trim().trim('۔', '.', ':', ' ') }
                .filter { it.isNotBlank() }
                .forEach { result.add(it) }
        }
        return result.take(6)
    }

    private fun openAssetStream(context: Context?, assetName: String): InputStream? {
        if (context != null) {
            runCatching { return context.assets.open(assetName) }
        }
        val candidates = listOf(
            File("src/main/assets/$assetName"),
            File("app/src/main/assets/$assetName")
        )
        for (file in candidates) {
            if (file.exists() && file.isFile) {
                return file.inputStream()
            }
        }
        return LughatRepository::class.java.classLoader?.getResourceAsStream(assetName)
    }

    fun entryCount(): Int = dictionaryRecordsByKey.size

    fun normalizeWord(raw: String): String {
        val punctuationClean = raw.trim()
            .replace(Regex("[،۔؟!؛:\u00AB\u00BB\"'()\\[\\]\\-…*.,;:!?]"), "")
        return UrduTextNormalizer.normalize(punctuationClean, preserveSpaces = true)
    }

    fun cleanDisplayWord(raw: String): String {
        return raw.trim()
            .replace('\u06C0', '\u06C1')
            .replace('\u06D3', '\u06D2')
            .trim { ch ->
                ch.isWhitespace() || ch in setOf(
                    '،', '۔', '؟', '!', '؛', ':', '\u00AB', '\u00BB', '"', '\'',
                    '(', ')', '[', ']', '-', '…', '*', '.', ',', ';', '?'
                )
            }
            .trimStart('\u064B', '\u064C', '\u064D', '\u064E', '\u064F', '\u0650', '\u0651', '\u0652', '\u0654', '\u0655')
    }

    fun extractWordsFromVerse(verse: Verse): List<String> {
        val seen = LinkedHashSet<String>()
        val result = ArrayList<String>()
        for (line in verse.originalLines) {
            val tokens = line.split(SPLIT_TOKENS)
            for (raw in tokens) {
                val clean = cleanDisplayWord(raw)
                val key = normalizeWord(clean)
                if (key.isNotBlank() && seen.add(key)) {
                    result.add(clean)
                }
            }
        }
        return result
    }

    fun lookupWord(
        rawWord: String,
        contextVerse: Verse? = null,
        language: KalamLanguage = KalamLanguage.URDU
    ): LughatEntry {
        val display = cleanDisplayWord(rawWord).ifBlank { rawWord.trim() }
        val key = normalizeWord(display)
        val relatedWords = contextVerse?.let { verse ->
            extractWordsFromVerse(verse).filterNot { normalizeWord(it) == key }
        } ?: emptyList()

        if (key.isBlank()) {
            return notFoundEntry(display, key, language, relatedWords)
        }

        // 1. Direct exact lexicon match
        dictionaryRecordsByKey[key]?.let { records ->
            return entryFromRecords(
                displayWord = display.ifBlank { records.first().headword },
                key = key,
                records = orderRecordsByLanguage(records, language),
                matchedFromForm = null,
                isExactMatch = true,
                relatedWords = relatedWords
            )
        }

        // 2. Alef / Alef-Madda toggle (since normalizer folds آ -> ا, check both key and raw with آ)
        val rawFirstIsMadda = display.startsWith("آ")
        val altMaddaKey = if (!rawFirstIsMadda && key.startsWith("ا") && key.length > 2) {
            "آ" + key.substring(1)
        } else null
        altMaddaKey?.let { mKey ->
            dictionaryRecordsByKey[mKey]?.let { records ->
                return entryFromRecords(
                    displayWord = display,
                    key = key,
                    records = orderRecordsByLanguage(records, language),
                    matchedFromForm = records.first().headword,
                    isExactMatch = true,
                    relatedWords = relatedWords
                )
            }
        }

        // 3. Morphological stemming (izafat, plurals, enclitics, Persian verb forms)
        val stemMatch = findByMorphology(key, language)
        if (stemMatch != null) {
            return entryFromRecords(
                displayWord = display,
                key = key,
                records = stemMatch,
                matchedFromForm = stemMatch.first().headword,
                isExactMatch = false,
                relatedWords = relatedWords
            )
        }

        // 4. Compound / prefix decomposition (e.g. بےخودی، ناآشنا، ہمراز)
        val compoundMatch = findByPrefixOrCompound(key, language)
        if (compoundMatch != null) {
            return compoundMatch.copy(
                word = display,
                relatedWordsInVerse = relatedWords
            )
        }

        // 5. Missing entry — NEVER invent meanings
        return notFoundEntry(display, key, language, relatedWords)
    }

    private fun notFoundEntry(
        displayWord: String,
        key: String,
        language: KalamLanguage,
        relatedWords: List<String>
    ): LughatEntry = LughatEntry(
        word = displayWord,
        normalizedKey = key,
        origin = if (language == KalamLanguage.PERSIAN) "فارسی" else "اردو",
        meaningsUrdu = emptyList(),
        nuanceNote = "",
        matchedFromForm = null,
        isExactLexiconMatch = false,
        relatedWordsInVerse = relatedWords,
        dictionaryRecords = emptyList(),
        isFound = false
    )

    private fun orderRecordsByLanguage(
        records: List<LughatDictionaryRecord>,
        preferredLanguage: KalamLanguage
    ): List<LughatDictionaryRecord> {
        if (records.size <= 1) return records
        return records.sortedByDescending {
            if (preferredLanguage == KalamLanguage.PERSIAN &&
                (it.language == KalamLanguage.PERSIAN || it.origin.contains("فارسی"))
            ) 1 else 0
        }
    }

    private fun entryFromRecords(
        displayWord: String,
        key: String,
        records: List<LughatDictionaryRecord>,
        matchedFromForm: String?,
        isExactMatch: Boolean,
        relatedWords: List<String>
    ): LughatEntry {
        val primary = records.first()
        return LughatEntry(
            word = displayWord,
            normalizedKey = key,
            origin = primary.origin,
            meaningsUrdu = primary.meaningsUrdu,
            nuanceNote = primary.nuanceNote,
            matchedFromForm = matchedFromForm,
            isExactLexiconMatch = isExactMatch,
            relatedWordsInVerse = relatedWords,
            dictionaryRecords = records,
            isFound = true
        )
    }

    private fun findByMorphology(key: String, language: KalamLanguage): List<LughatDictionaryRecord>? {
        if (key.length < 3) return null

        val candidateStems = LinkedHashSet<String>()

        if (key.endsWith("یی") && key.length > 3) {
            candidateStems.add(key.dropLast(2))
            candidateStems.add(key.dropLast(2) + "ا")
            candidateStems.add(key.dropLast(2) + "ہ")
        }
        if (key.endsWith("ی") && key.length > 2) {
            candidateStems.add(key.dropLast(1))
            candidateStems.add(key.dropLast(1) + "ہ")
            candidateStems.add(key.dropLast(1) + "ا")
        }

        val suffixReplacements = listOf(
            "یوں" to listOf("", "ی", "ہ"),
            "وں" to listOf("", "ہ", "ا"),
            "یں" to listOf("", "ہ", "ی"),
            "اں" to listOf("", "ہ", "ا"),
            "ہایی" to listOf("", "ہ"),
            "ہا" to listOf("", "ہ"),
            "گان" to listOf("ہ"),
            "گاں" to listOf("ہ"),
            "ان" to listOf("", "ہ"),
            "ات" to listOf("", "ہ"),
            "مند" to listOf(""),
            "دار" to listOf(""),
            "گر" to listOf(""),
            "ساز" to listOf(""),
            "ناک" to listOf(""),
            "انہ" to listOf("", "ہ")
        )
        for ((suffix, replacements) in suffixReplacements) {
            val normSuffix = normalizeWord(suffix)
            if (key.endsWith(normSuffix) && key.length > normSuffix.length + 1) {
                val base = key.dropLast(normSuffix.length)
                for (rep in replacements) {
                    candidateStems.add(normalizeWord(base + rep))
                }
            }
        }

        val persianEndings = listOf("ست", "ند", "ید", "یم", "ش", "م", "ت")
        for (end in persianEndings) {
            val normEnd = normalizeWord(end)
            if (key.endsWith(normEnd) && key.length > normEnd.length + 2) {
                val base = key.dropLast(normEnd.length)
                candidateStems.add(base)
                candidateStems.add(base + "ہ")
            }
        }

        for (stem in candidateStems) {
            if (stem.length >= 2) {
                dictionaryRecordsByKey[stem]?.let { return orderRecordsByLanguage(it, language) }
            }
        }
        return null
    }

    private fun findByPrefixOrCompound(key: String, language: KalamLanguage): LughatEntry? {
        val prefixes = listOf(
            "بی" to "بغیر، خالی",
            "نا" to "نہیں، غیر",
            "با" to "ساتھ، والا",
            "ہم" to "ساتھی، یکساں",
            "لا" to "بغیر، لاانتہا",
            "بر" to "اوپر، مطابق",
            "در" to "اندر، میں",
            "از" to "سے",
            "بہ" to "ساتھ",
            "می" to "جاری حالت",
            "نمی" to "منفی حالت"
        )
        for ((prefix, prefixMeaning) in prefixes) {
            val normPrefix = normalizeWord(prefix)
            if (key.startsWith(normPrefix) && key.length > normPrefix.length + 1) {
                val rest = key.substring(normPrefix.length)
                val recs = dictionaryRecordsByKey[rest] ?: findByMorphology(rest, language)
                if (recs != null) {
                    val primary = recs.first()
                    val combinedMeanings = listOf(
                        "$prefix ($prefixMeaning) + ${primary.headword}",
                        *primary.meaningsUrdu.take(3).toTypedArray()
                    )
                    val derivedRecord = primary.copy(meaningsUrdu = combinedMeanings)
                    return LughatEntry(
                        word = key,
                        normalizedKey = key,
                        origin = primary.origin,
                        meaningsUrdu = combinedMeanings,
                        nuanceNote = primary.nuanceNote,
                        matchedFromForm = "$prefix + ${primary.headword}",
                        isExactLexiconMatch = false,
                        dictionaryRecords = listOf(derivedRecord),
                        isFound = true
                    )
                }
            }
        }

        if (key.length >= 5) {
            for (splitIdx in 2..(key.length - 2)) {
                val left = key.substring(0, splitIdx)
                val right = key.substring(splitIdx)
                val leftRec = dictionaryRecordsByKey[left]?.firstOrNull()
                val rightRec = dictionaryRecordsByKey[right]?.firstOrNull()
                    ?: findByMorphology(right, language)?.firstOrNull()
                if (leftRec != null && rightRec != null) {
                    val leftShort = leftRec.meaningsUrdu.firstOrNull().orEmpty()
                    val rightShort = rightRec.meaningsUrdu.firstOrNull().orEmpty()
                    val combined = "${leftRec.headword} ($leftShort) اور ${rightRec.headword} ($rightShort) کا مرکب"
                    val compoundRecord = LughatDictionaryRecord(
                        headword = key,
                        sourceId = leftRec.sourceId,
                        dictLabel = leftRec.dictLabel,
                        origin = leftRec.origin,
                        language = leftRec.language,
                        meaningsUrdu = listOf(combined),
                        nuanceNote = "${leftRec.nuanceNote} ${rightRec.nuanceNote}".trim()
                    )
                    return LughatEntry(
                        word = key,
                        normalizedKey = key,
                        origin = leftRec.origin,
                        meaningsUrdu = listOf(combined),
                        nuanceNote = compoundRecord.nuanceNote,
                        matchedFromForm = "${leftRec.headword} + ${rightRec.headword}",
                        isExactLexiconMatch = false,
                        dictionaryRecords = listOf(compoundRecord),
                        isFound = true
                    )
                }
            }
        }
        return null
    }
}
