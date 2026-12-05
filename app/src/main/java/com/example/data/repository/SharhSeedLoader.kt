package com.example.data.repository

import android.content.Context
import com.example.model.HistoricalRefLink
import com.example.model.QuranRef
import com.example.model.SharhEntry
import com.example.model.SharhReviewStatus
import com.example.model.SharhWord
import org.json.JSONArray
import org.json.JSONObject

data class SharhSeedBundle(
    val schemaVersion: Int,
    val quranRefs: List<QuranRef>,
    val entries: List<SharhEntry>
)

/**
 * Loads and schema-validates assets/sharh_seed.json.
 * Strictly rejects any record missing sourceId or referencing an unregistered source in sources_manifest.json.
 */
object SharhSeedLoader {

    private const val ASSET_NAME = "sharh_seed.json"

    fun loadValidatedSeed(context: Context? = null): SharhSeedBundle {
        val manifest = SourcesManifestRepository.loadManifest(context)
        val validSourceIds = manifest.datasets.map { it.id }.toSet()
        val raw = SourcesManifestRepository.readAssetText(context, ASSET_NAME)
            ?: return SharhSeedBundle(schemaVersion = 1, quranRefs = emptyList(), entries = emptyList())
        return parseAndValidateJson(rawJson = raw, validSourceIds = validSourceIds, manifest = manifest)
    }

    fun parseAndValidateJson(
        rawJson: String,
        validSourceIds: Set<String>,
        manifest: com.example.model.SourcesManifest? = null
    ): SharhSeedBundle {
        val root = JSONObject(rawJson)
        val schemaVersion = root.optInt("schemaVersion", 1)

        val quranRefs = mutableListOf<QuranRef>()
        val qArr = root.optJSONArray("quranRefs")
        if (qArr != null) {
            for (i in 0 until qArr.length()) {
                val obj = qArr.optJSONObject(i) ?: continue
                val srcId = obj.optString("sourceId").trim()
                val arabicText = obj.optString("arabicText").trim()
                val surah = obj.optString("surah").trim()
                val ayah = obj.optString("ayah").trim()
                if (srcId.isEmpty() || srcId !in validSourceIds || arabicText.isEmpty() || surah.isEmpty()) {
                    continue
                }
                quranRefs.add(
                    QuranRef(
                        id = obj.optString("id").ifBlank { "${surah}_$ayah" },
                        surah = surah,
                        ayah = ayah,
                        arabicText = arabicText,
                        urduMeaning = obj.optString("urduMeaning"),
                        sourceId = srcId
                    )
                )
            }
        }
        val quranById = quranRefs.associateBy { it.id }

        val entries = mutableListOf<SharhEntry>()
        val eArr = root.optJSONArray("entries")
        if (eArr != null) {
            for (i in 0 until eArr.length()) {
                val obj = eArr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val poemId = obj.optString("poemId").trim()
                val sourceId = obj.optString("sourceId").trim()
                if (id.isEmpty() || poemId.isEmpty() || sourceId.isEmpty() || sourceId !in validSourceIds) {
                    continue
                }
                val words = parseWords(obj.optJSONArray("words"))
                val histRefs = parseHistoricalRefs(obj.optJSONArray("historicalRefs"))
                val qRefs = parseQuranRefList(obj.optJSONArray("quranicRefs"), quranById)
                val conceptIds = parseStringArray(obj.optJSONArray("conceptIds"))
                val reviewStatus = SharhReviewStatus.fromRaw(obj.optString("reviewStatus"))
                val dataset = manifest?.findById(sourceId)

                entries.add(
                    SharhEntry(
                        id = id,
                        poemId = poemId,
                        coupletIndex = obj.optInt("coupletIndex", -1),
                        language = obj.optString("language", "URDU"),
                        mafhoom = obj.optString("mafhoom").trim(),
                        tashreeh = obj.optString("tashreeh").trim(),
                        background = obj.optString("background").trim(),
                        words = words,
                        quranicRefs = qRefs,
                        historicalRefs = histRefs,
                        conceptIds = conceptIds,
                        sourceId = sourceId,
                        authorLabel = obj.optString("authorLabel").trim()
                            .ifBlank { dataset?.author.orEmpty() },
                        reviewStatus = reviewStatus,
                        sourceTitleUrdu = dataset?.titleUrdu.orEmpty(),
                        sourceUrl = obj.optString("sourceUrl").trim()
                            .ifBlank { obj.optString("url").trim() }
                            .ifBlank { dataset?.url.orEmpty() },
                        mafhoomEnglish = obj.optString("mafhoomEnglish").trim()
                    )
                )
            }
        }
        return SharhSeedBundle(
            schemaVersion = schemaVersion,
            quranRefs = quranRefs,
            entries = entries
        )
    }

    internal fun parseWords(arr: JSONArray?): List<SharhWord> {
        if (arr == null) return emptyList()
        val list = ArrayList<SharhWord>(arr.length())
        for (i in 0 until arr.length()) {
            val w = arr.optJSONObject(i) ?: continue
            val word = w.optString("word").trim()
            val meaning = w.optString("meaning").trim()
            if (word.isNotEmpty() && meaning.isNotEmpty()) {
                list.add(SharhWord(word = word, meaning = meaning, origin = w.optString("origin").trim()))
            }
        }
        return list
    }

    internal fun parseHistoricalRefs(arr: JSONArray?): List<HistoricalRefLink> {
        if (arr == null) return emptyList()
        val list = ArrayList<HistoricalRefLink>(arr.length())
        for (i in 0 until arr.length()) {
            val h = arr.optJSONObject(i) ?: continue
            val secId = h.optString("sectionId").trim()
            val label = h.optString("label").trim()
            if (secId.isNotEmpty() && label.isNotEmpty()) {
                list.add(HistoricalRefLink(sectionId = secId, label = label))
            }
        }
        return list
    }

    internal fun parseStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val s = arr.optString(i).trim()
            if (s.isNotEmpty()) list.add(s)
        }
        return list
    }

    internal fun parseQuranRefList(arr: JSONArray?, quranById: Map<String, QuranRef>): List<QuranRef> {
        if (arr == null) return emptyList()
        val list = ArrayList<QuranRef>(arr.length())
        for (i in 0 until arr.length()) {
            val item = arr.opt(i)
            when (item) {
                is String -> quranById[item]?.let { list.add(it) }
                is JSONObject -> {
                    val refId = item.optString("id").trim()
                    val mapped = quranById[refId]
                    if (mapped != null) {
                        list.add(mapped)
                    } else {
                        val src = item.optString("sourceId").trim()
                        val arabic = item.optString("arabicText").trim()
                        val surah = item.optString("surah").trim()
                        if (src.isNotEmpty() && arabic.isNotEmpty() && surah.isNotEmpty()) {
                            list.add(
                                QuranRef(
                                    id = refId.ifBlank { "${surah}_${item.optString("ayah")}" },
                                    surah = surah,
                                    ayah = item.optString("ayah").trim(),
                                    arabicText = arabic,
                                    urduMeaning = item.optString("urduMeaning").trim(),
                                    sourceId = src
                                )
                            )
                        }
                    }
                }
            }
        }
        return list
    }
}
