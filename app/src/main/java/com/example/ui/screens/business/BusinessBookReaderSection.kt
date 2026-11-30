package com.example.ui.screens.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.data.business.*
import com.example.data.model.AppLanguage

private val AcademyGold = Color(0xFFD4AF37)
private val AcademyEmerald = Color(0xFF0A4D38)

/**
 * Mode selector shown inside every Business Academy detail screen when a verified 20-page book exists.
 */
@Composable
fun BusinessDetailModeToggle(
    isBookMode: Boolean,
    totalPages: Int,
    language: AppLanguage,
    onSelectBookMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("business_detail_mode_toggle")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(4.dp)
        ) {
            ModeSegmentPill(
                label = BusinessBookStrings.bookModeTab(language, totalPages),
                selected = isBookMode,
                onClick = { onSelectBookMode(true) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_tab_book_reader")
            )
            ModeSegmentPill(
                label = BusinessBookStrings.overviewQuizTab(language),
                selected = !isBookMode,
                onClick = { onSelectBookMode(false) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_tab_overview_quiz")
            )
        }
    }
}

@Composable
private fun ModeSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AcademyEmerald else Color.Transparent,
        modifier = modifier.defaultMinSize(minHeight = 44.dp)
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
 * Honest notice card for items whose 20-page university expansion is still staged in book_manifest.json.
 * Never claims an incomplete item is a completed 20-page book.
 */
