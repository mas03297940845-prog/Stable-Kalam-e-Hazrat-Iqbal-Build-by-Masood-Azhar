package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.AppLanguage
import com.example.model.Poem
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption
import com.example.model.Verse
import com.example.model.bookTitleEnglishFor
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.VerseVideoExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class PosterAspectRatio(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String,
    val widthPx: Int,
    val heightPx: Int
) {
    SQUARE_1_1("1_1", "۱:۱ مربع", "1:1 Square", 1080, 1080),
    PORTRAIT_4_5("4_5", "۴:۵ پورٹریٹ", "4:5 Portrait", 1080, 1350),
    STORY_9_16("9_16", "۹:۱۶ اسٹیٹس", "9:16 Story", 1080, 1920),
    LANDSCAPE_16_9("16_9", "۱۶:۹ افقی", "16:9 Wide", 1280, 720)
}

enum class PosterTemplate(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String,
    val categoryUrdu: String,
    val categoryEnglish: String,
    val bgStart: Int,
    val bgEnd: Int,
    val cardColor: Int,
    val accentColor: Int,
    val textColor: Int,
    val mutedColor: Int
) {
    EMERALD_PARCHMENT(
        id = "emerald_parchment",
        titleUrdu = "سبز محراب",
        titleEnglish = "Emerald Arch",
        categoryUrdu = "ادبی",
        categoryEnglish = "Editorial",
        bgStart = 0xFFECF6F2.toInt(),
        bgEnd = 0xFFD8EBE4.toInt(),
        cardColor = 0xFFFFFFFF.toInt(),
        accentColor = 0xFF0B6E5C.toInt(),
        textColor = 0xFF111318.toInt(),
        mutedColor = 0xFF525866.toInt()
    ),
    MIDNIGHT_GOLD(
        id = "midnight_gold",
        titleUrdu = "شبِ زرّیں",
        titleEnglish = "Midnight Gold",
        categoryUrdu = "خطاطی",
        categoryEnglish = "Calligraphy",
        bgStart = 0xFF080A0F.toInt(),
        bgEnd = 0xFF101824.toInt(),
        cardColor = 0xFF131720.toInt(),
        accentColor = 0xFFD4AF37.toInt(),
        textColor = 0xFFF8FAFC.toInt(),
        mutedColor = 0xFF9CA3B2.toInt()
    ),
    SEPIA_MUGHAL(
        id = "sepia_mughal",
        titleUrdu = "مغلئی کاغذ",
        titleEnglish = "Mughal Sepia",
        categoryUrdu = "تراثی",
        categoryEnglish = "Heritage",
        bgStart = 0xFFF4ECDE.toInt(),
        bgEnd = 0xFFE9DEC9.toInt(),
        cardColor = 0xFFFCF7ED.toInt(),
        accentColor = 0xFF7A4B2A.toInt(),
        textColor = 0xFF231D16.toInt(),
        mutedColor = 0xFF5E5245.toInt()
    ),
    ROSE_SAFA(
        id = "rose_safa",
        titleUrdu = "گلاب و صفا",
        titleEnglish = "Rose Safa",
        categoryUrdu = "رنگین",
        categoryEnglish = "Vibrant",
        bgStart = 0xFFFBF1F4.toInt(),
        bgEnd = 0xFFF2E2E8.toInt(),
        cardColor = 0xFFFFFFFF.toInt(),
        accentColor = 0xFF8C2D4D.toInt(),
        textColor = 0xFF1F161B.toInt(),
        mutedColor = 0xFF6B535D.toInt()
    ),
    TEAL_RADIANCE(
        id = "teal_radiance",
        titleUrdu = "زمردیں نور",
        titleEnglish = "Teal Radiance",
        categoryUrdu = "ہندسی",
        categoryEnglish = "Geometric",
        bgStart = 0xFF071D1A.toInt(),
        bgEnd = 0xFF0F3B34.toInt(),
        cardColor = 0xFF0B2723.toInt(),
        accentColor = 0xFF34D399.toInt(),
        textColor = 0xFFF2FBF8.toInt(),
        mutedColor = 0xFFA7F3D0.toInt()
    ),
    OBSIDIAN_MINIMAL(
        id = "obsidian_minimal",
        titleUrdu = "سادہ سیاہ",
        titleEnglish = "Obsidian Minimal",
        categoryUrdu = "سادہ",
        categoryEnglish = "Minimalist",
        bgStart = 0xFF111216.toInt(),
        bgEnd = 0xFF1A1C22.toInt(),
        cardColor = 0xFF181A20.toInt(),
        accentColor = 0xFFE5E7EB.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        mutedColor = 0xFF9CA3AF.toInt()
    ),
    ROYAL_NAVY(
        id = "royal_navy",
        titleUrdu = "نیلگوں شام",
        titleEnglish = "Royal Navy",
        categoryUrdu = "رنگین",
        categoryEnglish = "Vibrant",
        bgStart = 0xFF0A1628.toInt(),
        bgEnd = 0xFF162C4E.toInt(),
        cardColor = 0xFF0F213B.toInt(),
        accentColor = 0xFF7DD3FC.toInt(),
        textColor = 0xFFF1F5F9.toInt(),
        mutedColor = 0xFF94A3B8.toInt()
    ),
    DAWN_SANDSTONE(
        id = "dawn_sandstone",
        titleUrdu = "صبحِ ریگزار",
        titleEnglish = "Dawn Sandstone",
        categoryUrdu = "کاغذی",
        categoryEnglish = "Parchment",
        bgStart = 0xFFFAF3EA.toInt(),
        bgEnd = 0xFFF1E2D0.toInt(),
        cardColor = 0xFFFFFBF6.toInt(),
        accentColor = 0xFF9A3412.toInt(),
        textColor = 0xFF27170F.toInt(),
        mutedColor = 0xFF785A46.toInt()
    ),
    IVORY_MINIMAL(
        id = "ivory_minimal",
        titleUrdu = "سادہ عاجی",
        titleEnglish = "Ivory Minimal",
        categoryUrdu = "سادہ",
        categoryEnglish = "Minimalist",
        bgStart = 0xFFFAF9F6.toInt(),
        bgEnd = 0xFFF0EFE9.toInt(),
        cardColor = 0xFFFFFFFF.toInt(),
        accentColor = 0xFF1F2937.toInt(),
        textColor = 0xFF111827.toInt(),
        mutedColor = 0xFF6B7280.toInt()
    ),
    SLATE_MONO(
        id = "slate_mono",
        titleUrdu = "سلیٹی یک رنگی",
        titleEnglish = "Slate Monochrome",
        categoryUrdu = "یک رنگ",
        categoryEnglish = "Monochrome",
        bgStart = 0xFF1E293B.toInt(),
        bgEnd = 0xFF334155.toInt(),
        cardColor = 0xFF0F172A.toInt(),
        accentColor = 0xFFCBD5E1.toInt(),
        textColor = 0xFFF8FAFC.toInt(),
        mutedColor = 0xFF94A3B8.toInt()
    ),
    LAHORE_SHAHI(
        id = "lahore_shahi",
        titleUrdu = "لاہوری شاہی",
        titleEnglish = "Lahore Heritage",
        categoryUrdu = "تراثی",
        categoryEnglish = "Heritage",
        bgStart = 0xFF4C1D1B.toInt(),
        bgEnd = 0xFF7C2D12.toInt(),
        cardColor = 0xFFFFF8F0.toInt(),
        accentColor = 0xFFB45309.toInt(),
        textColor = 0xFF2A140D.toInt(),
        mutedColor = 0xFF78350F.toInt()
    ),
    ANDALUS_QARTABA(
        id = "andalus_qartaba",
        titleUrdu = "قرطبہ اندلس",
        titleEnglish = "Andalusian Córdoba",
        categoryUrdu = "تراثی",
        categoryEnglish = "Heritage",
        bgStart = 0xFFFEF3C7.toInt(),
        bgEnd = 0xFFFDE68A.toInt(),
        cardColor = 0xFFFFFBEB.toInt(),
        accentColor = 0xFF991B1B.toInt(),
        textColor = 0xFF1C1917.toInt(),
        mutedColor = 0xFF78716C.toInt()
    ),
    PAPER_EDITORIAL(
        id = "paper_editorial",
        titleUrdu = "ادبی جریدہ",
        titleEnglish = "Literary Editorial",
        categoryUrdu = "ادبی",
        categoryEnglish = "Editorial",
        bgStart = 0xFFF3F4F6.toInt(),
        bgEnd = 0xFFE5E7EB.toInt(),
        cardColor = 0xFFFAFAFA.toInt(),
        accentColor = 0xFF047857.toInt(),
        textColor = 0xFF111827.toInt(),
        mutedColor = 0xFF4B5563.toInt()
    ),
    INK_JOURNAL(
        id = "ink_journal",
        titleUrdu = "سیاہی و کاغذ",
        titleEnglish = "Ink & Paper",
        categoryUrdu = "ادبی",
        categoryEnglish = "Editorial",
        bgStart = 0xFFEDE9FE.toInt(),
        bgEnd = 0xFFE0E7FF.toInt(),
        cardColor = 0xFFFFFFFF.toInt(),
        accentColor = 0xFF3730A3.toInt(),
        textColor = 0xFF1E1B4B.toInt(),
        mutedColor = 0xFF4F46E5.toInt()
    ),
    GILDED_CALLIGRAPHY(
        id = "gilded_calligraphy",
        titleUrdu = "طلائی خطاطی",
        titleEnglish = "Gilded Calligraphy",
        categoryUrdu = "خطاطی",
        categoryEnglish = "Calligraphy",
        bgStart = 0xFF14110B.toInt(),
        bgEnd = 0xFF282012.toInt(),
        cardColor = 0xFF1C170E.toInt(),
        accentColor = 0xFFFBBF24.toInt(),
        textColor = 0xFFFFFBEB.toInt(),
        mutedColor = 0xFFD97706.toInt()
    ),
    VELVET_GOLDLEAF(
        id = "velvet_goldleaf",
        titleUrdu = "مخملی ورقِ زریں",
        titleEnglish = "Velvet Gold-Leaf",
        categoryUrdu = "ورقِ زریں",
        categoryEnglish = "Gold-Leaf",
        bgStart = 0xFF1F122B.toInt(),
        bgEnd = 0xFF351C4D.toInt(),
        cardColor = 0xFF271738.toInt(),
        accentColor = 0xFFEAB308.toInt(),
        textColor = 0xFFFAF5FF.toInt(),
        mutedColor = 0xFFD8B4FE.toInt()
    ),
    SAMARKAND_TILE(
        id = "samarkand_tile",
        titleUrdu = "سمرقند کاشی",
        titleEnglish = "Samarkand Tile",
        categoryUrdu = "ہندسی",
        categoryEnglish = "Geometric",
        bgStart = 0xFF0C4A6E.toInt(),
        bgEnd = 0xFF0369A1.toInt(),
        cardColor = 0xFF082F49.toInt(),
        accentColor = 0xFF38BDF8.toInt(),
        textColor = 0xFFF0F9FF.toInt(),
        mutedColor = 0xFFBAE6FD.toInt()
    ),
    ISFAHAN_AZURE(
        id = "isfahan_azure",
        titleUrdu = "اصفہان لاجورد",
        titleEnglish = "Isfahan Azure",
        categoryUrdu = "ہندسی",
        categoryEnglish = "Geometric",
        bgStart = 0xFF164E63.toInt(),
        bgEnd = 0xFF155E75.toInt(),
        cardColor = 0xFFECFEFF.toInt(),
        accentColor = 0xFF0E7490.toInt(),
        textColor = 0xFF083344.toInt(),
        mutedColor = 0xFF475569.toInt()
    ),
    ANTIQUE_VELLUM(
        id = "antique_vellum",
        titleUrdu = "قدیم رق",
        titleEnglish = "Antique Vellum",
        categoryUrdu = "کاغذی",
        categoryEnglish = "Parchment",
        bgStart = 0xFFEFE4CE.toInt(),
        bgEnd = 0xFFDCC9A3.toInt(),
        cardColor = 0xFFF7EFE0.toInt(),
        accentColor = 0xFF6B4226.toInt(),
        textColor = 0xFF2B1B10.toInt(),
        mutedColor = 0xFF6C5440.toInt()
    ),
    CHARCOAL_NOCTURNE(
        id = "charcoal_nocturne",
        titleUrdu = "شبِ فحم",
        titleEnglish = "Charcoal Nocturne",
        categoryUrdu = "یک رنگ",
        categoryEnglish = "Monochrome",
        bgStart = 0xFF09090B.toInt(),
        bgEnd = 0xFF18181B.toInt(),
        cardColor = 0xFF121215.toInt(),
        accentColor = 0xFFA1A1AA.toInt(),
        textColor = 0xFFFAFAFA.toInt(),
        mutedColor = 0xFF71717A.toInt()
    ),
    SILVER_MIST(
        id = "silver_mist",
        titleUrdu = "نقری دھند",
        titleEnglish = "Silver Mist",
        categoryUrdu = "یک رنگ",
        categoryEnglish = "Monochrome",
        bgStart = 0xFFE2E8F0.toInt(),
        bgEnd = 0xFFCBD5E1.toInt(),
        cardColor = 0xFFF8FAFC.toInt(),
        accentColor = 0xFF334155.toInt(),
        textColor = 0xFF0F172A.toInt(),
        mutedColor = 0xFF64748B.toInt()
    ),
    SAFFRON_SUNSET(
        id = "saffron_sunset",
        titleUrdu = "زعفرانی شفق",
        titleEnglish = "Saffron Sunset",
        categoryUrdu = "رنگین",
        categoryEnglish = "Vibrant",
        bgStart = 0xFFFFEDD5.toInt(),
        bgEnd = 0xFFFED7AA.toInt(),
        cardColor = 0xFFFFF7ED.toInt(),
        accentColor = 0xFFC2410C.toInt(),
        textColor = 0xFF431407.toInt(),
        mutedColor = 0xFF9A3412.toInt()
    ),
    RUBY_GARNET(
        id = "ruby_garnet",
        titleUrdu = "یاقوتِ رمانی",
        titleEnglish = "Ruby Garnet",
        categoryUrdu = "رنگین",
        categoryEnglish = "Vibrant",
        bgStart = 0xFF450A0A.toInt(),
        bgEnd = 0xFF7F1D1D.toInt(),
        cardColor = 0xFF330808.toInt(),
        accentColor = 0xFFFCA5A5.toInt(),
        textColor = 0xFFFEF2F2.toInt(),
        mutedColor = 0xFFFECACA.toInt()
    )
}

