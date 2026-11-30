package com.example.ui.screens.learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.learning.*
import com.example.data.model.AppLanguage
import com.example.ui.theme.QuranNaskhFontFamily

private val AcademyGold = Color(0xFFD4AF37)
private val AcademyEmerald = Color(0xFF0A4D38)

/**
 * Honest completion status card displayed on the Academy Roadmap hub showing how many of the
 * 47 curriculum lessons currently have verified 20-page 4-language educational books.
 */
@Composable
fun LearningBookLibraryStatusBanner(
    manifestEntries: List<LearningBookManifestEntry>,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    if (manifestEntries.isEmpty()) return
    val total = manifestEntries.size
    val verified = manifestEntries.count { it.isCompleteVerified }
    val staged = (total - verified).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ql_book_library_banner")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = QuranLearningBookStrings.libraryProgressTitle(language),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = QuranLearningBookStrings.libraryProgressTitle(language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = QuranLearningBookStrings.libraryProgressSummary(language, verified, total),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("ql_book_library_summary_text")
            )
            Text(
                text = QuranLearningBookStrings.libraryProgressNote(language, staged),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Two-segment mode toggle shown inside LessonDetailContent whenever a verified 20-page book exists.
 */
@Composable
fun LearningDetailModeToggle(
    isBookMode: Boolean,
    totalPages: Int,
    language: AppLanguage,
    onSelectBookMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ql_detail_mode_toggle")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(4.dp)
        ) {
            LearningModeSegmentPill(
                label = QuranLearningBookStrings.bookModeTab(language, totalPages),
                selected = isBookMode,
                onClick = { onSelectBookMode(true) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ql_mode_tab_book_reader")
            )
            LearningModeSegmentPill(
                label = QuranLearningBookStrings.overviewToolsTab(language),
                selected = !isBookMode,
                onClick = { onSelectBookMode(false) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ql_mode_tab_overview")
            )
        }
    }
}

@Composable
private fun LearningModeSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AcademyEmerald else Color.Transparent,
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Honest notice card shown on lessons whose 20-page 4-language expansion is staged in book_manifest.json.
 */
@Composable
fun LearningStagedBookNoticeCard(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ql_staged_book_notice_card")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = QuranLearningBookStrings.stagedExpansionBadge(language),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = QuranLearningBookStrings.stagedExpansionBadge(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = QuranLearningBookStrings.stagedExpansionNotice(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * LazyListScope items rendering the full 20-page educational book reader seamlessly inside
 * LessonDetailContent's LazyColumn (zero nested scrolling conflicts, preserves mark_lesson_complete_btn).
 */
fun LazyListScope.learningBookReaderItems(
    book: LearningBookDocument,
    activePage: LearningBookPage,
    currentPageNum: Int,
    totalPages: Int,
    progressPct: Int,
    textScale: Float,
    language: AppLanguage,
    isPageBookmarked: Boolean,
    showInBookSearch: Boolean,
    inBookQuery: String,
    searchHits: List<LearningBookSearchHit>,
    pageQuranCitations: List<LearningResolvedQuranCitation>,
    noteDraft: String,
    noteSaved: Boolean,
    resolveRelatedTitle: (String) -> String?,
    onOpenToc: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectPage: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onAdjustTextScale: (Float) -> Unit,
    onNoteDraftChange: (String) -> Unit,
    onSaveNote: () -> Unit,
    onOpenRelatedLesson: (String) -> Unit
) {
    // 1. Reader Progress, Font Size & Controls Card
    item(key = "ql_reader_controls_${book.lessonId}") {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AcademyEmerald
                    ) {
                        Text(
                            text = QuranLearningBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("ql_book_page_indicator")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = QuranLearningBookStrings.progressPercent(language, progressPct),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("ql_book_progress_percent")
                        )
                        FilledTonalIconButton(
                            onClick = { onAdjustTextScale(-0.1f) },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("ql_book_font_dec_btn")
                        ) {
                            Text("A-", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        FilledTonalIconButton(
                            onClick = { onAdjustTextScale(0.1f) },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("ql_book_font_inc_btn")
                        ) {
                            Text("A+", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { (progressPct / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onOpenToc,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ql_book_toc_btn")
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = QuranLearningBookStrings.tableOfContents(language),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onToggleSearch,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ql_book_search_toggle_btn")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = QuranLearningBookStrings.searchInBook(language),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    FilledTonalButton(
                        onClick = onToggleBookmark,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ql_book_page_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = QuranLearningBookStrings.bookmarkPage(language, isPageBookmarked),
                            tint = if (isPageBookmarked) AcademyGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // 2. Expandable In-Book Search
    if (showInBookSearch) {
        item(key = "ql_reader_search_${book.lessonId}") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    OutlinedTextField(
                        value = inBookQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        placeholder = { Text(QuranLearningBookStrings.searchInBookPlaceholder(language)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (inBookQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ql_book_search_input")
                    )
                    if (inBookQuery.isNotBlank()) {
                        if (searchHits.isEmpty()) {
                            Text(
                                text = QuranLearningBookStrings.noBookSearchResults(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            searchHits.take(8).forEach { hit ->
                                Surface(
                                    onClick = { onSelectPage(hit.pageNumber) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ql_book_search_hit_${hit.pageNumber}")
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "${QuranLearningBookStrings.pageOf(language, hit.pageNumber, totalPages)} — ${hit.pageTitle}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = hit.snippet,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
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

    // 3. Main Page Content Card
    item(key = "ql_reader_content_${book.lessonId}_${activePage.pageNumber}") {
        val pageBody = activePage.contentFor(language)
        val isUrduBody = language == AppLanguage.URDU || com.example.ui.theme.containsUrduScript(pageBody)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ql_book_page_content")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = activePage.title.get(language),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (20f * textScale).sp,
                        lineHeight = (29f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("ql_book_page_title")
                )
                HorizontalDivider(color = AcademyGold.copy(alpha = 0.45f))
                Text(
                    text = pageBody,
                    style = if (isUrduBody && language == AppLanguage.URDU) {
                        com.example.ui.theme.urduTextStyle(
                            base = MaterialTheme.typography.bodyLarge,
                            fontSizeSp = 15.5f * textScale,
                            lineHeightMultiplier = 2.15f,
                            forceRtl = true
                        )
                    } else {
                        MaterialTheme.typography.bodyLarge.copy(
                            fontSize = (15.5f * textScale).sp,
                            lineHeight = when (language) {
                                AppLanguage.ARABIC -> (30f * textScale).sp
                                else -> (25f * textScale).sp
                            }
                        )
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ql_book_page_body")
                )
            }
        }
    }

    // 4. Key Takeaways Card
    val keyLessons = activePage.keyLessons.get(language)
    if (keyLessons.isNotEmpty()) {
        item(key = "ql_reader_takeaways_${book.lessonId}_${activePage.pageNumber}") {
            LearningBookSectionCard(
                title = QuranLearningBookStrings.keyLessonsTitle(language),
                icon = Icons.Default.Lightbulb,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                modifier = Modifier.testTag("ql_book_key_lessons_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    keyLessons.forEach { bullet ->
                        Text(
                            text = "◆ $bullet",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (14f * textScale).sp,
                                lineHeight = (22f * textScale).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    // 5. Practical Exercise Card
    val exerciseText = activePage.practicalExercise.get(language)
    if (exerciseText.isNotBlank()) {
        item(key = "ql_reader_exercise_${book.lessonId}_${activePage.pageNumber}") {
            LearningBookSectionCard(
                title = QuranLearningBookStrings.practicalExerciseTitle(language),
                icon = Icons.Default.AutoStories,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
                modifier = Modifier.testTag("ql_book_exercise_card")
            ) {
                Text(
                    text = exerciseText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (14f * textScale).sp,
                        lineHeight = (22f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    // 6. Reflection Prompt Card
    val reflectionText = activePage.reflectionPrompt.get(language)
    if (reflectionText.isNotBlank()) {
        item(key = "ql_reader_reflection_${book.lessonId}_${activePage.pageNumber}") {
            LearningBookSectionCard(
                title = QuranLearningBookStrings.reflectionPromptTitle(language),
                icon = Icons.Default.Psychology,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.34f),
                modifier = Modifier.testTag("ql_book_reflection_card")
            ) {
                Text(
                    text = reflectionText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (14f * textScale).sp,
                        lineHeight = (22f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    // 7. Verbatim Quran Citations (Resolved from QuranData)
    if (pageQuranCitations.isNotEmpty()) {
        item(key = "ql_reader_quran_${book.lessonId}_${activePage.pageNumber}") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pageQuranCitations.forEach { citation ->
                    LearningQuranCitationCard(citation = citation, language = language, textScale = textScale)
                }
            }
        }
    }

    // 8. Verified Prophetic Hadith Citations
    if (activePage.hadithReferences.isNotEmpty()) {
        item(key = "ql_reader_hadith_${book.lessonId}_${activePage.pageNumber}") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                activePage.hadithReferences.forEach { hadith ->
                    LearningHadithCitationCard(hadith = hadith, language = language, textScale = textScale)
                }
            }
        }
    }

    // 9. Verified References & Primary Source Links
    if (activePage.academicReferences.isNotEmpty() || activePage.sourceLinks.isNotEmpty()) {
        item(key = "ql_reader_refs_${book.lessonId}_${activePage.pageNumber}") {
            LearningBookSectionCard(
                title = QuranLearningBookStrings.referencesTitle(language),
                icon = Icons.Default.LibraryBooks,
                modifier = Modifier.testTag("ql_book_references_card")
            ) {
                Text(
                    text = QuranLearningBookStrings.externalLinkOfflineNotice(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activePage.academicReferences.forEachIndexed { idx, ref ->
                        val sub = buildString {
                            append(ref.publisherOrInstitution)
                            if (ref.chapterOrSection.isNotBlank()) append(" • ${ref.chapterOrSection}")
                            if (ref.accessNote.isNotBlank()) append("\n${ref.accessNote}")
                        }
                        com.example.ui.components.ClickableSourceLinkCard(
                            title = "${ref.title} — ${ref.author}",
                            subtitle = sub,
                            url = ref.url,
                            language = language,
                            testTagId = "ql_book_academic_ref_${activePage.pageNumber}_$idx"
                        )
                    }
                    activePage.sourceLinks.forEachIndexed { idx, src ->
                        com.example.ui.components.ClickableSourceLinkCard(
                            title = src.title,
                            subtitle = src.attribution,
                            url = src.url,
                            language = language,
                            testTagId = "ql_book_src_link_${activePage.pageNumber}_$idx"
                        )
                    }
                }
            }
        }
    }

    // 10. Full Bibliography & Scholarly Methodology Note on Page 20
    if (activePage.pageNumber == totalPages && book.coreBooksUsed.isNotEmpty()) {
        item(key = "ql_reader_bib_${book.lessonId}") {
            LearningBookSectionCard(
                title = QuranLearningBookStrings.bibliographyTitle(language),
                icon = Icons.Default.MenuBook,
                modifier = Modifier.testTag("ql_book_bibliography_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    book.coreBooksUsed.forEachIndexed { idx, ref ->
                        val sub = buildString {
                            append(ref.publisherOrInstitution)
                            if (ref.chapterOrSection.isNotBlank()) append(" • ${ref.chapterOrSection}")
                            if (ref.accessNote.isNotBlank()) append("\n${ref.accessNote}")
                        }
                        com.example.ui.components.ClickableSourceLinkCard(
                            title = "${ref.title} — ${ref.author}",
                            subtitle = sub,
                            url = ref.url,
                            language = language,
                            testTagId = "ql_book_bib_$idx"
                        )
                    }
                }
            }
        }
        val disclaimer = book.scholarlyDisclaimer.get(language)
        if (disclaimer.isNotBlank()) {
            item(key = "ql_reader_disclaimer_${book.lessonId}") {
                LearningBookSectionCard(
                    title = QuranLearningBookStrings.scholarlyAdvisoryTitle(language),
                    icon = Icons.Default.AccountBalance,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = disclaimer,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = (13f * textScale).sp,
                            lineHeight = (20f * textScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // 11. Related Lessons Navigation
    val relatedIds = (activePage.relatedLessonIds + book.relatedLessonIds).distinct()
    if (relatedIds.isNotEmpty()) {
        item(key = "ql_reader_related_${book.lessonId}_${activePage.pageNumber}") {
            LearningBookSectionCard(
                title = QuranLearningBookStrings.relatedLessonsTitle(language),
                icon = Icons.Default.AccountTree,
                modifier = Modifier.testTag("ql_book_related_card")
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    relatedIds.forEach { relId ->
                        val title = resolveRelatedTitle(relId) ?: relId
                        AssistChip(
                            onClick = { onOpenRelatedLesson(relId) },
                            label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("ql_book_related_$relId")
                        )
                    }
                }
            }
        }
    }

    // 12. Personal Study Notes (Offline)
    item(key = "ql_reader_notes_${book.lessonId}_${activePage.pageNumber}") {
        LearningBookSectionCard(
            title = QuranLearningBookStrings.pageNotesTitle(language, activePage.pageNumber),
            icon = Icons.Default.EditNote
        ) {
            OutlinedTextField(
                value = noteDraft,
                onValueChange = onNoteDraftChange,
                placeholder = { Text(QuranLearningBookStrings.pageNotePlaceholder(language)) },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ql_book_page_note_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (noteSaved) {
                    Text(
                        text = QuranLearningBookStrings.savedOffline(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Button(
                    onClick = onSaveNote,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_page_note_save_btn")
                ) {
                    Text(QuranLearningBookStrings.saveNote(language))
                }
            }
        }
    }

    // 13. Previous / Next Page Navigation Bar
    item(key = "ql_reader_pager_${book.lessonId}") {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.5f)),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentPageNum > 1) onSelectPage(currentPageNum - 1) },
                    enabled = currentPageNum > 1,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_prev_page_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(QuranLearningBookStrings.previousPage(language))
                }

                Text(
                    text = "$currentPageNum / $totalPages",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = { if (currentPageNum < totalPages) onSelectPage(currentPageNum + 1) },
                    enabled = currentPageNum < totalPages,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ql_book_next_page_btn")
                ) {
                    Text(QuranLearningBookStrings.nextPage(language))
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LearningBookTocDialog(
    book: LearningBookDocument,
    currentPageNum: Int,
    pagesReadSet: Set<Int>,
    pageBookmarksMap: Map<String, LearningPageBookmarkRecord>,
    language: AppLanguage,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val totalPages = book.pages.size.coerceAtLeast(1)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${QuranLearningBookStrings.tableOfContents(language)} ($totalPages)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .testTag("ql_book_toc_sheet")
            ) {
                items(book.pages, key = { it.pageNumber }) { pg ->
                    val isCurrent = pg.pageNumber == currentPageNum
                    val isRead = pagesReadSet.contains(pg.pageNumber)
                    val isSaved = pageBookmarksMap.containsKey("${book.lessonId}:${pg.pageNumber}")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectPage(pg.pageNumber)
                                onDismiss()
                            }
                            .testTag("ql_book_toc_page_${pg.pageNumber}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${pg.pageNumber}.",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pg.title.get(language),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isSaved) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = AcademyGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (isRead) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(QuranLearningBookStrings.closeAction(language))
            }
        }
    )
}

@Composable
private fun LearningBookSectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}

@Composable
private fun LearningQuranCitationCard(
    citation: LearningResolvedQuranCitation,
    language: AppLanguage,
    textScale: Float
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ql_book_quran_${citation.surahNumber}_${citation.startAyah}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = QuranLearningBookStrings.quranEvidenceTitle(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AcademyEmerald
                ) {
                    Text(
                        text = citation.referenceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (citation.arabicText.isNotBlank()) {
                Text(
                    text = citation.arabicText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = QuranNaskhFontFamily,
                        fontSize = (22f * textScale).sp,
                        lineHeight = (38f * textScale).sp
                    ),
                    textAlign = TextAlign.Right,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            val trans = citation.translationFor(language)
            if (trans.isNotBlank()) {
                Text(
                    text = trans,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (14f * textScale).sp,
                        lineHeight = (22f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            val ctx = citation.contextExplanation.get(language)
            if (ctx.isNotBlank()) {
                Text(
                    text = ctx,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (13f * textScale).sp,
                        lineHeight = (20f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LearningHadithCitationCard(
    hadith: LearningHadithCitation,
    language: AppLanguage,
    textScale: Float
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = QuranLearningBookStrings.hadithEvidenceTitle(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = hadith.grade,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = hadith.text.get(language),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (14.5f * textScale).sp,
                    lineHeight = (23f * textScale).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${hadith.collection} (${hadith.reference}) • ${hadith.narrator}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
