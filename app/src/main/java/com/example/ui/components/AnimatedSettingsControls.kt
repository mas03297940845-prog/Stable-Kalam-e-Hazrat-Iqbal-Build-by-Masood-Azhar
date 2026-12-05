package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.NavDockPosition
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.PineEmeraldLight
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.ui.theme.urduFontFamilyForId
import kotlin.math.roundToInt

/**
 * Minimalist iOS inset-grouped Liquid Glass toggle row with clean 1-3 word label and smooth capsule switch.
 */
@Composable
fun InteractiveMorphToggleRow(
    title: String,
    subtitle: String = "",
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    switchTestTag: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    val rowBg by animateColorAsState(
        targetValue = if (isDark) {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (checked) 0.62f else 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (checked) 0.94f else 0.78f)
        },
        animationSpec = tween(220),
        label = "minimal_toggle_bg"
    )

    val triggerToggle = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onCheckedChange(!checked)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = rowBg,
        border = BorderStroke(
            0.85.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.18f else 0.88f),
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                role = Role.Switch,
                onClick = triggerToggle
            )
            .testTag(switchTestTag)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon3D(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 19.dp
                )

                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = activeFont,
                        fontSize = if (isEnglish) 15.5.sp else 14.5.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )

                SpringPillToggle(
                    checked = checked,
                    accentColor = accentColor
                )
            }
        }
    }
}

/**
 * Clean minimalist iOS capsule switch (51.dp x 31.dp) with gliding white thumb.
 */
@Composable
private fun SpringPillToggle(
    checked: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val trackColor by animateColorAsState(
            targetValue = if (checked) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
            animationSpec = tween(220),
            label = "ios_switch_track"
        )
        val thumbOffset by animateDpAsState(
            targetValue = if (checked) 22.dp else 2.5.dp,
            animationSpec = spring(
                dampingRatio = 0.86f,
                stiffness = 420f
            ),
            label = "ios_switch_thumb_offset"
        )

        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = modifier
                .size(width = 51.dp, height = 31.dp)
                .clip(CircleShape)
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(26.dp)
                    .shadow(3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.22f))
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/**
 * Interactive 4-card Liquid Glass surface mode picker.
 */