enum class PortraitWatermarkPlacement(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    NONE("none", "بغیر نشان", "None"),
    CENTERED("centered", "مرکزی", "Centered"),
    LEFT("left", "بائیں جانب", "Left"),
    RIGHT("right", "دائیں جانب", "Right"),
    FADED_BACKDROP("backdrop", "مدھم پس منظر", "Backdrop"),
    CORNER("corner", "کونے میں مہر", "Corner Crest")
}

enum class PosterTextAlignment(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    CENTER("center", "درمیان", "Center"),
    RIGHT("right", "دائیں", "Right"),
    LEFT("left", "بائیں", "Left")
}

enum class PosterVerticalPlacement(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    TOP("top", "اوپر", "Top"),
    CENTER("center", "درمیان", "Center"),
    BOTTOM("bottom", "نیچے", "Bottom")
}

enum class PosterFrameStyle(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String
) {
    DOUBLE_GOLD("double_gold", "دوہرا زرّیں", "Double Gold"),
    HAIRLINE("hairline", "باریک حاشیہ", "Hairline"),
    CORNER_ORNAMENTS("corners", "گوشہ گلکاری", "Corner Ornaments"),
    PILL_GLASS("pill_glass", "شیشے کا فریم", "Glass Frame"),
    NONE("none", "بغیر حاشیہ", "No Border")
}

