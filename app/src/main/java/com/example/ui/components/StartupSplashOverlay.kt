package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.EmeraldPearl
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.PlumSilk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Silky iOS Liquid Glass opening splash revealing Allama Iqbal's realistic ink portrait sketch.
 */
@Composable
fun StartupSplashOverlay(
    visible: Boolean,
    fastMode: Boolean = false,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val auraProgress = remember { Animatable(if (fastMode) 1f else 0f) }
    val contourProgress = remember { Animatable(if (fastMode) 1f else 0f) }
    val portraitAlpha = remember { Animatable(0f) }
    val portraitScale = remember { Animatable(if (fastMode) 0.96f else 0.92f) }
    val titleAlpha = remember { Animatable(0f) }
    val reduceEffects = com.example.ui.theme.LocalReduceEffects.current

    LaunchedEffect(visible, fastMode, reduceEffects) {
        if (!visible) return@LaunchedEffect

        if (fastMode || reduceEffects) {
            val quickEase = CubicBezierEasing(0.22f, 0.85f, 0.28f, 1.0f)
            launch { portraitAlpha.animateTo(1f, tween(210, easing = quickEase)) }
            launch { portraitScale.animateTo(1f, tween(210, easing = quickEase)) }
            launch { titleAlpha.animateTo(1f, tween(210, easing = quickEase)) }
            delay(280L)
            onFinished()
            return@LaunchedEffect
        }

        val fluidEase = CubicBezierEasing(0.22f, 0.85f, 0.28f, 1.0f)
        launch { auraProgress.animateTo(1f, tween(520, easing = fluidEase)) }

        val contourJob = launch { contourProgress.animateTo(1f, tween(680, easing = fluidEase)) }
        delay(220L)
        val portraitReveal = launch { portraitAlpha.animateTo(1f, tween(460, easing = fluidEase)) }
        val springSettle = launch {
            portraitScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = 340f
                )
            )
        }
        val titleReveal = launch { titleAlpha.animateTo(1f, tween(380, easing = fluidEase)) }

        contourJob.join()
        portraitReveal.join()
        springSettle.join()
        titleReveal.join()

        delay(320L)
        onFinished()
    }

    val activeFont = LocalUrduFontSettings.current.fontFamily

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(90)),
        exit = fadeOut(tween(if (fastMode) 160 else 280, easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f))) +
            scaleOut(targetScale = 1.025f, animationSpec = tween(if (fastMode) 160 else 280)),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepCarbonNight,
                            PineForestDeep,
                            CarbonSlate
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished
                )
                .testTag("startup_splash_overlay")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.42f)
                val glow = auraProgress.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            EmeraldMist.copy(alpha = 0.22f * glow),
                            PlumSilk.copy(alpha = 0.06f * glow),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.46f
                    ),
                    radius = size.minDimension * 0.46f,
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(192.dp)
                        .graphicsLayer {
                            scaleX = portraitScale.value
                            scaleY = portraitScale.value
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    PineForestDeep.copy(alpha = 0.82f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.46f),
                                    EmeraldPearl.copy(alpha = 0.22f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            ),
                            shape = CircleShape
                        )
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .graphicsLayer { alpha = (1f - portraitAlpha.value * 0.72f).coerceIn(0f, 1f) }
                    ) {
                        val s = size.minDimension / 108f
                        val inkBrush = Brush.linearGradient(
                            colors = listOf(Color(0xFFF3F6F4), EmeraldPearl),
                            start = Offset(22f * s, 18f * s),
                            end = Offset(82f * s, 90f * s)
                        )
                        val p = contourProgress.value
                        if (p > 0f) {
                            drawSketchStroke(
                                path = buildOuterHeadPath(s),
                                progress = p,
                                brush = inkBrush,
                                strokeWidth = 1.6f * s
                            )
                            drawSketchStroke(
                                path = buildFacialFeatureGuidePath(s),
                                progress = ((p - 0.18f) / 0.82f).coerceIn(0f, 1f),
                                brush = inkBrush,
                                strokeWidth = 1.3f * s
                            )
                        }
                    }

                    Image(
                        painter = painterResource(id = R.drawable.ic_kalam_logo_vector),
                        contentDescription = "علامہ محمد اقبالؒ کا قلمی خاکہ",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .graphicsLayer { alpha = portraitAlpha.value }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
                ) {
                    ModernGradientHairline(
                        modifier = Modifier
                            .fillMaxWidth(0.50f)
                            .padding(bottom = 14.dp)
                    )
                    Kalam3DTitleHeader(
                        titleFontSize = 32.sp,
                        titleColor = Color(0xFFF3F5F7),
                        subtitleColor = EmeraldPearl
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val appLang = com.example.ui.theme.LocalAppLanguage.current
                    val isEnglishUi = appLang == com.example.model.AppLanguage.ENGLISH
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isEnglishUi) LayoutDirection.Ltr else LayoutDirection.Rtl
                    ) {
                        Text(
                            text = if (isEnglishUi) {
                                "Urdu & Persian Kulliyat, Lexicon, and Iqbal Studies"
                            } else {
                                "اردو اور فارسی کلیات، فرہنگ اور تفہیمِ اقبالؒ"
                            },
                            style = TextStyle(
                                fontFamily = if (isEnglishUi) com.example.ui.theme.CormorantGaramondFontFamily else activeFont,
                                fontSize = if (isEnglishUi) 15.sp else 14.sp,
                                lineHeight = 25.sp,
                                color = Color(0xFFAEB8C4)
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSketchStroke(
    path: Path,
    progress: Float,
    brush: Brush,
    strokeWidth: Float
) {
    if (progress <= 0f) return
    val measure = PathMeasure()
    measure.setPath(path, false)
    val len = measure.length
    if (len <= 0f) return
    val segment = Path()
    measure.getSegment(0f, (len * progress).coerceIn(0f, len), segment, true)
    drawPath(
        path = segment,
        brush = brush,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun buildOuterHeadPath(s: Float) = Path().apply {
    moveTo(28f * s, 51f * s)
    cubicTo(25f * s, 32f * s, 36f * s, 15f * s, 56f * s, 16f * s)
    cubicTo(72f * s, 17f * s, 82f * s, 29f * s, 80f * s, 46f * s)
    cubicTo(81f * s, 57f * s, 79f * s, 72f * s, 71f * s, 82f * s)
    cubicTo(62f * s, 91f * s, 48f * s, 89f * s, 38f * s, 78f * s)
    cubicTo(32f * s, 71f * s, 28f * s, 62f * s, 28f * s, 51f * s)
}

private fun buildFacialFeatureGuidePath(s: Float) = Path().apply {
    moveTo(43f * s, 47f * s)
    cubicTo(49f * s, 44f * s, 55f * s, 44f * s, 60f * s, 47f * s)
    moveTo(64f * s, 47f * s)
    cubicTo(68f * s, 44f * s, 73f * s, 45f * s, 76f * s, 47f * s)
    moveTo(62f * s, 49f * s)
    cubicTo(62f * s, 55f * s, 66f * s, 60f * s, 69f * s, 63f * s)
    moveTo(49f * s, 71f * s)
    cubicTo(56f * s, 67f * s, 68f * s, 67f * s, 76f * s, 71f * s)
}
