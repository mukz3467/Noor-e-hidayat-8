package com.example.ui.screens.prophets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.prophets.ProphetAcademyLoader
import com.example.data.prophets.ProphetAcademyStorage
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.NoorTopBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProphetBookReaderScreen(
    prophetId: String,
    language: AppLanguage,
    initialPage: Int = 1,
    onOpenSeerah: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val storageState by ProphetAcademyStorage.state.collectAsStateWithLifecycle()

    val book = remember(prophetId) { ProphetAcademyLoader.loadBook(context, prophetId) }
    var currentPageNum by remember(prophetId) { mutableIntStateOf(initialPage.coerceIn(1, 20)) }
    var showTocSheet by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(prophetId, currentPageNum) {
        ProphetAcademyStorage.init(context)
        ProphetAcademyStorage.recordPageRead(context, prophetId, currentPageNum)
        listState.scrollToItem(0)
    }

    BackHandler {
        if (showTocSheet) showTocSheet = false
        else if (showSearchBar) showSearchBar = false
        else onBack()
    }

    AppDirectionProvider(language = language) {
        if (book == null) {
            Scaffold(
                topBar = {
                    NoorTopBar(
                        title = ProphetAcademyStrings.academyTitle(language),
                        language = language,
                        onBackClick = onBack
                    )
                }
            ) { pad ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(pad).padding(24.dp)
                ) {
                    Text(
                        text = ProphetAcademyStrings.t(
                            language,
                            "Academy book content is unavailable for this entry.",
                            "اس نبی کی 20 صفحات کی کتاب دستیاب نہیں ہے۔",
                            "محتوى الكتاب غير متوفر لهذا المدخل.",
                            "इस प्रविष्टि के लिए 20-पृष्ठ पुस्तक उपलब्ध नहीं है।"
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            return@AppDirectionProvider
        }

        val totalPages = book.pages.size.coerceAtLeast(1)
        val safePageNum = currentPageNum.coerceIn(1, totalPages)
        val currentPage = book.pages.firstOrNull { it.pageNumber == safePageNum } ?: book.pages.first()
        val textScale = storageState.textScale
        val isPageBookmarked = storageState.isPageBookmarked(prophetId, safePageNum)
        val readSet = storageState.pagesReadByProphet[prophetId].orEmpty()
        var noteDraft by remember(prophetId, safePageNum, storageState.pageNotes) {
            mutableStateOf(storageState.noteFor(prophetId, safePageNum))
        }
        var noteSavedFeedback by remember(prophetId, safePageNum) { mutableStateOf(false) }

        val searchHits = remember(book, searchQuery, language) {
            if (searchQuery.trim().length >= 2) {
                ProphetAcademyLoader.searchInBook(book, searchQuery, language)
            } else {
                emptyList()
            }
        }

        Scaffold(
            topBar = {
                NoorTopBar(
                    title = book.name.get(language),
                    language = language,
                    onBackClick = onBack,
                    actions = {
                        IconButton(
                            onClick = { showSearchBar = !showSearchBar },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("prophets_book_search_btn")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search Book")
                        }
                        IconButton(
                            onClick = { ProphetAcademyStorage.adjustTextScale(context, -0.1f) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("prophets_book_font_dec")
                        ) {
                            Icon(Icons.Default.TextDecrease, contentDescription = "Decrease Text Size")
                        }
                        IconButton(
                            onClick = { ProphetAcademyStorage.adjustTextScale(context, 0.1f) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("prophets_book_font_inc")
                        ) {
                            Icon(Icons.Default.TextIncrease, contentDescription = "Increase Text Size")
                        }
                        IconButton(
                            onClick = { ProphetAcademyStorage.togglePageBookmark(context, prophetId, safePageNum) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("prophets_book_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark Page",
                                tint = if (isPageBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showTocSheet = true },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("prophets_book_toc_btn")
                        ) {
                            Icon(Icons.Default.FormatListBulleted, contentDescription = "Table of Contents")
                        }
                    }
                )
            },
            bottomBar = {
                Surface(tonalElevation = 4.dp, shadowElevation = 6.dp) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (safePageNum > 1) currentPageNum = safePageNum - 1 },
                            enabled = safePageNum > 1,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("prophets_book_prev_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(ProphetAcademyStrings.prevPage(language), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { if (safePageNum < totalPages) currentPageNum = safePageNum + 1 },
                            enabled = safePageNum < totalPages,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("prophets_book_next_btn")
                        ) {
                            Text(ProphetAcademyStrings.nextPage(language), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("prophets_book_reader_scroll")
            ) {
                if (showSearchBar) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    placeholder = { Text(ProphetAcademyStrings.searchHint(language)) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth().testTag("prophets_book_search_input")
                                )
                                searchHits.take(6).forEach { hit ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                currentPageNum = hit.pageNumber
                                                showSearchBar = false
                                            }
                                            .testTag("prophets_book_search_hit_${hit.pageNumber}")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "P.${hit.pageNumber} — ${hit.pageTitle}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = hit.snippet,
                                                style = MaterialTheme.typography.bodySmall,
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

                // Page Progress & Header Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ProphetAcademyStrings.pageIndicator(language, safePageNum, totalPages),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("prophets_book_page_indicator")
                                )
                                Text(
                                    text = "${readSet.size}/$totalPages • ${book.arabicName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            LinearProgressIndicator(
                                progress = { safePageNum.toFloat() / totalPages.toFloat() },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = currentPage.title.get(language),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (20f * textScale).sp,
                                    lineHeight = (27f * textScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("prophets_book_page_title")
                            )
                            if (currentPage.curriculumSection.isNotBlank()) {
                                Text(
                                    text = currentPage.curriculumSection,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Seerah Deep Link for Prophet Muhammad ﷺ
                if (book.hasSeerahDeepLink && onOpenSeerah != null) {
                    item {
                        Button(
                            onClick = onOpenSeerah,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("prophets_book_open_seerah_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(ProphetAcademyStrings.openSeerahBtn(language))
                        }
                    }
                }

                // Evidence Category A-E Badge
                item {
                    EvidenceCategoryBadgeCard(
                        category = currentPage.evidenceCategory,
                        note = currentPage.evidenceNote.get(language),
                        language = language,
                        textScale = textScale
                    )
                }

                // Main Substantive Body Paragraphs
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                        modifier = Modifier.fillMaxWidth().testTag("prophets_book_body_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            currentPage.contentFor(language)
                                .split("\n\n")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .forEach { paragraph ->
                                    Text(
                                        text = paragraph,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = (15.5f * textScale).sp,
                                            lineHeight = (25f * textScale).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                        }
                    }
                }

                // Verbatim Quranic Passages & Tafseer
                if (currentPage.quranPassages.isNotEmpty()) {
                    item {
                        QuranPassagesSectionCard(
                            prophetId = prophetId,
                            passages = currentPage.quranPassages,
                            language = language,
                            textScale = textScale
                        )
                    }
                }

                // Verified Hadith Entries
                if (currentPage.hadithEntries.isNotEmpty()) {
                    item {
                        HadithEntriesSectionCard(
                            entries = currentPage.hadithEntries,
                            language = language,
                            textScale = textScale
                        )
                    }
                }

                // Classical Tafseer Synthesis
                val tafsirText = currentPage.tafsirComparison.get(language)
                if (tafsirText.isNotBlank()) {
                    item {
                        ReaderSectionBox(title = ProphetAcademyStrings.tafsirTitle(language), testTag = "prophets_book_tafsir_section") {
                            Text(
                                text = tafsirText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (14.5f * textScale).sp,
                                    lineHeight = (22f * textScale).sp
                                )
                            )
                        }
                    }
                }

                // Authentic Duas
                if (currentPage.duas.isNotEmpty()) {
                    item {
                        DuasSectionCard(duas = currentPage.duas, language = language, textScale = textScale)
                    }
                }

                // Key Takeaways
                val takeaways = currentPage.keyTakeaways.get(language)
                if (takeaways.isNotEmpty()) {
                    item {
                        ReaderSectionBox(title = ProphetAcademyStrings.keyTakeawaysTitle(language)) {
                            takeaways.forEach { point ->
                                Text(
                                    text = "• $point",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = (14.5f * textScale).sp,
                                        lineHeight = (21f * textScale).sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Practical Reflection
                val reflection = currentPage.practicalReflection.get(language)
                if (reflection.isNotBlank()) {
                    item {
                        ReaderSectionBox(title = ProphetAcademyStrings.reflectionTitle(language)) {
                            Text(
                                text = reflection,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (14.5f * textScale).sp,
                                    lineHeight = (21f * textScale).sp
                                )
                            )
                        }
                    }
                }

                // Scholarly Q&A (Page 19 or any page containing Q&A)
                if (currentPage.qaItems.isNotEmpty()) {
                    item {
                        QaSectionCard(items = currentPage.qaItems, language = language, textScale = textScale)
                    }
                }

                // Mastery Assessment Quiz (Page 20)
                if (safePageNum == totalPages && book.assessmentQuiz.isNotEmpty()) {
                    item {
                        AcademyAssessmentQuizCard(
                            prophetId = prophetId,
                            quizItems = book.assessmentQuiz,
                            language = language,
                            alreadyPassed = storageState.academyQuizPassedIds.contains(prophetId),
                            onQuizPassed = { ProphetAcademyStorage.markAcademyQuizPassed(context, prophetId) }
                        )
                    }
                }

                // Historical Source Verification
                if (currentPage.historicalSources.isNotEmpty()) {
                    item {
                        HistoricalSourcesSectionCard(sources = currentPage.historicalSources, language = language)
                    }
                }

                // Personal Study Note Card
                item {
                    ReaderSectionBox(title = ProphetAcademyStrings.notesTitle(language)) {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = {
                                noteDraft = it
                                noteSavedFeedback = false
                            },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("prophets_book_note_input")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (noteSavedFeedback) {
                                    ProphetAcademyStrings.t(language, "Saved offline ✓", "محفوظ ہو گیا ✓", "تم الحفظ ✓", "सहेजा गया ✓")
                                } else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = {
                                    ProphetAcademyStorage.savePageNote(context, prophetId, safePageNum, noteDraft)
                                    noteSavedFeedback = true
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("prophets_book_note_save_btn")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ProphetAcademyStrings.t(language, "Save Note", "نوٹ محفوظ کریں", "حفظ الملاحظة", "नोट सहेजें"))
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        if (showTocSheet) {
            ModalBottomSheet(
                onDismissRequest = { showTocSheet = false },
                modifier = Modifier.testTag("prophets_book_toc_sheet")
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = ProphetAcademyStrings.tocTitle(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.heightIn(max = 420.dp).testTag("prophets_book_toc_list")
                    ) {
                        items(book.pages, key = { it.pageNumber }) { p ->
                            val isCur = p.pageNumber == safePageNum
                            val isDone = readSet.contains(p.pageNumber)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCur) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable {
                                        currentPageNum = p.pageNumber
                                        showTocSheet = false
                                        scope.launch { listState.scrollToItem(0) }
                                    }
                                    .testTag("prophets_book_toc_page_${p.pageNumber}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${p.pageNumber}. ${p.title.get(language)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isCur) FontWeight.Bold else FontWeight.Medium),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Cat. ${p.evidenceCategory.code} • ${p.curriculumSection}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isDone) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Read", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
