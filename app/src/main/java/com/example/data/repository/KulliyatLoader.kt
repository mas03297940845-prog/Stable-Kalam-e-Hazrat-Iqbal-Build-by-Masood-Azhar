package com.example.data.repository

import android.content.Context
import com.example.model.KalamBook
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.model.Verse
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader

object KulliyatLoader {

    private const val ASSET_NAME = "kulliyat_iqbal.dat"
    private const val LINE_SEP = "|||"

    @Volatile
    private var cachedPoems: List<Poem>? = null

    fun loadAllPoems(context: Context? = null): List<Poem> {
        cachedPoems?.let { return it }
        synchronized(this) {
            cachedPoems?.let { return it }
            val stream = openCorpusStream(context)
            val parsed = stream?.use { parseStream(it) } ?: emptyList()
            cachedPoems = parsed
            return parsed
        }
    }

    private fun openCorpusStream(context: Context?): InputStream? {
        if (context != null) {
            runCatching { return context.assets.open(ASSET_NAME) }
        }
        val candidateFiles = listOf(
            File("src/main/assets/$ASSET_NAME"),
            File("app/src/main/assets/$ASSET_NAME")
        )
        for (file in candidateFiles) {
            if (file.exists() && file.isFile) {
                return file.inputStream()
            }
        }
        return KulliyatLoader::class.java.classLoader?.getResourceAsStream(ASSET_NAME)
    }

    private fun parseStream(input: InputStream): List<Poem> {
        val poems = ArrayList<Poem>(1600)
        var currentPoemHeader: List<String>? = null
        var currentVerses = ArrayList<Verse>()

        fun flushCurrent() {
            val h = currentPoemHeader ?: return
            if (h.size >= 12) {
                val language = if (h[2] == "PERSIAN") KalamLanguage.PERSIAN else KalamLanguage.URDU
                val category = KalamCategory.entries.firstOrNull { it.name == h[3] } ?: KalamCategory.PHILOSOPHY
                poems.add(
                    Poem(
                        id = h[1],
                        language = language,
                        category = category,
                        titleUrdu = h[4],
                        titleEnglish = h[5],
                        bookUrdu = h[6],
                        bookEnglish = h[7],
                        year = h[8],
                        meterOrForm = h[9],
                        aboutUrdu = h[10],
                        aboutEnglish = h[11],
                        verses = currentVerses.toList()
                    )
                )
            }
            currentPoemHeader = null
            currentVerses = ArrayList()
        }

        BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
            var line: String? = reader.readLine()
            while (line != null) {
                if (line.startsWith("P\t")) {
                    flushCurrent()
                    currentPoemHeader = line.split('\t')
                } else if (line.startsWith("V\t") && currentPoemHeader != null) {
                    val cols = line.split('\t')
                    if (cols.size >= 6) {
                        val poemId = currentPoemHeader!![1]
                        val origLines = splitLines(cols[3])
                        val urLines = splitLines(cols[4]).takeIf { it.isNotEmpty() }
                        val enLines = splitLines(cols[5])
                        currentVerses.add(
                            Verse(
                                id = cols[1],
                                poemId = poemId,
                                index = cols[2].toIntOrNull() ?: (currentVerses.size + 1),
                                originalLines = origLines,
                                urduTranslation = urLines,
                                englishTranslation = enLines
                            )
                        )
                    }
                }
                line = reader.readLine()
            }
        }
        flushCurrent()
        return poems
    }

    private fun splitLines(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(LINE_SEP).map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun buildBooks(poems: List<Poem>, language: KalamLanguage): List<KalamBook> {
        val grouped = poems.filter { it.language == language }.groupBy { it.bookUrdu }
        return grouped.entries.mapIndexed { idx, (bookUrdu, list) ->
            val first = list.first()
            KalamBook(
                id = "${language.name.lowercase()}_book_$idx",
                language = language,
                titleUrdu = bookUrdu,
                titleEnglish = first.bookEnglish,
                spineTitleUrdu = spineNameFor(bookUrdu),
                year = first.year,
                poemCount = list.size,
                verseCount = list.sumOf { it.verses.size }
            )
        }
    }

    private fun spineNameFor(bookUrdu: String): String {
        return when {
            bookUrdu.contains("پس چہ باید کرد") -> "پس چہ باید کرد"
            else -> bookUrdu
        }
    }
}
