package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.UserPreferencesRepository
import com.example.model.AppLanguage
import com.example.model.bookTitleEnglishFor
import com.example.notifications.DailySherAlarmReceiver
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.random.Random

object WidgetRefreshPrefs {
    private const val PREF_NAME = "kalam_widget_prefs"
    private const val KEY_AUTO_REFRESH_UNLOCK = "auto_refresh_on_unlock"

    fun isAutoRefreshOnUnlock(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_REFRESH_UNLOCK, true)

    fun setAutoRefreshOnUnlock(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_REFRESH_UNLOCK, enabled)
            .apply()
    }
}

class SherAppWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.example.ACTION_WIDGET_REFRESH"
        private const val ASSET_NAME = "kulliyat_iqbal.dat"
        private const val LINE_SEP = "|||"

        private val fallbackUrduCouplets = listOf(
            Triple(
                "urdu_002_001",
                "خودی کو کر بلند اتنا کہ ہر تقدیر سے پہلے\nخدا بندے سے خود پوچھے بتا تیری رضا کیا ہے",
                "بالِ جبریل"
            ),
            Triple(
                "urdu_002_010",
                "ستاروں سے آگے جہاں اور بھی ہیں\nابھی عشق کے امتحاں اور بھی ہیں",
                "بالِ جبریل"
            ),
            Triple(
                "urdu_001_163",
                "ہزاروں سال نرگس اپنی بے نوری پہ روتی ہے\nبڑی مشکل سے ہوتا ہے چمن میں دیدہ ور پیدا",
                "بانگِ درا"
            )
        )

        fun resolveLayoutIdForSize(minWidthDp: Int, minHeightDp: Int): Int {
            return when {
                minWidthDp < 180 -> R.layout.widget_daily_sher_compact
                minHeightDp >= 220 -> R.layout.widget_daily_sher_large
                else -> R.layout.widget_daily_sher
            }
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, SherAppWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            for (widgetId in ids) {
                val options = manager.getAppWidgetOptions(widgetId)
                updateSingleWidget(context, manager, widgetId, options)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            options: Bundle? = null
        ) {
            val isEnglish = UserPreferencesRepository.getPersistedAppLanguage(context) == AppLanguage.ENGLISH
            val (poemId, coupletText, sourceLabel) = pickRandomUrduCouplet(context, isEnglish)

            val minWidth = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250) ?: 250
            val minHeight = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120) ?: 120
            val layoutId = resolveLayoutIdForSize(minWidth, minHeight)

            val refreshIntent = Intent(context, SherAppWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_REFRESH
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                appWidgetId + 1000,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(DailySherAlarmReceiver.EXTRA_POEM_ID, poemId)
            }
            val openPending = PendingIntent.getActivity(
                context,
                appWidgetId + 2000,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, layoutId).apply {
                setTextViewText(R.id.widget_sher_text, coupletText)
                setTextViewText(R.id.widget_sher_source, sourceLabel)
                setTextViewText(
                    R.id.widget_title,
                    if (isEnglish) "Kalam-e-Hazrat Iqbal" else "کلامِ حضرت اقبالؒ"
                )
                if (layoutId != R.layout.widget_daily_sher_compact) {
                    setTextViewText(
                        R.id.widget_refresh_btn,
                        if (isEnglish) "Refresh ↻" else "تازہ شعر ↻"
                    )
                }
                if (layoutId == R.layout.widget_daily_sher_large) {
                    setTextViewText(
                        R.id.widget_sher_note,
                        if (isEnglish) "Tap to read • 100% Offline" else "پڑھنے کے لیے ٹیپ کریں • ۱۰۰٪ آف لائن"
                    )
                }
                setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPending)
                setOnClickPendingIntent(R.id.widget_root, openPending)
            }
            manager.updateAppWidget(appWidgetId, views)
        }

        private fun pickRandomUrduCouplet(context: Context, isEnglish: Boolean): Triple<String, String, String> {
            val pool = ArrayList<Triple<String, String, String>>(128)
            runCatching {
                context.assets.open(ASSET_NAME).use { input ->
                    BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                        var currentPoemId = ""
                        var currentTitle = ""
                        var currentBook = ""
                        var currentIsUrdu = false
                        var line = reader.readLine()
                        while (line != null) {
                            if (line.startsWith("P\t")) {
                                val h = line.split('\t')
                                if (h.size >= 7 && h[2] == "URDU") {
                                    currentPoemId = h[1]
                                    currentTitle = h[4]
                                    currentBook = h[6]
                                    currentIsUrdu = true
                                } else {
                                    currentIsUrdu = false
                                }
                            } else if (currentIsUrdu && line.startsWith("V\t")) {
                                val cols = line.split('\t')
                                if (cols.size >= 4) {
                                    val text = cols[3].split(LINE_SEP)
                                        .map { it.trim() }
                                        .filter { it.isNotEmpty() }
                                        .joinToString("\n")
                                    if (text.isNotBlank()) {
                                        val source = if (isEnglish) {
                                            "${bookTitleEnglishFor(currentBook)} • Allama Muhammad Iqbal"
                                        } else {
                                            "$currentTitle • $currentBook • علامہ محمد اقبال"
                                        }
                                        pool.add(Triple(currentPoemId, text, source))
                                    }
                                }
                            }
                            line = reader.readLine()
                        }
                    }
                }
            }
            return if (pool.isNotEmpty()) {
                pool[Random.nextInt(pool.size)]
            } else {
                val (id, text, book) = fallbackUrduCouplets[Random.nextInt(fallbackUrduCouplets.size)]
                val source = if (isEnglish) {
                    "${bookTitleEnglishFor(book)} • Allama Muhammad Iqbal"
                } else {
                    "$book • علامہ محمد اقبال"
                }
                Triple(id, text, source)
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(widgetId)
            updateSingleWidget(context, appWidgetManager, widgetId, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_WIDGET_REFRESH -> updateAllWidgets(context)
            Intent.ACTION_USER_PRESENT -> {
                if (WidgetRefreshPrefs.isAutoRefreshOnUnlock(context)) {
                    updateAllWidgets(context)
                }
            }
        }
    }
}