@Composable
fun AnimatedSurfaceModeGrid(
    selectedMode: ReadingSurfaceMode,
    onSelectMode: (ReadingSurfaceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        ReadingSurfaceMode.entries.chunked(2).forEach { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                pair.forEach { mode ->
                    val isSelected = selectedMode == mode
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.0f else 0.985f,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = 380f
                        ),
                        label = "surface_tile_scale_${mode.id}"
                    )
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.78f else 0.88f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.45f else 0.65f)
                        },
                        animationSpec = tween(220),
                        label = "surface_tile_bg_${mode.id}"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        },
                        animationSpec = tween(220),
                        label = "surface_tile_border_${mode.id}"
                    )
                    val swatchColor = when (mode) {
                        ReadingSurfaceMode.SYSTEM -> MaterialTheme.colorScheme.primary
                        ReadingSurfaceMode.LIGHT -> Color(0xFFF2F2F7)
                        ReadingSurfaceMode.SEPIA -> Color(0xFFF5EFE4)
                        ReadingSurfaceMode.DARK -> DeepCarbonNight
                    }
                    val modeIcon = when (mode) {
                        ReadingSurfaceMode.SYSTEM -> KalamIcons.MihrabSun
                        ReadingSurfaceMode.LIGHT -> KalamIcons.MihrabSun
                        ReadingSurfaceMode.SEPIA -> KalamIcons.SepiaLeaf
                        ReadingSurfaceMode.DARK -> KalamIcons.HilalMoon
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected) 1.3.dp else 0.85.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectMode(mode)
                            }
                            .testTag("surface_mode_${mode.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = 0.9.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon3D(
                                    imageVector = modeIcon,
                                    contentDescription = null,
                                    tint = when (mode) {
                                        ReadingSurfaceMode.DARK -> EmeraldMist
                                        ReadingSurfaceMode.SYSTEM -> Color.White
                                        else -> PineEmeraldLight
                                    },
                                    size = 14.dp
                                )
                            }
                            Text(
                                text = if (isEnglish) mode.titleEnglish else mode.titleUrdu,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 14.5.sp else 13.5.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive 2-column calligraphic specimen grid for all 10 verified offline Urdu fonts.
 */
@Composable
fun InteractiveFontShowcaseGrid(
    selectedFont: UrduFontOption,
    onSelectFont: (UrduFontOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = LocalUrduFontSettings.current.fontFamily
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Live Specimen Preview
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.42f else 0.56f),
            border = BorderStroke(
                0.9.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.20f else 0.90f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    )
                )
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = selectedFont,
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f))
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "live_font_couplet_stage"
            ) { fontOpt ->
                val sampleFamily = urduFontFamilyForId(fontOpt.id)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${fontOpt.displayNameUrdu} • ${fontOpt.displayNameEnglish}",
                            style = TextStyle(
                                fontFamily = activeFont,
                                fontSize = 11.5.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "تو شاہیں ہے، پرواز ہے کام تیرا\nترے سامنے آسماں اور بھی ہیں",
                        style = TextStyle(
                            fontFamily = sampleFamily,
                            fontSize = 20.sp,
                            lineHeight = 20.sp * fontOpt.lineHeightMultiplier,
                            color = MaterialTheme.colorScheme.onSurface,
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Proportional,
                                trim = LineHeightStyle.Trim.None
                            )
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 2-Column Tactile Font Specimen Cards
        UrduFontOption.entries.chunked(2).forEach { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                pair.forEach { option ->
                    val isSelected = option == selectedFont
                    val optionFamily = urduFontFamilyForId(option.id)

                    val cardScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.0f else 0.985f,
                        animationSpec = spring(
                            dampingRatio = 0.88f,
                            stiffness = 380f
                        ),
                        label = "font_card_scale_${option.id}"
                    )
                    val cardBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.78f else 0.86f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.42f else 0.62f)
                        },
                        animationSpec = tween(220),
                        label = "font_card_bg_${option.id}"
                    )
                    val cardBorder by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                        },
                        animationSpec = tween(220),
                        label = "font_card_border_${option.id}"
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardBg,
                        border = BorderStroke(if (isSelected) 1.35.dp else 0.85.dp, cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = cardScale
                                scaleY = cardScale
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectFont(option)
                            }
                            .testTag("font_option_${option.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = option.displayNameEnglish,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        )
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onPrimary)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "خودی و شاہین",
                                maxLines = 1,
                                style = TextStyle(
                                    fontFamily = optionFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 18.sp * option.lineHeightMultiplier,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.displayNameUrdu,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = optionFamily,
                                    fontSize = 12.5.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean Liquid Glass slider card with live percentage badge.
 */
@Composable
fun InteractiveSliderControl(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    sliderTestTag: String,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val haptic = LocalHapticFeedback.current
    var isAdjusting by remember { mutableStateOf(false) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    val badgeScale by animateFloatAsState(
        targetValue = if (isAdjusting) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.86f,
            stiffness = 380f
        ),
        label = "slider_badge_scale"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (isAdjusting) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
        animationSpec = tween(180),
        label = "slider_badge_bg"
    )
    val badgeFg by animateColorAsState(
        targetValue = if (isAdjusting) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
        animationSpec = tween(180),
        label = "slider_badge_fg"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.44f else 0.62f),
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 15.sp else 14.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    modifier = Modifier.graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                ) {
                    Text(
                        text = "${(value * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = badgeFg,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            Slider(
                value = value,
                onValueChange = { next ->
                    if (!isAdjusting) isAdjusting = true
                    onValueChange(next)
                },
                onValueChangeFinished = {
                    isAdjusting = false
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.testTag(sliderTestTag)
            )
        }
    }
    }
}

/**
 * Compact segmented selector for choosing top vs bottom floating glass navigation dock.
 */
@Composable
fun MinimalistNavDockPositionSelector(
    selectedPosition: NavDockPosition,
    onSelectPosition: (NavDockPosition) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.44f else 0.62f),
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon3D(
                        imageVector = KalamIcons.KutubKhana,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 18.dp
                    )
                    Text(
                        text = uiText("نیویگیشن کی جگہ", "Navigation Position"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 15.sp else 14.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavDockPosition.entries.forEach { pos ->
                        val selected = selectedPosition == pos
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                0.85.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectPosition(pos)
                                }
                                .testTag("settings_nav_position_${pos.id}")
                        ) {
                            Text(
                                text = if (isEnglish) pos.titleEnglish else pos.titleUrdu,
                                style = TextStyle(
                                    fontFamily = activeFont,
                                    fontSize = if (isEnglish) 13.5.sp else 12.5.sp,
                                    lineHeight = 20.sp,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact segmented selector for choosing Urdu (default) or English interface language.
 */
@Composable
fun MinimalistAppLanguageSelector(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val urduFont = LocalUrduFontSettings.current.fontFamily
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.44f else 0.62f),
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon3D(
                        imageVector = KalamIcons.LughatBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 18.dp
                    )
                    Text(
                        text = uiText("ایپ کی زبان", "App Language"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = activeFont,
                            fontSize = if (isEnglish) 15.sp else 14.sp,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = selectedLanguage == lang
                        val labelFont = if (lang == AppLanguage.ENGLISH) CormorantGaramondFontFamily else urduFont
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                0.85.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectLanguage(lang)
                                }
                                .testTag("settings_app_language_${lang.id}")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.URDU) "اردو" else "English",
                                style = TextStyle(
                                    fontFamily = labelFont,
                                    fontSize = if (lang == AppLanguage.ENGLISH) 14.sp else 13.sp,
                                    lineHeight = 20.sp,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
