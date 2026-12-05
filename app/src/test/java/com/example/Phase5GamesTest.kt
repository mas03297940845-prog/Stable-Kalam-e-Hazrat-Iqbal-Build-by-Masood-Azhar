package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.BadgeEntity
import com.example.data.local.BookmarkDao
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.data.local.FavoritePoemEntity
import com.example.data.local.FavoriteVerseEntity
import com.example.data.local.GameSessionEntity
import com.example.data.local.GameStatEntity
import com.example.data.local.ReadPoemEntity
import com.example.data.local.ReadingStreakDayEntity
import com.example.data.repository.KalamRepository
import com.example.data.repository.LughatRepository
import com.example.ui.screens.ActiveGameRoundState
import com.example.ui.screens.GamesHubScreen
import com.example.ui.theme.KalamTheme
import com.example.util.GameEngine
import com.example.util.GameModeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase5GamesTest {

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
    fun all_13_game_modes_generate_valid_questions_without_guillemets() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KalamRepository(StubBookmarkDao(), context = context)
        val lughatQuiz = LughatRepository(context).getQuizItems(100)
        val reviewedProsody = GameEngine.getReviewedProsodyEntries(context)

        assertEquals(13, GameModeId.entries.size)
        assertEquals(8, reviewedProsody.size)
        assertTrue(reviewedProsody.all { it.reviewStatus == "reviewed" })
        assertTrue(lughatQuiz.size >= 15)

        for (mode in GameModeId.entries) {
            val questions = GameEngine.buildQuestions(
                mode = mode,
                poems = repo.allPoems,
                concepts = repo.conceptsLexicon,
                lughatQuizPool = lughatQuiz,
                reviewedProsody = reviewedProsody,
                epochDay = 20_500L,
                questionCount = 5
            )
            assertTrue("Expected non-empty questions for ${mode.name}", questions.isNotEmpty())
            questions.forEach { q ->
                assertTrue("Expected >= 2 options for ${q.id}", q.options.size >= 2)
                assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in q.options.indices)
                assertFalse("Guillemet in prompt for ${q.id}", q.promptLabelUrdu.contains('«') || q.promptLabelUrdu.contains('»'))
                assertFalse("Guillemet in mainText for ${q.id}", q.mainTextUrdu.contains('«') || q.mainTextUrdu.contains('»'))
                assertFalse("Guillemet in explanation for ${q.id}", q.explanationUrdu.contains('«') || q.explanationUrdu.contains('»'))
                q.options.forEach { opt ->
                    assertFalse("Guillemet in option for ${q.id}", opt.contains('«') || opt.contains('»'))
                }
            }
        }
    }

    @Test
    fun qafia_radif_hunter_excludes_needs_review_and_daily_is_deterministic() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KalamRepository(StubBookmarkDao(), context = context)
        val lughatQuiz = LughatRepository(context).getQuizItems(80)
        val allProsody = GameEngine.loadProsodyEntries(context)
        val reviewedProsody = GameEngine.getReviewedProsodyEntries(context)

        assertEquals(128, allProsody.size)
        assertEquals(8, reviewedProsody.size)
        val reviewedIds = reviewedProsody.map { it.poemId }.toSet()

        val qafiaQuestions = GameEngine.buildQuestions(
            mode = GameModeId.QAFIA_RADIF_HUNTER,
            poems = repo.allPoems,
            concepts = repo.conceptsLexicon,
            lughatQuizPool = lughatQuiz,
            reviewedProsody = reviewedProsody,
            questionCount = 8
        )
        assertTrue(qafiaQuestions.isNotEmpty())
        qafiaQuestions.forEach { q ->
            assertTrue("Expected reviewed poemId only, got ${q.sourcePoemId}", q.sourcePoemId in reviewedIds)
        }

        val dayA1 = GameEngine.buildQuestions(
            mode = GameModeId.DAILY_CHALLENGE,
            poems = repo.allPoems,
            concepts = repo.conceptsLexicon,
            lughatQuizPool = lughatQuiz,
            reviewedProsody = reviewedProsody,
            epochDay = 20_511L
        )
        val dayA2 = GameEngine.buildQuestions(
            mode = GameModeId.DAILY_CHALLENGE,
            poems = repo.allPoems,
            concepts = repo.conceptsLexicon,
            lughatQuizPool = lughatQuiz,
            reviewedProsody = reviewedProsody,
            epochDay = 20_511L
        )
        assertEquals(dayA1.map { it.mainTextUrdu }, dayA2.map { it.mainTextUrdu })
    }

    @Test
    fun khudi_level_and_badges_and_room_v5_game_dao_work() = runBlocking {
        val lvl1 = GameEngine.computeKhudiLevel(0)
        val lvl4 = GameEngine.computeKhudiLevel(520)
        assertEquals(1, lvl1.level)
        assertEquals(4, lvl4.level)

        val badges = GameEngine.evaluateUnlockedBadges(
            totalXp = 300,
            gamesPlayed = 2,
            bestStreak = 5,
            modeId = GameModeId.QAFIA_RADIF_HUNTER.id,
            score = 5,
            totalQuestions = 5,
            isDailyCompleted = true
        )
        val badgeIds = badges.map { it.badgeId }.toSet()
        assertTrue("badge_first_step" in badgeIds)
        assertTrue("badge_perfect_round" in badgeIds)
        assertTrue("badge_streak_5" in badgeIds)
        assertTrue("badge_khudi_250" in badgeIds)
        assertTrue("badge_daily_winner" in badgeIds)
        assertTrue("badge_arooz_master" in badgeIds)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.gameDao()
            dao.upsertGlobalStats(GameStatEntity(totalXp = 120, gamesPlayed = 3, bestStreak = 5, dailyCompletedDay = 20500L))
            dao.insertSession(GameSessionEntity(gameModeId = GameModeId.MISRA_COMPLETION.id, score = 5, totalQuestions = 5, xpEarned = 95, durationSeconds = 30))
            dao.insertBadge(BadgeEntity("badge_first_step", "آغازِ سفر", "پہلی مشق"))
            assertEquals(120, dao.observeGlobalStats().first()?.totalXp)
            assertEquals(1, dao.observeRecentSessions().first().size)
            assertEquals(1, dao.observeBadges().first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun games_hub_and_round_compose_ui_interact_properly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = KalamRepository(StubBookmarkDao(), context = context)
        val questions = GameEngine.buildQuestions(
            mode = GameModeId.MISRA_COMPLETION,
            poems = repo.allPoems,
            concepts = repo.conceptsLexicon,
            lughatQuizPool = emptyList(),
            reviewedProsody = emptyList(),
            questionCount = 2
        )

        var activeRoundState by mutableStateOf<ActiveGameRoundState?>(null)

        composeRule.setContent {
            KalamTheme {
                GamesHubScreen(
                    globalStats = GameStatEntity(totalXp = 140, gamesPlayed = 3, bestStreak = 4),
                    recentSessions = emptyList(),
                    unlockedBadges = listOf(BadgeEntity("badge_first_step", "آغازِ سفر", "پہلی مشق")),
                    activeRound = activeRoundState,
                    reviewedProsodyCount = 8,
                    onStartGame = {
                        activeRoundState = ActiveGameRoundState(
                            mode = GameModeId.MISRA_COMPLETION,
                            questions = questions,
                            showTutorial = false
                        )
                    },
                    onSelectOption = { idx ->
                        val cur = activeRoundState ?: return@GamesHubScreen
                        activeRoundState = cur.copy(selectedOptionIndex = idx, score = cur.score + 1)
                    },
                    onNextQuestion = {
                        val cur = activeRoundState ?: return@GamesHubScreen
                        if (cur.currentIndex >= cur.questions.lastIndex) {
                            activeRoundState = cur.copy(isFinished = true, xpEarned = 30)
                        } else {
                            activeRoundState = cur.copy(currentIndex = cur.currentIndex + 1, selectedOptionIndex = null)
                        }
                    },
                    onTogglePause = {
                        val cur = activeRoundState ?: return@GamesHubScreen
                        activeRoundState = cur.copy(isPaused = !cur.isPaused)
                    },
                    onDismissTutorial = {},
                    onShowTutorial = {},
                    onTickTimer = {},
                    onQuitRound = { activeRoundState = null },
                    onOpenPoem = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("games_khudi_ladder_card").assertIsDisplayed()
        composeRule.onNodeWithTag("games_hub_list")
            .performScrollToNode(hasTestTag("game_mode_${GameModeId.SUDDEN_DEATH.id}"))
        composeRule.onNodeWithTag("game_mode_${GameModeId.SUDDEN_DEATH.id}").assertIsDisplayed()

        composeRule.onNodeWithTag("games_hub_list")
            .performScrollToNode(hasTestTag("game_card_daily_challenge"))
        composeRule.onNodeWithTag("game_card_daily_challenge").performClick()
        composeRule.onNodeWithTag("game_question_card").assertIsDisplayed()

        composeRule.onNodeWithTag("game_pause_btn").performClick()
        composeRule.onNodeWithTag("game_resume_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("game_resume_btn").performClick()

        composeRule.onNodeWithTag("game_option_0").performClick()
        composeRule.onNodeWithTag("game_play_list")
            .performScrollToNode(hasTestTag("game_next_question_btn"))
        composeRule.onNodeWithTag("game_next_question_btn").performClick()
        composeRule.onNodeWithTag("game_option_0").performClick()
        composeRule.onNodeWithTag("game_play_list")
            .performScrollToNode(hasTestTag("game_next_question_btn"))
        composeRule.onNodeWithTag("game_next_question_btn").performClick()
        composeRule.onNodeWithTag("game_round_summary").assertIsDisplayed()
    }
}
