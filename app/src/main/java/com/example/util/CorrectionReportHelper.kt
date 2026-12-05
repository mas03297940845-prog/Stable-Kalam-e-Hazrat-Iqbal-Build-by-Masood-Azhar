package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

enum class CorrectionTargetType(val labelUrdu: String, val labelEnglish: String) {
    COUPLET("شعر", "Couplet"),
    POEM("نظم / غزل", "Poem"),
    SHARH("تشریح / مفہوم", "Sharh / Commentary"),
    LUGHAT("لغت / معنی", "Lughat / Word")
}

data class CorrectionPayload(
    val bookUrdu: String,
    val poemId: String,
    val poemTitleUrdu: String,
    val coupletIndex: Int,
    val targetType: CorrectionTargetType,
    val excerpt: String,
    val userNote: String
)

/**
 * Constructs prefilled WhatsApp (wa.me/923297940845) or Email/Share intents
 * for offline user-reported text/meaning corrections (no server).
 */
object CorrectionReportHelper {

    const val DEVELOPER_WHATSAPP_NUMBER = "923297940845"

    fun formatMessage(payload: CorrectionPayload, isEnglish: Boolean = false): String = buildString {
        if (isEnglish) {
            append("Kalam-e-Hazrat Iqbal — Correction Report\n")
            append("Type: ").append(payload.targetType.labelEnglish).append(" (").append(payload.targetType.labelUrdu).append(")\n")
            if (payload.bookUrdu.isNotBlank()) {
                append("Book: ").append(com.example.model.bookTitleEnglishFor(payload.bookUrdu)).append(" (").append(payload.bookUrdu).append(")\n")
            }
            if (payload.poemTitleUrdu.isNotBlank()) {
                append("Poem: ").append(payload.poemTitleUrdu).append('\n')
            }
            append("Poem ID: ").append(payload.poemId).append('\n')
            if (payload.coupletIndex >= 0) {
                append("Couplet #: ").append(payload.coupletIndex).append('\n')
            }
            if (payload.excerpt.isNotBlank()) {
                append("Excerpt/Word: ").append(payload.excerpt.take(240)).append('\n')
            }
            append("Correction / Note:\n").append(payload.userNote.trim())
        } else {
            append("کلامِ حضرت اقبالؒ — غلطی کی نشاندہی\n")
            append("نوعیت: ").append(payload.targetType.labelUrdu).append(" (").append(payload.targetType.labelEnglish).append(")\n")
            if (payload.bookUrdu.isNotBlank()) {
                append("کتاب: ").append(payload.bookUrdu).append('\n')
            }
            if (payload.poemTitleUrdu.isNotBlank()) {
                append("نظم/غزل: ").append(payload.poemTitleUrdu).append('\n')
            }
            append("Poem ID: ").append(payload.poemId).append('\n')
            if (payload.coupletIndex >= 0) {
                append("شعر نمبر: ").append(payload.coupletIndex).append('\n')
            }
            if (payload.excerpt.isNotBlank()) {
                append("متن/لفظ: ").append(payload.excerpt.take(240)).append('\n')
            }
            append("تصحیح / نوٹ:\n").append(payload.userNote.trim())
        }
    }

    fun openWhatsAppReport(context: Context, payload: CorrectionPayload, isEnglish: Boolean = false): Boolean {
        val text = formatMessage(payload, isEnglish)
        val encoded = URLEncoder.encode(text, "UTF-8")
        val waUri = Uri.parse("https://wa.me/$DEVELOPER_WHATSAPP_NUMBER?text=$encoded")
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            openShareChooser(context, payload, isEnglish)
        }
    }

    fun openShareChooser(context: Context, payload: CorrectionPayload, isEnglish: Boolean = false): Boolean {
        val text = formatMessage(payload, isEnglish)
        return runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    if (isEnglish) "Correction Report — ${payload.poemTitleUrdu}" else "غلطی کی نشاندہی — ${payload.poemTitleUrdu}"
                )
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(
                sendIntent,
                if (isEnglish) "Send Correction Report" else "غلطی کی نشاندہی ارسال کریں"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
