package com.example

import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkDao
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.data.local.FavoritePoemEntity
import com.example.data.local.FavoriteVerseEntity
import com.example.data.local.ReadPoemEntity
import com.example.data.local.ReadingStreakDayEntity
import com.example.data.repository.BiographyCatalog
import com.example.data.repository.IqbalArchiveCatalog
import com.example.data.repository.KalamRepository
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.MoodCuration
import com.example.model.UrduFontOption
import com.example.model.formatFormalCoupletReference
import com.example.ui.components.KalamIcons
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private class FakeBookmarkDao : BookmarkDao {
        private val verses = MutableStateFlow<List<FavoriteVerseEntity>>(emptyList())
        private val poems = MutableStateFlow<List<FavoritePoemEntity>>(emptyList())
        private val byaazCols = MutableStateFlow<List<ByaazCollectionEntity>>(emptyList())
        private val byaazItems = MutableStateFlow<List<ByaazItemEntity>>(emptyList())
        private val readPoems = MutableStateFlow<List<ReadPoemEntity>>(emptyList())
        private val streakDays = MutableStateFlow<List<ReadingStreakDayEntity>>(emptyList())
        private var nextColId = 1L

        override fun observeFavoriteVerses(): Flow<List<FavoriteVerseEntity>> = verses

        override suspend fun getFavoriteVerse(verseId: String): FavoriteVerseEntity? =
            verses.value.firstOrNull { it.verseId == verseId }

        override fun observeFavoritePoems(): Flow<List<FavoritePoemEntity>> = poems

        override suspend fun insertFavoriteVerse(entity: FavoriteVerseEntity) {
            verses.value = verses.value.filterNot { it.verseId == entity.verseId } + entity
        }

        override suspend fun deleteFavoriteVerse(verseId: String) {
            verses.value = verses.value.filterNot { it.verseId == verseId }
        }

        override suspend fun updateVerseNote(verseId: String, note: String) {
            verses.value = verses.value.map {
                if (it.verseId == verseId) it.copy(personalNote = note) else it
            }
        }

        override suspend fun insertFavoritePoem(entity: FavoritePoemEntity) {
            poems.value = poems.value.filterNot { it.poemId == entity.poemId } + entity
        }

        override suspend fun deleteFavoritePoem(poemId: String) {
            poems.value = poems.value.filterNot { it.poemId == poemId }
        }

        override fun observeByaazCollections(): Flow<List<ByaazCollectionEntity>> = byaazCols

        override fun observeAllByaazItems(): Flow<List<ByaazItemEntity>> = byaazItems

        override suspend fun insertByaazCollection(entity: ByaazCollectionEntity): Long {
            val id = if (entity.id == 0L) nextColId++ else entity.id
            byaazCols.value = byaazCols.value.filterNot { it.id == id } + entity.copy(id = id)
            return id
        }

        override suspend fun deleteByaazCollection(collectionId: Long) {
            byaazCols.value = byaazCols.value.filterNot { it.id == collectionId }
        }

        override suspend fun deleteByaazItemsForCollection(collectionId: Long) {
            byaazItems.value = byaazItems.value.filterNot { it.collectionId == collectionId }
        }

        override suspend fun insertByaazItem(entity: ByaazItemEntity) {
            byaazItems.value = byaazItems.value.filterNot {
                it.collectionId == entity.collectionId && it.verseId == entity.verseId
            } + entity
        }

        override suspend fun deleteByaazItem(collectionId: Long, verseId: String) {
            byaazItems.value = byaazItems.value.filterNot {
                it.collectionId == collectionId && it.verseId == verseId
            }
        }

        override fun observeReadPoems(): Flow<List<ReadPoemEntity>> = readPoems

        override suspend fun getReadPoem(poemId: String): ReadPoemEntity? =
            readPoems.value.firstOrNull { it.poemId == poemId }

        override suspend fun upsertReadPoem(entity: ReadPoemEntity) {
            readPoems.value = readPoems.value.filterNot { it.poemId == entity.poemId } + entity
        }

        override fun observeStreakDays(): Flow<List<ReadingStreakDayEntity>> = streakDays

        override suspend fun getStreakDay(epochDay: Long): ReadingStreakDayEntity? =
            streakDays.value.firstOrNull { it.epochDay == epochDay }

        override suspend fun upsertStreakDay(entity: ReadingStreakDayEntity) {
            streakDays.value = streakDays.value.filterNot { it.epochDay == entity.epochDay } + entity
        }
    }

    @Test
    fun ten_distinct_urdu_font_options_are_configured() {
        assertEquals(10, UrduFontOption.entries.size)
        assertTrue(UrduFontOption.entries.contains(UrduFontOption.NOTO_NASTALEEQ))
        val distinctResIds = UrduFontOption.entries.map { it.fontResId }.toSet()
        assertEquals(10, distinctResIds.size)
        val distinctIds = UrduFontOption.entries.map { it.id }.toSet()
        assertEquals(10, distinctIds.size)
        UrduFontOption.entries.forEach { option ->
            assertTrue(option.displayNameUrdu.isNotBlank())
            assertTrue(option.displayNameEnglish.isNotBlank())
            assertTrue(option.lineHeightMultiplier >= 1.6f)
            val fontFile = java.io.File("src/main/res/font/${option.id}.ttf")
            assertTrue("Missing font file ${fontFile.path}", fontFile.exists())
            assertTrue(
                "Font ${fontFile.name} is suspiciously small (${fontFile.length()} B), likely a Latin-only subset",
                fontFile.length() > 80_000L
            )
        }
    }

    @Test
    fun complete_kulliyat_books_and_poems_are_loaded_without_abridgment() {
        val repo = KalamRepository(FakeBookmarkDao())

        assertEquals(4, repo.urduBooks.size)
        assertEquals(7, repo.persianBooks.size)
        assertEquals(596, repo.urduPoems.size)
        assertEquals(972, repo.persianPoems.size)
        assertEquals(1568, repo.allPoems.size)

        repo.allPoems.forEach { poem ->
            assertFalse("Poem ${poem.id} has abridged title", poem.titleUrdu.contains("منتخب"))
            assertTrue("Poem ${poem.id} missing aboutUrdu", poem.aboutUrdu.isNotBlank())
            assertTrue("Poem ${poem.id} missing aboutEnglish", poem.aboutEnglish.isNotBlank())
            assertTrue("Poem ${poem.id} has no verses", poem.verses.isNotEmpty())
        }
    }

    @Test
    fun all_persian_verses_have_urdu_translations() {
        val repo = KalamRepository(FakeBookmarkDao())
        val persianVerseCount = repo.persianPoems.sumOf { it.verses.size }
        assertTrue(persianVerseCount >= 8200)

        val persianUrduCount = repo.persianPoems.sumOf { poem ->
            poem.verses.count { !it.urduTranslation.isNullOrEmpty() }
        }
        assertEquals(
            "Every Persian verse must have an Urdu translation",
            persianVerseCount,
            persianUrduCount
        )

        val dialogue = repo.getPoemById("persian_payam_mashregh_187")
        assertTrue(dialogue != null && dialogue.verses.size >= 6)
        assertTrue(dialogue!!.verses.any { v -> v.originalLines.any { it.contains("تو شب آفریدی") } })
    }

    @Test
    fun random_intekhab_e_khas_couplets_are_strictly_urdu() {
        val repo = KalamRepository(FakeBookmarkDao())
        repeat(25) {
            val (verse, poem) = repo.getRandomUrduCouplet()
            assertEquals(KalamLanguage.URDU, poem.language)
            assertEquals(poem.id, verse.poemId)
        }
    }

    @Test
    fun formal_couplet_copy_contains_only_couplet_title_book_and_iqbal() {
        val repo = KalamRepository(FakeBookmarkDao())
        val poem = repo.urduPoems.first()
        val verse = poem.verses.first()
        val formatted = formatFormalCoupletReference(verse, poem)

        assertTrue(formatted.contains(verse.originalLines.first()))
        assertTrue(formatted.contains(poem.titleUrdu))
        assertTrue(formatted.contains(poem.bookUrdu))
        assertTrue(formatted.contains("علامہ محمد اقبال"))
        assertFalse(formatted.contains("تشریح"))
        assertFalse(formatted.contains("http"))
    }

    @Test
    fun biography_and_v2_catalogs_are_complete_and_valid() {
        assertEquals(14, BiographyCatalog.sections.size)
        BiographyCatalog.sections.forEach { section ->
            assertTrue(section.titleUrdu.isNotBlank())
            assertTrue(section.bodyUrdu.isNotBlank())
            assertTrue(section.bodyEnglish.isNotBlank())
            assertTrue(section.highlights.isNotEmpty())
        }
        assertTrue(IqbalArchiveCatalog.conceptsLexicon.size >= 8)
    }

    @Test
    fun guillemets_and_choice_artifacts_are_completely_absent() {
        val repo = KalamRepository(FakeBookmarkDao())

        repo.allPoems.forEach { poem ->
            assertFalse("Poem ${poem.id} title contains guillemet", poem.titleUrdu.contains('\u00AB') || poem.titleUrdu.contains('\u00BB'))
            assertFalse("Poem ${poem.id} aboutUrdu contains guillemet", poem.aboutUrdu.contains('\u00AB') || poem.aboutUrdu.contains('\u00BB'))
            poem.verses.forEach { verse ->
                verse.originalLines.forEach { line ->
                    assertFalse("Verse ${verse.id} line contains guillemet", line.contains('\u00AB') || line.contains('\u00BB'))
                }
                verse.urduTranslation?.forEach { tr ->
                    assertFalse("Verse ${verse.id} Urdu translation contains guillemet", tr.contains('\u00AB') || tr.contains('\u00BB'))
                    assertFalse("Verse ${verse.id} Urdu translation contains ' / ' choice artifact: $tr", tr.contains(" / "))
                }
            }
        }

        BiographyCatalog.sections.forEach { section ->
            assertFalse("Bio ${section.id} contains guillemet", section.bodyUrdu.contains('\u00AB') || section.bodyUrdu.contains('\u00BB'))
        }

        IqbalArchiveCatalog.conceptsLexicon.forEach { entry ->
            assertFalse("Concept ${entry.id} contains guillemet", entry.overviewUrdu.contains('\u00AB') || entry.overviewUrdu.contains('\u00BB'))
            assertFalse("Concept ${entry.id} perspective contains guillemet", entry.khurramEllahiPerspectiveUrdu.contains('\u00AB') || entry.khurramEllahiPerspectiveUrdu.contains('\u00BB'))
        }
    }

    @Test
    fun search_byaaz_streak_and_bait_bazi_work_offline() = runBlocking {
        val repo = KalamRepository(FakeBookmarkDao())

        val shaheenMatches = repo.getPoems(query = "شاہیں")
        assertTrue(shaheenMatches.isNotEmpty())
        val normalizedMatches = repo.getPoems(query = "شاہين")
        assertTrue(normalizedMatches.isNotEmpty())

        val radif = repo.getRadifIndexGroups()
        assertTrue(radif.isNotEmpty())

        val firstPoem = repo.urduPoems.first()
        val firstVerse = firstPoem.verses.first()
        repo.toggleFavoriteVerse(firstVerse, currentlySaved = false)
        assertEquals(1, repo.observeFavoriteVerses().first().size)

        repo.savePersonalNoteForVerse(firstVerse, "یادگار شعر")
        assertEquals("یادگار شعر", repo.observeFavoriteVerses().first().first().personalNote)

        val colId = repo.createByaazCollection("سوزِ خودی")
        assertTrue(colId > 0)
        repo.addVerseToByaaz(colId, firstVerse.id, firstPoem.id)
        assertEquals(1, repo.observeAllByaazItems().first().size)
        repo.removeVerseFromByaaz(colId, firstVerse.id)
        assertTrue(repo.observeAllByaazItems().first().isEmpty())

        // Bait-Bazi is strictly restricted to already-read poems
        assertTrue(repo.buildBaitBaziQuestions(emptySet(), 5).isEmpty())
        repo.markPoemReadAndTrackStreak(firstPoem.id)
        val readIds = repo.observeReadPoems().first().map { it.poemId }.toSet()
        assertTrue(firstPoem.id in readIds)
        val questions = repo.buildBaitBaziQuestions(readIds, 5)
        assertTrue(questions.isNotEmpty())
        assertTrue(questions.all { it.poemId in readIds && it.options.size >= 2 })

        val streak = repo.computeStreakStatus(repo.observeStreakDays().first(), readIds.size)
        assertTrue(streak.readToday)
        assertEquals(1, streak.currentStreakDays)
        assertEquals("طالبِ اقبال", streak.rankTitleUrdu)
    }

    @Test
    fun rekhta_style_lughat_and_couplet_deck_work_cleanly() {
        val repo = KalamRepository(FakeBookmarkDao())
        val lughat = repo.lughatRepository

        assertTrue("Expected >=1000 Lughat entries, got ${lughat.entryCount()}", lughat.entryCount() >= 1000)

        val khudi = lughat.lookupWord("خودی")
        assertTrue(khudi.meaningsUrdu.isNotEmpty())
        assertTrue(khudi.isExactLexiconMatch)

        val sitaron = lughat.lookupWord("ستاروں")
        assertTrue(sitaron.meaningsUrdu.isNotEmpty() || sitaron.matchedFromForm != null)

        val khudiDeck = repo.buildCoupletDeck(mood = MoodCuration.KHUDI_POWER, limit = 15)
        assertTrue("Expected non-empty KHUDI_POWER deck", khudiDeck.isNotEmpty())
        val allDeck = repo.buildCoupletDeck(mood = MoodCuration.ALL, limit = 20)
        assertEquals(20, allDeck.size)
    }

    @Test
    fun kalam_icons_pack_builds_all_v2_vectors() {
        val allIcons = listOf(
            KalamIcons.KutubKhana,
            KalamIcons.KutubKhanaSelected,
            KalamIcons.Talash,
            KalamIcons.TalashSelected,
            KalamIcons.Pasandeeda,
            KalamIcons.PasandeedaSelected,
            KalamIcons.Taaruf,
            KalamIcons.TaarufSelected,
            KalamIcons.MihrabSun,
            KalamIcons.HilalMoon,
            KalamIcons.UrduDiwan,
            KalamIcons.QalamReed,
            KalamIcons.CalligraphyNib,
            KalamIcons.ChiraghLala,
            KalamIcons.LughatGem,
            KalamIcons.ShamsaBookmark,
            KalamIcons.ShamsaBookmarkFilled,
            KalamIcons.ParchmentCopy,
            KalamIcons.ParwazShare,
            KalamIcons.QalamNote,
            KalamIcons.TarjumaScroll,
            KalamIcons.HikmatSpark,
            KalamIcons.LughatBook,
            KalamIcons.RefreshCycle,
            KalamIcons.LastReadLantern,
            KalamIcons.VerifiedSeal,
            KalamIcons.OfflineVault,
            KalamIcons.BackArrowRtl,
            KalamIcons.ChevronLeftArc,
            KalamIcons.ChevronDownArc,
            KalamIcons.ClearCross,
            KalamIcons.EmptySearch,
            KalamIcons.DeckCards,
            KalamIcons.MoodSpark,
            KalamIcons.SpotlightFocus,
            KalamIcons.MenuLines,
            KalamIcons.ConceptLamp,
            KalamIcons.AudioVoice,
            KalamIcons.PlayTriangle,
            KalamIcons.PauseBars,
            KalamIcons.StreakFlame,
            KalamIcons.QuizScroll,
            KalamIcons.FullscreenExpand,
            KalamIcons.ByaazFolder,
            KalamIcons.RadifIndex,
            KalamIcons.PosterCard,
            KalamIcons.NotificationBell,
            KalamIcons.SepiaLeaf
        )

        assertTrue(allIcons.size >= 40)
        allIcons.forEach { vector ->
            assertEquals(24.dp, vector.defaultWidth)
            assertEquals(24.dp, vector.defaultHeight)
            assertTrue("Icon ${vector.name} has no vector paths", vector.root.size > 0)
        }
        assertTrue(KalamIcons.BackArrowRtl.autoMirror)
        assertTrue(KalamIcons.ChevronLeftArc.autoMirror)
    }
}
