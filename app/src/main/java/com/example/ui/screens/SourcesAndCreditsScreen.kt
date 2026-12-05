package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.BookSharhCoverage
import com.example.model.SourceDataset
import com.example.model.SourcesManifest
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.ui.components.pressScale3D
import com.example.util.UrduNumeralFormatter

/**
 * ماخذ و حقوق (Sources & Credits) screen listing every bundled dataset and future permission-based slot
 * with title, author/compiler, edition, year, licence status, proof note, and reference URL.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesAndCreditsScreen(
    manifest: SourcesManifest,
    useUrduNumerals: Boolean = false,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val glassBg = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.90f)
    val glassBorder = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.22f else 0.90f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f)
        )
    )

    val bundledDatasets = manifest.datasets.filter { it.bundledInApp }
    val pendingDatasets = manifest.datasets.filterNot { it.bundledInApp }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiText("ماخذ و حقوق", "Sources & Credits"),
                        style = TextStyle(fontFamily = activeFont, fontSize = if (isEnglish) 20.sp else 19.sp)
                    )
                },
                navigationIcon = {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .pressScale3D(onClick = onBack)
                            .minimumInteractiveComponentSize()
                            .testTag("sources_back_btn")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 21.dp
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon3D(
                                        imageVector = KalamIcons.VerifiedSeal,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 22.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isEnglish) {
                                            "${manifest.appEnglishName} — Literary & Source Charter"
                                        } else {
                                            "${manifest.appUrduName} — علمی و حقوقی منشور"
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 19.sp else 18.sp,
                                            lineHeight = 30.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                                Text(
                                    text = if (isEnglish) {
                                        "The Urdu and Persian Kulliyat-e-Iqbal corpus is collated from Iqbal Cyber Library and verified printed editions."
                                    } else {
                                        manifest.kulliyatSourceEditionNote
                                    },
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = if (isEnglish) 15.sp else 13.5.sp,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = uiText(
                                        "مکمل طور پر مفت و آف لائن: کوئی اشتہار نہیں، کوئی فیس یا سبسکرپشن نہیں، تمام ڈیٹا صارف کے آلے میں محفوظ رہتا ہے۔",
                                        "100% free & offline: zero ads, no subscriptions, and all personal bookmarks stay strictly on your device."
                                    ),
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = if (isEnglish) 14.sp else 12.5.sp,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }

                item {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Text(
                            text = if (isEnglish) {
                                "Bundled Offline Archives (${bundledDatasets.size})"
                            } else {
                                UrduNumeralFormatter.formatInText(
                                    "ایپ میں شامل مستند ذخائر (${bundledDatasets.size})",
                                    useUrduNumerals
                                )
                            },
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = if (isEnglish) 18.sp else 17.sp,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    }
                }

                items(bundledDatasets, key = { it.id }) { dataset ->
                    SourceDatasetCard(
                        dataset = dataset,
                        glassBg = glassBg,
                        glassBorder = glassBorder,
                        useUrduNumerals = useUrduNumerals,
                        onOpenUrl = { url ->
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    )
                }

                if (pendingDatasets.isNotEmpty()) {
                    item {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Text(
                                text = if (isEnglish) {
                                    "Reference & Upcoming Sources (${pendingDatasets.size})"
                                } else {
                                    UrduNumeralFormatter.formatInText(
                                        "اجازت یافتہ / آئندہ شمولیت کے ماخذ (${pendingDatasets.size})",
                                        useUrduNumerals
                                    )
                                },
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 18.sp else 17.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            )
                        }
                    }

                    items(pendingDatasets, key = { it.id }) { dataset ->
                        SourceDatasetCard(
                            dataset = dataset,
                            glassBg = glassBg,
                            glassBorder = glassBorder,
                            useUrduNumerals = useUrduNumerals,
                            onOpenUrl = { url ->
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourceDatasetCard(
    dataset: SourceDataset,
    glassBg: Color,
    glassBorder: Brush,
    useUrduNumerals: Boolean,
    onOpenUrl: (String) -> Unit
) {
    val activeFont = uiFontFamily()
    val urduFont = LocalUrduFontSettings.current.fontFamily
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val licenceLabel = when (dataset.licence) {
        "public_domain" -> if (isEnglish) "Public Domain" else "عوامی ملکیت (Public Domain)"
        "permission_granted" -> if (isEnglish) "Permission Granted" else "بااجازت شمولیت (Permission)"
        "original_commissioned" -> if (isEnglish) "Original / Compiled" else "اصلی / مرتب کردہ (Original)"
        else -> dataset.licence
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = glassBg,
        border = BorderStroke(0.9.dp, glassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("source_card_${dataset.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isEnglish) {
                        Text(
                            text = dataset.title,
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        UrduText(
                            text = dataset.titleUrdu.ifBlank { dataset.title },
                            baseFontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (dataset.bundledInApp) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Text(
                            text = if (dataset.bundledInApp) {
                                uiText("شامل ہے", "Bundled")
                            } else {
                                uiText("زیرِ انتظار", "Pending")
                            },
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 11.sp,
                                color = if (dataset.bundledInApp) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                if (isEnglish && dataset.titleUrdu.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = dataset.titleUrdu,
                            style = TextStyle(
                                fontFamily = urduFont,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                } else if (!isEnglish) {
                    Text(
                        text = dataset.title,
                        style = TextStyle(
                            fontFamily = CormorantGaramondFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DatasetMetaChip(
                        if (isEnglish) "Author/Compiler: ${dataset.author}" else "مصنف/مرتب: ${dataset.author}"
                    )
                    DatasetMetaChip(
                        if (isEnglish) {
                            "Year: ${dataset.year}"
                        } else {
                            UrduNumeralFormatter.formatInText("سنہ: ${dataset.year}", useUrduNumerals)
                        }
                    )
                    DatasetMetaChip(licenceLabel)
                }

                Text(
                    text = if (isEnglish) "Edition: ${dataset.edition}" else "ایڈیشن: ${dataset.edition}",
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 13.sp else 12.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (!isEnglish && dataset.datasetNoteUrdu.isNotBlank()) {
                    Text(
                        text = dataset.datasetNoteUrdu,
                        style = TextStyle(
                            fontFamily = urduFont,
                            fontSize = 12.5.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                Text(
                    text = "Proof: ${dataset.proofRef}",
                    style = TextStyle(
                        fontFamily = if (isEnglish) activeFont else CormorantGaramondFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (dataset.url.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { onOpenUrl(dataset.url) }) {
                            Text(
                                text = uiText("ماخذ دیکھیں", "Open Source"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DatasetMetaChip(text: String) {
    val activeFont = uiFontFamily()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = activeFont,
                fontSize = 11.5.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Hidden developer coverage dashboard opened by long-pressing/tapping version pill in About.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharhCoverageDashboardScreen(
    coverageList: List<BookSharhCoverage>,
    useUrduNumerals: Boolean = false,
    onOpenNastaliqQa: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val totalPoems = coverageList.sumOf { it.totalPoems }
    val totalWithSharh = coverageList.sumOf { it.poemsWithSharh }
    val totalAuth = coverageList.sumOf { it.authoritativeCount }
    val totalDraft = coverageList.sumOf { it.draftOrReviewCount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiText("تشریح کوریج رپورٹ (Developer)", "Sharh Coverage Report (Developer)"),
                        style = TextStyle(fontFamily = activeFont, fontSize = 18.sp)
                    )
                },
                navigationIcon = {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .pressScale3D(onClick = onBack)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 21.dp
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = if (isEnglish) {
                                        "Total Poems with Commentary: $totalWithSharh / $totalPoems"
                                    } else {
                                        UrduNumeralFormatter.formatInText(
                                            "مجموعی نظمیں مع شرح: $totalWithSharh / $totalPoems",
                                            useUrduNumerals
                                        )
                                    },
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Text(
                                    text = if (isEnglish) {
                                        "Authoritative entries: $totalAuth • Draft/Review: $totalDraft"
                                    } else {
                                        UrduNumeralFormatter.formatInText(
                                            "مستند اندراجات: $totalAuth • مسودہ/زیرِ نظر: $totalDraft",
                                            useUrduNumerals
                                        )
                                    },
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                Surface3D(
                                    onClick = onOpenNastaliqQa,
                                    shape = RoundedCornerShape(12.dp),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    elevation = 1.dp,
                                    modifier = Modifier.testTag("open_nastaliq_qa_from_dev")
                                ) {
                                    Text(
                                        text = uiText("نستعلیق خط و سکیل جانچ کھولیں", "Open Nastaliq & Scaling QA"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                items(coverageList, key = { it.bookUrdu }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isEnglish) {
                                            com.example.model.bookTitleEnglishFor(item.bookUrdu)
                                        } else {
                                            item.bookUrdu
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = if (isEnglish) {
                                            "${item.poemsWithSharh}/${item.totalPoems} (${"%.1f".format(item.coveragePercent)}%)"
                                        } else {
                                            UrduNumeralFormatter.formatInText(
                                                "${item.poemsWithSharh}/${item.totalPoems} (${"%.1f".format(item.coveragePercent)}%)",
                                                useUrduNumerals
                                            )
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (item.coveragePercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = if (isEnglish) {
                                        "Authoritative: ${item.authoritativeCount} • Under review: ${item.draftOrReviewCount}"
                                    } else {
                                        UrduNumeralFormatter.formatInText(
                                            "مستند: ${item.authoritativeCount} • زیرِ نظر: ${item.draftOrReviewCount}",
                                            useUrduNumerals
                                        )
                                    },
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