enum class PosterColorOverride(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String,
    val cardColor: Int?,
    val textColor: Int?,
    val accentColor: Int?
) {
    TEMPLATE_DEFAULT("default", "اصلی رنگ", "Theme Default", null, null, null),
    OBSIDIAN_GOLD("obsidian_gold", "سیاہ و طلائی", "Obsidian Gold", 0xFF10131A.toInt(), 0xFFF8FAFC.toInt(), 0xFFD4AF37.toInt()),
    EMERALD_IVORY("emerald_ivory", "عاجی و زمرد", "Ivory Emerald", 0xFFFAF9F4.toInt(), 0xFF122620.toInt(), 0xFF0B6E5C.toInt()),
    ROYAL_AZURE("royal_azure", "شاہی لاجورد", "Royal Azure", 0xFF0A1D37.toInt(), 0xFFF0F9FF.toInt(), 0xFF38BDF8.toInt()),
    SEPIA_BRONZE("sepia_bronze", "سیپیا و کانسی", "Sepia Bronze", 0xFFF7EFE0.toInt(), 0xFF2B1B10.toInt(), 0xFF8C4A27.toInt())
}

data class PosterPreset(
    val id: String,
    val labelUrdu: String,
    val labelEnglish: String,
    val template: PosterTemplate,
    val aspectRatio: PosterAspectRatio
)

object SherPosterHelper {

    val quickPresets: List<PosterPreset> = listOf(
        PosterPreset("classic_light", "کلاسیکی سفید", "Classic Ivory", PosterTemplate.EMERALD_PARCHMENT, PosterAspectRatio.PORTRAIT_4_5),
        PosterPreset("night_moon", "شبِ ماہتاب", "Midnight Gold", PosterTemplate.MIDNIGHT_GOLD, PosterAspectRatio.STORY_9_16),
        PosterPreset("sepia_arch", "سیپیا محراب", "Mughal Sepia", PosterTemplate.SEPIA_MUGHAL, PosterAspectRatio.SQUARE_1_1),
        PosterPreset("royal_green", "شاہانہ سبز", "Emerald Night", PosterTemplate.TEAL_RADIANCE, PosterAspectRatio.LANDSCAPE_16_9)
    )

    fun defaultTemplateForSurface(surfaceMode: ReadingSurfaceMode, effectiveDark: Boolean): PosterTemplate {
        return when {
            surfaceMode == ReadingSurfaceMode.SEPIA -> PosterTemplate.SEPIA_MUGHAL
            effectiveDark -> PosterTemplate.TEAL_RADIANCE
            else -> PosterTemplate.EMERALD_PARCHMENT
        }
    }

    fun renderPosterBitmap(
        context: Context,
        verse: Verse,
        poem: Poem,
        fontOption: UrduFontOption,
        surfaceMode: ReadingSurfaceMode,
        effectiveDark: Boolean,
        template: PosterTemplate = defaultTemplateForSurface(surfaceMode, effectiveDark),
        aspectRatio: PosterAspectRatio = PosterAspectRatio.PORTRAIT_4_5,
        includeTranslation: Boolean = false
    ): Bitmap = renderPosterBitmap(
        context = context,
        verses = listOf(verse),
        poem = poem,
        fontOption = fontOption,
        surfaceMode = surfaceMode,
        effectiveDark = effectiveDark,
        template = template,
        aspectRatio = aspectRatio,
        includeTranslation = includeTranslation
    )

