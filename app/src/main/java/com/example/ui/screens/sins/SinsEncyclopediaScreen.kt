package com.example.ui.screens.sins

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.sins.*
import com.example.localization.AppLocalization
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.NoorTopBar

@Composable
fun SinsEncyclopediaScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        SinsEncyclopediaRepository.init(context)
    }

    val allSummaries = remember { SinsEncyclopediaRepository.getAllSummaries(context) }
    val categoryCounts = remember { SinsEncyclopediaRepository.getCategoryCounts(context) }
    val summariesById = remember(allSummaries) { allSummaries.associateBy { it.id } }

    val bookmarkedIds by SinsPreferencesStore.bookmarkedIds.collectAsStateWithLifecycle()
    val recentIds by SinsPreferencesStore.recentIds.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSinId by rememberSaveable { mutableStateOf<String?>(null) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var browseCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var browseClassificationId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedCategory = selectedCategoryId?.let { SinCategory.fromId(it) }
    val browseCategory = browseCategoryId?.let { SinCategory.fromId(it) }
    val browseClassification = browseClassificationId?.let { SinClassification.fromId(it) }

    val navigateBackOneStep: () -> Unit = {
        when {
            selectedSinId != null -> selectedSinId = null
            selectedCategoryId != null -> selectedCategoryId = null
            selectedTab != 0 -> selectedTab = 0
            else -> onBack()
        }
    }

    BackHandler(enabled = selectedSinId != null || selectedCategoryId != null || selectedTab != 0) {
        navigateBackOneStep()
    }

    val topBarTitle = when {
        selectedSinId != null -> summariesById[selectedSinId]?.primaryName(language)
            ?: AppLocalization.get("sins_encyclopedia", language)
        selectedCategory != null -> selectedCategory.title(language)
        else -> AppLocalization.get("sins_encyclopedia", language)
    }

    AppDirectionProvider(language = language) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                NoorTopBar(
                    title = topBarTitle,
                    language = language,
                    onBackClick = navigateBackOneStep,
                    actions = {
                        if (selectedSinId == null && selectedCategory == null) {
                            IconButton(
                                onClick = { selectedTab = 1 },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sins_topbar_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = AppLocalization.get("sins_tab_browse", language)
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when {
                    selectedSinId != null -> {
                        val activeId = selectedSinId!!
                        SinDetailView(
                            sinId = activeId,
                            language = language,
                            isBookmarked = activeId in bookmarkedIds,
                            onToggleBookmark = { SinsPreferencesStore.toggleBookmark(context, activeId) },
                            onSelectRelatedSin = { nextId -> selectedSinId = nextId },
                            onBack = { selectedSinId = null }
                        )
                    }

                    selectedCategory != null -> {
                        CategoryDetailListView(
                            category = selectedCategory,
                            language = language,
                            bookmarkedIds = bookmarkedIds,
                            onToggleBookmark = { id -> SinsPreferencesStore.toggleBookmark(context, id) },
                            onOpenSin = { id -> selectedSinId = id }
                        )
                    }

                    else -> {
                        val tabs = listOf(
                            AppLocalization.get("sins_tab_categories", language),
                            AppLocalization.get("sins_tab_browse", language),
                            AppLocalization.get("sins_tab_repentance", language),
                            AppLocalization.get("sins_tab_saved", language)
                        )
                        ScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            edgePadding = 12.dp,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("sins_tab_row")
                        ) {
                            tabs.forEachIndexed { index, label ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("sins_tab_$index")
                                )
                            }
                        }

                        when (selectedTab) {
                            0 -> CategoriesOverviewTab(
                                language = language,
                                allSummaries = allSummaries,
                                categoryCounts = categoryCounts,
                                recentSummaries = recentIds.mapNotNull { summariesById[it] },
                                onSelectCategory = { cat -> selectedCategoryId = cat.id },
                                onOpenRepentance = { selectedTab = 2 },
                                onOpenSin = { id -> selectedSinId = id }
                            )

                            1 -> SearchAndBrowseTab(
                                language = language,
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                selectedCategory = browseCategory,
                                onSelectCategory = { cat -> browseCategoryId = cat?.id },
                                selectedClassification = browseClassification,
                                onSelectClassification = { cls -> browseClassificationId = cls?.id },
                                bookmarkedIds = bookmarkedIds,
                                onToggleBookmark = { id -> SinsPreferencesStore.toggleBookmark(context, id) },
                                onOpenSin = { id -> selectedSinId = id }
                            )

                            2 -> SinsRepentanceView(language = language)

                            3 -> SavedAndRecentTab(
                                language = language,
                                bookmarkedSummaries = bookmarkedIds.mapNotNull { summariesById[it] },
                                recentSummaries = recentIds.mapNotNull { summariesById[it] },
                                bookmarkedIds = bookmarkedIds,
                                onToggleBookmark = { id -> SinsPreferencesStore.toggleBookmark(context, id) },
                                onOpenSin = { id -> selectedSinId = id }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesOverviewTab(
    language: AppLanguage,
    allSummaries: List<SinSummary>,
    categoryCounts: Map<SinCategory, Int>,
    recentSummaries: List<SinSummary>,
    onSelectCategory: (SinCategory) -> Unit,
    onOpenRepentance: () -> Unit,
    onOpenSin: (String) -> Unit
) {
    val majorCount = remember(allSummaries) { allSummaries.count { it.classification == SinClassification.MAJOR } }
    val minorCount = remember(allSummaries) { allSummaries.count { it.classification == SinClassification.MINOR } }
    val disputedCount = remember(allSummaries) { allSummaries.count { it.classification == SinClassification.DISPUTED } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("sins_categories_list")
    ) {
        // Honest Scope & Verified Counts Header
        item(key = "scope_banner") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth().testTag("sins_scope_banner")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = AppLocalization.get("sins_scope_banner_title", language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "${allSummaries.size} ${AppLocalization.get("sins_verified_entries_label", language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = AppLocalization.get("sins_encyclopedia_subtitle", language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppLocalization.get("sins_scope_banner_body", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatMiniChip(
                            label = "${SinClassification.MAJOR.label(language)}: $majorCount",
                            container = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            content = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniChip(
                            label = "${SinClassification.MINOR.label(language)}: $minorCount",
                            container = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                            content = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (disputedCount > 0) {
                            StatMiniChip(
                                label = "${SinClassification.DISPUTED.label(language)}: $disputedCount",
                                container = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                content = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Quick-access Repentance & Reformation Card
        item(key = "repentance_quick_card") {
            Card(
                onClick = onOpenRepentance,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sins_repentance_quick_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = AppLocalization.get("sins_repentance_banner_title", language),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppLocalization.get("sins_repentance_banner_title", language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AppLocalization.get("sins_repentance_banner_sub", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Repentance Library",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Recently Viewed Horizontal Strip
        if (recentSummaries.isNotEmpty()) {
            item(key = "recent_strip") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = AppLocalization.get("sins_recently_viewed", language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentSummaries.take(8), key = { it.id }) { item ->
                            ElevatedAssistChip(
                                onClick = { onOpenSin(item.id) },
                                label = {
                                    Text(
                                        text = item.primaryName(language),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sins_recent_chip_${item.id}")
                            )
                        }
                    }
                }
            }
        }

        // All 12 Categories
        items(items = SinCategory.entries, key = { it.id }) { category ->
            val count = categoryCounts[category] ?: 0
            Card(
                onClick = { onSelectCategory(category) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sin_category_card_${category.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 72.dp)
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = sinCategoryIcon(category),
                                contentDescription = category.title(language),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${category.order}. ${category.title(language)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = category.subtitle(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        item(key = "cat_bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CategoryDetailListView(
    category: SinCategory,
    language: AppLanguage,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenSin: (String) -> Unit
) {
    val context = LocalContext.current
    var classFilter by rememberSaveable(category.id) { mutableStateOf<String?>(null) }
    val activeFilter = classFilter?.let { SinClassification.fromId(it) }

    val itemsList = remember(category.id, activeFilter) {
        SinsEncyclopediaRepository.searchAndFilter(
            context = context,
            query = "",
            categoryFilter = category,
            classificationFilter = activeFilter
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("sin_category_detail_list_${category.id}")
    ) {
        item(key = "cat_desc") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = category.subtitle(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${itemsList.size} ${AppLocalization.get("sins_entries_count_suffix", language)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item(key = "cat_filters") {
            ClassificationFilterRow(
                language = language,
                selected = activeFilter,
                onSelect = { cls -> classFilter = cls?.id }
            )
        }

        items(items = itemsList, key = { it.id }) { summary ->
            SinSummaryCard(
                summary = summary,
                language = language,
                isBookmarked = summary.id in bookmarkedIds,
                onClick = { onOpenSin(summary.id) },
                onToggleBookmark = { onToggleBookmark(summary.id) }
            )
        }

        item(key = "cat_detail_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SearchAndBrowseTab(
    language: AppLanguage,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedCategory: SinCategory?,
    onSelectCategory: (SinCategory?) -> Unit,
    selectedClassification: SinClassification?,
    onSelectClassification: (SinClassification?) -> Unit,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenSin: (String) -> Unit
) {
    val context = LocalContext.current
    val results = remember(query, selectedCategory, selectedClassification) {
        SinsEncyclopediaRepository.searchAndFilter(
            context = context,
            query = query,
            categoryFilter = selectedCategory,
            classificationFilter = selectedClassification
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = AppLocalization.get("sins_search_placeholder", language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sins_search_input")
            )

            ClassificationFilterRow(
                language = language,
                selected = selectedClassification,
                onSelect = onSelectClassification
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "cat_all") {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text(AppLocalization.get("sins_filter_all", language)) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("sins_cat_filter_all")
                    )
                }
                items(SinCategory.entries, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.title(language), maxLines = 1) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("sins_cat_filter_${cat.id}")
                    )
                }
            }

            Text(
                text = "${results.size} ${AppLocalization.get("sins_entries_count_suffix", language)}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (results.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(24.dp)
            ) {
                Text(
                    text = AppLocalization.get("sins_no_search_results", language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("sins_search_results_list")
            ) {
                items(items = results, key = { it.id }) { summary ->
                    SinSummaryCard(
                        summary = summary,
                        language = language,
                        isBookmarked = summary.id in bookmarkedIds,
                        onClick = { onOpenSin(summary.id) },
                        onToggleBookmark = { onToggleBookmark(summary.id) }
                    )
                }
                item(key = "browse_spacer") {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SavedAndRecentTab(
    language: AppLanguage,
    bookmarkedSummaries: List<SinSummary>,
    recentSummaries: List<SinSummary>,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onOpenSin: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("sins_saved_list")
    ) {
        item(key = "bookmarks_header") {
            Text(
                text = AppLocalization.get("sins_bookmarks_title", language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (bookmarkedSummaries.isEmpty()) {
            item(key = "bookmarks_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = AppLocalization.get("sins_bookmarks_empty", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(items = bookmarkedSummaries, key = { "bm_${it.id}" }) { summary ->
                SinSummaryCard(
                    summary = summary,
                    language = language,
                    isBookmarked = true,
                    onClick = { onOpenSin(summary.id) },
                    onToggleBookmark = { onToggleBookmark(summary.id) }
                )
            }
        }

        item(key = "recent_header") {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = AppLocalization.get("sins_recently_viewed", language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (recentSummaries.isEmpty()) {
            item(key = "recent_empty") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = AppLocalization.get("sins_recent_empty", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(items = recentSummaries, key = { "rec_${it.id}" }) { summary ->
                SinSummaryCard(
                    summary = summary,
                    language = language,
                    isBookmarked = summary.id in bookmarkedIds,
                    onClick = { onOpenSin(summary.id) },
                    onToggleBookmark = { onToggleBookmark(summary.id) }
                )
            }
        }

        item(key = "saved_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ClassificationFilterRow(
    language: AppLanguage,
    selected: SinClassification?,
    onSelect: (SinClassification?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "cls_all") {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(AppLocalization.get("sins_filter_all", language)) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sins_cls_filter_all")
            )
        }
        item(key = "cls_major") {
            FilterChip(
                selected = selected == SinClassification.MAJOR,
                onClick = { onSelect(if (selected == SinClassification.MAJOR) null else SinClassification.MAJOR) },
                label = { Text(AppLocalization.get("sins_filter_major", language)) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sins_cls_filter_major")
            )
        }
        item(key = "cls_minor") {
            FilterChip(
                selected = selected == SinClassification.MINOR,
                onClick = { onSelect(if (selected == SinClassification.MINOR) null else SinClassification.MINOR) },
                label = { Text(AppLocalization.get("sins_filter_minor", language)) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sins_cls_filter_minor")
            )
        }
        item(key = "cls_disputed") {
            FilterChip(
                selected = selected == SinClassification.DISPUTED,
                onClick = { onSelect(if (selected == SinClassification.DISPUTED) null else SinClassification.DISPUTED) },
                label = { Text(AppLocalization.get("sins_filter_disputed", language)) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sins_cls_filter_disputed")
            )
        }
    }
}

@Composable
private fun StatMiniChip(
    label: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = container,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}
