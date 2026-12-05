package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedWordEntity
import com.example.model.AppLanguage
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.LughatPdfExporter
import com.example.util.Sm2Quality
import com.example.util.Sm2Scheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LughatFlashcardsScreen(
    savedWords: List<SavedWordEntity>,
    onRateWord: (SavedWordEntity, Sm2Quality) -> Unit,
    onDeleteWord: (String) -> Unit,
    onAddStarterWords: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val activeFont = uiFontFamily()
    val urduFont = LocalUrduFontSettings.current.fontFamily
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val fontOption = LocalUrduFontSettings.current.option
    val context = LocalContext.current
    val todayDay = remember { Sm2Scheduler.currentEpochDay() }
    val dueWords = remember(savedWords, todayDay) {
        savedWords.filter { it.dueEpochDay <= todayDay }
    }
    val activeWord = dueWords.firstOrNull() ?: savedWords.firstOrNull()
    var flipped by remember(activeWord?.normalizedKey) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Text(
                            text = uiText("فرہنگ کارڈز (ذخیرۂ الفاظ)", "Lughat Flashcards"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lughat_cards_back")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 22.dp
                        )
                    }
                },
                actions = {
                    if (savedWords.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                LughatPdfExporter.exportSavedWordsPdf(context, savedWords, fontOption, isEnglish)
                                    .onSuccess { pdf ->
                                        LughatPdfExporter.shareExportFile(
                                            context = context,
                                            file = pdf,
                                            mimeType = "application/pdf",
                                            chooserTitle = if (isEnglish) {
                                                "Save or Share Vocabulary PDF"
                                            } else {
                                                "فرہنگ کارڈز پی ڈی ایف محفوظ یا ارسال کریں"
                                            }
                                        )
                                    }
                                    .onFailure {
                                        onShowMessage(
                                            if (isEnglish) {
                                                "Unable to prepare the PDF export"
                                            } else {
                                                "پی ڈی ایف تیار کرنے میں دشواری پیش آئی"
                                            }
                                        )
                                    }
                            },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("lughat_export_pdf_button")
                        ) {
                            Text(
                                text = "PDF",
                                style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                            )
                        }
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
                    .testTag("lughat_cards_list")
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEnglish) {
                                            "Cards Due Today: ${dueWords.size} of ${savedWords.size}"
                                        } else {
                                            "آج کے واجب کارڈز: ${dueWords.size} از ${savedWords.size}"
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 15.5.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    )
                                    Text(
                                        text = uiText(
                                            "مطالعے میں کسی بھی لفظ پر ٹیپ کر کے یہاں کارڈ محفوظ کیا جا سکتا ہے۔",
                                            "Tap any word while reading a poem to save it here as a flashcard."
                                        ),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                if (savedWords.isEmpty()) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = onAddStarterWords,
                                        modifier = Modifier.testTag("lughat_add_starters")
                                    ) {
                                        Text(
                                            text = uiText("بنیادی الفاظ شامل کریں", "Add Starter Words"),
                                            style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeWord != null) {
                    item {
                        val meanings = remember(activeWord.meaningsJson) {
                            LughatPdfExporter.decodeMeanings(activeWord.meaningsJson)
                        }
                        Surface3D(
                            onClick = { flipped = !flipped },
                            shape = RoundedCornerShape(24.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.48f),
                            elevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lughat_flashcard_active")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Text(
                                        text = "${activeWord.origin} • ${activeWord.dictLabel}",
                                        style = TextStyle(
                                            fontFamily = urduFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        UrduText(
                                            text = activeWord.headword,
                                            baseFontSize = 30.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (!flipped) {
                                        Text(
                                            text = uiText(
                                                "معنی دیکھنے کے لیے کارڈ پر ٹیپ کریں",
                                                "Tap card to reveal meanings"
                                            ),
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(12.dp)
                                                ) {
                                                    meanings.forEach { m ->
                                                        UrduText(
                                                            text = m,
                                                            baseFontSize = 16.sp,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Sm2Quality.entries.forEach { q ->
                                                Button(
                                                    onClick = {
                                                        onRateWord(activeWord, q)
                                                        flipped = false
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = when (q) {
                                                            Sm2Quality.AGAIN -> MaterialTheme.colorScheme.error
                                                            Sm2Quality.HARD -> MaterialTheme.colorScheme.tertiary
                                                            Sm2Quality.GOOD -> MaterialTheme.colorScheme.primary
                                                            Sm2Quality.EASY -> MaterialTheme.colorScheme.secondary
                                                        }
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("lughat_rate_${q.name.lowercase()}")
                                                ) {
                                                    Text(
                                                        text = if (isEnglish) q.labelEnglish else q.labelUrdu,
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

                items(savedWords, key = { it.normalizedKey }) { word ->
                    val meanings = remember(word.meaningsJson) {
                        LughatPdfExporter.decodeMeanings(word.meaningsJson)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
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
                                            text = word.headword,
                                            baseFontSize = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = meanings.joinToString(" • "),
                                        style = TextStyle(
                                            fontFamily = urduFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(onClick = { onDeleteWord(word.normalizedKey) }) {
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
