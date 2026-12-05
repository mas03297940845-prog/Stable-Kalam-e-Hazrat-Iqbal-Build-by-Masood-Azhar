package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ByaazCollectionEntity
import com.example.model.LughatDictionaryRecord
import com.example.model.LughatEntry
import com.example.model.Verse
import com.example.ui.theme.LocalUrduFontSettings
import com.example.util.CorrectionPayload
import com.example.util.CorrectionReportHelper
import com.example.util.CorrectionTargetType

/**
 * Renders an Urdu or Persian line as an unbroken Text composable (preserving ligatures & zero dotted underlines)
 * while accurately detecting word taps and optional couplet long-presses.
 */
@Composable
fun TappableUrduCoupletLine(
    text: String,
    baseFontSize: TextUnit,
    color: Color,
    onWordTap: ((String) -> Unit)? = null,
    onLongPressCouplet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val fontSettings = LocalUrduFontSettings.current
    val scaledSize = baseFontSize * fontSettings.fontScale
    val lineMultiplier = fontSettings.option.lineHeightMultiplier * fontSettings.lineSpacingMultiplier
    var textLayoutResult by remember(text, fontSettings) { mutableStateOf<TextLayoutResult?>(null) }

    val gestureModifier = if (onWordTap != null || onLongPressCouplet != null) {
        modifier.pointerInput(text, onWordTap, onLongPressCouplet) {
            detectTapGestures(
                onLongPress = { onLongPressCouplet?.invoke() },
                onTap = { tapOffset ->
                    if (onWordTap == null) return@detectTapGestures
                    val layout = textLayoutResult ?: return@detectTapGestures
                    val lineIdx = layout.getLineForVerticalPosition(tapOffset.y)
                        .coerceIn(0, (layout.lineCount - 1).coerceAtLeast(0))
                    val lineLeft = layout.getLineLeft(lineIdx)
                    val lineRight = layout.getLineRight(lineIdx)
                    if (tapOffset.x < lineLeft - 24f || tapOffset.x > lineRight + 24f) {
                        onLongPressCouplet?.invoke()
                        return@detectTapGestures
                    }
                    val rawOffset = layout.getOffsetForPosition(tapOffset)
                    val tappedWord = extractWordAtOffset(text, rawOffset)
                    if (tappedWord.isNotBlank()) {
                        onWordTap(tappedWord)
                    } else {
                        onLongPressCouplet?.invoke()
                    }
                }
            )
        }
    } else {
        modifier
    }

    Text(
        text = text,
        style = TextStyle(
            fontFamily = fontSettings.fontFamily,
            fontSize = scaledSize,
            lineHeight = scaledSize * lineMultiplier,
            color = color,
            platformStyle = PlatformTextStyle(includeFontPadding = true),
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Proportional,
                trim = LineHeightStyle.Trim.None
            )
        ),
        textAlign = TextAlign.Center,
        onTextLayout = { textLayoutResult = it },
        modifier = gestureModifier
    )
}

private val PUNCTUATION_OR_SPACE_CHARS = setOf(
    ' ', '\t', '\n', '\r',
    '،', '۔', '؟', '!', '؛', ':', '\u00AB', '\u00BB', '"', '\'',
    '(', ')', '[', ']', '-', '…', '*', '.', ',', ';'
)

internal fun extractWordAtOffset(text: String, rawOffset: Int): String {
    if (text.isBlank()) return ""
    var idx = rawOffset.coerceIn(0, text.length - 1)
    if (text[idx] in PUNCTUATION_OR_SPACE_CHARS) {
        val leftValid = idx > 0 && text[idx - 1] !in PUNCTUATION_OR_SPACE_CHARS
        val rightValid = idx + 1 < text.length && text[idx + 1] !in PUNCTUATION_OR_SPACE_CHARS
        idx = when {
            leftValid -> idx - 1
            rightValid -> idx + 1
            else -> return ""
        }
    }
    var start = idx
    while (start > 0 && text[start - 1] !in PUNCTUATION_OR_SPACE_CHARS) {
        start--
    }
    var end = idx + 1
    while (end < text.length && text[end] !in PUNCTUATION_OR_SPACE_CHARS) {
        end++
    }
    return text.substring(start, end).trim()
}

