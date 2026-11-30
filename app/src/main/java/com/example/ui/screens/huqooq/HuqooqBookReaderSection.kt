package com.example.ui.screens.huqooq

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.huqooq.*
import com.example.data.model.AppLanguage

private val HuqooqGold = Color(0xFFD4AF37)
private val HuqooqEmerald = Color(0xFF0A4D38)

/**
 * Mode selector shown inside HuqooqLessonDetailScreen whenever a verified 20-page book exists.
 */
@Composable
fun HuqooqDetailModeToggle(
    isBookMode: Boolean,
    totalPages: Int,
    language: AppLanguage,
    onSelectBookMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, HuqooqGold.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hq_detail_mode_toggle")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(4.dp)
        ) {
            HuqooqModeSegmentPill(
                label = HuqooqBookStrings.bookModeTab(language, totalPages),
                selected = isBookMode,
                onClick = { onSelectBookMode(true) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hq_mode_tab_book_reader")
            )
            HuqooqModeSegmentPill(
                label = HuqooqBookStrings.overviewQuizTab(language),
                selected = !isBookMode,
                onClick = { onSelectBookMode(false) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hq_mode_tab_overview_quiz")
            )
        }
    }
}

@Composable
private fun HuqooqModeSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) HuqooqEmerald else Color.Transparent,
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
 * Honest notice card shown on topics whose 20-page four-language expansion is staged in book_manifest.json.
 */
