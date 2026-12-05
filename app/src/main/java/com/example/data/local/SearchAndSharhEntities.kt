package com.example.data.local

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey

@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61)
@Entity(tableName = "poem_search_fts")
data class PoemFtsEntity(
    val poemId: String,
    val language: String,
    val bookUrdu: String,
    val category: String,
    val titleDisplay: String,
    val normalizedUrdu: String,
    val englishText: String,
    val romanText: String
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val queryText: String,
    val lastSearchedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sharh_entries",
    indices = [Index(value = ["poemId"])]
)
data class SharhEntryEntity(
    @PrimaryKey val id: String,
    val poemId: String,
    val coupletIndex: Int, // -1 = whole poem overview
    val lughatNotesJson: String,
    val mafhoom: String,
    val tashreeh: String,
    val background: String,
    val quranicRefsJson: String,
    val historicalRefsJson: String,
    val conceptIdsJson: String,
    val sourceId: String,
    val authorLabel: String,
    val reviewStatus: String,
    val language: String
)

@Entity(
    tableName = "sharh_words",
    indices = [Index(value = ["sharhId"])]
)
data class SharhWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sharhId: String,
    val word: String,
    val meaning: String,
    val origin: String
)

@Entity(tableName = "quran_refs")
data class QuranRefEntity(
    @PrimaryKey val id: String,
    val surah: String,
    val ayah: String,
    val arabicText: String,
    val urduMeaning: String,
    val sourceId: String
)

@Entity(tableName = "correction_drafts")
data class CorrectionDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val targetType: String,
    val bookUrdu: String,
    val poemId: String,
    val poemTitleUrdu: String,
    val coupletIndex: Int,
    val excerpt: String,
    val userNote: String,
    val createdAt: Long = System.currentTimeMillis()
)
