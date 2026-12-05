package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.BaitBaziQuestion
import com.example.model.bookTitleEnglishFor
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaitBaziQuizScreen(
    readPoemsCount: Int,
    onGenerateQuestions: () -> List<BaitBaziQuestion>,
    onOpenUrduKalam: () -> Unit,
    onOpenPoem: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val urduFont = LocalUrduFontSettings.current.fontFamily
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    var roundSeed by remember { mutableIntStateOf(0) }
    val questions = remember(roundSeed, readPoemsCount) { onGenerateQuestions() }
    var currentIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(roundSeed, currentIndex) { mutableStateOf<Int?>(null) }
    var score by remember(roundSeed) { mutableIntStateOf(0) }
    var finished by remember(roundSeed) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Column {
                            Text(
                                text = uiText("بیت بازی", "Bait Bazi"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 19.sp)
                            )
                            Text(
                                text = uiText("پڑھے ہوئے کلام سے مشق", "Practice from poems you have read"),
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
                            .testTag("quiz_back_button")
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
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                if (questions.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxSize()
                            .padding(28.dp)
                    ) {
                        Icon3D(
                            imageVector = KalamIcons.QuizScroll,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            metallicGold = true,
                            size = 56.dp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = uiText("ابھی کوئی کلام مطالعہ نہیں کیا گیا", "No poems studied yet"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 21.sp,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiText(
                                "بیت بازی کی مشق صرف ان نظموں اور غزلوں سے ترتیب دی جاتی ہے جن کا آپ خود مطالعہ کر چکے ہوں۔ پہلے کوئی ایک نظم یا غزل کھولیے اور پڑھیے۔",
                                "Bait Bazi questions are generated strictly from poems and ghazals you have already opened and read. Open any poem first to begin."
                            ),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onOpenUrduKalam,
                            modifier = Modifier.testTag("quiz_browse_urdu_kalam")
                        ) {
                            Text(
                                text = uiText("اردو کلام کی فہرست کھولیے", "Browse Urdu Kalam"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                            )
                        }
                    }
                } else if (finished) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxSize()
                            .padding(28.dp)
                    ) {
                        Icon3D(
                            imageVector = KalamIcons.VerifiedSeal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            metallicGold = true,
                            size = 64.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiText("مشق مکمل ہوئی!", "Round Complete!"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isEnglish) {
                                "Score: $score out of ${questions.size}"
                            } else {
                                "درست جوابات: $score از ${questions.size}"
                            },
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { roundSeed++ },
                            modifier = Modifier.testTag("quiz_play_again_btn")
                        ) {
                            Text(
                                text = uiText("نئی مشق شروع کریں", "Play Again"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 15.sp)
                            )
                        }
                    }
                } else {
                    val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isEnglish) {
                                    "Question ${currentIndex + 1} of ${questions.size}"
                                } else {
                                    "سوال ${currentIndex + 1} از ${questions.size}"
                                },
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = if (isEnglish) "Score: $score" else "اسکور: $score",
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )

                        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.40f else 0.56f),
                            border = BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.24f else 0.90f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
                                    )
                                )
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Text(
                                    text = uiText(
                                        "اس مصرعِ اولیٰ کا درست مصرعِ ثانی منتخب کیجیے:",
                                        "Select the matching second hemistich (Misra-e-Sani):"
                                    ),
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    UrduText(
                                        text = q.firstHemistich,
                                        baseFontSize = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isEnglish) {
                                        "${q.poemTitleUrdu} • ${bookTitleEnglishFor(q.bookUrdu)}"
                                    } else {
                                        "${q.poemTitleUrdu} • ${q.bookUrdu}"
                                    },
                                    style = TextStyle(
                                        fontFamily = if (isEnglish) activeFont else urduFont,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }

                        q.options.forEachIndexed { idx, optionLine ->
                            val answered = selectedOption != null
                            val isChosen = selectedOption == idx
                            val isCorrect = idx == q.correctIndex

                            val containerColor = when {
                                answered && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                answered && isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            val borderColor = when {
                                answered && isCorrect -> MaterialTheme.colorScheme.primary
                                answered && isChosen && !isCorrect -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }

                            Surface3D(
                                onClick = {
                                    if (!answered) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) {
                                            score++
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = containerColor,
                                borderColor = borderColor,
                                elevation = if (!answered) 2.dp else 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_option_$idx")
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    UrduText(
                                        text = optionLine,
                                        baseFontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 14.dp)
                                    )
                                }
                            }
                        }

                        if (selectedOption != null) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(onClick = { onOpenPoem(q.poemId) }) {
                                    Text(
                                        text = uiText("مکمل نظم دیکھیں", "Open Full Poem"),
                                        style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (currentIndex < questions.lastIndex) {
                                            currentIndex++
                                            selectedOption = null
                                        } else {
                                            finished = true
                                        }
                                    },
                                    modifier = Modifier.testTag("quiz_next_button")
                                ) {
                                    Text(
                                        text = if (currentIndex < questions.lastIndex) {
                                            uiText("اگلا سوال ←", "Next Question →")
                                        } else {
                                            uiText("نتیجہ دیکھیں", "View Result")
                                        },
                                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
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
