package com.example.ui.screens.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.business.*
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.components.NoorTopBar

@Composable
fun BusinessLessonDetailScreen(
    lesson: BusinessLesson,
    quranCitations: List<BusinessQuranCitation>,
    hadithCatalog: Map<String, BusinessHadithCitation>,
    isBookmarked: Boolean,
    isCompleted: Boolean,
    existingNote: String,
    existingQuizResult: BusinessQuizResultEntity?,
    language: AppLanguage,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    onSaveNote: (String) -> Unit,
    onSaveQuizScore: (Int, Int) -> Unit,
    onBack: () -> Unit,
    bookDocument: BusinessBookDocument? = null,
    pageProgress: BusinessPageProgressEntity? = null,
    pageBookmarksMap: Map<String, BusinessPageBookmarkEntity> = emptyMap(),
    pageNotesMap: Map<String, BusinessPageNoteEntity> = emptyMap(),
    resolveQuranCitations: (List<BusinessQuranRefSpec>) -> List<BusinessQuranCitation> = { emptyList() },
    resolveRelatedTitle: (String) -> String? = { null },
    onRecordPageRead: (Int, Int) -> Unit = { _, _ -> },
    onTogglePageBookmark: (Int, String) -> Unit = { _, _ -> },
    onSavePageNote: (Int, String) -> Unit = { _, _ -> },
    onOpenRelatedItem: (String) -> Unit = {}
) {
    val checklistChecked = remember(lesson.id) { mutableStateMapOf<Int, Boolean>() }
    val hasVerifiedBook = bookDocument?.isComplete20PageBook == true
    var isBookMode by remember(lesson.id, hasVerifiedBook) { mutableStateOf(hasVerifiedBook) }

    Scaffold(
        topBar = {
            NoorTopBar(
                title = lesson.moduleTitle.get(language),
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("lesson_detail_${lesson.id}")
        ) {
            if (hasVerifiedBook && bookDocument != null) {
                BusinessDetailModeToggle(
                    isBookMode = isBookMode,
                    totalPages = bookDocument.pages.size,
                    language = language,
                    onSelectBookMode = { isBookMode = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (hasVerifiedBook && isBookMode && bookDocument != null) {
                BusinessBookReaderContent(
                    book = bookDocument,
                    pageProgress = pageProgress,
                    pageBookmarksMap = pageBookmarksMap,
                    pageNotesMap = pageNotesMap,
                    hadithCatalog = hadithCatalog,
                    language = language,
                    resolveQuranCitations = resolveQuranCitations,
                    resolveRelatedTitle = resolveRelatedTitle,
                    onRecordPageRead = onRecordPageRead,
                    onTogglePageBookmark = onTogglePageBookmark,
                    onSavePageNote = onSavePageNote,
                    onOpenRelatedItem = onOpenRelatedItem,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    if (!hasVerifiedBook) {
                        item {
                            BusinessStagedBookNoticeCard(language = language)
                        }
                    }
            // Parts 1–4: Header, 3D Visual Artwork, Category, Title, Learning Objectives
            item {
                val lessonArtRes = remember(lesson.id) { BusinessVisualThemeResolver.forLesson(lesson) }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.42f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                        ) {
                            Image(
                                painter = painterResource(id = lessonArtRes),
                                contentDescription = lesson.title.get(language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xFF061E16).copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AssistChip(
                                    onClick = {},
                                    label = { Text("${AppLocalization.get("ba_level_prefix", language)} ${lesson.level} • ${AppLocalization.get("ba_module_prefix", language)} ${lesson.moduleNumber}") }
                                )
                                EvidenceCategoryBadge(lesson.primaryEvidenceCategory, language)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = lesson.title.get(language),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_learning_objectives", language), Icons.Default.TrackChanges) {
                    BulletListSection(lesson.learningObjectives.get(language), "✓")
                }
            }

            // Parts 5–8: Introduction & Detailed Multilingual Explanation
            item {
                BusinessSectionCard(AppLocalization.get("ba_introduction", language), Icons.Default.Info) {
                    Text(lesson.introduction.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_detailed_explanation", language), Icons.Default.MenuBook) {
                    Text(lesson.explanationFor(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Parts 9–12: Quranic References
            if (quranCitations.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        quranCitations.forEach { citation ->
                            QuranCitationCard(citation, language)
                        }
                    }
                }
            }

            // Parts 13–15: Hadith References
            val resolvedHadiths = lesson.hadithIds.mapNotNull { hadithCatalog[it] }
            if (resolvedHadiths.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        resolvedHadiths.forEach { hadith ->
                            HadithCitationCard(hadith, language)
                        }
                    }
                }
            }

            // Parts 16–19: Classical Fiqh, Contemporary AAOIFI/SBP/IIFA, Madhhab Differences, Modern Example
            item {
                BusinessSectionCard(AppLocalization.get("ba_classical_fiqh", language), Icons.Default.HistoryEdu) {
                    EvidenceCategoryBadge(EvidenceCategory.CLASSICAL_FIQH, language)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(lesson.classicalFiqh.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_contemporary_guidance", language), Icons.Default.AccountBalance) {
                    EvidenceCategoryBadge(EvidenceCategory.CONTEMPORARY_RESOLUTION, language)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(lesson.contemporaryGuidance.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_madhhab_differences", language), Icons.Default.Balance) {
                    Text(lesson.madhhabDifferences.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_modern_example", language), Icons.Default.Storefront) {
                    Text(lesson.modernExample.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Part 20: Halal vs Prohibited Comparison Table
            if (lesson.halalVsProhibited.isNotEmpty()) {
                item {
                    BusinessSectionCard(AppLocalization.get("ba_halal_vs_prohibited", language), Icons.Default.CompareArrows) {
                        lesson.halalVsProhibited.forEach { row ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "✓ ${row.halalPractice.get(language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "✕ ${row.prohibitedPractice.get(language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Parts 21–23: Common Mistakes, Interactive Checklist, Summary
            item {
                BusinessSectionCard(AppLocalization.get("ba_common_mistakes", language), Icons.Default.WarningAmber) {
                    BulletListSection(lesson.commonMistakes.get(language), "!")
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_compliance_checklist", language), Icons.Default.Checklist) {
                    lesson.complianceChecklist.get(language).forEachIndexed { idx, stepText ->
                        val checked = checklistChecked[idx] == true
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { checklistChecked[idx] = !checked }
                                .defaultMinSize(minHeight = 48.dp)
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { checklistChecked[idx] = it })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stepText, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                BusinessSectionCard(AppLocalization.get("ba_summary", language), Icons.Default.Summarize) {
                    Text(lesson.summary.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Part 24: MCQs
            item {
                InteractiveMcqSection(
                    itemId = lesson.id,
                    mcqs = lesson.mcqs,
                    existingResult = existingQuizResult,
                    language = language,
                    onSaveQuizScore = onSaveQuizScore
                )
            }

            // Part 25: Practical Assignment
            item {
                BusinessSectionCard(
                    title = AppLocalization.get("ba_practical_assignment", language),
                    icon = Icons.Default.Assignment,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                ) {
                    Text(lesson.practicalAssignment.get(language), style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Action Bar & Offline Notes + Part 26 Sources
            item {
                DetailActionAndNotesBar(
                    itemId = lesson.id,
                    isBookmarked = isBookmarked,
                    isCompleted = isCompleted,
                    existingNote = existingNote,
                    language = language,
                    onToggleBookmark = onToggleBookmark,
                    onToggleCompleted = onToggleCompleted,
                    onSaveNote = onSaveNote
                )
            }

            item {
                com.example.ui.components.ResearchChapterSection(
                    lessonId = lesson.id,
                    language = language
                )
            }

            item {
                SourceRefsSection(lesson.sources, language)
            }
                }
            }
        }
    }
}