@Composable
fun BusinessStagedBookNoticeCard(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("staged_book_notice_card")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = BusinessBookStrings.stagedExpansionBadge(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = BusinessBookStrings.stagedExpansionNotice(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Complete 20-page university-level book reader with page navigation, progress %,
 * Table of Contents & Jump-to-Page, in-book search, individual page bookmarks,
 * individual page notes, highlighted key concepts, academic & Shariah references,
 * related topics, and resume-from-last-read persistence.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessBookReaderContent(
    book: BusinessBookDocument,
    pageProgress: BusinessPageProgressEntity?,
    pageBookmarksMap: Map<String, BusinessPageBookmarkEntity>,
    pageNotesMap: Map<String, BusinessPageNoteEntity>,
    hadithCatalog: Map<String, BusinessHadithCitation>,
    language: AppLanguage,
    resolveQuranCitations: (List<BusinessQuranRefSpec>) -> List<BusinessQuranCitation>,
    resolveRelatedTitle: (String) -> String?,
    onRecordPageRead: (Int, Int) -> Unit,
    onTogglePageBookmark: (Int, String) -> Unit,
    onSavePageNote: (Int, String) -> Unit,
    onOpenRelatedItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPages = book.pages.size.coerceAtLeast(1)
    var currentPageNum by remember(book.itemId) {
        mutableIntStateOf((pageProgress?.lastReadPage ?: 1).coerceIn(1, totalPages))
    }
    var initializedFromResume by remember(book.itemId) { mutableStateOf(pageProgress != null) }
    LaunchedEffect(pageProgress?.lastReadPage, book.itemId) {
        if (!initializedFromResume && pageProgress != null) {
            currentPageNum = pageProgress.lastReadPage.coerceIn(1, totalPages)
            initializedFromResume = true
        }
    }

    LaunchedEffect(book.itemId, currentPageNum) {
        onRecordPageRead(currentPageNum, totalPages)
    }

    var showTocDialog by remember { mutableStateOf(false) }
    var showInBookSearch by remember { mutableStateOf(false) }
    var inBookQuery by remember(book.itemId) { mutableStateOf("") }

    val activePage = remember(book.itemId, currentPageNum) {
        book.pages.firstOrNull { it.pageNumber == currentPageNum } ?: book.pages.first()
    }
    val bookmarkKey = "${book.itemId}:${activePage.pageNumber}"
    val isPageBookmarked = pageBookmarksMap.containsKey(bookmarkKey)
    val existingPageNote = pageNotesMap[bookmarkKey]?.noteText.orEmpty()
    val pagesReadSet = pageProgress?.pagesReadSet() ?: setOf(currentPageNum)
    val progressPct = ((pagesReadSet.size.coerceIn(1, totalPages) * 100f) / totalPages).toInt()

    var noteDraft by remember(bookmarkKey, existingPageNote) { mutableStateOf(existingPageNote) }
    var noteSaved by remember(bookmarkKey) { mutableStateOf(false) }

    val pageQuranCitations = remember(activePage.itemId, activePage.pageNumber) {
        resolveQuranCitations(activePage.quranReferences)
    }
    val pageHadiths = remember(activePage.itemId, activePage.pageNumber, hadithCatalog) {
        activePage.hadithReferences.mapNotNull { hadithCatalog[it] }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("book_reader_list_${book.itemId}")
    ) {
        // 1. Reader Progress & Controls Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AcademyGold.copy(alpha = 0.5f)),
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
                            color = AcademyEmerald
                        ) {
                            Text(
                                text = BusinessBookStrings.pageOf(language, activePage.pageNumber, totalPages),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("book_page_indicator")
                            )
                        }
                        Text(
                            text = BusinessBookStrings.progressPercent(language, progressPct),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("book_progress_percent")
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
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("book_toc_btn")
                        ) {
                            Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = BusinessBookStrings.tableOfContents(language),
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
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("book_search_toggle_btn")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = BusinessBookStrings.searchInBook(language),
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
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("book_page_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = BusinessBookStrings.bookmarkPage(language, isPageBookmarked),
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
            item {
                val hits = remember(inBookQuery, language, book.itemId) {
                    BusinessBookContentLoader.searchInBook(book, inBookQuery, language)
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
                            placeholder = { Text(BusinessBookStrings.searchInBookPlaceholder(language)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (inBookQuery.isNotEmpty()) {
                                    IconButton(onClick = { inBookQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("book_search_input")
                        )
                        if (inBookQuery.isNotBlank()) {
                            if (hits.isEmpty()) {
                                Text(
                                    text = BusinessBookStrings.noBookSearchResults(language),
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
                                            .testTag("book_search_hit_${hit.pageNumber}")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "${BusinessBookStrings.pageOf(language, hit.pageNumber, totalPages)} — ${hit.pageTitle}",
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

        // 3. Main Book Page Content
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_page_content")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = activePage.title.get(language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("book_page_title")
                    )
                    HorizontalDivider(color = AcademyGold.copy(alpha = 0.45f))
                    Text(
                        text = activePage.contentFor(language),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = when (language) {
                                AppLanguage.URDU, AppLanguage.ARABIC -> 30.sp
                                else -> 25.sp
                            }
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("book_page_body")
                    )
                }
            }
        }

        // 4. Highlighted Key Concepts Box
        val concepts = activePage.keyConcepts.get(language)
        if (concepts.isNotEmpty()) {
            item {
                BusinessSectionCard(
                    title = BusinessBookStrings.keyConceptsTitle(language),
                    icon = Icons.Default.Lightbulb,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.testTag("book_key_concepts_card")
                ) {
                    BulletListSection(concepts, "◆")
                }
            }
        }

        // 5. Global Practical Application Box
        val exampleText = activePage.practicalExample.get(language)
        if (exampleText.isNotBlank()) {
            item {
                BusinessSectionCard(
                    title = BusinessBookStrings.practicalExampleTitle(language),
                    icon = Icons.Default.Public,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
                    modifier = Modifier.testTag("book_practical_example_card")
                ) {
                    Text(
                        text = exampleText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 6. Page-Specific Verbatim Quran & Authentic Hadith Citations
        if (pageQuranCitations.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pageQuranCitations.forEach { QuranCitationCard(it, language) }
                }
            }
        }
        if (pageHadiths.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pageHadiths.forEach { HadithCitationCard(it, language) }
                }
            }
        }

        // 7. Verified International Academic References
        if (activePage.academicSources.isNotEmpty() || activePage.references.isNotEmpty()) {
            item {
                BusinessSectionCard(
                    title = BusinessBookStrings.referencesTitle(language),
                    icon = Icons.Default.LibraryBooks,
                    modifier = Modifier.testTag("book_references_card")
                ) {
                    Text(
                        text = BusinessBookStrings.externalLinkOfflineNotice(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activePage.academicSources.forEachIndexed { idx, src ->
                            com.example.ui.components.ClickableSourceLinkCard(
                                title = "${src.title} — ${src.author}",
                                subtitle = "${src.publisherOrInstitution} • ${src.chapterOrStandard}",
                                url = src.url,
                                language = language,
                                testTagId = "book_academic_src_${activePage.pageNumber}_$idx"
                            )
                        }
                        activePage.references.forEachIndexed { idx, ref ->
                            com.example.ui.components.ClickableSourceLinkCard(
                                title = ref.title,
                                subtitle = ref.attribution,
                                url = ref.url,
                                language = language,
                                badgeText = ref.category.label(language),
                                testTagId = "book_ref_${activePage.pageNumber}_$idx"
                            )
                        }
                    }
                }
            }
        }

        // 8. Related Lessons & Topics
        val relatedIds = (activePage.relatedTopics + book.relatedItemIds).distinct()
        if (relatedIds.isNotEmpty()) {
            item {
                BusinessSectionCard(
                    title = BusinessBookStrings.relatedTopicsTitle(language),
                    icon = Icons.Default.AutoStories,
                    modifier = Modifier.testTag("book_related_topics_card")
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
                                onClick = { onOpenRelatedItem(relId) },
                                label = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = {
                                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.testTag("book_related_item_$relId")
                            )
                        }
                    }
                }
            }
        }

        // 9. Personal Notes for This Page (Offline Room Persistence)
        item {
            BusinessSectionCard(
                title = BusinessBookStrings.pageNotesTitle(language, activePage.pageNumber),
                icon = Icons.Default.EditNote
            ) {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = {
                        noteDraft = it
                        noteSaved = false
                    },
                    placeholder = { Text(BusinessBookStrings.pageNotePlaceholder(language)) },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_page_note_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (noteSaved) {
                        Text(
                            text = BusinessBookStrings.savedOffline(language),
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
                            .testTag("book_page_note_save_btn")
                    ) {
                        Text(BusinessBookStrings.saveNote(language))
                    }
                }
            }
        }

        // 10. Previous Page / Next Page Navigation Bar
        item {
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
                        onClick = { if (currentPageNum > 1) currentPageNum -= 1 },
                        enabled = currentPageNum > 1,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("book_prev_page_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(BusinessBookStrings.previousPage(language))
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
                            .testTag("book_next_page_btn")
                    ) {
                        Text(BusinessBookStrings.nextPage(language))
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
                    text = "${BusinessBookStrings.tableOfContents(language)} ($totalPages)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .testTag("book_toc_sheet")
                ) {
                    items(book.pages, key = { it.pageNumber }) { pg ->
                        val isCurrent = pg.pageNumber == currentPageNum
                        val isRead = pagesReadSet.contains(pg.pageNumber)
                        val isSaved = pageBookmarksMap.containsKey("${book.itemId}:${pg.pageNumber}")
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
                                .testTag("book_toc_page_${pg.pageNumber}")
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
                TextButton(onClick = { showTocDialog = false }) {
                    Text(BusinessBookStrings.closeAction(language))
                }
            }
        )
    }
}
