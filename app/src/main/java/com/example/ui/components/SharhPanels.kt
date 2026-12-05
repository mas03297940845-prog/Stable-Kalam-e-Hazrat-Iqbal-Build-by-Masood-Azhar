package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.HistoricalPoemStory
import com.example.model.IqbalConceptEntry
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.Poem
import com.example.model.QuranRef
import com.example.model.SharhEntry
import com.example.model.SharhReviewStatus
import com.example.model.SharhWord
import com.example.model.Verse
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.CorrectionTargetType
import com.example.util.UrduNumeralFormatter

/**
 * Compact Whole-Poem Overview card displayed below the Poem Header in PoemDetailScreen.
 * Source citations remain internal on SharhEntry and are intentionally hidden inside reader cards.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoemOverviewCard(
    poem: Poem,
    overviewSharh: SharhEntry?,
    historicalStory: HistoricalPoemStory?,
    closingReflectionQuestion: String,
    useUrduNumerals: Boolean,
    onReportPoemCorrection: () -> Unit,
    onOpenSourcesCredits: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val labelFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    var expanded by remember(poem.id) { mutableStateOf(false) }

    val summaryText = remember(poem.id, overviewSharh, isEnglish) {
        if (isEnglish) {
            overviewSharh?.mafhoomEnglish?.takeIf { it.isNotBlank() }
                ?: poem.aboutEnglish.takeIf { it.isNotBlank() }
                ?: overviewSharh?.mafhoom?.takeIf { it.isNotBlank() }
                ?: poem.aboutUrdu
        } else {
            overviewSharh?.mafhoom?.takeIf { it.isNotBlank() } ?: poem.aboutUrdu
        }
    }
    val summaryIsUrdu = !isEnglish || (overviewSharh?.mafhoomEnglish.isNullOrBlank() && poem.aboutEnglish.isBlank())

    val documentedDatePlace = remember(poem.id, historicalStory, isEnglish) {
        listOfNotNull(
            poem.year.takeIf { it.isNotBlank() },
            if (isEnglish) null else historicalStory?.yearAndPlaceUrdu?.takeIf { it.isNotBlank() }
        ).distinct().joinToString(" • ")
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.90f),
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("poem_overview_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides uiLayoutDirection()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon3D(
                            imageVector = KalamIcons.LughatBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 18.dp
                        )
                        Text(
                            text = uiText("نظم کا تعارف و خلاصہ", "Poem Overview"),
                            style = TextStyle(
                                fontFamily = labelFont,
                                fontSize = if (isEnglish) 16.sp else 15.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = onReportPoemCorrection,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("poem_report_correction_btn")
                        ) {
                            Text(
                                text = uiText("غلطی کی نشاندہی", "Report"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp)
                            )
                        }
                        TextButton(
                            onClick = { expanded = !expanded },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("poem_overview_toggle_btn")
                        ) {
                            Text(
                                text = if (expanded) uiText("مختصر", "Less") else uiText("تفصیل", "Details"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 12.sp)
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (poem.meterOrForm.isNotBlank()) {
                        SharhPillBadge(
                            text = uiText("صنف: ${poem.meterOrForm}", "Form: ${poem.meterOrForm}"),
                            useUrduFont = true
                        )
                    }
                    if (documentedDatePlace.isNotBlank()) {
                        SharhPillBadge(
                            text = if (isEnglish) documentedDatePlace else UrduNumeralFormatter.formatInText(documentedDatePlace, useUrduNumerals),
                            useUrduFont = !isEnglish
                        )
                    }
                    if (overviewSharh != null) {
                        SharhReviewBadge(status = overviewSharh.reviewStatus)
                    }
                }

                if (summaryText.isNotBlank()) {
                    if (summaryIsUrdu) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            UrduText(
                                text = summaryText,
                                baseFontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = if (expanded) Int.MAX_VALUE else 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Text(
                            text = summaryText,
                            style = TextStyle(
                                fontFamily = labelFont,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = if (expanded) Int.MAX_VALUE else 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (expanded) {
                    if (overviewSharh != null && overviewSharh.tashreeh.isNotBlank()) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            UrduText(
                                text = overviewSharh.tashreeh,
                                baseFontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (closingReflectionQuestion.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                UrduText(
                                    text = "سوالِ فکر: $closingReflectionQuestion",
                                    baseFontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Three-layer collapsible Sharh panel rendered directly beneath a couplet:
 * 1. لفظ بہ لفظ (Word-by-word)
 * 2. مفہوم -> تشریح -> پسِ منظر
 * 3. حوالے (Quranic refs bottom sheet, Historical Biography links, Iqbal Concept links)
 * Source citations & credits links remain hidden inside the reader pane.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoupletSharhCollapsiblePanel(
    poem: Poem,
    verse: Verse,
    coupletSharh: SharhEntry?,
    conceptsLexicon: List<IqbalConceptEntry>,
    useUrduNumerals: Boolean,
    onLookupWord: (String, Verse) -> LughatEntry,
    onWordDetailClick: (String) -> Unit,
    onOpenQuranRef: (QuranRef) -> Unit,
    onOpenHistoricalRef: (String) -> Unit,
    onOpenConcept: (String) -> Unit,
    onOpenSourcesCredits: () -> Unit = {},
    onReportCorrection: (CorrectionTargetType, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val labelFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val conceptById = remember(conceptsLexicon) { conceptsLexicon.associateBy { it.id } }

    // Layer 1 word-by-word glosses: from seeded SharhWords, or non-empty Lughat lookups for verse words
    val resolvedWordGlosses: List<SharhWord> = remember(verse.id, coupletSharh) {
        if (coupletSharh != null && coupletSharh.words.isNotEmpty()) {
            coupletSharh.words
        } else {
            val tokens = verse.originalLines
                .flatMap { it.split(Regex("[\\s،۔؟!؛:\\u00AB\\u00BB\"'()\\[\\]\\-…*]+")) }
                .map { it.trim() }
                .filter { it.length >= 2 }
                .distinct()
            tokens.mapNotNull { token ->
                val lookup = onLookupWord(token, verse)
                if (lookup.isFound && lookup.meaningsUrdu.isNotEmpty()) {
                    SharhWord(
                        word = lookup.word,
                        meaning = lookup.meaningsUrdu.take(2).joinToString("؛ "),
                        origin = lookup.origin
                    )
                } else {
                    null
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .testTag("couplet_sharh_panel_${verse.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides uiLayoutDirection()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEnglish) {
                            "Couplet ${verse.index} Commentary"
                        } else {
                            UrduNumeralFormatter.formatInText("شرحِ شعر ${verse.index}", useUrduNumerals)
                        },
                        style = TextStyle(
                            fontFamily = labelFont,
                            fontSize = if (isEnglish) 15.sp else 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    if (coupletSharh != null) {
                        SharhReviewBadge(status = coupletSharh.reviewStatus)
                    } else {
                        SharhPillBadge(text = uiText("الفاظ و لغت", "Vocabulary"))
                    }
                }

                // Layer 1: Word-by-word glosses
                if (resolvedWordGlosses.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sharh_layer_words_${verse.id}")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Text(
                                text = uiText("۱۔ لفظ بہ لفظ معانی", "1. Word-by-Word Meanings"),
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    resolvedWordGlosses.forEach { w ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.clickable { onWordDetailClick(w.word) }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = w.word,
                                                    style = TextStyle(
                                                        fontFamily = activeUrduFont,
                                                        fontSize = 13.5.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                )
                                                Text(
                                                    text = " : ${w.meaning}",
                                                    style = TextStyle(
                                                        fontFamily = activeUrduFont,
                                                        fontSize = 12.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Persian helper sequence
                if (poem.language == KalamLanguage.PERSIAN && !verse.urduTranslation.isNullOrEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Text(
                                text = uiText("اردو ترجمہ", "Urdu Translation"),
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                verse.urduTranslation.forEach { line ->
                                    UrduText(
                                        text = line,
                                        baseFontSize = 14.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Layer 2: Mafhoom -> Tashreeh -> Background
                if (coupletSharh != null) {
                    val activeMafhoom = if (isEnglish && coupletSharh.mafhoomEnglish.isNotBlank()) {
                        coupletSharh.mafhoomEnglish
                    } else {
                        coupletSharh.mafhoom
                    }
                    if (activeMafhoom.isNotBlank()) {
                        SharhProseBlock(
                            heading = uiText("۲۔ مفہوم", "2. Mafhoom (Essence)"),
                            body = activeMafhoom,
                            bodyIsEnglish = isEnglish && coupletSharh.mafhoomEnglish.isNotBlank(),
                            testTag = "sharh_mafhoom_${verse.id}"
                        )
                    }
                    if (coupletSharh.tashreeh.isNotBlank()) {
                        SharhProseBlock(
                            heading = uiText("تشریح", "Detailed Commentary"),
                            body = coupletSharh.tashreeh,
                            bodyIsEnglish = false,
                            testTag = "sharh_tashreeh_${verse.id}"
                        )
                    }
                    if (coupletSharh.background.isNotBlank()) {
                        SharhProseBlock(
                            heading = uiText("پسِ منظر", "Historical Context"),
                            body = coupletSharh.background,
                            bodyIsEnglish = false,
                            testTag = "sharh_background_${verse.id}"
                        )
                    }

                    // Layer 3: Quranic refs, Historical refs, Iqbal Concepts
                    val hasAnyRefs = coupletSharh.quranicRefs.isNotEmpty() ||
                        coupletSharh.historicalRefs.isNotEmpty() ||
                        coupletSharh.conceptIds.isNotEmpty()
                    if (hasAnyRefs) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = uiText("۳۔ حوالے و اصطلاحات", "3. References & Concepts"),
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                coupletSharh.quranicRefs.forEach { qRef ->
                                    Surface3D(
                                        onClick = { onOpenQuranRef(qRef) },
                                        shape = RoundedCornerShape(50),
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                        elevation = 1.dp,
                                        modifier = Modifier.testTag("sharh_quran_ref_${qRef.id}")
                                    ) {
                                        Text(
                                            text = uiText("قرآن: ${qRef.surah} (${qRef.ayah})", "Quran: ${qRef.surah} (${qRef.ayah})"),
                                            style = TextStyle(
                                                fontFamily = activeUrduFont,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                coupletSharh.historicalRefs.forEach { hRef ->
                                    Surface3D(
                                        onClick = { onOpenHistoricalRef(hRef.sectionId) },
                                        shape = RoundedCornerShape(50),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                                        elevation = 1.dp,
                                        modifier = Modifier.testTag("sharh_hist_ref_${hRef.sectionId}")
                                    ) {
                                        Text(
                                            text = uiText("تاریخی حوالہ: ${hRef.label}", "History: ${hRef.label}"),
                                            style = TextStyle(
                                                fontFamily = activeUrduFont,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                coupletSharh.conceptIds.forEach { cid ->
                                    val concept = conceptById[cid]
                                    val title = if (isEnglish) concept?.termEnglish ?: cid else concept?.termUrdu ?: cid
                                    Surface3D(
                                        onClick = { onOpenConcept(cid) },
                                        shape = RoundedCornerShape(50),
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                        elevation = 1.dp,
                                        modifier = Modifier.testTag("sharh_concept_ref_$cid")
                                    ) {
                                        Text(
                                            text = uiText("تصورِ اقبال: $title", "Concept: $title"),
                                            style = TextStyle(
                                                fontFamily = labelFont,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = {
                                val excerpt = coupletSharh.mafhoom.ifBlank { verse.originalLines.joinToString(" / ") }
                                onReportCorrection(CorrectionTargetType.SHARH, excerpt)
                            },
                            modifier = Modifier.testTag("sharh_report_correction_${verse.id}")
                        ) {
                            Text(
                                text = uiText("غلطی کی نشاندہی", "Report Correction"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 11.5.sp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = uiText(
                            "اس شعر کی مستند تشریح ابھی زیرِ تدوین ہے؛ الفاظ کے معانی اوپر لفظ بہ لفظ دیکھیں یا لغت کے لیے کسی بھی لفظ پر ٹچ کریں۔",
                            "Verified commentary for this couplet is under review. View word-by-word meanings above or tap any word in the couplet for the Lughat."
                        ),
                        style = TextStyle(
                            fontFamily = labelFont,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = {
                                onReportCorrection(
                                    CorrectionTargetType.SHARH,
                                    verse.originalLines.joinToString("\n")
                                )
                            }
                        ) {
                            Text(
                                text = uiText("غلطی کی نشاندہی / شرح تجویز کریں", "Suggest Correction / Commentary"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 12.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SharhProseBlock(
    heading: String,
    body: String,
    bodyIsEnglish: Boolean,
    testTag: String
) {
    val labelFont = uiFontFamily()
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Text(
            text = heading,
            style = TextStyle(
                fontFamily = labelFont,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary
            )
        )
        if (bodyIsEnglish) {
            Text(
                text = body,
                style = TextStyle(
                    fontFamily = labelFont,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                UrduText(
                    text = body,
                    baseFontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SharhReviewBadge(status: SharhReviewStatus) {
    val labelFont = uiFontFamily()
    val containerColor = if (status.isAuthoritative) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
    }
    val textColor = if (status.isAuthoritative) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = uiText(status.badgeUrdu, status.badgeEnglish),
            style = TextStyle(
                fontFamily = labelFont,
                fontSize = 11.sp,
                lineHeight = 18.sp,
                color = textColor
            ),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SharhPillBadge(text: String, useUrduFont: Boolean = false) {
    val font = if (useUrduFont) LocalUrduFontSettings.current.fontFamily else uiFontFamily()
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = font,
                fontSize = 11.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

/**
 * Bottom sheet displaying verified Arabic Quranic text & Urdu translation from supplied QuranRef dataset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReferenceBottomSheet(
    quranRef: QuranRef,
    sourceTitleUrdu: String = "",
    onDismiss: () -> Unit
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val labelFont = uiFontFamily()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides uiLayoutDirection()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = uiText(
                        "قرآنی حوالہ — سورۃ ${quranRef.surah} (${quranRef.ayah})",
                        "Quranic Reference — Surah ${quranRef.surah} (${quranRef.ayah})"
                    ),
                    style = TextStyle(
                        fontFamily = labelFont,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = quranRef.arabicText,
                            style = TextStyle(
                                fontFamily = activeUrduFont,
                                fontSize = 21.sp,
                                lineHeight = 38.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                if (quranRef.urduMeaning.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        UrduText(
                            text = quranRef.urduMeaning,
                            baseFontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

/**
 * Side-by-side / stacked comparison panel contrasting the original couplet with Persian->Urdu translation,
 * English translation, and verified Mafhoom (when authoritative). Source citations stay hidden here.
 */
