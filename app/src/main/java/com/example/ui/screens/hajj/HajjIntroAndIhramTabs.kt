package com.example.ui.screens.hajj

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.hajj.FiqhSchool
import com.example.data.hajj.HajjAcademyDataLoader
import com.example.data.hajj.HajjAcademyLesson
import com.example.data.hajj.HajjGuideState
import com.example.data.hajj.HajjIntroAndIhramData
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DBannerStrip
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.screens.MoreFeaturesVisualThemeResolver
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
fun HajjIntroTab(
    language: AppLanguage,
    state: HajjGuideState,
    onSelectSchool: (FiqhSchool) -> Unit,
    onOpenAcademyRoute: (HajjAcademyRoute) -> Unit = {}
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val cards = HajjIntroAndIhramData.introCards()
    val stage1Lessons = remember {
        HajjAcademyDataLoader.getStageByNumber(context, 1)?.lessons.orEmpty()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_intro_list")
    ) {
        item(key = "school_selector_intro") {
            FiqhSchoolSelectorCard(
                language = language,
                selectedSchool = state.selectedSchool,
                onSelectSchool = onSelectSchool
            )
        }

        item(key = "intro_academy_shortcuts") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = { onOpenAcademyRoute(HajjAcademyRoute.StageBrowser(1)) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hajj_intro_stage1_btn")
                ) {
                    Text(
                        text = HajjAcademyStrings.t(language, "Stage 1 (20)", "مرحلہ 1 (20)", "المرحلة ١ (٢٠)", "चरण 1 (20)"),
                        maxLines = 1
                    )
                }
                FilledTonalButton(
                    onClick = { onOpenAcademyRoute(HajjAcademyRoute.ComparativeFiqh) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hajj_intro_stage5_btn")
                ) {
                    Text(
                        text = HajjAcademyStrings.t(language, "4-Madhhab (25)", "4 مسالک (25)", "المذاهب ٤ (٢٥)", "4 मज़हब (25)"),
                        maxLines = 1
                    )
                }
            }
        }

        items(cards.size) { index ->
            val (title, body) = cards[index]
            val cardArt = MoreFeaturesVisualThemeResolver.resolveHajjArtwork(title.en)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.30f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_intro_card_$index")
            ) {
                Column {
                    Feature3DBannerStrip(
                        artworkRes = cardArt,
                        title = title.get(language),
                        contentDescription = title.get(language),
                        height = 50.dp
                    )
                    Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = body.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (index == cards.lastIndex) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { runCatching { uriHandler.openUri("https://www.haj.gov.sa/") } },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hajj_intro_moha_btn")
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("haj.gov.sa")
                            }
                            OutlinedButton(
                                onClick = { runCatching { uriHandler.openUri("https://www.nusuk.sa/") } },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hajj_intro_nusuk_btn")
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("nusuk.sa")
                            }
                        }
                    }
                }
                }
            }
        }

        item(key = "hajj_form_madhhab") {
            val note = HajjIntroAndIhramData.hajjFormMadhhabNote
            MadhhabNoteCard(note = note, selectedSchool = state.selectedSchool, language = language)
        }

        if (stage1Lessons.isNotEmpty()) {
            item(key = "intro_stage1_inline_header") {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = HajjAcademyStrings.t(
                            language,
                            "Stage 1: Complete Foundations Course (${stage1Lessons.size} Detailed Lessons)",
                            "مرحلہ 1: مکمل بنیادی کورس (${stage1Lessons.size} تفصیلی اسباق)",
                            "المرحلة ١: دورة الأسس الكاملة (${stage1Lessons.size} درساً مفصلاً)",
                            "चरण 1: संपूर्ण बुनियादी पाठ्यक्रम (${stage1Lessons.size} विस्तृत पाठ)"
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("hajj_intro_inline_stage1_header")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = HajjAcademyStrings.t(
                            language,
                            "Tap any lesson below to read full Quranic verses, Hadith, 4-Madhhab Fiqh & practical guidance.",
                            "قرآنی آیات، احادیث، چاروں مسالک کی فقہ اور عملی رہنمائی پڑھنے کے لیے کسی بھی سبق پر کلک کریں۔",
                            "اضغط على أي درس لقراءة الشرح المفصل بالآيات والأحاديث والفقه المقارن.",
                            "क़ुरआनी आयतों, हदीस, 4-मज़हब फ़िक़्ह और व्यावहारिक मार्गदर्शन के लिए किसी भी पाठ पर टैप करें।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(stage1Lessons, key = { "inline_s1_${it.id}" }) { lesson ->
                HajjInlineAcademyLessonCard(
                    lesson = lesson,
                    language = language,
                    onClick = { onOpenAcademyRoute(HajjAcademyRoute.LessonReader(lesson.id, 1)) }
                )
            }
        }

        item(key = "glossary_header") {
            Text(
                text = AppLocalization.get("hajj_terminology_title", language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(HajjIntroAndIhramData.terminologyList, key = { it.id }) { term ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_term_${term.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = term.term,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = term.arabic,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = term.definition.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun HajjIhramTab(
    language: AppLanguage,
    state: HajjGuideState,
    onOpenAcademyRoute: (HajjAcademyRoute) -> Unit = {}
) {
    val context = LocalContext.current
    val stage2Lessons = remember {
        HajjAcademyDataLoader.getStageByNumber(context, 2)?.lessons.orEmpty()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_ihram_list")
    ) {
        item(key = "ihram_stage2_shortcut") {
            FilledTonalButton(
                onClick = { onOpenAcademyRoute(HajjAcademyRoute.StageBrowser(2)) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("hajj_ihram_stage2_btn")
            ) {
                Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = HajjAcademyStrings.t(
                        language,
                        "Stage 2: Complete Ihram Course (26 Lessons)",
                        "مرحلہ 2: مکمل احرام کورس (26 اسباق)",
                        "المرحلة ٢: دورة الإحرام الكاملة (٢٦ درساً)",
                        "चरण 2: संपूर्ण इहराम पाठ्यक्रम (26 पाठ)"
                    ),
                    maxLines = 1
                )
            }
        }

        item(key = "meeqat_header") {
            Text(
                text = AppLocalization.get("hajj_meeqat_title", language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(HajjIntroAndIhramData.meeqatPoints, key = { it.id }) { point ->
            val pointArt = MoreFeaturesVisualThemeResolver.resolveHajjArtwork("ihram ${point.name.en}")
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_meeqat_${point.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Feature3DThumbnail(
                        artworkRes = pointArt,
                        contentDescription = point.name.get(language),
                        size = 46.dp,
                        cornerRadius = 11.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = point.name.get(language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = point.arabic,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = point.servesRegions.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = point.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    }
                }
            }
        }

        item(key = "prohibitions_header") {
            Text(
                text = AppLocalization.get("hajj_prohibitions_title", language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(HajjIntroAndIhramData.ihramProhibitions, key = { it.id }) { rule ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_prohibition_${rule.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = rule.title.get(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rule.scopeNote.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rule.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        items(HajjIntroAndIhramData.ihramMadhhabNotes.size) { idx ->
            MadhhabNoteCard(
                note = HajjIntroAndIhramData.ihramMadhhabNotes[idx],
                selectedSchool = state.selectedSchool,
                language = language
            )
        }

        if (stage2Lessons.isNotEmpty()) {
            item(key = "ihram_stage2_inline_header") {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = HajjAcademyStrings.t(
                            language,
                            "Stage 2: Deep Ihram Academy (${stage2Lessons.size} Detailed Lessons)",
                            "مرحلہ 2: احرام کے تفصیلی اسباق (${stage2Lessons.size} اسباق)",
                            "المرحلة ٢: دروس الإحرام المفصلة (${stage2Lessons.size} درساً)",
                            "चरण 2: इहराम के विस्तृत पाठ (${stage2Lessons.size} पाठ)"
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("hajj_ihram_inline_stage2_header")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = HajjAcademyStrings.t(
                            language,
                            "Tap any lesson for flight Meeqat rules, women's Ihram, prohibitions, Fidyah & 4-Madhhab Fiqh.",
                            "فضائی سفر میں میقات، خواتین کا احرام، ممنوعات، فدیہ اور چاروں مسالک کی تفصیل کے لیے سبق کھولیں۔",
                            "اضغط لفتح الدروس التفصيلية في ميقات الطائرة وإحرام المرأة والمحظورات والفدية.",
                            "हवाई यात्रा में मीक़ात, महिलाओं का इहराम, निषेध, फ़िद्या और 4-मज़हब फ़िक़्ह के लिए पाठ खोलें।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(stage2Lessons, key = { "inline_s2_${it.id}" }) { lesson ->
                HajjInlineAcademyLessonCard(
                    lesson = lesson,
                    language = language,
                    onClick = { onOpenAcademyRoute(HajjAcademyRoute.LessonReader(lesson.id, 2)) }
                )
            }
        }
    }
}

@Composable
internal fun HajjInlineAcademyLessonCard(
    lesson: HajjAcademyLesson,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_inline_lesson_${lesson.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${lesson.lessonNumber}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.moduleTitle.get(language),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = lesson.title.get(language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lesson.summary.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

