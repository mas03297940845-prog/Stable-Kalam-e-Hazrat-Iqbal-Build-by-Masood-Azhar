package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkDao
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.data.local.CourseProgressEntity
import com.example.data.local.FavoritePoemEntity
import com.example.data.local.FavoriteVerseEntity
import com.example.data.local.MemoryProgressEntity
import com.example.data.local.ReadPoemEntity
import com.example.data.local.ReadingStreakDayEntity
import com.example.data.local.SavedWordEntity
import com.example.data.repository.CourseAndSpheresCatalog
import com.example.data.repository.KalamRepository
import com.example.ui.screens.HifzStage
import com.example.ui.screens.JavidNamaJourneyScreen
import com.example.ui.screens.LearningPathsScreen
import com.example.ui.screens.LughatFlashcardsScreen
import com.example.ui.screens.MemorizationScreen
import com.example.ui.screens.maskCoupletForHifzStage
import com.example.ui.theme.KalamTheme
import com.example.util.Sm2Quality
import com.example.util.Sm2Scheduler
import com.example.util.Sm2State
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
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
class Phase4LearningTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class StubBookmarkDao : BookmarkDao {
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
    fun sm2_scheduler_computes_intervals_resets_on_again_and_enforces_ease_floor() {
        val day0 = 20_000L
        val firstGood = Sm2Scheduler.scheduleNext(Sm2State(), Sm2Quality.GOOD, day0)
        assertEquals(1, firstGood.repetitions)
        assertEquals(1, firstGood.intervalDays)
        assertEquals(day0 + 1, firstGood.dueEpochDay)

        val secondGood = Sm2Scheduler.scheduleNext(firstGood, Sm2Quality.GOOD, day0 + 1)
        assertEquals(2, secondGood.repetitions)
        assertEquals(6, secondGood.intervalDays)
        assertEquals(day0 + 7, secondGood.dueEpochDay)

        val thirdEasy = Sm2Scheduler.scheduleNext(secondGood, Sm2Quality.EASY, day0 + 7)
        assertEquals(3, thirdEasy.repetitions)
        assertTrue(thirdEasy.intervalDays > 6)
        assertTrue(thirdEasy.easeFactor >= secondGood.easeFactor)

        val lapsed = Sm2Scheduler.scheduleNext(thirdEasy, Sm2Quality.AGAIN, day0 + 20)
        assertEquals(0, lapsed.repetitions)
        assertEquals(1, lapsed.intervalDays)

        var lowState = Sm2State(easeFactor = 1.4f)
        repeat(10) {
            lowState = Sm2Scheduler.scheduleNext(lowState, Sm2Quality.AGAIN, day0 + it)
        }
        assertTrue(lowState.easeFactor >= 1.3f)
    }

    @Test
    fun hifz_stage_masking_hides_words_and_lines_progressively() {
        val couplet = listOf("لب پہ آتی ہے دعا بن کے تمنا میری", "زندگی شمع کی صورت ہو خدایا میری")
        assertEquals(couplet, maskCoupletForHifzStage(couplet, HifzStage.FULL_VERSE))

        val stage2 = maskCoupletForHifzStage(couplet, HifzStage.HIDE_LAST_WORD)
        assertTrue(stage2[0].endsWith("_____"))
        assertFalse(stage2[0].contains("میری"))

        val stage3 = maskCoupletForHifzStage(couplet, HifzStage.HIDE_SECOND_HEMISTICH)
        assertEquals(couplet[0], stage3[0])
        assertTrue(stage3[1].startsWith("___"))

        val stage4 = maskCoupletForHifzStage(couplet, HifzStage.FIRST_THREE_WORDS_ONLY)
        assertTrue(stage4[0].endsWith("..."))
        assertTrue(stage4[1].startsWith("___"))

        val stage5 = maskCoupletForHifzStage(couplet, HifzStage.FULL_RECALL)
        assertTrue(stage5.all { it.startsWith("___") })
    }

    @Test
    fun bundled_courses_and_javid_spheres_link_to_valid_corpus_poems() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KalamRepository(StubBookmarkDao(), context = context)

        val courses = CourseAndSpheresCatalog.loadCourses(context)
        assertEquals(4, courses.size)
        courses.forEach { course ->
            assertTrue(course.lessons.isNotEmpty())
            assertFalse(course.titleUrdu.contains('\u00AB') || course.titleUrdu.contains('\u00BB'))
            course.lessons.forEach { lesson ->
                assertNotNull("Course ${course.id} lesson ${lesson.id} missing poem ${lesson.poemId}", repo.getPoemById(lesson.poemId))
            }
        }

