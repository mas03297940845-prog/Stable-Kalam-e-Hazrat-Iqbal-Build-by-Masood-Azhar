package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

private fun singleWeightFamily(resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.Normal),
    Font(resId, FontWeight.Medium),
    Font(resId, FontWeight.SemiBold),
    Font(resId, FontWeight.Bold)
)

val JameelNooriNastaleeqFontFamily = singleWeightFamily(R.font.jameel_noori_nastaleeq)
val JameelKasheedaFontFamily = singleWeightFamily(R.font.jameel_kasheeda)
val IranNastaliqFontFamily = singleWeightFamily(R.font.iran_nastaliq)
val GulzarFontFamily = singleWeightFamily(R.font.gulzar)
val NafeesNastaleeqFontFamily = singleWeightFamily(R.font.nafees_nastaleeq)
val FajerNooriNastaleeqFontFamily = singleWeightFamily(R.font.fajer_noori_nastaleeq)
val GandharaSulsFontFamily = singleWeightFamily(R.font.gandhara_suls)
val ClassicalThuluthFontFamily = singleWeightFamily(R.font.thuluth_classical)
val UrduPencilFontFamily = singleWeightFamily(R.font.urdu_pencil_nafees)
val NotoNastaliqUrduFontFamily = singleWeightFamily(R.font.noto_nastaliq_urdu)

val CormorantGaramondFontFamily = singleWeightFamily(R.font.cormorant_garamond)

fun urduFontFamilyForId(fontId: String): FontFamily = when (fontId) {
    "jameel_noori_nastaleeq" -> JameelNooriNastaleeqFontFamily
    "jameel_kasheeda" -> JameelKasheedaFontFamily
    "iran_nastaliq" -> IranNastaliqFontFamily
    "gulzar" -> GulzarFontFamily
    "nafees_nastaleeq" -> NafeesNastaleeqFontFamily
    "fajer_noori_nastaleeq" -> FajerNooriNastaleeqFontFamily
    "gandhara_suls" -> GandharaSulsFontFamily
    "thuluth_classical" -> ClassicalThuluthFontFamily
    "urdu_pencil_nafees" -> UrduPencilFontFamily
    "noto_nastaliq_urdu" -> NotoNastaliqUrduFontFamily
    else -> NotoNastaliqUrduFontFamily
}

fun buildAppTypography(urduFontFamily: FontFamily): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = urduFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 32.sp,
            lineHeight = 62.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = urduFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 48.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = urduFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 20.sp,
            lineHeight = 40.sp
        ),
        titleLarge = TextStyle(
            fontFamily = CormorantGaramondFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 21.sp,
            lineHeight = 28.sp
        ),
        titleMedium = TextStyle(
            fontFamily = urduFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 36.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = CormorantGaramondFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 17.sp,
            lineHeight = 25.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = CormorantGaramondFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        labelLarge = TextStyle(
            fontFamily = CormorantGaramondFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            lineHeight = 20.sp
        ),
        labelSmall = TextStyle(
            fontFamily = CormorantGaramondFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    )
}

val Typography = buildAppTypography(NotoNastaliqUrduFontFamily)