/**
 * Multi-dictionary Urdu & Persian Lughat dialog with source credit, stem/morphology fallback,
 * example usage slot, and honest missing-word reporting (never invents meanings).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LughatPopupDialog(
    entry: LughatEntry,
    onSelectRelatedWord: (String) -> Unit,
    onReportMissingWord: ((String) -> Unit)? = null,
    onOpenSourcesCredits: (() -> Unit)? = null,
    onSaveWordCard: ((LughatEntry) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val activeFont = com.example.ui.theme.uiFontFamily()
    val urduFont = LocalUrduFontSettings.current.fontFamily
    val layoutDir = com.example.ui.theme.uiLayoutDirection()
    val isEnglish = com.example.ui.theme.LocalAppLanguage.current == com.example.model.AppLanguage.ENGLISH
    val records = remember(entry) {
        if (entry.dictionaryRecords.isNotEmpty()) {
            entry.dictionaryRecords
        } else if (entry.meaningsUrdu.isNotEmpty()) {
            listOf(
                LughatDictionaryRecord(
                    headword = entry.word,
                    sourceId = "urdu_lughat_builtin",
                    dictLabel = "بنیادی فرہنگ",
                    origin = entry.origin,
                    language = com.example.model.KalamLanguage.URDU,
                    meaningsUrdu = entry.meaningsUrdu,
                    exampleUsage = "",
                    nuanceNote = entry.nuanceNote
                )
            )
        } else {
            emptyList()
        }
    }
    var selectedRecordIndex by remember(entry) { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .widthIn(max = 520.dp)
                    .heightIn(max = 580.dp)
                    .shadow(16.dp, RoundedCornerShape(26.dp))
                    .testTag("lughat_popup_dialog")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                FlowRow(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = entry.word,
                                        style = TextStyle(
                                            fontFamily = urduFont,
                                            fontSize = 27.sp,
                                            lineHeight = 42.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier.testTag("lughat_popup_headword")
                                    )
                                    LughatBadge(text = translateWordOrigin(entry.origin, isEnglish))
                                    entry.matchedFromForm?.let { base ->
                                        LughatBadge(
                                            text = if (isEnglish) "Root: $base" else "اصل / مادہ: $base"
                                        )
                                    }
                                }
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .pressScale3D(onClick = onDismiss)
                                    .minimumInteractiveComponentSize()
                                    .testTag("lughat_close_button")
                            ) {
                                Icon3D(
                                    imageVector = KalamIcons.ClearCross,
                                    contentDescription = if (isEnglish) "Close" else "بند کریں",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    size = 20.dp
                                )
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        if (!entry.isFound || records.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lughat_missing_word_card")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Text(
                                        text = if (isEnglish) {
                                            "Lexicon meaning is not yet bundled for this word. You can submit it for review."
                                        } else {
                                            "اس لفظ کے معنی دستیاب نہیں؛ اطلاع دیں"
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 15.sp,
                                            lineHeight = 24.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (onReportMissingWord != null) {
                                        Button(
                                            onClick = { onReportMissingWord(entry.word) },
                                            modifier = Modifier.testTag("lughat_report_missing_btn")
                                        ) {
                                            Text(
                                                text = if (isEnglish) {
                                                    "Suggest Word / Report"
                                                } else {
                                                    "غلطی کی نشاندہی / لفظ تجویز کریں"
                                                },
                                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            if (records.size > 1) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    records.forEachIndexed { idx, rec ->
                                        FilterChip(
                                            selected = idx == selectedRecordIndex,
                                            onClick = { selectedRecordIndex = idx },
                                            label = {
                                                Text(
                                                    text = translateDictLabel(rec.dictLabel, isEnglish),
                                                    style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            val activeRecord = records.getOrElse(selectedRecordIndex) { records.first() }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isEnglish) "Meanings" else "معانی",
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 13.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                        LughatBadge(text = translateDictLabel(activeRecord.dictLabel, isEnglish))
                                    }

                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            activeRecord.meaningsUrdu.forEachIndexed { idx, meaning ->
                                                UrduText(
                                                    text = "${idx + 1}. $meaning",
                                                    baseFontSize = 16.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }

                                    if (activeRecord.exampleUsage.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (isEnglish) {
                                                "Usage: ${activeRecord.exampleUsage}"
                                            } else {
                                                "مثالِ استعمال: ${activeRecord.exampleUsage}"
                                            },
                                            style = TextStyle(
                                                fontFamily = urduFont,
                                                fontSize = 13.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                            }

                            val nuanceText = activeRecord.nuanceNote.ifBlank { entry.nuanceNote }
                            if (nuanceText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (isEnglish) "Poetic Nuance" else "شعری و فکری لطافت",
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 13.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            UrduText(
                                                text = nuanceText,
                                                baseFontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (entry.relatedWordsInVerse.isNotEmpty()) {
                            Text(
                                text = if (isEnglish) "Other words in this couplet:" else "اس شعر کے دیگر الفاظ:",
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 12.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    entry.relatedWordsInVerse.forEach { related ->
                                        Surface3D(
                                            onClick = { onSelectRelatedWord(related) },
                                            shape = RoundedCornerShape(12.dp),
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                                            elevation = 1.dp
                                        ) {
                                            Text(
                                                text = related,
                                                style = TextStyle(
                                                    fontFamily = urduFont,
                                                    fontSize = 14.sp,
                                                    lineHeight = 24.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onSaveWordCard != null && entry.isFound) {
                                TextButton(
                                    onClick = { onSaveWordCard(entry) },
                                    modifier = Modifier.testTag("lughat_save_card_btn")
                                ) {
                                    Text(
                                        text = if (isEnglish) "Save Card" else "کارڈ محفوظ کریں",
                                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                    )
                                }
                            }
                            if (onReportMissingWord != null && entry.isFound) {
                                TextButton(
                                    onClick = { onReportMissingWord(entry.word) },
                                    modifier = Modifier.testTag("lughat_report_correction_btn")
                                ) {
                                    Text(
                                        text = if (isEnglish) "Report" else "نشاندہی",
                                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                    )
                                }
                            }
                        }
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = if (isEnglish) "Close" else "بند کریں",
                                style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun translateWordOrigin(origin: String, isEnglish: Boolean): String {
    if (!isEnglish) return origin
    return when (origin) {
        "فارسی / عربی" -> "Persian / Arabic"
        "فارسی" -> "Persian"
        "عربی" -> "Arabic"
        "اردو" -> "Urdu"
        "ترکی" -> "Turkish"
        else -> origin
    }
}

private fun translateDictLabel(label: String, isEnglish: Boolean): String {
    if (!isEnglish) return label
    return when (label) {
        "بنیادی فرہنگ" -> "Core Lexicon"
        "فرہنگِ اقبال" -> "Farhang-e-Iqbal"
        "فیروزاللغات (پبلک ڈومین)" -> "Feroz-ul-Lughat"
        "اسٹین گاس فارسی۔انگریزی لغت" -> "Steingass Persian-English"
        else -> label
    }
}

@Composable
fun ReportCorrectionDialog(
    bookUrdu: String,
    poemId: String,
    poemTitleUrdu: String,
    coupletIndex: Int,
    targetType: CorrectionTargetType,
    excerpt: String,
    onSaveCorrectionDraft: (CorrectionPayload) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activeFont = com.example.ui.theme.uiFontFamily()
    val layoutDir = com.example.ui.theme.uiLayoutDirection()
    val isEnglish = com.example.ui.theme.LocalAppLanguage.current == com.example.model.AppLanguage.ENGLISH
    var noteDraft by remember(poemId, coupletIndex, excerpt) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Text(
                    text = if (isEnglish) "Report Correction" else "غلطی کی نشاندہی",
                    style = TextStyle(fontFamily = activeFont, fontSize = 19.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = if (isEnglish) {
                                    "${targetType.labelEnglish} • ${com.example.model.bookTitleEnglishFor(bookUrdu)} • $poemTitleUrdu"
                                } else {
                                    "${targetType.labelUrdu} • $bookUrdu • $poemTitleUrdu"
                                },
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 12.5.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            if (excerpt.isNotBlank()) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    UrduText(
                                        text = excerpt,
                                        baseFontSize = 14.5.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = {
                            Text(
                                text = if (isEnglish) {
                                    "Describe text, diacritics, or reference fix"
                                } else {
                                    "متن، تلفظ، معنی یا حوالے کی تصحیح تحریر کریں"
                                },
                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("correction_note_input")
                    )
                    Text(
                        text = if (isEnglish) {
                            "This opens directly in your WhatsApp or Email/Share app; nothing is uploaded automatically."
                        } else {
                            "یہ اطلاع براہِ راست مرتب کے واٹس ایپ یا ای میل/شیئر ایپ کے ذریعے کھلے گی؛ کوئی خودکار سرور ارسال نہیں ہے۔"
                        },
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 11.5.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        val payload = CorrectionPayload(
                            bookUrdu = bookUrdu,
                            poemId = poemId,
                            poemTitleUrdu = poemTitleUrdu,
                            coupletIndex = coupletIndex,
                            targetType = targetType,
                            excerpt = excerpt,
                            userNote = noteDraft.ifBlank {
                                if (isEnglish) "Please review this entry." else "براہِ کرم اس اندراج کا جائزہ لیں۔"
                            }
                        )
                        onSaveCorrectionDraft(payload)
                        CorrectionReportHelper.openShareChooser(context, payload, isEnglish)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("correction_share_btn")
                ) {
                    Text(
                        text = if (isEnglish) "Share / Email" else "شیئر / ای میل",
                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                    )
                }
                Button(
                    onClick = {
                        val payload = CorrectionPayload(
                            bookUrdu = bookUrdu,
                            poemId = poemId,
                            poemTitleUrdu = poemTitleUrdu,
                            coupletIndex = coupletIndex,
                            targetType = targetType,
                            excerpt = excerpt,
                            userNote = noteDraft.ifBlank {
                                if (isEnglish) "Please review this entry." else "براہِ کرم اس اندراج کا جائزہ لیں۔"
                            }
                        )
                        onSaveCorrectionDraft(payload)
                        CorrectionReportHelper.openWhatsAppReport(context, payload, isEnglish)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("correction_whatsapp_btn")
                ) {
                    Text(
                        text = if (isEnglish) "WhatsApp" else "واٹس ایپ",
                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isEnglish) "Close" else "بند کریں",
                    style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                )
            }
        }
    )
}

@Composable
private fun LughatBadge(text: String) {
    val activeFont = com.example.ui.theme.uiFontFamily()
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = activeFont,
                fontSize = 11.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ByaazPickerDialog(
    verse: Verse,
    collections: List<ByaazCollectionEntity>,
    assignedCollectionIds: Set<Long>,
    onToggleCollection: (Long, Boolean) -> Unit,
    onCreateCollection: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val activeFont = com.example.ui.theme.uiFontFamily()
    val layoutDir = com.example.ui.theme.uiLayoutDirection()
    val isEnglish = com.example.ui.theme.LocalAppLanguage.current == com.example.model.AppLanguage.ENGLISH
    var newFolderName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Text(
                    text = if (isEnglish) "Add to Personal Notebook" else "ذاتی بیاض میں شامل کریں",
                    style = TextStyle(fontFamily = activeFont, fontSize = 19.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            UrduText(
                                text = verse.originalLines.joinToString("\n"),
                                baseFontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            placeholder = {
                                Text(
                                    text = if (isEnglish) {
                                        "New notebook (e.g., Pearls of Khudi)"
                                    } else {
                                        "نیا بیاض بنائیں (مثلاً: خودی کے موتی)"
                                    },
                                    style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("byaaz_new_folder_input")
                        )
                        Button(
                            onClick = {
                                if (newFolderName.isNotBlank()) {
                                    onCreateCollection(newFolderName.trim())
                                    newFolderName = ""
                                }
                            },
                            modifier = Modifier.testTag("byaaz_create_folder_btn")
                        ) {
                            Text(
                                text = if (isEnglish) "Create" else "بنائیں",
                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                            )
                        }
                    }

                    if (collections.isEmpty()) {
                        Text(
                            text = if (isEnglish) {
                                "No notebooks created yet. Enter a title above to create one."
                            } else {
                                "ابھی کوئی ذاتی بیاض موجود نہیں۔ اوپر عنوان لکھ کر نیا بیاض بنائیں۔"
                            },
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    } else {
                        collections.forEach { collection ->
                            val isIn = collection.id in assignedCollectionIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .pressScale3D(onClick = { onToggleCollection(collection.id, isIn) })
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = isIn,
                                    onCheckedChange = { onToggleCollection(collection.id, isIn) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = collection.nameUrdu,
                                    style = TextStyle(
                                        fontFamily = LocalUrduFontSettings.current.fontFamily,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isEnglish) "Done" else "مکمل",
                    style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                )
            }
        }
    )
}

@Composable
fun PersonalNoteDialog(
    verse: Verse,
    initialNote: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val activeFont = com.example.ui.theme.uiFontFamily()
    val layoutDir = com.example.ui.theme.uiLayoutDirection()
    val isEnglish = com.example.ui.theme.LocalAppLanguage.current == com.example.model.AppLanguage.ENGLISH
    var noteDraft by remember(verse.id, initialNote) { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Text(
                    text = if (isEnglish) "Personal Reflection" else "ذاتی تاثر",
                    style = TextStyle(fontFamily = activeFont, fontSize = 19.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            UrduText(
                                text = verse.originalLines.joinToString("\n"),
                                baseFontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = {
                            Text(
                                text = if (isEnglish) {
                                    "Write your reflection or study note"
                                } else {
                                    "اپنا تاثر یا فکری یادداشت تحریر کریں"
                                },
                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("personal_note_input")
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(noteDraft.trim())
                    onDismiss()
                },
                modifier = Modifier.testTag("personal_note_save_btn")
            ) {
                Text(
                    text = if (isEnglish) "Save" else "محفوظ کریں",
                    style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isEnglish) "Cancel" else "منسوخ",
                    style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                )
            }
        }
    )
}
