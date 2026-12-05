package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.IqbalArchiveCatalog
import com.example.data.repository.LughatRepository
import com.example.data.repository.SharhSeedLoader
import com.example.data.repository.SourcesManifestRepository
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.Poem
import com.example.model.SharhEntry
import com.example.model.SharhReviewStatus
import com.example.model.SharhWord
import com.example.model.Verse
import androidx.compose.ui.test.onAllNodesWithText
import com.example.ui.components.CoupletSharhCollapsiblePanel
import com.example.ui.components.LughatPopupDialog
import com.example.ui.components.PoemOverviewCard
import com.example.ui.screens.PoemDetailScreen
import com.example.ui.screens.SourcesAndCreditsScreen
import com.example.ui.theme.KalamTheme
import com.example.util.CorrectionPayload
import com.example.util.CorrectionReportHelper
import com.example.util.CorrectionTargetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SharhAndLughatPipelineTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sources_manifest_loads_all_datasets_with_valid_licences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manifest = SourcesManifestRepository.loadManifest(context)

        assertEquals("کلامِ حضرت اقبالؒ", manifest.appUrduName)
        assertEquals("Kalam-e-Hazrat Iqbal", manifest.appEnglishName)
        assertTrue(manifest.datasets.size >= 10)
        assertTrue(manifest.datasets.any { it.id == "kulliyat_iqbal" && it.bundledInApp })
        assertTrue(manifest.datasets.any { it.id == "firoz_ul_lughat" && !it.bundledInApp })
        manifest.datasets.forEach { ds ->
            assertTrue("Dataset ${ds.id} missing proofRef", ds.proofRef.isNotBlank())
            assertTrue("Dataset ${ds.id} missing licence", ds.licence.isNotBlank())
        }
    }

    @Test
    fun sharh_seed_loader_validates_sources_and_blocks_unsourced_entries() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bundle = SharhSeedLoader.loadValidatedSeed(context)

        assertTrue("Expected bundled sharh_seed.json entries", bundle.entries.isNotEmpty())
        bundle.entries.forEach { entry ->
            assertTrue("Missing sourceId on ${entry.id}", entry.sourceId.isNotBlank())
            assertFalse("Scaffold entry ${entry.id} must not claim authoritative approval", entry.reviewStatus.isAuthoritative)
            assertFalse("Guillemets forbidden in ${entry.id}", entry.mafhoom.contains('«') || entry.tashreeh.contains('»'))
        }

        // Strict validation: entries missing sourceId or referencing unlisted manifest ID must be rejected
        val invalidJson = """
            {
              "entries": [
                {
                  "id": "bad_1",
                  "poemId": "urdu_bang_e_dara_1",
                  "coupletIndex": 1,
                  "mafhoom": "ٹیسٹ",
                  "sourceId": "",
                  "reviewStatus": "scholar_approved"
                },
                {
                  "id": "bad_2",
                  "poemId": "urdu_bang_e_dara_1",
                  "coupletIndex": 2,
                  "mafhoom": "ٹیسٹ",
                  "sourceId": "unknown_unlisted_source",
                  "reviewStatus": "scholar_approved"
                }
              ],
              "quranRefs": []
            }
        """.trimIndent()
        val parsedInvalid = SharhSeedLoader.parseAndValidateJson(
            rawJson = invalidJson,
            validSourceIds = setOf("editorial_kalam_scaffold")
        )
        assertTrue(parsedInvalid.entries.isEmpty())
    }

    @Test
    fun lughat_v2_returns_multi_dict_entries_and_never_invents_missing_words() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val lughat = LughatRepository(context)

        assertTrue(lughat.entryCount() >= 1000)
        val khudi = lughat.lookupWord("خودی")
        assertTrue(khudi.isFound)
        assertTrue(khudi.dictionaryRecords.isNotEmpty())

        // Nonsense / absent word must NOT fabricate meanings
        val missing = lughat.lookupWord("قلمپورتقسیم")
        assertFalse(missing.isFound)
        assertTrue(missing.meaningsUrdu.isEmpty())
    }

    @Test
    fun correction_report_formats_book_poem_couplet_and_target_whatsapp() {
        assertEquals("923297940845", CorrectionReportHelper.DEVELOPER_WHATSAPP_NUMBER)
        val msg = CorrectionReportHelper.formatMessage(
            CorrectionPayload(
                bookUrdu = "بانگِ درا",
                poemId = "urdu_bang_e_dara_1",
                poemTitleUrdu = "ہمالہ",
                coupletIndex = 2,
                targetType = CorrectionTargetType.COUPLET,
                excerpt = "اے ہمالہ اے فصیلِ کشورِ ہندوستاں",
                userNote = "اعراب کی درستی درکار ہے"
            )
        )
        assertTrue(msg.contains("کلامِ حضرت اقبالؒ"))
        assertTrue(msg.contains("بانگِ درا"))
        assertTrue(msg.contains("urdu_bang_e_dara_1"))
        assertTrue(msg.contains("2"))
        assertTrue(msg.contains("اعراب کی درستی درکار ہے"))
    }

    @Test
    fun compose_sharh_panel_shows_three_layers_and_review_badge() {
        val sampleVerse = Verse(
            id = "test_poem_v1",
            poemId = "test_poem",
            index = 1,
            originalLines = listOf("ستاروں سے آگے جہاں اور بھی ہیں", "ابھی عشق کے امتحاں اور بھی ہیں"),
            englishTranslation = listOf("Beyond the stars there are more worlds yet.")
        )
        val samplePoem = Poem(
            id = "test_poem",
            titleUrdu = "ستاروں سے آگے",
            titleEnglish = "Beyond the Stars",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril",
            language = KalamLanguage.URDU,
            category = KalamCategory.KHUDI,
            year = "1935",
            meterOrForm = "غزل",
            aboutUrdu = "تعارف",
            aboutEnglish = "Intro",
            verses = listOf(sampleVerse)
        )
        val sampleSharh = SharhEntry(
            id = "s1",
            poemId = "test_poem",
            coupletIndex = 1,
            words = listOf(SharhWord(word = "عشق", meaning = "والہانہ محبت", origin = "عربی")),
            mafhoom = "انسان کی منزل محدود نہیں بلکہ لامحدود ہے۔",
            tashreeh = "مومن ہر وقت نئی جہتوں کی جستجو میں رہتا ہے۔",
            background = "بالِ جبریل کے دور کی غزل۔",
            quranicRefs = emptyList(),
            historicalRefs = emptyList(),
            conceptIds = listOf("ishq"),
            sourceId = "editorial_kalam_scaffold",
            sourceTitleUrdu = "کلامِ حضرت اقبالؒ — مرتب مسودہ",
            authorLabel = "شعبہ تدوین",
            reviewStatus = SharhReviewStatus.NEEDS_REVIEW,
            language = "URDU"
        )

        composeRule.setContent {
            KalamTheme {
                Box(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {
                    CoupletSharhCollapsiblePanel(
                        poem = samplePoem,
                        verse = sampleVerse,
                        coupletSharh = sampleSharh,
                        conceptsLexicon = IqbalArchiveCatalog.conceptsLexicon,
                        useUrduNumerals = false,
                        onLookupWord = { w, _ ->
                            LughatEntry(word = w, normalizedKey = w, origin = "عربی", meaningsUrdu = listOf("محبت"), isFound = true)
                        },
                        onWordDetailClick = {},
                        onOpenQuranRef = {},
                        onOpenHistoricalRef = {},
                        onOpenConcept = {},
                        onOpenSourcesCredits = {},
                        onReportCorrection = { _, _ -> }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("couplet_sharh_panel_test_poem_v1").assertIsDisplayed()
        composeRule.onNodeWithTag("sharh_layer_words_test_poem_v1").assertIsDisplayed()
        composeRule.onNodeWithTag("sharh_mafhoom_test_poem_v1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(SharhReviewStatus.NEEDS_REVIEW.badgeUrdu).assertExists()
        composeRule.onNodeWithTag("sharh_concept_ref_ishq").performScrollTo().assertIsDisplayed()
        // Source citations must remain hidden inside reader sharh panels
        assertEquals(0, composeRule.onAllNodesWithText("ماخذ:", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("مرتب/شارح:", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("ماخذ و حقوق", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun verified_youtube_catalog_and_authoritative_inline_mafhoom_rules_hold() {
        val primary = IqbalArchiveCatalog.getVerifiedYoutubeLink("urdu_001_106")
        assertNotNull(primary)
        assertEquals("AadhiBaat", primary?.channelLabel)
        assertEquals(1, primary?.priority)

        val secondary = IqbalArchiveCatalog.getVerifiedYoutubeLink("urdu_001_121")
        assertNotNull(secondary)
        assertEquals("MukammalBaat", secondary?.channelLabel)
        assertFalse(secondary?.videoId == "_HEJ8hM2Qhw")

        assertNull(IqbalArchiveCatalog.getVerifiedYoutubeLink("nonexistent_poem_id"))

        val v1 = Verse(
            id = "v_auth",
            poemId = "p_test",
            index = 1,
            originalLines = listOf("ستاروں سے آگے جہاں اور بھی ہیں", "ابھی عشق کے امتحاں اور بھی ہیں"),
            englishTranslation = emptyList()
        )
        val v2 = Verse(
            id = "v_draft",
            poemId = "p_test",
            index = 2,
            originalLines = listOf("تہی زندگی سے نہیں یہ فضا", "یہاں سینکڑوں کارواں اور بھی ہیں"),
            englishTranslation = emptyList()
        )
        val poem = Poem(
            id = "p_test",
            titleUrdu = "ستاروں سے آگے",
            titleEnglish = "Beyond the Stars",
            bookUrdu = "بالِ جبریل",
            bookEnglish = "Bal-e-Jibril",
            language = KalamLanguage.URDU,
            category = KalamCategory.KHUDI,
            year = "1935",
            meterOrForm = "غزل",
            aboutUrdu = "تعارف",
            aboutEnglish = "Intro",
            verses = listOf(v1, v2)
        )
        val sharhAuth = SharhEntry(
            id = "s_auth",
            poemId = "p_test",
            coupletIndex = 1,
            words = emptyList(),
            mafhoom = "مصدقہ مفہوم یہاں ظاہر ہونا چاہیے۔",
            mafhoomEnglish = "Verified meaning should render inline.",
            tashreeh = "",
            background = "",
            quranicRefs = emptyList(),
            historicalRefs = emptyList(),
            conceptIds = emptyList(),
            sourceId = "editorial_kalam_scaffold",
            sourceTitleUrdu = "مستند ماخذ",
            authorLabel = "محقق",
            reviewStatus = SharhReviewStatus.SCHOLAR_APPROVED,
            language = "URDU"
        )
        val sharhDraft = sharhAuth.copy(
            id = "s_draft",
            coupletIndex = 2,
            mafhoom = "غیر مصدقہ مسودہ مفہوم",
            reviewStatus = SharhReviewStatus.NEEDS_REVIEW
        )

        composeRule.setContent {
            KalamTheme {
                PoemDetailScreen(
                    poem = poem,
                    bookPoems = listOf(poem),
                    historicalStory = null,
                    verifiedYoutubeLink = primary,
                    closingReflectionQuestion = "فکر کیجیے",
                    isPoemBookmarked = false,
                    favoriteVerseIds = emptySet(),
                    verseNotesById = emptyMap(),
                    byaazCollections = emptyList(),
                    byaazItems = emptyList(),
                    surfaceMode = com.example.model.ReadingSurfaceMode.LIGHT,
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
                    onLookupWord = { w, _ -> LughatEntry(w, w, "اردو", emptyList(), isFound = false) },
                    onNavigateToPoem = {},
                    onBack = {},
                    sharhEntries = listOf(sharhAuth, sharhDraft)
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("poem_reader_list").performScrollToNode(hasTestTag("unified_poem_box"))
        composeRule.onNodeWithTag("inline_mafhoom_v_auth", useUnmergedTree = true).assertExists()
        assertEquals(0, composeRule.onAllNodesWithText("غیر مصدقہ مسودہ مفہوم", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("couplet_youtube_btn_v_auth", useUnmergedTree = true).assertExists()
    }

    @Test
    fun compose_lughat_missing_word_dialog_shows_honest_message_and_report_button() {
        var reportedWord: String? = null
        val missingEntry = LughatEntry(
            word = "نامعلوملفظ",
            normalizedKey = "نامعلوملفظ",
            origin = "اردو",
            meaningsUrdu = emptyList(),
            isFound = false
        )

        composeRule.setContent {
            KalamTheme {
                LughatPopupDialog(
                    entry = missingEntry,
                    onSelectRelatedWord = {},
                    onReportMissingWord = { reportedWord = it },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lughat_missing_word_card").assertIsDisplayed()
        composeRule.onNodeWithText("اس لفظ کے معنی دستیاب نہیں؛ اطلاع دیں").assertIsDisplayed()
        composeRule.onNodeWithTag("lughat_report_missing_btn").performClick()
        composeRule.waitForIdle()
        assertEquals("نامعلوملفظ", reportedWord)
    }

    @Test
    fun compose_sources_credits_screen_renders_manifest_cards() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manifest = SourcesManifestRepository.loadManifest(context)

        composeRule.setContent {
            KalamTheme {
                SourcesAndCreditsScreen(
                    manifest = manifest,
                    useUrduNumerals = false,
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("ماخذ و حقوق").assertIsDisplayed()
        composeRule.onNodeWithTag("source_card_kulliyat_iqbal").assertIsDisplayed()
    }
}
