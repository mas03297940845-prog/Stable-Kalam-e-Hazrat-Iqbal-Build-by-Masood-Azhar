package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ByaazCollectionEntity
import com.example.data.local.ByaazItemEntity
import com.example.model.AppLanguage
import com.example.model.HistoricalPoemStory
import com.example.model.IqbalConceptEntry
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.Poem
import com.example.model.QuranRef
import com.example.model.ReadingSurfaceMode
import com.example.model.SharhEntry
import com.example.model.SourcesManifest
import com.example.model.VerifiedYoutubeLink
import com.example.model.Verse
import com.example.model.bookTitleEnglishFor
import com.example.model.formatFormalCoupletReference
import com.example.ui.components.ByaazPickerDialog
import com.example.ui.components.CoupletComparePanel
import com.example.ui.components.CoupletSharhCollapsiblePanel
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.LughatPopupDialog
import com.example.ui.components.PersonalNoteDialog
import com.example.ui.components.PoemOverviewCard
import com.example.ui.components.QuranReferenceBottomSheet
import com.example.ui.components.ReportCorrectionDialog
import com.example.ui.components.SherPosterPreviewDialog
import com.example.ui.components.Surface3D
import com.example.ui.components.TappableUrduCoupletLine
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.CorrectionPayload
import com.example.util.CorrectionTargetType
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun PoemDetailScreen(
    poem: Poem,
    bookPoems: List<Poem>,
    historicalStory: HistoricalPoemStory?,
    verifiedYoutubeLink: VerifiedYoutubeLink? = null,
    closingReflectionQuestion: String,
    isPoemBookmarked: Boolean,
    favoriteVerseIds: Set<String>,
    verseNotesById: Map<String, String>,
    byaazCollections: List<ByaazCollectionEntity>,
    byaazItems: List<ByaazItemEntity>,
    surfaceMode: ReadingSurfaceMode,
    effectiveDark: Boolean,
    showUrduForPersian: Boolean,
    showEnglishTranslation: Boolean,
    onMarkPoemAsRead: (String) -> Unit,
    onToggleShowUrduForPersian: (Boolean) -> Unit,
    onToggleShowEnglish: (Boolean) -> Unit,
    onTogglePoemBookmark: () -> Unit,
    onToggleVerseBookmark: (Verse) -> Unit,
    onSavePersonalNote: (Verse, String) -> Unit,
    onCreateByaazCollection: (String) -> Unit,
    onAddVerseToByaaz: (Long, Verse) -> Unit,
    onRemoveVerseFromByaaz: (Long, Verse) -> Unit,
    onLookupWord: (String, Verse) -> LughatEntry,
    onNavigateToPoem: (String) -> Unit,
    onBack: () -> Unit,
    sharhEntries: List<SharhEntry> = emptyList(),
    conceptsLexicon: List<IqbalConceptEntry> = emptyList(),
    sourcesManifest: SourcesManifest? = null,
    useUrduNumerals: Boolean = false,
    onSaveCorrectionDraft: (CorrectionPayload) -> Unit = {},
    onOpenConcept: (String) -> Unit = {},
    onOpenBiographySection: (String) -> Unit = {},
    onOpenSourcesCredits: () -> Unit = {},
    onAddVerseToMemory: (Verse) -> Unit = {},
    onSaveWordCard: (LughatEntry) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val labelFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH

    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    var chromeVisible by remember(poem.id) { mutableStateOf(true) }
    val readerListState = rememberLazyListState()
    var spotlightMode by rememberSaveable(poem.id) { mutableStateOf(false) }
    var sharhStepThroughMode by rememberSaveable(poem.id) { mutableStateOf(false) }
    var compareMode by rememberSaveable(poem.id) { mutableStateOf(false) }
    var focusedIndex by remember(poem.id) { mutableIntStateOf(0) }
    var expandedSharhVerseIds by remember(poem.id) { mutableStateOf(emptySet<String>()) }
    var storyExpanded by remember(poem.id) { mutableStateOf(true) }

    // Single-couplet quick action pill bar vs long-press multi-couplet selection
    var activeActionVerseId by remember(poem.id) { mutableStateOf<String?>(null) }
    var selectedVerseIds by remember(poem.id) { mutableStateOf(emptySet<String>()) }

    var activeLughat by remember { mutableStateOf<Pair<Verse, LughatEntry>?>(null) }
    var activeQuranRef by remember { mutableStateOf<QuranRef?>(null) }
    var correctionDialogState by remember { mutableStateOf<CorrectionDialogTarget?>(null) }
    var noteDialogVerse by remember { mutableStateOf<Verse?>(null) }
    var byaazDialogVerse by remember { mutableStateOf<Verse?>(null) }
    var posterDialogVerses by remember { mutableStateOf<List<Verse>>(emptyList()) }

    val overviewSharh = remember(sharhEntries) {
        sharhEntries.firstOrNull { it.coupletIndex < 0 }
    }
    val sharhByCoupletIndex = remember(sharhEntries) {
        sharhEntries.filter { it.coupletIndex >= 0 }.associateBy { it.coupletIndex }
    }
    val verifiedMafhoomByVerseId = remember(poem.id, sharhByCoupletIndex, isEnglish) {
        poem.verses.mapNotNull { v ->
            val sharh = sharhByCoupletIndex[v.index]
            if (sharh != null && sharh.reviewStatus.isAuthoritative) {
                val m = if (isEnglish) sharh.mafhoomEnglish.ifBlank { sharh.mafhoom } else sharh.mafhoom
                if (m.isNotBlank()) v.id to m else null
            } else {
                null
            }
        }.toMap()
    }

    var reflectionAnswerDraft by remember(poem.id) {
        val existing = poem.verses.firstOrNull()?.let { verseNotesById[it.id] }.orEmpty()
        mutableStateOf(existing)
    }

    BackHandler(enabled = selectedVerseIds.isNotEmpty()) {
        selectedVerseIds = emptySet()
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    LaunchedEffect(poem.id) {
        onMarkPoemAsRead(poem.id)
    }

    LaunchedEffect(readerListState, poem.id) {
        var prevIndex = readerListState.firstVisibleItemIndex
        var prevOffset = readerListState.firstVisibleItemScrollOffset
        snapshotFlow {
            readerListState.firstVisibleItemIndex to readerListState.firstVisibleItemScrollOffset
        }.collect { (idx, off) ->
            if (idx == 0 && off < 40) {
                chromeVisible = true
            } else {
                val scrollingDown = idx > prevIndex || (idx == prevIndex && off - prevOffset > 18)
                val scrollingUp = idx < prevIndex || (idx == prevIndex && prevOffset - off > 18)
                if (scrollingDown && idx >= 1) {
                    chromeVisible = false
                } else if (scrollingUp) {
                    chromeVisible = true
                }
            }
            prevIndex = idx
            prevOffset = off
        }
    }

    val bookmarkPop by animateFloatAsState(
        targetValue = if (isPoemBookmarked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "poem_detail_bookmark_pop"
    )

    fun formatMultiVerseSelection(verses: List<Verse>): String {
        val body = verses.joinToString("\n\n") { it.originalLines.joinToString("\n") }
        val attribution = if (isEnglish) {
            "${poem.titleEnglish} — ${bookTitleEnglishFor(poem.bookUrdu)}\nAllama Muhammad Iqbal"
        } else {
            "${poem.titleUrdu} — ${poem.bookUrdu}\nعلامہ محمد اقبال"
        }
        return "$body\n\n$attribution"
    }

    if (isFullscreen) {
        val pagerPool = bookPoems.ifEmpty { listOf(poem) }
        val initialIdx = pagerPool.indexOfFirst { it.id == poem.id }.coerceAtLeast(0)
        val pagerState = rememberPagerState(initialPage = initialIdx, pageCount = { pagerPool.size })

        LaunchedEffect(pagerState.currentPage) {
            val currentPoem = pagerPool.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
            if (currentPoem.id != poem.id) {
                onNavigateToPoem(currentPoem.id)
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val pagePoem = pagerPool[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        UrduText(
                            text = pagePoem.titleUrdu,
                            baseFontSize = 23.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = if (isEnglish) bookTitleEnglishFor(pagePoem.bookUrdu) else pagePoem.bookUrdu,
                        style = TextStyle(
                            fontFamily = labelFont,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pagePoem.verses.forEach { verse ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    verse.originalLines.forEach { line ->
                                        TappableUrduCoupletLine(
                                            text = line,
                                            baseFontSize = 22.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            onWordTap = { word ->
                                                activeLughat = verse to onLookupWord(word, verse)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp)
                                        )
                                    }
                                    if (showUrduForPersian &&
                                        pagePoem.language == KalamLanguage.PERSIAN &&
                                        !verse.urduTranslation.isNullOrEmpty()
                                    ) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        verse.urduTranslation.forEach { trLine ->
                                            UrduText(
                                                text = trLine,
                                                baseFontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Surface3D(
                        onClick = { isFullscreen = false },
                        shape = RoundedCornerShape(50),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        elevation = 3.dp,
                        modifier = Modifier.testTag("exit_fullscreen_reader")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon3D(
                                imageVector = KalamIcons.ClearCross,
                                contentDescription = uiText("مکمل اسکرین بند کریں", "Exit fullscreen"),
                                tint = MaterialTheme.colorScheme.onSurface,
                                size = 14.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = uiText("عام مطالعہ", "Standard View"),
                                style = TextStyle(fontFamily = labelFont, fontSize = 12.sp)
                            )
                        }
                    }

                    if (pagerPool.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = uiText(
                                    "${pagerState.currentPage + 1} / ${pagerPool.size} • دائیں بائیں سوائپ کریں",
                                    "${pagerState.currentPage + 1} / ${pagerPool.size} • Swipe"
                                ),
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = 11.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    } else {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    AnimatedVisibility(
                        visible = chromeVisible,
                        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                    ) {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = if (isEnglish) poem.titleEnglish else poem.titleUrdu,
                                        style = TextStyle(
                                            fontFamily = if (isEnglish) labelFont else activeUrduFont,
                                            fontSize = 18.sp,
                                            lineHeight = 28.sp
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isEnglish) bookTitleEnglishFor(poem.bookUrdu) else poem.bookUrdu,
                                        style = TextStyle(
                                            fontFamily = if (isEnglish) labelFont else activeUrduFont,
                                            fontSize = 12.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        maxLines = 1
                                    )
                                }
                            },
                            navigationIcon = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .pressScale3D(onClick = onBack)
                                        .minimumInteractiveComponentSize()
                                        .testTag("poem_detail_back")
                                ) {
                                    Icon3D(
                                        imageVector = KalamIcons.BackArrowRtl,
                                        contentDescription = uiText("واپس", "Back"),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        size = 21.dp
                                    )
                                }
                            },
                            actions = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .pressScale3D(onClick = { isFullscreen = true })
                                        .minimumInteractiveComponentSize()
                                        .testTag("poem_detail_fullscreen_btn")
                                ) {
                                    Icon3D(
                                        imageVector = KalamIcons.FullscreenExpand,
                                        contentDescription = uiText("مکمل اسکرین مطالعہ", "Fullscreen Reader"),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        size = 19.dp
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .pressScale3D(onClick = onTogglePoemBookmark)
                                        .minimumInteractiveComponentSize()
                                        .graphicsLayer {
                                            scaleX = bookmarkPop
                                            scaleY = bookmarkPop
                                        }
                                        .testTag("poem_detail_bookmark")
                                ) {
                                    Icon3D(
                                        imageVector = if (isPoemBookmarked) KalamIcons.ShamsaBookmarkFilled else KalamIcons.ShamsaBookmark,
                                        contentDescription = if (isPoemBookmarked) {
                                            uiText("پسندیدہ سے ہٹائیں", "Remove bookmark")
                                        } else {
                                            uiText("پسندیدہ میں محفوظ کریں", "Bookmark poem")
                                        },
                                        tint = if (isPoemBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                        metallicGold = isPoemBookmarked,
                                        size = 20.dp
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                },
                modifier = modifier
            ) { innerPadding ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Contextual Multi-Couplet Selection Bar (shown when long-press selects 1+ couplets)
                    AnimatedVisibility(
                        visible = selectedVerseIds.isNotEmpty(),
                        enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
                    ) {
                        val selectedVersesOrdered = remember(poem.verses, selectedVerseIds) {
                            poem.verses.filter { it.id in selectedVerseIds }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("multi_select_action_bar")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = uiText("${selectedVerseIds.size} منتخب", "${selectedVerseIds.size} selected"),
                                        style = TextStyle(
                                            fontFamily = labelFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                CoupletActionPill(
                                    label = uiText("سب منتخب", "Select All"),
                                    icon = KalamIcons.VerifiedSeal,
                                    onClick = {
                                        selectedVerseIds = poem.verses.map { it.id }.toSet()
                                    },
                                    testTag = "multi_select_all_btn"
                                )
                                CoupletActionPill(
                                    label = uiText("نقل", "Copy"),
                                    icon = KalamIcons.ParchmentCopy,
                                    highlighted = true,
                                    onClick = {
                                        if (selectedVersesOrdered.isNotEmpty()) {
                                            clipboard.setText(AnnotatedString(formatMultiVerseSelection(selectedVersesOrdered)))
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (isEnglish) "Selected couplets copied" else "منتخب اشعار کاپی ہو گئے"
                                                )
                                            }
                                        }
                                    },
                                    testTag = "multi_select_copy_btn"
                                )
                                CoupletActionPill(
                                    label = uiText("شریک", "Share"),
                                    icon = KalamIcons.ParwazShare,
                                    onClick = {
                                        if (selectedVersesOrdered.isNotEmpty()) {
                                            val text = formatMultiVerseSelection(selectedVersesOrdered)
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, poem.titleUrdu)
                                                putExtra(Intent.EXTRA_TEXT, text)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, poem.titleUrdu).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        }
                                    },
                                    testTag = "multi_select_share_btn"
                                )
                                CoupletActionPill(
                                    label = uiText("پوسٹر اسٹوڈیو", "Poster Studio"),
                                    icon = KalamIcons.PosterCard,
                                    highlighted = true,
                                    onClick = {
                                        if (selectedVersesOrdered.isNotEmpty()) {
                                            posterDialogVerses = selectedVersesOrdered
                                        }
                                    },
                                    testTag = "multi_select_poster_btn"
                                )
                                CoupletActionPill(
                                    label = uiText("صاف", "Clear"),
                                    icon = KalamIcons.ClearCross,
                                    onClick = { selectedVerseIds = emptySet() },
                                    testTag = "multi_select_clear_btn"
                                )
                            }
                        }
                    }

                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        LazyColumn(
                            state = readerListState,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxSize()
                                .testTag("poem_reader_list")
                        ) {
                            // 1. Clean Poem Header + Reading Mode Chips
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            UrduText(
                                                text = poem.titleUrdu,
                                                baseFontSize = 23.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        Text(
                                            text = poem.titleEnglish,
                                            style = TextStyle(
                                                fontFamily = CormorantGaramondFontFamily,
                                                fontSize = 17.sp,
                                                lineHeight = 23.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (poem.language == KalamLanguage.PERSIAN) {
                                                FilterChip(
                                                    selected = showUrduForPersian,
                                                    onClick = { onToggleShowUrduForPersian(!showUrduForPersian) },
                                                    leadingIcon = {
                                                        Icon3D(
                                                            imageVector = KalamIcons.TarjumaScroll,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            size = 16.dp
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = uiText("اردو ترجمہ", "Urdu Translation"),
                                                            style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("toggle_urdu_translation")
                                                )
                                            }
                                            FilterChip(
                                                selected = spotlightMode && !sharhStepThroughMode,
                                                onClick = {
                                                    sharhStepThroughMode = false
                                                    spotlightMode = !spotlightMode
                                                    if (spotlightMode) {
                                                        val idx = poem.verses.indexOfFirst { it.id == activeActionVerseId }
                                                        focusedIndex = if (idx >= 0) idx else 0
                                                        activeActionVerseId = poem.verses.getOrNull(focusedIndex)?.id
                                                    }
                                                },
                                                leadingIcon = {
                                                    Icon3D(
                                                        imageVector = KalamIcons.SpotlightFocus,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        metallicGold = spotlightMode,
                                                        size = 16.dp
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = uiText("مرکوز مطالعہ", "Spotlight"),
                                                        style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("toggle_spotlight_mode")
                                            )
                                            FilterChip(
                                                selected = sharhStepThroughMode,
                                                onClick = {
                                                    sharhStepThroughMode = !sharhStepThroughMode
                                                    if (sharhStepThroughMode) {
                                                        spotlightMode = true
                                                        val idx = poem.verses.indexOfFirst { it.id == activeActionVerseId }
                                                        focusedIndex = if (idx >= 0) idx else 0
                                                        poem.verses.getOrNull(focusedIndex)?.id?.let { fid ->
                                                            activeActionVerseId = fid
                                                            expandedSharhVerseIds = expandedSharhVerseIds + fid
                                                        }
                                                    } else {
                                                        spotlightMode = false
                                                    }
                                                },
                                                leadingIcon = {
                                                    Icon3D(
                                                        imageVector = KalamIcons.HikmatSpark,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        metallicGold = sharhStepThroughMode,
                                                        size = 16.dp
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = uiText("قدم بہ قدم شرح", "Step-by-Step Sharh"),
                                                        style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("toggle_sharh_step_through")
                                            )
                                            FilterChip(
                                                selected = showEnglishTranslation,
                                                onClick = { onToggleShowEnglish(!showEnglishTranslation) },
                                                leadingIcon = {
                                                    Icon3D(
                                                        imageVector = KalamIcons.TarjumaScroll,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        size = 16.dp
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = uiText("انگریزی ترجمہ", "English"),
                                                        style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("toggle_english_translation")
                                            )
                                            FilterChip(
                                                selected = compareMode,
                                                onClick = { compareMode = !compareMode },
                                                leadingIcon = {
                                                    Icon3D(
                                                        imageVector = KalamIcons.DeckCards,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        metallicGold = compareMode,
                                                        size = 16.dp
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = uiText("موازنہ", "Compare"),
                                                        style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("toggle_compare_mode")
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Conditional Historical Intro — rendered ONLY when a famous historical event/story exists
                            if (historicalStory != null) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("historical_story_card")
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .pressScale3D(onClick = { storyExpanded = !storyExpanded })
                                                    .minimumInteractiveComponentSize()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon3D(
                                                        imageVector = KalamIcons.ChiraghLala,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        metallicGold = true,
                                                        size = 20.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text(
                                                            text = if (isEnglish) {
                                                                "Historical Context (${poem.titleEnglish})"
                                                            } else {
                                                                historicalStory.headlineUrdu
                                                            },
                                                            style = TextStyle(
                                                                fontFamily = labelFont,
                                                                fontSize = 15.sp,
                                                                lineHeight = 24.sp,
                                                                color = MaterialTheme.colorScheme.secondary
                                                            )
                                                        )
                                                        if (!isEnglish) {
                                                            Text(
                                                                text = historicalStory.yearAndPlaceUrdu,
                                                                style = TextStyle(
                                                                    fontFamily = activeUrduFont,
                                                                    fontSize = 12.sp,
                                                                    lineHeight = 20.sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                                Icon3D(
                                                    imageVector = KalamIcons.ChevronDownArc,
                                                    contentDescription = if (storyExpanded) uiText("بند کریں", "Collapse") else uiText("کھولیں", "Expand"),
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    size = 20.dp
                                                )
                                            }

                                            AnimatedVisibility(
                                                visible = storyExpanded,
                                                enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                                                exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                                                ) {
                                                    HorizontalDivider(
                                                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                                                    )
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    if (isEnglish) {
                                                        Text(
                                                            text = historicalStory.storyEnglish,
                                                            style = TextStyle(
                                                                fontFamily = CormorantGaramondFontFamily,
                                                                fontSize = 16.sp,
                                                                lineHeight = 23.sp,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        )
                                                    } else {
                                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                            UrduText(
                                                                text = historicalStory.storyUrdu,
                                                                baseFontSize = 15.sp,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.fillMaxWidth()
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Compact Whole-Poem Overview Card
                            item {
                                PoemOverviewCard(
                                    poem = poem,
                                    overviewSharh = overviewSharh,
                                    historicalStory = historicalStory,
                                    closingReflectionQuestion = closingReflectionQuestion,
                                    useUrduNumerals = useUrduNumerals,
                                    onReportPoemCorrection = {
                                        correctionDialogState = CorrectionDialogTarget(
                                            coupletIndex = -1,
                                            targetType = CorrectionTargetType.POEM,
                                            excerpt = poem.titleUrdu
                                        )
                                    },
                                    onOpenSourcesCredits = onOpenSourcesCredits
                                )
                            }

                            // 4. SINGLE UNIFIED POEM BOX (Liquid Glass)
                            item {
                                val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.35f
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDarkSurface) 0.78f else 0.90f),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isDarkSurface) 0.22f else 0.92f),
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                            )
                                        )
                                    ),
                                    tonalElevation = 1.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("unified_poem_box")
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 18.dp)
                                        ) {
                                            AnimatedVisibility(
                                                visible = spotlightMode && poem.verses.size > 1,
                                                enter = expandVertically(tween(170)) + fadeIn(tween(150)),
                                                exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 12.dp)
                                                        .testTag("spotlight_controls_bar")
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        TextButton(
                                                            onClick = {
                                                                val prev = (focusedIndex - 1).coerceAtLeast(0)
                                                                focusedIndex = prev
                                                                val targetId = poem.verses.getOrNull(prev)?.id
                                                                activeActionVerseId = targetId
                                                                if (sharhStepThroughMode && targetId != null) {
                                                                    expandedSharhVerseIds = expandedSharhVerseIds + targetId
                                                                }
                                                            },
                                                            enabled = focusedIndex > 0
                                                        ) {
                                                            Text(
                                                                text = uiText("پچھلا شعر", "Previous"),
                                                                style = TextStyle(fontFamily = labelFont, fontSize = 12.5.sp)
                                                            )
                                                        }
                                                        Text(
                                                            text = uiText(
                                                                "مرکوز شعر ${focusedIndex + 1} / ${poem.verses.size}",
                                                                "Couplet ${focusedIndex + 1} / ${poem.verses.size}"
                                                            ),
                                                            style = TextStyle(
                                                                fontFamily = labelFont,
                                                                fontSize = 12.5.sp,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                                            )
                                                        )
                                                        TextButton(
                                                            onClick = {
                                                                val next = (focusedIndex + 1).coerceAtMost(poem.verses.lastIndex)
                                                                focusedIndex = next
                                                                val targetId = poem.verses.getOrNull(next)?.id
                                                                activeActionVerseId = targetId
                                                                if (sharhStepThroughMode && targetId != null) {
                                                                    expandedSharhVerseIds = expandedSharhVerseIds + targetId
                                                                }
                                                            },
                                                            enabled = focusedIndex < poem.verses.lastIndex
                                                        ) {
                                                            Text(
                                                                text = uiText("اگلا شعر", "Next"),
                                                                style = TextStyle(fontFamily = labelFont, fontSize = 12.5.sp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            poem.verses.forEachIndexed { idx, verse ->
                                                val isSpotlightFocused = spotlightMode && idx == focusedIndex
                                                val isMultiSelected = selectedVerseIds.contains(verse.id)
                                                val isActionOpen = activeActionVerseId == verse.id && selectedVerseIds.isEmpty()
                                                val isBookmarked = favoriteVerseIds.contains(verse.id)
                                                val existingNote = verseNotesById[verse.id].orEmpty()
                                                val bringIntoViewRequester = remember(verse.id) { BringIntoViewRequester() }
                                                val coupletSharh = sharhByCoupletIndex[verse.index]

                                                LaunchedEffect(isSpotlightFocused) {
                                                    if (isSpotlightFocused) {
                                                        bringIntoViewRequester.bringIntoView()
                                                    }
                                                }

                                                val rowAlpha by animateFloatAsState(
                                                    targetValue = if (!spotlightMode || isSpotlightFocused) 1f else 0.34f,
                                                    animationSpec = tween(220),
                                                    label = "couplet_spotlight_alpha_${verse.id}"
                                                )
                                                val rowScale by animateFloatAsState(
                                                    targetValue = if (isSpotlightFocused) 1.015f else 1f,
                                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                                    label = "couplet_spotlight_scale_${verse.id}"
                                                )
                                                val rowHighlightColor by animateColorAsState(
                                                    targetValue = when {
                                                        isMultiSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f)
                                                        isSpotlightFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                        isActionOpen -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
                                                        else -> Color.Transparent
                                                    },
                                                    animationSpec = tween(180),
                                                    label = "couplet_highlight_${verse.id}"
                                                )

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .bringIntoViewRequester(bringIntoViewRequester)
                                                        .graphicsLayer {
                                                            alpha = rowAlpha
                                                            scaleX = rowScale
                                                            scaleY = rowScale
                                                        }
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(rowHighlightColor)
                                                        .combinedClickable(
                                                            onClick = {
                                                                focusedIndex = idx
                                                                if (selectedVerseIds.isNotEmpty()) {
                                                                    selectedVerseIds = if (isMultiSelected) {
                                                                        selectedVerseIds - verse.id
                                                                    } else {
                                                                        selectedVerseIds + verse.id
                                                                    }
                                                                } else {
                                                                    activeActionVerseId = if (isActionOpen && !spotlightMode) null else verse.id
                                                                }
                                                            },
                                                            onLongClick = {
                                                                focusedIndex = idx
                                                                activeActionVerseId = null
                                                                selectedVerseIds = selectedVerseIds + verse.id
                                                            }
                                                        )
                                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                                        .testTag("couplet_row_${verse.id}")
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.Top,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        // Subtle Verse Number Bead + Multi-Select / Bookmark Status Dot
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .clickable {
                                                                    if (selectedVerseIds.isNotEmpty()) {
                                                                        selectedVerseIds = if (isMultiSelected) {
                                                                            selectedVerseIds - verse.id
                                                                        } else {
                                                                            selectedVerseIds + verse.id
                                                                        }
                                                                    } else {
                                                                        activeActionVerseId = if (isActionOpen) null else verse.id
                                                                    }
                                                                }
                                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                                                .testTag("select_couplet_${verse.id}")
                                                        ) {
                                                            Surface(
                                                                shape = CircleShape,
                                                                color = when {
                                                                    isMultiSelected -> MaterialTheme.colorScheme.primary
                                                                    isActionOpen -> MaterialTheme.colorScheme.secondary
                                                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                                                },
                                                                modifier = Modifier.size(26.dp)
                                                            ) {
                                                                Box(contentAlignment = Alignment.Center) {
                                                                    Text(
                                                                        text = if (isMultiSelected) "✓" else verse.index.toString(),
                                                                        style = TextStyle(
                                                                            fontSize = 11.sp,
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            color = when {
                                                                                isMultiSelected -> MaterialTheme.colorScheme.onPrimary
                                                                                isActionOpen -> MaterialTheme.colorScheme.onSecondary
                                                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                                            }
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                            if (isBookmarked || existingNote.isNotBlank()) {
                                                                Spacer(modifier = Modifier.height(4.dp))
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(6.dp)
                                                                        .clip(CircleShape)
                                                                        .background(
                                                                            if (existingNote.isNotBlank()) {
                                                                                MaterialTheme.colorScheme.secondary
                                                                            } else {
                                                                                MaterialTheme.colorScheme.primary
                                                                            }
                                                                        )
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.width(6.dp))

                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            // Sacred Original Couplet Lines (always RTL Urdu/Persian font)
                                                            verse.originalLines.forEach { line ->
                                                                TappableUrduCoupletLine(
                                                                    text = line,
                                                                    baseFontSize = 21.sp,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                    onWordTap = { word ->
                                                                        if (selectedVerseIds.isNotEmpty()) {
                                                                            selectedVerseIds = if (isMultiSelected) {
                                                                                selectedVerseIds - verse.id
                                                                            } else {
                                                                                selectedVerseIds + verse.id
                                                                            }
                                                                        } else {
                                                                            activeActionVerseId = verse.id
                                                                            activeLughat = verse to onLookupWord(word, verse)
                                                                        }
                                                                    },
                                                                    onLongPressCouplet = {
                                                                        focusedIndex = idx
                                                                        activeActionVerseId = null
                                                                        selectedVerseIds = selectedVerseIds + verse.id
                                                                    },
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(vertical = 2.dp)
                                                                )
                                                            }

                                                            // Inline Verified Mafhoom directly beneath the couplet (ONLY when authoritative & non-blank)
                                                            val verifiedInlineMafhoom = if (coupletSharh != null && coupletSharh.reviewStatus.isAuthoritative) {
                                                                if (isEnglish) {
                                                                    coupletSharh.mafhoomEnglish.ifBlank { coupletSharh.mafhoom }
                                                                } else {
                                                                    coupletSharh.mafhoom
                                                                }
                                                            } else {
                                                                ""
                                                            }
                                                            if (verifiedInlineMafhoom.isNotBlank()) {
                                                                val mafhoomIsEn = isEnglish && coupletSharh?.mafhoomEnglish?.isNotBlank() == true
                                                                Spacer(modifier = Modifier.height(6.dp))
                                                                if (mafhoomIsEn) {
                                                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                                        Text(
                                                                            text = verifiedInlineMafhoom,
                                                                            style = TextStyle(
                                                                                fontFamily = CormorantGaramondFontFamily,
                                                                                fontSize = 15.sp,
                                                                                lineHeight = 21.sp,
                                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                            ),
                                                                            textAlign = TextAlign.Center,
                                                                            modifier = Modifier
                                                                                .fillMaxWidth()
                                                                                .padding(horizontal = 6.dp)
                                                                                .testTag("inline_mafhoom_${verse.id}")
                                                                        )
                                                                    }
                                                                } else {
                                                                    UrduText(
                                                                        text = verifiedInlineMafhoom,
                                                                        baseFontSize = 14.5.sp,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                        textAlign = TextAlign.Center,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(horizontal = 6.dp)
                                                                            .testTag("inline_mafhoom_${verse.id}")
                                                                    )
                                                                }
                                                            }

                                                            // Subtle Verified YouTube Link button (ONLY when verified link exists)
                                                            if (verifiedYoutubeLink != null && idx == 0) {
                                                                Spacer(modifier = Modifier.height(6.dp))
                                                                Surface3D(
                                                                    onClick = {
                                                                        val appIntent = Intent(
                                                                            Intent.ACTION_VIEW,
                                                                            Uri.parse(verifiedYoutubeLink.youtubeAppUrl)
                                                                        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                                                        val openedApp = runCatching {
                                                                            context.startActivity(appIntent)
                                                                        }.isSuccess
                                                                        if (!openedApp) {
                                                                            runCatching {
                                                                                val webIntent = Intent(
                                                                                    Intent.ACTION_VIEW,
                                                                                    Uri.parse(verifiedYoutubeLink.youtubeWebUrl)
                                                                                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                                                                context.startActivity(webIntent)
                                                                            }
                                                                        }
                                                                    },
                                                                    shape = RoundedCornerShape(50),
                                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                                                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                                                    elevation = 1.dp,
                                                                    modifier = Modifier
                                                                        .minimumInteractiveComponentSize()
                                                                        .testTag("couplet_youtube_btn_${verse.id}")
                                                                ) {
                                                                    Row(
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                                    ) {
                                                                        Icon3D(
                                                                            imageVector = KalamIcons.PlayTriangle,
                                                                            contentDescription = uiText(
                                                                                "یوٹیوب پر ملاحظہ کریں",
                                                                                "Watch on YouTube"
                                                                            ),
                                                                            tint = MaterialTheme.colorScheme.primary,
                                                                            size = 13.dp
                                                                        )
                                                                        Spacer(modifier = Modifier.width(6.dp))
                                                                        Text(
                                                                            text = uiText(
                                                                                "یوٹیوب تلاوت (${verifiedYoutubeLink.channelLabel})",
                                                                                "YouTube (${verifiedYoutubeLink.channelLabel})"
                                                                            ),
                                                                            style = TextStyle(
                                                                                fontFamily = labelFont,
                                                                                fontSize = 11.5.sp,
                                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                            )
                                                                        )
                                                                    }
                                                                }
                                                            }

                                                            // Inline Urdu Translation for Persian poems
                                                            AnimatedVisibility(
                                                                visible = showUrduForPersian &&
                                                                    poem.language == KalamLanguage.PERSIAN &&
                                                                    !verse.urduTranslation.isNullOrEmpty(),
                                                                enter = expandVertically(spring(dampingRatio = 0.88f, stiffness = 380f)) + fadeIn(tween(180)),
                                                                exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
                                                            ) {
                                                                Surface(
                                                                    shape = RoundedCornerShape(14.dp),
                                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                                                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(top = 8.dp)
                                                                        .testTag("persian_urdu_translation_${verse.id}")
                                                                ) {
                                                                    Column(
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                                                    ) {
                                                                        verse.urduTranslation.orEmpty().forEach { trLine ->
                                                                            UrduText(
                                                                                text = trLine,
                                                                                baseFontSize = 15.sp,
                                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                                textAlign = TextAlign.Center,
                                                                                modifier = Modifier.fillMaxWidth()
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }

                                                            // Inline English Translation (uses sp directly; respects Android system scaling)
                                                            AnimatedVisibility(
                                                                visible = showEnglishTranslation && verse.englishTranslation.isNotEmpty()
                                                            ) {
                                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                                    Column(
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(top = 5.dp)
                                                                    ) {
                                                                        verse.englishTranslation.forEach { enLine ->
                                                                            Text(
                                                                                text = enLine,
                                                                                style = TextStyle(
                                                                                    fontFamily = CormorantGaramondFontFamily,
                                                                                    fontStyle = FontStyle.Italic,
                                                                                    fontSize = 16.sp,
                                                                                    lineHeight = 22.sp,
                                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                                ),
                                                                                textAlign = TextAlign.Center,
                                                                                modifier = Modifier.fillMaxWidth()
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }

                                                    // Side-by-Side Compare Mode
                                                    val isSharhExpanded = expandedSharhVerseIds.contains(verse.id)
                                                    AnimatedVisibility(visible = compareMode) {
                                                        CoupletComparePanel(
                                                            poem = poem,
                                                            verse = verse,
                                                            coupletSharh = coupletSharh
                                                        )
                                                    }

                                                    // Contextual Single-Couplet Action Bar
                                                    AnimatedVisibility(
                                                        visible = isActionOpen,
                                                        enter = expandVertically(tween(160)) + fadeIn(tween(140)),
                                                        exit = shrinkVertically(tween(130)) + fadeOut(tween(110))
                                                    ) {
                                                        FlowRow(
                                                            horizontalArrangement = Arrangement.Center,
                                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(top = 10.dp)
                                                        ) {
                                                            CoupletActionPill(
                                                                label = uiText("شرح", "Sharh"),
                                                                icon = KalamIcons.HikmatSpark,
                                                                highlighted = isSharhExpanded || coupletSharh != null,
                                                                onClick = {
                                                                    expandedSharhVerseIds = if (isSharhExpanded) {
                                                                        expandedSharhVerseIds - verse.id
                                                                    } else {
                                                                        expandedSharhVerseIds + verse.id
                                                                    }
                                                                },
                                                                testTag = "sharh_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = uiText("نقل", "Copy"),
                                                                icon = KalamIcons.ParchmentCopy,
                                                                highlighted = true,
                                                                onClick = {
                                                                    clipboard.setText(
                                                                        AnnotatedString(formatFormalCoupletReference(verse, poem))
                                                                    )
                                                                    coroutineScope.launch {
                                                                        snackbarHostState.showSnackbar(
                                                                            if (isEnglish) "Couplet copied with attribution" else "شعر مع حوالہ کاپی ہو گیا"
                                                                        )
                                                                    }
                                                                },
                                                                testTag = "copy_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = uiText("پوسٹر", "Poster"),
                                                                icon = KalamIcons.PosterCard,
                                                                onClick = { posterDialogVerses = listOf(verse) },
                                                                testTag = "poster_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = if (isBookmarked) uiText("محفوظ شدہ", "Saved") else uiText("محفوظ", "Save"),
                                                                icon = if (isBookmarked) KalamIcons.ShamsaBookmarkFilled else KalamIcons.ShamsaBookmark,
                                                                highlighted = isBookmarked,
                                                                onClick = { onToggleVerseBookmark(verse) },
                                                                testTag = "bookmark_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = uiText("بیاض", "Notebook"),
                                                                icon = KalamIcons.ByaazFolder,
                                                                onClick = { byaazDialogVerse = verse },
                                                                testTag = "byaaz_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = uiText("تاثر", "Note"),
                                                                icon = KalamIcons.QalamNote,
                                                                highlighted = existingNote.isNotBlank(),
                                                                onClick = { noteDialogVerse = verse },
                                                                testTag = "note_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = uiText("حفظ", "Memorize"),
                                                                icon = KalamIcons.ConceptLamp,
                                                                onClick = {
                                                                    onAddVerseToMemory(verse)
                                                                    coroutineScope.launch {
                                                                        snackbarHostState.showSnackbar(
                                                                            if (isEnglish) "Added couplet to Memorization" else "شعر حفظِ کلام میں شامل کر لیا گیا"
                                                                        )
                                                                    }
                                                                },
                                                                testTag = "hifz_verse_${verse.id}"
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            CoupletActionPill(
                                                                label = uiText("نشاندہی", "Report"),
                                                                icon = KalamIcons.Taaruf,
                                                                onClick = {
                                                                    correctionDialogState = CorrectionDialogTarget(
                                                                        coupletIndex = verse.index,
                                                                        targetType = CorrectionTargetType.COUPLET,
                                                                        excerpt = verse.originalLines.joinToString("\n")
                                                                    )
                                                                },
                                                                testTag = "report_verse_${verse.id}"
                                                            )
                                                        }
                                                    }

                                                    // 3-Layer Collapsible Sharh Panel
                                                    AnimatedVisibility(
                                                        visible = isSharhExpanded,
                                                        enter = expandVertically(tween(80)) + fadeIn(tween(80)),
                                                        exit = shrinkVertically(tween(80)) + fadeOut(tween(70))
                                                    ) {
                                                        CoupletSharhCollapsiblePanel(
                                                            poem = poem,
                                                            verse = verse,
                                                            coupletSharh = coupletSharh,
                                                            conceptsLexicon = conceptsLexicon,
                                                            useUrduNumerals = useUrduNumerals,
                                                            onLookupWord = onLookupWord,
                                                            onWordDetailClick = { word ->
                                                                activeLughat = verse to onLookupWord(word, verse)
                                                            },
                                                            onOpenQuranRef = { qRef -> activeQuranRef = qRef },
                                                            onOpenHistoricalRef = { secId -> onOpenBiographySection(secId) },
                                                            onOpenConcept = onOpenConcept,
                                                            onOpenSourcesCredits = onOpenSourcesCredits,
                                                            onReportCorrection = { type, excerpt ->
                                                                correctionDialogState = CorrectionDialogTarget(
                                                                    coupletIndex = verse.index,
                                                                    targetType = type,
                                                                    excerpt = excerpt
                                                                )
                                                            }
                                                        )
                                                    }
                                                }

                                                if (idx < poem.verses.lastIndex) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Closing Contemplative Question with Inline Answer Box
                            if (poem.verses.isNotEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("closing_reflection_card")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon3D(
                                                    imageVector = KalamIcons.QalamNote,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    metallicGold = true,
                                                    size = 20.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = uiText("اختتامی سوالِ فکر", "Contemplative Reflection"),
                                                    style = TextStyle(
                                                        fontFamily = labelFont,
                                                        fontSize = 17.sp,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                )
                                            }

                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                UrduText(
                                                    text = closingReflectionQuestion,
                                                    baseFontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }

                                            OutlinedTextField(
                                                value = reflectionAnswerDraft,
                                                onValueChange = { reflectionAnswerDraft = it },
                                                placeholder = {
                                                    Text(
                                                        text = uiText(
                                                            "اپنا جواب یا ذاتی تاثر یہاں تحریر کریں...",
                                                            "Write your personal reflection here..."
                                                        ),
                                                        style = TextStyle(fontFamily = labelFont, fontSize = 13.sp)
                                                    )
                                                },
                                                textStyle = TextStyle(
                                                    fontFamily = activeUrduFont,
                                                    fontSize = 15.sp,
                                                    lineHeight = 26.sp
                                                ),
                                                minLines = 2,
                                                maxLines = 5,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("closing_reflection_input")
                                            )

                                            Row(
                                                horizontalArrangement = Arrangement.End,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Button(
                                                    onClick = {
                                                        val targetVerse = poem.verses.firstOrNull { it.id == activeActionVerseId }
                                                            ?: poem.verses.first()
                                                        onSavePersonalNote(targetVerse, reflectionAnswerDraft.trim())
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar(
                                                                if (isEnglish) "Saved to Personal Reflections" else "آپ کا جواب ذاتی تاثر میں محفوظ ہو گیا"
                                                            )
                                                        }
                                                    },
                                                    enabled = reflectionAnswerDraft.isNotBlank(),
                                                    modifier = Modifier.testTag("closing_reflection_save_btn")
                                                ) {
                                                    Text(
                                                        text = uiText("ذاتی تاثر میں محفوظ کریں", "Save Reflection"),
                                                        style = TextStyle(fontFamily = labelFont, fontSize = 14.sp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item { Spacer(modifier = Modifier.height(20.dp)) }
                        }
                    }
                }
            }
        }
    }

    // Dialogs & Sheets
    activeLughat?.let { (verse, entry) ->
        LughatPopupDialog(
            entry = entry,
            onSelectRelatedWord = { related ->
                activeLughat = verse to onLookupWord(related, verse)
            },
            onReportMissingWord = { missingWord ->
                activeLughat = null
                correctionDialogState = CorrectionDialogTarget(
                    coupletIndex = verse.index,
                    targetType = CorrectionTargetType.LUGHAT,
                    excerpt = missingWord
                )
            },
            onOpenSourcesCredits = {
                activeLughat = null
                onOpenSourcesCredits()
            },
            onSaveWordCard = { savedEntry ->
                onSaveWordCard(savedEntry)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        if (isEnglish) "Word saved to Lexicon Flashcards" else "لفظ فرہنگ کارڈز میں محفوظ کر لیا گیا"
                    )
                }
            },
            onDismiss = { activeLughat = null }
        )
    }

    activeQuranRef?.let { qRef ->
        val srcTitle = sourcesManifest?.findById(qRef.sourceId)?.titleUrdu.orEmpty()
        QuranReferenceBottomSheet(
            quranRef = qRef,
            sourceTitleUrdu = srcTitle,
            onDismiss = { activeQuranRef = null }
        )
    }

    correctionDialogState?.let { target ->
        ReportCorrectionDialog(
            bookUrdu = poem.bookUrdu,
            poemId = poem.id,
            poemTitleUrdu = poem.titleUrdu,
            coupletIndex = target.coupletIndex,
            targetType = target.targetType,
            excerpt = target.excerpt,
            onSaveCorrectionDraft = onSaveCorrectionDraft,
            onDismiss = { correctionDialogState = null }
        )
    }

    noteDialogVerse?.let { verse ->
        PersonalNoteDialog(
            verse = verse,
            initialNote = verseNotesById[verse.id].orEmpty(),
            onSave = { updated ->
                onSavePersonalNote(verse, updated)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        if (isEnglish) "Personal note saved" else "ذاتی تاثر محفوظ ہو گیا"
                    )
                }
            },
            onDismiss = { noteDialogVerse = null }
        )
    }

    byaazDialogVerse?.let { verse ->
        val assigned = byaazItems
            .filter { it.verseId == verse.id }
            .map { it.collectionId }
            .toSet()
        ByaazPickerDialog(
            verse = verse,
            collections = byaazCollections,
            assignedCollectionIds = assigned,
            onToggleCollection = { colId, alreadyAssigned ->
                if (alreadyAssigned) {
                    onRemoveVerseFromByaaz(colId, verse)
                } else {
                    onAddVerseToByaaz(colId, verse)
                }
            },
            onCreateCollection = onCreateByaazCollection,
            onDismiss = { byaazDialogVerse = null }
        )
    }

    if (posterDialogVerses.isNotEmpty()) {
        SherPosterPreviewDialog(
            verses = posterDialogVerses,
            poem = poem,
            surfaceMode = surfaceMode,
            effectiveDark = effectiveDark,
            verifiedMafhoomByVerseId = verifiedMafhoomByVerseId,
            onDismiss = { posterDialogVerses = emptyList() },
            onShared = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        if (isEnglish) "Sharing couplet poster" else "شعری پوسٹر شریک کیا جا رہا ہے"
                    )
                }
            },
            onSavedToGallery = { ok ->
                if (ok) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            if (isEnglish) "Poster saved to Gallery" else "پوسٹر گیلری میں محفوظ ہو گیا"
                        )
                    }
                }
            }
        )
    }
}

private data class CorrectionDialogTarget(
    val coupletIndex: Int,
    val targetType: CorrectionTargetType,
    val excerpt: String
)

@Composable
private fun CoupletActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    highlighted: Boolean = false
) {
    val labelFont = uiFontFamily()
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        containerColor = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        borderColor = if (highlighted) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        elevation = 1.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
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
                size = 14.dp
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = labelFont,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}
