package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ReadingSurfaceMode
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.EmeraldPearl
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalReduceEffects
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.PlumSilk
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText

@Composable
fun KalamTopHeaderBar(
    surfaceMode: ReadingSurfaceMode,
    effectiveDark: Boolean,
    onCycleSurfaceMode: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenLogoPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Left: Glass Surface Mode Button
            Surface3D(
                onClick = onCycleSurfaceMode,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                elevation = 3.dp,
                modifier = Modifier
                    .size(42.dp)
                    .testTag("top_theme_toggle_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    AnimatedContent(
                        targetState = surfaceMode to effectiveDark,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.86f))
                                .togetherWith(fadeOut(tween(140)))
                        },
                        label = "surface_toggle_icon"
                    ) { (mode, dark) ->
                        val icon = when {
                            mode == ReadingSurfaceMode.SEPIA -> KalamIcons.SepiaLeaf
                            dark -> KalamIcons.MihrabSun
                            else -> KalamIcons.HilalMoon
                        }
                        val tint = when {
                            mode == ReadingSurfaceMode.SEPIA -> MaterialTheme.colorScheme.primary
                            dark -> EmeraldPearl
                            else -> MaterialTheme.colorScheme.primary
                        }
                        Icon3D(
                            imageVector = icon,
                            contentDescription = uiText("ورق کا رنگ بدلیں", "Switch Reading Surface"),
                            tint = tint,
                            size = 19.dp
                        )
                    }
                }
            }

            // Center: iOS Liquid Glass Portrait Capsule
            val reduceEffects = LocalReduceEffects.current
            val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
            val capsuleFont = uiFontFamily()
            Surface(
                shape = RoundedCornerShape(50),
                color = if (reduceEffects) {
                    MaterialTheme.colorScheme.surfaceContainerLow
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.88f)
                },
                border = BorderStroke(
                    0.85.dp,
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.25f else 0.9f),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier
                    .let { mod ->
                        if (reduceEffects) mod else mod.shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.08f)
                        )
                    }
                    .pressScale3D(onClick = onOpenLogoPreview)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Kalam3DThuluthMedallion(
                        size = 34.dp,
                        isRoundedSquare = false
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "Kalam-e-Hazrat Iqbal" else "کلامِ حضرت اقبالؒ",
                        style = TextStyle(
                            fontFamily = capsuleFont,
                            fontSize = if (isEnglish) 16.sp else 15.5.sp,
                            lineHeight = if (isEnglish) 22.sp else 27.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Right: Glass Drawer Menu Button
            Surface3D(
                onClick = onOpenMenu,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                elevation = 3.dp,
                modifier = Modifier
                    .size(42.dp)
                    .testTag("top_menu_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon3D(
                        imageVector = KalamIcons.MenuLines,
                        contentDescription = uiText("مینیو کھولیں", "Open Menu"),
                        tint = MaterialTheme.colorScheme.primary,
                        size = 19.dp
                    )
                }
            }
        }
    }
}

/**
 * Fine Liquid Glass hairline divider with Emerald & Plum-Rose accents.
 */
@Composable
fun ModernGradientHairline(
    modifier: Modifier = Modifier,
    edgeColor: Color = Color.Transparent,
    centerColor: Color = EmeraldMist.copy(alpha = 0.8f),
    accentDotColor: Color = PlumSilk
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val midX = size.width / 2f
        val midY = size.height / 2f
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(edgeColor, centerColor, edgeColor)
            ),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = accentDotColor,
            radius = 2.2.dp.toPx(),
            center = Offset(midX, midY)
        )
    }
}

@Composable
fun Kalam3DThuluthMedallion(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    isRoundedSquare: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val shape = if (isRoundedSquare) RoundedCornerShape((size.value * 0.28f).dp) else CircleShape
    val frameBorderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.52f),
            EmeraldMist.copy(alpha = 0.65f),
            Color.White.copy(alpha = 0.14f)
        )
    )
    val baseModifier = modifier
        .size(size)
        .shadow(
            elevation = if (size >= 70.dp) 10.dp else 2.dp,
            shape = shape,
            ambientColor = PineForestDeep.copy(alpha = 0.35f),
            spotColor = DeepCarbonNight.copy(alpha = 0.45f)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
            )
        )
        .border(
            width = if (size >= 70.dp) 1.3.dp else 0.9.dp,
            brush = frameBorderBrush,
            shape = shape
        )
        .let {
            if (onClick != null) {
                it
                    .pressScale3D(onClick = onClick)
                    .testTag("thuluth_3d_logo_medallion")
            } else {
                it
            }
        }

    Box(
        contentAlignment = Alignment.Center,
        modifier = baseModifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_kalam_logo_vector),
            contentDescription = stringResource(id = R.string.app_name),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.06f).dp)
                .clip(shape)
        )
    }
}

@Composable
fun Kalam3DTitleHeader(
    modifier: Modifier = Modifier,
    titleFontSize: TextUnit = 26.sp,
    titleColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
        ) {
            Text(
                text = if (isEnglish) "Kalam-e-Hazrat Iqbal" else "کلامِ حضرت اقبالؒ",
                style = TextStyle(
                    fontFamily = activeFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = titleFontSize,
                    lineHeight = titleFontSize * if (isEnglish) 1.25f else 1.55f,
                    color = titleColor
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isEnglish) "(Compiled by Masood Azhar)" else "(مرتب: مسعود اظہر)",
                style = TextStyle(
                    fontFamily = activeFont,
                    fontSize = if (isEnglish) 15.sp else 14.sp,
                    lineHeight = 26.sp,
                    color = subtitleColor
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun UrduText(
    text: String,
    modifier: Modifier = Modifier,
    baseFontSize: TextUnit = 19.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val fontSettings = LocalUrduFontSettings.current
    val multiplier = fontSettings.option.lineHeightMultiplier * fontSettings.lineSpacingMultiplier
    val scaledSize = baseFontSize * fontSettings.fontScale

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = fontSettings.fontFamily,
                fontSize = scaledSize,
                lineHeight = scaledSize * multiplier,
                color = color,
                platformStyle = PlatformTextStyle(includeFontPadding = true),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Proportional,
                    trim = LineHeightStyle.Trim.None
                )
            ),
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    }
}

@Composable
fun WhatsAppDeveloperContactCard(
    onLaunchError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.78f else 0.88f),
        border = BorderStroke(
            0.9.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.22f else 0.9f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            )
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Surface3D(
                onClick = { openWhatsAppContact(context, onLaunchError) },
                shape = CircleShape,
                containerColor = Color(0xFF10B981).copy(alpha = 0.14f),
                borderColor = Color(0xFF10B981).copy(alpha = 0.55f),
                elevation = 2.dp,
                modifier = Modifier.testTag("whatsapp_contact_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    WhatsApp3DBadge(size = 26.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiText("واٹس ایپ", "WhatsApp"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 15.sp else 14.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = uiText("مرتب", "Compiled by"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 13.sp else 12.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Text(
                        text = uiText("مسعود اظہر", "Masood Azhar"),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 19.sp else 18.sp,
                            lineHeight = 32.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = uiText(
                            "براہِ راست پیغام بھیجنے کے لیے بٹن دبائیں",
                            "Tap to send a direct WhatsApp message"
                        ),
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 13.sp else 12.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

fun openWhatsAppContact(context: Context, onError: () -> Unit) {
    val waUri = Uri.parse("https://wa.me/923297940845")
    val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val directIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("whatsapp://send?phone=923297940845")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(directIntent)
        } catch (_: Exception) {
            onError()
        }
    }
}
