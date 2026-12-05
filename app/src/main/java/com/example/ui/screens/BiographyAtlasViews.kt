package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.BiographyCatalog
import com.example.model.AppLanguage
import com.example.model.BibliographyWork
import com.example.model.BioPlacePin
import com.example.model.BiographyPerson
import com.example.model.bookTitleEnglishFor
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.Surface3D
import com.example.ui.components.UrduText
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepCarbonNight
import com.example.ui.theme.EmeraldMist
import com.example.ui.theme.EmeraldPearl
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.PineForestDeep
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import kotlin.math.roundToInt

private fun translateCountryToEnglish(countryUrdu: String): String = when (countryUrdu.trim()) {
    "انگلستان" -> "England"
    "اسپین" -> "Spain"
    "جرمنی" -> "Germany"
    "فلسطین" -> "Palestine"
    "افغانستان" -> "Afghanistan"
    "پنجاب" -> "Punjab"
    "ہندوستان" -> "India"
    else -> countryUrdu
}

private fun translateUrduDigitsYears(yearsUrdu: String): String {
    val map = mapOf(
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9'
    )
    val ascii = yearsUrdu.map { map[it] ?: it }.joinToString("")
        .replace("ء", "")
        .replace("وفات:", "d.")
        .replace("جنوری", "Jan")
        .replace("بعد از وصال", "Posthumous")
        .replace("تاعمر رفاقت", "Lifelong Companion")
        .replace("قیام: جاوید منزل لاہور", "Javed Manzil, Lahore")
    return ascii.trim()
}

private fun translateRelationToEnglish(personId: String, relationUrdu: String): String = when (personId) {
    "sheikh_noor_muhammad" -> "Father"
    "imam_bibi" -> "Mother"
    "syed_mir_hasan" -> "First Teacher & Mentor (Sialkot)"
    "daagh_dehlvi" -> "Early Poetic Mentor"
    "thomas_arnold" -> "Philosophy Professor (Lahore & London)"
    "mctaggart" -> "Cambridge Philosophy Mentor"
    "maulana_rumi" -> "Spiritual Guide"
    "muhammad_ali_jinnah" -> "Political Colleague & Correspondent"
    "ross_masood" -> "Close Friend & Travel Companion"
    "sulaiman_nadvi" -> "Scholar & Kabul Companion"
    "ali_bakhsh" -> "Lifelong Attendant & Confidant"
    "chaudhry_muhammad_hussain" -> "Close Friend & Literary Companion"
    "hakim_ajmal_khan" -> "Physician, Friend & Statesman"
    "javid_iqbal" -> "Son & Biographer"
    "muneera_bano" -> "Daughter"
    "sardar_begum" -> "Spouse"
    else -> relationUrdu
}