    fun renderPosterBitmap(
        context: Context,
        verses: List<Verse>,
        poem: Poem,
        fontOption: UrduFontOption,
        surfaceMode: ReadingSurfaceMode,
        effectiveDark: Boolean,
        template: PosterTemplate = defaultTemplateForSurface(surfaceMode, effectiveDark),
        aspectRatio: PosterAspectRatio = PosterAspectRatio.PORTRAIT_4_5,
        includeTranslation: Boolean = false,
        portraitWatermark: PortraitWatermarkPlacement = PortraitWatermarkPlacement.NONE,
        watermarkOpacity: Float = 0.14f,
        fontScaleOverride: Float = 1.0f,
        textAlignment: PosterTextAlignment = PosterTextAlignment.CENTER,
        verticalPlacement: PosterVerticalPlacement = PosterVerticalPlacement.CENTER,
        lineSpacingFactor: Float = 1.15f,
        coupletSpacingPx: Float = 38f,
        frameStyle: PosterFrameStyle = PosterFrameStyle.DOUBLE_GOLD,
        colorOverride: PosterColorOverride = PosterColorOverride.TEMPLATE_DEFAULT,
        useEnglishSerifForNotes: Boolean = false,
        verifiedMafhoomLines: List<String> = emptyList(),
        includeMafhoom: Boolean = false,
        isEnglishUi: Boolean = false
    ): Bitmap {
        val safeVerses = verses.ifEmpty { poem.verses.take(1) }
        val width = aspectRatio.widthPx
        val height = aspectRatio.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val resolvedCardColor = colorOverride.cardColor ?: template.cardColor
        val resolvedTextColor = colorOverride.textColor ?: template.textColor
        val resolvedAccentColor = colorOverride.accentColor ?: template.accentColor
        val resolvedMutedColor = template.mutedColor

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                template.bgStart,
                template.bgEnd,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val urduTypeface: Typeface? = runCatching {
            ResourcesCompat.getFont(context, fontOption.fontResId)
        }.getOrNull()
        val englishTypeface: Typeface? = runCatching {
            ResourcesCompat.getFont(context, R.font.cormorant_garamond)
        }.getOrNull()

        val marginX = if (aspectRatio == PosterAspectRatio.LANDSCAPE_16_9) 56f else 64f
        val marginY = if (aspectRatio == PosterAspectRatio.LANDSCAPE_16_9) 44f else 72f

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolvedCardColor
            style = Paint.Style.FILL
        }
        val cardRect = RectF(marginX, marginY, width - marginX, height - marginY)
        canvas.drawRoundRect(cardRect, 42f, 42f, cardPaint)

        drawPosterFrame(
            canvas = canvas,
            width = width,
            height = height,
            marginX = marginX,
            marginY = marginY,
            accentColor = resolvedAccentColor,
            frameStyle = frameStyle
        )

        // Optional Portrait Watermark inside the card bounds
        if (portraitWatermark != PortraitWatermarkPlacement.NONE) {
            drawPortraitWatermark(
                context = context,
                canvas = canvas,
                cardRect = cardRect,
                placement = portraitWatermark,
                opacity = watermarkOpacity.coerceIn(0.04f, 0.55f)
            )
        }

