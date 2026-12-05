package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.data.local.BookmarkDao
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.data.local.FavoritePoemEntity
import com.example.data.local.FavoriteVerseEntity
import com.example.data.local.ReadPoemEntity
import com.example.data.local.ReadingStreakDayEntity
import com.example.data.repository.BiographyCatalog
import com.example.data.repository.KalamRepository
import com.example.data.repository.SourcesManifestRepository
import com.example.model.BioConfidence
import com.example.ui.screens.BiographyScreen
import com.example.ui.theme.KalamTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BiographyPipelineTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class NoOpBookmarkDao : BookmarkDao {
        override fun observeFavoriteVerses(): Flow<List<FavoriteVerseEntity>> = flowOf(emptyList())
        override suspend fun getFavoriteVerse(verseId: String): FavoriteVerseEntity? = null
        override fun observeFavoritePoems(): Flow<List<FavoritePoemEntity>> = flowOf(emptyList())
        override suspend fun insertFavoriteVerse(entity: FavoriteVerseEntity) = Unit
        override suspend fun deleteFavoriteVerse(verseId: String) = Unit
        override suspend fun updateVerseNote(verseId: String, note: String) = Unit
        override suspend fun insertFavoritePoem(entity: FavoritePoemEntity) = Unit
        override suspend fun deleteFavoritePoem(poemId: String) = Unit
        override fun observeByaazCollections(): Flow<List<ByaazCollectionEntity>> = flowOf(emptyList())
        override fun observeAllByaazItems(): Flow<List<ByaazItemEntity>> = flowOf(emptyList())
        override suspend fun insertByaazCollection(entity: ByaazCollectionEntity): Long = 1L
        override suspend fun deleteByaazCollection(collectionId: Long) = Unit
        override suspend fun deleteByaazItemsForCollection(collectionId: Long) = Unit
        override suspend fun insertByaazItem(entity: ByaazItemEntity) = Unit
        override suspend fun deleteByaazItem(collectionId: Long, verseId: String) = Unit
        override fun observeReadPoems(): Flow<List<ReadPoemEntity>> = flowOf(emptyList())
        override suspend fun getReadPoem(poemId: String): ReadPoemEntity? = null
        override suspend fun upsertReadPoem(entity: ReadPoemEntity) = Unit
        override fun observeStreakDays(): Flow<List<ReadingStreakDayEntity>> = flowOf(emptyList())
        override suspend fun getStreakDay(epochDay: Long): ReadingStreakDayEntity? = null
        override suspend fun upsertStreakDay(entity: ReadingStreakDayEntity) = Unit
    }

    @Test
    fun biography_has_14_source_cited_chapters_and_valid_corpus_links() {
        val repo = KalamRepository(NoOpBookmarkDao())
        val manifest = SourcesManifestRepository.loadManifest(null)
        val manifestIds = manifest.datasets.map { it.id }.toSet()

        assertEquals(14, BiographyCatalog.sections.size)
        assertTrue(BiographyCatalog.events.size >= 18)
        assertTrue(BiographyCatalog.people.size >= 14)
        assertTrue(BiographyCatalog.places.size >= 10)
        assertTrue(BiographyCatalog.works.size >= 14)

        BiographyCatalog.sections.forEach { sec ->
            assertTrue("Section ${sec.id} must cite at least one source", sec.sources.isNotEmpty())
            sec.sources.forEach { ref ->
                assertTrue("Unknown manifest id ${ref.manifestSourceId}", ref.manifestSourceId in manifestIds)
            }
            assertFalse("Section ${sec.id} contains guillemet", sec.bodyUrdu.contains('\u00AB') || sec.bodyUrdu.contains('\u00BB'))
            sec.linkedPoemIds.forEach { pid ->
                assertNotNull("Section ${sec.id} references invalid poem $pid", repo.getPoemById(pid))
            }
        }

        BiographyCatalog.events.forEach { ev ->
            assertTrue("Event ${ev.id} must cite at least one source", ev.sources.isNotEmpty())
            ev.sources.forEach { ref ->
                assertTrue("Event ${ev.id} unknown manifest id ${ref.manifestSourceId}", ref.manifestSourceId in manifestIds)
            }
            assertFalse("Event ${ev.id} contains guillemet", ev.summaryUrdu.contains('\u00AB') || ev.summaryUrdu.contains('\u00BB'))
            ev.linkedPoemIds.forEach { pid ->
                assertNotNull("Event ${ev.id} references invalid poem $pid", repo.getPoemById(pid))
            }
        }

        val birth = BiographyCatalog.events.first { it.id == "ev_birth_sialkot" }
        assertEquals(BioConfidence.DISPUTED, birth.confidence)
        assertTrue(birth.needsReview)
        assertNotNull(birth.disputedNoteUrdu)

        val allahabad = BiographyCatalog.events.first { it.id == "ev_allahabad_address_1930" }
        assertEquals(BioConfidence.DISPUTED, allahabad.confidence)
        assertTrue(allahabad.needsReview)
    }

    @Test
    fun this_day_in_iqbal_matches_anniversaries_and_handles_other_dates() {
        val birthMatch = BiographyCatalog.getEventForDate(11, 9, dayOfYear = 313)
        assertTrue(birthMatch.isExactDayMatch)
        assertEquals("ev_birth_sialkot", birthMatch.event.id)

        val wafatMatch = BiographyCatalog.getEventForDate(4, 21, dayOfYear = 111)
        assertTrue(wafatMatch.isExactDayMatch)
        assertEquals("ev_passing_lahore_1938", wafatMatch.event.id)

        val regularDay = BiographyCatalog.getEventForDate(6, 15, dayOfYear = 166)
        assertFalse(regularDay.isExactDayMatch)
        assertTrue(regularDay.event.summaryUrdu.isNotBlank())
    }

    @Test
    fun biography_screen_switches_timeline_map_people_and_works_tabs() {
        composeRule.setContent {
            KalamTheme {
                BiographyScreen(
                    sections = BiographyCatalog.sections,
                    onOpenBook = {},
                    onOpenPoem = {}
                )
            }
        }

        // Chapters & timeline visible initially
        composeRule.onNodeWithTag("bio_tab_timeline").assertIsDisplayed()
        composeRule.onNodeWithTag("bio_timeline_list")
            .performScrollToNode(hasTestTag("bio_section_bio_ch1_sialkot"))
        composeRule.onNodeWithTag("bio_section_bio_ch1_sialkot").assertIsDisplayed()

        // Filter by travel theme -> brings Chapter 3 / Chapter 8 to the top
        composeRule.onNodeWithTag("bio_timeline_list").performScrollToNode(hasTestTag("bio_theme_travel"))
        composeRule.onNodeWithTag("bio_theme_travel").performScrollTo().performClick()
        composeRule.onNodeWithTag("bio_timeline_list")
            .performScrollToNode(hasTestTag("bio_section_bio_ch3_europe"))
        composeRule.onNodeWithTag("bio_section_bio_ch3_europe").assertIsDisplayed()

        // Switch to Offline Travel Map tab and tap Cordoba pin
        composeRule.onNodeWithTag("bio_tab_map").performScrollTo().performClick()
        composeRule.onNodeWithTag("bio_offline_map_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("map_pin_pin_cordoba").performClick()
        composeRule.onNodeWithTag("bio_map_list").performScrollToNode(hasTestTag("map_selected_city_card"))
        composeRule.onNodeWithTag("map_selected_city_card").assertIsDisplayed()

        // Switch to People Index tab
        composeRule.onNodeWithTag("bio_tab_people").performScrollTo().performClick()
        composeRule.onNodeWithTag("bio_person_sheikh_noor_muhammad").assertIsDisplayed()

        // Switch to Bibliography tab
        composeRule.onNodeWithTag("bio_tab_works").performScrollTo().performClick()
        composeRule.onNodeWithTag("bio_work_work_ilm_ul_iqtisad").assertIsDisplayed()
    }
}
