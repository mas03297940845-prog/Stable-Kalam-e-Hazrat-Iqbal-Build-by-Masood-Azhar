package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CourseProgressEntity
import com.example.data.repository.GuidedCourse
import com.example.model.AppLanguage
import com.example.ui.components.Icon3D
import com.example.ui.components.KalamIcons
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.LocalUrduFontSettings
import com.example.ui.theme.uiFontFamily
import com.example.ui.theme.uiLayoutDirection
import com.example.ui.theme.uiText
import com.example.util.LughatPdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPathsScreen(
    courses: List<GuidedCourse>,
    completedLessons: List<CourseProgressEntity>,
    onToggleLessonComplete: (String, String, Boolean) -> Unit,
    onOpenPoem: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val activeUrduFont = LocalUrduFontSettings.current.fontFamily
    val fontOption = LocalUrduFontSettings.current.option
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val uiFont = uiFontFamily()
    val uiDir = uiLayoutDirection()
    val context = LocalContext.current
    val completedPairs = completedLessons.map { it.courseId to it.lessonId }.toSet()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                        if (isEnglish) {
                            Text(
                                text = "Learning Paths",
                                style = TextStyle(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        } else {
                            UrduText(
                                text = "راہِ اقبال (رہنمائی شدہ نصاب)",
                                baseFontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("courses_back_button")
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("courses_list")
            ) {
                items(courses, key = { it.id }) { course ->
                    val doneCount = course.lessons.count { (course.id to it.id) in completedPairs }
                    val totalCount = course.lessons.size.coerceAtLeast(1)
                    val fraction = doneCount.toFloat() / totalCount.toFloat()
                    val isCourseCompleted = doneCount == course.lessons.size && course.lessons.isNotEmpty()

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.1.dp,
                            if (isCourseCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("course_card_${course.id}")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides uiDir) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (isEnglish) {
                                            Text(
                                                text = course.titleEnglish,
                                                style = TextStyle(
                                                    fontFamily = CormorantGaramondFontFamily,
                                                    fontSize = 19.sp,
                                                    lineHeight = 25.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            )
                                            Text(
                                                text = "${course.titleUrdu} • ${course.durationEnglish.ifBlank { course.durationUrdu }}",
                                                style = TextStyle(
                                                    fontFamily = CormorantGaramondFontFamily,
                                                    fontSize = 12.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        } else {
                                            UrduText(
                                                text = course.titleUrdu,
                                                baseFontSize = 18.5.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "${course.titleEnglish} • ${course.durationUrdu}",
                                                style = TextStyle(
                                                    fontFamily = activeUrduFont,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$doneCount / ${course.lessons.size}",
                                        style = TextStyle(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                }

                                Text(
                                    text = if (isEnglish) course.subtitleEnglish.ifBlank { course.subtitleUrdu } else course.subtitleUrdu,
                                    style = TextStyle(
                                        fontFamily = uiFont,
                                        fontSize = if (isEnglish) 14.5.sp else 13.sp,
                                        lineHeight = if (isEnglish) 20.sp else 22.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )

                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )

                                course.lessons.forEach { lesson ->
                                    val done = (course.id to lesson.id) in completedPairs
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Checkbox(
                                                    checked = done,
                                                    onCheckedChange = { checked ->
                                                        onToggleLessonComplete(course.id, lesson.id, checked)
                                                    },
                                                    modifier = Modifier.testTag("lesson_check_${lesson.id}")
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    if (isEnglish) {
                                                        Text(
                                                            text = "${lesson.order}. ${lesson.titleEnglish}",
                                                            style = TextStyle(
                                                                fontFamily = CormorantGaramondFontFamily,
                                                                fontSize = 16.sp,
                                                                lineHeight = 21.sp,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        )
                                                        Text(
                                                            text = lesson.summaryEnglish.ifBlank { lesson.summaryUrdu },
                                                            style = TextStyle(
                                                                fontFamily = CormorantGaramondFontFamily,
                                                                fontSize = 13.5.sp,
                                                                lineHeight = 19.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        )
                                                    } else {
                                                        UrduText(
                                                            text = "${lesson.order}. ${lesson.titleUrdu}",
                                                            baseFontSize = 15.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = lesson.summaryUrdu,
                                                            style = TextStyle(
                                                                fontFamily = activeUrduFont,
                                                                fontSize = 12.sp,
                                                                lineHeight = 20.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = if (isEnglish) {
                                                    "Reflection: ${lesson.reflectionEnglish.ifBlank { lesson.reflectionUrdu }}"
                                                } else {
                                                    "سوالِ غور: ${lesson.reflectionUrdu}"
                                                },
                                                style = TextStyle(
                                                    fontFamily = uiFont,
                                                    fontSize = if (isEnglish) 13.sp else 11.5.sp,
                                                    lineHeight = if (isEnglish) 18.sp else 20.sp,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                            OutlinedButton(
                                                onClick = { onOpenPoem(lesson.poemId) },
                                                modifier = Modifier.testTag("lesson_open_poem_${lesson.id}")
                                            ) {
                                                Text(
                                                    text = if (isEnglish) "Read Related Poem →" else "متعلقہ کلام پڑھیں ←",
                                                    style = TextStyle(fontFamily = uiFont, fontSize = 12.5.sp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (isCourseCompleted) {
                                    Button(
                                        onClick = {
                                            LughatPdfExporter.generateCourseCertificateFile(
                                                context = context,
                                                courseTitleUrdu = course.titleUrdu,
                                                courseTitleEnglish = course.titleEnglish,
                                                fontOption = fontOption,
                                                isEnglish = isEnglish
                                            ).onSuccess { imgFile ->
                                                LughatPdfExporter.shareExportFile(
                                                    context = context,
                                                    file = imgFile,
                                                    mimeType = "image/png",
                                                    chooserTitle = if (isEnglish) "Share Completion Certificate" else "سندِ تکمیل شیئر کریں"
                                                )
                                            }.onFailure {
                                                onShowMessage(
                                                    if (isEnglish) "Unable to generate completion certificate."
                                                    else "سندِ تکمیل تیار کرنے میں دشواری پیش آئی"
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("course_certificate_${course.id}")
                                    ) {
                                        Text(
                                            text = if (isEnglish) "Share Completion Certificate" else "سندِ تکمیل شیئر کریں",
                                            style = TextStyle(fontFamily = uiFont, fontSize = 13.5.sp)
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