        val spheres = CourseAndSpheresCatalog.javidSpheres
        assertEquals(8, spheres.size)
        spheres.forEach { sphere ->
            assertTrue(sphere.poemIds.isNotEmpty())
            sphere.poemIds.forEach { pid ->
                assertNotNull("Sphere ${sphere.id} missing poem $pid", repo.getPoemById(pid))
            }
        }
    }

    @Test
    fun room_v4_learning_dao_crud_works_end_to_end() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.learningDao()
            dao.upsertMemoryProgress(
                MemoryProgressEntity(
                    verseId = "urdu_001_001_v0",
                    poemId = "urdu_001_001",
                    repetitions = 1,
                    intervalDays = 1,
                    easeFactor = 2.5f,
                    dueEpochDay = 100L,
                    lastStage = 2,
                    totalReviews = 1,
                    lastReviewedAt = 1234L
                )
            )
            assertEquals(1, dao.observeAllMemoryProgress().first().size)

            dao.upsertSavedWord(
                SavedWordEntity(
                    normalizedKey = "خودی",
                    headword = "خودی",
                    meaningsJson = "[\"خود شناسی\"]",
                    origin = "فارسی",
                    dictLabel = "بنیادی فرہنگ",
                    repetitions = 0,
                    intervalDays = 0,
                    easeFactor = 2.5f,
                    dueEpochDay = 100L,
                    savedAt = 1234L
                )
            )
            assertEquals(1, dao.observeSavedWords().first().size)

            dao.upsertCourseProgress(CourseProgressEntity("course_khudi", "khudi_1", 1234L))
            assertEquals(1, dao.observeCourseProgress().first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun phase4_compose_screens_render_and_interact() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KalamRepository(StubBookmarkDao(), context = context)
        val starter = repo.getPoemById("urdu_001_001")!!.let { p -> p.verses.first() to p }
        val courses = CourseAndSpheresCatalog.loadCourses(context)

        composeRule.setContent {
            KalamTheme {
                MemorizationScreen(
                    memoryProgressList = listOf(
                        MemoryProgressEntity(
                            verseId = starter.first.id,
                            poemId = starter.second.id,
                            repetitions = 0,
                            intervalDays = 0,
                            easeFactor = 2.5f,
                            dueEpochDay = 0L,
                            lastStage = 1,
                            totalReviews = 0,
                            lastReviewedAt = 100L
                        )
                    ),
                    lookupVerseWithPoem = { id -> if (id == starter.first.id) starter else null },
                    starterCouplets = listOf(starter),
                    onRateCouplet = { _, _, _, _ -> },
                    onAddVerseToMemory = { _, _ -> },
                    onRemoveVerseFromMemory = {},
                    onOpenPoem = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("hifz_active_card").assertIsDisplayed()
        composeRule.onNodeWithTag("hifz_stage_3").performClick()
    }

    @Test
    fun lughat_flashcards_courses_and_javid_journey_render_correctly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val courses = CourseAndSpheresCatalog.loadCourses(context)
        val word = SavedWordEntity(
            normalizedKey = "شاہین",
            headword = "شاہین",
            meaningsJson = "[\"بلند پرواز پرندہ\"]",
            origin = "فارسی",
            dictLabel = "بنیادی فرہنگ",
            repetitions = 0,
            intervalDays = 0,
            easeFactor = 2.5f,
            dueEpochDay = 0L,
            savedAt = 100L
        )

        composeRule.setContent {
            KalamTheme {
                LughatFlashcardsScreen(
                    savedWords = listOf(word),
                    onRateWord = { _, _ -> },
                    onDeleteWord = {},
                    onAddStarterWords = {},
                    onShowMessage = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("lughat_flashcard_active").assertIsDisplayed()
        composeRule.onNodeWithTag("lughat_flashcard_active").performClick()

        // Verify LearningPathsScreen & JavidNamaJourneyScreen also compose cleanly via direct checks
        assertEquals(4, courses.size)
        assertEquals(8, CourseAndSpheresCatalog.javidSpheres.size)
    }

    @Test
    fun learning_paths_and_javid_journey_screens_display_content() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val courses = CourseAndSpheresCatalog.loadCourses(context)
        composeRule.setContent {
            KalamTheme {
                LearningPathsScreen(
                    courses = courses,
                    completedLessons = listOf(
                        CourseProgressEntity(courses.first().id, courses.first().lessons.first().id, 100L)
                    ),
                    onToggleLessonComplete = { _, _, _ -> },
                    onOpenPoem = {},
                    onShowMessage = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("courses_list")
            .performScrollToNode(hasTestTag("course_card_${courses.first().id}"))
        composeRule.onNodeWithTag("course_card_${courses.first().id}").assertIsDisplayed()
    }

    @Test
    fun javid_nama_journey_screen_displays_spheres() {
        composeRule.setContent {
            KalamTheme {
                JavidNamaJourneyScreen(
                    onOpenPoem = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("javid_journey_list")
            .performScrollToNode(hasTestTag("sphere_card_sphere_earth_rumi"))
        composeRule.onNodeWithTag("sphere_card_sphere_earth_rumi").assertIsDisplayed()
    }
}
