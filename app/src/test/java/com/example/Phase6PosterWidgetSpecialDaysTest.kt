package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.SpecialDaysCatalog
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption
import com.example.model.Verse
import com.example.ui.components.PortraitWatermarkPlacement
import com.example.ui.components.PosterAspectRatio
import com.example.ui.components.PosterTemplate
import com.example.ui.components.SherPosterHelper
import com.example.ui.components.SherPosterPreviewDialog
import com.example.ui.theme.KalamTheme
import com.example.util.VerseVideoExporter
import com.example.widget.SherAppWidgetProvider
import com.example.widget.WidgetRefreshPrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.GregorianCalendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase6PosterWidgetSpecialDaysTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleVerse = Verse(
        id = "urdu_002_001_001",
        poemId = "urdu_002_001",
        index = 1,
        originalLines = listOf(
            "میری نوائے شوق سے شور حریم ذات میں",
            "غلغلہ ہائے الاماں بتکدۂ صفات میں"
        ),
        urduTranslation = listOf("میرے شوق کی صدا سے حریمِ ذات میں شور برپا ہے۔"),
        englishTranslation = listOf("A blaze is raging near His Throne")
    )

    private val samplePoem = Poem(
        id = "urdu_002_001",
        language = KalamLanguage.URDU,
        category = KalamCategory.ISHQ,
        titleUrdu = "میری نوائے شوق سے",
        titleEnglish = "My Strains of Love",
        bookUrdu = "بالِ جبریل",
        bookEnglish = "Bal-e-Jibril",
        year = "1935",
        meterOrForm = "غزل",
        aboutUrdu = "",
        aboutEnglish = "",
        verses = listOf(sampleVerse)
    )

    @Test
    fun poster_templates_and_aspect_ratios_render_exact_dimensions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue("Expected >= 20 poster templates", PosterTemplate.entries.size >= 20)
        for (tmpl in PosterTemplate.entries) {
            for (ratio in PosterAspectRatio.entries) {
                val bmp = SherPosterHelper.renderPosterBitmap(
                    context = context,
                    verse = sampleVerse,
                    poem = samplePoem,
                    fontOption = UrduFontOption.NOTO_NASTALEEQ,
                    surfaceMode = ReadingSurfaceMode.LIGHT,
                    effectiveDark = false,
                    template = tmpl,
                    aspectRatio = ratio,
                    includeTranslation = true
                )
                assertEquals(ratio.widthPx, bmp.width)
                assertEquals(ratio.heightPx, bmp.height)
                assertTrue(bmp.byteCount > 0)
            }
        }
    }

    @Test
    fun multi_couplet_poster_and_portrait_watermark_render_cleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val secondVerse = sampleVerse.copy(
            id = "urdu_002_001_002",
            index = 2,
            originalLines = listOf(
                "عالمِ سوز و ساز میں وصل سے بڑھ کے ہے فراق",
                "وصل میں مرگِ آرزو، ہجر میں لذتِ طلب"
            )
        )
        for (placement in PortraitWatermarkPlacement.entries) {
            val bmp = SherPosterHelper.renderPosterBitmap(
                context = context,
                verses = listOf(sampleVerse, secondVerse),
                poem = samplePoem,
                fontOption = UrduFontOption.NOTO_NASTALEEQ,
                surfaceMode = ReadingSurfaceMode.LIGHT,
                effectiveDark = false,
                template = PosterTemplate.MIDNIGHT_GOLD,
                aspectRatio = PosterAspectRatio.PORTRAIT_4_5,
                portraitWatermark = placement,
                watermarkOpacity = 0.16f
            )
            assertEquals(1080, bmp.width)
            assertEquals(1350, bmp.height)
            assertTrue(bmp.byteCount > 0)
        }
    }

    @Test
    fun verse_video_exporter_draws_cleanly_at_key_progress_points() {
        val bmp = Bitmap.createBitmap(
            VerseVideoExporter.VIDEO_WIDTH,
            VerseVideoExporter.VIDEO_HEIGHT,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bmp)
        listOf(0f, 0.25f, 0.5f, 0.85f, 1f).forEach { progress ->
            VerseVideoExporter.drawReelFrame(
                canvas = canvas,
                width = VerseVideoExporter.VIDEO_WIDTH,
                height = VerseVideoExporter.VIDEO_HEIGHT,
                progress = progress,
                verse = sampleVerse,
                poem = samplePoem,
                typeface = null,
                includeTranslation = true
            )
        }
        assertEquals(720, bmp.width)
        assertEquals(1280, bmp.height)
    }

    @Test
    fun responsive_widget_layout_and_unlock_refresh_prefs_work() {
        assertEquals(
            R.layout.widget_daily_sher_compact,
            SherAppWidgetProvider.resolveLayoutIdForSize(minWidthDp = 120, minHeightDp = 120)
        )
        assertEquals(
            R.layout.widget_daily_sher,
            SherAppWidgetProvider.resolveLayoutIdForSize(minWidthDp = 250, minHeightDp = 120)
        )
        assertEquals(
            R.layout.widget_daily_sher_large,
            SherAppWidgetProvider.resolveLayoutIdForSize(minWidthDp = 250, minHeightDp = 240)
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(WidgetRefreshPrefs.isAutoRefreshOnUnlock(context))
        WidgetRefreshPrefs.setAutoRefreshOnUnlock(context, false)
        assertEquals(false, WidgetRefreshPrefs.isAutoRefreshOnUnlock(context))
        WidgetRefreshPrefs.setAutoRefreshOnUnlock(context, true)
        assertTrue(WidgetRefreshPrefs.isAutoRefreshOnUnlock(context))
    }

    @Test
    fun special_days_catalog_resolves_solar_dates_and_friday_honestly() {
        val nov9 = GregorianCalendar(2026, Calendar.NOVEMBER, 9)
        val iqbalDay = SpecialDaysCatalog.resolveActiveSpecialDay(nov9)
        assertNotNull(iqbalDay)
        assertEquals("yaum_e_iqbal", iqbalDay?.id)

        val apr21 = GregorianCalendar(2026, Calendar.APRIL, 21)
        val wisaalDay = SpecialDaysCatalog.resolveActiveSpecialDay(apr21)
        assertNotNull(wisaalDay)
        assertEquals("yaum_e_wisaal", wisaalDay?.id)

        val dec30 = GregorianCalendar(2026, Calendar.DECEMBER, 30)
        val allahabadDay = SpecialDaysCatalog.resolveActiveSpecialDay(dec30)
        assertNotNull(allahabadDay)
        assertEquals("allahabad_address_day", allahabadDay?.id)

        // Ordinary Friday (e.g., 16 Oct 2026)
        val friday = GregorianCalendar(2026, Calendar.OCTOBER, 16)
        assertEquals(Calendar.FRIDAY, friday.get(Calendar.DAY_OF_WEEK))
        val fridayEvent = SpecialDaysCatalog.resolveActiveSpecialDay(friday)
        assertNotNull(fridayEvent)
        assertEquals("friday_dua", fridayEvent?.id)

        // Ordinary Tuesday (e.g., 14 Jul 2026)
        val tuesday = GregorianCalendar(2026, Calendar.JULY, 14)
        assertNull(SpecialDaysCatalog.resolveActiveSpecialDay(tuesday))
    }

    @Test
    fun poster_studio_dialog_shows_templates_ratios_and_video_reel_action() {
        composeRule.setContent {
            KalamTheme {
                SherPosterPreviewDialog(
                    verse = sampleVerse,
                    poem = samplePoem,
                    surfaceMode = ReadingSurfaceMode.LIGHT,
                    effectiveDark = false,
                    onDismiss = {},
                    onShared = {}
                )
            }
        }

        composeRule.onNodeWithTag("sher_poster_preview_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("poster_template_midnight_gold").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("poster_aspect_row").performScrollTo()
        composeRule.onNodeWithTag("poster_aspect_row").performScrollToNode(hasTestTag("poster_aspect_9_16"))
        composeRule.onNodeWithTag("poster_aspect_9_16").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("sher_poster_save_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("sher_video_reel_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("sher_poster_share_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("sher_poster_close_btn").assertIsDisplayed()
    }
}
