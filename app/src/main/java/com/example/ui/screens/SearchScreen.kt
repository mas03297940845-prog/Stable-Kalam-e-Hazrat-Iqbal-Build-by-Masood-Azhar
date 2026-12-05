package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.RadifGroup
import com.example.model.AppLanguage
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.model.PoemSearchResult
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.UrduNumeralFormatter
import com.example.util.UrduTextNormalizer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    languageFilter: KalamLanguage?,
    bookFilter: String?,
    categoryFilter: KalamCategory?,
    allBooks: List<String>,
    results: List<Poem>,
    radifGroups: List<RadifGroup>,
    favoritePoemIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onLanguageFilterChange: (KalamLanguage?) -> Unit,
    onBookFilterChange: (String?) -> Unit,
    onCategoryFilterChange: (KalamCategory?) -> Unit,
    onOpenPoem: (String) -> Unit,
    onToggleFavoritePoem: (String) -> Unit,
    snippetResults: List<PoemSearchResult> = emptyList(),
    recentSearches: List<String> = emptyList(),
    poemIdsWithSharh: Set<String> = emptySet(),
    useUrduNumerals: Boolean = false,
    onSubmitSearch: (String) -> Unit = {},
    onDeleteRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    var activeTab by remember { mutableIntStateOf(0) }
    var localQuery by remember { mutableStateOf(query) }
    var bookMenuExpanded by remember { mutableStateOf(false) }
    var languageMenuExpanded by remember { mutableStateOf(false) }
    var selectedRadifLetter by remember(radifGroups) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(query) {
        if (query != localQuery) {
            localQuery = query
        }
    }

    val effectiveResults = remember(snippetResults, results) {
        if (snippetResults.isNotEmpty() || results.isEmpty()) {
            snippetResults
        } else {
            results.map { PoemSearchResult(poem = it) }
        }
    }

    val hasActiveQueryOrFilter = localQuery.isNotBlank() ||
        languageFilter != null ||
        bookFilter != null ||
        categoryFilter != null

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = uiText("تلاشِ کلام", "Search Kulliyat"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 22.sp else 23.sp,
                            lineHeight = if (isEnglish) 30.sp else 38.sp,
                            fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = uiText(
                            "اردو و فارسی کلیات — تیز فہرس تلاش",
                            "Instant full-text search across Urdu & Persian works"
                        ),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                // iOS Liquid Glass Segmented Tab Control
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.72f else 0.85f),
                    border = BorderStroke(0.9.dp, Color.White.copy(alpha = if (isDark) 0.16f else 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        val isSearchTab = activeTab == 0
                        Surface(
                            onClick = { activeTab = 0 },
                            shape = RoundedCornerShape(50),
                            color = if (isSearchTab) {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            } else {
                                Color.Transparent
                            },
                            tonalElevation = if (isSearchTab) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_tab_word")
                        ) {
                            Text(
                                text = uiText("الفاظ و مصرعے", "Words & Verses"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 13.5.sp,
                                    color = if (isSearchTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        val isRadifTab = activeTab == 1
                        Surface(
                            onClick = { activeTab = 1 },
                            shape = RoundedCornerShape(50),
                            color = if (isRadifTab) {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            } else {
                                Color.Transparent
                            },
                            tonalElevation = if (isRadifTab) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_tab_radif")
                        ) {
                            Text(
                                text = uiText("ردیف کی فہرست", "Radif Index"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 13.5.sp,
                                    color = if (isRadifTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (activeTab == 0) {
                val isDarkCard = MaterialTheme.colorScheme.background.luminance() < 0.35f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDarkCard) 0.78f else 0.90f),
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDarkCard) 0.22f else 0.90f),
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                                OutlinedTextField(
                                    value = localQuery,
                                    onValueChange = {
                                        localQuery = it
                                        onQueryChange(it)
                                    },
                                    placeholder = {
                                        Text(
                                            text = uiText(
                                                "کوئی لفظ، مصرع یا رومن اردو لکھیے...",
                                                "Search any word, verse, or Roman Urdu..."
                                            ),
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 14.sp,
                                                lineHeight = 24.sp
                                            )
                                        )
                                    },
                                    textStyle = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 17.sp,
                                        lineHeight = 30.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    leadingIcon = {
                                        Icon3D(
                                            imageVector = KalamIcons.Talash,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            size = 20.dp
                                        )
                                    },
                                    trailingIcon = {
                                        if (localQuery.isNotEmpty()) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .pressScale3D(onClick = {
                                                        localQuery = ""
                                                        onQueryChange("")
                                                    })
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("search_clear_button")
                                            ) {
                                                Icon3D(
                                                    imageVector = KalamIcons.ClearCross,
                                                    contentDescription = uiText("تلاش صاف کریں", "Clear search"),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    size = 18.dp
                                                )
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            if (localQuery.isNotBlank()) {
                                                onSubmitSearch(localQuery)
                                            }
                                        }
                                    ),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("search_input_field")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Books filter dropdown
                                    Box(modifier = Modifier.weight(1f)) {
                                        Surface3D(
                                            onClick = { bookMenuExpanded = true },
                                            shape = RoundedCornerShape(12.dp),
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                                            elevation = 2.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("search_book_dropdown")
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = bookFilter ?: uiText("تمام کتابیں", "All Books"),
                                                    style = TextStyle(
                                                        fontFamily = activeFont,
                                                        fontSize = 13.sp,
                                                        lineHeight = 22.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon3D(
                                                    imageVector = KalamIcons.ChevronDownArc,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    size = 17.dp
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = bookMenuExpanded,
                                            onDismissRequest = { bookMenuExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = uiText("تمام کتابیں", "All Books"),
                                                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                                                    )
                                                },
                                                onClick = {
                                                    onBookFilterChange(null)
                                                    bookMenuExpanded = false
                                                }
                                            )
                                            allBooks.forEach { book ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = book,
                                                            style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                                                        )
                                                    },
                                                    onClick = {
                                                        onBookFilterChange(book)
                                                        bookMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Language filter dropdown
                                    Box(modifier = Modifier.weight(0.85f)) {
                                        Surface3D(
                                            onClick = { languageMenuExpanded = true },
                                            shape = RoundedCornerShape(12.dp),
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                                            elevation = 2.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("search_language_dropdown")
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = if (isEnglish) {
                                                        languageFilter?.titleEnglish ?: "All Languages"
                                                    } else {
                                                        languageFilter?.titleUrdu ?: "تمام زبانیں"
                                                    },
                                                    style = TextStyle(
                                                        fontFamily = activeFont,
                                                        fontSize = 13.sp,
                                                        lineHeight = 22.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon3D(
                                                    imageVector = KalamIcons.ChevronDownArc,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    size = 17.dp
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = languageMenuExpanded,
                                            onDismissRequest = { languageMenuExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = uiText("تمام زبانیں", "All Languages"),
                                                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                                                    )
                                                },
                                                onClick = {
                                                    onLanguageFilterChange(null)
                                                    languageMenuExpanded = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = uiText("اردو کلام", "Urdu Kalam"),
                                                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                                                    )
                                                },
                                                onClick = {
                                                    onLanguageFilterChange(KalamLanguage.URDU)
                                                    languageMenuExpanded = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = uiText("فارسی کلام", "Persian Kalam"),
                                                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                                                    )
                                                },
                                                onClick = {
                                                    onLanguageFilterChange(KalamLanguage.PERSIAN)
                                                    languageMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                // Recent Search Chips
                                if (recentSearches.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = uiText("حالیہ تلاش", "Recent Searches"),
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        TextButton(
                                            onClick = onClearRecentSearches,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                            modifier = Modifier.testTag("clear_recent_searches_btn")
                                        ) {
                                            Text(
                                                text = uiText("سب صاف کریں", "Clear All"),
                                                style = TextStyle(fontFamily = activeFont, fontSize = 11.5.sp)
                                            )
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                    ) {
                                        recentSearches.forEach { recent ->
                                            Surface3D(
                                                onClick = {
                                                    localQuery = recent
                                                    onQueryChange(recent)
                                                    onSubmitSearch(recent)
                                                },
                                                shape = RoundedCornerShape(50),
                                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                                elevation = 1.dp,
                                                modifier = Modifier.testTag("recent_search_chip_${recent.hashCode()}")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = recent,
                                                        style = TextStyle(
                                                            fontFamily = activeFont,
                                                            fontSize = 12.5.sp,
                                                            lineHeight = 20.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        onClick = { onDeleteRecentSearch(recent) },
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier.size(18.dp)
                                                        ) {
                                                            Icon3D(
                                                                imageVector = KalamIcons.ClearCross,
                                                                contentDescription = uiText("حذف کریں", "Delete"),
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                size = 11.dp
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

                if (!hasActiveQueryOrFilter) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon3D(
                                imageVector = KalamIcons.Talash,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = uiText("کوئی لفظ یا مصرع تلاش کریں", "Search any word or verse"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiText(
                                    "اعراب کے بغیر، کثیرالفاظ اور رومن اردو میں بھی تلاش دستیاب ہے",
                                    "Supports multi-word queries, diacritic-free Urdu, and Roman Urdu"
                                ),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 13.5.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (effectiveResults.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon3D(
                                imageVector = KalamIcons.EmptySearch,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = uiText(
                                    "کوئی نتیجہ نہیں ملا۔ کوئی دوسرا لفظ تلاش کریں۔",
                                    "No results found. Try a different word or phrase."
                                ),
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
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Text(
                            text = if (isEnglish) {
                                "${effectiveResults.size} results"
                            } else {
                                UrduNumeralFormatter.formatInText(
                                    "${effectiveResults.size} نتائج",
                                    useUrduNumerals
                                )
                            },
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 2.dp)
                        )
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(effectiveResults, key = { it.poem.id }) { searchResult ->
                            val poem = searchResult.poem
                            SearchResultSnippetCard(
                                searchResult = searchResult,
                                query = localQuery,
                                isBookmarked = favoritePoemIds.contains(poem.id),
                                hasSharh = poem.id in poemIdsWithSharh,
                                onClick = {
                                    if (localQuery.isNotBlank()) {
                                        onSubmitSearch(localQuery)
                                    }
                                    onOpenPoem(poem.id)
                                },
                                onToggleBookmark = { onToggleFavoritePoem(poem.id) }
                            )
                        }
                    }
                }
            } else {
                // Alphabetical Radif / First-Line Index ("ردیف کے مطابق فہرست")
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            FilterChip(
                                selected = selectedRadifLetter == null,
                                onClick = { selectedRadifLetter = null },
                                label = {
                                    Text(
                                        text = uiText("تمام حروف", "All Letters"),
                                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                    )
                                }
                            )
                            radifGroups.forEach { group ->
                                FilterChip(
                                    selected = selectedRadifLetter == group.letter,
                                    onClick = {
                                        selectedRadifLetter = if (selectedRadifLetter == group.letter) {
                                            null
                                        } else {
                                            group.letter
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = UrduNumeralFormatter.formatInText(
                                                "${group.letter} (${group.entries.size})",
                                                useUrduNumerals
                                            ),
                                            style = TextStyle(
                                                fontFamily = LocalUrduFontSettings.current.fontFamily,
                                                fontSize = 13.sp
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("radif_letter_${group.letter}")
                                )
                            }
                        }

                        val visibleGroups = if (selectedRadifLetter == null) {
                            radifGroups
                        } else {
                            radifGroups.filter { it.letter == selectedRadifLetter }
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            visibleGroups.forEach { group ->
                                item(key = "radif_hdr_${group.letter}") {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                                    ) {
                                        Icon3D(
                                            imageVector = KalamIcons.RadifIndex,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            metallicGold = true,
                                            size = 18.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        UrduText(
                                            text = UrduNumeralFormatter.formatInText(
                                                "حرفِ ${group.letter} (${group.entries.size})",
                                                useUrduNumerals
                                            ),
                                            baseFontSize = 17.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                items(
                                    items = group.entries,
                                    key = { (_, poem) -> "radif_${group.letter}_${poem.id}" }
                                ) { (firstLine, poem) ->
                                    Surface3D(
                                        onClick = { onOpenPoem(poem.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                        elevation = 1.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            UrduText(
                                                text = firstLine,
                                                baseFontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (isEnglish) {
                                                    "${poem.titleEnglish.ifBlank { poem.titleUrdu }} • ${poem.bookEnglish}"
                                                } else {
                                                    "${poem.titleUrdu} • ${poem.bookUrdu}"
                                                },
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 12.sp,
                                                    lineHeight = 20.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(12.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultSnippetCard(
    searchResult: PoemSearchResult,
    query: String,
    isBookmarked: Boolean,
    hasSharh: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val activeFont = LocalUrduFontSettings.current.fontFamily
    val poem = searchResult.poem
    val snippet = searchResult.snippetUrdu.ifBlank {
        poem.verses.firstOrNull()?.originalLines?.firstOrNull().orEmpty()
    }
    val highlightColor = MaterialTheme.colorScheme.primary
    val highlightBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)

    val highlightedSnippet = remember(snippet, query, highlightColor, highlightBg) {
        buildHighlightedSnippet(
            snippet = snippet,
            query = query,
            highlightFg = highlightColor,
            highlightBg = highlightBg
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        PoemSummaryCard(
            poem = poem,
            isBookmarked = isBookmarked,
            hasSharh = hasSharh,
            onClick = onClick,
            onToggleBookmark = onToggleBookmark
        )
        if (query.isNotBlank() && snippet.isNotBlank()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (searchResult.matchedFieldUrdu.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                            ) {
                                Text(
                                    text = searchResult.matchedFieldUrdu,
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = highlightedSnippet,
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 13.5.sp,
                                lineHeight = 23.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun buildHighlightedSnippet(
    snippet: String,
    query: String,
    highlightFg: Color,
    highlightBg: Color
): AnnotatedString {
    val cleanQuery = query.trim()
    if (cleanQuery.isBlank() || snippet.isBlank()) return AnnotatedString(snippet)

    val normTokens = UrduTextNormalizer.normalize(cleanQuery)
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
    val rawTokens = cleanQuery.split(Regex("\\s+")).filter { it.isNotBlank() }

    return buildAnnotatedString {
        append(snippet)
        val spanRanges = mutableListOf<IntRange>()

        // Match raw tokens case-insensitively first (covers English & direct Urdu)
        for (tok in rawTokens) {
            var start = 0
            while (start < snippet.length) {
                val idx = snippet.indexOf(tok, startIndex = start, ignoreCase = true)
                if (idx < 0) break
                spanRanges.add(idx until (idx + tok.length))
                start = idx + tok.length
            }
        }

        // Also match word tokens via normalization (covers diacritics & Arabic/Urdu letter variants)
        if (spanRanges.isEmpty() && normTokens.isNotEmpty()) {
            val wordRegex = Regex("\\S+")
            for (match in wordRegex.findAll(snippet)) {
                val normWord = UrduTextNormalizer.normalize(match.value)
                if (normTokens.any { tok -> normWord.contains(tok) }) {
                    spanRanges.add(match.range)
                }
            }
        }

        for (range in spanRanges) {
            addStyle(
                style = SpanStyle(
                    color = highlightFg,
                    background = highlightBg,
                    fontWeight = FontWeight.SemiBold
                ),
                start = range.first.coerceAtLeast(0),
                end = (range.last + 1).coerceAtMost(snippet.length)
            )
        }
    }
}
