package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.NavDockPosition
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption
import com.example.ui.components.AnimatedSurfaceModeGrid
import com.example.ui.components.Icon3D
import com.example.ui.components.InteractiveFontShowcaseGrid
import com.example.ui.components.InteractiveMorphToggleRow
import com.example.ui.components.InteractiveSliderControl
import com.example.ui.components.Kalam3DThuluthMedallion
import com.example.ui.components.Kalam3DTitleHeader
import com.example.ui.components.KalamIcons
import com.example.ui.components.MinimalistAppLanguageSelector
import com.example.ui.components.MinimalistNavDockPositionSelector
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.components.WhatsAppDeveloperContactCard
import com.example.ui.components.pressScale3D
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.LocalCrashReporter
import com.example.util.UrduNumeralFormatter
import kotlinx.coroutines.launch

@Composable
fun NastaleeqFontOptionsCard(
    surfaceMode: ReadingSurfaceMode,
    useDynamicColors: Boolean,
    selectedFont: UrduFontOption,
    @Suppress("UNUSED_PARAMETER") fontScale: Float = 1.0f,
    lineSpacingMultiplier: Float,
    showUrduForPersian: Boolean,
    showEnglishTranslation: Boolean,
    dailyNotificationEnabled: Boolean,
    onSelectSurfaceMode: (ReadingSurfaceMode) -> Unit,
    onToggleDynamicColors: (Boolean) -> Unit,
    onSelectFont: (UrduFontOption) -> Unit,
    @Suppress("UNUSED_PARAMETER") onFontScaleChange: (Float) -> Unit = {},
    onLineSpacingChange: (Float) -> Unit,
    onToggleUrduForPersian: (Boolean) -> Unit,
    onToggleEnglishTranslation: (Boolean) -> Unit,
    onToggleDailyNotification: (Boolean) -> Unit,
    onNotificationPermissionDenied: () -> Unit,
    useUrduNumerals: Boolean = false,
    onToggleUrduNumerals: (Boolean) -> Unit = {},
    navDockPosition: NavDockPosition = NavDockPosition.TOP,
    onSelectNavDockPosition: (NavDockPosition) -> Unit = {},
    reduceEffects: Boolean = false,
    onToggleReduceEffects: (Boolean) -> Unit = {},
    widgetAutoRefreshOnUnlock: Boolean = true,
    onToggleWidgetAutoRefresh: (Boolean) -> Unit = {},
    showSpecialDaysBanner: Boolean = true,
    onToggleShowSpecialDaysBanner: (Boolean) -> Unit = {},
    appLanguage: AppLanguage = LocalAppLanguage.current,
    onSelectAppLanguage: (AppLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    val glassBorder = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.20f else 0.88f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    )
    val glassBg = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.88f)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleDailyNotification(true)
        } else {
            onToggleDailyNotification(false)
            onNotificationPermissionDenied()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Minimalist Surface & Language Picker
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = glassBg,
            border = BorderStroke(0.9.dp, glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = uiText("زبان اور رنگِ ورق", "Language & Reading Surface"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 17.sp else 15.5.sp,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )

                    MinimalistAppLanguageSelector(
                        selectedLanguage = appLanguage,
                        onSelectLanguage = onSelectAppLanguage
                    )

                    AnimatedSurfaceModeGrid(
                        selectedMode = surfaceMode,
                        onSelectMode = onSelectSurfaceMode
                    )

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        InteractiveMorphToggleRow(
                            title = uiText("وال پیپر رنگ", "Dynamic Wallpaper Colors"),
                            checked = useDynamicColors,
                            onCheckedChange = onToggleDynamicColors,
                            icon = KalamIcons.LughatGem,
                            switchTestTag = "settings_dynamic_color_switch"
                        )
                    }

                    MinimalistNavDockPositionSelector(
                        selectedPosition = navDockPosition,
                        onSelectPosition = onSelectNavDockPosition
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("سادہ انداز", "Simple Effects Mode"),
                        checked = reduceEffects,
                        onCheckedChange = onToggleReduceEffects,
                        icon = KalamIcons.SepiaLeaf,
                        switchTestTag = "settings_reduce_effects_switch"
                    )
                }
            }
        }

        // 2. Urdu Fonts & Spacing (System Font Scaling Respected — No Custom Font Size Slider)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = glassBg,
            border = BorderStroke(0.9.dp, glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = uiText("خطِ تحریر", "Calligraphic Script"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 17.sp else 15.5.sp,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )

                    InteractiveFontShowcaseGrid(
                        selectedFont = selectedFont,
                        onSelectFont = onSelectFont
                    )

                    InteractiveSliderControl(
                        label = uiText("سطر فاصلہ", "Line Spacing"),
                        value = lineSpacingMultiplier,
                        valueRange = 0.80f..1.35f,
                        onValueChange = onLineSpacingChange,
                        sliderTestTag = "settings_line_spacing_slider"
                    )
                }
            }
        }

        // 3. Minimalist Toggles: Translations, Numerals & Morning Verse
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = glassBg,
            border = BorderStroke(0.9.dp, glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = uiText("ترجمہ و اطلاع", "Translations & Alerts"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 17.sp else 15.5.sp,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("فارسی کا اردو ترجمہ", "Urdu Translation for Persian"),
                        checked = showUrduForPersian,
                        onCheckedChange = onToggleUrduForPersian,
                        icon = KalamIcons.TarjumaScroll,
                        switchTestTag = "settings_persian_urdu_switch"
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("انگریزی ترجمہ", "English Translation"),
                        checked = showEnglishTranslation,
                        onCheckedChange = onToggleEnglishTranslation,
                        icon = KalamIcons.LughatBook,
                        switchTestTag = "settings_english_switch"
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("اردو اعداد (۱۲۳)", "Urdu Numerals (۱۲۳)"),
                        checked = useUrduNumerals,
                        onCheckedChange = onToggleUrduNumerals,
                        icon = KalamIcons.RadifIndex,
                        switchTestTag = "settings_urdu_numerals_switch"
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("صبح کا شعر", "Morning Couplet Alert"),
                        checked = dailyNotificationEnabled,
                        onCheckedChange = { enable ->
                            if (!enable) {
                                onToggleDailyNotification(false)
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    onToggleDailyNotification(true)
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onToggleDailyNotification(true)
                            }
                        },
                        icon = KalamIcons.NotificationBell,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        switchTestTag = "settings_daily_notification_switch"
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("ویجٹ خودکار تازہ کاری", "Auto-Refresh Widget"),
                        checked = widgetAutoRefreshOnUnlock,
                        onCheckedChange = onToggleWidgetAutoRefresh,
                        icon = KalamIcons.RefreshCycle,
                        switchTestTag = "settings_widget_refresh_switch"
                    )

                    InteractiveMorphToggleRow(
                        title = uiText("خصوصی ایام و جمعہ بینر", "Special Days & Friday Banner"),
                        checked = showSpecialDaysBanner,
                        onCheckedChange = onToggleShowSpecialDaysBanner,
                        icon = KalamIcons.ShamsaBookmark,
                        switchTestTag = "settings_special_days_switch"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    surfaceMode: ReadingSurfaceMode,
    useDynamicColors: Boolean,
    selectedFont: UrduFontOption,
    fontScale: Float = 1.0f,
    lineSpacingMultiplier: Float,
    showUrduForPersian: Boolean,
    showEnglishTranslation: Boolean,
    dailyNotificationEnabled: Boolean,
    onSelectSurfaceMode: (ReadingSurfaceMode) -> Unit,
    onToggleDynamicColors: (Boolean) -> Unit,
    onSelectFont: (UrduFontOption) -> Unit,
    onFontScaleChange: (Float) -> Unit = {},
    onLineSpacingChange: (Float) -> Unit,
    onToggleUrduForPersian: (Boolean) -> Unit,
    onToggleEnglishTranslation: (Boolean) -> Unit,
    onToggleDailyNotification: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    useUrduNumerals: Boolean = false,
    onToggleUrduNumerals: (Boolean) -> Unit = {},
    navDockPosition: NavDockPosition = NavDockPosition.TOP,
    onSelectNavDockPosition: (NavDockPosition) -> Unit = {},
    reduceEffects: Boolean = false,
    onToggleReduceEffects: (Boolean) -> Unit = {},
    widgetAutoRefreshOnUnlock: Boolean = true,
    onToggleWidgetAutoRefresh: (Boolean) -> Unit = {},
    showSpecialDaysBanner: Boolean = true,
    onToggleShowSpecialDaysBanner: (Boolean) -> Unit = {},
    onOpenSourcesCredits: () -> Unit = {},
    onOpenNastaliqQa: () -> Unit = {},
    appLanguage: AppLanguage = LocalAppLanguage.current,
    onSelectAppLanguage: (AppLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiText("ترتیبات", "Settings"),
                        style = TextStyle(fontFamily = activeFont, fontSize = if (isEnglish) 21.sp else 19.sp)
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
                            .testTag("settings_back_button")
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                item {
                    NastaleeqFontOptionsCard(
                        surfaceMode = surfaceMode,
                        useDynamicColors = useDynamicColors,
                        selectedFont = selectedFont,
                        fontScale = fontScale,
                        lineSpacingMultiplier = lineSpacingMultiplier,
                        showUrduForPersian = showUrduForPersian,
                        showEnglishTranslation = showEnglishTranslation,
                        dailyNotificationEnabled = dailyNotificationEnabled,
                        useUrduNumerals = useUrduNumerals,
                        navDockPosition = navDockPosition,
                        reduceEffects = reduceEffects,
                        widgetAutoRefreshOnUnlock = widgetAutoRefreshOnUnlock,
                        showSpecialDaysBanner = showSpecialDaysBanner,
                        appLanguage = appLanguage,
                        onSelectAppLanguage = onSelectAppLanguage,
                        onSelectSurfaceMode = onSelectSurfaceMode,
                        onToggleDynamicColors = onToggleDynamicColors,
                        onSelectFont = onSelectFont,
                        onFontScaleChange = onFontScaleChange,
                        onLineSpacingChange = onLineSpacingChange,
                        onToggleUrduForPersian = onToggleUrduForPersian,
                        onToggleEnglishTranslation = onToggleEnglishTranslation,
                        onToggleUrduNumerals = onToggleUrduNumerals,
                        onSelectNavDockPosition = onSelectNavDockPosition,
                        onToggleReduceEffects = onToggleReduceEffects,
                        onToggleWidgetAutoRefresh = onToggleWidgetAutoRefresh,
                        onToggleShowSpecialDaysBanner = onToggleShowSpecialDaysBanner,
                        onToggleDailyNotification = onToggleDailyNotification,
                        onNotificationPermissionDenied = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isEnglish) "Please grant notification permission for Morning Couplets."
                                    else "صبح کے شعر کے لیے اطلاع کی اجازت دیں۔"
                                )
                            }
                        }
                    )
                }

                item {
                    AboutNavActionCard(
                        title = uiText("نستعلیق خط و سکیل جانچ", "Nastaliq Script QA"),
                        icon = KalamIcons.CalligraphyNib,
                        onClick = onOpenNastaliqQa,
                        testTag = "settings_open_nastaliq_qa"
                    )
                }

                item {
                    AboutNavActionCard(
                        title = uiText("ماخذ و حقوق", "Sources & Credits"),
                        icon = KalamIcons.VerifiedSeal,
                        onClick = onOpenSourcesCredits,
                        testTag = "settings_open_sources"
                    )
                }

                item {
                    LocalCrashLogPrivacyCard(
                        onLogCleared = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isEnglish) "Local crash log cleared"
                                    else "مقامی خرابی کا لاگ صاف کر دیا گیا"
                                )
                            }
                        }
                    )
                }

                item {
                    val aboutTitle = if (isEnglish) {
                        "About & Version (${BuildConfig.VERSION_NAME})"
                    } else {
                        UrduNumeralFormatter.formatInText(
                            "تعارف و ورژن (${BuildConfig.VERSION_NAME})",
                            useUrduNumerals
                        )
                    }
                    AboutNavActionCard(
                        title = aboutTitle,
                        icon = KalamIcons.Taaruf,
                        onClick = onOpenAbout,
                        testTag = "settings_open_about"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AboutTabScreen(
    surfaceMode: ReadingSurfaceMode,
    useDynamicColors: Boolean,
    selectedFont: UrduFontOption,
    fontScale: Float = 1.0f,
    lineSpacingMultiplier: Float,
    showUrduForPersian: Boolean,
    showEnglishTranslation: Boolean,
    dailyNotificationEnabled: Boolean,
    onSelectSurfaceMode: (ReadingSurfaceMode) -> Unit,
    onToggleDynamicColors: (Boolean) -> Unit,
    onSelectFont: (UrduFontOption) -> Unit,
    onFontScaleChange: (Float) -> Unit = {},
    onLineSpacingChange: (Float) -> Unit,
    onToggleUrduForPersian: (Boolean) -> Unit,
    onToggleEnglishTranslation: (Boolean) -> Unit,
    onToggleDailyNotification: (Boolean) -> Unit,
    onOpenBiography: () -> Unit,
    onOpenCoupletDeck: () -> Unit,
    onOpenConcepts: () -> Unit,
    onWhatsAppError: () -> Unit,
    useUrduNumerals: Boolean = false,
    onToggleUrduNumerals: (Boolean) -> Unit = {},
    navDockPosition: NavDockPosition = NavDockPosition.TOP,
    onSelectNavDockPosition: (NavDockPosition) -> Unit = {},
    reduceEffects: Boolean = false,
    onToggleReduceEffects: (Boolean) -> Unit = {},
    widgetAutoRefreshOnUnlock: Boolean = true,
    onToggleWidgetAutoRefresh: (Boolean) -> Unit = {},
    showSpecialDaysBanner: Boolean = true,
    onToggleShowSpecialDaysBanner: (Boolean) -> Unit = {},
    onOpenSourcesCredits: () -> Unit = {},
    onOpenSharhCoverage: () -> Unit = {},
    appLanguage: AppLanguage = LocalAppLanguage.current,
    onSelectAppLanguage: (AppLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    var versionTapCount by remember { mutableIntStateOf(0) }
    val glassBorder = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.20f else 0.88f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    )
    val glassBg = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.88f)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                // Portrait Seal + Title
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = glassBg,
                        border = BorderStroke(0.9.dp, glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp)
                        ) {
                            Kalam3DThuluthMedallion(size = 98.dp, isRoundedSquare = true)
                            Spacer(modifier = Modifier.height(12.dp))
                            Kalam3DTitleHeader(
                                titleFontSize = 27.sp,
                                titleColor = MaterialTheme.colorScheme.primary,
                                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .combinedClickable(
                                        onClick = {
                                            versionTapCount++
                                            if (versionTapCount >= 5) {
                                                versionTapCount = 0
                                                onOpenSharhCoverage()
                                            }
                                        },
                                        onLongClick = onOpenSharhCoverage
                                    )
                                    .testTag("about_version_badge")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                ) {
                                    Icon3D(
                                        imageVector = KalamIcons.OfflineVault,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        size = 15.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isEnglish) {
                                            "Version ${BuildConfig.VERSION_NAME}"
                                        } else {
                                            UrduNumeralFormatter.formatInText(
                                                "ورژن ${BuildConfig.VERSION_NAME}",
                                                useUrduNumerals
                                            )
                                        },
                                        style = TextStyle(
                                            fontFamily = activeFont,
                                            fontSize = if (isEnglish) 13.5.sp else 12.5.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Links
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AboutNavActionCard(
                            title = uiText("شاعر کا تعارف", "Biography of Iqbal"),
                            icon = KalamIcons.Taaruf,
                            onClick = onOpenBiography,
                            testTag = "about_open_biography"
                        )
                        AboutNavActionCard(
                            title = uiText("محفلِ اشعار", "Couplet Deck"),
                            icon = KalamIcons.DeckCards,
                            onClick = onOpenCoupletDeck,
                            testTag = "about_open_deck"
                        )
                        AboutNavActionCard(
                            title = uiText("اقبالیاتی اصطلاحات", "Concepts Lexicon"),
                            icon = KalamIcons.ConceptLamp,
                            onClick = onOpenConcepts,
                            testTag = "about_open_concepts"
                        )
                        AboutNavActionCard(
                            title = uiText("ماخذ و حقوق", "Sources & Credits"),
                            icon = KalamIcons.VerifiedSeal,
                            onClick = onOpenSourcesCredits,
                            testTag = "about_open_sources"
                        )
                    }
                }

                // Minimalist Preferences
                item {
                    NastaleeqFontOptionsCard(
                        surfaceMode = surfaceMode,
                        useDynamicColors = useDynamicColors,
                        selectedFont = selectedFont,
                        fontScale = fontScale,
                        lineSpacingMultiplier = lineSpacingMultiplier,
                        showUrduForPersian = showUrduForPersian,
                        showEnglishTranslation = showEnglishTranslation,
                        dailyNotificationEnabled = dailyNotificationEnabled,
                        useUrduNumerals = useUrduNumerals,
                        navDockPosition = navDockPosition,
                        reduceEffects = reduceEffects,
                        widgetAutoRefreshOnUnlock = widgetAutoRefreshOnUnlock,
                        showSpecialDaysBanner = showSpecialDaysBanner,
                        appLanguage = appLanguage,
                        onSelectAppLanguage = onSelectAppLanguage,
                        onSelectSurfaceMode = onSelectSurfaceMode,
                        onToggleDynamicColors = onToggleDynamicColors,
                        onSelectFont = onSelectFont,
                        onFontScaleChange = onFontScaleChange,
                        onLineSpacingChange = onLineSpacingChange,
                        onToggleUrduForPersian = onToggleUrduForPersian,
                        onToggleEnglishTranslation = onToggleEnglishTranslation,
                        onToggleUrduNumerals = onToggleUrduNumerals,
                        onSelectNavDockPosition = onSelectNavDockPosition,
                        onToggleReduceEffects = onToggleReduceEffects,
                        onToggleWidgetAutoRefresh = onToggleWidgetAutoRefresh,
                        onToggleShowSpecialDaysBanner = onToggleShowSpecialDaysBanner,
                        onToggleDailyNotification = onToggleDailyNotification,
                        onNotificationPermissionDenied = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isEnglish) "Please grant notification permission for Morning Couplets."
                                    else "صبح کے شعر کے لیے اطلاع کی اجازت دیں۔"
                                )
                            }
                        }
                    )
                }

                // App Details Table
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = glassBg,
                        border = BorderStroke(0.9.dp, glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                AboutDetailRow(
                                    uiText("نام", "App Name"),
                                    uiText("کلامِ حضرت اقبالؒ", "Kalam-e-Hazrat Iqbal")
                                )
                                AboutDetailRow(
                                    uiText("مرتب", "Compiled by"),
                                    uiText("مسعود اظہر", "Masood Azhar")
                                )
                                AboutDetailRow(
                                    uiText("ورژن", "Version"),
                                    if (isEnglish) "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                    else UrduNumeralFormatter.formatInText(
                                        "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                        useUrduNumerals
                                    )
                                )
                                AboutDetailRow(
                                    uiText("نوعیت", "Edition"),
                                    uiText("۱۰۰٪ مفت و آف لائن", "100% Free & Offline")
                                )
                            }
                        }
                    }
                }

                // Local Crash Log & Privacy Card
                item {
                    LocalCrashLogPrivacyCard(
                        onLogCleared = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isEnglish) "Local crash log cleared"
                                    else "مقامی خرابی کا لاگ صاف کر دیا گیا"
                                )
                            }
                        }
                    )
                }

                // Interactive WhatsApp Developer Contact
                item {
                    WhatsAppDeveloperContactCard(onLaunchError = onWhatsAppError)
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun LocalCrashLogPrivacyCard(
    onLogCleared: () -> Unit
) {
    val context = LocalContext.current
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    var hasCrash by remember { mutableStateOf(LocalCrashReporter.hasCrashReport(context)) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("local_crash_privacy_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon3D(
                        imageVector = KalamIcons.OfflineVault,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiText("رازداری اور مقامی خرابی لاگ", "Privacy & Local Diagnostics"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 16.5.sp else 15.sp,
                            lineHeight = 25.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                Text(
                    text = if (hasCrash) {
                        uiText(
                            "اس آلے پر خرابی کی ایک مقامی رپورٹ محفوظ ہے (کوئی ڈیٹا خودکار طور پر باہر نہیں بھیجا جاتا)۔",
                            "A local diagnostic report is stored on this device. Nothing is ever transmitted automatically."
                        )
                    } else {
                        uiText(
                            "کوئی اشتہار یا ٹریکنگ نہیں۔ کوئی ڈیٹا آلے سے باہر نہیں بھیجا جاتا؛ خرابی کی رپورٹ صرف آپ کے شریک کرنے پر برآمد ہوتی ہے۔",
                            "No ads, no trackers, and no telemetry. All data stays offline on your device."
                        )
                    },
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 14.sp else 12.5.sp,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (hasCrash) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { LocalCrashReporter.shareCrashReport(context) },
                            modifier = Modifier.testTag("crash_log_share_btn")
                        ) {
                            Text(
                                text = uiText("رپورٹ شریک کریں", "Share Report"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                LocalCrashReporter.clearCrashReport(context)
                                hasCrash = LocalCrashReporter.hasCrashReport(context)
                                onLogCleared()
                            },
                            modifier = Modifier.testTag("crash_log_clear_btn")
                        ) {
                            Text(
                                text = uiText("لاگ صاف کریں", "Clear Log"),
                                style = TextStyle(fontFamily = activeFont, fontSize = 13.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutNavActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    Surface3D(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.outlineVariant,
        elevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon3D(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 20.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 17.sp else 16.sp,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
                Icon3D(
                    imageVector = if (isEnglish) KalamIcons.ChevronRightArc else KalamIcons.ChevronLeftArc,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 18.dp
                )
            }
        }
    }
}

@Composable
private fun AboutDetailRow(label: String, value: String) {
    val activeFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = activeFont,
                fontSize = if (isEnglish) 14.5.sp else 13.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = activeFont,
                fontSize = if (isEnglish) 15.5.sp else 14.sp,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            textAlign = TextAlign.End
        )
    }
}
