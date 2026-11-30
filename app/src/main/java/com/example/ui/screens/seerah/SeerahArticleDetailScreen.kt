package com.example.ui.screens.seerah

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.seerah.SeerahArticle
import com.example.data.seerah.SeerahCitation
import com.example.data.seerah.SeerahDeepContentLoader
import com.example.data.seerah.SeerahDeepLesson
import com.example.data.seerah.SeerahRepository
import com.example.data.seerah.SourceCredibilityTier
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.NoorTopBar
import com.example.ui.screens.MoreFeaturesVisualThemeResolver
import com.example.ui.theme.QuranNaskhFontFamily
import kotlinx.coroutines.launch

@Composable
fun SeerahArticleDetailScreen(
    article: SeerahArticle,
    language: AppLanguage,
    isRead: Boolean,
    isBookmarked: Boolean,
    readerTextScale: Float = 1.0f,
    onChangeTextScale: (Float) -> Unit = {},
    onToggleRead: () -> Unit,
    onToggleBookmark: () -> Unit,
    onNavigateToArticle: (String) -> Unit,
    onBack: () -> Unit,
    onOpenReferenceBook: (String) -> Unit = {}
) {
    val textScale = readerTextScale
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val prevArticle = remember(article.id) { SeerahRepository.previousArticle(article.id) }
    val nextArticle = remember(article.id) { SeerahRepository.nextArticle(article.id) }
    val attachedBooks = remember(article.era) { SeerahRepository.getBooksForEra(article.era) }

    val tier1Citations = remember(article.id) {
        article.citations.filter { it.tier == SourceCredibilityTier.TIER_1_QURAN_HADITH }
    }
    val secondaryCitations = remember(article.id) {
        article.citations.filter { it.tier != SourceCredibilityTier.TIER_1_QURAN_HADITH }
    }

    var deepLesson by remember(article.id) { mutableStateOf<SeerahDeepLesson?>(null) }
    var isLoadingDeep by remember(article.id) { mutableStateOf(true) }
    var showTocSheet by remember { mutableStateOf(false) }

    LaunchedEffect(article.id) {
        isLoadingDeep = true
        listState.scrollToItem(0)
        deepLesson = SeerahDeepContentLoader.loadLesson(context, article.id)
        isLoadingDeep = false
    }

    val loadedDeep = deepLesson
    if (showTocSheet && loadedDeep != null) {
        // Item indices before deep sections:
        // 0 = Hero Title Card
        // 1 = Reader Toolbar Card
        // 2 = Chronology Card
        // 3 = Methodology Note Card (if non-blank)
        val deepSectionStartIndex = if (loadedDeep.methodologyFor(language).isNotBlank()) 4 else 3
        SeerahTocBottomSheet(
            sections = loadedDeep.sections,
            language = language,
            onSelectSection = { sectionOffset ->
                showTocSheet = false
                coroutineScope.launch {
                    listState.animateScrollToItem(deepSectionStartIndex + sectionOffset)
                }
            },
            onDismiss = { showTocSheet = false }
        )
    }

    Scaffold(
        topBar = {
            NoorTopBar(
                title = "${article.orderIndex}. ${article.era.title(language)}",
                language = language,
                onBackClick = onBack,
                actions = {
                    IconButton(
                        onClick = onToggleRead,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seerah_detail_read_btn")
                    ) {
                        Icon(
                            imageVector = if (isRead) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = AppLocalization.get("seerah_mark_read", language),
                            tint = if (isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seerah_detail_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = AppLocalization.get("seerah_bookmark_action", language),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val seerahArtworkRes = MoreFeaturesVisualThemeResolver.resolveSeerahArtwork(
                                "${article.era.id} ${article.title[AppLanguage.ENGLISH].orEmpty()}"
                            )
                            val isRtlLang = language == AppLanguage.URDU || language == AppLanguage.ARABIC
                            val cardSections = buildList {
                                val chron = article.textFor(article.approxChronology, language)
                                if (chron.isNotBlank()) {
                                    add(
                                        com.example.ui.components.ShareCardSection(
                                            label = AppLocalization.get("seerah_sec_chronology", language),
                                            body = chron,
                                            isRtl = isRtlLang
                                        )
                                    )
                                }
                                val ov = article.textFor(article.overview, language)
                                if (ov.isNotBlank()) {
                                    add(
                                        com.example.ui.components.ShareCardSection(
                                            label = AppLocalization.get("seerah_sec_overview", language),
                                            body = ov,
                                            isRtl = isRtlLang
                                        )
                                    )
                                }
                                val ctxPeople = article.textFor(article.contextPeoplePlaces, language)
                                if (ctxPeople.isNotBlank()) {
                                    add(
                                        com.example.ui.components.ShareCardSection(
                                            label = AppLocalization.get("seerah_sec_context", language),
                                            body = ctxPeople,
                                            isRtl = isRtlLang
                                        )
                                    )
                                }
                            }
                            com.example.ui.components.VisualCardShareEngine.shareVisualCard(
                                context = context,
                                spec = com.example.ui.components.ShareCardSpec(
                                    artworkRes = seerahArtworkRes,
                                    badgeText = "${article.era.orderNumber}. ${article.era.title(language)}",
                                    title = article.textFor(article.title, language),
                                    sections = cardSections,
                                    footerAppName = AppLocalization.get("app_name", language),
                                    language = language
                                ),
                                chooserTitle = AppLocalization.get("seerah_share_title", language)
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seerah_detail_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = AppLocalization.get("seerah_share_title", language)
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    OutlinedButton(
                        onClick = { prevArticle?.let { onNavigateToArticle(it.id) } },
                        enabled = prevArticle != null,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("seerah_prev_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppLocalization.get("seerah_prev_article", language))
                    }
                    Button(
                        onClick = { nextArticle?.let { onNavigateToArticle(it.id) } },
                        enabled = nextArticle != null,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("seerah_next_btn")
                    ) {
                        Text(AppLocalization.get("seerah_next_article", language))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("seerah_detail_lazy_reader")
        ) {
            // Item 0: Title & Era Badge (3D Hero Artwork)
            item(key = "hero_${article.id}") {
                val seerahArtworkRes = remember(article.id) {
                    MoreFeaturesVisualThemeResolver.resolveSeerahArtwork(
                        "${article.era.id} ${article.title[AppLanguage.ENGLISH].orEmpty()}"
                    )
                }
                Feature3DScrimCard(
                    artworkRes = seerahArtworkRes,
                    contentDescription = article.textFor(article.title, language),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seerah_detail_title")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Feature3DGoldBorder.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "${article.era.orderNumber}. ${article.era.title(language)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Feature3DGoldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = article.textFor(article.title, language),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Item 1: Long-Form Reader Toolbar (TOC + A-/A+ + Page & Reading Time Metadata)
            if (loadedDeep != null) {
                item(key = "toolbar_${article.id}") {
                    SeerahReaderToolbarCard(
                        deepLesson = loadedDeep,
                        language = language,
                        textScale = textScale,
                        onChangeTextScale = onChangeTextScale,
                        onOpenToc = { showTocSheet = true }
                    )
                }
            }

            // Item 2: Approximate Chronology & Date Note
            item(key = "chronology_${article.id}") {
                ReaderSectionCard(
                    title = AppLocalization.get("seerah_sec_chronology", language),
                    body = article.textFor(article.approxChronology, language),
                    textScale = textScale,
                    language = language,
                    testTag = "seerah_detail_chronology"
                )
            }

            if (isLoadingDeep) {
                item(key = "loading_${article.id}") {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = seerahBooksLoc(
                                language,
                                "Loading complete researched chapter...",
                                "مکمل تحقیقی باب لوڈ ہو رہا ہے...",
                                "جارٍ تحميل الفصل البحثي الكامل...",
                                "पूर्ण शोध अध्याय लोड हो रहा है..."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (loadedDeep != null) {
                // Item 3 (optional): Methodology Note
                val methodology = loadedDeep.methodologyFor(language)
                if (methodology.isNotBlank()) {
                    item(key = "methodology_${article.id}") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seerah_detail_methodology")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = seerahBooksLoc(
                                        language,
                                        "Research Sources & Authenticity Standard",
                                        "تحقیقی ماخذ اور استناد کا معیار",
                                        "منهج البحث وموثوقية المصادر",
                                        "शोध स्रोत और प्रामाणिकता मानक"
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = methodology,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = (14f * textScale).sp,
                                        lineHeight = (22f * textScale).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Items 4+: All 14 Deep Researched Book Chapter Sections
                items(
                    items = loadedDeep.sections,
                    key = { "${article.id}_sec_${it.id}" }
                ) { section ->
                    SeerahDeepSectionCard(
                        section = section,
                        language = language,
                        textScale = textScale
                    )
                }

                // Further Reading from Chapter JSON
                if (loadedDeep.furtherReading.isNotEmpty()) {
                    item(key = "further_reading_${article.id}") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.50f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seerah_detail_further_reading")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = seerahBooksLoc(
                                        language,
                                        "Verified Further Reading & Primary Catalogues",
                                        "مزید مطالعہ کے لیے مستند کتب اور ڈیجیٹل مآخذ",
                                        "مراجع موثقة للاستزادة والتوسع",
                                        "आगे के अध्ययन के लिए प्रामाणिक ग्रंथ"
                                    ),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                loadedDeep.furtherReading.forEach { ref ->
                                    SeerahInlineReferenceRow(reference = ref, language = language)
                                }
                            }
                        }
                    }
                }
            } else if (!isLoadingDeep) {
                // Graceful fallback if deep asset is unavailable
                item(key = "fallback_overview_${article.id}") {
                    ReaderSectionCard(
                        title = AppLocalization.get("seerah_sec_overview", language),
                        body = article.textFor(article.overview, language),
                        textScale = textScale,
                        language = language,
                        testTag = "seerah_detail_overview"
                    )
                }
                item(key = "fallback_context_${article.id}") {
                    ReaderSectionCard(
                        title = AppLocalization.get("seerah_sec_context", language),
                        body = article.textFor(article.contextPeoplePlaces, language),
                        textScale = textScale,
                        language = language,
                        testTag = "seerah_detail_context"
                    )
                }
                item(key = "fallback_diff_${article.id}") {
                    ReaderSectionCard(
                        title = AppLocalization.get("seerah_sec_differences", language),
                        body = article.textFor(article.historicalDifferences, language),
                        textScale = textScale,
                        language = language,
                        testTag = "seerah_detail_differences"
                    )
                }
                item(key = "fallback_lessons_${article.id}") {
                    ReaderSectionCard(
                        title = AppLocalization.get("seerah_sec_lessons", language),
                        body = article.textFor(article.lessonsToday, language),
                        highlight = true,
                        textScale = textScale,
                        language = language,
                        testTag = "seerah_detail_lessons"
                    )
                }
            }

            // Tier 1 Quran & Sahih Hadith Citations (Preserved)
            if (tier1Citations.isNotEmpty()) {
                item(key = "tier1_${article.id}") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("seerah_detail_tier1_citations")
                    ) {
                        Text(
                            text = AppLocalization.get("seerah_sec_tier1", language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        tier1Citations.forEach { citation ->
                            CitationCard(citation = citation, language = language, textScale = textScale)
                        }
                    }
                }
            }

            // Tier 2 / Tier 3 Historical Seerah Reports (Preserved)
            item(key = "tier23_${article.id}") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("seerah_detail_secondary_citations")
                ) {
                    Text(
                        text = AppLocalization.get("seerah_sec_tier2_3", language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (secondaryCitations.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = AppLocalization.get("seerah_tier1_sufficient_note", language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        secondaryCitations.forEach { citation ->
                            CitationCard(citation = citation, language = language, textScale = textScale)
                        }
                    }
                }
            }

            // Next Chronological Milestone (Preserved)
            item(key = "next_milestone_${article.id}") {
                ReaderSectionCard(
                    title = AppLocalization.get("seerah_sec_next_milestone", language),
                    body = article.textFor(article.nextMilestoneNote, language),
                    textScale = textScale,
                    language = language,
                    testTag = "seerah_detail_next_milestone"
                )
            }

            // Attached Authentic Seerah Reference Books (Preserved)
            if (attachedBooks.isNotEmpty()) {
                item(key = "attached_books_${article.id}") {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.55f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seerah_detail_attached_books")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = seerahBooksLoc(
                                        language,
                                        "Read in Detail from Authentic Seerah Books",
                                        "مستند کتبِ سیرت میں تفصیلی مطالعہ کریں",
                                        "اقرأ التفاصيل في كتب السيرة المعتمدة",
                                        "प्रामाणिक सीरत पुस्तकों में विस्तार से पढ़ें"
                                    ),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            attachedBooks.forEach { (book, matchedChapters) ->
                                val primaryRef = matchedChapters.firstOrNull()?.textFor(
                                    matchedChapters.first().volumeOrRef,
                                    language
                                ).orEmpty()
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable { onOpenReferenceBook(book.id) }
                                        .testTag("seerah_detail_book_${book.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = book.textFor(book.title, language),
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = book.textFor(book.author, language),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (primaryRef.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = primaryRef,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary Source Verification Links (Preserved)
            item(key = "links_${article.id}") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seerah_detail_links")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = AppLocalization.get("seerah_sec_verification", language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        article.referenceLinks.forEach { (label, url) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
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

@Composable
private fun ReaderSectionCard(
    title: String,
    body: String,
    highlight: Boolean = false,
    textScale: Float = 1.0f,
    language: AppLanguage = AppLanguage.ENGLISH,
    testTag: String
) {
    val isRtl = language == AppLanguage.URDU || language == AppLanguage.ARABIC
    val baseSp = if (isRtl) 16.5f else 15f
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlight) 0.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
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
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (baseSp * textScale).sp,
                    lineHeight = ((if (isRtl) 29f else 23f) * textScale).sp
                ),
                color = if (highlight) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CitationCard(
    citation: SeerahCitation,
    language: AppLanguage,
    textScale: Float = 1.0f
) {
    val isTier1 = citation.tier == SourceCredibilityTier.TIER_1_QURAN_HADITH
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTier1) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isTier1) 2.dp else 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isTier1) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                }
            ) {
                Text(
                    text = citation.tier.shortBadge(language),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isTier1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${citation.sourceName} • ${citation.referenceCode}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!citation.arabicQuote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = citation.arabicQuote,
                    fontFamily = QuranNaskhFontFamily,
                    fontSize = (20f * textScale).sp,
                    lineHeight = (34f * textScale).sp,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = citation.quoteTranslation[language] ?: citation.quoteTranslation[AppLanguage.ENGLISH].orEmpty(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (15f * textScale).sp,
                    lineHeight = (24f * textScale).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = citation.reliabilityNote[language] ?: citation.reliabilityNote[AppLanguage.ENGLISH].orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
