package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.UserPreferencesRepository
import com.example.model.AppLanguage
import com.example.model.bookTitleEnglishFor
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.random.Random

class DailySherAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "daily_urdu_sher_channel"
        const val EXTRA_POEM_ID = "extra_poem_id"
        private const val NOTIFICATION_ID = 4096
        private const val ASSET_NAME = "kulliyat_iqbal.dat"
        private const val LINE_SEP = "|||"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val isEnglish = UserPreferencesRepository.getPersistedAppLanguage(context) == AppLanguage.ENGLISH
        ensureChannel(context, isEnglish)
        val (poemId, coupletText, referenceText) = pickRandomUrduCoupletFromAssets(context, isEnglish)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_POEM_ID, poemId)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isEnglish) {
            "Kalam-e-Hazrat Iqbal — Morning Couplet"
        } else {
            "کلامِ حضرت اقبالؒ — صبح کا شعر"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_quill)
            .setContentTitle(title)
            .setContentText(coupletText.replace("\n", " / "))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$coupletText\n\n$referenceText")
            )
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureChannel(context: Context, isEnglish: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channelName = if (isEnglish) {
                "Daily Couplet of Iqbal"
            } else {
                context.getString(R.string.notification_channel_daily_sher)
            }
            val channelDesc = if (isEnglish) {
                "Receive a daily verified couplet from Allama Muhammad Iqbal's Kulliyat offline."
            } else {
                context.getString(R.string.notification_channel_daily_sher_desc)
            }
            val channel = NotificationChannel(
                CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = channelDesc
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun pickRandomUrduCoupletFromAssets(
        context: Context,
        isEnglish: Boolean
    ): Triple<String, String, String> {
        val urduCouplets = ArrayList<Triple<String, String, String>>(128)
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
                                    val ref = if (isEnglish) {
                                        "${bookTitleEnglishFor(currentBook)} — Allama Muhammad Iqbal"
                                    } else {
                                        "$currentTitle — $currentBook\nعلامہ محمد اقبال"
                                    }
                                    urduCouplets.add(Triple(currentPoemId, text, ref))
                                }
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
        }
        return if (urduCouplets.isNotEmpty()) {
            urduCouplets[Random.nextInt(urduCouplets.size)]
        } else {
            val ref = if (isEnglish) {
                "Bal-e-Jibril — Allama Muhammad Iqbal"
            } else {
                "بالِ جبریل — علامہ محمد اقبال"
            }
            Triple(
                "urdu_002_001",
                "خودی کو کر بلند اتنا کہ ہر تقدیر سے پہلے\nخدا بندے سے خود پوچھے بتا تیری رضا کیا ہے",
                ref
            )
        }
    }
}