@Composable
fun CoupletComparePanel(
    poem: Poem,
    verse: Verse,
    coupletSharh: SharhEntry?,
    modifier: Modifier = Modifier
) {
    val labelFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val verifiedMafhoom = if (coupletSharh != null && coupletSharh.reviewStatus.isAuthoritative) {
        if (isEnglish) coupletSharh.mafhoomEnglish.ifBlank { coupletSharh.mafhoom } else coupletSharh.mafhoom
    } else {
        ""
    }
    val hasUrduTr = poem.language == KalamLanguage.PERSIAN && !verse.urduTranslation.isNullOrEmpty()
    val hasEnTr = verse.englishTranslation.isNotEmpty()
    if (!hasUrduTr && !hasEnTr && verifiedMafhoom.isBlank()) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .testTag("couplet_compare_panel_${verse.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides uiLayoutDirection()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = uiText("تقابلی مطالعہ", "Side-by-Side Comparison"),
                    style = TextStyle(
                        fontFamily = labelFont,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                if (hasUrduTr) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = uiText("اردو ترجمہ", "Urdu Translation"),
                            style = TextStyle(
                                fontFamily = labelFont,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            verse.urduTranslation.orEmpty().forEach { line ->
                                UrduText(
                                    text = line,
                                    baseFontSize = 14.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                if (hasEnTr) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = uiText("انگریزی ترجمہ", "English Translation"),
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                            verse.englishTranslation.forEach { enLine ->
                                Text(
                                    text = enLine,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 15.5.sp,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                if (verifiedMafhoom.isNotBlank()) {
                    val mafhoomIsEn = isEnglish && coupletSharh?.mafhoomEnglish?.isNotBlank() == true
                    SharhProseBlock(
                        heading = uiText("مستند مفہوم", "Verified Mafhoom"),
                        body = verifiedMafhoom,
                        bodyIsEnglish = mafhoomIsEn,
                        testTag = "compare_mafhoom_${verse.id}"
                    )
                }
            }
        }
    }
}

