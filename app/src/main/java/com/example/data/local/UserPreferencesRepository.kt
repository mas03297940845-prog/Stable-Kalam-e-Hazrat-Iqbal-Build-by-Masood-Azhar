package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.NavDockPosition
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kalam_user_preferences"
)

data class UserPreferences(
    val appLanguage: AppLanguage = AppLanguage.URDU,
    val surfaceMode: ReadingSurfaceMode = ReadingSurfaceMode.SYSTEM,
    val useDynamicWallpaperColors: Boolean = false,
    val selectedFont: UrduFontOption = UrduFontOption.NOTO_NASTALEEQ,
    val fontScale: Float = 1.0f,
    val lineSpacingMultiplier: Float = 1.0f,
    val showUrduTranslationForPersian: Boolean = true,
    val showEnglishTranslation: Boolean = true,
    val useUrduNumerals: Boolean = false,
    val dailyNotificationEnabled: Boolean = false,
    val dailyNotificationHour: Int = 8,
    val dailyNotificationMinute: Int = 0,
    val lastReadPoemId: String? = null,
    val navDockPosition: NavDockPosition = NavDockPosition.TOP,
    val reduceEffects: Boolean = false,
    val lastSplashedVersionCode: Int = 0,
    val widgetAutoRefreshOnUnlock: Boolean = true,
    val showSpecialDaysBanner: Boolean = true,
    val dyslexiaFriendlyReading: Boolean = false,
    val weeklyReadingGoal: Int = 5
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SURFACE_MODE = stringPreferencesKey("reading_surface_mode")
        val USE_DYNAMIC_COLORS = booleanPreferencesKey("use_dynamic_wallpaper_colors")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val HAS_THEME_OVERRIDE = booleanPreferencesKey("has_theme_override")
        val SELECTED_FONT_ID = stringPreferencesKey("selected_font_id")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LINE_SPACING_MULTIPLIER = floatPreferencesKey("line_spacing_multiplier")
        val SHOW_URDU_FOR_PERSIAN = booleanPreferencesKey("show_urdu_for_persian")
        val SHOW_ENGLISH_TRANSLATION = booleanPreferencesKey("show_english_translation")
        val USE_URDU_NUMERALS = booleanPreferencesKey("use_urdu_numerals")
        val DAILY_NOTIFICATION_ENABLED = booleanPreferencesKey("daily_notification_enabled")
        val DAILY_NOTIFICATION_HOUR = intPreferencesKey("daily_notification_hour")
        val DAILY_NOTIFICATION_MINUTE = intPreferencesKey("daily_notification_minute")
        val LAST_READ_POEM_ID = stringPreferencesKey("last_read_poem_id")
        val NAV_DOCK_POSITION = stringPreferencesKey("nav_dock_position")
        val REDUCE_EFFECTS = booleanPreferencesKey("reduce_effects")
        val LAST_SPLASHED_VERSION_CODE = intPreferencesKey("last_splashed_version_code")
        val WIDGET_AUTO_REFRESH_UNLOCK = booleanPreferencesKey("widget_auto_refresh_unlock")
        val SHOW_SPECIAL_DAYS_BANNER = booleanPreferencesKey("show_special_days_banner")
        val DYSLEXIA_FRIENDLY_READING = booleanPreferencesKey("dyslexia_friendly_reading")
        val WEEKLY_READING_GOAL = intPreferencesKey("weekly_reading_goal")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPrefsDataStore.data.map { prefs ->
        val explicitSurface = prefs[Keys.SURFACE_MODE]
        val surfaceMode = if (explicitSurface != null) {
            ReadingSurfaceMode.fromId(explicitSurface)
        } else {
            val hasOverride = prefs[Keys.HAS_THEME_OVERRIDE] ?: false
            if (hasOverride) {
                if (prefs[Keys.IS_DARK_MODE] == true) ReadingSurfaceMode.DARK else ReadingSurfaceMode.LIGHT
            } else {
                ReadingSurfaceMode.SYSTEM
            }
        }
        val fontId = prefs[Keys.SELECTED_FONT_ID]
        UserPreferences(
            appLanguage = AppLanguage.fromId(prefs[Keys.APP_LANGUAGE]),
            surfaceMode = surfaceMode,
            useDynamicWallpaperColors = prefs[Keys.USE_DYNAMIC_COLORS] ?: false,
            selectedFont = UrduFontOption.fromId(fontId),
            fontScale = 1.0f,
            lineSpacingMultiplier = (prefs[Keys.LINE_SPACING_MULTIPLIER] ?: 1.0f).coerceIn(0.80f, 1.35f),
            showUrduTranslationForPersian = prefs[Keys.SHOW_URDU_FOR_PERSIAN] ?: true,
            showEnglishTranslation = prefs[Keys.SHOW_ENGLISH_TRANSLATION] ?: true,
            useUrduNumerals = prefs[Keys.USE_URDU_NUMERALS] ?: false,
            dailyNotificationEnabled = prefs[Keys.DAILY_NOTIFICATION_ENABLED] ?: false,
            dailyNotificationHour = (prefs[Keys.DAILY_NOTIFICATION_HOUR] ?: 8).coerceIn(0, 23),
            dailyNotificationMinute = (prefs[Keys.DAILY_NOTIFICATION_MINUTE] ?: 0).coerceIn(0, 59),
            lastReadPoemId = prefs[Keys.LAST_READ_POEM_ID],
            navDockPosition = NavDockPosition.fromId(prefs[Keys.NAV_DOCK_POSITION]),
            reduceEffects = prefs[Keys.REDUCE_EFFECTS] ?: false,
            lastSplashedVersionCode = prefs[Keys.LAST_SPLASHED_VERSION_CODE] ?: 0,
            widgetAutoRefreshOnUnlock = prefs[Keys.WIDGET_AUTO_REFRESH_UNLOCK] ?: true,
            showSpecialDaysBanner = prefs[Keys.SHOW_SPECIAL_DAYS_BANNER] ?: true,
            dyslexiaFriendlyReading = prefs[Keys.DYSLEXIA_FRIENDLY_READING] ?: false,
            weeklyReadingGoal = (prefs[Keys.WEEKLY_READING_GOAL] ?: 5).coerceIn(1, 50)
        )
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.getSharedPreferences(LANG_SYNC_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SYNC_LANG, language.id)
            .apply()
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.id
        }
    }

    companion object {
        private const val LANG_SYNC_PREFS = "kalam_lang_sync"
        private const val KEY_SYNC_LANG = "app_language"

        fun getPersistedAppLanguage(context: Context): AppLanguage {
            val id = context.getSharedPreferences(LANG_SYNC_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_SYNC_LANG, AppLanguage.URDU.id)
            return AppLanguage.fromId(id)
        }
    }

    suspend fun setSurfaceMode(mode: ReadingSurfaceMode) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.SURFACE_MODE] = mode.id
            prefs[Keys.HAS_THEME_OVERRIDE] = mode != ReadingSurfaceMode.SYSTEM
            prefs[Keys.IS_DARK_MODE] = mode == ReadingSurfaceMode.DARK
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        setSurfaceMode(if (enabled) ReadingSurfaceMode.DARK else ReadingSurfaceMode.LIGHT)
    }

    suspend fun setUseDynamicWallpaperColors(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLORS] = enabled
        }
    }

    suspend fun setUrduFont(option: UrduFontOption) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.SELECTED_FONT_ID] = option.id
        }
    }

    suspend fun setFontScale(scale: Float) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.40f)
        }
    }

    suspend fun setLineSpacingMultiplier(multiplier: Float) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.LINE_SPACING_MULTIPLIER] = multiplier.coerceIn(0.80f, 1.35f)
        }
    }

    suspend fun setShowUrduTranslationForPersian(show: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.SHOW_URDU_FOR_PERSIAN] = show
        }
    }

    suspend fun setShowEnglishTranslation(show: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.SHOW_ENGLISH_TRANSLATION] = show
        }
    }

    suspend fun setUseUrduNumerals(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.USE_URDU_NUMERALS] = enabled
        }
    }

    suspend fun setDailyNotification(enabled: Boolean, hour: Int = 8, minute: Int = 0) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.DAILY_NOTIFICATION_ENABLED] = enabled
            prefs[Keys.DAILY_NOTIFICATION_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.DAILY_NOTIFICATION_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setLastReadPoemId(poemId: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.LAST_READ_POEM_ID] = poemId
        }
    }

    suspend fun setNavDockPosition(position: NavDockPosition) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.NAV_DOCK_POSITION] = position.id
        }
    }

    suspend fun setReduceEffects(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.REDUCE_EFFECTS] = enabled
        }
    }

    suspend fun setLastSplashedVersionCode(versionCode: Int) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.LAST_SPLASHED_VERSION_CODE] = versionCode
        }
    }

    suspend fun setWidgetAutoRefreshOnUnlock(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.WIDGET_AUTO_REFRESH_UNLOCK] = enabled
        }
    }

    suspend fun setShowSpecialDaysBanner(show: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.SHOW_SPECIAL_DAYS_BANNER] = show
        }
    }

    suspend fun setDyslexiaFriendlyReading(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.DYSLEXIA_FRIENDLY_READING] = enabled
        }
    }

    suspend fun setWeeklyReadingGoal(goal: Int) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.WEEKLY_READING_GOAL] = goal.coerceIn(1, 50)
        }
    }
}
