package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.UrduFontOption
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.UrduText
import com.example.ui.components.pressScale3D
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.UrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.ui.theme.urduFontFamilyForId
import com.example.util.UrduNumeralFormatter

private const val NASTALIQ_SPECIMEN_URDU_DIACRITICS =
    "تُو شاہیں ہے، پَرواز ہے کام تیرا — تِرے سامنے آسماں اَور بھی ہَیں"
private const val NASTALIQ_SPECIMEN_PERSIAN =
    "زِ شعرِ دلکشِ اقبالؒ مِی‌تَوان دَریافت — کہ دَر ضَمیرِ عَجَم آتَشِ کُہَن باقی است"
private const val NASTALIQ_SPECIMEN_LIGATURES =
    "گُلِ لالہ، خودیِ قَلَندر، آئینۂِ جَواں مَرداں • ۱۲۳۴۵۶۷۸۹۰"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NastaliqQaScreen(
    useUrduNumerals: Boolean = false,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFont = uiFontFamily()
    val layoutDir = uiLayoutDirection()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    var testScale by remember { mutableFloatStateOf(1.40f) }
    var testSpacing by remember { mutableFloatStateOf(1.00f) }

    val scaleChoices = listOf(0.85f, 1.00f, 1.20f, 1.40f)
    val spacingChoices = listOf(0.80f, 1.00f, 1.20f, 1.35f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiText("نستعلیق خط و سکیل جانچ", "Nastaliq Font & Scale QA"),
                        style = TextStyle(fontFamily = activeFont, fontSize = 18.sp)
                    )
                },
                navigationIcon = {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .pressScale3D(onClick = onBack)
                            .minimumInteractiveComponentSize()
                            .testTag("nastaliq_qa_back_btn")
                    ) {
                        Icon3D(
                            imageVector = if (isEnglish) KalamIcons.BackArrowLtr else KalamIcons.BackArrowRtl,
                            contentDescription = uiText("واپس", "Back"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 21.dp
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .testTag("nastaliq_qa_list")
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = uiText(
                                        "حجمِ خط (Scale) اور سطر فاصلہ منتخب کریں:",
                                        "Select Font Scale & Line Spacing:"
                                    ),
                                    style = TextStyle(
                                        fontFamily = activeFont,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    scaleChoices.forEach { s ->
                                        FilterChip(
                                            selected = testScale == s,
                                            onClick = { testScale = s },
                                            label = {
                                                Text(
                                                    text = if (isEnglish) {
                                                        "${(s * 100).toInt()}%"
                                                    } else {
                                                        UrduNumeralFormatter.formatInText(
                                                            "${(s * 100).toInt()}%",
                                                            useUrduNumerals
                                                        )
                                                    },
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            },
                                            modifier = Modifier.testTag("qa_scale_${(s * 100).toInt()}")
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    spacingChoices.forEach { sp ->
                                        FilterChip(
                                            selected = testSpacing == sp,
                                            onClick = { testSpacing = sp },
                                            label = {
                                                Text(
                                                    text = if (isEnglish) {
                                                        "Spacing ${(sp * 100).toInt()}%"
                                                    } else {
                                                        UrduNumeralFormatter.formatInText(
                                                            "فاصلہ ${(sp * 100).toInt()}%",
                                                            useUrduNumerals
                                                        )
                                                    },
                                                    style = TextStyle(fontFamily = activeFont, fontSize = 12.sp)
                                                )
                                            },
                                            modifier = Modifier.testTag("qa_spacing_${(sp * 100).toInt()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(UrduFontOption.entries, key = { it.id }) { fontOption ->
                    val fontFamily = urduFontFamilyForId(fontOption.id)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qa_font_card_${fontOption.id}")
                    ) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides LayoutDirection.Rtl,
                            LocalUrduFontSettings provides UrduFontSettings(
                                option = fontOption,
                                fontFamily = fontFamily,
                                fontScale = testScale,
                                lineSpacingMultiplier = testSpacing
                            )
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = fontOption.displayNameUrdu,
                                        style = TextStyle(
                                            fontFamily = fontFamily,
                                            fontSize = 15.sp,
                                            lineHeight = 26.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                    Text(
                                        text = fontOption.displayNameEnglish,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }

                                UrduText(
                                    text = NASTALIQ_SPECIMEN_URDU_DIACRITICS,
                                    baseFontSize = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                UrduText(
                                    text = NASTALIQ_SPECIMEN_PERSIAN,
                                    baseFontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                UrduText(
                                    text = UrduNumeralFormatter.formatInText(
                                        NASTALIQ_SPECIMEN_LIGATURES,
                                        useUrduNumerals
                                    ),
                                    baseFontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
