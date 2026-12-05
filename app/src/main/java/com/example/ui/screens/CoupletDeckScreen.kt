package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.model.AppLanguage
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.MoodCuration
import com.example.model.Poem
import com.example.model.ReadingSurfaceMode
import com.example.model.Verse
import com.example.model.formatFormalCoupletReference
import com.example.ui.components.Icon3D
import com.example.ui.components.Kalam3DBookSpineBadge
import com.example.ui.components.KalamIcons
import com.example.ui.components.LughatPopupDialog
import com.example.ui.components.PersonalNoteDialog
import com.example.ui.components.SherPosterPreviewDialog
import com.example.ui.components.Surface3D
import com.example.ui.components.TappableUrduCoupletLine
import com.example.ui.components.UrduText
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun CoupletDeckScreen(
    deck: List<Pair<Verse, Poem>>,
    selectedMood: MoodCuration,
    selectedLanguage: KalamLanguage?,
    favoriteVerseIds: Set<String>,
    verseNotesById: Map<String, String>,
    surfaceMode: ReadingSurfaceMode,
    effectiveDark: Boolean,
    onSelectMood: (MoodCuration) -> Unit,
    onSelectLanguage: (KalamLanguage?) -> Unit,
    onReshuffle: () -> Unit,
    onToggleFavoriteVerse: (Verse) -> Unit,
    onSaveNote: (Verse, String) -> Unit,
    onLookupWord: (String, Verse, KalamLanguage) -> LughatEntry,
    onOpenPoem: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var lughatEntry by remember { mutableStateOf<LughatEntry?>(null) }
    var lughatVerse by remember { mutableStateOf<Verse?>(null) }
    var lughatLanguage by remember { mutableStateOf(KalamLanguage.URDU) }
    var noteTargetVerse by remember { mutableStateOf<Verse?>(null) }
    var posterTarget by remember { mutableStateOf<Pair<Verse, Poem>?>(null) }
    var showTranslations by remember { mutableStateOf(true) }
    var deckChromeVisible by remember { mutableStateOf(true) }

    val pagerState = rememberPagerState(pageCount = { deck.size.coerceAtLeast(1) })
    val savedToast = uiText("شعر پسندیدہ میں محفوظ ہو گیا", "Couplet saved to favorites")
    val copiedToast = uiText("شعر مع حوالۂ اقبال کاپی ہو گیا", "Couplet with reference copied")
    val noteSavedToast = uiText("ذاتی تاثر محفوظ ہو گیا", "Personal reflection saved")
    val posterReadyToast = uiText("شعری پوسٹر تیار ہے", "Poetry poster is ready")

    LaunchedEffect(selectedMood, selectedLanguage, deck.firstOrNull()?.first?.id) {
        if (pagerState.currentPage != 0) {
            pagerState.scrollToPage(0)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("couplet_deck_screen")
        ) {
            // Header row + Reshuffle & Translation Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon3D(
                            imageVector = KalamIcons.MoodSpark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 20.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = uiText("محفلِ اشعار", "Couplet Deck"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = if (isEnglish) 20.sp else 20.sp,
                                fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    Text(
                        text = if (isEnglish) selectedMood.subtitleEnglish.ifBlank { selectedMood.subtitleUrdu } else selectedMood.subtitleUrdu,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface3D(
                        onClick = { deckChromeVisible = !deckChromeVisible },
                        shape = RoundedCornerShape(12.dp),
                        containerColor = if (deckChromeVisible) {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        elevation = 2.dp,
                        modifier = Modifier.testTag("deck_toggle_chrome_btn")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (deckChromeVisible) uiText("خاموش", "Focus") else uiText("کیفیت", "Moods"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 12.sp,
                                    color = if (deckChromeVisible) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                )
                            )
                        }
                    }

                    Surface3D(
                        onClick = { showTranslations = !showTranslations },
                        shape = RoundedCornerShape(12.dp),
                        containerColor = if (showTranslations) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        elevation = 2.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = uiText("مفہوم", "Meaning"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 12.sp,
                                    color = if (showTranslations) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            )
                        }
                    }

                    Surface3D(
                        onClick = {
                            onReshuffle()
                            scope.launch { pagerState.animateScrollToPage(0) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                        elevation = 2.dp,
                        modifier = Modifier.testTag("deck_reshuffle_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon3D(
                                imageVector = KalamIcons.RefreshCycle,
                                contentDescription = uiText("نیا انتخاب", "Shuffle"),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                size = 15.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = uiText("تازہ کریں", "Shuffle"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = deckChromeVisible,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Mood Selector Pills (کیفیتِ دل)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                items(MoodCuration.entries) { mood ->
                    val selected = mood == selectedMood
                    Surface3D(
                        onClick = { onSelectMood(mood) },
                        shape = RoundedCornerShape(50),
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        borderColor = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        elevation = if (selected) 4.dp else 1.dp,
                        modifier = Modifier.testTag("deck_mood_${mood.id}")
                    ) {
                        Text(
                            text = if (isEnglish) mood.titleEnglish.ifBlank { mood.titleUrdu } else mood.titleUrdu,
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Compact Language Pill Switcher
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val langOptions = listOf<Pair<KalamLanguage?, String>>(
                    null to uiText("اردو و فارسی", "Urdu & Persian"),
                    KalamLanguage.URDU to uiText("صرف اردو", "Urdu Only"),
                    KalamLanguage.PERSIAN to uiText("صرف فارسی", "Persian Only")
                )
                langOptions.forEach { (lang, label) ->
                    val selected = selectedLanguage == lang
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            0.8.dp,
                            if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 11.5.sp,
                                lineHeight = 20.sp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (deck.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = uiText("اس انتخاب میں کوئی شعر دستیاب نہیں۔", "No couplets available in this selection."),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("couplet_deck_pager")
                ) { page ->
                    val (verse, poem) = deck[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    val scale = lerp(0.93f, 1.0f, 1f - pageOffset.coerceIn(0f, 1f))
                    val alpha = lerp(0.65f, 1.0f, 1f - pageOffset.coerceIn(0f, 1f))
                    val isFav = verse.id in favoriteVerseIds
                    val note = verseNotesById[verse.id].orEmpty()
                    var showHeartBurst by remember(verse.id) { mutableStateOf(false) }

                    LaunchedEffect(showHeartBurst) {
                        if (showHeartBurst) {
                            delay(650L)
                            showHeartBurst = false
                        }
                    }

                    val heartScale by animateFloatAsState(
                        targetValue = if (showHeartBurst) 1.15f else 0.75f,
                        animationSpec = spring(
                            dampingRatio = 0.86f,
                            stiffness = 380f
                        ),
                        label = "deck_heart_burst"
                    )

                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (effectiveDark) 0.78f else 0.90f),
                        border = BorderStroke(
                            1.0.dp,
                            if (isFav) MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        ),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 580.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                            .clip(RoundedCornerShape(30.dp))
                            .pointerInput(verse.id, isFav) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (!isFav) {
                                            onToggleFavoriteVerse(verse)
                                        }
                                        showHeartBurst = true
                                        onShowMessage(savedToast)
                                    }
                                )
                            }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                // Top bar inside deck card
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Kalam3DBookSpineBadge(
                                        bookTitleUrdu = if (isEnglish && poem.bookEnglish.isNotBlank()) poem.bookEnglish else poem.bookUrdu
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    ) {
                                        Text(
                                            text = if (isEnglish) poem.category.titleEnglish else poem.category.titleUrdu,
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 11.5.sp,
                                                lineHeight = 20.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                // Center calligraphic couplet stage
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(vertical = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = if (effectiveDark) {
                                                        listOf(PineForestDeep.copy(alpha = 0.75f), CarbonSlate.copy(alpha = 0.75f))
                                                    } else {
                                                        listOf(
                                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                                                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.68f)
                                                        )
                                                    }
                                                )
                                            )
                                            .padding(horizontal = 16.dp, vertical = 20.dp)
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                verse.originalLines.forEach { line ->
                                                    TappableUrduCoupletLine(
                                                        text = line,
                                                        baseFontSize = 21.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        onWordTap = { word ->
                                                            lughatVerse = verse
                                                            lughatLanguage = poem.language
                                                            lughatEntry = onLookupWord(word, verse, poem.language)
                                                        },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = if (isEnglish && poem.titleEnglish.isNotBlank()) poem.titleEnglish else poem.titleUrdu,
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 13.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        textAlign = TextAlign.Center
                                    )

                                    AnimatedVisibility(visible = showTranslations) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 10.dp)
                                        ) {
                                            if (poem.language == KalamLanguage.PERSIAN && !verse.urduTranslation.isNullOrEmpty()) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                        UrduText(
                                                            text = verse.urduTranslation.joinToString("\n"),
                                                            baseFontSize = 15.sp,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                            }
                                            if (verse.englishTranslation.isNotEmpty()) {
                                                Text(
                                                    text = verse.englishTranslation.joinToString("\n"),
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }

                                    if (note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = uiText("ذاتی تاثر: $note", "Personal note: $note"),
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 13.sp,
                                                    lineHeight = 22.sp,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                ),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                // Action Dock inside Deck Card
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        DeckActionChip(
                                            icon = if (isFav) KalamIcons.ShamsaBookmarkFilled else KalamIcons.ShamsaBookmark,
                                            label = if (isFav) uiText("محفوظ", "Saved") else uiText("پسندیدہ", "Favorite"),
                                            highlighted = isFav,
                                            onClick = { onToggleFavoriteVerse(verse) }
                                        )
                                        DeckActionChip(
                                            icon = KalamIcons.ParchmentCopy,
                                            label = uiText("نقل", "Copy"),
                                            highlighted = false,
                                            onClick = {
                                                clipboard.setText(
                                                    AnnotatedString(formatFormalCoupletReference(verse, poem))
                                                )
                                                onShowMessage(copiedToast)
                                            }
                                        )
                                        DeckActionChip(
                                            icon = KalamIcons.PosterCard,
                                            label = uiText("پوسٹر", "Poster"),
                                            highlighted = false,
                                            onClick = { posterTarget = verse to poem }
                                        )
                                        DeckActionChip(
                                            icon = KalamIcons.QalamNote,
                                            label = uiText("تاثر", "Note"),
                                            highlighted = note.isNotBlank(),
                                            onClick = { noteTargetVerse = verse }
                                        )
                                    }

                                    Button(
                                        onClick = { onOpenPoem(poem.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("deck_open_poem_btn")
                                    ) {
                                        val pTitle = if (isEnglish && poem.titleEnglish.isNotBlank()) poem.titleEnglish else poem.titleUrdu
                                        Text(
                                            text = uiText("مکمل کلام: $pTitle", "Read Full Poem: $pTitle"),
                                            style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                                        )
                                    }
                                }
                            }

                            // Double-tap burst heart feedback
                            androidx.compose.animation.AnimatedVisibility(
                                visible = showHeartBurst,
                                enter = fadeIn() + scaleIn(),
                                exit = fadeOut() + scaleOut(),
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = DeepCarbonNight.copy(alpha = 0.80f),
                                    modifier = Modifier
                                        .size(76.dp)
                                        .graphicsLayer {
                                            scaleX = heartScale
                                            scaleY = heartScale
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon3D(
                                            imageVector = KalamIcons.ShamsaBookmarkFilled,
                                            contentDescription = null,
                                            tint = EmeraldMist,
                                            size = 38.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Deck Progress Strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${deck.size}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    LinearProgressIndicator(
                        progress = { ((pagerState.currentPage + 1).toFloat() / deck.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TextButton(
                        onClick = {
                            val next = (pagerState.currentPage + 1) % deck.size
                            scope.launch { pagerState.animateScrollToPage(next) }
                        }
                    ) {
                        Text(
                            text = uiText("اگلا شعر", "Next"),
                            style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                        )
                    }
                }
            }
        }
    }

    lughatEntry?.let { entry ->
        LughatPopupDialog(
            entry = entry,
            onSelectRelatedWord = { related ->
                lughatVerse?.let { v ->
                    lughatEntry = onLookupWord(related, v, lughatLanguage)
                }
            },
            onDismiss = { lughatEntry = null }
        )
    }

    noteTargetVerse?.let { target ->
        PersonalNoteDialog(
            verse = target,
            initialNote = verseNotesById[target.id].orEmpty(),
            onSave = { newNote ->
                onSaveNote(target, newNote)
                onShowMessage(noteSavedToast)
            },
            onDismiss = { noteTargetVerse = null }
        )
    }

    posterTarget?.let { (v, p) ->
        SherPosterPreviewDialog(
            verse = v,
            poem = p,
            surfaceMode = surfaceMode,
            effectiveDark = effectiveDark,
            onDismiss = { posterTarget = null },
            onShared = { onShowMessage(posterReadyToast) }
        )
    }
}

@Composable
private fun DeckActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val activeFont = uiFontFamily()
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        containerColor = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        borderColor = if (highlighted) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        },
        elevation = 1.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon3D(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                metallicGold = highlighted,
                size = 15.dp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = activeFont,
                    fontSize = 11.5.sp,
                    lineHeight = 20.sp,
                    color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}
