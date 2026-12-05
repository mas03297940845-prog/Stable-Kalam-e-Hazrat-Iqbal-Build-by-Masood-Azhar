package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.BiographyCatalog
import com.example.model.AppLanguage
import com.example.model.BioConfidence
import com.example.model.BioTheme
import com.example.model.BiographyEvent
import com.example.model.BiographySection
import com.example.model.bookTitleEnglishFor
import com.example.ui.components.Icon3D
import com.example.ui.components.Kalam3DThuluthMedallion
import com.example.ui.components.KalamIcons
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.EmeraldPearl
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.PlumSilk
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import kotlinx.coroutines.launch

private enum class BiographySubTab(
    val id: String,
    val titleUrdu: String,
    val titleEnglish: String
) {
    TIMELINE("timeline", "ابواب و خطِ وقت", "Chapters & Timeline"),
    MAP("map", "نقشہِ سفر", "Journey Atlas"),
    PEOPLE("people", "شخصیات", "Figures"),
    WORKS("works", "تصانیف", "Works")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BiographyScreen(
    sections: List<BiographySection>,
    initialSectionId: String? = null,
    onOpenBook: (String) -> Unit = {},
    onOpenPoem: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val currentUiFont = uiFontFamily()
    val currentUiDir = uiLayoutDirection()
    var showBilingualBio by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(BiographySubTab.TIMELINE) }
    var selectedTheme by remember { mutableStateOf<BioTheme?>(null) }
    var expandedId by remember(initialSectionId) {
        mutableStateOf(initialSectionId ?: sections.firstOrNull()?.id)
    }

    val filteredSections = remember(sections, selectedTheme) {
        if (selectedTheme == null) sections else sections.filter { selectedTheme in it.themes }
    }

    val jumpToSectionInTimeline: (String) -> Unit = { sectionId ->
        selectedTheme = null
        expandedId = sectionId
        activeTab = BiographySubTab.TIMELINE
        val idx = sections.indexOfFirst { it.id == sectionId }
        if (idx >= 0) {
            scope.launch {
                listState.animateScrollToItem(idx + 2)
            }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            // Compact Top Segmented Bar + Bilingual Toggle
            CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        BiographySubTab.entries.forEach { tab ->
                            FilterChip(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                label = {
                                    Text(
                                        text = if (isEnglish) tab.titleEnglish else tab.titleUrdu,
                                        style = TextStyle(
                                            fontFamily = currentUiFont,
                                            fontSize = if (isEnglish) 13.5.sp else 13.sp,
                                            lineHeight = if (isEnglish) 18.sp else 22.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("bio_tab_${tab.id}")
                            )
                        }
                        FilterChip(
                            selected = showBilingualBio,
                            onClick = { showBilingualBio = !showBilingualBio },
                            leadingIcon = {
                                Icon3D(
                                    imageVector = KalamIcons.TarjumaScroll,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 15.dp
                                )
                            },
                            label = {
                                Text(
                                    text = if (isEnglish) "Urdu Text" else "انگریزی",
                                    style = TextStyle(
                                        fontFamily = if (isEnglish) CormorantGaramondFontFamily else activeUrduFont,
                                        fontSize = 12.5.sp
                                    )
                                )
                            },
                            modifier = Modifier.testTag("bio_toggle_english")
                        )
                    }
                }
            }

            when (activeTab) {
                BiographySubTab.MAP -> {
                    BiographyMapTab(
                        places = BiographyCatalog.places,
                        showEnglishBio = showBilingualBio,
                        onJumpToSection = jumpToSectionInTimeline,
                        onOpenPoem = onOpenPoem,
                        modifier = Modifier.weight(1f)
                    )
                }
                BiographySubTab.PEOPLE -> {
                    BiographyPeopleTab(
                        people = BiographyCatalog.people,
                        showEnglishBio = showBilingualBio,
                        onJumpToSection = jumpToSectionInTimeline,
                        modifier = Modifier.weight(1f)
                    )
                }
                BiographySubTab.WORKS -> {
                    BiographyWorksTab(
                        works = BiographyCatalog.works,
                        showEnglishBio = showBilingualBio,
                        onOpenBook = onOpenBook,
                        onOpenPoem = onOpenPoem,
                        modifier = Modifier.weight(1f)
                    )
                }
                BiographySubTab.TIMELINE -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("bio_timeline_list")
                    ) {
                        // Liquid Glass Pine-Carbon Hero
                        item {
                            BiographyHeroCard(sectionCount = sections.size)
                        }

                        // Year Ruler + Theme Filter Bar
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                    ) {
                                        FilterChip(
                                            selected = selectedTheme == null,
                                            onClick = { selectedTheme = null },
                                            label = {
                                                Text(
                                                    text = if (isEnglish) "All Chapters (${sections.size})" else "تمام ابواب (${sections.size})",
                                                    style = TextStyle(fontFamily = currentUiFont, fontSize = 12.sp)
                                                )
                                            },
                                            modifier = Modifier.testTag("bio_theme_all")
                                        )
                                        BioTheme.entries.forEach { theme ->
                                            FilterChip(
                                                selected = selectedTheme == theme,
                                                onClick = {
                                                    selectedTheme = if (selectedTheme == theme) null else theme
                                                },
                                                label = {
                                                    Text(
                                                        text = if (isEnglish) theme.labelEnglish else theme.labelUrdu,
                                                        style = TextStyle(fontFamily = currentUiFont, fontSize = 12.sp)
                                                    )
                                                },
                                                modifier = Modifier.testTag("bio_theme_${theme.id}")
                                            )
                                        }
                                    }

                                    // Vertical/Horizontal Year Ruler Pills
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                    ) {
                                        filteredSections.forEachIndexed { idx, section ->
                                            FilterChip(
                                                selected = expandedId == section.id,
                                                onClick = {
                                                    expandedId = section.id
                                                    scope.launch {
                                                        listState.animateScrollToItem(idx + 2)
                                                    }
                                                },
                                                label = {
                                                    Text(
                                                        text = if (isEnglish) {
                                                            "${section.order}. ${section.titleEnglish.substringBefore(" (")}"
                                                        } else {
                                                            "${section.order}. ${section.titleUrdu.substringBefore(" (").substringBefore(":")}"
                                                        },
                                                        style = TextStyle(
                                                            fontFamily = currentUiFont,
                                                            fontSize = 12.sp,
                                                            lineHeight = if (isEnglish) 16.sp else 20.sp
                                                        ),
                                                        maxLines = 1
                                                    )
                                                },
                                                modifier = Modifier.testTag("bio_pill_${section.id}")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Source-Cited Chapters with Vertical Timeline Spine
                        itemsIndexed(filteredSections, key = { _, item -> item.id }) { idx, section ->
                            val isExpanded = expandedId == section.id
                            val chapterEvents = remember(section.id) {
                                BiographyCatalog.eventsForSection(section.id)
                            }
                            BiographyTimelineChapterCard(
                                section = section,
                                chapterEvents = chapterEvents,
                                isExpanded = isExpanded,
                                isLast = idx == filteredSections.lastIndex,
                                showBilingualBio = showBilingualBio,
                                onToggleExpand = {
                                    expandedId = if (isExpanded) null else section.id
                                },
                                onOpenBook = onOpenBook,
                                onOpenPoem = onOpenPoem
                            )
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BiographyHeroCard(sectionCount: Int) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    Surface(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(
            1.1.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.34f),
                    EmeraldMist.copy(alpha = 0.30f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = EmeraldMist.copy(alpha = 0.11f),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.15f, size.height * 0.25f)
                )
                drawCircle(
                    color = PlumSilk.copy(alpha = 0.09f),
                    radius = size.minDimension * 0.48f,
                    center = Offset(size.width * 0.85f, size.height * 0.8f)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Kalam3DThuluthMedallion(size = 68.dp, isRoundedSquare = true)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon3D(
                        imageVector = KalamIcons.VerifiedSeal,
                        contentDescription = null,
                        tint = EmeraldPearl,
                        size = 15.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEnglish) {
                            "1877 – 1938 • $sectionCount Source-Cited Chapters"
                        } else {
                            "۱۸۷۷ء تا ۱۹۳۸ء • $sectionCount مستند ابواب"
                        },
                        style = TextStyle(
                            fontFamily = uiFont,
                            fontSize = 12.sp,
                            lineHeight = if (isEnglish) 18.sp else 22.sp,
                            color = EmeraldPearl
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                CompositionLocalProvider(LocalLayoutDirection provides uiLayoutDirection()) {
                    Text(
                        text = if (isEnglish) {
                            "Biography of Allama Sir Muhammad Iqbal"
                        } else {
                            "سوانحِ حیاتِ علامہ سر محمد اقبالؒ"
                        },
                        style = TextStyle(
                            fontFamily = uiFont,
                            fontSize = if (isEnglish) 21.sp else 22.sp,
                            lineHeight = if (isEnglish) 28.sp else 40.sp,
                            color = Color(0xFFF4F7F6)
                        ),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isEnglish) {
                            "Chronological timeline, travel atlas, historical figures & complete works"
                        } else {
                            "ماخذ پر مبنی خطِ وقت، اسفار کا نقشہ، شخصیات اور تصانیف"
                        },
                        style = TextStyle(
                            fontFamily = uiFont,
                            fontSize = 13.sp,
                            lineHeight = if (isEnglish) 19.sp else 23.sp,
                            color = EmeraldPearl.copy(alpha = 0.85f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BiographyTimelineChapterCard(
    section: BiographySection,
    chapterEvents: List<BiographyEvent>,
    isExpanded: Boolean,
    isLast: Boolean,
    showBilingualBio: Boolean,
    onToggleExpand: () -> Unit,
    onOpenBook: (String) -> Unit,
    onOpenPoem: (String) -> Unit
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val uiDir = uiLayoutDirection()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val chevronRotate by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f),
        label = "bio_chevron_${section.id}"
    )

    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Vertical Timeline Indicator Node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(34.dp)
                .padding(top = 14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                modifier = Modifier.size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${section.order}",
                        style = TextStyle(
                            fontFamily = CormorantGaramondFontFamily,
                            fontSize = 11.5.sp,
                            color = if (isExpanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .width(2.dp)
                        .height(if (isExpanded) 120.dp else 44.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.90f),
            tonalElevation = if (isExpanded) 2.dp else 1.dp,
            border = BorderStroke(
                width = if (isExpanded) 1.3.dp else 0.9.dp,
                color = if (isExpanded) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.60f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                }
            ),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .pressScale3D(onClick = onToggleExpand)
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("bio_section_${section.id}")
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEnglish) section.period.substringAfter("| ").trim() else section.period,
                                    style = TextStyle(
                                        fontFamily = uiFont,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                )
                                if (section.needsReview) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = if (isEnglish) "Needs Review" else "زیرِ نظرِ محقّق",
                                            style = TextStyle(
                                                fontFamily = uiFont,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (isEnglish) {
                                Text(
                                    text = "${section.order}. ${section.titleEnglish}",
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 18.sp,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                UrduText(
                                    text = section.titleUrdu,
                                    baseFontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                UrduText(
                                    text = "${section.order}. ${section.titleUrdu}",
                                    baseFontSize = 17.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = section.titleEnglish,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.graphicsLayer { rotationZ = chevronRotate }) {
                            Icon3D(
                                imageVector = KalamIcons.ChevronDownArc,
                                contentDescription = uiText(
                                    if (isExpanded) "باب بند کریں" else "باب کھولیں",
                                    if (isExpanded) "Collapse chapter" else "Expand chapter"
                                ),
                                tint = MaterialTheme.colorScheme.primary,
                                size = 20.dp
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(spring(dampingRatio = 0.88f, stiffness = 380f)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Key Highlights
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            section.highlights.forEach { hl ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (isEnglish) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                            ) {
                                                Text(
                                                    text = hl.detailEnglish,
                                                    style = TextStyle(
                                                        fontFamily = CormorantGaramondFontFamily,
                                                        fontSize = 14.sp,
                                                        lineHeight = 19.sp,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                )
                                                if (showBilingualBio) {
                                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                        Text(
                                                            text = "${hl.labelUrdu}: ${hl.valueUrdu}",
                                                            style = TextStyle(
                                                                fontFamily = activeUrduFont,
                                                                fontSize = 11.5.sp,
                                                                lineHeight = 20.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            ),
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = hl.detailEnglish,
                                                style = TextStyle(
                                                    fontFamily = CormorantGaramondFontFamily,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = "${hl.labelUrdu}: ${hl.valueUrdu}",
                                                    style = TextStyle(
                                                        fontFamily = activeUrduFont,
                                                        fontSize = 12.5.sp,
                                                        lineHeight = 23.sp,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    ),
                                                    textAlign = TextAlign.End
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Narrative Paragraphs with Source Citation Line
                        if (isEnglish) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = section.bodyEnglish,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Sources: ${section.sources.joinToString(" • ") { it.bookTitleEnglish }}",
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                            AnimatedVisibility(visible = showBilingualBio) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    UrduText(
                                        text = section.bodyUrdu,
                                        baseFontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        } else {
                            UrduText(
                                text = section.bodyUrdu,
                                baseFontSize = 15.5.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "ماخذ: ${section.sources.joinToString(" • ") { it.bookTitleUrdu }}",
                                    style = TextStyle(
                                        fontFamily = activeUrduFont,
                                        fontSize = 11.5.sp,
                                        lineHeight = 20.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                            AnimatedVisibility(visible = showBilingualBio) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = section.bodyEnglish,
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 16.sp,
                                            lineHeight = 23.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }

                        // Structured Events inside Chapter
                        if (chapterEvents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                                Text(
                                    text = if (isEnglish) "Key Events & Dates" else "اہم واقعات و تواریخ",
                                    style = TextStyle(
                                        fontFamily = uiFont,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    chapterEvents.forEach { ev ->
                                        BiographyEventCard(
                                            event = ev,
                                            showBilingualBio = showBilingualBio,
                                            onOpenPoem = onOpenPoem
                                        )
                                    }
                                }
                            }
                        }

                        // Linked Poems Directly from Section
                        if (section.linkedPoemIds.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    section.linkedPoemIds.forEachIndexed { i, pid ->
                                        AssistChip(
                                            onClick = { onOpenPoem(pid) },
                                            label = {
                                                Text(
                                                    text = if (isEnglish) "Related Poem ${i + 1}" else "متعلقہ نظم/شعر ${i + 1}",
                                                    style = TextStyle(fontFamily = uiFont, fontSize = 12.sp)
                                                )
                                            },
                                            modifier = Modifier.testTag("bio_poem_chip_$pid")
                                        )
                                    }
                                }
                            }
                        }

                        section.linkedBookUrdu?.let { bookName ->
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onOpenBook(bookName) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bio_open_book_${section.id}")
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                                    Text(
                                        text = if (isEnglish) {
                                            "Read ${bookTitleEnglishFor(bookName)} →"
                                        } else {
                                            "$bookName کا مطالعہ کریں ←"
                                        },
                                        style = TextStyle(
                                            fontFamily = uiFont,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.primary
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BiographyEventCard(
    event: BiographyEvent,
    showBilingualBio: Boolean,
    onOpenPoem: (String) -> Unit
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val people = remember(event.peopleIds) { BiographyCatalog.peopleForIds(event.peopleIds) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
        border = BorderStroke(
            0.8.dp,
            if (event.confidence == BioConfidence.DISPUTED) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bio_event_${event.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isEnglish) {
                        "${event.dateLabelEnglish} • ${event.placeEnglish}"
                    } else {
                        "${event.dateLabelUrdu} • ${event.placeUrdu}"
                    },
                    style = TextStyle(
                        fontFamily = uiFont,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = if (isEnglish) {
                            "${event.datePrecision.labelEnglish} • ${event.confidence.labelEnglish}"
                        } else {
                            "${event.datePrecision.labelUrdu} • ${event.confidence.labelUrdu}"
                        },
                        style = TextStyle(
                            fontFamily = uiFont,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (isEnglish) {
                Text(
                    text = event.summaryEnglish,
                    style = TextStyle(
                        fontFamily = CormorantGaramondFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                if (showBilingualBio) {
                    UrduText(
                        text = event.summaryUrdu,
                        baseFontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                UrduText(
                    text = event.summaryUrdu,
                    baseFontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (showBilingualBio) {
                    Text(
                        text = "${event.dateLabelEnglish} (${event.placeEnglish}) — ${event.summaryEnglish}",
                        style = TextStyle(
                            fontFamily = CormorantGaramondFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            val noteText = if (isEnglish) event.disputedNoteEnglish else event.disputedNoteUrdu
            noteText?.let { variantNote ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEnglish) "Archival Note: $variantNote" else "نوٹ (اختلافی یا زیرِ تصدیق روایت): $variantNote",
                        style = TextStyle(
                            fontFamily = uiFont,
                            fontSize = if (isEnglish) 12.sp else 11.5.sp,
                            lineHeight = if (isEnglish) 17.sp else 20.sp,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            if (people.isNotEmpty()) {
                Text(
                    text = if (isEnglish) {
                        "Related Figures: ${people.joinToString(", ") { it.nameEnglish }}"
                    } else {
                        "متعلقہ شخصیات: ${people.joinToString("، ") { it.nameUrdu }}"
                    },
                    style = TextStyle(
                        fontFamily = uiFont,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                )
            }

            Text(
                text = if (isEnglish) {
                    "Sources: ${event.sources.joinToString(" • ") { it.bookTitleEnglish }}"
                } else {
                    "ماخذ: ${event.sources.joinToString(" • ") { it.bookTitleUrdu }}"
                },
                style = TextStyle(
                    fontFamily = uiFont,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            if (event.linkedPoemIds.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    event.linkedPoemIds.forEachIndexed { idx, pid ->
                        AssistChip(
                            onClick = { onOpenPoem(pid) },
                            label = {
                                Text(
                                    text = if (isEnglish) "Related Verse ${idx + 1}" else "متعلقہ کلام ${idx + 1}",
                                    style = TextStyle(fontFamily = uiFont, fontSize = 11.5.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