@Composable
fun HuqooqStagedBookNoticeCard(
    language: AppLanguage,
    textScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, HuqooqGold.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hq_staged_book_notice_card")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = HuqooqBookStrings.stagedExpansionBadge(language),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = HuqooqBookStrings.stagedExpansionBadge(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = HuqooqBookStrings.stagedExpansionNotice(language),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (13f * textScale).sp,
                        lineHeight = (19f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Complete 20-page Huqooq-ul-Ibad educational book reader with page navigation,
 * progress %, Table of Contents & Jump-to-Page, in-book search, individual page bookmarks,
 * individual page notes, textScale support, highlighted key lessons & boundaries,
 * verbatim Quran/Hadith citations, verified references with access scope, and resume persistence.
 */
@Composable
fun HuqooqBookReaderContent(
    book: HuqooqBookDocument,
    pageProgress: HuqooqPageProgressEntity?,
    pageBookmarksMap: Map<String, HuqooqPageBookmarkEntity>,
    pageNotesMap: Map<String, HuqooqPageNoteEntity>,
    hadithCatalog: Map<String, HuqooqHadithCitation>,
    textScale: Float,
    language: AppLanguage,
    resolveQuranCitations: (List<HuqooqQuranRefSpec>) -> List<HuqooqQuranCitation>,
    resolveRelatedTitle: (String) -> String?,
    onRecordPageRead: (Int, Int) -> Unit,
    onTogglePageBookmark: (Int, String) -> Unit,
    onSavePageNote: (Int, String) -> Unit,
    onOpenRelatedTopic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPages = book.pages.size.coerceAtLeast(1)
    var currentPageNum by remember(book.topicId) {
        mutableIntStateOf((pageProgress?.lastReadPage ?: 1).coerceIn(1, totalPages))
    }
    var initializedFromResume by remember(book.topicId) { mutableStateOf(pageProgress != null) }
    LaunchedEffect(pageProgress?.lastReadPage, book.topicId) {
        if (!initializedFromResume && pageProgress != null) {
            currentPageNum = pageProgress.lastReadPage.coerceIn(1, totalPages)
            initializedFromResume = true
        }
    }

    LaunchedEffect(book.topicId, currentPageNum) {
        onRecordPageRead(currentPageNum, totalPages)
    }

    var showTocDialog by remember { mutableStateOf(false) }
    var showInBookSearch by remember { mutableStateOf(false) }
    var inBookQuery by remember(book.topicId) { mutableStateOf("") }

    val activePage = remember(book.topicId, currentPageNum) {
        book.pages.firstOrNull { it.pageNumber == currentPageNum } ?: book.pages.first()
    }
    val bookmarkKey = "${book.topicId}:${activePage.pageNumber}"
    val isPageBookmarked = pageBookmarksMap.containsKey(bookmarkKey)
    val existingPageNote = pageNotesMap[bookmarkKey]?.noteText.orEmpty()
    val pagesReadSet = pageProgress?.pagesReadSet() ?: setOf(currentPageNum)
    val progressPct = ((pagesReadSet.size.coerceIn(1, totalPages) * 100f) / totalPages).toInt()

    var noteDraft by remember(bookmarkKey, existingPageNote) { mutableStateOf(existingPageNote) }
    var noteSaved by remember(bookmarkKey) { mutableStateOf(false) }

    val pageQuranCitations = remember(activePage.topicId, activePage.pageNumber) {
        resolveQuranCitations(activePage.quranReferences)
    }
    val pageHadiths = remember(activePage.topicId, activePage.pageNumber, hadithCatalog) {
        activePage.hadithReferences.mapNotNull { hadithCatalog[it] }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("hq_book_reader_list_${book.topicId}")
    ) {
        // 1. Reader Progress & Controls Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, HuqooqGold.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            color = HuqooqEmerald
                        ) {
                            Text(
                                text = HuqooqBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("hq_book_page_indicator")
                            )
                        }
                        Text(
                            text = HuqooqBookStrings.progressPercent(language, progressPct),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("hq_book_progress_percent")
                        )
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
                            onClick = { showTocDialog = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hq_book_toc_btn")
                        ) {
                            Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = HuqooqBookStrings.tableOfContents(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        OutlinedButton(
                            onClick = { showInBookSearch = !showInBookSearch },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hq_book_search_toggle_btn")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = HuqooqBookStrings.searchInBook(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                onTogglePageBookmark(activePage.pageNumber, activePage.title.get(language))
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hq_book_page_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = HuqooqBookStrings.bookmarkPage(language, isPageBookmarked),
                                tint = if (isPageBookmarked) HuqooqGold else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Expandable In-Book Search
        if (showInBookSearch) {
            item {
                val hits = remember(inBookQuery, language, book.topicId) {
                    HuqooqBookContentLoader.searchInBook(book, inBookQuery, language)
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        OutlinedTextField(
                            value = inBookQuery,
                            onValueChange = { inBookQuery = it },
                            singleLine = true,
                            placeholder = { Text(HuqooqBookStrings.searchInBookPlaceholder(language)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (inBookQuery.isNotEmpty()) {
                                    IconButton(onClick = { inBookQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hq_book_search_input")
                        )
                        if (inBookQuery.isNotBlank()) {
                            if (hits.isEmpty()) {
                                Text(
                                    text = HuqooqBookStrings.noBookSearchResults(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                hits.take(8).forEach { hit ->
                                    Surface(
                                        onClick = {
                                            currentPageNum = hit.pageNumber
                                            showInBookSearch = false
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("hq_book_search_hit_${hit.pageNumber}")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "${HuqooqBookStrings.pageOf(language, hit.pageNumber, totalPages)} — ${hit.pageTitle}",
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

        // 3. Main Educational Book Page Content (honors lessonTextScale)
        item {
            val pageBody = activePage.contentFor(language)
            val isUrduBody = language == AppLanguage.URDU || com.example.ui.theme.containsUrduScript(pageBody)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hq_book_page_content")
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
                        modifier = Modifier.testTag("hq_book_page_title")
                    )
                    HorizontalDivider(color = HuqooqGold.copy(alpha = 0.45f))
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
                            .testTag("hq_book_page_body")
                    )
                }
            }
        }

        // 4. Highlighted Key Lessons Box
        val lessonsList = activePage.keyLessons.get(language)
        if (lessonsList.isNotEmpty()) {
            item {
                HuqooqSectionCard(
                    title = HuqooqBookStrings.keyLessonsTitle(language),
                    icon = Icons.Default.Lightbulb,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                    modifier = Modifier.testTag("hq_book_key_lessons_card")
                ) {
                    HuqooqBulletList(lessonsList, "◆", textScale)
                }
            }
        }

        // 5. Duties & Ethical Boundaries Box
        val boundariesText = activePage.dutiesAndBoundaries.get(language)
        if (boundariesText.isNotBlank()) {
            item {
                HuqooqSectionCard(
                    title = HuqooqBookStrings.dutiesBoundariesTitle(language),
                    icon = Icons.Default.Balance,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.34f),
                    modifier = Modifier.testTag("hq_book_boundaries_card")
                ) {
                    Text(
                        text = boundariesText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (14f * textScale).sp,
                            lineHeight = (22f * textScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 6. Real-Life Practical Example Box
        val exampleText = activePage.practicalExample.get(language)
        if (exampleText.isNotBlank()) {
            item {
                HuqooqSectionCard(
                    title = HuqooqBookStrings.practicalExampleTitle(language),
                    icon = Icons.Default.AutoStories,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
                    modifier = Modifier.testTag("hq_book_practical_example_card")
                ) {
                    Text(
                        text = exampleText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (14f * textScale).sp,
                            lineHeight = (22f * textScale).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 7. Page-Specific Verbatim Quran & Authentic Hadith Citations
        if (pageQuranCitations.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pageQuranCitations.forEach { HuqooqQuranCitationCard(it, language, textScale) }
                }
            }
        }
        if (pageHadiths.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pageHadiths.forEach { HuqooqHadithCitationCard(it, language, textScale) }
                }
            }
        }

        // 8. Verified Islamic & Academic References (with transparent access-scope note)
        if (activePage.academicReferences.isNotEmpty() || activePage.sourceLinks.isNotEmpty()) {
            item {
                HuqooqSectionCard(
                    title = HuqooqBookStrings.referencesTitle(language),
                    icon = Icons.Default.LibraryBooks,
                    modifier = Modifier.testTag("hq_book_references_card")
                ) {
                    Text(
                        text = HuqooqBookStrings.externalLinkOfflineNotice(language),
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
                                testTagId = "hq_book_academic_ref_${activePage.pageNumber}_$idx"
                            )
                        }
                        activePage.sourceLinks.forEachIndexed { idx, src ->
                            com.example.ui.components.ClickableSourceLinkCard(
                                title = src.title,
                                subtitle = src.attribution,
                                url = src.url,
                                language = language,
                                testTagId = "hq_book_src_link_${activePage.pageNumber}_$idx"
                            )
                        }
                    }
                }
            }
        }

        // 9. Complete Book Bibliography + Scholarly Advisory on Page 20
        if (activePage.pageNumber == totalPages && book.coreBooksUsed.isNotEmpty()) {
            item {
                HuqooqSectionCard(
                    title = HuqooqBookStrings.bibliographyTitle(language),
                    icon = Icons.Default.MenuBook,
                    modifier = Modifier.testTag("hq_book_bibliography_card")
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
                                testTagId = "hq_book_bib_$idx"
                            )
                        }
                    }
                }
            }
            val disclaimer = book.scholarlyDisclaimer.get(language)
            if (disclaimer.isNotBlank()) {
                item {
                    HuqooqSectionCard(
                        title = HuqooqBookStrings.scholarlyAdvisoryTitle(language),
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

        // 10. Related Topics
        val relatedIds = (activePage.relatedTopicIds + book.relatedTopicIds).distinct()
        if (relatedIds.isNotEmpty()) {
            item {
                HuqooqSectionCard(
                    title = HuqooqBookStrings.relatedTopicsTitle(language),
                    icon = Icons.Default.AccountTree,
                    modifier = Modifier.testTag("hq_book_related_topics_card")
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
                                onClick = { onOpenRelatedTopic(relId) },
                                label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = {
                                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("hq_book_related_topic_$relId")
                            )
                        }
                    }
                }
            }
        }

        // 11. Personal Reflection Notes for This Page (Offline Room Persistence)
        item {
            HuqooqSectionCard(
                title = HuqooqBookStrings.pageNotesTitle(language, activePage.pageNumber),
                icon = Icons.Default.EditNote
            ) {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = {
                        noteDraft = it
                        noteSaved = false
                    },
                    placeholder = { Text(HuqooqBookStrings.pageNotePlaceholder(language)) },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hq_book_page_note_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (noteSaved) {
                        Text(
                            text = HuqooqBookStrings.savedOffline(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Button(
                        onClick = {
                            onSavePageNote(activePage.pageNumber, noteDraft)
                            noteSaved = true
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_page_note_save_btn")
                    ) {
                        Text(HuqooqBookStrings.saveNote(language))
                    }
                }
            }
        }

        // 12. Previous Page / Next Page Navigation Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, HuqooqGold.copy(alpha = 0.5f)),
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
                        onClick = { if (currentPageNum > 1) currentPageNum -= 1 },
                        enabled = currentPageNum > 1,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_prev_page_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(HuqooqBookStrings.previousPage(language))
                    }

                    Text(
                        text = "$currentPageNum / $totalPages",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Button(
                        onClick = { if (currentPageNum < totalPages) currentPageNum += 1 },
                        enabled = currentPageNum < totalPages,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("hq_book_next_page_btn")
                    ) {
                        Text(HuqooqBookStrings.nextPage(language))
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

    // Table of Contents & Jump-to-Page Dialog
    if (showTocDialog) {
        AlertDialog(
            onDismissRequest = { showTocDialog = false },
            title = {
                Text(
                    text = "${HuqooqBookStrings.tableOfContents(language)} ($totalPages)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .testTag("hq_book_toc_sheet")
                ) {
                    items(book.pages, key = { it.pageNumber }) { pg ->
                        val isCurrent = pg.pageNumber == currentPageNum
                        val isRead = pagesReadSet.contains(pg.pageNumber)
                        val isSaved = pageBookmarksMap.containsKey("${book.topicId}:${pg.pageNumber}")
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
                                    currentPageNum = pg.pageNumber
                                    showTocDialog = false
                                }
                                .testTag("hq_book_toc_page_${pg.pageNumber}")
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
                                        tint = HuqooqGold,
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
                TextButton(onClick = { showTocDialog = false }) {
                    Text(HuqooqBookStrings.closeAction(language))
                }
            }
        )
    }
}
