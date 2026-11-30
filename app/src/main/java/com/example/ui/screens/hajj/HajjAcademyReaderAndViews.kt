package com.example.ui.screens.hajj

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.hajj.*
import com.example.data.model.AppLanguage
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.noorSelectableChipColors
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
fun HajjAcademyLessonReaderView(
    language: AppLanguage,
    lesson: HajjAcademyLesson,
    selectedSchool: FiqhSchool,
    progress: HajjAcademyProgressState,
    hasPrev: Boolean,
    hasNext: Boolean,
    onSelectSchool: (FiqhSchool) -> Unit,
    onToggleStudied: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAdjustFont: (Float) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val resolvedQuran = remember(lesson.id) {
        HajjAcademyDataLoader.resolveQuranCitations(context, lesson.quranRefs)
    }
    val isStudied = progress.studiedLessonIds.contains(lesson.id)
    val isBookmarked = progress.bookmarkedLessonIds.contains(lesson.id)
    val bodyFontSize = (15f * progress.textScale).sp
    val bodyLineHeight = (23f * progress.textScale).sp

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_lesson_reader_${lesson.id}")
    ) {
        item(key = "reader_controls") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = lesson.moduleTitle.get(language),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lesson.title.get(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onToggleStudied,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hajj_lesson_studied_btn")
                        ) {
                            Icon(
                                imageVector = if (isStudied) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isStudied) HajjAcademyStrings.studiedDone(language)
                                else HajjAcademyStrings.markStudied(language),
                                maxLines = 1
                            )
                        }
                        FilledTonalIconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hajj_lesson_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = HajjAcademyStrings.bookmarkLabel(language)
                            )
                        }
                        FilledTonalIconButton(
                            onClick = { onAdjustFont(-0.1f) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.TextDecrease, contentDescription = "Decrease Font")
                        }
                        FilledTonalIconButton(
                            onClick = { onAdjustFont(0.1f) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.TextIncrease, contentDescription = "Increase Font")
                        }
                    }
                }
            }
        }

        item(key = "reader_summary") {
            LessonSectionCard(
                title = HajjAcademyStrings.sectionSummary(language),
                body = lesson.summary.get(language),
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight
            )
        }

        item(key = "reader_explanation") {
            LessonSectionCard(
                title = HajjAcademyStrings.sectionExplanation(language),
                body = lesson.detailedExplanation.get(language),
                fontSize = bodyFontSize,
                lineHeight = bodyLineHeight
            )
        }

        if (resolvedQuran.isNotEmpty()) {
            item(key = "reader_quran_hdr") {
                Text(
                    text = HajjAcademyStrings.sectionQuran(language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(resolvedQuran, key = { "q_${it.surahNumber}_${it.startAyah}_${it.endAyah}" }) { cite ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.9.dp, Feature3DGoldBorder.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hajj_quran_cite_${cite.surahNumber}_${cite.startAyah}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = cite.referenceLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (cite.arabicText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = cite.arabicText,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = QuranNaskhFontFamily,
                                        fontSize = (22f * progress.textScale).sp,
                                        lineHeight = (36f * progress.textScale).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        val tr = cite.translationFor(language)
                        if (tr.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tr,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = bodyFontSize, lineHeight = bodyLineHeight),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val note = cite.relevanceNote.get(language)
                        if (note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (lesson.hadithRefs.isNotEmpty()) {
            item(key = "reader_hadith_hdr") {
                Text(
                    text = HajjAcademyStrings.sectionHadith(language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(lesson.hadithRefs.size) { idx ->
                val h = lesson.hadithRefs[idx]
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${h.collection} #${h.number} (${h.grade})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (h.arabicText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = h.arabicText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = QuranNaskhFontFamily,
                                    fontSize = (20f * progress.textScale).sp,
                                    lineHeight = (32f * progress.textScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = h.translation.get(language),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = bodyFontSize, lineHeight = bodyLineHeight),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (h.sourceUrl.startsWith("https://")) {
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = { runCatching { uriHandler.openUri(h.sourceUrl) } },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(h.sourceUrl, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (lesson.madhhabNotes.isNotEmpty()) {
            item(key = "reader_madhhab_filter") {
                FiqhSchoolSelectorCard(
                    language = language,
                    selectedSchool = selectedSchool,
                    onSelectSchool = onSelectSchool
                )
            }
            items(lesson.madhhabNotes.size) { idx ->
                val m = lesson.madhhabNotes[idx]
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = m.topic.get(language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = m.viewFor(selectedSchool, language),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = bodyFontSize, lineHeight = bodyLineHeight),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (m.evidenceAndCause.get(language).isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = m.evidenceAndCause.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (m.reference.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = m.reference,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (lesson.practicalGuidance.get(language).isNotBlank()) {
            item(key = "reader_practical") {
                LessonSectionCard(
                    title = HajjAcademyStrings.sectionPractical(language),
                    body = lesson.practicalGuidance.get(language),
                    fontSize = bodyFontSize,
                    lineHeight = bodyLineHeight
                )
            }
        }

        if (lesson.commonMistakes.get(language).isNotBlank()) {
            item(key = "reader_mistakes") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = HajjAcademyStrings.sectionMistakes(language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lesson.commonMistakes.get(language),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = bodyFontSize, lineHeight = bodyLineHeight),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (lesson.specialCircumstances.get(language).isNotBlank()) {
            item(key = "reader_special") {
                LessonSectionCard(
                    title = HajjAcademyStrings.sectionSpecial(language),
                    body = lesson.specialCircumstances.get(language),
                    fontSize = bodyFontSize,
                    lineHeight = bodyLineHeight
                )
            }
        }

        if (lesson.bookReferences.isNotEmpty()) {
            item(key = "reader_books") {
                LessonSectionCard(
                    title = HajjAcademyStrings.sectionRefs(language),
                    body = lesson.bookReferences.joinToString("\n") { "• $it" },
                    fontSize = bodyFontSize,
                    lineHeight = bodyLineHeight
                )
            }
        }

        if (lesson.requiresScholarConsultation) {
            item(key = "reader_scholar_notice") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hajj_lesson_non_fatwa_notice")
                ) {
                    Text(
                        text = HajjAcademyStrings.educationalNonFatwaNotice(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item(key = "reader_nav") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = hasPrev,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hajj_lesson_prev_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(HajjAcademyStrings.t(language, "Previous", "پچھلا", "السابق", "पिछला"))
                }
                Button(
                    onClick = onNext,
                    enabled = hasNext,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("hajj_lesson_next_btn")
                ) {
                    Text(HajjAcademyStrings.t(language, "Next", "اگلا", "التالي", "अगला"))
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun LessonSectionCard(
    title: String,
    body: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = fontSize, lineHeight = lineHeight),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun HajjComparativeFiqhView(
    language: AppLanguage,
    issues: List<HajjComparativeFiqhIssue>,
    selectedSchool: FiqhSchool,
    bookmarkedIds: Set<String>,
    onSelectSchool: (FiqhSchool) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_stage5_fiqh_list")
    ) {
        item(key = "fiqh_school_filter") {
            FiqhSchoolSelectorCard(
                language = language,
                selectedSchool = selectedSchool,
                onSelectSchool = onSelectSchool
            )
        }
        item(key = "fiqh_disclaimer") {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = HajjAcademyStrings.educationalNonFatwaNotice(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        items(issues, key = { it.id }) { item ->
            val isSaved = bookmarkedIds.contains(item.id)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_fiqh_issue_${item.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text(item.category.get(language), style = MaterialTheme.typography.labelSmall) }
                        )
                        IconButton(
                            onClick = { onToggleBookmark(item.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hajj_fiqh_save_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = HajjAcademyStrings.bookmarkLabel(language),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = item.issue.get(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.HANAFI) {
                        FiqhRowLine("Hanafi", item.hanafi.get(language))
                    }
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.MALIKI) {
                        FiqhRowLine("Maliki", item.maliki.get(language))
                    }
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.SHAFII) {
                        FiqhRowLine("Shafi'i", item.shafii.get(language))
                    }
                    if (selectedSchool == FiqhSchool.COMPARATIVE || selectedSchool == FiqhSchool.HANBALI) {
                        FiqhRowLine("Hanbali", item.hanbali.get(language))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.evidenceSummary.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.causeOfDisagreement.get(language).isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.causeOfDisagreement.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (item.practicalConsequence.get(language).isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = item.practicalConsequence.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun FiqhRowLine(label: String, body: String) {
    Text(
        text = "• $label: $body",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
fun HajjAcademyDuaListView(
    language: AppLanguage,
    duas: List<HajjAcademyDuaEntry>
) {
    var selectedCategory by remember { mutableStateOf<HajjDuaCategory?>(null) }
    val filtered = remember(duas, selectedCategory) {
        if (selectedCategory == null) duas else duas.filter { it.category == selectedCategory }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_stage6_duas_list")
    ) {
        item(key = "dua_cat_chips") {
            HajjDuaCategoryFilterRow(
                language = language,
                selected = selectedCategory,
                onSelect = { selectedCategory = it }
            )
        }
        items(filtered, key = { it.id }) { dua ->
            HajjAcademyDuaCard(language = language, dua = dua)
        }
    }
}

@Composable
fun HajjDuaCategoryFilterRow(
    language: AppLanguage,
    selected: HajjDuaCategory?,
    onSelect: (HajjDuaCategory?) -> Unit
) {
    val options: List<HajjDuaCategory?> = listOf(null) + HajjDuaCategory.entries
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_dua_cat_filter_row")
    ) {
        items(options) { cat ->
            val tagSuffix = cat?.id?.lowercase() ?: "all"
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(cat) },
                label = { Text(HajjAcademyStrings.duaCategoryLabel(cat, language)) },
                colors = noorSelectableChipColors(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("hajj_dua_filter_$tagSuffix")
            )
        }
    }
}

@Composable
fun HajjAcademyDuaCard(
    language: AppLanguage,
    dua: HajjAcademyDuaEntry
) {
    val uriHandler = LocalUriHandler.current
    val isClarification = dua.category == HajjDuaCategory.UNESTABLISHED_POPULAR_CLARIFICATION
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isClarification) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.22f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_academy_dua_${dua.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = HajjAcademyStrings.duaCategoryLabel(dua.category, language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                )
                if (dua.grading.isNotBlank()) {
                    Text(
                        text = dua.grading,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${dua.orderIndex}. ${dua.occasion.get(language)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (dua.arabic.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = dua.arabic,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 35.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            if (dua.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dua.transliteration,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dua.meaningFor(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            val clarity = dua.scholarlyClarityNote.get(language)
            if (clarity.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = clarity,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dua.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (dua.sourceUrl.startsWith("https://")) {
                    TextButton(
                        onClick = { runCatching { uriHandler.openUri(dua.sourceUrl) } },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun HajjReferencesAndOfficialView(
    language: AppLanguage,
    books: List<HajjReferenceBook>,
    notices: List<OfficialGovernmentNotice>
) {
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_refs_official_list")
    ) {
        item(key = "official_hdr_block") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = HajjAcademyStrings.officialSeparationHeader(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = HajjAcademyStrings.officialSeparationSub(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        items(notices, key = { it.id }) { notice ->
            OfficialGovernmentNoticeCard(language = language, notice = notice)
        }

        item(key = "books_hdr") {
            Text(
                text = HajjAcademyStrings.referenceBooksHeader(language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(books, key = { it.id }) { book ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.7.dp, Feature3DGoldBorder.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_ref_book_${book.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${book.author} • ${book.publisherOrInstitution}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = book.scholarlyRole.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = book.editionAndAccessNote.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (book.url.startsWith("https://")) {
                        TextButton(
                            onClick = { runCatching { uriHandler.openUri(book.url) } },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(book.url, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OfficialGovernmentNoticeCard(
    language: AppLanguage,
    notice: OfficialGovernmentNotice
) {
    val uriHandler = LocalUriHandler.current
    OutlinedCard(
        onClick = { runCatching { uriHandler.openUri(notice.sourceUrl) } },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hajj_official_notice_${notice.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = notice.authority.get(language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.title.get(language),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.summary.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${notice.applicableSeason} • ${notice.lastVerifiedDate} • ${notice.sourceUrl}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.scopeOrEligibilityNote.get(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.confirmationNotice.get(language),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
