package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.EditorialTagBg
import com.example.ui.theme.EditorialTagInk
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.LocalReduceEffects
import com.example.ui.theme.LocalUrduFontSettings

/**
 * Silky iOS spring press modifier (dampingRatio = 0.88f, stiffness = 400f) with gentle tactile scale.
 */
fun Modifier.pressScale3D(
    enabled: Boolean = true,
    pressedScale: Float = 0.968f,
    pressedDepthDp: Float = 0f,
    hapticOnTap: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.88f,
            stiffness = 400f
        ),
        label = "ios_press_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            enabled = enabled,
            onClick = {
                if (hapticOnTap) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
        )
}

/**
 * Crisp SF-style frosted vector icon with optional whisper-soft specular halo when active.
 */
@Composable
fun Icon3D(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    metallicGold: Boolean = false,
    ambientGlow: Boolean = false
) {
    val resolvedTint = if (metallicGold) MaterialTheme.colorScheme.secondary else tint
    val reduceEffects = LocalReduceEffects.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size + 2.dp)
    ) {
        if (ambientGlow && !reduceEffects) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            resolvedTint.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
            }
        }
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(size)
        )
    }
}

/**
 * Translucent iOS Liquid Glass interactive card surface with specular top rim border & soft depth.
 */
@Composable
fun Surface3D(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    elevation: Dp = 4.dp,
    pressedScale: Float = 0.972f,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val reduceEffects = LocalReduceEffects.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceEffects) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.88f,
            stiffness = 380f
        ),
        label = "glass_press_scale"
    )

    val frostedBase = when {
        reduceEffects -> containerColor
        isDark -> containerColor.copy(alpha = 0.74f)
        else -> containerColor.copy(alpha = 0.86f)
    }
    val pressedTarget = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    }

    val animatedBg by animateColorAsState(
        targetValue = if (isPressed) {
            Color(
                red = (frostedBase.red * 0.92f + pressedTarget.red * 0.08f).coerceIn(0f, 1f),
                green = (frostedBase.green * 0.92f + pressedTarget.green * 0.08f).coerceIn(0f, 1f),
                blue = (frostedBase.blue * 0.92f + pressedTarget.blue * 0.08f).coerceIn(0f, 1f),
                alpha = frostedBase.alpha
            )
        } else {
            frostedBase
        },
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f),
        label = "glass_bg"
    )

    val specularRim = if (reduceEffects) {
        Brush.verticalGradient(listOf(borderColor.copy(alpha = 0.6f), borderColor.copy(alpha = 0.6f)))
    } else {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.24f),
                    borderColor.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.05f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.90f),
                    borderColor.copy(alpha = 0.48f),
                    borderColor.copy(alpha = 0.24f)
                )
            }
        )
    }

    val topSheen = if (reduceEffects) {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.055f else 0.38f),
                Color.Transparent
            )
        )
    }

    Surface(
        shape = shape,
        color = animatedBg,
        border = BorderStroke(0.95.dp, specularRim),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .let { mod ->
                if (!reduceEffects && elevation > 0.dp) {
                    mod.shadow(
                        elevation = elevation * 0.65f,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.10f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.12f)
                    )
                } else {
                    mod
                }
            }
            .clip(shape)
            .background(topSheen)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .minimumInteractiveComponentSize()
    ) {
        Box(content = content)
    }
}

/**
 * Clean Liquid Glass pill badge for displaying book titles where appropriate (e.g. search results).
 */
@Composable
fun Kalam3DBookSpineBadge(
    bookTitleUrdu: String,
    modifier: Modifier = Modifier
) {
    val activeFont = com.example.ui.theme.uiFontFamily()
    val layoutDir = com.example.ui.theme.uiLayoutDirection()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val shape = RoundedCornerShape(50)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(
                if (isDark) {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                } else {
                    EditorialTagBg.copy(alpha = 0.90f)
                }
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.24f else 0.88f),
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                ),
                shape = shape
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Text(
                text = bookTitleUrdu,
                style = TextStyle(
                    fontFamily = activeFont,
                    fontSize = 12.5.sp,
                    lineHeight = 22.sp,
                    color = if (isDark) MaterialTheme.colorScheme.primary else EditorialTagInk
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Clean translucent Emerald-WhatsApp emblem without heavy shadows.
 */
@Composable
fun WhatsApp3DBadge(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        EmeraldMist,
                        Color(0xFF10B981)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.55f),
                shape = CircleShape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_whatsapp_logo),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        )
    }
}
