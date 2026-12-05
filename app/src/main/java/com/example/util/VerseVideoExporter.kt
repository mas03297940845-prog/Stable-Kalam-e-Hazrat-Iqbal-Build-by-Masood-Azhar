package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.model.Poem
import com.example.model.UrduFontOption
import com.example.model.Verse
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

object VerseVideoExporter {

    const val VIDEO_WIDTH = 720
    const val VIDEO_HEIGHT = 1280
    private const val FPS = 30
    private const val DURATION_SECONDS = 6
    private const val TOTAL_FRAMES = FPS * DURATION_SECONDS

    fun drawReelFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        progress: Float,
        verse: Verse,
        poem: Poem,
        typeface: android.graphics.Typeface? = null,
        includeTranslation: Boolean = true
    ) {
        drawReelFrame(
            canvas = canvas,
            width = width,
            height = height,
            progress = progress,
            verses = listOf(verse),
            poem = poem,
            typeface = typeface,
            includeTranslation = includeTranslation
        )
    }

    fun drawReelFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        progress: Float,
        verses: List<Verse>,
        poem: Poem,
        typeface: android.graphics.Typeface? = null,
        includeTranslation: Boolean = true
    ) {
        val safeVerses = verses.ifEmpty { poem.verses.take(1) }
        val clamped = progress.coerceIn(0f, 1f)

        // 1. Deep Pine-Carbon nocturnal backdrop gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                intArrayOf(0xFF071110.toInt(), 0xFF0E2A25.toInt(), 0xFF101920.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Subtle floating golden & emerald light particles
        val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 16) {
            val phase = i * 0.42f + clamped * 2f * PI.toFloat()
            val px = ((i * 97) % (width - 80)) + 40f + sin(phase) * 14f
            val py = height * (0.12f + ((i * 61) % 76) / 100f) - clamped * 60f
            val radius = (2.5f + (i % 4) * 1.4f)
            particlePaint.color = if (i % 2 == 0) 0xFF34D399.toInt() else 0xFFD4AF37.toInt()
            particlePaint.alpha = (45 + ((sin(phase) + 1f) * 38f).toInt()).coerceIn(20, 140)
            canvas.drawCircle(px, py, radius, particlePaint)
        }

        // 3. Calligraphic rounded glass border
        val borderAlpha = ((clamped / 0.25f).coerceIn(0f, 1f) * 190).toInt()
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF34D399.toInt()
            alpha = borderAlpha
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(
            RectF(42f, 64f, width - 42f, height - 64f),
            36f,
            36f,
            borderPaint
        )

        // 4. App Crest header
        val headerAlpha = ((clamped / 0.2f).coerceIn(0f, 1f) * 255).toInt()
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA7F3D0.toInt()
            alpha = headerAlpha
            textSize = 32f
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
        }
        canvas.drawText("کلامِ حضرت اقبالؒ", width / 2f, 148f, headerPaint)

        // 5. Auto-fitted couplet lines fade-in & gentle rise (supports single or multi-couplet)
        val contentWidth = width - 120
        val allLines = safeVerses.flatMapIndexed { vIdx, v ->
            val lines = v.originalLines.map { it to vIdx }
            if (vIdx < safeVerses.lastIndex) lines + ("" to vIdx) else lines
        }
        val baseSize = when {
            safeVerses.size <= 1 -> 44f
            safeVerses.size == 2 -> 36f
            safeVerses.size == 3 -> 30f
            else -> 25f
        }
        var chosenSize = baseSize
        val availableH = height * 0.56f
        while (chosenSize > 20f) {
            val testPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = chosenSize
                this.typeface = typeface
            }
            var totalH = 0f
            allLines.forEach { (line, _) ->
                if (line.isBlank()) {
                    totalH += chosenSize * 0.45f
                } else {
                    val lay = StaticLayout.Builder.obtain(line, 0, line.length, testPaint, contentWidth)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setLineSpacing(10f, 1.12f)
                        .build()
                    totalH += lay.height + 16f
                }
            }
            if (totalH <= availableH) break
            chosenSize -= 2f
        }

        val measurePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = chosenSize
            this.typeface = typeface
        }
        val lineLayouts = allLines.map { (line, vIdx) ->
            if (line.isBlank()) {
                Triple(null, (chosenSize * 0.45f).toInt(), vIdx)
            } else {
                val lay = StaticLayout.Builder.obtain(line, 0, line.length, measurePaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(10f, 1.12f)
                    .build()
                Triple(lay, lay.height + 16, vIdx)
            }
        }
        val blockH = lineLayouts.sumOf { it.second }.toFloat()
        var currentY = (height * 0.45f - blockH / 2f).coerceAtLeast(210f)

        lineLayouts.forEachIndexed { idx, (layout, advanceH, _) ->
            if (layout != null) {
                val startAt = (0.08f + idx * 0.09f).coerceAtMost(0.65f)
                val localProg = ((clamped - startAt) / 0.25f).coerceIn(0f, 1f)
                layout.paint.color = 0xFFF8FAFC.toInt()
                layout.paint.alpha = (localProg * 255).toInt()
                val yOffset = (1f - localProg) * 20f
                canvas.save()
                canvas.translate(60f, currentY + yOffset)
                layout.draw(canvas)
                canvas.restore()
            }
            currentY += advanceH
        }

        // 6. Optional Urdu translation for single-couplet Persian reels
        val translation = if (includeTranslation && safeVerses.size == 1) {
            safeVerses.first().urduTranslation?.joinToString(" ")?.takeIf { it.isNotBlank() }
        } else null
        if (translation != null) {
            val transProg = ((clamped - 0.50f) / 0.30f).coerceIn(0f, 1f)
            val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFCBD5E1.toInt()
                alpha = (transProg * 235).toInt()
                textSize = 26f
                this.typeface = typeface
            }
            val transLayout = StaticLayout.Builder.obtain(translation, 0, translation.length, transPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(8f, 1.1f)
                .build()
            canvas.save()
            canvas.translate(60f, (currentY + 24f).coerceAtMost(height * 0.72f))
            transLayout.draw(canvas)
            canvas.restore()
        }

        // 7. Footer: Book & Poet attribution
        val footerProg = ((clamped - 0.30f) / 0.35f).coerceIn(0f, 1f)
        val bookPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF94A3B8.toInt()
            alpha = (footerProg * 255).toInt()
            textSize = 26f
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
        }
        canvas.drawText("${poem.titleUrdu} • ${poem.bookUrdu}", width / 2f, height - 180f, bookPaint)

        val poetPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF34D399.toInt()
            alpha = (footerProg * 255).toInt()
            textSize = 30f
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
        }
        canvas.drawText("علامہ محمد اقبال", width / 2f, height - 126f, poetPaint)
    }

    fun exportVerseReelMp4(
        context: Context,
        verse: Verse,
        poem: Poem,
        fontOption: UrduFontOption,
        includeTranslation: Boolean = true
    ): Result<File> = exportVerseReelMp4(
        context = context,
        verses = listOf(verse),
        poem = poem,
        fontOption = fontOption,
        includeTranslation = includeTranslation
    )

    fun exportVerseReelMp4(
        context: Context,
        verses: List<Verse>,
        poem: Poem,
        fontOption: UrduFontOption,
        includeTranslation: Boolean = true
    ): Result<File> = runCatching {
        val safeVerses = verses.ifEmpty { poem.verses.take(1) }
        val dir = File(context.cacheDir, "reels")
        if (!dir.exists()) dir.mkdirs()
        val safeId = safeVerses.first().id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val suffix = if (safeVerses.size > 1) "_x${safeVerses.size}" else ""
        val outFile = File(dir, "iqbal_reel_${safeId}${suffix}.mp4")
        if (outFile.exists()) outFile.delete()

        val typeface = runCatching {
            ResourcesCompat.getFont(context, fontOption.fontResId)
        }.getOrNull()

        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, VIDEO_WIDTH, VIDEO_HEIGHT).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 3_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerStarted = false
        var trackIndex = -1

        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = codec.createInputSurface()
            codec.start()

            val bufferInfo = MediaCodec.BufferInfo()

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) {
                    codec.signalEndOfInputStream()
                }
                while (true) {
                    val outIdx = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                    if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!endOfStream) break
                    } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    } else if (outIdx >= 0) {
                        val encodedData = codec.getOutputBuffer(outIdx)
                        if (encodedData != null && bufferInfo.size > 0 && (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && muxerStarted) {
                            encodedData.position(bufferInfo.offset)
                            encodedData.limit(bufferInfo.offset + bufferInfo.size)
                            muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            break
                        }
                    }
                }
            }

            for (frameIdx in 0 until TOTAL_FRAMES) {
                val canvas = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    inputSurface.lockHardwareCanvas()
                } else {
                    inputSurface.lockCanvas(null)
                }
                try {
                    val progress = frameIdx.toFloat() / (TOTAL_FRAMES - 1).coerceAtLeast(1)
                    drawReelFrame(
                        canvas = canvas,
                        width = VIDEO_WIDTH,
                        height = VIDEO_HEIGHT,
                        progress = progress,
                        verses = safeVerses,
                        poem = poem,
                        typeface = typeface,
                        includeTranslation = includeTranslation
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }
                drainEncoder(endOfStream = false)
            }
            drainEncoder(endOfStream = true)
            inputSurface.release()
            outFile
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) {
                runCatching { muxer.stop() }
            }
            runCatching { muxer.release() }
        }
    }

    fun shareVideoFile(context: Context, file: File, poemTitle: String): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, poemTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, poemTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
