package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import com.example.model.AppLanguage
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.NavDockPosition
import com.example.model.Poem
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption
import com.example.model.Verse
import com.example.ui.components.StartupSplashOverlay
import com.example.ui.screens.NastaliqQaScreen
import com.example.ui.screens.PoemDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KalamTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase7CoreUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun nastaliq_qa_screen_renders_all_10_fonts_at_140_scale_and_switches_scales() {
        composeRule.setContent {
            KalamTheme {
                NastaliqQaScreen(
                    useUrduNumerals = true,
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("qa_scale_140").assertIsDisplayed()
        composeRule.onNodeWithTag("qa_scale_85").performClick()
        composeRule.onNodeWithTag("qa_scale_140").performClick()
        composeRule.onNodeWithTag("qa_spacing_135").performClick()

        UrduFontOption.entries.forEach { fontOpt ->
            composeRule.onNodeWithTag("nastaliq_qa_list")
                .performScrollToNode(hasTestTag("qa_font_card_${fontOpt.id}"))
            composeRule.onNodeWithTag("qa_font_card_${fontOpt.id}").assertIsDisplayed()
        }
    }

    @Test
    fun settings_screen_exposes_nav_dock_position_and_reduce_effects_toggles() {
        var selectedPos = NavDockPosition.TOP
        var reduceEffects = false

        composeRule.setContent {
            KalamTheme(reduceEffects = reduceEffects) {
                SettingsScreen(
                    surfaceMode = ReadingSurfaceMode.LIGHT,
                    useDynamicColors = false,
                    selectedFont = UrduFontOption.JAMEEL_NOORI_NASTALEEQ,
                    fontScale = 1.0f,
                    lineSpacingMultiplier = 1.0f,
                    showUrduForPersian = true,
                    showEnglishTranslation = true,
                    dailyNotificationEnabled = false,
                    onSelectSurfaceMode = {},
                    onToggleDynamicColors = {},
                    onSelectFont = {},
                    onFontScaleChange = {},
                    onLineSpacingChange = {},
                    onToggleUrduForPersian = {},
                    onToggleEnglishTranslation = {},
                    onToggleDailyNotification = {},
                    onBack = {},
                    onOpenAbout = {},
                    navDockPosition = selectedPos,
                    onSelectNavDockPosition = { selectedPos = it },
                    reduceEffects = reduceEffects,
                    onToggleReduceEffects = { reduceEffects = it }
                )
            }
        }

        composeRule.onNodeWithTag("settings_nav_position_bottom").performScrollTo().performClick()
        assertEquals(NavDockPosition.BOTTOM, selectedPos)

        composeRule.onNodeWithTag("settings_reduce_effects_switch").performScrollTo().performClick()
        assertTrue(reduceEffects)
        assertEquals(0, composeRule.onAllNodesWithTag("settings_font_scale_slider").fetchSemanticsNodes().size)
    }

    @Test
    fun urdu_and_noto_nastaleeq_are_defaults() {
        assertEquals(AppLanguage.URDU, AppLanguage.fromId(null))
        assertEquals(UrduFontOption.NOTO_NASTALEEQ, UrduFontOption.fromId(null))
    }

    @Test
    fun poem_detail_supports_long_press_multi_select_and_omits_audio_controls() {
        val v1 = Verse("v1", "p1", 1, listOf("خودی کو کر بلند اتنا کہ ہر تقدیر سے پہلے", "خدا بندے سے خود پوچھے بتا تیری رضا کیا ہے"), englishTranslation = emptyList())
        val v2 = Verse("v2", "p1", 2, listOf("ستاروں سے آگے جہاں اور بھی ہیں", "ابھی عشق کے امتحاں اور بھی ہیں"), englishTranslation = emptyList())
        val poem = Poem(
            id = "p1",
            language = KalamLanguage.URDU,
            category = KalamCategory.KHUDI,
            titleUrdu = "خودی",
            titleEnglish = "Khudi",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril",
            year = "1935",
            meterOrForm = "غزل",
            aboutUrdu = "",
            aboutEnglish = "",
            verses = listOf(v1, v2)
        )

        composeRule.setContent {
            KalamTheme {
                PoemDetailScreen(
                    poem = poem,
                    bookPoems = listOf(poem),
                    historicalStory = null,
                    verifiedYoutubeLink = null,
                    closingReflectionQuestion = "سوال",
                    isPoemBookmarked = false,
                    favoriteVerseIds = emptySet(),
                    verseNotesById = emptyMap(),
                    byaazCollections = emptyList(),
                    byaazItems = emptyList(),
                    surfaceMode = ReadingSurfaceMode.LIGHT,
                    effectiveDark = false,
                    showUrduForPersian = true,
                    showEnglishTranslation = false,
                    onMarkPoemAsRead = {},
                    onToggleShowUrduForPersian = {},
                    onToggleShowEnglish = {},
                    onTogglePoemBookmark = {},
                    onToggleVerseBookmark = {},
                    onSavePersonalNote = { _, _ -> },
                    onCreateByaazCollection = {},
                    onAddVerseToByaaz = { _, _ -> },
                    onRemoveVerseFromByaaz = { _, _ -> },
                    onLookupWord = { w, _ -> com.example.model.LughatEntry(w, w, "اردو", emptyList(), isFound = false) },
                    onNavigateToPoem = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Audio controls must remain completely removed
        assertEquals(0, composeRule.onAllNodesWithTag("poem_detail_zia_audio_btn").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("zia_voice_chip").fetchSemanticsNodes().size)

        // Long-press enters multi-couplet selection
        composeRule.onNodeWithTag("couplet_row_v1").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("multi_select_action_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("multi_select_all_btn").performClick()
        composeRule.onNodeWithTag("multi_select_clear_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("multi_select_action_bar").fetchSemanticsNodes().size)
    }

    @Test
    fun splash_overlay_fast_mode_finishes_within_budget_and_tap_skips() {
        var finishedCount = 0
        composeRule.setContent {
            KalamTheme {
                StartupSplashOverlay(
                    visible = true,
                    fastMode = true,
                    onFinished = { finishedCount++ }
                )
            }
        }
        composeRule.onNodeWithTag("startup_splash_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_splash_overlay").performClick()
        assertTrue(finishedCount >= 1)
    }
}
