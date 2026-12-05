package com.example.ui.theme

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ReadingSurfaceMode
import com.example.model.UrduFontOption

private val KalamDarkColorScheme = darkColorScheme(
    primary = PineEmeraldDark,
    onPrimary = OnPineEmeraldDark,
    primaryContainer = PineEmeraldContainerDark,
    onPrimaryContainer = OnPineEmeraldContainerDark,
    secondary = PlumRoseDark,
    onSecondary = OnPlumRoseDark,
    secondaryContainer = PlumRoseContainerDark,
    onSecondaryContainer = OnPlumRoseContainerDark,
    tertiary = SlateSapphireDark,
    onTertiary = OnSlateSapphireDark,
    tertiaryContainer = SlateSapphireContainerDark,
    onTertiaryContainer = OnSlateSapphireContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val KalamLightColorScheme = lightColorScheme(
    primary = PineEmeraldLight,
    onPrimary = OnPineEmeraldLight,
    primaryContainer = PineEmeraldContainerLight,
    onPrimaryContainer = OnPineEmeraldContainerLight,
    secondary = PlumRoseLight,
    onSecondary = OnPlumRoseLight,
    secondaryContainer = PlumRoseContainerLight,
    onSecondaryContainer = OnPlumRoseContainerLight,
    tertiary = SlateSapphireLight,
    onTertiary = OnSlateSapphireLight,
    tertiaryContainer = SlateSapphireContainerLight,
    onTertiaryContainer = OnSlateSapphireContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val KalamSepiaColorScheme = lightColorScheme(
    primary = PineEmeraldSepia,
    onPrimary = OnPineEmeraldSepia,
    primaryContainer = PineEmeraldContainerSepia,
    onPrimaryContainer = OnPineEmeraldContainerSepia,
    secondary = PlumRoseSepia,
    onSecondary = OnPlumRoseSepia,
    secondaryContainer = PlumRoseContainerSepia,
    onSecondaryContainer = OnPlumRoseContainerSepia,
    tertiary = SlateSapphireSepia,
    onTertiary = OnSlateSapphireSepia,
    tertiaryContainer = SlateSapphireContainerSepia,
    onTertiaryContainer = OnSlateSapphireContainerSepia,
    background = BackgroundSepia,
    onBackground = OnBackgroundSepia,
    surface = SurfaceSepia,
    onSurface = OnSurfaceSepia,
    surfaceVariant = SurfaceVariantSepia,
    onSurfaceVariant = OnSurfaceVariantSepia,
    surfaceContainerLow = SurfaceContainerLowSepia,
    surfaceContainer = SurfaceContainerSepia,
    surfaceContainerHigh = SurfaceContainerHighSepia,
    outline = OutlineSepia,
    outlineVariant = OutlineVariantSepia
)

val KalamShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

data class UrduFontSettings(
    val option: UrduFontOption = UrduFontOption.NOTO_NASTALEEQ,
    val fontFamily: FontFamily = NotoNastaliqUrduFontFamily,
    val fontScale: Float = 1.0f,
    val lineSpacingMultiplier: Float = 1.0f
)

val LocalUrduFontSettings = staticCompositionLocalOf { UrduFontSettings() }
val LocalReduceEffects = staticCompositionLocalOf { false }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.URDU }

@Composable
fun uiText(urdu: String, english: String): String =
    if (LocalAppLanguage.current == AppLanguage.ENGLISH) english else urdu

@Composable
fun uiFontFamily(): FontFamily =
    if (LocalAppLanguage.current == AppLanguage.ENGLISH) CormorantGaramondFontFamily
    else LocalUrduFontSettings.current.fontFamily

@Composable
fun uiLayoutDirection(): LayoutDirection =
    if (LocalAppLanguage.current == AppLanguage.ENGLISH) LayoutDirection.Ltr
    else LayoutDirection.Rtl

@Composable
fun KalamTheme(
    surfaceMode: ReadingSurfaceMode = ReadingSurfaceMode.SYSTEM,
    systemInDarkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    urduFontOption: UrduFontOption = UrduFontOption.NOTO_NASTALEEQ,
    fontScale: Float = 1.0f,
    lineSpacingMultiplier: Float = 1.0f,
    reduceEffects: Boolean = false,
    appLanguage: AppLanguage = AppLanguage.URDU,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isLowRamDevice = remember(context) {
        (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
    }
    val effectiveReduceEffects = reduceEffects || isLowRamDevice
    val resolvedDark = when (surfaceMode) {
        ReadingSurfaceMode.DARK -> true
        ReadingSurfaceMode.LIGHT, ReadingSurfaceMode.SEPIA -> false
        ReadingSurfaceMode.SYSTEM -> systemInDarkTheme
    }
    val colorScheme = when {
        surfaceMode == ReadingSurfaceMode.SEPIA -> KalamSepiaColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (resolvedDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        resolvedDark -> KalamDarkColorScheme
        else -> KalamLightColorScheme
    }
    val urduFamily = urduFontFamilyForId(urduFontOption.id)
    val typography = buildAppTypography(urduFamily)

    CompositionLocalProvider(
        LocalUrduFontSettings provides UrduFontSettings(
            option = urduFontOption,
            fontFamily = urduFamily,
            fontScale = 1.0f,
            lineSpacingMultiplier = lineSpacingMultiplier
        ),
        LocalReduceEffects provides effectiveReduceEffects,
        LocalAppLanguage provides appLanguage
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = KalamShapes,
            content = content
        )
    }
}
