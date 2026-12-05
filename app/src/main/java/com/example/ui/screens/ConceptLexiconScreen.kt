package com.example.ui.screens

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.IqbalConceptEntry
import com.example.model.Poem
import com.example.model.Verse
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConceptLexiconScreen(
    concepts: List<IqbalConceptEntry>,
    onLookupCouplet: (String) -> Pair<Verse, Poem>?,
    onOpenPoem: (String) -> Unit,
    onBack: () -> Unit,
    initialConceptId: String? = null,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val urduFont = LocalUrduFontSettings.current.fontFamily
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    androidx.compose.runtime.LaunchedEffect(initialConceptId, concepts) {
        if (!initialConceptId.isNullOrBlank()) {
            val idx = concepts.indexOfFirst { it.id == initialConceptId }
            if (idx >= 0) {
                listState.scrollToItem(idx)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Column {
                            Text(
                                text = uiText("اقبالیاتی اصطلاحات", "Iqbaliat Lexicon"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 19.sp)
                            )
                            Text(
                                text = uiText(
                                    "فلسفۂ اقبال کے بنیادی تصورات",
                                    "Core Concepts of Iqbal's Philosophy"
                                ),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 12.sp else 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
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
                            .testTag("concepts_back_button")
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
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                items(concepts, key = { it.id }) { entry ->
                    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.90f),
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.22f else 0.92f),
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            )
                        ),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("concept_card_${entry.id}")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon3D(
                                        imageVector = KalamIcons.ConceptLamp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 24.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (isEnglish) {
                                            Text(
                                                text = entry.termEnglish,
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 23.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = "${entry.termUrdu} — ${entry.subtitleUrdu}",
                                                    style = TextStyle(
                                                        fontFamily = urduFont,
                                                        fontSize = 14.sp,
                                                        lineHeight = 24.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                )
                                            }
                                        } else {
                                            UrduText(
                                                text = entry.termUrdu,
                                                baseFontSize = 22.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = entry.subtitleUrdu,
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 13.sp,
                                                    lineHeight = 22.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                    }
                                }

                                if (isEnglish) {
                                    Text(
                                        text = entry.overviewEnglish,
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    UrduText(
                                        text = entry.overviewUrdu,
                                        baseFontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        if (isEnglish) {
                                            Text(
                                                text = "Philosophical Perspective:",
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            UrduText(
                                                text = entry.khurramEllahiPerspectiveUrdu,
                                                baseFontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }

                                if (!isEnglish) {
                                    Text(
                                        text = "${entry.termEnglish}: ${entry.overviewEnglish}",
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }

                                val resolvedCouplets = entry.uniqueCoupletIds.mapNotNull { id ->
                                    onLookupCouplet(id)
                                }
                                if (resolvedCouplets.isNotEmpty()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )
                                    Text(
                                        text = uiText(
                                            "منفرد اور کم معروف شواہد (منتخب اشعار)",
                                            "Selected Couplets Illustrating This Concept"
                                        ),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 14.sp else 13.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    )

                                    resolvedCouplets.forEach { (verse, poem) ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp)
                                            ) {
                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        verse.originalLines.forEach { line ->
                                                            UrduText(
                                                                text = line,
                                                                baseFontSize = 18.sp,
                                                                textAlign = TextAlign.Center,
                                                                modifier = Modifier.fillMaxWidth()
                                                            )
                                                        }
                                                    }
                                                }
                                                if (isEnglish && verse.englishTranslation.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            verse.englishTranslation.forEach { enLine ->
                                                                Text(
                                                                    text = enLine,
                                                                    style = TextStyle(
                                                                        fontFamily = activeFont,
                                                                        fontSize = 14.sp,
                                                                        lineHeight = 20.sp,
                                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                        textAlign = TextAlign.Center
                                                                    ),
                                                                    modifier = Modifier.fillMaxWidth()
                                                                )
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    verse.urduTranslation?.takeIf { it.isNotEmpty() }?.let { tr ->
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                                            ) {
                                                                tr.forEach { trLine ->
                                                                    UrduText(
                                                                        text = trLine,
                                                                        baseFontSize = 13.5.sp,
                                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                        textAlign = TextAlign.Center,
                                                                        modifier = Modifier.fillMaxWidth()
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                TextButton(onClick = { onOpenPoem(poem.id) }) {
                                                    Text(
                                                        text = if (isEnglish) {
                                                            "${poem.titleEnglish} • ${poem.bookEnglish} →"
                                                        } else {
                                                            "${poem.titleUrdu} • ${poem.bookUrdu} ←"
                                                        },
                                                        style = TextStyle(
                                                            fontFamily = activeFont,
                                                            fontSize = 12.sp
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
            }
        }
    }
}
