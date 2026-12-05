package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.spring
import com.example.data.repository.BookmarkedVerseDetail
import com.example.data.repository.ByaazCollectionDetail
import com.example.model.AppLanguage
import com.example.model.KalamLanguage
import com.example.model.LughatEntry
import com.example.model.Poem
import com.example.model.Verse
import com.example.model.formatFormalCoupletReference
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.LughatPopupDialog
import com.example.ui.components.PersonalNoteDialog
import com.example.ui.components.Surface3D
import com.example.ui.components.TappableUrduCoupletLine
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    bookmarkedVerses: List<BookmarkedVerseDetail>,
    bookmarkedPoems: List<Poem>,
    byaazDetails: List<ByaazCollectionDetail>,
    annotatedVerses: List<BookmarkedVerseDetail>,
    showUrduForPersian: Boolean,
    showEnglishTranslation: Boolean,
    onRemoveVerseBookmark: (String) -> Unit,
    onUpdateVerseNote: (String, String) -> Unit,
    onTogglePoemBookmark: (String) -> Unit,
    onCreateByaazCollection: (String) -> Unit,
    onDeleteByaazCollection: (Long) -> Unit,
    onRemoveVerseFromByaaz: (Long, Verse) -> Unit,
    onOpenPoem: (String) -> Unit,
    onOpenQuiz: () -> Unit,
    onLookupWord: (String, Verse, KalamLanguage) -> LughatEntry,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingTarget by remember { mutableStateOf<BookmarkedVerseDetail?>(null) }
    var activeLughat by remember { mutableStateOf<Triple<Verse, KalamLanguage, LughatEntry>?>(null) }
    var newByaazTitle by remember { mutableStateOf("") }
    var expandedByaazId by remember { mutableStateOf<Long?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val copySuccessMsg = uiText("شعر مع حوالہ کاپی ہو گیا", "Couplet with reference copied")

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiText("ذاتی کتب خانہ و بیاض", "Personal Library & Notebooks"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 21.sp else 23.sp,
                                    lineHeight = if (isEnglish) 28.sp else 38.sp,
                                    fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = uiText(
                                    "پسندیدہ اشعار، نظمیں، ذاتی بیاض اور تاثرات",
                                    "Saved couplets, poems, notebooks, and reflections"
                                ),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 12.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                        Surface3D(
                            onClick = onOpenQuiz,
                            shape = RoundedCornerShape(50),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                            elevation = 2.dp,
                            modifier = Modifier.testTag("favorites_open_quiz_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Icon3D(
                                    imageVector = KalamIcons.QuizScroll,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    metallicGold = true,
                                    size = 16.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiText("بیت بازی", "Bait Bazi"),
                                    style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                )
                            }
                        }
                    }

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        edgePadding = 12.dp
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    text = uiText("اشعار (${bookmarkedVerses.size})", "Couplets (${bookmarkedVerses.size})"),
                                    style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                )
                            },
                            modifier = Modifier.testTag("favorites_verses_tab")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    text = uiText("نظمیں (${bookmarkedPoems.size})", "Poems (${bookmarkedPoems.size})"),
                                    style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                )
                            },
                            modifier = Modifier.testTag("favorites_poems_tab")
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = {
                                Text(
                                    text = uiText("ذاتی بیاض (${byaazDetails.size})", "Notebooks (${byaazDetails.size})"),
                                    style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                )
                            },
                            modifier = Modifier.testTag("favorites_byaaz_tab")
                        )
                        Tab(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            text = {
                                Text(
                                    text = uiText("ذاتی تاثر (${annotatedVerses.size})", "Notes (${annotatedVerses.size})"),
                                    style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                )
                            },
                            modifier = Modifier.testTag("favorites_notes_tab")
                        )
                    }
                }

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(spring(dampingRatio = 0.88f, stiffness = 380f))
                            .togetherWith(fadeOut(tween(130)))
                    },
                    label = "favorites_tab_content"
                ) { tabIndex ->
                    when (tabIndex) {
                        0 -> {
                            if (bookmarkedVerses.isEmpty()) {
                                EmptyFavoritesPlaceholder(
                                    uiText(
                                        "آپ کے پسندیدہ اشعار یہاں محفوظ ہوں گے۔",
                                        "Your bookmarked couplets will appear here."
                                    )
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(bookmarkedVerses, key = { it.verse.id }) { item ->
                                        SavedCoupletItemCard(
                                            detail = item,
                                            showUrduForPersian = showUrduForPersian,
                                            showEnglishTranslation = showEnglishTranslation,
                                            onOpenPoem = { onOpenPoem(item.poem.id) },
                                            onRemoveBookmark = { onRemoveVerseBookmark(item.verse.id) },
                                            onEditNote = { editingTarget = item },
                                            onWordTap = { word ->
                                                activeLughat = Triple(
                                                    item.verse,
                                                    item.poem.language,
                                                    onLookupWord(word, item.verse, item.poem.language)
                                                )
                                            },
                                            onCopied = {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(copySuccessMsg)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (bookmarkedPoems.isEmpty()) {
                                EmptyFavoritesPlaceholder(
                                    uiText(
                                        "آپ کی پسندیدہ نظمیں اور غزلیں یہاں محفوظ ہوں گی۔",
                                        "Your bookmarked poems and ghazals will appear here."
                                    )
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(bookmarkedPoems, key = { it.id }) { poem ->
                                        PoemSummaryCard(
                                            poem = poem,
                                            isBookmarked = true,
                                            onClick = { onOpenPoem(poem.id) },
                                            onToggleBookmark = { onTogglePoemBookmark(poem.id) }
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            // ذاتی بیاض (Custom Folders)
                            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = newByaazTitle,
                                                    onValueChange = { newByaazTitle = it },
                                                    placeholder = {
                                                        Text(
                                                            text = uiText(
                                                                "نیا ذاتی بیاض بنائیں (مثلاً: سوزِ عشق)",
                                                                "Create a new notebook (e.g., Khudi)"
                                                            ),
                                                            style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                                        )
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Button(
                                                    onClick = {
                                                        if (newByaazTitle.isNotBlank()) {
                                                            onCreateByaazCollection(newByaazTitle.trim())
                                                            newByaazTitle = ""
                                                        }
                                                    },
                                                    enabled = newByaazTitle.isNotBlank()
                                                ) {
                                                    Text(
                                                        text = uiText("بنائیں", "Create"),
                                                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (byaazDetails.isEmpty()) {
                                        item {
                                            EmptyFavoritesPlaceholder(
                                                uiText(
                                                    "ابھی کوئی ذاتی بیاض نہیں بنایا گیا۔ نیا بیاض بنائیں یا نظم پڑھتے وقت بیاض منتخب کریں۔",
                                                    "No personal notebooks yet. Create one above or add couplets while reading."
                                                )
                                            )
                                        }
                                    } else {
                                        items(byaazDetails, key = { it.collection.id }) { detail ->
                                            val isOpen = expandedByaazId == detail.collection.id
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .pressScale3D(onClick = {
                                                                expandedByaazId = if (isOpen) null else detail.collection.id
                                                            })
                                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Icon3D(
                                                                imageVector = KalamIcons.ByaazFolder,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.secondary,
                                                                metallicGold = true,
                                                                size = 22.dp
                                                            )
                                                            Spacer(modifier = Modifier.width(10.dp))
                                                            Column {
                                                                Text(
                                                                    text = detail.collection.nameUrdu,
                                                                    style = TextStyle(
                                                                        fontFamily = activeFont,
                                                                        fontSize = 17.sp,
                                                                        color = MaterialTheme.colorScheme.onSurface
                                                                    )
                                                                )
                                                                Text(
                                                                    text = uiText(
                                                                        "ذاتی بیاض • ${detail.verses.size} منتخب",
                                                                        "Notebook • ${detail.verses.size} saved"
                                                                    ),
                                                                    style = TextStyle(
                                                                        fontFamily = activeFont,
                                                                        fontSize = 12.sp,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                )
                                                            }
                                                        }
                                                        TextButton(
                                                            onClick = { onDeleteByaazCollection(detail.collection.id) }
                                                        ) {
                                                            Text(
                                                                text = uiText("حذف", "Delete"),
                                                                style = TextStyle(
                                                                    fontFamily = activeFont,
                                                                    fontSize = 12.sp,
                                                                    color = MaterialTheme.colorScheme.error
                                                                )
                                                            )
                                                        }
                                                    }

                                                    AnimatedVisibility(visible = isOpen) {
                                                        Column(
                                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                                                        ) {
                                                            HorizontalDivider(
                                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                            )
                                                            if (detail.verses.isEmpty()) {
                                                                Text(
                                                                    text = uiText(
                                                                        "اس بیاض میں ابھی کوئی شعر شامل نہیں۔",
                                                                        "No couplets have been added to this notebook yet."
                                                                    ),
                                                                    style = TextStyle(
                                                                        fontFamily = activeFont,
                                                                        fontSize = 13.sp,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                )
                                                            } else {
                                                                detail.verses.forEach { (verse, poem) ->
                                                                    Surface(
                                                                        shape = RoundedCornerShape(12.dp),
                                                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                                                        modifier = Modifier.fillMaxWidth()
                                                                    ) {
                                                                        Column(modifier = Modifier.padding(12.dp)) {
                                                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                                                verse.originalLines.forEach { line ->
                                                                                    UrduText(
                                                                                        text = line,
                                                                                        baseFontSize = 16.sp,
                                                                                        textAlign = TextAlign.Center,
                                                                                        modifier = Modifier.fillMaxWidth()
                                                                                    )
                                                                                }
                                                                            }
                                                                            Spacer(modifier = Modifier.height(6.dp))
                                                                            Row(
                                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                                verticalAlignment = Alignment.CenterVertically,
                                                                                modifier = Modifier.fillMaxWidth()
                                                                            ) {
                                                                                TextButton(onClick = { onOpenPoem(poem.id) }) {
                                                                                    val pTitle = if (isEnglish && poem.titleEnglish.isNotBlank()) poem.titleEnglish else poem.titleUrdu
                                                                                    Text(
                                                                                        text = if (isEnglish) "$pTitle →" else "$pTitle ←",
                                                                                        style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                                                                                    )
                                                                                }
                                                                                TextButton(
                                                                                    onClick = {
                                                                                        onRemoveVerseFromByaaz(detail.collection.id, verse)
                                                                                    }
                                                                                ) {
                                                                                    Text(
                                                                                        text = uiText("نکالیں", "Remove"),
                                                                                        style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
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
                                    }
                                }
                            }
                        }

                        else -> {
                            // ذاتی تاثر (Personal Notes & Closing Reflections)
                            if (annotatedVerses.isEmpty()) {
                                EmptyFavoritesPlaceholder(
                                    uiText(
                                        "کسی بھی شعر پر تاثر یا نظم کے اختتامی سوال کا جواب محفوظ کرنے پر وہ یہاں نظر آئے گا۔",
                                        "Personal reflections and notes saved on any couplet will appear here."
                                    )
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(annotatedVerses, key = { "note_${it.verse.id}" }) { item ->
                                        SavedCoupletItemCard(
                                            detail = item,
                                            showUrduForPersian = showUrduForPersian,
                                            showEnglishTranslation = showEnglishTranslation,
                                            onOpenPoem = { onOpenPoem(item.poem.id) },
                                            onRemoveBookmark = { onRemoveVerseBookmark(item.verse.id) },
                                            onEditNote = { editingTarget = item },
                                            onWordTap = { word ->
                                                activeLughat = Triple(
                                                    item.verse,
                                                    item.poem.language,
                                                    onLookupWord(word, item.verse, item.poem.language)
                                                )
                                            },
                                            onCopied = {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(copySuccessMsg)
                                                }
                                            }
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

    editingTarget?.let { target ->
        PersonalNoteDialog(
            verse = target.verse,
            initialNote = target.entity.personalNote,
            onSave = { updated -> onUpdateVerseNote(target.verse.id, updated) },
            onDismiss = { editingTarget = null }
        )
    }

    activeLughat?.let { (verse, lang, entry) ->
        LughatPopupDialog(
            entry = entry,
            onSelectRelatedWord = { related ->
                activeLughat = Triple(verse, lang, onLookupWord(related, verse, lang))
            },
            onDismiss = { activeLughat = null }
        )
    }
}

@Composable
private fun SavedCoupletItemCard(
    detail: BookmarkedVerseDetail,
    showUrduForPersian: Boolean,
    showEnglishTranslation: Boolean,
    onOpenPoem: () -> Unit,
    onRemoveBookmark: () -> Unit,
    onEditNote: () -> Unit,
    onWordTap: (String) -> Unit,
    onCopied: () -> Unit
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val clipboard = LocalClipboardManager.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.90f),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.22f else 0.90f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
            )
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEnglish) {
                            "${detail.poem.titleEnglish.ifBlank { detail.poem.titleUrdu }} • ${detail.poem.bookEnglish}"
                        } else {
                            "${detail.poem.titleUrdu} • ${detail.poem.bookUrdu}"
                        },
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenPoem) {
                        Text(
                            text = uiText("مکمل پڑھیں ←", "Read Poem →"),
                            style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    detail.verse.originalLines.forEach { line ->
                        TappableUrduCoupletLine(
                            text = line,
                            baseFontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            onWordTap = onWordTap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        )
                    }
                }

                if (showUrduForPersian &&
                    detail.poem.language == KalamLanguage.PERSIAN &&
                    !detail.verse.urduTranslation.isNullOrEmpty()
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                detail.verse.urduTranslation.forEach { tr ->
                                    UrduText(
                                        text = tr,
                                        baseFontSize = 14.5.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                if (showEnglishTranslation && detail.verse.englishTranslation.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = detail.verse.englishTranslation.joinToString(" "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (detail.entity.personalNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Icon3D(
                                imageVector = KalamIcons.QalamNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                size = 16.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = detail.entity.personalNote,
                                style = TextStyle(
                                    fontFamily = LocalUrduFontSettings.current.fontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 24.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onEditNote) {
                            Text(uiText("تاثر", "Note"), style = TextStyle(fontFamily = activeFont, fontSize = 13.sp))
                        }
                        TextButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(formatFormalCoupletReference(detail.verse, detail.poem)))
                                onCopied()
                            }
                        ) {
                            Text(uiText("نقل", "Copy"), style = TextStyle(fontFamily = activeFont, fontSize = 13.sp))
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .pressScale3D(onClick = onRemoveBookmark)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon3D(
                            imageVector = KalamIcons.ShamsaBookmarkFilled,
                            contentDescription = uiText("پسندیدہ سے ہٹائیں", "Remove from favorites"),
                            tint = MaterialTheme.colorScheme.secondary,
                            metallicGold = true,
                            size = 19.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesPlaceholder(
    message: String
) {
    val activeFont = uiFontFamily()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon3D(
                imageVector = KalamIcons.Pasandeeda,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                metallicGold = true,
                size = 44.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                style = TextStyle(
                    fontFamily = activeFont,
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