        val isLandscape = aspectRatio == PosterAspectRatio.LANDSCAPE_16_9
        val crestY = if (isLandscape) marginY + 72f else marginY + 108f
        val crestPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolvedAccentColor
            textSize = if (isLandscape) 30f else 36f
            textAlign = Paint.Align.CENTER
            this.typeface = if (isEnglishUi) englishTypeface ?: urduTypeface else urduTypeface
        }
        canvas.drawText(
            if (isEnglishUi) "Kalam-e-Hazrat Iqbal" else "کلامِ حضرت اقبالؒ",
            width / 2f,
            crestY,
            crestPaint
        )

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolvedAccentColor
            alpha = 160
        }
        canvas.drawCircle(width / 2f, crestY + 30f, 5f, dotPaint)

        val textPad = if (isLandscape) 190 else 220
        val textWidth = (width - textPad).coerceAtLeast(300)
        val topSafe = crestY + 58f
        val bottomSafe = height - marginY - (if (isLandscape) 118f else 156f)
        val availableHeight = (bottomSafe - topSafe).coerceAtLeast(160f)

        val layoutAlign = when (textAlignment) {
            PosterTextAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
            PosterTextAlignment.RIGHT -> Layout.Alignment.ALIGN_NORMAL
            PosterTextAlignment.LEFT -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val baseCoupletSize = when (aspectRatio) {
            PosterAspectRatio.LANDSCAPE_16_9 -> 44f
            PosterAspectRatio.SQUARE_1_1 -> 52f
            PosterAspectRatio.PORTRAIT_4_5 -> 58f
            PosterAspectRatio.STORY_9_16 -> 62f
        } * fontScaleOverride.coerceIn(0.65f, 1.35f)

        val trTexts = if (includeTranslation) {
            safeVerses.mapNotNull { v ->
                v.urduTranslation?.joinToString(" ")?.takeIf { it.isNotBlank() }
            }
        } else emptyList()

        val mafhoomTexts = if (includeMafhoom) {
            verifiedMafhoomLines.filter { it.isNotBlank() }
        } else emptyList()

        // Dynamic StaticLayout auto-fit solver across all couplets + optional translation/Mafhoom
        var solvedSize = baseCoupletSize
        var solvedCoupletGap = coupletSpacingPx.coerceIn(14f, 76f)
        lateinit var solvedVerseLayouts: List<StaticLayout>
        var solvedExtraLayouts: List<StaticLayout> = emptyList()
        var totalTextBlockH = 0f

        while (true) {
            val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = resolvedTextColor
                textSize = solvedSize
                this.typeface = urduTypeface
            }
            val verseLayouts = safeVerses.map { v ->
                val text = v.originalLines.joinToString("\n")
                StaticLayout.Builder.obtain(text, 0, text.length, versePaint, textWidth)
                    .setAlignment(layoutAlign)
                    .setLineSpacing(14f, lineSpacingFactor.coerceIn(0.95f, 1.55f))
                    .build()
            }

            val noteSize = (solvedSize * 0.56f).coerceIn(18f, 34f)
            val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = resolvedMutedColor
                textSize = noteSize
                this.typeface = if (useEnglishSerifForNotes) englishTypeface ?: urduTypeface else urduTypeface
            }
            val extraStrings = trTexts + mafhoomTexts
            val extraLayouts = extraStrings.map { line ->
                StaticLayout.Builder.obtain(line, 0, line.length, notePaint, textWidth)
                    .setAlignment(layoutAlign)
                    .setLineSpacing(8f, 1.12f)
                    .build()
            }

            val coupletsH = verseLayouts.sumOf { it.height } +
                (verseLayouts.size - 1).coerceAtLeast(0) * solvedCoupletGap
            val extraH = if (extraLayouts.isEmpty()) 0f else {
                26f + extraLayouts.sumOf { it.height } + (extraLayouts.size - 1).coerceAtLeast(0) * 14f
            }
            totalTextBlockH = coupletsH + extraH

            if (totalTextBlockH <= availableHeight || solvedSize <= 20f) {
                solvedVerseLayouts = verseLayouts
                solvedExtraLayouts = extraLayouts
                break
            }
            solvedSize -= 2.5f
            solvedCoupletGap = (solvedCoupletGap * 0.92f).coerceAtLeast(12f)
        }

        val startY = when (verticalPlacement) {
            PosterVerticalPlacement.TOP -> topSafe
            PosterVerticalPlacement.CENTER ->
                (topSafe + ((availableHeight - totalTextBlockH) / 2f)).coerceAtLeast(topSafe)
            PosterVerticalPlacement.BOTTOM ->
                (bottomSafe - totalTextBlockH).coerceAtLeast(topSafe)
        }

        canvas.save()
        canvas.translate((width - textWidth) / 2f, startY)
        solvedVerseLayouts.forEachIndexed { idx, layout ->
            layout.draw(canvas)
            val advance = layout.height + if (idx < solvedVerseLayouts.lastIndex) solvedCoupletGap else 0f
            canvas.translate(0f, advance)
        }
        if (solvedExtraLayouts.isNotEmpty()) {
            canvas.translate(0f, 26f)
            solvedExtraLayouts.forEachIndexed { idx, layout ->
                layout.draw(canvas)
                val advance = layout.height + if (idx < solvedExtraLayouts.lastIndex) 14f else 0f
                canvas.translate(0f, advance)
            }
        }
        canvas.restore()

        val refY = height - marginY - (if (isLandscape) 78f else 118f)
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolvedMutedColor
            textSize = if (isLandscape) 26f else 32f
            textAlign = Paint.Align.CENTER
            this.typeface = if (isEnglishUi) englishTypeface ?: urduTypeface else urduTypeface
        }
        val refLabel = if (isEnglishUi) {
            "${poem.titleEnglish} • ${bookTitleEnglishFor(poem.bookUrdu)}"
        } else {
            "${poem.titleUrdu} • ${poem.bookUrdu}"
        }
        canvas.drawText(refLabel, width / 2f, refY, refPaint)

        val poetPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolvedAccentColor
            textSize = if (isLandscape) 30f else 36f
            textAlign = Paint.Align.CENTER
            this.typeface = if (isEnglishUi) englishTypeface ?: urduTypeface else urduTypeface
        }
        val poetFooter = if (isEnglishUi) {
            "Allama Muhammad Iqbal • Kalam-e-Hazrat Iqbal"
        } else {
            "علامہ محمد اقبال • کلامِ حضرت اقبالؒ"
        }
        canvas.drawText(poetFooter, width / 2f, refY + (if (isLandscape) 42f else 54f), poetPaint)

        return bitmap
    }

    private fun drawPosterFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        marginX: Float,
        marginY: Float,
        accentColor: Int,
        frameStyle: PosterFrameStyle
    ) {
        if (frameStyle == PosterFrameStyle.NONE) return
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            alpha = 185
            style = Paint.Style.STROKE
            strokeWidth = 3.6f
        }
        when (frameStyle) {
            PosterFrameStyle.DOUBLE_GOLD -> {
                canvas.drawRoundRect(
                    RectF(marginX + 16f, marginY + 16f, width - marginX - 16f, height - marginY - 16f),
                    34f,
                    34f,
                    borderPaint
                )
                borderPaint.strokeWidth = 1.4f
                borderPaint.alpha = 95
                canvas.drawRoundRect(
                    RectF(marginX + 30f, marginY + 30f, width - marginX - 30f, height - marginY - 30f),
                    26f,
                    26f,
                    borderPaint
                )
            }
            PosterFrameStyle.HAIRLINE -> {
                borderPaint.strokeWidth = 2f
                borderPaint.alpha = 150
                canvas.drawRoundRect(
                    RectF(marginX + 18f, marginY + 18f, width - marginX - 18f, height - marginY - 18f),
                    30f,
                    30f,
                    borderPaint
                )
            }
            PosterFrameStyle.CORNER_ORNAMENTS -> {
                borderPaint.strokeWidth = 2f
                borderPaint.alpha = 110
                canvas.drawRoundRect(
                    RectF(marginX + 20f, marginY + 20f, width - marginX - 20f, height - marginY - 20f),
                    28f,
                    28f,
                    borderPaint
                )
                val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    alpha = 210
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
                }
                val arm = 64f
                val l = marginX + 14f
                val t = marginY + 14f
                val r = width - marginX - 14f
                val b = height - marginY - 14f
                // 4 geometric corner brackets
                canvas.drawLine(l, t, l + arm, t, cornerPaint)
                canvas.drawLine(l, t, l, t + arm, cornerPaint)
                canvas.drawLine(r, t, r - arm, t, cornerPaint)
                canvas.drawLine(r, t, r, t + arm, cornerPaint)
                canvas.drawLine(l, b, l + arm, b, cornerPaint)
                canvas.drawLine(l, b, l, b - arm, cornerPaint)
                canvas.drawLine(r, b, r - arm, b, cornerPaint)
                canvas.drawLine(r, b, r, b - arm, cornerPaint)
            }
            PosterFrameStyle.PILL_GLASS -> {
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    alpha = 22
                    style = Paint.Style.FILL
                }
                val glassRect = RectF(marginX + 26f, marginY + 26f, width - marginX - 26f, height - marginY - 26f)
                canvas.drawRoundRect(glassRect, 48f, 48f, fillPaint)
                borderPaint.strokeWidth = 2.4f
                borderPaint.alpha = 135
                canvas.drawRoundRect(glassRect, 48f, 48f, borderPaint)
            }
            PosterFrameStyle.NONE -> Unit
        }
    }

    private fun drawPortraitWatermark(
        context: Context,
        canvas: Canvas,
        cardRect: RectF,
        placement: PortraitWatermarkPlacement,
        opacity: Float
    ) {
        val drawable = runCatching {
            ContextCompat.getDrawable(context, R.drawable.ic_kalam_logo_vector)
        }.getOrNull() ?: return

        val cardW = cardRect.width()
        val cardH = cardRect.height()
        val sizePx = when (placement) {
            PortraitWatermarkPlacement.FADED_BACKDROP -> (minOf(cardW, cardH) * 0.72f).toInt()
            PortraitWatermarkPlacement.CENTERED -> (minOf(cardW, cardH) * 0.44f).toInt()
            PortraitWatermarkPlacement.LEFT, PortraitWatermarkPlacement.RIGHT -> (minOf(cardW, cardH) * 0.34f).toInt()
            PortraitWatermarkPlacement.CORNER -> (minOf(cardW, cardH) * 0.16f).toInt()
            PortraitWatermarkPlacement.NONE -> return
        }.coerceAtLeast(64)

        val cx = when (placement) {
            PortraitWatermarkPlacement.LEFT -> (cardRect.left + sizePx * 0.56f).toInt()
            PortraitWatermarkPlacement.RIGHT -> (cardRect.right - sizePx * 0.56f).toInt()
            PortraitWatermarkPlacement.CORNER -> (cardRect.right - sizePx * 0.78f).toInt()
            else -> cardRect.centerX().toInt()
        }
        val cy = when (placement) {
            PortraitWatermarkPlacement.CORNER -> (cardRect.top + sizePx * 0.85f).toInt()
            else -> cardRect.centerY().toInt()
        }

        val half = sizePx / 2
        val mutated = drawable.mutate()
        mutated.alpha = (opacity * 255).toInt().coerceIn(10, 160)
        mutated.setBounds(cx - half, cy - half, cx + half, cy + half)
        mutated.draw(canvas)
    }

    fun sharePosterBitmap(
        context: Context,
        bitmap: Bitmap,
        verseId: String,
        poemTitle: String
    ): Boolean {
        return runCatching {
            val dir = File(context.cacheDir, "posters")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "sher_poster_${verseId.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, poemTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, poemTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    /**
     * Saves PNG cleanly into Gallery using scoped MediaStore on Android 10+ (API 29+)
     * with zero storage permissions.
     */
    fun savePosterToGallery(
        context: Context,
        bitmap: Bitmap,
        fileBaseName: String
    ): Boolean {
        val cleanName = "iqbal_${fileBaseName.replace(Regex("[^a-zA-Z0-9_-]"), "_")}_${System.currentTimeMillis()}.png"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, cleanName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/KalamEHazratIqbal")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            }.getOrDefault(false)
        } else {
            runCatching {
                val dir = File(context.cacheDir, "posters")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, cleanName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                true
            }.getOrDefault(false)
        }
    }
}

