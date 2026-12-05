package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BadgeEntity
import com.example.data.local.GameSessionEntity
import com.example.data.local.GameStatEntity
import com.example.model.AppLanguage
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.EmeraldPearl
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.GameEngine
import com.example.util.GameModeId
import com.example.util.GameQuestion
import com.example.util.Sm2Scheduler
import kotlinx.coroutines.delay

data class ActiveGameRoundState(
    val mode: GameModeId,
    val questions: List<GameQuestion>,
    val currentIndex: Int = 0,
    val score: Int = 0,
    val currentStreak: Int = 0,
    val bestRunStreak: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val remainingSeconds: Int = mode.timeLimitSeconds,
    val startedAtMs: Long = System.currentTimeMillis(),
    val showTutorial: Boolean = false,
    val xpEarned: Int = 0,
    val newlyUnlockedBadges: List<BadgeEntity> = emptyList()
)

private fun containsArabicScript(text: String): Boolean =
    text.any { it in '\u0600'..'\u06FF' || it in '\uFB50'..'\uFDFF' || it in '\uFE70'..'\uFEFF' }

private fun localizedBadgeTitle(badge: BadgeEntity, isEnglish: Boolean): String =
    if (!isEnglish) badge.titleUrdu else when (badge.badgeId) {
        "badge_first_step" -> "First Step"
        "badge_perfect_round" -> "Perfect Score"
        "badge_streak_5" -> "Shaheen Streak"
        "badge_khudi_250" -> "Lamp of Khudi"
        "badge_daily_winner" -> "Daily Challenger"
        "badge_arooz_master" -> "Rhyme & Meter Scholar"
        else -> badge.titleUrdu
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GamesHubScreen(
    globalStats: GameStatEntity?,
    recentSessions: List<GameSessionEntity>,
    unlockedBadges: List<BadgeEntity>,
    activeRound: ActiveGameRoundState?,
    reviewedProsodyCount: Int,
    onStartGame: (GameModeId) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onDismissTutorial: () -> Unit,
    onShowTutorial: () -> Unit,
    onTickTimer: () -> Unit,
    onQuitRound: () -> Unit,
    onOpenPoem: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeRound != null) {
        GamePlayRoundScreen(
            round = activeRound,
            onSelectOption = onSelectOption,
            onNextQuestion = onNextQuestion,
            onTogglePause = onTogglePause,
            onDismissTutorial = onDismissTutorial,
            onShowTutorial = onShowTutorial,
            onTickTimer = onTickTimer,
            onRestart = { onStartGame(activeRound.mode) },
            onQuitRound = onQuitRound,
            onOpenPoem = onOpenPoem,
            modifier = modifier
        )
        return
    }

    BackHandler { onBack() }
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val currentUiFont = uiFontFamily()
    val currentUiDir = uiLayoutDirection()
    val totalXp = globalStats?.totalXp ?: 0
    val khudiLevel = remember(totalXp) { GameEngine.computeKhudiLevel(totalXp) }
    val todayDay = remember { Sm2Scheduler.currentEpochDay() }
    val dailyDone = globalStats?.dailyCompletedDay == todayDay

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                        if (isEnglish) {
                            Text(
                                text = "Literary Games & Challenges (13 Modes)",
                                style = TextStyle(
                                    fontFamily = currentUiFont,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            UrduText(
                                text = "کھیل و آزمائش (۱۳ علمی مشقیں)",
                                baseFontSize = 18.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("games_hub_back")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrow else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 22.dp
                        )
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
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("games_hub_list")
            ) {
                // 1. Khudi XP Ladder Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, EmeraldMist.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("games_khudi_ladder_card")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Text(
                                                text = uiText(
                                                    "مقامِ خودی — درجہ ${khudiLevel.level}",
                                                    "Station of Khudi — Level ${khudiLevel.level}"
                                                ),
                                                style = TextStyle(fontFamily = currentUiFont, fontSize = 12.sp, color = EmeraldPearl)
                                            )
                                            if (isEnglish) {
                                                Text(
                                                    text = khudiLevel.titleEnglish,
                                                    style = TextStyle(
                                                        fontFamily = currentUiFont,
                                                        fontSize = 21.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                )
                                            } else {
                                                UrduText(
                                                    text = khudiLevel.titleUrdu,
                                                    baseFontSize = 22.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldMist.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, EmeraldMist.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = "$totalXp XP",
                                                style = TextStyle(
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldPearl
                                                ),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { khudiLevel.progressFraction },
                                        color = EmeraldMist,
                                        trackColor = Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = uiText(
                                                "کھیل: ${globalStats?.gamesPlayed ?: 0} • بہترین تسلسل: ${globalStats?.bestStreak ?: 0}",
                                                "Rounds: ${globalStats?.gamesPlayed ?: 0} • Best streak: ${globalStats?.bestStreak ?: 0}"
                                            ),
                                            style = TextStyle(fontFamily = currentUiFont, fontSize = 11.5.sp, color = EmeraldPearl.copy(alpha = 0.85f))
                                        )
                                        Text(
                                            text = uiText(
                                                "اگلا ہدف: ${khudiLevel.nextLevelXp} XP",
                                                "Next goal: ${khudiLevel.nextLevelXp} XP"
                                            ),
                                            style = TextStyle(fontFamily = currentUiFont, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.85f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Daily Challenge Highlight
                item {
                    Surface3D(
                        onClick = { onStartGame(GameModeId.DAILY_CHALLENGE) },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = if (dailyDone) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        },
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                        elevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("game_card_daily_challenge")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (isEnglish) {
                                        Text(
                                            text = if (dailyDone) "Today's Challenge Completed" else "Today's Challenge (Daily Set)",
                                            style = TextStyle(
                                                fontFamily = currentUiFont,
                                                fontSize = 16.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                    } else {
                                        UrduText(
                                            text = if (dailyDone) "آج کا چیلنج مکمل ہو چکا" else "آج کا چیلنج (یومیہ مشق)",
                                            baseFontSize = 16.5.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = uiText(
                                            "آج کی تاریخ کے ۵ مخصوص سوالات • +۳۰ XP فی سوال",
                                            "5 curated questions for today's date • +30 XP per question"
                                        ),
                                        style = TextStyle(
                                            fontFamily = currentUiFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon3D(
                                    imageVector = if (dailyDone) KalamIcons.VerifiedSeal else KalamIcons.HikmatSpark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    metallicGold = true,
                                    size = 24.dp
                                )
                            }
                        }
                    }
                }

                // 3. Badges Shelf (if any unlocked)
                if (unlockedBadges.isNotEmpty()) {
                    item {
                        CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isEnglish) {
                                    Text(
                                        text = "Unlocked Distinctions (${unlockedBadges.size})",
                                        style = TextStyle(
                                            fontFamily = currentUiFont,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                } else {
                                    UrduText(
                                        text = "حاصل کردہ اعزازات (${unlockedBadges.size})",
                                        baseFontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(unlockedBadges, key = { it.badgeId }) { badge ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Icon3D(
                                                    imageVector = KalamIcons.VerifiedSeal,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    size = 16.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = localizedBadgeTitle(badge, isEnglish),
                                                    style = TextStyle(fontFamily = currentUiFont, fontSize = 12.5.sp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. All 13 Games Grid / List
                item {
                    CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (isEnglish) {
                                Text(
                                    text = "All 13 Literary & Philosophical Challenges",
                                    style = TextStyle(
                                        fontFamily = currentUiFont,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            } else {
                                UrduText(
                                    text = "تمام ۱۳ علمی و ادبی کھیل",
                                    baseFontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = uiText(
                                    "قافیہ و ردیف کے کھیل میں $reviewedProsodyCount مصدقہ غزلیات فعال ہیں؛ تمام کھیل ۱۰۰٪ آف لائن ہیں۔",
                                    "$reviewedProsodyCount reviewed ghazals active in Qafia & Radif Hunter • 100% offline."
                                ),
                                style = TextStyle(
                                    fontFamily = currentUiFont,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                val modes = GameModeId.entries
                items(modes.chunked(2)) { pair ->
                    CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { mode ->
                                GameModeCard(
                                    mode = mode,
                                    isEnglish = isEnglish,
                                    onClick = { onStartGame(mode) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (recentSessions.isNotEmpty()) {
                    item {
                        CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isEnglish) {
                                    Text(
                                        text = "Recent Sessions",
                                        style = TextStyle(
                                            fontFamily = currentUiFont,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                } else {
                                    UrduText(
                                        text = "حالیہ کارکردگی",
                                        baseFontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                recentSessions.take(5).forEach { sess ->
                                    val modeObj = GameModeId.entries.firstOrNull { it.id == sess.gameModeId }
                                    val modeName = if (isEnglish) {
                                        modeObj?.titleEnglish ?: sess.gameModeId
                                    } else {
                                        modeObj?.titleUrdu ?: sess.gameModeId
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "$modeName (${sess.score}/${sess.totalQuestions})",
                                                style = TextStyle(fontFamily = currentUiFont, fontSize = 13.sp)
                                            )
                                            Text(
                                                text = "+${sess.xpEarned} XP",
                                                style = TextStyle(fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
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

@Composable
private fun GameModeCard(
    mode: GameModeId,
    isEnglish: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val currentUiFont = uiFontFamily()
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        elevation = 2.dp,
        modifier = modifier.testTag("game_mode_${mode.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = if (mode.timeLimitSeconds > 0) "${mode.timeLimitSeconds}s" else "+${mode.xpPerCorrect} XP",
                        style = TextStyle(fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Icon3D(
                    imageVector = KalamIcons.QuizScroll,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 18.dp
                )
            }
            if (isEnglish) {
                Text(
                    text = mode.titleEnglish,
                    style = TextStyle(
                        fontFamily = currentUiFont,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.titleUrdu,
                    style = TextStyle(
                        fontFamily = activeUrduFont,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.subtitleEnglish,
                    style = TextStyle(
                        fontFamily = currentUiFont,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = mode.titleUrdu,
                    style = TextStyle(
                        fontFamily = activeUrduFont,
                        fontSize = 14.5.sp,
                        lineHeight = 25.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.titleEnglish,
                    style = TextStyle(fontSize = 10.5.sp, color = MaterialTheme.colorScheme.secondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.subtitleUrdu,
                    style = TextStyle(
                        fontFamily = activeUrduFont,
                        fontSize = 11.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GamePlayRoundScreen(
    round: ActiveGameRoundState,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onTogglePause: () -> Unit,
    onDismissTutorial: () -> Unit,
    onShowTutorial: () -> Unit,
    onTickTimer: () -> Unit,
    onRestart: () -> Unit,
    onQuitRound: () -> Unit,
    onOpenPoem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onQuitRound() }
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val currentUiFont = uiFontFamily()
    val currentUiDir = uiLayoutDirection()

    LaunchedEffect(round.mode, round.isPaused, round.isFinished, round.showTutorial, round.remainingSeconds) {
        if (round.mode.timeLimitSeconds > 0 && !round.isPaused && !round.isFinished && !round.showTutorial && round.remainingSeconds > 0) {
            delay(1000L)
            onTickTimer()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                        if (isEnglish) {
                            Text(
                                text = round.mode.titleEnglish,
                                style = TextStyle(
                                    fontFamily = currentUiFont,
                                    fontSize = 17.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            UrduText(
                                text = round.mode.titleUrdu,
                                baseFontSize = 17.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onQuitRound,
                        modifier = Modifier.testTag("game_play_quit")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrow else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 22.dp
                        )
                    }
                },
                actions = {
                    if (!round.isFinished) {
                        TextButton(
                            onClick = onShowTutorial,
                            modifier = Modifier.testTag("game_tutorial_btn")
                        ) {
                            Text(
                                text = uiText("رہنمائی", "Guide"),
                                style = TextStyle(fontFamily = currentUiFont, fontSize = 12.5.sp)
                            )
                        }
                        TextButton(
                            onClick = onTogglePause,
                            modifier = Modifier.testTag("game_pause_btn")
                        ) {
                            Text(
                                text = if (round.isPaused) uiText("جاری", "Resume") else uiText("وقفہ", "Pause"),
                                style = TextStyle(fontFamily = currentUiFont, fontSize = 12.5.sp)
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
            if (round.questions.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    if (isEnglish) {
                        Text(
                            text = "No questions are currently available for this challenge.",
                            style = TextStyle(fontFamily = currentUiFont, fontSize = 16.sp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        UrduText(
                            text = "اس مشق کے لیے فی الحال سوالات دستیاب نہیں ہیں۔",
                            baseFontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(onClick = onQuitRound) {
                        Text(uiText("واپس جائیں", "Go Back"), style = TextStyle(fontFamily = currentUiFont))
                    }
                }
            } else if (round.isFinished) {
                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                    LazyColumn(
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxSize()
                            .testTag("game_round_summary")
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Icon3D(
                                        imageVector = KalamIcons.VerifiedSeal,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 38.dp
                                    )
                                    if (isEnglish) {
                                        Text(
                                            text = "Round Completed!",
                                            style = TextStyle(
                                                fontFamily = currentUiFont,
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                    } else {
                                        UrduText(
                                            text = "مشق مکمل!",
                                            baseFontSize = 22.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = uiText(
                                            "درست جوابات: ${round.score} از ${round.questions.size}",
                                            "Correct answers: ${round.score} of ${round.questions.size}"
                                        ),
                                        style = TextStyle(fontFamily = currentUiFont, fontSize = 16.sp)
                                    )
                                    Text(
                                        text = uiText(
                                            "حاصل کردہ خودی پوائنٹس: +${round.xpEarned} XP",
                                            "Khudi XP Earned: +${round.xpEarned} XP"
                                        ),
                                        style = TextStyle(
                                            fontFamily = currentUiFont,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                    if (round.newlyUnlockedBadges.isNotEmpty()) {
                                        Text(
                                            text = if (isEnglish) {
                                                "New badges: " + round.newlyUnlockedBadges.joinToString(", ") { localizedBadgeTitle(it, true) }
                                            } else {
                                                "نئے اعزازات: " + round.newlyUnlockedBadges.joinToString("، ") { it.titleUrdu }
                                            },
                                            style = TextStyle(fontFamily = currentUiFont, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        Button(
                                            onClick = onRestart,
                                            modifier = Modifier.testTag("game_play_again_btn")
                                        ) {
                                            Text(uiText("دوبارہ کھیلیں", "Play Again"), style = TextStyle(fontFamily = currentUiFont))
                                        }
                                        OutlinedButton(onClick = onQuitRound) {
                                            Text(uiText("تمام کھیل", "All Games"), style = TextStyle(fontFamily = currentUiFont))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val question = round.questions[round.currentIndex.coerceIn(0, round.questions.lastIndex)]
                val promptText = if (isEnglish) question.promptLabelEnglish else question.promptLabelUrdu
                val mainText = if (isEnglish) question.mainTextEnglish else question.mainTextUrdu
                val subText = if (isEnglish) question.subTextEnglish else question.subTextUrdu
                val activeOptions = if (isEnglish) question.optionsEnglish else question.options
                val explanationText = if (isEnglish) question.explanationEnglish else question.explanationUrdu
                val mainIsRtlUrdu = question.mainTextIsPoetryOrUrdu || !isEnglish || containsArabicScript(mainText)

                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize()
                            .testTag("game_play_list")
                    ) {
                        item {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiText(
                                        "سوال ${round.currentIndex + 1} از ${round.questions.size} • اسکور: ${round.score}",
                                        "Question ${round.currentIndex + 1} of ${round.questions.size} • Score: ${round.score}"
                                    ),
                                    style = TextStyle(fontFamily = currentUiFont, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                )
                                if (round.mode.timeLimitSeconds > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (round.remainingSeconds <= 10) {
                                            MaterialTheme.colorScheme.errorContainer
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        }
                                    ) {
                                        Text(
                                            text = "${round.remainingSeconds}s",
                                            style = TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = uiText("تسلسل: ${round.currentStreak}", "Streak: ${round.currentStreak}"),
                                        style = TextStyle(fontFamily = currentUiFont, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.secondary)
                                    )
                                }
                            }
                        }

                        item {
                            LinearProgressIndicator(
                                progress = { (round.currentIndex + 1).toFloat() / round.questions.size.coerceAtLeast(1) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("game_question_card")
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = promptText,
                                        style = TextStyle(fontFamily = currentUiFont, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.primary)
                                    )
                                    if (mainIsRtlUrdu) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                mainText.lines().forEach { line ->
                                                    UrduText(
                                                        text = line,
                                                        baseFontSize = 19.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = mainText,
                                            style = TextStyle(
                                                fontFamily = currentUiFont,
                                                fontSize = 18.sp,
                                                lineHeight = 25.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    subText?.takeIf { it.isNotBlank() }?.let { sub ->
                                        Text(
                                            text = sub,
                                            style = TextStyle(
                                                fontFamily = currentUiFont,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        activeOptions.forEachIndexed { optIdx, optionText ->
                            item {
                                val answered = round.selectedOptionIndex != null
                                val isChosen = round.selectedOptionIndex == optIdx
                                val isCorrectOption = optIdx == question.correctIndex
                                val bgColor = when {
                                    !answered -> MaterialTheme.colorScheme.surfaceContainerLow
                                    isCorrectOption -> MaterialTheme.colorScheme.primaryContainer
                                    isChosen -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
                                }
                                val optionIsRtlUrdu = question.optionsAreUrduPoetryOrWords || !isEnglish || containsArabicScript(optionText)
                                Surface3D(
                                    onClick = { if (!answered && !round.isPaused) onSelectOption(optIdx) },
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = bgColor,
                                    borderColor = when {
                                        answered && isCorrectOption -> MaterialTheme.colorScheme.primary
                                        answered && isChosen -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                    elevation = 1.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("game_option_$optIdx")
                                ) {
                                    if (optionIsRtlUrdu) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            UrduText(
                                                text = optionText,
                                                baseFontSize = 15.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = optionText,
                                            style = TextStyle(
                                                fontFamily = currentUiFont,
                                                fontSize = 15.5.sp,
                                                lineHeight = 22.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (round.selectedOptionIndex != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        if (isEnglish && !containsArabicScript(explanationText)) {
                                            Text(
                                                text = explanationText,
                                                style = TextStyle(
                                                    fontFamily = currentUiFont,
                                                    fontSize = 14.5.sp,
                                                    lineHeight = 21.sp,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            )
                                        } else {
                                            val expDir = if (isEnglish && !containsArabicScript(explanationText.take(24))) {
                                                LayoutDirection.Ltr
                                            } else {
                                                LayoutDirection.Rtl
                                            }
                                            CompositionLocalProvider(LocalLayoutDirection provides expDir) {
                                                Text(
                                                    text = explanationText,
                                                    style = TextStyle(
                                                        fontFamily = if (isEnglish) currentUiFont else activeUrduFont,
                                                        fontSize = 14.sp,
                                                        lineHeight = 24.sp,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                )
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (!question.sourcePoemId.isNullOrBlank()) {
                                                OutlinedButton(
                                                    onClick = { onOpenPoem(question.sourcePoemId) },
                                                    modifier = Modifier.testTag("game_open_source_poem")
                                                ) {
                                                    Text(
                                                        text = uiText("متعلقہ کلام پڑھیں", "Read Source Poem"),
                                                        style = TextStyle(fontFamily = currentUiFont, fontSize = 12.5.sp)
                                                    )
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.width(1.dp))
                                            }
                                            Button(
                                                onClick = onNextQuestion,
                                                modifier = Modifier.testTag("game_next_question_btn")
                                            ) {
                                                Text(
                                                    text = if (round.currentIndex >= round.questions.lastIndex) {
                                                        uiText("نتیجہ دیکھیں", "See Results")
                                                    } else {
                                                        uiText("اگلا سوال ←", "Next Question →")
                                                    },
                                                    style = TextStyle(fontFamily = currentUiFont, fontSize = 13.5.sp)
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

    if (round.showTutorial) {
        AlertDialog(
            onDismissRequest = onDismissTutorial,
            confirmButton = {
                Button(
                    onClick = onDismissTutorial,
                    modifier = Modifier.testTag("game_tutorial_confirm")
                ) {
                    Text(uiText("سمجھ گیا، شروع کریں", "Got it, Start"), style = TextStyle(fontFamily = currentUiFont))
                }
            },
            title = {
                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                    if (isEnglish) {
                        Text(
                            text = round.mode.titleEnglish,
                            style = TextStyle(fontFamily = currentUiFont, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        )
                    } else {
                        UrduText(text = round.mode.titleUrdu, baseFontSize = 19.sp)
                    }
                }
            },
            text = {
                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                    if (isEnglish) {
                        Text(
                            text = round.mode.tutorialEnglish,
                            style = TextStyle(fontFamily = currentUiFont, fontSize = 15.sp, lineHeight = 22.sp)
                        )
                    } else {
                        UrduText(text = round.mode.tutorialUrdu, baseFontSize = 15.sp)
                    }
                }
            }
        )
    }

    if (round.isPaused && !round.isFinished) {
        AlertDialog(
            onDismissRequest = onTogglePause,
            confirmButton = {
                Button(
                    onClick = onTogglePause,
                    modifier = Modifier.testTag("game_resume_btn")
                ) {
                    Text(uiText("دوبارہ جاری کریں", "Resume"), style = TextStyle(fontFamily = currentUiFont))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onQuitRound,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(uiText("مشق ختم کریں", "End Round"), style = TextStyle(fontFamily = currentUiFont))
                }
            },
            title = {
                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                    if (isEnglish) {
                        Text(
                            text = "Round Paused",
                            style = TextStyle(fontFamily = currentUiFont, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        )
                    } else {
                        UrduText(text = "مشق عارضی طور پر موقوف ہے", baseFontSize = 18.sp)
                    }
                }
            },
            text = {
                CompositionLocalProvider(LocalLayoutDirection provides currentUiDir) {
                    if (isEnglish) {
                        Text(
                            text = "Tap Resume whenever you are ready to continue from this question.",
                            style = TextStyle(fontFamily = currentUiFont, fontSize = 14.5.sp, lineHeight = 21.sp)
                        )
                    } else {
                        UrduText(text = "جب چاہیں دوبارہ جاری کریں دبا کر وہیں سے آگے بڑھیں۔", baseFontSize = 14.sp)
                    }
                }
            }
        )
    }
}
