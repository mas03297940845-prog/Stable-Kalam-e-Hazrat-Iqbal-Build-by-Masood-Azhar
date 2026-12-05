package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Clean iOS SF Symbols-inspired geometric icon pack ("KalamIcons").
 * Thin rounded strokes (1.75f) for resting states and smooth filled/even-odd paths for active states.
 */
object KalamIcons {

    private val InkBrush = SolidColor(Color.Black)

    // -------------------------------------------------------------------------
    // Primary Navigation Icons (SF Symbols Inspired Selected + Unselected Pairs)
    // -------------------------------------------------------------------------

    /** کتب خانہ — SF books.vertical rounded spines */
    val KutubKhana: ImageVector by lazy {
        vectorIcon("Kalam.KutubKhana") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Book 1
                moveTo(4.2f, 4.6f); lineTo(7.4f, 4.6f); lineTo(7.4f, 19.4f); lineTo(4.2f, 19.4f); close()
                // Book 2
                moveTo(9.4f, 3.8f); lineTo(12.8f, 3.8f); lineTo(12.8f, 19.4f); lineTo(9.4f, 19.4f); close()
                // Book 3 (tilted slightly)
                moveTo(14.8f, 5.2f); lineTo(18.0f, 4.5f); lineTo(20.4f, 18.8f); lineTo(17.2f, 19.5f); close()
            }
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4.6f, 8.2f); lineTo(7.0f, 8.2f)
                moveTo(9.8f, 7.6f); lineTo(12.4f, 7.6f)
            }
        }
    }

    val KutubKhanaSelected: ImageVector by lazy {
        vectorIcon("Kalam.KutubKhanaSelected") {
            path(
                fill = InkBrush,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(4.0f, 4.5f); lineTo(7.6f, 4.5f); lineTo(7.6f, 19.6f); lineTo(4.0f, 19.6f); close()
                moveTo(4.8f, 7.6f); lineTo(6.8f, 7.6f); lineTo(6.8f, 9.0f); lineTo(4.8f, 9.0f); close()

                moveTo(9.3f, 3.6f); lineTo(13.0f, 3.6f); lineTo(13.0f, 19.6f); lineTo(9.3f, 19.6f); close()
                moveTo(10.1f, 6.8f); lineTo(12.2f, 6.8f); lineTo(12.2f, 8.2f); lineTo(10.1f, 8.2f); close()

                moveTo(14.6f, 5.0f); lineTo(18.1f, 4.3f); lineTo(20.6f, 18.9f); lineTo(17.1f, 19.6f); close()
            }
        }
    }

    /** تلاش — Minimal SF magnifyingglass */
    val Talash: ImageVector by lazy {
        vectorIcon("Kalam.Talash") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.6f, 4.0f)
                arcTo(6.6f, 6.6f, 0f, true, true, 10.59f, 4.0f)
                close()
                moveTo(15.5f, 15.5f)
                lineTo(20.2f, 20.2f)
            }
        }
    }

    val TalashSelected: ImageVector by lazy {
        vectorIcon("Kalam.TalashSelected") {
            path(
                fill = InkBrush,
                fillAlpha = 0.20f,
                stroke = InkBrush,
                strokeLineWidth = 2.25f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10.6f, 4.0f)
                arcTo(6.6f, 6.6f, 0f, true, true, 10.59f, 4.0f)
                close()
                moveTo(15.5f, 15.5f)
                lineTo(20.4f, 20.4f)
            }
        }
    }

    /** موضوعات — SF square.grid.2x2 rounded squircles */
    val Mozooaat: ImageVector by lazy {
        vectorIcon("Kalam.Mozooaat") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 5.8f); curveTo(4.0f, 4.6f, 4.6f, 4.0f, 5.8f, 4.0f)
                lineTo(9.0f, 4.0f); curveTo(10.2f, 4.0f, 10.8f, 4.6f, 10.8f, 5.8f)
                lineTo(10.8f, 9.0f); curveTo(10.8f, 10.2f, 10.2f, 10.8f, 9.0f, 10.8f)
                lineTo(5.8f, 10.8f); curveTo(4.6f, 10.8f, 4.0f, 10.2f, 4.0f, 9.0f); close()

                moveTo(13.2f, 5.8f); curveTo(13.2f, 4.6f, 13.8f, 4.0f, 15.0f, 4.0f)
                lineTo(18.2f, 4.0f); curveTo(19.4f, 4.0f, 20.0f, 4.6f, 20.0f, 5.8f)
                lineTo(20.0f, 9.0f); curveTo(20.0f, 10.2f, 19.4f, 10.8f, 18.2f, 10.8f)
                lineTo(15.0f, 10.8f); curveTo(13.8f, 10.8f, 13.2f, 10.2f, 13.2f, 9.0f); close()

                moveTo(4.0f, 15.0f); curveTo(4.0f, 13.8f, 4.6f, 13.2f, 5.8f, 13.2f)
                lineTo(9.0f, 13.2f); curveTo(10.2f, 13.2f, 10.8f, 13.8f, 10.8f, 15.0f)
                lineTo(10.8f, 18.2f); curveTo(10.8f, 19.4f, 10.2f, 20.0f, 9.0f, 20.0f)
                lineTo(5.8f, 20.0f); curveTo(4.6f, 20.0f, 4.0f, 19.4f, 4.0f, 18.2f); close()

                moveTo(13.2f, 15.0f); curveTo(13.2f, 13.8f, 13.8f, 13.2f, 15.0f, 13.2f)
                lineTo(18.2f, 13.2f); curveTo(19.4f, 13.2f, 20.0f, 13.8f, 20.0f, 15.0f)
                lineTo(20.0f, 18.2f); curveTo(20.0f, 19.4f, 19.4f, 20.0f, 18.2f, 20.0f)
                lineTo(15.0f, 20.0f); curveTo(13.8f, 20.0f, 13.2f, 19.4f, 13.2f, 18.2f); close()
            }
        }
    }

    val MozooaatSelected: ImageVector by lazy {
        vectorIcon("Kalam.MozooaatSelected") {
            path(fill = InkBrush) {
                moveTo(3.8f, 5.8f); curveTo(3.8f, 4.5f, 4.5f, 3.8f, 5.8f, 3.8f)
                lineTo(9.0f, 3.8f); curveTo(10.3f, 3.8f, 11.0f, 4.5f, 11.0f, 5.8f)
                lineTo(11.0f, 9.0f); curveTo(11.0f, 10.3f, 10.3f, 11.0f, 9.0f, 11.0f)
                lineTo(5.8f, 11.0f); curveTo(4.5f, 11.0f, 3.8f, 10.3f, 3.8f, 9.0f); close()

                moveTo(13.0f, 5.8f); curveTo(13.0f, 4.5f, 13.7f, 3.8f, 15.0f, 3.8f)
                lineTo(18.2f, 3.8f); curveTo(19.5f, 3.8f, 20.2f, 4.5f, 20.2f, 5.8f)
                lineTo(20.2f, 9.0f); curveTo(20.2f, 10.3f, 19.5f, 11.0f, 18.2f, 11.0f)
                lineTo(15.0f, 11.0f); curveTo(13.7f, 11.0f, 13.0f, 10.3f, 13.0f, 9.0f); close()

                moveTo(3.8f, 15.0f); curveTo(3.8f, 13.7f, 4.5f, 13.0f, 5.8f, 13.0f)
                lineTo(9.0f, 13.0f); curveTo(10.3f, 13.0f, 11.0f, 13.7f, 11.0f, 15.0f)
                lineTo(11.0f, 18.2f); curveTo(11.0f, 19.5f, 10.3f, 20.2f, 9.0f, 20.2f)
                lineTo(5.8f, 20.2f); curveTo(4.5f, 20.2f, 3.8f, 19.5f, 3.8f, 18.2f); close()

                moveTo(13.0f, 15.0f); curveTo(13.0f, 13.7f, 13.7f, 13.0f, 15.0f, 13.0f)
                lineTo(18.2f, 13.0f); curveTo(19.5f, 13.0f, 20.2f, 13.7f, 20.2f, 15.0f)
                lineTo(20.2f, 18.2f); curveTo(20.2f, 19.5f, 19.5f, 20.2f, 18.2f, 20.2f)
                lineTo(15.0f, 20.2f); curveTo(13.7f, 20.2f, 13.0f, 19.5f, 13.0f, 18.2f); close()
            }
        }
    }

    /** پسندیدہ — Clean iOS heart / heart.fill */
    val Pasandeeda: ImageVector by lazy {
        vectorIcon("Kalam.Pasandeeda") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 20.0f)
                curveTo(12f, 20.0f, 3.4f, 14.8f, 3.4f, 9.0f)
                curveTo(3.4f, 6.0f, 5.7f, 4.0f, 8.4f, 4.0f)
                curveTo(10.1f, 4.0f, 11.3f, 4.9f, 12f, 6.2f)
                curveTo(12.7f, 4.9f, 13.9f, 4.0f, 15.6f, 4.0f)
                curveTo(18.3f, 4.0f, 20.6f, 6.0f, 20.6f, 9.0f)
                curveTo(20.6f, 14.8f, 12f, 20.0f, 12f, 20.0f)
                close()
            }
        }
    }

    val PasandeedaSelected: ImageVector by lazy {
        vectorIcon("Kalam.PasandeedaSelected") {
            path(fill = InkBrush) {
                moveTo(12f, 20.2f)
                curveTo(12f, 20.2f, 3.2f, 14.9f, 3.2f, 8.9f)
                curveTo(3.2f, 5.8f, 5.6f, 3.8f, 8.4f, 3.8f)
                curveTo(10.2f, 3.8f, 11.4f, 4.8f, 12f, 6.0f)
                curveTo(12.6f, 4.8f, 13.8f, 3.8f, 15.6f, 3.8f)
                curveTo(18.4f, 3.8f, 20.8f, 5.8f, 20.8f, 8.9f)
                curveTo(20.8f, 14.9f, 12f, 20.2f, 12f, 20.2f)
                close()
            }
        }
    }

    /** تعارف — iOS info.circle / info.circle.fill */
    val Taaruf: ImageVector by lazy {
        vectorIcon("Kalam.Taaruf") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.0f)
                arcTo(9.0f, 9.0f, 0f, true, true, 11.99f, 3.0f)
                close()
                moveTo(12f, 10.6f); lineTo(12f, 16.4f)
            }
            path(fill = InkBrush) {
                moveTo(12f, 6.9f); arcTo(1.1f, 1.1f, 0f, true, true, 11.99f, 6.9f); close()
            }
        }
    }

    val TaarufSelected: ImageVector by lazy {
        vectorIcon("Kalam.TaarufSelected") {
            path(
                fill = InkBrush,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(12f, 2.8f)
                arcTo(9.2f, 9.2f, 0f, true, true, 11.99f, 2.8f)
                close()
                moveTo(12f, 6.6f)
                arcTo(1.15f, 1.15f, 0f, true, true, 11.99f, 6.6f)
                close()
                moveTo(11.1f, 10.5f); lineTo(12.9f, 10.5f); lineTo(12.9f, 16.8f); lineTo(11.1f, 16.8f); close()
            }
        }
    }

    // -------------------------------------------------------------------------
    // System, Reading Surface & Typography SF Symbols
    // -------------------------------------------------------------------------

    /** SF sun.max */
    val MihrabSun: ImageVector by lazy {
        vectorIcon("Kalam.MihrabSun") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 7.6f)
                arcTo(4.4f, 4.4f, 0f, true, true, 11.99f, 7.6f)
                close()
                moveTo(12f, 2.4f); lineTo(12f, 4.6f)
                moveTo(12f, 19.4f); lineTo(12f, 21.6f)
                moveTo(2.4f, 12f); lineTo(4.6f, 12f)
                moveTo(19.4f, 12f); lineTo(21.6f, 12f)
                moveTo(5.2f, 5.2f); lineTo(6.8f, 6.8f)
                moveTo(17.2f, 17.2f); lineTo(18.8f, 18.8f)
                moveTo(18.8f, 5.2f); lineTo(17.2f, 6.8f)
                moveTo(6.8f, 17.2f); lineTo(5.2f, 18.8f)
            }
        }
    }

    /** SF moon.stars */
    val HilalMoon: ImageVector by lazy {
        vectorIcon("Kalam.HilalMoon") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.8f, 3.6f)
                arcTo(8.3f, 8.3f, 0f, true, false, 20.4f, 15.2f)
                arcTo(6.8f, 6.8f, 0f, true, true, 14.8f, 3.6f)
                close()
            }
            path(fill = InkBrush) {
                moveTo(17.8f, 4.4f); lineTo(18.4f, 5.8f); lineTo(19.8f, 6.4f)
                lineTo(18.4f, 7.0f); lineTo(17.8f, 8.4f); lineTo(17.2f, 7.0f)
                lineTo(15.8f, 6.4f); lineTo(17.2f, 5.8f); close()
            }
        }
    }

    /** اردو کلام — SF book (open symmetrical volume) */
    val UrduDiwan: ImageVector by lazy {
        vectorIcon("Kalam.UrduDiwan") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 6.2f)
                curveTo(9.4f, 4.6f, 5.8f, 4.6f, 3.4f, 5.6f)
                lineTo(3.4f, 18.4f)
                curveTo(5.8f, 17.4f, 9.4f, 17.4f, 12f, 19.0f)
                curveTo(14.6f, 17.4f, 18.2f, 17.4f, 20.6f, 18.4f)
                lineTo(20.6f, 5.6f)
                curveTo(18.2f, 4.6f, 14.6f, 4.6f, 12f, 6.2f)
                close()
                moveTo(12f, 6.2f); lineTo(12f, 19.0f)
            }
        }
    }

    /** فارسی کلام — SF pencil.and.outline */
    val QalamReed: ImageVector by lazy {
        vectorIcon("Kalam.QalamReed") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.2f, 3.6f)
                lineTo(20.4f, 6.8f)
                lineTo(8.4f, 18.8f)
                lineTo(4.0f, 20.0f)
                lineTo(5.2f, 15.6f)
                close()
                moveTo(14.4f, 6.4f); lineTo(17.6f, 9.6f)
            }
        }
    }

    /** خطِ تحریر — SF textformat.size / nib */
    val CalligraphyNib: ImageVector by lazy {
        vectorIcon("Kalam.CalligraphyNib") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                lineTo(17.4f, 11.4f)
                lineTo(15.0f, 16.4f)
                lineTo(9.0f, 16.4f)
                lineTo(6.6f, 11.4f)
                close()
                moveTo(12f, 3.4f); lineTo(12f, 10.0f)
                moveTo(7.2f, 19.6f); lineTo(16.8f, 19.6f)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Verse Action & Discovery SF Symbols
    // -------------------------------------------------------------------------

    /** SF sparkles */
    val ChiraghLala: ImageVector by lazy {
        vectorIcon("Kalam.ChiraghLala") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.5f, 3.4f); lineTo(12.2f, 8.8f); lineTo(17.6f, 10.5f)
                lineTo(12.2f, 12.2f); lineTo(10.5f, 17.6f); lineTo(8.8f, 12.2f)
                lineTo(3.4f, 10.5f); lineTo(8.8f, 8.8f); close()
            }
            path(fill = InkBrush) {
                moveTo(18.2f, 14.8f); lineTo(19.0f, 17.0f); lineTo(21.2f, 17.8f)
                lineTo(19.0f, 18.6f); lineTo(18.2f, 20.8f); lineTo(17.4f, 18.6f)
                lineTo(15.2f, 17.8f); lineTo(17.4f, 17.0f); close()
            }
        }
    }

    /** لفظ پر ٹچ کریں — SF hand.tap */
    val LughatGem: ImageVector by lazy {
        vectorIcon("Kalam.LughatGem") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.8f, 8.6f)
                arcTo(4.2f, 4.2f, 0f, true, true, 15.6f, 8.6f)
                moveTo(11.4f, 8.4f)
                lineTo(11.4f, 16.0f)
                lineTo(8.8f, 13.8f)
                curveTo(7.9f, 13.1f, 6.8f, 14.2f, 7.6f, 15.2f)
                lineTo(11.4f, 20.0f)
                lineTo(17.8f, 20.0f)
                lineTo(18.6f, 13.8f)
                curveTo(18.8f, 12.6f, 17.2f, 11.8f, 14.4f, 12.0f)
                lineTo(14.4f, 8.4f)
                curveTo(14.4f, 6.9f, 11.4f, 6.9f, 11.4f, 8.4f)
                close()
            }
        }
    }

    /** SF bookmark / bookmark.fill */
    val ShamsaBookmark: ImageVector by lazy {
        vectorIcon("Kalam.ShamsaBookmark") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.4f, 20.4f)
                lineTo(6.4f, 5.4f)
                curveTo(6.4f, 4.1f, 7.2f, 3.4f, 8.6f, 3.4f)
                lineTo(15.4f, 3.4f)
                curveTo(16.8f, 3.4f, 17.6f, 4.1f, 17.6f, 5.4f)
                lineTo(17.6f, 20.4f)
                lineTo(12f, 16.2f)
                close()
            }
        }
    }

    val ShamsaBookmarkFilled: ImageVector by lazy {
        vectorIcon("Kalam.ShamsaBookmarkFilled") {
            path(fill = InkBrush) {
                moveTo(6.2f, 20.6f)
                lineTo(6.2f, 5.4f)
                curveTo(6.2f, 4.0f, 7.1f, 3.2f, 8.6f, 3.2f)
                lineTo(15.4f, 3.2f)
                curveTo(16.9f, 3.2f, 17.8f, 4.0f, 17.8f, 5.4f)
                lineTo(17.8f, 20.6f)
                lineTo(12f, 16.2f)
                close()
            }
        }
    }

    /** SF doc.on.doc */
    val ParchmentCopy: ImageVector by lazy {
        vectorIcon("Kalam.ParchmentCopy") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.8f, 6.8f); lineTo(8.8f, 4.2f)
                curveTo(8.8f, 3.5f, 9.3f, 3.0f, 10.0f, 3.0f)
                lineTo(17.8f, 3.0f)
                curveTo(18.5f, 3.0f, 19.0f, 3.5f, 19.0f, 4.2f)
                lineTo(19.0f, 15.2f)
                curveTo(19.0f, 15.9f, 18.5f, 16.4f, 17.8f, 16.4f)
                lineTo(15.6f, 16.4f)

                moveTo(6.2f, 7.4f); lineTo(14.4f, 7.4f)
                curveTo(15.1f, 7.4f, 15.6f, 7.9f, 15.6f, 8.6f)
                lineTo(15.6f, 19.8f)
                curveTo(15.6f, 20.5f, 15.1f, 21.0f, 14.4f, 21.0f)
                lineTo(6.2f, 21.0f)
                curveTo(5.5f, 21.0f, 5.0f, 20.5f, 5.0f, 19.8f)
                lineTo(5.0f, 8.6f)
                curveTo(5.0f, 7.9f, 5.5f, 7.4f, 6.2f, 7.4f)
                close()
            }
        }
    }

    /** SF square.and.arrow.up (classic iOS share icon) */
    val ParwazShare: ImageVector by lazy {
        vectorIcon("Kalam.ParwazShare") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 14.2f); lineTo(12f, 3.4f)
                moveTo(8.4f, 6.8f); lineTo(12f, 3.2f); lineTo(15.6f, 6.8f)
                moveTo(8.2f, 9.6f); lineTo(6.0f, 9.6f)
                curveTo(5.1f, 9.6f, 4.6f, 10.1f, 4.6f, 11.0f)
                lineTo(4.6f, 19.2f)
                curveTo(4.6f, 20.1f, 5.1f, 20.6f, 6.0f, 20.6f)
                lineTo(18.0f, 20.6f)
                curveTo(18.9f, 20.6f, 19.4f, 20.1f, 19.4f, 19.2f)
                lineTo(19.4f, 11.0f)
                curveTo(19.4f, 10.1f, 18.9f, 9.6f, 18.0f, 9.6f)
                lineTo(15.8f, 9.6f)
            }
        }
    }

    /** SF square.and.pencil */
    val QalamNote: ImageVector by lazy {
        vectorIcon("Kalam.QalamNote") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.8f, 4.6f); lineTo(6.0f, 4.6f)
                curveTo(5.0f, 4.6f, 4.4f, 5.2f, 4.4f, 6.2f)
                lineTo(4.4f, 18.0f)
                curveTo(4.4f, 19.0f, 5.0f, 19.6f, 6.0f, 19.6f)
                lineTo(17.8f, 19.6f)
                curveTo(18.8f, 19.6f, 19.4f, 19.0f, 19.4f, 18.0f)
                lineTo(19.4f, 11.2f)

                moveTo(19.6f, 3.6f); lineTo(20.6f, 4.6f)
                lineTo(11.8f, 13.4f); lineTo(9.4f, 14.4f); lineTo(10.4f, 12.0f); close()
            }
        }
    }

    /** SF character.bubble / translate */
    val TarjumaScroll: ImageVector by lazy {
        vectorIcon("Kalam.TarjumaScroll") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.8f, 4.4f); lineTo(12.2f, 4.4f); lineTo(12.2f, 12.0f); lineTo(3.8f, 12.0f); close()
                moveTo(11.8f, 12.0f); lineTo(20.2f, 12.0f); lineTo(20.2f, 19.6f); lineTo(11.8f, 19.6f); close()
                moveTo(14.8f, 5.8f); curveTo(17.6f, 5.8f, 18.8f, 7.6f, 18.8f, 9.6f)
                moveTo(9.2f, 18.2f); curveTo(6.4f, 18.2f, 5.2f, 16.4f, 5.2f, 14.4f)
                moveTo(6.0f, 8.2f); lineTo(10.0f, 8.2f)
                moveTo(14.0f, 15.8f); lineTo(18.0f, 15.8f)
            }
        }
    }

    /** SF star.leadinghalf.filled */
    val HikmatSpark: ImageVector by lazy {
        vectorIcon("Kalam.HikmatSpark") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                lineTo(14.6f, 8.4f)
                lineTo(20.8f, 9.2f)
                lineTo(16.2f, 13.6f)
                lineTo(17.4f, 19.8f)
                lineTo(12f, 16.8f)
                lineTo(6.6f, 19.8f)
                lineTo(7.8f, 13.6f)
                lineTo(3.2f, 9.2f)
                lineTo(9.4f, 8.4f)
                close()
            }
        }
    }

    /** SF book.closed */
    val LughatBook: ImageVector by lazy {
        vectorIcon("Kalam.LughatBook") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.2f, 3.4f); lineTo(17.8f, 3.4f)
                curveTo(18.6f, 3.4f, 19.0f, 3.8f, 19.0f, 4.6f)
                lineTo(19.0f, 17.6f)
                lineTo(7.2f, 17.6f)
                curveTo(5.8f, 17.6f, 5.0f, 18.4f, 5.0f, 19.2f)
                curveTo(5.0f, 20.0f, 5.8f, 20.6f, 7.2f, 20.6f)
                lineTo(19.0f, 20.6f)
                moveTo(5.0f, 19.2f); lineTo(5.0f, 5.2f)
                curveTo(5.0f, 4.0f, 5.4f, 3.4f, 6.2f, 3.4f)
                moveTo(9.0f, 8.2f); lineTo(15.2f, 8.2f)
                moveTo(9.0f, 11.4f); lineTo(13.6f, 11.4f)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Utility, Navigation Chevrons, Seals & Keyboard Icons
    // -------------------------------------------------------------------------

    /** SF arrow.clockwise */
    val RefreshCycle: ImageVector by lazy {
        vectorIcon("Kalam.RefreshCycle") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.8f, 9.2f)
                arcTo(7.4f, 7.4f, 0f, true, false, 18.4f, 16.0f)
                moveTo(19.6f, 4.6f); lineTo(19.2f, 9.4f); lineTo(14.4f, 9.0f)
            }
        }
    }

    /** SF bookmark.circle */
    val LastReadLantern: ImageVector by lazy {
        vectorIcon("Kalam.LastReadLantern") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                arcTo(9.2f, 9.2f, 0f, true, true, 11.99f, 2.8f)
                close()
                moveTo(9.2f, 16.6f); lineTo(9.2f, 7.8f); lineTo(14.8f, 7.8f)
                lineTo(14.8f, 16.6f); lineTo(12f, 14.4f); close()
            }
        }
    }

    /** SF checkmark.seal */
    val VerifiedSeal: ImageVector by lazy {
        vectorIcon("Kalam.VerifiedSeal") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                arcTo(9.2f, 9.2f, 0f, true, true, 11.99f, 2.8f)
                close()
                moveTo(8.4f, 12.2f); lineTo(10.8f, 14.8f); lineTo(15.8f, 9.4f)
            }
        }
    }

    /** SF checkmark.shield */
    val OfflineVault: ImageVector by lazy {
        vectorIcon("Kalam.OfflineVault") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.8f)
                lineTo(19.0f, 5.4f)
                lineTo(19.0f, 11.6f)
                curveTo(19.0f, 16.4f, 15.8f, 19.6f, 12f, 21.2f)
                curveTo(8.2f, 19.6f, 5.0f, 16.4f, 5.0f, 11.6f)
                lineTo(5.0f, 5.4f)
                close()
                moveTo(8.8f, 12.0f); lineTo(11.0f, 14.4f); lineTo(15.6f, 9.6f)
            }
        }
    }

    /** AutoMirrored iOS Back Arrow */
    val BackArrowRtl: ImageVector by lazy {
        vectorIcon("Kalam.BackArrowRtl", autoMirror = true) {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.0f, 12f); lineTo(5.4f, 12f)
                moveTo(11.4f, 5.8f); lineTo(5.2f, 12f); lineTo(11.4f, 18.2f)
            }
        }
    }

    /** Non-mirrored LTR Back Arrow pointing left */
    val BackArrowLtr: ImageVector by lazy {
        vectorIcon("Kalam.BackArrowLtr", autoMirror = false) {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.0f, 12f); lineTo(5.4f, 12f)
                moveTo(11.4f, 5.8f); lineTo(5.2f, 12f); lineTo(11.4f, 18.2f)
            }
        }
    }

    /** Default AutoMirrored Back Arrow */
    val BackArrow: ImageVector by lazy { BackArrowRtl }

    val ChevronLeftArc: ImageVector by lazy {
        vectorIcon("Kalam.ChevronLeftArc", autoMirror = true) {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.0f, 5.6f); lineTo(8.6f, 12f); lineTo(15.0f, 18.4f)
            }
        }
    }

    val ChevronRightArc: ImageVector by lazy {
        vectorIcon("Kalam.ChevronRightArc", autoMirror = false) {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.0f, 5.6f); lineTo(15.4f, 12f); lineTo(9.0f, 18.4f)
            }
        }
    }

    val ChevronDownArc: ImageVector by lazy {
        vectorIcon("Kalam.ChevronDownArc") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.6f, 9.0f); lineTo(12f, 15.4f); lineTo(18.4f, 9.0f)
            }
        }
    }

    val ClearCross: ImageVector by lazy {
        vectorIcon("Kalam.ClearCross") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6.4f, 6.4f); lineTo(17.6f, 17.6f)
                moveTo(17.6f, 6.4f); lineTo(6.4f, 17.6f)
            }
        }
    }

    val EmptySearch: ImageVector by lazy {
        vectorIcon("Kalam.EmptySearch") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10.8f, 4.2f); arcTo(6.6f, 6.6f, 0f, true, true, 10.79f, 4.2f); close()
                moveTo(15.6f, 15.6f); lineTo(20.2f, 20.2f)
                moveTo(8.4f, 10.8f); lineTo(13.2f, 10.8f)
            }
        }
    }

    val KeyboardGlyph: ImageVector by lazy {
        vectorIcon("Kalam.KeyboardGlyph") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 6.2f); lineTo(19.8f, 6.2f)
                curveTo(20.5f, 6.2f, 21.0f, 6.7f, 21.0f, 7.4f)
                lineTo(21.0f, 16.6f)
                curveTo(21.0f, 17.3f, 20.5f, 17.8f, 19.8f, 17.8f)
                lineTo(4.2f, 17.8f)
                curveTo(3.5f, 17.8f, 3.0f, 17.3f, 3.0f, 16.6f)
                lineTo(3.0f, 7.4f)
                curveTo(3.0f, 6.7f, 3.5f, 6.2f, 4.2f, 6.2f)
                close()
                moveTo(6.4f, 9.6f); lineTo(7.4f, 9.6f)
                moveTo(10.2f, 9.6f); lineTo(11.2f, 9.6f)
                moveTo(14.0f, 9.6f); lineTo(15.0f, 9.6f)
                moveTo(17.2f, 9.6f); lineTo(18.0f, 9.6f)
                moveTo(6.4f, 12.6f); lineTo(7.4f, 12.6f)
                moveTo(10.2f, 12.6f); lineTo(11.2f, 12.6f)
                moveTo(14.0f, 12.6f); lineTo(15.0f, 12.6f)
                moveTo(8.0f, 15.2f); lineTo(16.0f, 15.2f)
            }
        }
    }

    val SpacebarGlyph: ImageVector by lazy {
        vectorIcon("Kalam.SpacebarGlyph") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.4f, 10.2f); lineTo(4.4f, 15.0f); lineTo(19.6f, 15.0f); lineTo(19.6f, 10.2f)
            }
        }
    }

    val BackspaceGlyph: ImageVector by lazy {
        vectorIcon("Kalam.BackspaceGlyph", autoMirror = true) {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.8f, 5.4f); lineTo(20.4f, 5.4f); lineTo(20.4f, 18.6f)
                lineTo(8.8f, 18.6f); lineTo(3.4f, 12f); close()
                moveTo(12.2f, 9.4f); lineTo(16.8f, 14.6f)
                moveTo(16.8f, 9.4f); lineTo(12.2f, 14.6f)
            }
        }
    }

    /** محفلِ اشعار — SF rectangle.stack */
    val DeckCards: ImageVector by lazy {
        vectorIcon("Kalam.DeckCards") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.4f, 3.6f); lineTo(16.6f, 3.6f)
                moveTo(5.8f, 6.2f); lineTo(18.2f, 6.2f)
                moveTo(5.6f, 8.8f); lineTo(18.4f, 8.8f)
                curveTo(19.2f, 8.8f, 19.6f, 9.2f, 19.6f, 10.0f)
                lineTo(19.6f, 18.8f)
                curveTo(19.6f, 19.6f, 19.2f, 20.0f, 18.4f, 20.0f)
                lineTo(5.6f, 20.0f)
                curveTo(4.8f, 20.0f, 4.4f, 19.6f, 4.4f, 18.8f)
                lineTo(4.4f, 10.0f)
                curveTo(4.4f, 9.2f, 4.8f, 8.8f, 5.6f, 8.8f)
                close()
            }
        }
    }

    /** SF diamond */
    val MoodSpark: ImageVector by lazy {
        vectorIcon("Kalam.MoodSpark") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                lineTo(14.5f, 9.5f)
                lineTo(20.8f, 12f)
                lineTo(14.5f, 14.5f)
                lineTo(12f, 20.8f)
                lineTo(9.5f, 14.5f)
                lineTo(3.2f, 12f)
                lineTo(9.5f, 9.5f)
                close()
            }
        }
    }

    /** SF scope */
    val SpotlightFocus: ImageVector by lazy {
        vectorIcon("Kalam.SpotlightFocus") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 4.2f); arcTo(7.8f, 7.8f, 0f, true, true, 11.99f, 4.2f)
            }
            path(fill = InkBrush) {
                moveTo(12f, 9.4f); arcTo(2.6f, 2.6f, 0f, true, true, 11.99f, 9.4f); close()
            }
        }
    }

    /** SF line.3.horizontal */
    val MenuLines: ImageVector by lazy {
        vectorIcon("Kalam.MenuLines") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.95f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4.4f, 6.8f); lineTo(19.6f, 6.8f)
                moveTo(4.4f, 12.0f); lineTo(19.6f, 12.0f)
                moveTo(4.4f, 17.2f); lineTo(19.6f, 17.2f)
            }
        }
    }

    /** SF lightbulb */
    val ConceptLamp: ImageVector by lazy {
        vectorIcon("Kalam.ConceptLamp") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                curveTo(8.5f, 3.2f, 6.0f, 5.7f, 6.0f, 9.0f)
                curveTo(6.0f, 11.3f, 7.6f, 13.0f, 8.8f, 14.4f)
                lineTo(15.2f, 14.4f)
                curveTo(16.4f, 13.0f, 18.0f, 11.3f, 18.0f, 9.0f)
                curveTo(18.0f, 5.7f, 15.5f, 3.2f, 12f, 3.2f)
                close()
                moveTo(9.4f, 17.4f); lineTo(14.6f, 17.4f)
                moveTo(10.4f, 20.2f); lineTo(13.6f, 20.2f)
            }
        }
    }

    /** SF waveform (modern vertical acoustic bars) */
    val AudioVoice: ImageVector by lazy {
        vectorIcon("Kalam.AudioVoice") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4.6f, 10.2f); lineTo(4.6f, 13.8f)
                moveTo(8.3f, 6.8f); lineTo(8.3f, 17.2f)
                moveTo(12.0f, 4.0f); lineTo(12.0f, 20.0f)
                moveTo(15.7f, 7.6f); lineTo(15.7f, 16.4f)
                moveTo(19.4f, 10.2f); lineTo(19.4f, 13.8f)
            }
        }
    }

    /** SF play.fill */
    val PlayTriangle: ImageVector by lazy {
        vectorIcon("Kalam.PlayTriangle") {
            path(
                fill = InkBrush,
                stroke = InkBrush,
                strokeLineWidth = 1.4f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.4f, 5.2f); lineTo(18.6f, 12f); lineTo(7.4f, 18.8f); close()
            }
        }
    }

    /** SF pause.fill */
    val PauseBars: ImageVector by lazy {
        vectorIcon("Kalam.PauseBars") {
            path(fill = InkBrush) {
                moveTo(6.8f, 5.2f); lineTo(10.2f, 5.2f); lineTo(10.2f, 18.8f); lineTo(6.8f, 18.8f); close()
                moveTo(13.8f, 5.2f); lineTo(17.2f, 5.2f); lineTo(17.2f, 18.8f); lineTo(13.8f, 18.8f); close()
            }
        }
    }

    /** SF flame */
    val StreakFlame: ImageVector by lazy {
        vectorIcon("Kalam.StreakFlame") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.0f)
                curveTo(15.4f, 6.6f, 18.2f, 9.8f, 18.2f, 14.2f)
                curveTo(18.2f, 18.0f, 15.5f, 20.8f, 12f, 20.8f)
                curveTo(8.5f, 20.8f, 5.8f, 18.0f, 5.8f, 14.2f)
                curveTo(5.8f, 10.6f, 8.2f, 7.6f, 9.8f, 5.8f)
                curveTo(10.2f, 8.2f, 11.2f, 9.2f, 12f, 3.0f)
                close()
            }
        }
    }

    /** SF list.bullet.clipboard */
    val QuizScroll: ImageVector by lazy {
        vectorIcon("Kalam.QuizScroll") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.2f, 4.0f); lineTo(17.8f, 4.0f)
                curveTo(18.6f, 4.0f, 19.0f, 4.4f, 19.0f, 5.2f)
                lineTo(19.0f, 18.8f)
                curveTo(19.0f, 19.6f, 18.6f, 20.0f, 17.8f, 20.0f)
                lineTo(6.2f, 20.0f)
                curveTo(5.4f, 20.0f, 5.0f, 19.6f, 5.0f, 18.8f)
                lineTo(5.0f, 5.2f)
                curveTo(5.0f, 4.4f, 5.4f, 4.0f, 6.2f, 4.0f)
                close()
                moveTo(8.2f, 8.8f); lineTo(15.8f, 8.8f)
                moveTo(8.2f, 12.2f); lineTo(13.8f, 12.2f)
                moveTo(9.0f, 15.8f); lineTo(11.2f, 17.6f); lineTo(15.2f, 14.2f)
            }
        }
    }

    /** SF arrow.up.left.and.arrow.down.right */
    val FullscreenExpand: ImageVector by lazy {
        vectorIcon("Kalam.FullscreenExpand") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 9.0f); lineTo(4.2f, 4.2f); lineTo(9.0f, 4.2f)
                moveTo(15.0f, 4.2f); lineTo(19.8f, 4.2f); lineTo(19.8f, 9.0f)
                moveTo(19.8f, 15.0f); lineTo(19.8f, 19.8f); lineTo(15.0f, 19.8f)
                moveTo(9.0f, 19.8f); lineTo(4.2f, 19.8f); lineTo(4.2f, 15.0f)
            }
        }
    }

    /** SF folder */
    val ByaazFolder: ImageVector by lazy {
        vectorIcon("Kalam.ByaazFolder") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.4f, 5.2f)
                lineTo(9.8f, 5.2f)
                lineTo(11.8f, 7.6f)
                lineTo(19.6f, 7.6f)
                curveTo(20.2f, 7.6f, 20.6f, 8.0f, 20.6f, 8.6f)
                lineTo(20.6f, 18.0f)
                curveTo(20.6f, 18.6f, 20.2f, 19.0f, 19.6f, 19.0f)
                lineTo(4.4f, 19.0f)
                curveTo(3.8f, 19.0f, 3.4f, 18.6f, 3.4f, 18.0f)
                lineTo(3.4f, 6.2f)
                curveTo(3.4f, 5.6f, 3.8f, 5.2f, 4.4f, 5.2f)
                close()
            }
        }
    }

    /** SF list.bullet */
    val RadifIndex: ImageVector by lazy {
        vectorIcon("Kalam.RadifIndex") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(8.2f, 6.8f); lineTo(19.2f, 6.8f)
                moveTo(8.2f, 12.0f); lineTo(19.2f, 12.0f)
                moveTo(8.2f, 17.2f); lineTo(19.2f, 17.2f)
            }
            path(fill = InkBrush) {
                moveTo(5.0f, 5.8f); arcTo(1.0f, 1.0f, 0f, true, true, 4.99f, 5.8f); close()
                moveTo(5.0f, 11.0f); arcTo(1.0f, 1.0f, 0f, true, true, 4.99f, 11.0f); close()
                moveTo(5.0f, 16.2f); arcTo(1.0f, 1.0f, 0f, true, true, 4.99f, 16.2f); close()
            }
        }
    }

    /** SF photo */
    val PosterCard: ImageVector by lazy {
        vectorIcon("Kalam.PosterCard") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 3.8f); lineTo(18.8f, 3.8f)
                curveTo(19.4f, 3.8f, 19.8f, 4.2f, 19.8f, 4.8f)
                lineTo(19.8f, 19.2f)
                curveTo(19.8f, 19.8f, 19.4f, 20.2f, 18.8f, 20.2f)
                lineTo(5.2f, 20.2f)
                curveTo(4.6f, 20.2f, 4.2f, 19.8f, 4.2f, 19.2f)
                lineTo(4.2f, 4.8f)
                curveTo(4.2f, 4.2f, 4.6f, 3.8f, 5.2f, 3.8f)
                close()
                moveTo(7.4f, 16.4f); lineTo(10.8f, 12.4f); lineTo(13.4f, 15.0f)
                lineTo(15.2f, 13.2f); lineTo(17.4f, 16.4f)
            }
        }
    }

    /** SF bell */
    val NotificationBell: ImageVector by lazy {
        vectorIcon("Kalam.NotificationBell") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.4f)
                curveTo(8.5f, 3.8f, 6.8f, 6.5f, 6.8f, 10.6f)
                lineTo(5.0f, 16.0f)
                lineTo(19.0f, 16.0f)
                lineTo(17.2f, 10.6f)
                curveTo(17.2f, 6.5f, 15.5f, 3.8f, 12f, 3.4f)
                close()
                moveTo(9.8f, 18.6f); curveTo(10.5f, 20.2f, 13.5f, 20.2f, 14.2f, 18.6f)
            }
        }
    }

    /** SF doc.plaintext */
    val SepiaLeaf: ImageVector by lazy {
        vectorIcon("Kalam.SepiaLeaf") {
            path(
                stroke = InkBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.2f, 3.8f); lineTo(15.2f, 3.8f); lineTo(18.6f, 7.2f)
                lineTo(18.6f, 19.6f); lineTo(6.2f, 19.6f); close()
                moveTo(9.0f, 10.4f); lineTo(15.6f, 10.4f)
                moveTo(9.0f, 14.0f); lineTo(14.2f, 14.0f)
            }
        }
    }

    private inline fun vectorIcon(
        name: String,
        autoMirror: Boolean = false,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = autoMirror
        ).apply(block).build()
    }
}
