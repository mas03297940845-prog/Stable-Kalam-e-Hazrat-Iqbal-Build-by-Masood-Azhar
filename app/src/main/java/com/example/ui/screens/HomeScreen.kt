package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.BiographyCatalog
import com.example.data.repository.SpecialDayEvent
import com.example.data.repository.SpecialDaysCatalog
import com.example.data.repository.TodayBioSnapshot
import com.example.model.AppLanguage
import com.example.model.BookProgress
import com.example.model.KalamBook
import com.example.model.KalamLanguage
import com.example.model.MoodCuration
import com.example.model.Poem
import com.example.model.StreakStatus
import com.example.model.Verse
import com.example.model.formatFormalCoupletReference
import com.example.ui.components.Icon3D
import com.example.ui.components.Kalam3DThuluthMedallion
import com.example.ui.components.Kalam3DTitleHeader
import com.example.ui.components.KalamIcons
import com.example.ui.components.ModernGradientHairline
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.EmeraldPearl
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.PlumSilk
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import androidx.compose.ui.graphics.luminance

@Composable
fun HomeScreen(
    urduBooks: List<KalamBook>,
    persianBooks: List<KalamBook>,
    bookProgressById: Map<String, BookProgress>,
    streakStatus: StreakStatus,
    featuredCouplet: Pair<Verse, Poem>?,
    lastReadPoem: Poem?,
    onRefreshFeaturedCouplet: () -> Unit,
    onFormalCopySnackbar: () -> Unit,
    onOpenBook: (KalamLanguage, String) -> Unit,
    onOpenUrduKalam: () -> Unit,
    onOpenPersianKalam: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPoem: (String) -> Unit,
    onOpenDeckMood: (MoodCuration) -> Unit,
    onOpenConcepts: () -> Unit,
    onOpenBiography: () -> Unit,
    onOpenBiographySection: (String) -> Unit = { onOpenBiography() },
    onOpenQuiz: () -> Unit,
    dueMemoryCount: Int = 0,
    dueWordsCount: Int = 0,
    onOpenMemorization: () -> Unit = {},
    onOpenLughatCards: () -> Unit = {},
    onOpenCourses: () -> Unit = {},
    onOpenJavidJourney: () -> Unit = {},
    onOpenGamesHub: () -> Unit = {},
    showSpecialDaysBanner: Boolean = true,
    modifier: Modifier = Modifier
) {
    var showLogoPreview by remember { mutableStateOf(false) }
    var showStreakDetails by remember { mutableStateOf(false) }
    var refreshSpinCount by remember { mutableIntStateOf(0) }
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val clipboard = LocalClipboardManager.current

    val spinAngle by animateFloatAsState(
        targetValue = refreshSpinCount * 360f,
        animationSpec = spring(
            dampingRatio = 0.86f,
            stiffness = 380f
        ),
        label = "couplet_refresh_spin"
    )
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val activeSpecialDay = remember(showSpecialDaysBanner) {
        if (showSpecialDaysBanner) SpecialDaysCatalog.resolveActiveSpecialDay() else null
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            // 1. iOS Liquid Glass Bento Hero with Pine-Carbon Backdrop & Face-Only Iqbal Portrait
            item {
                val heroGradient = Brush.linearGradient(
                    colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
                )
                val streakSweep = ((streakStatus.currentStreakDays.coerceIn(1, 30)) / 30f) * 280f
                val animatedSweep by animateFloatAsState(
                    targetValue = streakSweep,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 320f),
                    label = "streak_arc_sweep"
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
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
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroGradient)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = EmeraldMist.copy(alpha = 0.11f),
                                radius = size.minDimension * 0.56f,
                                center = Offset(size.width * 0.15f, size.height * 0.16f)
                            )
                            drawCircle(
                                color = PlumSilk.copy(alpha = 0.09f),
                                radius = size.minDimension * 0.44f,
                                center = Offset(size.width * 0.88f, size.height * 0.86f)
                            )
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 18.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Face-Only Iqbal Vector Sketch + Title
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Kalam3DThuluthMedallion(
                                            size = 64.dp,
                                            isRoundedSquare = true,
                                            onClick = { showLogoPreview = true }
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = uiText("کلامِ حضرت اقبالؒ", "Kalam-e-Hazrat Iqbal"),
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = if (isEnglish) 20.sp else 23.sp,
                                                    lineHeight = if (isEnglish) 28.sp else 40.sp,
                                                    fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = Color(0xFFF4F7F6)
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = uiText("اردو و فارسی کلیاتِ اقبالؒ", "Urdu & Persian Kulliyat-e-Iqbal"),
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = if (isEnglish) 13.sp else 12.sp,
                                                    lineHeight = 20.sp,
                                                    color = EmeraldPearl
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    // Left side (RTL): Glass Streak Ring Pill
                                    Surface(
                                        onClick = { showStreakDetails = true },
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            0.9.dp,
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.36f),
                                                    EmeraldMist.copy(alpha = 0.42f)
                                                )
                                            )
                                        ),
                                        modifier = Modifier.testTag("home_streak_pill")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                    val strokePx = 4.dp.toPx()
                                                    val inset = strokePx / 2f
                                                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                                    drawArc(
                                                        color = Color.White.copy(alpha = 0.16f),
                                                        startAngle = 130f,
                                                        sweepAngle = 280f,
                                                        useCenter = false,
                                                        topLeft = Offset(inset, inset),
                                                        size = arcSize,
                                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                                    )
                                                    drawArc(
                                                        color = EmeraldMist,
                                                        startAngle = 130f,
                                                        sweepAngle = animatedSweep,
                                                        useCenter = false,
                                                        topLeft = Offset(inset, inset),
                                                        size = arcSize,
                                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                                    )
                                                }
                                                Text(
                                                    text = "${streakStatus.currentStreakDays}",
                                                    style = TextStyle(
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldPearl
                                                    )
                                                )
                                            }
                                            Text(
                                                text = translateStreakRank(streakStatus.rankTitleUrdu, isEnglish),
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = 10.5.sp,
                                                    lineHeight = 17.sp,
                                                    color = Color(0xFFF4F7F6)
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                ModernGradientHairline(modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = uiText(
                                            "مطالعہ شدہ: ${streakStatus.totalPoemsRead}",
                                            "Poems Read: ${streakStatus.totalPoemsRead}"
                                        ),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 13.sp else 12.sp,
                                            lineHeight = 20.sp,
                                            color = EmeraldPearl.copy(alpha = 0.85f)
                                        )
                                    )
                                    Surface(
                                        onClick = { onOpenDeckMood(MoodCuration.ALL) },
                                        shape = RoundedCornerShape(50),
                                        color = EmeraldMist.copy(alpha = 0.18f),
                                        border = BorderStroke(0.9.dp, EmeraldMist.copy(alpha = 0.55f)),
                                        modifier = Modifier.testTag("home_hero_deck_cta")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        ) {
                                            Icon3D(
                                                imageVector = KalamIcons.DeckCards,
                                                contentDescription = null,
                                                tint = EmeraldPearl,
                                                size = 15.dp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = uiText("محفلِ اشعار", "Couplet Deck"),
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = if (isEnglish) 13.sp else 12.sp,
                                                    lineHeight = 20.sp,
                                                    color = Color(0xFFF4F7F6)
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

            // 1b. خصوصی ایام و جمعہ بینر — Special Solar Days & Friday Banner
            if (activeSpecialDay != null) {
                item {
                    SpecialDayBannerCard(
                        event = activeSpecialDay,
                        onClick = { onOpenPoem(activeSpecialDay.poemId) }
                    )
                }
            }

            // 2. کیفیتِ دل — Horizontal Mood Hub
            item {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = uiText("کیفیتِ دل", "Moods & Themes"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 20.sp else 18.sp,
                                    lineHeight = if (isEnglish) 28.sp else 32.sp,
                                    fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = uiText("بیاضِ اشعار", "Curated Couplets"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 13.sp else 11.5.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(MoodCuration.entries) { mood ->
                                val moodAccent = when (mood) {
                                    MoodCuration.ALL -> MaterialTheme.colorScheme.primary
                                    MoodCuration.KHUDI_POWER -> Color(0xFF3A5A8C)
                                    MoodCuration.ISHQ_ECSTASY -> Color(0xFF9E2A47)
                                    MoodCuration.AWAKENING -> Color(0xFF0F766E)
                                    MoodCuration.PEACE_DUA -> Color(0xFF5B5F97)
                                }
                                Surface3D(
                                    onClick = { onOpenDeckMood(mood) },
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    borderColor = moodAccent.copy(alpha = 0.42f),
                                    elevation = 2.dp,
                                    modifier = Modifier
                                        .width(156.dp)
                                        .testTag("home_mood_${mood.id}")
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(moodAccent)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isEnglish) mood.titleEnglish.ifBlank { mood.titleUrdu } else mood.titleUrdu,
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = if (isEnglish) 14.5.sp else 14.sp,
                                                    lineHeight = 23.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = if (isEnglish) mood.subtitleEnglish.ifBlank { mood.subtitleUrdu } else mood.subtitleUrdu,
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = if (isEnglish) 12.sp else 11.sp,
                                                lineHeight = 18.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. انتخابِ خاص — Liquid Glass Frosted Couplet Card
            if (featuredCouplet != null) {
                val (verse, sourcePoem) = featuredCouplet
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.90f),
                        border = BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.24f else 0.92f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                )
                            )
                        ),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intekhab_e_khas_card")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                EmeraldMist,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    )
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .pressScale3D(onClick = {
                                                refreshSpinCount++
                                                onRefreshFeaturedCouplet()
                                            })
                                            .minimumInteractiveComponentSize()
                                            .graphicsLayer { rotationZ = spinAngle }
                                            .testTag("refresh_random_couplet")
                                    ) {
                                        Icon3D(
                                            imageVector = KalamIcons.RefreshCycle,
                                            contentDescription = uiText("نیا اردو شعر دیکھیں", "Next featured couplet"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            size = 18.dp
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    ) {
                                        Text(
                                            text = uiText("انتخابِ خاص", "Featured Couplet"),
                                            style = TextStyle(
                                                fontFamily = activeFont,
                                                fontSize = if (isEnglish) 14.sp else 15.sp,
                                                lineHeight = 24.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            ),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                                        )
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .pressScale3D(onClick = {
                                                clipboard.setText(
                                                    AnnotatedString(formatFormalCoupletReference(verse, sourcePoem))
                                                )
                                                onFormalCopySnackbar()
                                            })
                                            .minimumInteractiveComponentSize()
                                            .testTag("copy_featured_couplet")
                                    ) {
                                        Icon3D(
                                            imageVector = KalamIcons.ParchmentCopy,
                                            contentDescription = uiText("شعر نقل کریں", "Copy couplet"),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            size = 18.dp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                AnimatedContent(
                                    targetState = Pair(verse, sourcePoem),
                                    transitionSpec = {
                                        (fadeIn(tween(180)) + slideInVertically { it / 8 })
                                            .togetherWith(fadeOut(tween(130)))
                                    },
                                    label = "featured_couplet_transition"
                                ) { (currentVerse, currentPoem) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            currentVerse.originalLines.forEach { line ->
                                                UrduText(
                                                    text = line,
                                                    baseFontSize = 21.sp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                                            Text(
                                                text = if (isEnglish) {
                                                    "${currentPoem.titleEnglish.ifBlank { currentPoem.titleUrdu }} • ${currentPoem.bookEnglish}"
                                                } else {
                                                    "${currentPoem.titleUrdu} • ${currentPoem.bookUrdu}"
                                                },
                                                style = TextStyle(
                                                    fontFamily = activeFont,
                                                    fontSize = if (isEnglish) 13.sp else 12.sp,
                                                    lineHeight = 22.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Surface3D(
                                            onClick = { onOpenPoem(currentPoem.id) },
                                            shape = RoundedCornerShape(50),
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            elevation = 2.dp,
                                            modifier = Modifier.testTag("mukammal_parhen_button")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                                            ) {
                                                Icon3D(
                                                    imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    size = 15.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = uiText("مکمل پڑھیں", "Read Poem"),
                                                    style = TextStyle(
                                                        fontFamily = activeFont,
                                                        fontSize = 14.sp,
                                                        lineHeight = 24.sp,
                                                        color = MaterialTheme.colorScheme.onPrimary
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

            // 4. Resume Last Read Card
            item {
                Surface3D(
                    onClick = {
                        val targetId = lastReadPoem?.id ?: featuredCouplet?.second?.id
                        if (targetId != null) onOpenPoem(targetId)
                    },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                    elevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("last_read_poem_card")
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiText("گزشتہ مطالعہ", "Resume Reading"),
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = if (isEnglish) 13.sp else 12.sp,
                                        lineHeight = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                if (lastReadPoem != null) {
                                    Text(
                                        text = if (isEnglish) {
                                            lastReadPoem.titleEnglish.ifBlank { lastReadPoem.titleUrdu }
                                        } else {
                                            lastReadPoem.titleUrdu
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 19.sp else 18.sp,
                                            lineHeight = 30.sp,
                                            fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = if (isEnglish) {
                                            "${lastReadPoem.bookEnglish} • Continue reading"
                                        } else {
                                            "${lastReadPoem.bookUrdu} • مطالعہ جاری رکھیے"
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 13.sp else 12.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                } else {
                                    Text(
                                        text = uiText("مطالعے کا آغاز کیجیے", "Begin Reading"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 18.sp else 17.sp,
                                            lineHeight = 28.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = uiText("کسی نظم یا غزل کا انتخاب کریں", "Choose a poem or ghazal from the Kulliyat"),
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 13.sp else 12.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon3D(
                                        imageVector = KalamIcons.LastReadLantern,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 22.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4b. اقبالؒ کی زندگی میں آج کا دن — This Day in Iqbal's Life
            item {
                val todaySnapshot = remember { BiographyCatalog.getTodayOrNearestMilestone() }
                ThisDayInIqbalCard(
                    snapshot = todaySnapshot,
                    onClick = { onOpenBiographySection(todaySnapshot.event.sectionId) }
                )
            }

            // 4c. آج کا اعادہ — Today's Spaced-Repetition Summary Card
            item {
                TodayReviewSummaryCard(
                    dueMemoryCount = dueMemoryCount,
                    dueWordsCount = dueWordsCount,
                    onOpenMemorization = onOpenMemorization,
                    onOpenLughatCards = onOpenLughatCards
                )
            }

            // 5. Quick Studio Grid (Study & Discovery + Learning Paths + Javid Nama)
            item {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = uiText("مطالعہ، حفظ اور دریافت", "Study, Memorize & Explore"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = if (isEnglish) 20.sp else 18.sp,
                                lineHeight = 30.sp,
                                fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DiscoveryQuickCard(
                                title = uiText("محفلِ اشعار", "Couplet Deck"),
                                subtitle = uiText("منتخب اشعار", "Curated verses"),
                                icon = KalamIcons.DeckCards,
                                onClick = { onOpenDeckMood(MoodCuration.ALL) },
                                testTag = "home_tile_deck",
                                modifier = Modifier.weight(1f)
                            )
                            DiscoveryQuickCard(
                                title = uiText("اصطلاحاتِ اقبال", "Iqbal Concepts"),
                                subtitle = uiText("فکری مفاہیم", "Key philosophy"),
                                icon = KalamIcons.ConceptLamp,
                                onClick = onOpenConcepts,
                                testTag = "home_tile_concepts",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DiscoveryQuickCard(
                                title = uiText("حفظِ کلام", "Memorization"),
                                subtitle = uiText("تدریجی یادداشت", "Spaced recall"),
                                icon = KalamIcons.ShamsaBookmark,
                                onClick = onOpenMemorization,
                                testTag = "home_tile_memorization",
                                modifier = Modifier.weight(1f)
                            )
                            DiscoveryQuickCard(
                                title = uiText("فرہنگ کارڈز", "Lughat Cards"),
                                subtitle = uiText("ذخیرۂ الفاظ", "Word flashcards"),
                                icon = KalamIcons.LughatBook,
                                onClick = onOpenLughatCards,
                                testTag = "home_tile_lughat_cards",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DiscoveryQuickCard(
                                title = uiText("راہِ اقبال", "Learning Paths"),
                                subtitle = uiText("رہنمائی شدہ نصاب", "Guided study"),
                                icon = KalamIcons.QalamNote,
                                onClick = onOpenCourses,
                                testTag = "home_tile_courses",
                                modifier = Modifier.weight(1f)
                            )
                            DiscoveryQuickCard(
                                title = uiText("سفرِ جاوید نامہ", "Javid Nama"),
                                subtitle = uiText("افلاک کی سیر", "Celestial spheres"),
                                icon = KalamIcons.HikmatSpark,
                                onClick = onOpenJavidJourney,
                                testTag = "home_tile_javid_journey",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DiscoveryQuickCard(
                                title = uiText("سوانحِ اقبالؒ", "Biography"),
                                subtitle = uiText("حیات و تصانیف", "Life & works"),
                                icon = KalamIcons.Taaruf,
                                onClick = onOpenBiography,
                                testTag = "home_tile_biography",
                                modifier = Modifier.weight(1f)
                            )
                            DiscoveryQuickCard(
                                title = uiText("بیت بازی", "Bait Bazi"),
                                subtitle = uiText("شعری مشق", "Poetry quiz"),
                                icon = KalamIcons.QuizScroll,
                                onClick = onOpenQuiz,
                                testTag = "home_tile_quiz",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DiscoveryQuickCard(
                                title = uiText("کھیل و آزمائش", "Games Hub"),
                                subtitle = uiText("۱۳ علمی و ادبی کھیل", "13 literary games"),
                                icon = KalamIcons.QuizScroll,
                                onClick = onOpenGamesHub,
                                testTag = "home_tile_games",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 6. اردو کلام Horizontal Folio Books Carousel
            item {
                val totalUrduPoems = urduBooks.sumOf { it.poemCount }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionCollectionHeader(
                        title = uiText("اردو کلام", "Urdu Kalam"),
                        countLabel = uiText(
                            "${urduBooks.size} کتب • $totalUrduPoems نظمیں و غزلیں",
                            "${urduBooks.size} Books • $totalUrduPoems Poems & Ghazals"
                        ),
                        actionLabel = uiText("مکمل فہرست", "View All"),
                        onActionClick = onOpenUrduKalam,
                        testTag = "home_urdu_section_header"
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(urduBooks, key = { it.id }) { book ->
                                CollectionBookFolioCard(
                                    book = book,
                                    progress = bookProgressById[book.id],
                                    languageBadge = uiText("اردو", "Urdu"),
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    onClick = { onOpenBook(KalamLanguage.URDU, book.titleUrdu) }
                                )
                            }
                        }
                    }
                }
            }

            // 7. فارسی کلام Horizontal Folio Books Carousel
            item {
                val totalPersianPoems = persianBooks.sumOf { it.poemCount }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionCollectionHeader(
                        title = uiText("فارسی کلام", "Persian Kalam"),
                        countLabel = uiText(
                            "${persianBooks.size} کتب • $totalPersianPoems کلام مع اردو ترجمہ",
                            "${persianBooks.size} Books • $totalPersianPoems Works with Translation"
                        ),
                        actionLabel = uiText("مکمل فہرست", "View All"),
                        onActionClick = onOpenPersianKalam,
                        testTag = "home_persian_section_header"
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(persianBooks, key = { it.id }) { book ->
                                CollectionBookFolioCard(
                                    book = book,
                                    progress = bookProgressById[book.id],
                                    languageBadge = uiText("فارسی", "Persian"),
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                    onClick = { onOpenBook(KalamLanguage.PERSIAN, book.titleUrdu) }
                                )
                            }
                        }
                    }
                }
            }

            // 8. Bottom Search Callout
            item {
                Surface3D(
                    onClick = onOpenSearch,
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    elevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_bottom_search_hint")
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp)
                        ) {
                            Icon3D(
                                imageVector = KalamIcons.Talash,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                metallicGold = true,
                                size = 18.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiText(
                                    "پورے کلیات میں کوئی لفظ یا ردیف تلاش کریں",
                                    "Search any word, verse, or radif across Kulliyat"
                                ),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 14.sp,
                                    lineHeight = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    if (showLogoPreview) {
        AlertDialog(
            onDismissRequest = { showLogoPreview = false },
            confirmButton = {
                TextButton(onClick = { showLogoPreview = false }) {
                    Text(
                        text = uiText("بند کریں", "Close"),
                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                    )
                }
            },
            title = {
                Text(
                    text = uiText("کلامِ حضرت اقبالؒ", "Kalam-e-Hazrat Iqbal"),
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 21.sp else 20.sp,
                        fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Kalam3DThuluthMedallion(size = 152.dp, isRoundedSquare = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    Kalam3DTitleHeader(
                        titleFontSize = 24.sp,
                        titleColor = MaterialTheme.colorScheme.primary,
                        subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    if (showStreakDetails) {
        AlertDialog(
            onDismissRequest = { showStreakDetails = false },
            confirmButton = {
                TextButton(onClick = { showStreakDetails = false }) {
                    Text(
                        text = uiText("شاباش، جاری رکھیے", "Keep Reading"),
                        style = TextStyle(fontFamily = activeFont, fontSize = 14.sp)
                    )
                }
            },
            title = {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Text(
                        text = uiText("تسلسلِ مطالعہ اور رتبہ", "Reading Streak & Rank"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 20.sp else 19.sp,
                            fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            text = {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val rankDisplay = translateStreakRank(streakStatus.rankTitleUrdu, isEnglish)
                        Text(
                            text = uiText("موجودہ درجہ: $rankDisplay", "Current Rank: $rankDisplay"),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 16.sp,
                                lineHeight = 28.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = uiText(
                                "مسلسل مطالعے کے دن: ${streakStatus.currentStreakDays} • طویل ترین تسلسل: ${streakStatus.longestStreakDays}",
                                "Current Streak: ${streakStatus.currentStreakDays} days • Longest: ${streakStatus.longestStreakDays} days"
                            ),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = uiText(
                                "مکمل مطالعہ شدہ نظمیں و غزلیں: ${streakStatus.totalPoemsRead}",
                                "Total Poems Completed: ${streakStatus.totalPoemsRead}"
                            ),
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        streakStatus.nextRankTitleUrdu?.let { nextRank ->
                            val nextDisplay = translateStreakRank(nextRank, isEnglish)
                            Text(
                                text = uiText(
                                    "اگلے درجے $nextDisplay کے لیے مزید ${streakStatus.poemsNeededForNextRank} کلام پڑھیں۔",
                                    "Read ${streakStatus.poemsNeededForNextRank} more poems to reach $nextDisplay."
                                ),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 13.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun DiscoveryQuickCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
        elevation = 2.dp,
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon3D(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        metallicGold = true,
                        size = 20.dp
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = 11.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TodayReviewSummaryCard(
    dueMemoryCount: Int,
    dueWordsCount: Int,
    onOpenMemorization: () -> Unit,
    onOpenLughatCards: () -> Unit
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_today_review_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiText("آج کا اعادہ (یادداشت و فرہنگ)", "Today's Review (Memory & Vocabulary)"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 16.sp else 15.5.sp,
                            lineHeight = 26.sp,
                            fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = uiText("${dueMemoryCount + dueWordsCount} باقی", "${dueMemoryCount + dueWordsCount} due"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface3D(
                        onClick = onOpenMemorization,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        elevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_review_mem_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = uiText("حفظِ اشعار: $dueMemoryCount", "Memorization: $dueMemoryCount"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = uiText("دہرائی شروع کریں", "Start recall"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                    Surface3D(
                        onClick = onOpenLughatCards,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                        elevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_review_words_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = uiText("فرہنگ کارڈز: $dueWordsCount", "Vocabulary: $dueWordsCount"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = uiText("الفاظ دہرائیں", "Review words"),
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThisDayInIqbalCard(
    snapshot: TodayBioSnapshot,
    onClick: () -> Unit
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val ev = snapshot.event
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f),
        elevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_this_day_iqbal_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon3D(
                            imageVector = KalamIcons.Taaruf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (snapshot.isExactDayMatch) {
                                uiText("اقبالؒ کی زندگی میں آج کا دن", "This Day in Iqbal's Life")
                            } else {
                                uiText("تاریخِ اقبالؒ کا ایک روشن باب", "A Chapter from Iqbal's Life")
                            },
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = if (isEnglish) 15.sp else 14.sp,
                                lineHeight = 24.sp,
                                fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        )
                    }
                    Text(
                        text = if (isEnglish) ev.dateLabelEnglish else ev.dateLabelUrdu,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                Text(
                    text = if (isEnglish) ev.summaryEnglish else ev.summaryUrdu,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 15.sp else 14.5.sp,
                        lineHeight = if (isEnglish) 22.sp else 27.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = if (isEnglish) {
                        val src = ev.sources.firstOrNull()?.bookTitleEnglish.orEmpty()
                        "Place: ${ev.placeEnglish}" + if (src.isNotBlank()) " • Source: $src" else ""
                    } else {
                        "مقام: ${ev.placeUrdu} • ماخذ: ${ev.sources.firstOrNull()?.bookTitleUrdu.orEmpty()}"
                    },
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 12.sp else 11.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SpecialDayBannerCard(
    event: SpecialDayEvent,
    onClick: () -> Unit
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f),
        elevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_special_day_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = if (isEnglish) event.badgeEnglish else event.badgeUrdu,
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 11.5.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = if (isEnglish) event.calendarBasisEnglish else event.calendarBasisUrdu,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = 11.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                Text(
                    text = if (isEnglish) event.titleEnglish else event.titleUrdu,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 17.5.sp else 16.5.sp,
                        lineHeight = if (isEnglish) 25.sp else 29.sp,
                        fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = if (isEnglish) event.subtitleEnglish else event.subtitleUrdu,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 13.5.sp else 12.5.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

@Composable
private fun SectionCollectionHeader(
    title: String,
    countLabel: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    testTag: String
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 22.sp else 21.sp,
                        lineHeight = if (isEnglish) 30.sp else 36.sp,
                        fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = countLabel,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            TextButton(
                onClick = onActionClick,
                modifier = Modifier
                    .pressScale3D(onClick = onActionClick)
                    .testTag(testTag)
            ) {
                Text(
                    text = if (isEnglish) "$actionLabel →" else "$actionLabel ←",
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = 13.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                )
            }
        }
    }
}

@Composable
private fun CollectionBookFolioCard(
    book: KalamBook,
    progress: BookProgress?,
    languageBadge: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    val activeFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val readCount = progress?.readPoemCount ?: 0
    val fraction = progress?.progressFraction ?: 0f

    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = accentColor.copy(alpha = 0.35f),
        elevation = 3.dp,
        modifier = Modifier
            .width(172.dp)
            .testTag("home_book_card_${book.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Stylized Folio Spine Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = languageBadge,
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = 10.5.sp,
                                    lineHeight = 16.sp,
                                    color = Color(0xFFF4F7F6)
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = book.year,
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = EmeraldPearl.copy(alpha = 0.85f)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isEnglish && book.titleEnglish.isNotBlank()) book.titleEnglish else book.titleUrdu,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 16.5.sp else 18.sp,
                            lineHeight = if (isEnglish) 24.sp else 32.sp,
                            fontWeight = if (isEnglish) FontWeight.SemiBold else FontWeight.Normal,
                            color = EmeraldPearl
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = uiText("${book.poemCount} نظمیں و غزلیں", "${book.poemCount} Poems & Ghazals"),
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = 11.5.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiText("مطالعہ: $readCount از ${book.poemCount}", "Read: $readCount of ${book.poemCount}"),
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = 11.sp,
                        lineHeight = 18.sp,
                        color = if (readCount > 0) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

private fun translateStreakRank(rankUrdu: String, isEnglish: Boolean): String {
    if (!isEnglish) return rankUrdu
    return when (rankUrdu) {
        "مردِ قلندر" -> "Mard-e-Qalandar"
        "محرمِ اسرار" -> "Confidant of Secrets"
        "مسافرِ لاہور" -> "Traveler of Lahore"
        "جویائے خودی" -> "Seeker of Khudi"
        "طالبِ اقبال" -> "Student of Iqbal"
        else -> rankUrdu
    }
}
