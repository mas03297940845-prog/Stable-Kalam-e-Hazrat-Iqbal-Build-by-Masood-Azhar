package com.example.ui

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.KalamLanguage
import com.example.model.NavDockPosition
import com.example.model.ReadingSurfaceMode
import com.example.ui.components.Icon3D
import com.example.ui.components.Kalam3DThuluthMedallion
import com.example.ui.components.Kalam3DTitleHeader
import com.example.ui.components.KalamIcons
import com.example.ui.components.KalamTopHeaderBar
import com.example.ui.components.StartupSplashOverlay
import com.example.ui.components.UrduText
import com.example.ui.components.WhatsAppDeveloperContactCard
import com.example.ui.components.pressScale3D
import com.example.ui.screens.AboutTabScreen
import com.example.ui.screens.BaitBaziQuizScreen
import com.example.ui.screens.BiographyScreen
import com.example.ui.screens.ConceptLexiconScreen
import com.example.ui.screens.CoupletDeckScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JavidNamaJourneyScreen
import com.example.ui.screens.KalamListScreen
import com.example.ui.screens.LearningPathsScreen
import com.example.ui.screens.LughatFlashcardsScreen
import com.example.ui.screens.MemorizationScreen
import com.example.ui.screens.NastaliqQaScreen
import com.example.ui.screens.PoemDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SharhCoverageDashboardScreen
import com.example.ui.screens.SourcesAndCreditsScreen
import com.example.ui.theme.KalamTheme
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalReduceEffects
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.ui.viewmodel.KalamViewModel
import kotlinx.coroutines.launch

object KalamRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_COUPLET_DECK = "couplet_deck"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_FAVORITES = "favorites"
    const val ROUTE_ABOUT = "about"
    const val ROUTE_URDU_KALAM = "urdu_kalam"
    const val ROUTE_PERSIAN_KALAM = "persian_kalam"
    const val ROUTE_BIOGRAPHY = "biography"
    const val ROUTE_BIOGRAPHY_SECTION = "biography/{sectionId}"
    const val ROUTE_CONCEPTS = "concepts"
    const val ROUTE_CONCEPT_DETAIL = "concepts/{conceptId}"
    const val ROUTE_QUIZ = "quiz"
    const val ROUTE_POEM_DETAIL = "poem/{poemId}"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_SOURCES_CREDITS = "sources_credits"
    const val ROUTE_SHARH_COVERAGE = "sharh_coverage"
    const val ROUTE_NASTALIQ_QA = "nastaliq_qa"
    const val ROUTE_MEMORIZATION = "memorization"
    const val ROUTE_LUGHAT_CARDS = "lughat_cards"
    const val ROUTE_COURSES = "courses"
    const val ROUTE_JAVID_JOURNEY = "javid_journey"
    const val ROUTE_GAMES_HUB = "games_hub"

    fun poemDetail(poemId: String) = "poem/$poemId"
    fun biographySection(sectionId: String) = "biography/$sectionId"
    fun conceptDetail(conceptId: String) = "concepts/$conceptId"
}

private data class TopLevelDestination(
    val route: String,
    val labelUrdu: String,
    val labelEnglish: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

// Clean 5-item floating dock: Home -> Deck -> Search -> Favorites -> About
private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = KalamRoutes.ROUTE_HOME,
        labelUrdu = "کتب خانہ",
        labelEnglish = "Library",
        selectedIcon = KalamIcons.KutubKhanaSelected,
        unselectedIcon = KalamIcons.KutubKhana,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = KalamRoutes.ROUTE_COUPLET_DECK,
        labelUrdu = "محفل",
        labelEnglish = "Deck",
        selectedIcon = KalamIcons.DeckCards,
        unselectedIcon = KalamIcons.DeckCards,
        testTag = "nav_deck"
    ),
    TopLevelDestination(
        route = KalamRoutes.ROUTE_SEARCH,
        labelUrdu = "تلاش",
        labelEnglish = "Search",
        selectedIcon = KalamIcons.TalashSelected,
        unselectedIcon = KalamIcons.Talash,
        testTag = "nav_search"
    ),
    TopLevelDestination(
        route = KalamRoutes.ROUTE_FAVORITES,
        labelUrdu = "پسندیدہ",
        labelEnglish = "Saved",
        selectedIcon = KalamIcons.PasandeedaSelected,
        unselectedIcon = KalamIcons.Pasandeeda,
        testTag = "nav_favorites"
    ),
    TopLevelDestination(
        route = KalamRoutes.ROUTE_ABOUT,
        labelUrdu = "تعارف",
        labelEnglish = "About",
        selectedIcon = KalamIcons.TaarufSelected,
        unselectedIcon = KalamIcons.Taaruf,
        testTag = "nav_about"
    )
)

