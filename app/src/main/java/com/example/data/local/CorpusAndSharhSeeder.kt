package com.example.data.local

import android.content.Context
import androidx.room.withTransaction
import com.example.data.repository.SharhSeedLoader
import com.example.model.Poem
import com.example.util.UrduTextNormalizer
import org.json.JSONArray
import org.json.JSONObject

/**
 * Populates Room FTS4 search index and validated Sharh / Quran seed tables idempotently
 * on background IO dispatch without blocking cold start.
 */
object CorpusAndSharhSeeder {

    suspend fun ensureSeeded(
        db: AppDatabase,
        poems: List<Poem>,
        context: Context?
    ) {
        val searchDao = db.searchDao()
        val sharhDao = db.sharhDao()

        if (poems.isNotEmpty() && searchDao.getIndexedPoemCount() < poems.size) {
            val ftsRows = poems.map { poem ->
                val rawUrdu = buildString(512) {
                    append(poem.titleUrdu).append('\n')
                    append(poem.bookUrdu).append('\n')
                    append(poem.category.titleUrdu).append('\n')
                    poem.verses.forEach { verse ->
                        verse.originalLines.forEach { append(it).append('\n') }
                        verse.urduTranslation?.forEach { append(it).append('\n') }
                    }
                }
                val rawEn = buildString(256) {
                    append(poem.titleEnglish).append('\n')
                    append(poem.bookEnglish).append('\n')
                    poem.verses.forEach { verse ->
                        verse.englishTranslation.forEach { append(it).append('\n') }
                    }
                }
                val normalizedUrdu = UrduTextNormalizer.buildFtsUrduColumn(rawUrdu)
                val romanText = UrduTextNormalizer.toRomanUrduTokens(
                    poem.titleUrdu + " " + poem.verses.joinToString(" ") {
                        it.originalLines.joinToString(" ")
                    }
                )
                PoemFtsEntity(
                    poemId = poem.id,
                    language = poem.language.name,
                    bookUrdu = poem.bookUrdu,
                    category = poem.category.name,
                    titleDisplay = poem.titleUrdu,
                    normalizedUrdu = normalizedUrdu,
                    englishText = rawEn.lowercase(),
                    romanText = romanText
                )
            }
            db.withTransaction {
                searchDao.clearFtsIndex()
                ftsRows.chunked(250).forEach { chunk ->
                    searchDao.insertFtsPoems(chunk)
                }
            }
        }

        if (sharhDao.getSharhCount() == 0) {
            val bundle = SharhSeedLoader.loadValidatedSeed(context)
            if (bundle.entries.isNotEmpty() || bundle.quranRefs.isNotEmpty()) {
                val entryEntities = ArrayList<SharhEntryEntity>(bundle.entries.size)
                val wordEntities = ArrayList<SharhWordEntity>(bundle.entries.size * 2)

                bundle.entries.forEach { entry ->
                    val wordsJson = JSONArray().apply {
                        entry.words.forEach { w ->
                            put(JSONObject().apply {
                                put("word", w.word)
                                put("meaning", w.meaning)
                                put("origin", w.origin)
                            })
                        }
                    }.toString()

                    val quranJson = JSONArray().apply {
                        entry.quranicRefs.forEach { q ->
                            put(JSONObject().apply {
                                put("id", q.id)
                                put("surah", q.surah)
                                put("ayah", q.ayah)
                                put("arabicText", q.arabicText)
                                put("urduMeaning", q.urduMeaning)
                                put("sourceId", q.sourceId)
                            })
                        }
                    }.toString()

                    val histJson = JSONArray().apply {
                        entry.historicalRefs.forEach { h ->
                            put(JSONObject().apply {
                                put("sectionId", h.sectionId)
                                put("label", h.label)
                            })
                        }
                    }.toString()

                    val conceptsJson = JSONArray().apply {
                        entry.conceptIds.forEach { put(it) }
                    }.toString()

                    entryEntities.add(
                        SharhEntryEntity(
                            id = entry.id,
                            poemId = entry.poemId,
                            coupletIndex = entry.coupletIndex,
                            lughatNotesJson = wordsJson,
                            mafhoom = entry.mafhoom,
                            tashreeh = entry.tashreeh,
                            background = entry.background,
                            quranicRefsJson = quranJson,
                            historicalRefsJson = histJson,
                            conceptIdsJson = conceptsJson,
                            sourceId = entry.sourceId,
                            authorLabel = entry.authorLabel,
                            reviewStatus = entry.reviewStatus.raw,
                            language = entry.language
                        )
                    )

                    entry.words.forEach { w ->
                        wordEntities.add(
                            SharhWordEntity(
                                sharhId = entry.id,
                                word = w.word,
                                meaning = w.meaning,
                                origin = w.origin
                            )
                        )
                    }
                }

                val quranEntities = bundle.quranRefs.map { q ->
                    QuranRefEntity(
                        id = q.id,
                        surah = q.surah,
                        ayah = q.ayah,
                        arabicText = q.arabicText,
                        urduMeaning = q.urduMeaning,
                        sourceId = q.sourceId
                    )
                }

                db.withTransaction {
                    if (quranEntities.isNotEmpty()) {
                        sharhDao.insertQuranRefs(quranEntities)
                    }
                    if (entryEntities.isNotEmpty()) {
                        sharhDao.insertSharhEntries(entryEntities)
                    }
                    if (wordEntities.isNotEmpty()) {
                        sharhDao.insertSharhWords(wordEntities)
                    }
                }
            }
        }
    }
}
