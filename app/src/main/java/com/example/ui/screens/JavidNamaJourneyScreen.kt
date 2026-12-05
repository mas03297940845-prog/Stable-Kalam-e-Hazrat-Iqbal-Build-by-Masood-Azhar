package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.CourseAndSpheresCatalog
import com.example.data.repository.JavidSphereNode
import com.example.model.AppLanguage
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
import com.example.ui.theme.uiText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JavidNamaJourneyScreen(
    onOpenPoem: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val uiDir = uiLayoutDirection()
    val spheres = remember { CourseAndSpheresCatalog.javidSpheres }
    var selectedSphere by remember { mutableStateOf<JavidSphereNode>(spheres.first()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                        if (isEnglish) {
                            Text(
                                text = "Javid Nama Voyage (Celestial Spheres)",
                                style = TextStyle(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        } else {
                            UrduText(
                                text = "سفرِ جاوید نامہ (سیاحتِ افلاک)",
                                baseFontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("javid_journey_back")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 22.dp
                        )
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("javid_journey_list")
            ) {
                // Cosmic Orbital Canvas Hero
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(1.dp, EmeraldMist.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(DeepCarbonNight, PineForestDeep, CarbonSlate)
                                    )
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height * 0.54f)
                                val radii = listOf(0.20f, 0.32f, 0.44f, 0.56f, 0.68f, 0.80f)
                                radii.forEachIndexed { idx, frac ->
                                    val r = size.minDimension * frac * 0.68f
                                    val active = idx + 1 == selectedSphere.order
                                    drawCircle(
                                        color = if (active) Color(selectedSphere.colorHex) else EmeraldPearl.copy(alpha = 0.25f),
                                        radius = r,
                                        center = center,
                                        style = Stroke(width = if (active) 3.dp.toPx() else 1.dp.toPx())
                                    )
                                }
                                drawCircle(
                                    color = Color(selectedSphere.colorHex),
                                    radius = 12.dp.toPx(),
                                    center = center
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                                Column(
                                    modifier = Modifier
                                        .align(if (isEnglish) Alignment.TopStart else Alignment.TopEnd)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = if (isEnglish) "Guide: Maulana Rumi" else "رہبرِ سفر: پیرِ رومیؒ",
                                        style = TextStyle(fontFamily = uiFont, fontSize = 12.sp, color = EmeraldPearl)
                                    )
                                    Text(
                                        text = if (isEnglish) selectedSphere.nameEnglish else selectedSphere.nameUrdu,
                                        style = TextStyle(fontFamily = uiFont, fontSize = 18.sp, color = Color.White)
                                    )
                                }
                            }
                        }
                    }
                }

                // Spheres Vertical Progression Cards
                items(spheres, key = { it.id }) { sphere ->
                    val isSelected = sphere.id == selectedSphere.id
                    val accent = Color(sphere.colorHex)
                    Surface3D(
                        onClick = { selectedSphere = sphere },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        borderColor = if (isSelected) accent else accent.copy(alpha = 0.35f),
                        elevation = if (isSelected) 3.dp else 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sphere_card_${sphere.id}")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = accent,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${sphere.order}",
                                                    style = TextStyle(
                                                        fontFamily = CormorantGaramondFontFamily,
                                                        fontSize = 12.sp,
                                                        color = Color.White
                                                    )
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            if (isEnglish) {
                                                Text(
                                                    text = sphere.nameEnglish,
                                                    style = TextStyle(
                                                        fontFamily = CormorantGaramondFontFamily,
                                                        fontSize = 18.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                                Text(
                                                    text = "${sphere.nameUrdu} • ${sphere.themeEnglish.ifBlank { sphere.themeUrdu }}",
                                                    style = TextStyle(
                                                        fontFamily = CormorantGaramondFontFamily,
                                                        fontSize = 12.5.sp,
                                                        color = accent
                                                    )
                                                )
                                            } else {
                                                UrduText(
                                                    text = sphere.nameUrdu,
                                                    baseFontSize = 17.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${sphere.nameEnglish} • ${sphere.themeUrdu}",
                                                    style = TextStyle(
                                                        fontFamily = activeUrduFont,
                                                        fontSize = 11.5.sp,
                                                        color = accent
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    if (sphere.needsReview) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                        ) {
                                            Text(
                                                text = if (isEnglish) "Needs Review" else "زیرِ نظر",
                                                style = TextStyle(fontFamily = uiFont, fontSize = 10.sp),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = if (isEnglish) {
                                        "Key Encounters: ${sphere.encountersEnglish.ifBlank { sphere.encountersUrdu }}"
                                    } else {
                                        "اہم ملاقاتیں: ${sphere.encountersUrdu}"
                                    },
                                    style = TextStyle(
                                        fontFamily = uiFont,
                                        fontSize = if (isEnglish) 13.sp else 12.5.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                if (isEnglish) {
                                    Text(
                                        text = sphere.encounterSummaryEnglish.ifBlank { sphere.encounterSummaryUrdu },
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 15.5.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = sphere.sourceNoteEnglish,
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                } else {
                                    UrduText(
                                        text = sphere.encounterSummaryUrdu,
                                        baseFontSize = 14.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = sphere.sourceNoteUrdu,
                                        style = TextStyle(
                                            fontFamily = activeUrduFont,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    sphere.poemIds.forEachIndexed { i, pid ->
                                        AssistChip(
                                            onClick = { onOpenPoem(pid) },
                                            label = {
                                                Text(
                                                    text = if (isEnglish) "Read Station ${i + 1}" else "مقام ${i + 1} پڑھیں",
                                                    style = TextStyle(fontFamily = uiFont, fontSize = 12.sp)
                                                )
                                            },
                                            modifier = Modifier.testTag("sphere_poem_${sphere.id}_$i")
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
