package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.KalamCategory
import com.example.model.KalamLanguage
import com.example.model.Poem
import com.example.ui.components.Icon3D
import com.example.ui.components.Kalam3DBookSpineBadge
import com.example.ui.components.KalamIcons
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.UrduNumeralFormatter
import com.example.util.UrduTextNormalizer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun KalamListScreen(
    language: KalamLanguage,
    books: List<String>,
    selectedBook: String?,
    poems: List<Poem>,
    selectedCategory: KalamCategory?,
    favoritePoemIds: Set<String>,
    onSelectBook: (String?) -> Unit,
    onSelectCategory: (KalamCategory?) -> Unit,
    onOpenPoem: (String) -> Unit,
    onToggleFavoritePoem: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    poemIdsWithSharh: Set<String> = emptySet(),
    useUrduNumerals: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    var quickFilter by remember { mutableStateOf("") }
    var onlyWithSharh by remember { mutableStateOf(false) }

    val displayedPoems = remember(poems, quickFilter, onlyWithSharh, poemIdsWithSharh) {
        val q = quickFilter.trim()
        val qNorm = UrduTextNormalizer.normalize(q)
        poems.filter { poem ->
            if (onlyWithSharh && poem.id !in poemIdsWithSharh) return@filter false
            if (q.isEmpty()) return@filter true
            poem.titleUrdu.contains(q, ignoreCase = true) ||
                UrduTextNormalizer.normalize(poem.titleUrdu).contains(qNorm) ||
                poem.titleEnglish.contains(q, ignoreCase = true) ||
                poem.verses.any { v ->
                    v.originalLines.any {
                        it.contains(q, ignoreCase = true) ||
                            (qNorm.isNotEmpty() && UrduTextNormalizer.normalize(it).contains(qNorm))
                    }
                }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
            // Liquid Glass Section Header Banner
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.88f),
                border = BorderStroke(
                    0.9.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDark) 0.16f else 0.85f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val headerTitle = if (selectedBook != null) {
                                    if (isEnglish) bookTitleEnglishFor(selectedBook) else selectedBook
                                } else {
                                    if (isEnglish) language.titleEnglish else language.titleUrdu
                                }
                                Text(
                                    text = headerTitle,
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = if (isEnglish) 23.sp else 24.sp,
                                        lineHeight = if (isEnglish) 32.sp else 40.sp,
                                        fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Text(
                                    text = if (isEnglish) {
                                        if (language == KalamLanguage.URDU) {
                                            "${displayedPoems.size} Urdu Poems & Ghazals"
                                        } else {
                                            "${displayedPoems.size} Persian Works"
                                        }
                                    } else {
                                        UrduNumeralFormatter.formatInText(
                                            if (language == KalamLanguage.URDU) {
                                                "${displayedPoems.size} نظمیں و غزلیں"
                                            } else {
                                                "${displayedPoems.size} فارسی کلام"
                                            },
                                            useUrduNumerals
                                        )
                                    },
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 13.sp,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            if (onBack != null) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .pressScale3D(onClick = onBack)
                                        .minimumInteractiveComponentSize()
                                        .testTag("kalam_list_back")
                                ) {
                                    Icon3D(
                                        imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                                        contentDescription = uiText("واپس", "Back"),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        size = 20.dp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = quickFilter,
                            onValueChange = { quickFilter = it },
                            placeholder = {
                                Text(
                                    text = uiText("نظم یا مصرع تلاش کریں...", "Filter by title or line..."),
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 13.sp,
                                        lineHeight = 24.sp
                                    )
                                )
                            },
                            textStyle = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 15.sp,
                                lineHeight = 28.sp
                            ),
                            leadingIcon = {
                                Icon3D(
                                    imageVector = KalamIcons.Talash,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 18.dp
                                )
                            },
                            trailingIcon = {
                                if (quickFilter.isNotEmpty()) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .pressScale3D(onClick = { quickFilter = "" })
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Icon3D(
                                            imageVector = KalamIcons.ClearCross,
                                            contentDescription = uiText("صاف کریں", "Clear"),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            size = 16.dp
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kalam_list_filter_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Book Filter Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = selectedBook == null,
                                onClick = { onSelectBook(null) },
                                label = {
                                    Text(
                                        text = uiText("سب کتابیں", "All Books"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 13.sp,
                                            lineHeight = 24.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("book_filter_all_${language.name}")
                            )
                            books.forEach { book ->
                                FilterChip(
                                    selected = selectedBook == book,
                                    onClick = {
                                        onSelectBook(if (selectedBook == book) null else book)
                                    },
                                    label = {
                                        Text(
                                            text = if (isEnglish) bookTitleEnglishFor(book) else book,
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 13.sp,
                                                lineHeight = 24.sp
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("book_filter_${book.hashCode()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Category + "With Sharh" Filter Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = onlyWithSharh,
                                onClick = { onlyWithSharh = !onlyWithSharh },
                                label = {
                                    Text(
                                        text = uiText("شرح کے ساتھ", "With Commentary"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 12.sp,
                                            lineHeight = 22.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("filter_with_sharh_${language.name}")
                            )
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { onSelectCategory(null) },
                                label = {
                                    Text(
                                        text = uiText("سب موضوعات", "All Themes"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 12.sp,
                                            lineHeight = 22.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("filter_all_${language.name}")
                            )
                            KalamCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        onSelectCategory(if (selectedCategory == category) null else category)
                                    },
                                    label = {
                                        Text(
                                            text = if (isEnglish) category.titleEnglish else category.titleUrdu,
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 12.sp,
                                                lineHeight = 22.sp
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("filter_${category.name}_${language.name}")
                                )
                            }
                        }
                    }
                }
            }

            if (displayedPoems.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon3D(
                            imageVector = KalamIcons.UrduDiwan,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 48.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiText(
                                "اس انتخاب میں فی الحال کوئی کلام موجود نہیں",
                                "No poems match the current selection."
                            ),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 17.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayedPoems, key = { it.id }) { poem ->
                        PoemSummaryCard(
                            poem = poem,
                            isBookmarked = favoritePoemIds.contains(poem.id),
                            showBookBadge = selectedBook == null,
                            hasSharh = poem.id in poemIdsWithSharh,
                            onClick = { onOpenPoem(poem.id) },
                            onToggleBookmark = { onToggleFavoritePoem(poem.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PoemSummaryCard(
    poem: Poem,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    showBookBadge: Boolean = true,
    hasSharh: Boolean = false
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val bookmarkPop by animateFloatAsState(
        targetValue = if (isBookmarked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "poem_card_bookmark_pop"
    )

    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
        elevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("poem_card_${poem.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .pressScale3D(onClick = onToggleBookmark)
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = bookmarkPop
                            scaleY = bookmarkPop
                        }
                        .testTag("bookmark_poem_${poem.id}")
                ) {
                    Icon3D(
                        imageVector = if (isBookmarked) KalamIcons.ShamsaBookmarkFilled else KalamIcons.ShamsaBookmark,
                        contentDescription = if (isBookmarked) {
                            uiText("پسندیدہ سے ہٹائیں", "Remove from favorites")
                        } else {
                            uiText("پسندیدہ میں شامل کریں", "Add to favorites")
                        },
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        metallicGold = isBookmarked,
                        size = 21.dp
                    )
                }

                if (showBookBadge) {
                    Kalam3DBookSpineBadge(
                        bookTitleUrdu = if (isEnglish && poem.bookEnglish.isNotBlank()) poem.bookEnglish else poem.bookUrdu
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Text(
                        text = if (isEnglish && poem.titleEnglish.isNotBlank()) poem.titleEnglish else poem.titleUrdu,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 20.sp else 20.sp,
                            lineHeight = if (isEnglish) 28.sp else 36.sp,
                            fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    poem.verses.firstOrNull()?.originalLines?.firstOrNull()?.let { firstLine ->
                        UrduText(
                            text = "$firstLine …",
                            baseFontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isEnglish) poem.category.titleEnglish else poem.category.titleUrdu,
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 12.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        if (hasSharh) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                            ) {
                                Text(
                                    text = uiText("شرح دستیاب", "Commentary"),
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 10.5.sp,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Icon3D(
                        imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.ChevronLeftArc,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 18.dp
                    )
                }
            }
        }
    }
}

private fun bookTitleEnglishFor(bookUrdu: String): String = when (bookUrdu.trim()) {
    "بانگِ درا" -> "Bang-e-Dra"
    "بالِ جبریل" -> "Bal-e-Jibril"
    "ضربِ کلیم" -> "Zarb-e-Kalim"
    "ارمغانِ حجاز (اردو)" -> "Armaghan-e-Hijaz (Urdu)"
    "ارمغانِ حجاز (فارسی)" -> "Armaghan-e-Hijaz (Persian)"
    "اسرارِ خودی" -> "Asrar-e-Khudi"
    "رموزِ بے خودی" -> "Rumuz-e-Bekhudi"
    "پیامِ مشرق" -> "Payam-e-Mashriq"
    "زبورِ عجم" -> "Zabur-e-Ajam"
    "جاوید نامہ" -> "Javid Nama"
    "پس چہ باید کرد" -> "Pas Cheh Bayad Kard"
    else -> bookUrdu
}
