package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MemoryProgressEntity
import com.example.model.AppLanguage
import com.example.model.Poem
import com.example.model.Verse
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.UrduText
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.Sm2Quality
import com.example.util.Sm2Scheduler

enum class HifzStage(
    val level: Int,
    val titleUrdu: String,
    val titleEnglish: String
) {
    FULL_VERSE(1, "۱۔ مکمل شعر", "1. Full Couplet"),
    HIDE_LAST_WORD(2, "۲۔ آخری لفظ غائب", "2. Hide Last Word"),
    HIDE_SECOND_HEMISTICH(3, "۳۔ دوسرا مصرع غائب", "3. Hide 2nd Line"),
    FIRST_THREE_WORDS_ONLY(4, "۴۔ صرف اشارہ", "4. Opening Clue"),
    FULL_RECALL(5, "۵۔ مکمل زبانی آزمائش", "5. Full Recall")
}

internal fun maskCoupletForHifzStage(lines: List<String>, stage: HifzStage): List<String> {
    if (lines.isEmpty() || stage == HifzStage.FULL_VERSE) return lines
    return when (stage) {
        HifzStage.FULL_VERSE -> lines
        HifzStage.HIDE_LAST_WORD -> lines.map { line ->
            val words = line.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size <= 1) "_____" else words.dropLast(1).joinToString(" ") + " _____"
        }
        HifzStage.HIDE_SECOND_HEMISTICH -> lines.mapIndexed { idx, line ->
            if (idx == 0) line else "____________________"
        }
        HifzStage.FIRST_THREE_WORDS_ONLY -> lines.mapIndexed { idx, line ->
            if (idx == 0) {
                val words = line.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                if (words.size <= 2) line else words.take(2).joinToString(" ") + " ..."
            } else {
                "____________________"
            }
        }
        HifzStage.FULL_RECALL -> lines.map { "____________________" }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MemorizationScreen(
    memoryProgressList: List<MemoryProgressEntity>,
    lookupVerseWithPoem: (String) -> Pair<Verse, Poem>?,
    starterCouplets: List<Pair<Verse, Poem>>,
    onRateCouplet: (Verse, Poem, Int, Sm2Quality) -> Unit,
    onAddVerseToMemory: (Verse, Poem) -> Unit,
    onRemoveVerseFromMemory: (String) -> Unit,
    onOpenPoem: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val todayDay = remember { Sm2Scheduler.currentEpochDay() }
    val dueItems = remember(memoryProgressList, todayDay) {
        memoryProgressList.filter { it.dueEpochDay <= todayDay }
    }

    var activeVerseId by remember(dueItems, memoryProgressList) {
        mutableStateOf((dueItems.firstOrNull() ?: memoryProgressList.firstOrNull())?.verseId)
    }
    val activeEntry = remember(activeVerseId, memoryProgressList) {
        memoryProgressList.firstOrNull { it.verseId == activeVerseId }
    }
    val activePair = remember(activeEntry) {
        activeEntry?.let { lookupVerseWithPoem(it.verseId) }
    }
    var stageLevel by remember(activeEntry?.verseId) {
        mutableIntStateOf((activeEntry?.lastStage ?: 1).coerceIn(1, 5))
    }
    var revealedFull by remember(activeEntry?.verseId, stageLevel) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Text(
                            text = uiText("حفظِ شعر (مسلسل اعادہ)", "Couplet Memorization (SM-2)"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("hifz_back_button")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 22.dp
                        )
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxSize()
                    .testTag("hifz_list")
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEnglish) {
                                            "Couplets Due Today: ${dueItems.size}"
                                        } else {
                                            "آج کے واجب الاعادہ اشعار: ${dueItems.size}"
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                    Text(
                                        text = if (isEnglish) {
                                            "In queue: ${memoryProgressList.size} • SM-2 Spaced Repetition"
                                        } else {
                                            "کل زیرِ حفظ اشعار: ${memoryProgressList.size} • SM-2 سائنسی وقفہ"
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                if (memoryProgressList.isEmpty() && starterCouplets.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            starterCouplets.take(3).forEach { (v, p) ->
                                                onAddVerseToMemory(v, p)
                                            }
                                        },
                                        modifier = Modifier.testTag("hifz_add_starters")
                                    ) {
                                        Text(
                                            text = uiText("۳ منتخب اشعار شامل کریں", "Add 3 Starter Couplets"),
                                            style = TextStyle(fontFamily = activeFont, fontSize = 12.5.sp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeEntry != null && activePair != null) {
                    val (verse, poem) = activePair
                    val currentStage = HifzStage.entries.firstOrNull { it.level == stageLevel } ?: HifzStage.FULL_VERSE

                    item {
                        val displayLines = remember(verse.originalLines, currentStage, revealedFull) {
                            if (revealedFull) verse.originalLines else maskCoupletForHifzStage(verse.originalLines, currentStage)
                        }
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hifz_active_card")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isEnglish) {
                                                "${poem.titleEnglish} • ${poem.bookEnglish}"
                                            } else {
                                                "${poem.titleUrdu} • ${poem.bookUrdu}"
                                            },
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = if (isEnglish) {
                                                "Interval: ${activeEntry.intervalDays}d"
                                            } else {
                                                "وقفہ: ${activeEntry.intervalDays} دن"
                                            },
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HifzStage.entries.forEach { st ->
                                            FilterChip(
                                                selected = stageLevel == st.level,
                                                onClick = {
                                                    stageLevel = st.level
                                                    revealedFull = false
                                                },
                                                label = {
                                                    Text(
                                                        text = if (isEnglish) st.titleEnglish else st.titleUrdu,
                                                        style = TextStyle(fontFamily = activeFont, fontSize = 11.5.sp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("hifz_stage_${st.level}")
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp)
                                            ) {
                                                displayLines.forEach { line ->
                                                    UrduText(
                                                        text = line,
                                                        baseFontSize = 21.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = { revealedFull = !revealedFull },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("hifz_toggle_reveal")
                                        ) {
                                            Text(
                                                text = if (revealedFull) {
                                                    uiText("دوبارہ چھپائیں", "Hide Again")
                                                } else {
                                                    uiText("پورا شعر دیکھیں", "Reveal Full Couplet")
                                                },
                                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenPoem(poem.id) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = uiText("مکمل نظم پڑھیں", "Open Full Poem"),
                                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = uiText("یادداشت کی درجہ بندی کریں:", "Rate Your Recall:"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Sm2Quality.entries.forEach { q ->
                                            val btnColor = when (q) {
                                                Sm2Quality.AGAIN -> MaterialTheme.colorScheme.error
                                                Sm2Quality.HARD -> MaterialTheme.colorScheme.tertiary
                                                Sm2Quality.GOOD -> MaterialTheme.colorScheme.primary
                                                Sm2Quality.EASY -> MaterialTheme.colorScheme.secondary
                                            }
                                            Button(
                                                onClick = {
                                                    onRateCouplet(verse, poem, stageLevel, q)
                                                    revealedFull = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("hifz_rate_${q.name.lowercase()}")
                                            ) {
                                                Text(
                                                    text = if (isEnglish) q.labelEnglish else q.labelUrdu,
                                                    style = TextStyle(fontFamily = activeFont, fontSize = 12.sp),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (memoryProgressList.isNotEmpty()) {
                    item {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Text(
                                text = uiText("زیرِ حفظ اشعار کی فہرست", "Couplets in Memorization Queue"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                    items(memoryProgressList, key = { it.verseId }) { item ->
                        val pair = remember(item.verseId) { lookupVerseWithPoem(item.verseId) }
                        if (pair != null) {
                            val (v, p) = pair
                            Surface(
                                onClick = { activeVerseId = item.verseId },
                                shape = RoundedCornerShape(16.dp),
                                color = if (activeVerseId == item.verseId) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                UrduText(
                                                    text = v.originalLines.firstOrNull().orEmpty(),
                                                    baseFontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = if (isEnglish) {
                                                    "${p.titleEnglish} • Reviews: ${item.totalReviews}"
                                                } else {
                                                    "${p.titleUrdu} • اعادہ: ${item.totalReviews}"
                                                },
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = { onRemoveVerseFromMemory(item.verseId) }
                                        ) {
                                            Text(
                                                text = uiText("حذف", "Remove"),
                                                style = TextStyle(fontFamily = activeFont, fontSize = 11.5.sp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
