package com.example.util

import android.content.Context
import android.content.Intent
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Privacy-preserving local crash logger (zero telemetry, zero network transmission).
 * Crash summaries remain strictly on-device unless the user explicitly taps Share.
 */
object LocalCrashReporter {

    private const val CRASH_FILE_NAME = "kalam_local_crash_log.txt"
    private const val MAX_LOG_BYTES = 64 * 1024L

    fun installUncaughtHandler(context: Context) {
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching { recordCrash(appContext, thread.name, throwable) }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun recordCrash(context: Context, threadName: String, throwable: Throwable) {
        val file = File(context.filesDir, CRASH_FILE_NAME)
        if (file.exists() && file.length() > MAX_LOG_BYTES) {
            file.writeText("")
        }
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val entry = buildString {
            append("=== ").append(stamp).append(" [").append(threadName).append("] ===\n")
            append(sw.toString().take(4096))
            append("\n\n")
        }
        file.appendText(entry)
    }

    fun hasCrashReport(context: Context): Boolean {
        val file = File(context.filesDir, CRASH_FILE_NAME)
        return file.exists() && file.length() > 0L
    }

    fun readCrashReport(context: Context): String {
        val file = File(context.filesDir, CRASH_FILE_NAME)
        return if (file.exists()) file.readText().takeLast(12_000) else ""
    }

    fun clearCrashReport(context: Context) {
        val file = File(context.filesDir, CRASH_FILE_NAME)
        if (file.exists()) file.delete()
    }

    fun shareCrashReport(context: Context): Boolean {
        val text = readCrashReport(context).ifBlank { return false }
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Kalam-e-Hazrat Iqbal Local Crash Log")
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(intent, "رپورٹ شریک کریں").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