@Composable
fun SherPosterPreviewDialog(
    verse: Verse,
    poem: Poem,
    surfaceMode: ReadingSurfaceMode,
    effectiveDark: Boolean,
    onDismiss: () -> Unit,
    onShared: () -> Unit
) {
    SherPosterPreviewDialog(
        verses = listOf(verse),
        poem = poem,
        surfaceMode = surfaceMode,
        effectiveDark = effectiveDark,
        verifiedMafhoomByVerseId = emptyMap(),
        onDismiss = onDismiss,
        onShared = onShared
    )
}

@Composable
fun SherPosterPreviewDialog(
    verses: List<Verse>,
    poem: Poem,
    surfaceMode: ReadingSurfaceMode,
    effectiveDark: Boolean,
    verifiedMafhoomByVerseId: Map<String, String> = emptyMap(),
    onDismiss: () -> Unit,
    onShared: () -> Unit,
    onSavedToGallery: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val fontSettings = LocalUrduFontSettings.current
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val labelFont = uiFontFamily()
    val scope = rememberCoroutineScope()
    val safeVerses = remember(verses, poem.id) { verses.ifEmpty { poem.verses.take(1) } }
    val primaryVerse = safeVerses.first()

    var selectedTemplate by remember(surfaceMode, effectiveDark) {
        mutableStateOf(SherPosterHelper.defaultTemplateForSurface(surfaceMode, effectiveDark))
    }
    var selectedAspect by remember { mutableStateOf(PosterAspectRatio.PORTRAIT_4_5) }
    var selectedPosterFont by remember(fontSettings.option) { mutableStateOf(fontSettings.option) }
    var useEnglishSerifForNotes by remember(isEnglish) { mutableStateOf(isEnglish) }
    var portraitWatermark by remember { mutableStateOf(PortraitWatermarkPlacement.NONE) }
    var watermarkOpacity by remember { mutableFloatStateOf(0.14f) }
    var fontScaleOverride by remember { mutableFloatStateOf(1.0f) }
    var textAlignment by remember { mutableStateOf(PosterTextAlignment.CENTER) }
    var verticalPlacement by remember { mutableStateOf(PosterVerticalPlacement.CENTER) }
    var lineSpacingFactor by remember { mutableFloatStateOf(1.15f) }
    var coupletSpacingPx by remember { mutableFloatStateOf(38f) }
    var frameStyle by remember { mutableStateOf(PosterFrameStyle.DOUBLE_GOLD) }
    var colorOverride by remember { mutableStateOf(PosterColorOverride.TEMPLATE_DEFAULT) }

    val hasAnyTranslation = remember(safeVerses) {
        safeVerses.any { !it.urduTranslation.isNullOrEmpty() }
    }
    val verifiedMafhoomLines = remember(safeVerses, verifiedMafhoomByVerseId) {
        safeVerses.mapNotNull { verifiedMafhoomByVerseId[it.id]?.takeIf { m -> m.isNotBlank() } }
    }
    var includeTranslation by remember(safeVerses) { mutableStateOf(hasAnyTranslation && safeVerses.size == 1) }
    var includeMafhoom by remember(safeVerses) { mutableStateOf(false) }

    var isExportingVideo by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val posterBitmap = remember(
        safeVerses,
        selectedPosterFont,
        selectedTemplate,
        selectedAspect,
        includeTranslation,
        portraitWatermark,
        watermarkOpacity,
        fontScaleOverride,
        textAlignment,
        verticalPlacement,
        lineSpacingFactor,
        coupletSpacingPx,
        frameStyle,
        colorOverride,
        useEnglishSerifForNotes,
        includeMafhoom,
        verifiedMafhoomLines,
        isEnglish
    ) {
        SherPosterHelper.renderPosterBitmap(
            context = context,
            verses = safeVerses,
            poem = poem,
            fontOption = selectedPosterFont,
            surfaceMode = surfaceMode,
            effectiveDark = effectiveDark,
            template = selectedTemplate,
            aspectRatio = selectedAspect,
            includeTranslation = includeTranslation,
            portraitWatermark = portraitWatermark,
            watermarkOpacity = watermarkOpacity,
            fontScaleOverride = fontScaleOverride,
            textAlignment = textAlignment,
            verticalPlacement = verticalPlacement,
            lineSpacingFactor = lineSpacingFactor,
            coupletSpacingPx = coupletSpacingPx,
            frameStyle = frameStyle,
            colorOverride = colorOverride,
            useEnglishSerifForNotes = useEnglishSerifForNotes,
            verifiedMafhoomLines = verifiedMafhoomLines,
            includeMafhoom = includeMafhoom,
            isEnglishUi = isEnglish
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides uiLayoutDirection()) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 16.dp)
                    .widthIn(max = 540.dp)
                    .heightIn(max = 720.dp)
                    .testTag("sher_poster_preview_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header + Live Poster Preview + Scrollable Studio Controls
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiText("پوسٹر و ویڈیو اسٹوڈیو", "Poster & Video Studio"),
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = uiText(
                                        "${safeVerses.size} شعر • ${PosterTemplate.entries.size} نمونے",
                                        "${safeVerses.size} couplet(s) • ${PosterTemplate.entries.size} themes"
                                    ),
                                    style = TextStyle(
                                        fontFamily = labelFont,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Image(
                            bitmap = posterBitmap.asImageBitmap(),
                            contentDescription = uiText("شعری پوسٹر کا پیش منظر", "Couplet poster preview"),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .heightIn(max = 185.dp)
                                .aspectRatio(selectedAspect.widthPx.toFloat() / selectedAspect.heightPx.toFloat())
                                .clip(RoundedCornerShape(14.dp))
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // 20+ Curated Templates
                        StudioSectionLabel(uiText("پسِ منظر (${PosterTemplate.entries.size} منتخب نمونے)", "Themes (${PosterTemplate.entries.size} Curated)"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poster_templates_row")
                        ) {
                            items(PosterTemplate.entries, key = { it.id }) { tmpl ->
                                FilterChip(
                                    selected = selectedTemplate == tmpl,
                                    onClick = { selectedTemplate = tmpl },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(tmpl.cardColor))
                                                .border(1.5.dp, Color(tmpl.accentColor), CircleShape)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isEnglish) tmpl.titleEnglish else tmpl.titleUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("poster_template_${tmpl.id}")
                                )
                            }
                        }

                        // 4 Aspect Ratios
                        StudioSectionLabel(uiText("تناسبِ تصویر", "Aspect Ratio"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poster_aspect_row")
                        ) {
                            items(PosterAspectRatio.entries, key = { it.id }) { ratio ->
                                FilterChip(
                                    selected = selectedAspect == ratio,
                                    onClick = { selectedAspect = ratio },
                                    label = {
                                        Text(
                                            text = if (isEnglish) ratio.labelEnglish else ratio.labelUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("poster_aspect_${ratio.id}")
                                )
                            }
                        }

                        // Quick Style Presets
                        StudioSectionLabel(uiText("فوری انداز", "Quick Presets"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(SherPosterHelper.quickPresets, key = { it.id }) { preset ->
                                FilterChip(
                                    selected = selectedTemplate == preset.template && selectedAspect == preset.aspectRatio,
                                    onClick = {
                                        selectedTemplate = preset.template
                                        selectedAspect = preset.aspectRatio
                                    },
                                    label = {
                                        Text(
                                            text = if (isEnglish) preset.labelEnglish else preset.labelUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    }
                                )
                            }
                        }

                        // Independent Poster Font Selector (10 Urdu fonts + Cormorant Garamond for notes/English)
                        StudioSectionLabel(uiText("پوسٹر خط (فونٹ)", "Poster Font"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poster_fonts_row")
                        ) {
                            items(UrduFontOption.entries, key = { it.id }) { fontOpt ->
                                FilterChip(
                                    selected = selectedPosterFont == fontOpt && !useEnglishSerifForNotes,
                                    onClick = {
                                        selectedPosterFont = fontOpt
                                        useEnglishSerifForNotes = false
                                    },
                                    label = {
                                        Text(
                                            text = if (isEnglish) fontOpt.displayNameEnglish else fontOpt.displayNameUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("poster_font_${fontOpt.id}")
                                )
                            }
                            item(key = "cormorant_serif_notes") {
                                FilterChip(
                                    selected = useEnglishSerifForNotes,
                                    onClick = { useEnglishSerifForNotes = !useEnglishSerifForNotes },
                                    label = {
                                        Text(
                                            text = uiText("انگریزی سیریف (کورمورینٹ)", "Cormorant Serif Notes"),
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("poster_font_cormorant_serif")
                                )
                            }
                        }

                        // Portrait Watermark Placement + Opacity
                        StudioSectionLabel(uiText("تصویری مہر (واٹر مارک)", "Portrait Watermark"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poster_watermark_row")
                        ) {
                            items(PortraitWatermarkPlacement.entries, key = { it.id }) { placement ->
                                FilterChip(
                                    selected = portraitWatermark == placement,
                                    onClick = { portraitWatermark = placement },
                                    label = {
                                        Text(
                                            text = if (isEnglish) placement.labelEnglish else placement.labelUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("poster_watermark_${placement.id}")
                                )
                            }
                        }
                        if (portraitWatermark != PortraitWatermarkPlacement.NONE) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiText("شفافیت", "Opacity"),
                                    style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp),
                                    modifier = Modifier.width(68.dp)
                                )
                                Slider(
                                    value = watermarkOpacity,
                                    onValueChange = { watermarkOpacity = it },
                                    valueRange = 0.05f..0.45f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("poster_watermark_opacity_slider")
                                )
                            }
                        }

                        // Alignment & Vertical Placement
                        StudioSectionLabel(uiText("ترتیب و مقام", "Alignment & Placement"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PosterTextAlignment.entries, key = { it.id }) { alignOpt ->
                                FilterChip(
                                    selected = textAlignment == alignOpt,
                                    onClick = { textAlignment = alignOpt },
                                    label = {
                                        Text(
                                            text = if (isEnglish) alignOpt.labelEnglish else alignOpt.labelUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    }
                                )
                            }
                            items(PosterVerticalPlacement.entries, key = { "v_${it.id}" }) { vertOpt ->
                                FilterChip(
                                    selected = verticalPlacement == vertOpt,
                                    onClick = { verticalPlacement = vertOpt },
                                    label = {
                                        Text(
                                            text = if (isEnglish) "Pos: ${vertOpt.labelEnglish}" else "مقام: ${vertOpt.labelUrdu}",
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    }
                                )
                            }
                        }

                        // Frame Style & Custom Color Overrides
                        StudioSectionLabel(uiText("حاشیہ و رنگ", "Frame & Color Accent"))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PosterFrameStyle.entries, key = { it.id }) { frame ->
                                FilterChip(
                                    selected = frameStyle == frame,
                                    onClick = { frameStyle = frame },
                                    label = {
                                        Text(
                                            text = if (isEnglish) frame.labelEnglish else frame.labelUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    }
                                )
                            }
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PosterColorOverride.entries, key = { it.id }) { preset ->
                                FilterChip(
                                    selected = colorOverride == preset,
                                    onClick = { colorOverride = preset },
                                    label = {
                                        Text(
                                            text = if (isEnglish) preset.labelEnglish else preset.labelUrdu,
                                            style = TextStyle(fontFamily = labelFont, fontSize = 11.sp)
                                        )
                                    }
                                )
                            }
                        }

                        // Typography Scale, Line Spacing & Couplet Spacing Sliders
                        StudioSectionLabel(uiText("حجمِ خط و فاصلہ", "Size & Spacing"))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiText("حجم", "Scale"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp),
                                modifier = Modifier.width(68.dp)
                            )
                            Slider(
                                value = fontScaleOverride,
                                onValueChange = { fontScaleOverride = it },
                                valueRange = 0.72f..1.30f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiText("سطور", "Lines"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp),
                                modifier = Modifier.width(68.dp)
                            )
                            Slider(
                                value = lineSpacingFactor,
                                onValueChange = { lineSpacingFactor = it },
                                valueRange = 0.98f..1.48f,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (safeVerses.size > 1) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiText("اشعار", "Couplets"),
                                    style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp),
                                    modifier = Modifier.width(68.dp)
                                )
                                Slider(
                                    value = coupletSpacingPx,
                                    onValueChange = { coupletSpacingPx = it },
                                    valueRange = 16f..72f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (hasAnyTranslation || verifiedMafhoomLines.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (hasAnyTranslation) {
                                    item(key = "toggle_poster_translation") {
                                        FilterChip(
                                            selected = includeTranslation,
                                            onClick = { includeTranslation = !includeTranslation },
                                            label = {
                                                Text(
                                                    text = uiText("اردو ترجمہ شامل کریں", "Include Translation"),
                                                    style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp)
                                                )
                                            }
                                        )
                                    }
                                }
                                if (verifiedMafhoomLines.isNotEmpty()) {
                                    item(key = "toggle_poster_mafhoom") {
                                        FilterChip(
                                            selected = includeMafhoom,
                                            onClick = { includeMafhoom = !includeMafhoom },
                                            label = {
                                                Text(
                                                    text = uiText("مفہوم شامل کریں", "Include Mafhoom"),
                                                    style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        statusMessage?.let { msg ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = msg,
                                style = TextStyle(fontFamily = labelFont, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

                    // Fixed non-scrolling bottom footer: Save PNG, Share PNG, Video Reel, Close
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val saved = withContext(Dispatchers.IO) {
                                            SherPosterHelper.savePosterToGallery(
                                                context = context,
                                                bitmap = posterBitmap,
                                                fileBaseName = primaryVerse.id
                                            )
                                        }
                                        statusMessage = if (saved) {
                                            if (isEnglish) "Saved PNG to Gallery" else "پوسٹر گیلری میں محفوظ ہو گیا"
                                        } else {
                                            if (isEnglish) "Could not save PNG" else "محفوظ کرنے میں دشواری پیش آئی"
                                        }
                                        onSavedToGallery(saved)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sher_poster_save_btn")
                            ) {
                                Text(
                                    text = uiText("محفوظ PNG", "Save PNG"),
                                    style = TextStyle(fontFamily = labelFont, fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                enabled = !isExportingVideo,
                                onClick = {
                                    isExportingVideo = true
                                    statusMessage = if (isEnglish) "Rendering MP4 reel..." else "ویڈیو ریل تیار کی جا رہی ہے..."
                                    scope.launch {
                                        val result = withContext(Dispatchers.IO) {
                                            VerseVideoExporter.exportVerseReelMp4(
                                                context = context,
                                                verses = safeVerses,
                                                poem = poem,
                                                fontOption = selectedPosterFont,
                                                includeTranslation = includeTranslation
                                            )
                                        }
                                        isExportingVideo = false
                                        result.onSuccess { file ->
                                            VerseVideoExporter.shareVideoFile(context, file, poem.titleUrdu)
                                            statusMessage = if (isEnglish) "Video reel ready to share" else "ویڈیو ریل شریک کرنے کے لیے تیار ہے"
                                        }.onFailure {
                                            statusMessage = if (isEnglish) {
                                                "MP4 encoder unavailable on this device; share PNG instead."
                                            } else {
                                                "اس آلے پر MP4 انکوڈر دستیاب نہیں؛ تصویر شریک کیجیے۔"
                                            }
                                        }
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sher_video_reel_btn")
                            ) {
                                Text(
                                    text = if (isExportingVideo) uiText("تیاری...", "Wait...") else uiText("ویڈیو ریل", "Reel"),
                                    style = TextStyle(fontFamily = labelFont, fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = {
                                    if (SherPosterHelper.sharePosterBitmap(context, posterBitmap, primaryVerse.id, poem.titleUrdu)) {
                                        onShared()
                                    }
                                    onDismiss()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sher_poster_share_btn")
                            ) {
                                Icon3D(
                                    imageVector = KalamIcons.ParwazShare,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    size = 14.dp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = uiText("شریک", "Share"),
                                    style = TextStyle(fontFamily = labelFont, fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }
                        }

                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("sher_poster_close_btn")
                        ) {
                            Text(
                                text = uiText("بند کریں", "Close"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSectionLabel(text: String) {
    val labelFont = uiFontFamily()
    Text(
        text = text,
        style = TextStyle(
            fontFamily = labelFont,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp)
    )
}
