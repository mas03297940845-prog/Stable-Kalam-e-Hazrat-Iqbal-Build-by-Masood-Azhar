package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.data.local.SavedWordEntity
import com.example.model.UrduFontOption
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream

object LughatPdfExporter {

    /**
     * Generates a clean multi-page A4 PDF of saved Lughat flashcards using Android's PdfDocument
     * and the user's selected Nastaliq Typeface, stored strictly offline inside cacheDir/exports/.
     */
    fun exportSavedWordsPdf(
        context: Context,
        words: List<SavedWordEntity>,
        fontOption: UrduFontOption,
        isEnglish: Boolean = false
    ): Result<File> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "kalam_lughat_flashcards.pdf")
        val typeface = runCatching {
            ResourcesCompat.getFont(context, fontOption.fontResId)
        }.getOrNull() ?: Typeface.DEFAULT

        val pdf = PdfDocument()
        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val margin = 42f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(14, 92, 74)
            textSize = 22f
            this.typeface = if (isEnglish) Typeface.SERIF else typeface
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 96, 102)
            textSize = 12f
            this.typeface = if (isEnglish) Typeface.SERIF else typeface
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 28, 32)
            textSize = 14f
            this.typeface = typeface
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = Color.rgb(200, 214, 210)
        }

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        fun drawHeader(c: Canvas) {
            val headerTitle = if (isEnglish) {
                "Kalam-e-Hazrat Iqbal — Lughat Flashcards (${words.size})"
            } else {
                "کلامِ حضرت اقبالؒ — فرہنگ کارڈز (${words.size})"
            }
            val align = if (isEnglish) Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_OPPOSITE
            val header = StaticLayout.Builder
                .obtain(headerTitle, 0, headerTitle.length, titlePaint, contentWidth)
                .setAlignment(align)
                .build()
            c.save()
            c.translate(margin, 34f)
            header.draw(c)
            c.restore()

            val sub = if (isEnglish) {
                "Kalam-e-Hazrat Iqbal • Offline Poetic Lexicon"
            } else {
                "کلامِ حضرت اقبالؒ • آف لائن شعری لغت"
            }
            val subLayout = StaticLayout.Builder
                .obtain(sub, 0, sub.length, subtitlePaint, contentWidth)
                .setAlignment(align)
                .build()
            c.save()
            c.translate(margin, 34f + header.height + 4f)
            subLayout.draw(c)
            c.restore()
        }

        drawHeader(canvas)
        var cursorY = 112f

        for (word in words) {
            val meanings = decodeMeanings(word.meaningsJson).joinToString(" • ")
            val blockText = "${word.headword} (${word.origin}) — ${word.dictLabel}\n$meanings"
            val layout = StaticLayout.Builder
                .obtain(blockText, 0, blockText.length, bodyPaint, contentWidth - 20)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setLineSpacing(6f, 1.1f)
                .build()
            val cardHeight = layout.height + 24f

            if (cursorY + cardHeight > pageHeight - 40f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                drawHeader(canvas)
                cursorY = 112f
            }

            canvas.drawRoundRect(
                RectF(margin, cursorY, pageWidth - margin, cursorY + cardHeight),
                12f,
                12f,
                borderPaint
            )
            canvas.save()
            canvas.translate(margin + 10f, cursorY + 10f)
            layout.draw(canvas)
            canvas.restore()

            cursorY += cardHeight + 10f
        }

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        file
    }

    fun shareExportFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    /**
     * Generates a celebratory Canvas certificate bitmap for a completed Rah-e-Iqbal course.
     */
    fun generateCourseCertificateFile(
        context: Context,
        courseTitleUrdu: String,
        courseTitleEnglish: String,
        fontOption: UrduFontOption,
        isEnglish: Boolean = false
    ): Result<File> = runCatching {
        val width = 1240
        val height = 880
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val typeface = runCatching {
            ResourcesCompat.getFont(context, fontOption.fontResId)
        }.getOrNull() ?: Typeface.DEFAULT

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.rgb(9, 26, 23), Color.rgb(16, 62, 52), Color.rgb(13, 30, 34)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.rgb(212, 175, 102)
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 28f, 28f, goldPaint)
        goldPaint.strokeWidth = 1.5f
        canvas.drawRoundRect(RectF(52f, 52f, width - 52f, height - 52f), 22f, 22f, goldPaint)

        val headPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(212, 175, 102)
            textSize = 42f
            this.typeface = if (isEnglish) Typeface.SERIF else typeface
        }
        val mainPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            this.typeface = if (isEnglish) Typeface.SERIF else typeface
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(198, 232, 222)
            textSize = 30f
            this.typeface = if (isEnglish) Typeface.SERIF else typeface
        }

        fun drawCentered(text: String, paint: TextPaint, y: Float) {
            val l = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, width - 160)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            canvas.save()
            canvas.translate(80f, y)
            l.draw(canvas)
            canvas.restore()
        }

        if (isEnglish) {
            drawCentered("Kalam-e-Hazrat Iqbal — Path of Iqbal", headPaint, 120f)
            drawCentered("Certificate of Study Completion", mainPaint, 240f)
            drawCentered(courseTitleEnglish, mainPaint, 370f)
            drawCentered(courseTitleUrdu, subPaint.apply { this.typeface = typeface }, 495f)
            drawCentered("Kalam-e-Hazrat Iqbal • 100% Offline Kulliyat Study", subPaint.apply { this.typeface = Typeface.SERIF }, 670f)
        } else {
            drawCentered("کلامِ حضرت اقبالؒ — راہِ اقبال", headPaint, 120f)
            drawCentered("سندِ تکمیلِ مطالعہ", mainPaint, 240f)
            drawCentered(courseTitleUrdu, mainPaint, 370f)
            drawCentered(courseTitleEnglish, subPaint, 495f)
            drawCentered("کلامِ حضرت اقبالؒ • ۱۰۰٪ آف لائن مطالعۂ کلیاتِ اقبالؒ", subPaint, 670f)
        }

        val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
        val file = File(dir, "kalam_course_certificate_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bmp.recycle()
        file
    }

    fun decodeMeanings(json: String): List<String> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
    }.getOrDefault(listOf(json))
}