@Composable
fun KalamApp(
    viewModel: KalamViewModel,
    systemInDarkTheme: Boolean,
    initialPoemId: String? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val effectiveDark = when (uiState.preferences.surfaceMode) {
        ReadingSurfaceMode.DARK -> true
        ReadingSurfaceMode.LIGHT, ReadingSurfaceMode.SEPIA -> false
        ReadingSurfaceMode.SYSTEM -> systemInDarkTheme
    }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: KalamRoutes.ROUTE_HOME
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val systemAnimDisabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    var showLogoPreview by remember { mutableStateOf(false) }
    var splashDismissed by rememberSaveable { mutableStateOf(false) }
    var splashFastMode by rememberSaveable { mutableStateOf(true) }
    var splashDecisionMade by rememberSaveable { mutableStateOf(false) }
    var handledInitialPoemId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.preferencesLoaded, initialPoemId, systemAnimDisabled) {
        if (splashDecisionMade || !uiState.preferencesLoaded) return@LaunchedEffect
        splashDecisionMade = true
        if (!initialPoemId.isNullOrBlank() || systemAnimDisabled) {
            splashDismissed = true
            viewModel.markSplashSeen(BuildConfig.VERSION_CODE)
        } else {
            val isFirstOrUpdated = uiState.preferences.lastSplashedVersionCode != BuildConfig.VERSION_CODE
            splashFastMode = !isFirstOrUpdated
            if (isFirstOrUpdated) {
                viewModel.markSplashSeen(BuildConfig.VERSION_CODE)
            }
        }
    }

    val showSplash = !splashDismissed && !systemAnimDisabled && initialPoemId.isNullOrBlank()

    LaunchedEffect(initialPoemId) {
        if (!initialPoemId.isNullOrBlank() && initialPoemId != handledInitialPoemId) {
            handledInitialPoemId = initialPoemId
            splashDismissed = true
            navController.navigate(KalamRoutes.poemDetail(initialPoemId)) {
                launchSingleTop = true
            }
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val whatsAppMissingMsg = if (uiState.preferences.appLanguage == AppLanguage.ENGLISH) {
        "WhatsApp is not installed on this device."
    } else {
        "اس ڈیوائس پر واٹس ایپ انسٹال نہیں ہے۔"
    }
    val showWhatsAppUnavailable: () -> Unit = {
        scope.launch {
            snackbarHostState.showSnackbar(whatsAppMissingMsg)
        }
    }

    val isFullScreenRoute = currentRoute.startsWith("poem/") ||
        currentRoute == KalamRoutes.ROUTE_SETTINGS ||
        currentRoute == KalamRoutes.ROUTE_CONCEPTS ||
        currentRoute.startsWith("concepts/") ||
        currentRoute == KalamRoutes.ROUTE_QUIZ ||
        currentRoute == KalamRoutes.ROUTE_SOURCES_CREDITS ||
        currentRoute == KalamRoutes.ROUTE_SHARH_COVERAGE ||
        currentRoute == KalamRoutes.ROUTE_NASTALIQ_QA ||
        currentRoute == KalamRoutes.ROUTE_MEMORIZATION ||
        currentRoute == KalamRoutes.ROUTE_LUGHAT_CARDS ||
        currentRoute == KalamRoutes.ROUTE_COURSES ||
        currentRoute == KalamRoutes.ROUTE_JAVID_JOURNEY ||
        currentRoute == KalamRoutes.ROUTE_GAMES_HUB

    val navigateTopLevel: (String) -> Unit = { targetRoute ->
        if (currentRoute != targetRoute) {
            navController.navigate(targetRoute) {
                popUpTo(KalamRoutes.ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    KalamTheme(
        surfaceMode = uiState.preferences.surfaceMode,
        systemInDarkTheme = systemInDarkTheme,
        dynamicColor = uiState.preferences.useDynamicWallpaperColors,
        urduFontOption = uiState.preferences.selectedFont,
        fontScale = uiState.preferences.fontScale,
        lineSpacingMultiplier = uiState.preferences.lineSpacingMultiplier,
        reduceEffects = uiState.preferences.reduceEffects,
        appLanguage = uiState.preferences.appLanguage
    ) {
        val activeFont = LocalUrduFontSettings.current.fontFamily
        val uiFont = uiFontFamily()
        val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
        val layoutDir = uiLayoutDirection()

        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Box(modifier = Modifier.fillMaxSize()) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = !isFullScreenRoute && !showSplash,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(310.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 16.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Kalam3DThuluthMedallion(size = 76.dp, isRoundedSquare = true)
                                Spacer(modifier = Modifier.height(8.dp))
                                Kalam3DTitleHeader(
                                    titleFontSize = 22.sp,
                                    titleColor = MaterialTheme.colorScheme.primary,
                                    subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("اردو کلام", "Urdu Kalam"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = if (isEnglish) 15.sp else 16.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_URDU_KALAM,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.UrduDiwan,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    viewModel.updateUrduBookFilter(null)
                                    navController.navigate(KalamRoutes.ROUTE_URDU_KALAM)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("فارسی کلام", "Persian Kalam"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = if (isEnglish) 15.sp else 16.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_PERSIAN_KALAM,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.QalamReed,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    viewModel.updatePersianBookFilter(null)
                                    navController.navigate(KalamRoutes.ROUTE_PERSIAN_KALAM)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("محفلِ اشعار", "Couplet Deck"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_COUPLET_DECK,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.DeckCards,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navigateTopLevel(KalamRoutes.ROUTE_COUPLET_DECK)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("اقبالیاتی اصطلاحات", "Concept Lexicon"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_CONCEPTS,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.ConceptLamp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_CONCEPTS)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("بیت بازی مشق", "Bait-Bazi Practice"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_QUIZ,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.QuizScroll,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_QUIZ)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("حفظِ کلام", "Memorization"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_MEMORIZATION,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.ShamsaBookmark,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_MEMORIZATION)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("فرہنگ کارڈز", "Vocabulary Flashcards"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_LUGHAT_CARDS,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.LughatBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_LUGHAT_CARDS)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("راہِ اقبال (نصاب)", "Learning Paths"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_COURSES,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.QalamNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_COURSES)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("سفرِ جاوید نامہ", "Javid Nama Journey"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_JAVID_JOURNEY,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.HikmatSpark,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_JAVID_JOURNEY)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("کھیل و آزمائش (۱۳ کھیل)", "Literary Games (13)"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_GAMES_HUB,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.QuizScroll,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_GAMES_HUB)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            // Verified Biography Sections Menu
                            Text(
                                text = uiText("سوانحِ حیاتِ اقبالؒ", "Biography of Iqbal"),
                                style = TextStyle(
                                    fontFamily = uiFont,
                                    fontSize = 16.sp,
                                    lineHeight = if (isEnglish) 22.sp else 28.sp,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 6.dp)
                            )
                            uiState.biographySections.forEach { section ->
                                val secTitle = if (isEnglish) section.titleEnglish else section.titleUrdu
                                NavigationDrawerItem(
                                    label = {
                                        Text(
                                            text = "${section.order}. $secTitle",
                                            style = TextStyle(
                                                fontFamily = uiFont,
                                                fontSize = if (isEnglish) 13.5.sp else 13.sp,
                                                lineHeight = if (isEnglish) 20.sp else 24.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    selected = false,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        navController.navigate(KalamRoutes.biographySection(section.id)) {
                                            launchSingleTop = true
                                        }
                                    },
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp)
                                        .testTag("drawer_bio_${section.id}")
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("خطوط و ترتیبات", "Typography & Settings"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_SETTINGS,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.CalligraphyNib,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        metallicGold = true,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_SETTINGS)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("ماخذ و حقوق", "Sources & Credits"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_SOURCES_CREDITS,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.VerifiedSeal,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(KalamRoutes.ROUTE_SOURCES_CREDITS)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = uiText("تعارف و ورژن", "About & Version"),
                                        style = TextStyle(fontFamily = uiFont, fontSize = 15.sp)
                                    )
                                },
                                selected = currentRoute == KalamRoutes.ROUTE_ABOUT,
                                icon = {
                                    Icon3D(
                                        imageVector = KalamIcons.Taaruf,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = 21.dp
                                    )
                                },
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navigateTopLevel(KalamRoutes.ROUTE_ABOUT)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                                WhatsAppDeveloperContactCard(onLaunchError = showWhatsAppUnavailable)
                            }
                        }
                    }
                }
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 600.dp
                    val navDockPos = uiState.preferences.navDockPosition

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            if (!isFullScreenRoute) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    KalamTopHeaderBar(
                                        surfaceMode = uiState.preferences.surfaceMode,
                                        effectiveDark = effectiveDark,
                                        onCycleSurfaceMode = { viewModel.cycleSurfaceMode(effectiveDark) },
                                        onOpenMenu = { scope.launch { drawerState.open() } },
                                        onOpenLogoPreview = { showLogoPreview = true }
                                    )
                                    if (!useNavigationRail && navDockPos == NavDockPosition.TOP) {
                                        KalamLiquidGlassNavDock(
                                            currentRoute = currentRoute,
                                            onSelectRoute = navigateTopLevel,
                                            isBottom = false
                                        )
                                    }
                                }
                            }
                        },
                        bottomBar = {
                            if (!isFullScreenRoute && !useNavigationRail && navDockPos == NavDockPosition.BOTTOM) {
                                KalamLiquidGlassNavDock(
                                    currentRoute = currentRoute,
                                    onSelectRoute = navigateTopLevel,
                                    isBottom = true
                                )
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (!isFullScreenRoute && useNavigationRail) {
                                NavigationRail {
                                    topLevelDestinations.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        val destLabel = if (isEnglish) dest.labelEnglish else dest.labelUrdu
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(dest.route) },
                                            icon = {
                                                Icon3D(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = destLabel,
                                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    size = 22.dp
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = destLabel,
                                                    style = TextStyle(
                                                        fontFamily = uiFont,
                                                        fontSize = 11.sp,
                                                        lineHeight = if (isEnglish) 15.sp else 20.sp
                                                    )
                                                )
                                            },
                                            modifier = Modifier.testTag("${dest.testTag}_rail")
                                        )
                                    }
                                }
                            }

                            val iosFluidEase = remember { CubicBezierEasing(0.32f, 0.72f, 0f, 1f) }
                            NavHost(
                                navController = navController,
                                startDestination = KalamRoutes.ROUTE_HOME,
                                enterTransition = {
                                    slideInHorizontally(
                                        animationSpec = tween(280, easing = iosFluidEase)
                                    ) { -it / 4 } + fadeIn(tween(240, easing = iosFluidEase))
                                },
                                exitTransition = {
                                    slideOutHorizontally(
                                        animationSpec = tween(280, easing = iosFluidEase)
                                    ) { it / 8 } + fadeOut(tween(200, easing = iosFluidEase))
                                },
                                popEnterTransition = {
                                    slideInHorizontally(
                                        animationSpec = tween(280, easing = iosFluidEase)
                                    ) { it / 4 } + fadeIn(tween(240, easing = iosFluidEase))
                                },
                                popExitTransition = {
                                    slideOutHorizontally(
                                        animationSpec = tween(260, easing = iosFluidEase)
                                    ) { -it / 4 } + fadeOut(tween(200, easing = iosFluidEase))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                composable(
                                    route = KalamRoutes.ROUTE_HOME,
                                    enterTransition = { fadeIn(tween(220, easing = iosFluidEase)) },
                                    exitTransition = { fadeOut(tween(180, easing = iosFluidEase)) }
                                ) {
                                    HomeScreen(
                                        urduBooks = uiState.urduBooks,
                                        persianBooks = uiState.persianBooks,
                                        bookProgressById = uiState.bookProgressById,
                                        streakStatus = uiState.streakStatus,
                                        featuredCouplet = uiState.featuredCouplet,
                                        lastReadPoem = uiState.lastReadPoem,
                                        onRefreshFeaturedCouplet = viewModel::refreshFeaturedCouplet,
                                        onFormalCopySnackbar = {
                                            val copiedMsg = if (uiState.preferences.appLanguage == AppLanguage.ENGLISH) {
                                                "Couplet copied with attribution"
                                            } else {
                                                "شعر مع حوالہ کاپی ہو گیا"
                                            }
                                            scope.launch {
                                                snackbarHostState.showSnackbar(copiedMsg)
                                            }
                                        },
                                        onOpenBook = { lang, bookUrdu ->
                                            if (lang == KalamLanguage.URDU) {
                                                viewModel.updateUrduBookFilter(bookUrdu)
                                                viewModel.updateUrduCategoryFilter(null)
                                                navController.navigate(KalamRoutes.ROUTE_URDU_KALAM)
                                            } else {
                                                viewModel.updatePersianBookFilter(bookUrdu)
                                                viewModel.updatePersianCategoryFilter(null)
                                                navController.navigate(KalamRoutes.ROUTE_PERSIAN_KALAM)
                                            }
                                        },
                                        onOpenUrduKalam = {
                                            viewModel.updateUrduBookFilter(null)
                                            navController.navigate(KalamRoutes.ROUTE_URDU_KALAM)
                                        },
                                        onOpenPersianKalam = {
                                            viewModel.updatePersianBookFilter(null)
                                            navController.navigate(KalamRoutes.ROUTE_PERSIAN_KALAM)
                                        },
                                        onOpenSearch = { navigateTopLevel(KalamRoutes.ROUTE_SEARCH) },
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onOpenDeckMood = { mood ->
                                            viewModel.selectDeckMood(mood)
                                            navigateTopLevel(KalamRoutes.ROUTE_COUPLET_DECK)
                                        },
                                        onOpenConcepts = { navController.navigate(KalamRoutes.ROUTE_CONCEPTS) },
                                        onOpenBiography = { navController.navigate(KalamRoutes.ROUTE_BIOGRAPHY) },
                                        onOpenBiographySection = { secId ->
                                            navController.navigate(KalamRoutes.biographySection(secId))
                                        },
                                        onOpenQuiz = { navController.navigate(KalamRoutes.ROUTE_QUIZ) },
                                        dueMemoryCount = uiState.dueMemoryCount,
                                        dueWordsCount = uiState.dueWordsCount,
                                        onOpenMemorization = { navController.navigate(KalamRoutes.ROUTE_MEMORIZATION) },
                                        onOpenLughatCards = { navController.navigate(KalamRoutes.ROUTE_LUGHAT_CARDS) },
                                         onOpenCourses = { navController.navigate(KalamRoutes.ROUTE_COURSES) },
                                        onOpenJavidJourney = { navController.navigate(KalamRoutes.ROUTE_JAVID_JOURNEY) },
                                        onOpenGamesHub = { navController.navigate(KalamRoutes.ROUTE_GAMES_HUB) },
                                        showSpecialDaysBanner = uiState.preferences.showSpecialDaysBanner
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_COUPLET_DECK,
                                    enterTransition = { fadeIn(tween(150)) },
                                    exitTransition = { fadeOut(tween(120)) }
                                ) {
                                    CoupletDeckScreen(
                                        deck = uiState.coupletDeck,
                                        selectedMood = uiState.deckMood,
                                        selectedLanguage = uiState.deckLanguageFilter,
                                        favoriteVerseIds = uiState.favoriteVerseIds,
                                        verseNotesById = uiState.verseNotesById,
                                        surfaceMode = uiState.preferences.surfaceMode,
                                        effectiveDark = effectiveDark,
                                        onSelectMood = viewModel::selectDeckMood,
                                        onSelectLanguage = viewModel::setDeckLanguageFilter,
                                        onReshuffle = viewModel::reshuffleDeck,
                                        onToggleFavoriteVerse = viewModel::toggleFavoriteVerse,
                                        onSaveNote = viewModel::savePersonalNote,
                                        onLookupWord = { word, verse, lang ->
                                            viewModel.lookupWord(word, verse, lang)
                                        },
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onShowMessage = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_SEARCH,
                                    enterTransition = { fadeIn(tween(150)) },
                                    exitTransition = { fadeOut(tween(120)) }
                                ) {
                                    SearchScreen(
                                        query = uiState.searchQuery,
                                        languageFilter = uiState.searchLanguageFilter,
                                        bookFilter = uiState.searchBookFilter,
                                        categoryFilter = uiState.searchCategoryFilter,
                                        allBooks = uiState.allBooks,
                                        results = uiState.searchResults,
                                        radifGroups = uiState.radifGroups,
                                        favoritePoemIds = uiState.favoritePoemIds,
                                        onQueryChange = viewModel::updateSearchQuery,
                                        onLanguageFilterChange = viewModel::updateSearchLanguageFilter,
                                        onBookFilterChange = viewModel::updateSearchBookFilter,
                                        onCategoryFilterChange = viewModel::updateSearchCategoryFilter,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onToggleFavoritePoem = viewModel::toggleFavoritePoem,
                                        snippetResults = uiState.searchSnippetResults,
                                        recentSearches = uiState.recentSearches,
                                        poemIdsWithSharh = uiState.poemIdsWithSharh,
                                        useUrduNumerals = uiState.preferences.useUrduNumerals,
                                        onSubmitSearch = viewModel::recordRecentSearch,
                                        onDeleteRecentSearch = viewModel::deleteRecentSearch,
                                        onClearRecentSearches = viewModel::clearRecentSearches
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_FAVORITES,
                                    enterTransition = { fadeIn(tween(150)) },
                                    exitTransition = { fadeOut(tween(120)) }
                                ) {
                                    FavoritesScreen(
                                        bookmarkedVerses = uiState.bookmarkedVerses,
                                        bookmarkedPoems = uiState.bookmarkedPoems,
                                        byaazDetails = uiState.byaazDetails,
                                        annotatedVerses = uiState.annotatedVerses,
                                        showUrduForPersian = uiState.preferences.showUrduTranslationForPersian,
                                        showEnglishTranslation = uiState.preferences.showEnglishTranslation,
                                        onRemoveVerseBookmark = viewModel::removeFavoriteVerse,
                                        onUpdateVerseNote = viewModel::updateVerseNote,
                                        onTogglePoemBookmark = viewModel::toggleFavoritePoem,
                                        onCreateByaazCollection = viewModel::createByaazCollection,
                                        onDeleteByaazCollection = viewModel::deleteByaazCollection,
                                        onRemoveVerseFromByaaz = viewModel::removeVerseFromByaaz,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onOpenQuiz = { navController.navigate(KalamRoutes.ROUTE_QUIZ) },
                                        onLookupWord = { word, verse, lang ->
                                            viewModel.lookupWord(word, verse, lang)
                                        }
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_ABOUT,
                                    enterTransition = { fadeIn(tween(150)) },
                                    exitTransition = { fadeOut(tween(120)) }
                                ) {
                                    AboutTabScreen(
                                        surfaceMode = uiState.preferences.surfaceMode,
                                        useDynamicColors = uiState.preferences.useDynamicWallpaperColors,
                                        selectedFont = uiState.preferences.selectedFont,
                                        fontScale = uiState.preferences.fontScale,
                                        lineSpacingMultiplier = uiState.preferences.lineSpacingMultiplier,
                                        showUrduForPersian = uiState.preferences.showUrduTranslationForPersian,
                                        showEnglishTranslation = uiState.preferences.showEnglishTranslation,
                                        dailyNotificationEnabled = uiState.preferences.dailyNotificationEnabled,
                                        onSelectSurfaceMode = viewModel::setSurfaceMode,
                                        onToggleDynamicColors = viewModel::setUseDynamicColors,
                                        onSelectFont = viewModel::setUrduFont,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onLineSpacingChange = viewModel::setLineSpacingMultiplier,
                                        onToggleUrduForPersian = viewModel::setShowUrduForPersian,
                                        onToggleEnglishTranslation = viewModel::setShowEnglishTranslation,
                                        onToggleDailyNotification = { enabled -> viewModel.setDailyNotification(enabled) },
                                        onOpenBiography = { navController.navigate(KalamRoutes.ROUTE_BIOGRAPHY) },
                                        onOpenCoupletDeck = { navigateTopLevel(KalamRoutes.ROUTE_COUPLET_DECK) },
                                        onOpenConcepts = { navController.navigate(KalamRoutes.ROUTE_CONCEPTS) },
                                        onWhatsAppError = showWhatsAppUnavailable,
                                        useUrduNumerals = uiState.preferences.useUrduNumerals,
                                        onToggleUrduNumerals = viewModel::setUseUrduNumerals,
                                        navDockPosition = uiState.preferences.navDockPosition,
                                        onSelectNavDockPosition = viewModel::setNavDockPosition,
                                        reduceEffects = uiState.preferences.reduceEffects,
                                        onToggleReduceEffects = viewModel::setReduceEffects,
                                        widgetAutoRefreshOnUnlock = uiState.preferences.widgetAutoRefreshOnUnlock,
                                        onToggleWidgetAutoRefresh = viewModel::setWidgetAutoRefreshOnUnlock,
                                        showSpecialDaysBanner = uiState.preferences.showSpecialDaysBanner,
                                        onToggleShowSpecialDaysBanner = viewModel::setShowSpecialDaysBanner,
                                        onOpenSourcesCredits = { navController.navigate(KalamRoutes.ROUTE_SOURCES_CREDITS) },
                                        onOpenSharhCoverage = { navController.navigate(KalamRoutes.ROUTE_SHARH_COVERAGE) },
                                        appLanguage = uiState.preferences.appLanguage,
                                        onSelectAppLanguage = viewModel::setAppLanguage
                                    )
                                }

                                composable(KalamRoutes.ROUTE_URDU_KALAM) {
                                    KalamListScreen(
                                        language = KalamLanguage.URDU,
                                        books = uiState.urduBookTitles,
                                        selectedBook = uiState.urduBookFilter,
                                        poems = uiState.urduPoems,
                                        selectedCategory = uiState.urduCategoryFilter,
                                        favoritePoemIds = uiState.favoritePoemIds,
                                        onSelectBook = viewModel::updateUrduBookFilter,
                                        onSelectCategory = viewModel::updateUrduCategoryFilter,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onToggleFavoritePoem = viewModel::toggleFavoritePoem,
                                        onBack = { navController.popBackStack() },
                                        poemIdsWithSharh = uiState.poemIdsWithSharh,
                                        useUrduNumerals = uiState.preferences.useUrduNumerals
                                    )
                                }

                                composable(KalamRoutes.ROUTE_PERSIAN_KALAM) {
                                    KalamListScreen(
                                        language = KalamLanguage.PERSIAN,
                                        books = uiState.persianBookTitles,
                                        selectedBook = uiState.persianBookFilter,
                                        poems = uiState.persianPoems,
                                        selectedCategory = uiState.persianCategoryFilter,
                                        favoritePoemIds = uiState.favoritePoemIds,
                                        onSelectBook = viewModel::updatePersianBookFilter,
                                        onSelectCategory = viewModel::updatePersianCategoryFilter,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onToggleFavoritePoem = viewModel::toggleFavoritePoem,
                                        onBack = { navController.popBackStack() },
                                        poemIdsWithSharh = uiState.poemIdsWithSharh,
                                        useUrduNumerals = uiState.preferences.useUrduNumerals
                                    )
                                }

                                composable(KalamRoutes.ROUTE_BIOGRAPHY) {
                                    BiographyScreen(
                                        sections = uiState.biographySections,
                                        onOpenBook = { bookUrdu ->
                                            if (bookUrdu in uiState.urduBookTitles) {
                                                viewModel.updateUrduBookFilter(bookUrdu)
                                                viewModel.updateUrduCategoryFilter(null)
                                                navController.navigate(KalamRoutes.ROUTE_URDU_KALAM)
                                            } else {
                                                viewModel.updatePersianBookFilter(bookUrdu)
                                                viewModel.updatePersianCategoryFilter(null)
                                                navController.navigate(KalamRoutes.ROUTE_PERSIAN_KALAM)
                                            }
                                        },
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) }
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_BIOGRAPHY_SECTION,
                                    arguments = listOf(navArgument("sectionId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val sectionId = backStackEntry.arguments?.getString("sectionId")
                                    BiographyScreen(
                                        sections = uiState.biographySections,
                                        initialSectionId = sectionId,
                                        onOpenBook = { bookUrdu ->
                                            if (bookUrdu in uiState.urduBookTitles) {
                                                viewModel.updateUrduBookFilter(bookUrdu)
                                                viewModel.updateUrduCategoryFilter(null)
                                                navController.navigate(KalamRoutes.ROUTE_URDU_KALAM)
                                            } else {
                                                viewModel.updatePersianBookFilter(bookUrdu)
                                                viewModel.updatePersianCategoryFilter(null)
                                                navController.navigate(KalamRoutes.ROUTE_PERSIAN_KALAM)
                                            }
                                        },
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) }
                                    )
                                }


                                composable(KalamRoutes.ROUTE_CONCEPTS) {
                                    ConceptLexiconScreen(
                                        concepts = uiState.conceptsLexicon,
                                        onLookupCouplet = viewModel::getVerseWithPoem,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_CONCEPT_DETAIL,
                                    arguments = listOf(navArgument("conceptId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val conceptId = backStackEntry.arguments?.getString("conceptId")
                                    ConceptLexiconScreen(
                                        concepts = uiState.conceptsLexicon,
                                        onLookupCouplet = viewModel::getVerseWithPoem,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onBack = { navController.popBackStack() },
                                        initialConceptId = conceptId
                                    )
                                }

                                composable(KalamRoutes.ROUTE_QUIZ) {
                                    BaitBaziQuizScreen(
                                        readPoemsCount = uiState.readPoemIds.size,
                                        onGenerateQuestions = { viewModel.buildBaitBaziQuestions(5) },
                                        onOpenUrduKalam = {
                                            viewModel.updateUrduBookFilter(null)
                                            navController.navigate(KalamRoutes.ROUTE_URDU_KALAM)
                                        },
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(
                                    route = KalamRoutes.ROUTE_POEM_DETAIL,
                                    arguments = listOf(navArgument("poemId") { type = NavType.StringType })
                                ) { backStackEntry ->
                                    val poemId = backStackEntry.arguments?.getString("poemId").orEmpty()
                                    val poem = viewModel.getPoemById(poemId)
                                    val sharhEntries by remember(poemId) {
                                        viewModel.observeSharhForPoem(poemId)
                                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                                    if (poem != null) {
                                        PoemDetailScreen(
                                            poem = poem,
                                            bookPoems = viewModel.getPoemsInBook(poem.bookUrdu),
                                            historicalStory = viewModel.getHistoricalStory(poem.id),
                                            verifiedYoutubeLink = viewModel.getVerifiedYoutubeLink(poem.id),
                                            closingReflectionQuestion = viewModel.getClosingReflectionQuestion(poem),
                                            isPoemBookmarked = uiState.favoritePoemIds.contains(poem.id),
                                            favoriteVerseIds = uiState.favoriteVerseIds,
                                            verseNotesById = uiState.verseNotesById,
                                            byaazCollections = uiState.byaazCollections,
                                            byaazItems = uiState.byaazItems,
                                            surfaceMode = uiState.preferences.surfaceMode,
                                            effectiveDark = effectiveDark,
                                            showUrduForPersian = uiState.preferences.showUrduTranslationForPersian,
                                            showEnglishTranslation = uiState.preferences.showEnglishTranslation,
                                            onMarkPoemAsRead = viewModel::markPoemAsRead,
                                            onToggleShowUrduForPersian = viewModel::setShowUrduForPersian,
                                            onToggleShowEnglish = viewModel::setShowEnglishTranslation,
                                            onTogglePoemBookmark = { viewModel.toggleFavoritePoem(poem.id) },
                                            onToggleVerseBookmark = viewModel::toggleFavoriteVerse,
                                            onSavePersonalNote = viewModel::savePersonalNote,
                                            onCreateByaazCollection = viewModel::createByaazCollection,
                                            onAddVerseToByaaz = viewModel::addVerseToByaaz,
                                            onRemoveVerseFromByaaz = viewModel::removeVerseFromByaaz,
                                            onLookupWord = { word, verse ->
                                                viewModel.lookupWord(word, verse, poem.language)
                                            },
                                            onNavigateToPoem = { targetId ->
                                                navController.navigate(KalamRoutes.poemDetail(targetId)) {
                                                    popUpTo(KalamRoutes.ROUTE_POEM_DETAIL) { inclusive = true }
                                                    launchSingleTop = true
                                                }
                                            },
                                            onBack = { navController.popBackStack() },
                                            sharhEntries = sharhEntries,
                                            conceptsLexicon = uiState.conceptsLexicon,
                                            sourcesManifest = uiState.sourcesManifest,
                                            useUrduNumerals = uiState.preferences.useUrduNumerals,
                                            onSaveCorrectionDraft = viewModel::saveCorrectionDraft,
                                            onOpenConcept = { conceptId ->
                                                navController.navigate(KalamRoutes.conceptDetail(conceptId))
                                            },
                                            onOpenBiographySection = { secId ->
                                                navController.navigate(KalamRoutes.biographySection(secId))
                                            },
                                            onOpenSourcesCredits = {
                                                navController.navigate(KalamRoutes.ROUTE_SOURCES_CREDITS)
                                            },
                                            onAddVerseToMemory = { verse -> viewModel.addVerseToMemory(verse, poem.id) },
                                            onSaveWordCard = viewModel::saveWordToFlashcards
                                        )
                                    }
                                }

                                composable(KalamRoutes.ROUTE_SETTINGS) {
                                    SettingsScreen(
                                        surfaceMode = uiState.preferences.surfaceMode,
                                        useDynamicColors = uiState.preferences.useDynamicWallpaperColors,
                                        selectedFont = uiState.preferences.selectedFont,
                                        fontScale = uiState.preferences.fontScale,
                                        lineSpacingMultiplier = uiState.preferences.lineSpacingMultiplier,
                                        showUrduForPersian = uiState.preferences.showUrduTranslationForPersian,
                                        showEnglishTranslation = uiState.preferences.showEnglishTranslation,
                                        dailyNotificationEnabled = uiState.preferences.dailyNotificationEnabled,
                                        onSelectSurfaceMode = viewModel::setSurfaceMode,
                                        onToggleDynamicColors = viewModel::setUseDynamicColors,
                                        onSelectFont = viewModel::setUrduFont,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onLineSpacingChange = viewModel::setLineSpacingMultiplier,
                                        onToggleUrduForPersian = viewModel::setShowUrduForPersian,
                                        onToggleEnglishTranslation = viewModel::setShowEnglishTranslation,
                                        onToggleDailyNotification = { enabled -> viewModel.setDailyNotification(enabled) },
                                        onBack = { navController.popBackStack() },
                                        onOpenAbout = { navigateTopLevel(KalamRoutes.ROUTE_ABOUT) },
                                        useUrduNumerals = uiState.preferences.useUrduNumerals,
                                        onToggleUrduNumerals = viewModel::setUseUrduNumerals,
                                        navDockPosition = uiState.preferences.navDockPosition,
                                        onSelectNavDockPosition = viewModel::setNavDockPosition,
                                        reduceEffects = uiState.preferences.reduceEffects,
                                        onToggleReduceEffects = viewModel::setReduceEffects,
                                        widgetAutoRefreshOnUnlock = uiState.preferences.widgetAutoRefreshOnUnlock,
                                        onToggleWidgetAutoRefresh = viewModel::setWidgetAutoRefreshOnUnlock,
                                        showSpecialDaysBanner = uiState.preferences.showSpecialDaysBanner,
                                        onToggleShowSpecialDaysBanner = viewModel::setShowSpecialDaysBanner,
                                        onOpenSourcesCredits = {
                                            navController.navigate(KalamRoutes.ROUTE_SOURCES_CREDITS)
                                        },
                                        onOpenNastaliqQa = {
                                            navController.navigate(KalamRoutes.ROUTE_NASTALIQ_QA)
                                        },
                                        appLanguage = uiState.preferences.appLanguage,
                                        onSelectAppLanguage = viewModel::setAppLanguage
                                    )
                                }

                                composable(KalamRoutes.ROUTE_SOURCES_CREDITS) {
                                    SourcesAndCreditsScreen(
                                        manifest = uiState.sourcesManifest,
                                        useUrduNumerals = uiState.preferences.useUrduNumerals,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_SHARH_COVERAGE) {
                                    SharhCoverageDashboardScreen(
                                        coverageList = uiState.sharhCoverage,
                                        useUrduNumerals = uiState.preferences.useUrduNumerals,
                                        onOpenNastaliqQa = {
                                            navController.navigate(KalamRoutes.ROUTE_NASTALIQ_QA)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_NASTALIQ_QA) {
                                    NastaliqQaScreen(
                                        useUrduNumerals = uiState.preferences.useUrduNumerals,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_MEMORIZATION) {
                                    MemorizationScreen(
                                        memoryProgressList = uiState.memoryProgress,
                                        lookupVerseWithPoem = viewModel::getVerseWithPoem,
                                        starterCouplets = remember { viewModel.getStarterMemorizationCouplets() },
                                        onRateCouplet = viewModel::rateMemoryCouplet,
                                        onAddVerseToMemory = { verse, poem -> viewModel.addVerseToMemory(verse, poem.id) },
                                        onRemoveVerseFromMemory = viewModel::removeVerseFromMemory,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_LUGHAT_CARDS) {
                                    LughatFlashcardsScreen(
                                        savedWords = uiState.savedWords,
                                        onRateWord = viewModel::rateSavedWord,
                                        onDeleteWord = viewModel::deleteSavedWord,
                                        onAddStarterWords = viewModel::addStarterWordsToFlashcards,
                                        onShowMessage = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_COURSES) {
                                    LearningPathsScreen(
                                        courses = uiState.courses,
                                        completedLessons = uiState.courseProgress,
                                        onToggleLessonComplete = viewModel::toggleCourseLesson,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onShowMessage = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_JAVID_JOURNEY) {
                                    JavidNamaJourneyScreen(
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(KalamRoutes.ROUTE_GAMES_HUB) {
                                    GamesHubScreen(
                                        globalStats = uiState.gameStats,
                                        recentSessions = uiState.recentGameSessions,
                                        unlockedBadges = uiState.unlockedBadges,
                                        activeRound = uiState.activeGameRound,
                                        reviewedProsodyCount = uiState.reviewedProsodyCount,
                                        onStartGame = viewModel::startGame,
                                        onSelectOption = viewModel::selectGameOption,
                                        onNextQuestion = viewModel::nextGameQuestion,
                                        onTogglePause = viewModel::toggleGamePause,
                                        onDismissTutorial = viewModel::dismissGameTutorial,
                                        onShowTutorial = viewModel::showGameTutorial,
                                        onTickTimer = viewModel::tickGameTimer,
                                        onQuitRound = viewModel::quitGameRound,
                                        onOpenPoem = { poemId -> navController.navigate(KalamRoutes.poemDetail(poemId)) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showLogoPreview) {
                AlertDialog(
                    onDismissRequest = { showLogoPreview = false },
                    confirmButton = {
                        TextButton(onClick = { showLogoPreview = false }) {
                            Text(
                                text = uiText("بند کریں", "Close"),
                                style = TextStyle(fontFamily = uiFont, fontSize = 14.sp)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = uiText("کلامِ حضرت اقبالؒ", "Kalam-e-Hazrat Iqbal"),
                            style = TextStyle(
                                fontFamily = uiFont,
                                fontSize = if (isEnglish) 21.sp else 20.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.onSurface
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
                            Kalam3DThuluthMedallion(size = 156.dp, isRoundedSquare = true)
                            Spacer(modifier = Modifier.height(10.dp))
                            Kalam3DTitleHeader(
                                titleFontSize = 24.sp,
                                titleColor = MaterialTheme.colorScheme.primary,
                                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }

            StartupSplashOverlay(
                visible = showSplash,
                fastMode = splashFastMode,
                onFinished = { splashDismissed = true }
            )
            }
        }
    }
}

@Composable
private fun KalamLiquidGlassNavDock(
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    isBottom: Boolean = false
) {
    val uiFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val layoutDir = uiLayoutDirection()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val reduceEffects = LocalReduceEffects.current
    val selectedIdx = topLevelDestinations.indexOfFirst { it.route == currentRoute }
    val showIndicator = selectedIdx >= 0

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (reduceEffects) MaterialTheme.colorScheme.background
                else MaterialTheme.colorScheme.background.copy(alpha = 0.88f)
            )
            .let { mod -> if (isBottom) mod.windowInsetsPadding(WindowInsets.navigationBars) else mod }
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(if (isBottom) "nav_dock_bottom" else "nav_dock_top")
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.72f else 0.86f),
            border = BorderStroke(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.24f else 0.92f),
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 5.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.36f else 0.09f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.11f)
                )
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    val tabWidth = maxWidth / topLevelDestinations.size
                    val indicatorOffset by animateDpAsState(
                        targetValue = tabWidth * selectedIdx.coerceAtLeast(0),
                        animationSpec = spring(
                            dampingRatio = 0.86f,
                            stiffness = 380f
                        ),
                        label = "top_glass_pill_offset"
                    )
                    val indicatorAlpha by animateFloatAsState(
                        targetValue = if (showIndicator) 1f else 0f,
                        animationSpec = tween(180),
                        label = "top_glass_pill_alpha"
                    )

                    // Sliding Liquid Glass Active Capsule
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .height(50.dp)
                            .graphicsLayer { alpha = indicatorAlpha }
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    colors = if (isDark) {
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.95f),
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = 0.85.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (isDark) 0.30f else 0.96f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                    )
                                ),
                                shape = RoundedCornerShape(50)
                            )
                    )

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val iconPop by animateFloatAsState(
                                targetValue = if (selected) 1.07f else 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.86f,
                                    stiffness = 380f
                                ),
                                label = "top_nav_icon_pop_${dest.route}"
                            )
                            val tint by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(200),
                                label = "top_nav_tint_${dest.route}"
                            )
                            val destLabel = if (isEnglish) dest.labelEnglish else dest.labelUrdu

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(50))
                                    .pressScale3D(
                                        pressedScale = 0.94f,
                                        onClick = { onSelectRoute(dest.route) }
                                    )
                                    .minimumInteractiveComponentSize()
                                    .testTag(dest.testTag)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = iconPop
                                        scaleY = iconPop
                                    }
                                ) {
                                    Icon3D(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = destLabel,
                                        tint = tint,
                                        size = 18.dp
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = destLabel,
                                        style = TextStyle(
                                            fontFamily = uiFont,
                                            fontSize = if (isEnglish) 11.sp else 10.5.sp,
                                            lineHeight = if (isEnglish) 14.sp else 17.sp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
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
    }
}