private fun translateWorkLanguageToEnglish(labelUrdu: String): String = when {
    "اردو نثر" in labelUrdu -> "Urdu Prose"
    "پی ایچ ڈی" in labelUrdu -> "English (Munich Ph.D.)"
    "فارسی مثنوی" in labelUrdu -> "Persian Mathnawi"
    "فارسی شاعری" in labelUrdu -> "Persian Poetry"
    "فارسی رباعیات" in labelUrdu -> "Persian Quatrains"
    "انگریزی خطبات" in labelUrdu -> "English Lectures"
    "اردو کلام" in labelUrdu -> "Urdu Poetry"
    else -> labelUrdu
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BiographyMapTab(
    places: List<BioPlacePin>,
    showEnglishBio: Boolean,
    onJumpToSection: (String) -> Unit,
    onOpenPoem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val uiDir = uiLayoutDirection()
    var selectedPin by remember(places) {
        mutableStateOf(places.firstOrNull { it.id == "pin_lahore" } ?: places.first())
    }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("bio_map_list")
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isEnglish) "Atlas of Iqbal's Journeys" else "اقبالؒ کے علمی و تاریخی اسفار کا نقشہ",
                                style = TextStyle(
                                    fontFamily = uiFont,
                                    fontSize = 17.sp,
                                    lineHeight = if (isEnglish) 23.sp else 29.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = if (isEnglish) "100% Offline" else "مکمل آف لائن",
                                style = TextStyle(
                                    fontFamily = uiFont,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Offline Stylized Eurasia / South Asia Canvas Map
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .testTag("bio_offline_map_canvas")
                    ) {
                        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                        val routeOrder = remember(places) {
                            listOf(
                                "pin_sialkot",
                                "pin_lahore",
                                "pin_cambridge",
                                "pin_london",
                                "pin_heidelberg_munich",
                                "pin_jerusalem",
                                "pin_cordoba",
                                "pin_kabul",
                                "pin_aligarh",
                                "pin_hyderabad",
                                "pin_madras"
                            ).mapNotNull { id -> places.firstOrNull { it.id == id } }
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            for (i in 1..4) {
                                val y = size.height * (i / 5f)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f
                                )
                            }
                            for (i in 1..5) {
                                val x = size.width * (i / 6f)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f
                                )
                            }

                            drawCircle(
                                color = EmeraldMist.copy(alpha = 0.08f),
                                radius = size.minDimension * 0.42f,
                                center = Offset(size.width * 0.22f, size.height * 0.30f)
                            )
                            drawCircle(
                                color = EmeraldMist.copy(alpha = 0.10f),
                                radius = size.minDimension * 0.50f,
                                center = Offset(size.width * 0.78f, size.height * 0.56f)
                            )

                            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            for (i in 0 until routeOrder.lastIndex) {
                                val a = routeOrder[i]
                                val b = routeOrder[i + 1]
                                drawLine(
                                    color = EmeraldPearl.copy(alpha = 0.48f),
                                    start = Offset(a.xFraction * size.width, a.yFraction * size.height),
                                    end = Offset(b.xFraction * size.width, b.yFraction * size.height),
                                    strokeWidth = 1.6.dp.toPx(),
                                    pathEffect = dash
                                )
                            }
                        }

                        // Tappable 48dp touch-target city pins
                        places.forEach { pin ->
                            val isSelected = selectedPin.id == pin.id
                            val pinX = (pin.xFraction * widthPx).roundToInt()
                            val pinY = (pin.yFraction * heightPx).roundToInt()
                            Surface(
                                onClick = { selectedPin = pin },
                                shape = CircleShape,
                                color = if (isSelected) EmeraldMist else Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color.White else EmeraldPearl.copy(alpha = 0.75f)
                                ),
                                modifier = Modifier
                                    .offset {
                                        val half = 18.dp.roundToPx()
                                        IntOffset(
                                            (pinX - half).coerceIn(4, (widthPx - 2 * half).roundToInt().coerceAtLeast(4)),
                                            (pinY - half).coerceIn(4, (heightPx - 2 * half).roundToInt().coerceAtLeast(4))
                                        )
                                    }
                                    .size(36.dp)
                                    .minimumInteractiveComponentSize()
                                    .semantics {
                                        contentDescription = "${pin.cityUrdu} (${pin.cityEnglish})"
                                    }
                                    .testTag("map_pin_${pin.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isEnglish) pin.cityEnglish.take(3).uppercase() else pin.cityUrdu.take(2),
                                        style = TextStyle(
                                            fontFamily = if (isEnglish) CormorantGaramondFontFamily else activeUrduFont,
                                            fontSize = 10.sp,
                                            color = if (isSelected) DeepCarbonNight else Color.White
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Compass / Region Labels
                        Text(
                            text = if (isEnglish) "Europe & Spain" else "یورپ و اسپین",
                            style = TextStyle(fontFamily = uiFont, fontSize = 10.5.sp, color = EmeraldPearl.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        )
                        Text(
                            text = if (isEnglish) "South & Central Asia" else "جنوبی و وسطی ایشیا",
                            style = TextStyle(fontFamily = uiFont, fontSize = 10.5.sp, color = EmeraldPearl.copy(alpha = 0.72f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick accessible city selector chips under map
                    CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            places.forEach { pin ->
                                FilterChip(
                                    selected = selectedPin.id == pin.id,
                                    onClick = { selectedPin = pin },
                                    label = {
                                        Text(
                                            text = if (isEnglish) pin.cityEnglish else pin.cityUrdu,
                                            style = TextStyle(fontFamily = uiFont, fontSize = 12.sp)
                                        )
                                    },
                                    modifier = Modifier.testTag("map_chip_${pin.id}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected City Details Card
        item {
            val cityEvents = remember(selectedPin) { BiographyCatalog.eventsForPlace(selectedPin) }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (isDark) 0.84f else 0.94f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_selected_city_card")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (isEnglish) {
                                    Text(
                                        text = "${selectedPin.cityEnglish} • ${translateCountryToEnglish(selectedPin.countryUrdu)}",
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                    Text(
                                        text = "${selectedPin.cityUrdu} (${translateUrduDigitsYears(selectedPin.yearsLabelUrdu)})",
                                        style = TextStyle(
                                            fontFamily = activeUrduFont,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                } else {
                                    UrduText(
                                        text = "${selectedPin.cityUrdu} • ${selectedPin.countryUrdu}",
                                        baseFontSize = 19.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${selectedPin.cityEnglish} (${selectedPin.yearsLabelUrdu})",
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                            Icon3D(
                                imageVector = KalamIcons.VerifiedSeal,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                size = 22.dp
                            )
                        }

                        if (isEnglish) {
                            Text(
                                text = selectedPin.descriptionEnglish,
                                style = TextStyle(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontSize = 16.sp,
                                    lineHeight = 23.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (showEnglishBio) {
                                UrduText(
                                    text = selectedPin.descriptionUrdu,
                                    baseFontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            UrduText(
                                text = selectedPin.descriptionUrdu,
                                baseFontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (showEnglishBio) {
                                Text(
                                    text = selectedPin.descriptionEnglish,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 15.5.sp,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        if (cityEvents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            cityEvents.forEach { ev ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (isEnglish) {
                                                "${ev.dateLabelEnglish} — ${ev.confidence.labelEnglish}"
                                            } else {
                                                "${ev.dateLabelUrdu} — ${ev.confidence.labelUrdu}"
                                            },
                                            style = TextStyle(
                                                fontFamily = uiFont,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                        if (isEnglish) {
                                            Text(
                                                text = ev.summaryEnglish,
                                                style = TextStyle(
                                                    fontFamily = CormorantGaramondFontFamily,
                                                    fontSize = 15.sp,
                                                    lineHeight = 21.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                            Text(
                                                text = "Sources: ${ev.sources.joinToString(" • ") { it.bookTitleEnglish }}",
                                                style = TextStyle(
                                                    fontFamily = CormorantGaramondFontFamily,
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        } else {
                                            UrduText(
                                                text = ev.summaryUrdu,
                                                baseFontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "ماخذ: ${ev.sources.joinToString(" • ") { it.bookTitleUrdu }}",
                                                style = TextStyle(
                                                    fontFamily = activeUrduFont,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                        if (ev.linkedPoemIds.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                ev.linkedPoemIds.forEach { poemId ->
                                                    AssistChip(
                                                        onClick = { onOpenPoem(poemId) },
                                                        label = {
                                                            Text(
                                                                text = if (isEnglish) "Read Related Verse" else "متعلقہ کلام پڑھیں",
                                                                style = TextStyle(fontFamily = uiFont, fontSize = 11.5.sp)
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedPin.sectionIds.forEach { secId ->
                                val sec = BiographyCatalog.sections.firstOrNull { it.id == secId }
                                if (sec != null) {
                                    OutlinedButton(onClick = { onJumpToSection(sec.id) }) {
                                        Text(
                                            text = if (isEnglish) {
                                                "Ch. ${sec.order}: ${sec.titleEnglish.substringBefore(" (")}"
                                            } else {
                                                "باب ${sec.order}: ${sec.titleUrdu.substringBefore(" (")}"
                                            },
                                            style = TextStyle(fontFamily = uiFont, fontSize = 12.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BiographyPeopleTab(
    people: List<BiographyPerson>,
    showEnglishBio: Boolean,
    onJumpToSection: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val uiDir = uiLayoutDirection()
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("bio_people_list")
    ) {
        items(people, key = { it.id }) { person ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bio_person_${person.id}")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (isEnglish) {
                                    Text(
                                        text = person.nameEnglish,
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 18.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = "${person.nameUrdu} • ${translateRelationToEnglish(person.id, person.relationUrdu)}",
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                } else {
                                    UrduText(
                                        text = person.nameUrdu,
                                        baseFontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${person.nameEnglish} • ${person.relationUrdu}",
                                        style = TextStyle(
                                            fontFamily = activeUrduFont,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (person.needsReview) {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                                }
                            ) {
                                Text(
                                    text = if (isEnglish) {
                                        if (person.needsReview) "Needs Review" else translateUrduDigitsYears(person.yearsLabelUrdu)
                                    } else {
                                        if (person.needsReview) "زیرِ نظرِ محقّق" else person.yearsLabelUrdu
                                    },
                                    style = TextStyle(
                                        fontFamily = uiFont,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (isEnglish) {
                            Text(
                                text = person.roleSummaryEnglish,
                                style = TextStyle(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontSize = 15.5.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (showEnglishBio) {
                                UrduText(
                                    text = person.roleSummaryUrdu,
                                    baseFontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Sources: ${person.sources.joinToString(" • ") { it.bookTitleEnglish }}",
                                style = TextStyle(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        } else {
                            UrduText(
                                text = person.roleSummaryUrdu,
                                baseFontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (showEnglishBio) {
                                Text(
                                    text = person.roleSummaryEnglish,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            Text(
                                text = "ماخذ: ${person.sources.joinToString(" • ") { it.bookTitleUrdu }}",
                                style = TextStyle(
                                    fontFamily = activeUrduFont,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        if (person.relatedSectionIds.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                person.relatedSectionIds.forEach { secId ->
                                    val sec = BiographyCatalog.sections.firstOrNull { it.id == secId }
                                    if (sec != null) {
                                        AssistChip(
                                            onClick = { onJumpToSection(sec.id) },
                                            label = {
                                                Text(
                                                    text = if (isEnglish) "Chapter ${sec.order}" else "باب ${sec.order}",
                                                    style = TextStyle(fontFamily = uiFont, fontSize = 11.5.sp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BiographyWorksTab(
    works: List<BibliographyWork>,
    showEnglishBio: Boolean,
    onOpenBook: (String) -> Unit,
    onOpenPoem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val uiDir = uiLayoutDirection()
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("bio_works_list")
    ) {
        items(works, key = { it.id }) { work ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bio_work_${work.id}")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isEnglish) {
                                Text(
                                    text = work.titleEnglish,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 18.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                UrduText(
                                    text = work.titleUrdu,
                                    baseFontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = if (isEnglish) translateUrduDigitsYears(work.yearLabelUrdu) else work.yearLabelUrdu,
                                    style = TextStyle(
                                        fontFamily = uiFont,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isEnglish) {
                                "${work.titleUrdu} • ${translateWorkLanguageToEnglish(work.languageLabelUrdu)}"
                            } else {
                                "${work.titleEnglish} • ${work.languageLabelUrdu}"
                            },
                            style = TextStyle(
                                fontFamily = CormorantGaramondFontFamily,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        if (isEnglish) {
                            Text(
                                text = work.summaryEnglish,
                                style = TextStyle(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontSize = 15.5.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                textAlign = TextAlign.Start
                            )
                            if (showEnglishBio) {
                                UrduText(
                                    text = work.summaryUrdu,
                                    baseFontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            UrduText(
                                text = work.summaryUrdu,
                                baseFontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (showEnglishBio) {
                                Text(
                                    text = work.summaryEnglish,
                                    style = TextStyle(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            work.inAppBookTitleUrdu?.let { book ->
                                OutlinedButton(
                                    onClick = { onOpenBook(book) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isEnglish) "Read ${bookTitleEnglishFor(book)}" else "$book پڑھیں",
                                        style = TextStyle(fontFamily = uiFont, fontSize = 12.5.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            work.samplePoemIds.firstOrNull()?.let { pid ->
                                OutlinedButton(
                                    onClick = { onOpenPoem(pid) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isEnglish) "Sample Verse" else "نمونہ کلام",
                                        style = TextStyle(fontFamily = uiFont, fontSize = 12.5.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
