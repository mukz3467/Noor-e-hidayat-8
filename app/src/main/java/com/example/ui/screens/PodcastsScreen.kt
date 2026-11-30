package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.podcast.PodcastCatalogBridge
import com.example.data.podcast.PodcastLanguage
import com.example.data.podcast.PodcastProfileCategory
import com.example.data.podcast.PodcastProfileType
import com.example.data.podcast.PodcastScholarProfile
import com.example.data.podcast.PodcastScholarRegistry
import com.example.data.podcast.VerifiedPodcastVideo
import com.example.data.repository.YouTubeVideoItem
import com.example.localization.AppLocalization
import com.example.ui.components.InAppYouTubePlayer
import com.example.ui.viewmodel.PodcastLanguageSubView
import com.example.ui.viewmodel.PodcastLibraryTab
import com.example.ui.viewmodel.PodcastsViewModel
import java.util.Locale

private val PODCAST_QUICK_KEYWORDS: List<String> = listOf(
    "Tafseer", "Seerah", "Islamic History",
    "Stories of Prophets", "Sahaba", "Full Interview",
    "تفسیر", "سیرت", "اسلامی تاریخ",
    "قصص الأنبياء", "التاريخ الإسلامي", "السيرة",
    "Youth & Family", "Islamic Q&A", "Fiqh",
    "Hadith", "Spirituality", "Podcast"
)

@Composable
fun PodcastsScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    embeddedInLectures: Boolean = false,
    initialPodcastLanguage: PodcastLanguage? = null,
    initialScholarProfile: PodcastScholarProfile? = null,
    initialLibraryTab: PodcastLibraryTab? = null
) {
    val context = LocalContext.current
    val viewModel = remember(context) { PodcastsViewModel(context.applicationContext) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showKeywordsSheet by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var seeAllSheetTitle by remember { mutableStateOf<String?>(null) }
    var seeAllSheetProfiles by remember { mutableStateOf<List<PodcastScholarProfile>>(emptyList()) }

    LaunchedEffect(initialPodcastLanguage, initialScholarProfile, initialLibraryTab) {
        when {
            initialScholarProfile != null -> {
                viewModel.selectLanguage(initialScholarProfile.language)
                viewModel.openScholarProfile(initialScholarProfile)
            }
            initialLibraryTab != null && initialLibraryTab != PodcastLibraryTab.LANGUAGE_LIBRARY -> {
                viewModel.selectLibraryTab(initialLibraryTab)
            }
            initialPodcastLanguage != null -> {
                viewModel.selectLanguage(initialPodcastLanguage)
            }
        }
    }

    DisposableEffect(viewModel) {
        viewModel.startForegroundRefreshTicker()
        onDispose {
            viewModel.stopForegroundRefreshTicker()
            viewModel.dispose()
        }
    }

    // Record loaded real podcast video thumbnails so scholar & channel posters upgrade automatically
    LaunchedEffect(state.languageSuggestionsResult, state.scholarResult) {
        state.languageSuggestionsResult?.videos?.forEach { v ->
            OttThumbnailMemoryCache.record(v.channelId, v.thumbnailUrl)
            OttThumbnailMemoryCache.record(v.scholarId, v.thumbnailUrl)
        }
        state.scholarResult?.videos?.forEach { v ->
            OttThumbnailMemoryCache.record(v.channelId, v.thumbnailUrl)
            OttThumbnailMemoryCache.record(v.scholarId, v.thumbnailUrl)
        }
    }

    BackHandler(
        enabled = state.activePlayableVideoId != null ||
            state.selectedScholar != null ||
            state.selectedLanguage != null ||
            state.libraryTab != PodcastLibraryTab.LANGUAGE_LIBRARY
    ) {
        when {
            state.activePlayableVideoId != null -> viewModel.closePlayer()
            state.selectedScholar != null -> viewModel.closeScholarProfile()
            state.libraryTab != PodcastLibraryTab.LANGUAGE_LIBRARY ->
                viewModel.selectLibraryTab(PodcastLibraryTab.LANGUAGE_LIBRARY)
            else -> viewModel.clearLanguageSelection()
        }
    }

    val favoriteIds = remember(state.favoritePodcasts) {
        state.favoritePodcasts.map { it.id }.toSet()
    }

    val urduScholars = remember { PodcastScholarRegistry.profilesForLanguage(PodcastLanguage.URDU) }
    val englishScholars = remember { PodcastScholarRegistry.profilesForLanguage(PodcastLanguage.ENGLISH) }
    val arabicScholars = remember { PodcastScholarRegistry.profilesForLanguage(PodcastLanguage.ARABIC) }

    val urduExtraChannels = remember(context) {
        PodcastCatalogBridge.extraCatalogChannelsForLanguage(context, PodcastLanguage.URDU)
    }
    val englishExtraChannels = remember(context) {
        PodcastCatalogBridge.extraCatalogChannelsForLanguage(context, PodcastLanguage.ENGLISH)
    }
    val arabicExtraChannels = remember(context) {
        PodcastCatalogBridge.extraCatalogChannelsForLanguage(context, PodcastLanguage.ARABIC)
    }

    val storyHistoryProfiles: List<PodcastScholarProfile> = remember(
        state.selectedLanguage, urduScholars, englishScholars, arabicScholars,
        urduExtraChannels, englishExtraChannels, arabicExtraChannels
    ) {
        val pool = when (state.selectedLanguage) {
            PodcastLanguage.URDU -> urduScholars + urduExtraChannels
            PodcastLanguage.ENGLISH -> englishScholars + englishExtraChannels
            PodcastLanguage.ARABIC -> arabicScholars + arabicExtraChannels
            null -> urduScholars + englishScholars + arabicScholars + urduExtraChannels + englishExtraChannels + arabicExtraChannels
        }
        pool.filter { p ->
            val blob = "${p.id} ${p.displayNameEn} ${p.displayNameNative}".lowercase(Locale.ROOT)
            (p.profileType == PodcastProfileType.CHANNEL && (
                blob.contains("history") || blob.contains("seerah") || blob.contains("tareekh") ||
                    blob.contains("waqiyat") || blob.contains("turbani") || blob.contains("muqaddimah") ||
                    blob.contains("orient") || blob.contains("heritage") || blob.contains("سيرة") ||
                    blob.contains("تاريخ")
                )) || p.id == "ch_great_history_of_islam"
        }.distinctBy { it.id }.take(20)
    }

    val activeKeywordCount = remember(state.selectedCategory, state.searchQuery) {
        var c = 0
        if (state.selectedCategory != PodcastProfileCategory.ALL_ELIGIBLE) c++
        if (state.searchQuery.isNotBlank()) c++
        c
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to OttPalette.AmbientWarmGlow,
                    0.18f to OttPalette.AmbientGlowTop,
                    0.44f to OttPalette.CanvasBg,
                    1.0f to OttPalette.CanvasBg
                )
            )
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Top-Left Back + Keywords Button | Top-Right Info + Refresh
            OttTopBar(
                keywordsButtonLabel = if (language == AppLanguage.URDU) "کی ورڈز" else "Keywords",
                keywordsButtonTag = "podcast_keywords_btn",
                activeKeywordCount = activeKeywordCount,
                onBack = onBack,
                onOpenKeywords = { showKeywordsSheet = true },
                onToggleSearch = null,
                onOpenDirectory = { showInfoDialog = true },
                directoryBadgeTag = "podcast_directory_badge",
                onRefresh = if (state.selectedLanguage != null) {
                    { viewModel.refreshActiveView() }
                } else null,
                isRefreshing = state.isRefreshing
            )

            // Pinned In-App YouTube Player (stays visible at top while browsing below!)
            if (state.activePlayableVideoId != null) {
                val activeId = state.activePlayableVideoId!!
                OttPodcastPlayerPanel(
                    videoId = activeId,
                    title = state.activePlayableTitle.orEmpty(),
                    channelName = state.activePlayableChannel.orEmpty(),
                    videoUrl = state.activePlayableUrl.orEmpty(),
                    language = language,
                    isFavorite = activeId in favoriteIds,
                    onToggleFavorite = {
                        val v = state.activeVideo
                        val leg = state.activeLegacyVideo
                        when {
                            v != null -> viewModel.toggleFavorite(v)
                            leg != null -> viewModel.toggleFavoriteLegacy(leg)
                        }
                    },
                    onClose = { viewModel.closePlayer() },
                    onOpenExternal = {
                        val url = state.activePlayableUrl
                        if (!url.isNullOrBlank()) openPodcastExternal(context, url)
                    },
                    onDurationVerified = { secs ->
                        viewModel.onPlayerVerifiedDuration(activeId, secs)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Main OTT Scrollable Canvas
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("podcasts_lazy_column"),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Sleek Dark Glass Search Bar (inside podcasts_lazy_column & immediately visible!)
                item(key = "podcast_search_item") {
                    OttSearchBar(
                        query = state.searchQuery,
                        placeholder = AppLocalization.get("pod_search_hint", language),
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        testTag = "podcast_search_input",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // 2. Horizontal OTT Language Pill Tabs (Urdu | English | Arabic | Saved | Recent)
                item(key = "podcast_language_pills") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("podcast_language_tabs_row")
                    ) {
                        if (embeddedInLectures) {
                            item(key = "pod_back_to_lectures_tab") {
                                OttPillTab(
                                    label = if (language == AppLanguage.URDU) "← دروس و بیانات" else "← Lectures",
                                    selected = false,
                                    onClick = {
                                        viewModel.closePlayer()
                                        onBack()
                                    },
                                    testTag = "pod_switch_to_lectures_tab"
                                )
                            }
                        }
                        items(PodcastLanguage.entries, key = { it.id }) { podLang ->
                            val isSelected = state.libraryTab == PodcastLibraryTab.LANGUAGE_LIBRARY &&
                                state.selectedLanguage == podLang
                            OttPillTab(
                                label = when (podLang) {
                                    PodcastLanguage.URDU -> "اردو • Urdu"
                                    PodcastLanguage.ENGLISH -> "English"
                                    PodcastLanguage.ARABIC -> "العربية • Arabic"
                                },
                                selected = isSelected,
                                onClick = { viewModel.selectLanguage(podLang) },
                                testTag = "pod_lang_${podLang.id}"
                            )
                        }
                        item(key = "pod_tab_favorites") {
                            OttPillTab(
                                label = "${AppLocalization.get("lectures_saved_favorites", language)} (${state.favoritePodcasts.size})",
                                selected = state.libraryTab == PodcastLibraryTab.FAVORITES,
                                onClick = { viewModel.selectLibraryTab(PodcastLibraryTab.FAVORITES) },
                                testTag = "pod_tab_favorites"
                            )
                        }
                        item(key = "pod_tab_recent") {
                            OttPillTab(
                                label = "${AppLocalization.get("lectures_recently_watched", language)} (${state.recentPodcasts.size})",
                                selected = state.libraryTab == PodcastLibraryTab.RECENTLY_WATCHED,
                                onClick = { viewModel.selectLibraryTab(PodcastLibraryTab.RECENTLY_WATCHED) },
                                testTag = "pod_tab_recent"
                            )
                        }
                    }
                }

                // 4. Content routing by Tab & Language Selection
                when (state.libraryTab) {
                    PodcastLibraryTab.FAVORITES -> {
                        val favs = state.favoritePodcasts.filter {
                            state.searchQuery.isBlank() ||
                                it.title.contains(state.searchQuery, ignoreCase = true) ||
                                it.channel.contains(state.searchQuery, ignoreCase = true)
                        }
                        if (favs.isEmpty()) {
                            item(key = "empty_favs") {
                                OttPodcastEmptyCard(
                                    message = "No saved long-form podcasts yet. Tap + or bookmark on any podcast.",
                                    tag = "podcast_empty_favorites"
                                )
                            }
                        } else {
                            items(favs, key = { "fav_${it.id}" }) { item ->
                                OttLegacyPodcastCard(
                                    video = item,
                                    isActive = state.activePlayableVideoId == item.id,
                                    isFavorite = true,
                                    onClick = { viewModel.playLegacyItem(item) },
                                    onToggleFavorite = { viewModel.toggleFavoriteLegacy(item) }
                                )
                            }
                        }
                    }

                    PodcastLibraryTab.RECENTLY_WATCHED -> {
                        val recents = state.recentPodcasts.filter {
                            state.searchQuery.isBlank() ||
                                it.title.contains(state.searchQuery, ignoreCase = true) ||
                                it.channel.contains(state.searchQuery, ignoreCase = true)
                        }
                        if (recents.isEmpty()) {
                            item(key = "empty_recents") {
                                OttPodcastEmptyCard(
                                    message = "No recently watched podcasts yet.",
                                    tag = "podcast_empty_recent"
                                )
                            }
                        } else {
                            items(recents, key = { "rec_${it.id}" }) { item ->
                                OttLegacyPodcastCard(
                                    video = item,
                                    isActive = state.activePlayableVideoId == item.id,
                                    isFavorite = item.id in favoriteIds,
                                    onClick = { viewModel.playLegacyItem(item) },
                                    onToggleFavorite = { viewModel.toggleFavoriteLegacy(item) }
                                )
                            }
                        }
                    }

                    PodcastLibraryTab.LANGUAGE_LIBRARY -> {
                        val selectedLang = state.selectedLanguage
                        if (selectedLang == null) {
                            // BEFORE LANGUAGE SELECTION (Zero network calls — pure OTT cinema discovery!)
                            item(key = "podcast_idle_hero") {
                                val langHeroes = remember {
                                    listOf(
                                        OttHeroItem(
                                            id = "lang_ur",
                                            title = "Urdu Islamic Podcasts • اردو پوڈکاسٹ",
                                            subtitle = "Dr. Israr • Dr. Zakir Naik • Peer Ajmal • Tariq Jamil",
                                            badgeTopLeft = "URDU PODCASTS",
                                            badgeTopRight = "LONG-FORM",
                                            fallbackDrawable = R.drawable.img_ott_ulma_minbar,
                                            watchButtonLabel = "Watch Now"
                                        ),
                                        OttHeroItem(
                                            id = "lang_en",
                                            title = "English Islamic Podcasts",
                                            subtitle = "Mufti Menk • Dr. Omar Suleiman • Nouman Ali Khan • Yasir Qadhi",
                                            badgeTopLeft = "ENGLISH PODCASTS",
                                            badgeTopRight = "LONG-FORM",
                                            fallbackDrawable = R.drawable.img_ott_podcast_studio,
                                            watchButtonLabel = "Watch Now"
                                        ),
                                        OttHeroItem(
                                            id = "lang_ar",
                                            title = "Arabic Islamic Podcasts • بودكاست عربي",
                                            subtitle = "عثمان الخميس • مصطفى حسني • صالح الفوزان • إياد قنيبي",
                                            badgeTopLeft = "ARABIC PODCASTS",
                                            badgeTopRight = "LONG-FORM",
                                            fallbackDrawable = R.drawable.img_ott_seerah_madinah,
                                            watchButtonLabel = "Watch Now"
                                        ),
                                        OttHeroItem(
                                            id = "story_great_history",
                                            title = "Great History of Islam • اسلامی تاریخ سیریز",
                                            subtitle = "Prophets • Sahaba • Battles • Islamic Civilization",
                                            badgeTopLeft = "ISLAMIC STORIES",
                                            badgeTopRight = "SERIES",
                                            fallbackDrawable = R.drawable.img_ott_islamic_history,
                                            watchButtonLabel = "Watch Now"
                                        )
                                    )
                                }
                                OttHeroPosterCarousel(
                                    items = langHeroes,
                                    onWatchNow = { hero ->
                                        when (hero.id) {
                                            "lang_ur" -> viewModel.selectLanguage(PodcastLanguage.URDU)
                                            "lang_en" -> viewModel.selectLanguage(PodcastLanguage.ENGLISH)
                                            "lang_ar" -> viewModel.selectLanguage(PodcastLanguage.ARABIC)
                                            else -> {
                                                val greatHistory = PodcastScholarRegistry.findById("ch_great_history_of_islam")
                                                if (greatHistory != null) viewModel.openScholarProfile(greatHistory)
                                                else viewModel.selectLanguage(PodcastLanguage.URDU)
                                            }
                                        }
                                    },
                                    onToggleSave = { showKeywordsSheet = true },
                                    carouselTag = "podcast_idle_hero_carousel"
                                )
                            }

                            // Islamic Stories & History Podcast Series Rail (Urdu, English, Arabic)
                            if (storyHistoryProfiles.isNotEmpty()) {
                                item(key = "idle_stories_history_rail") {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OttSectionHeader(
                                            title = "ISLAMIC STORIES & HISTORY SERIES",
                                            countBadge = "UR • EN • AR",
                                            onSeeAll = {
                                                seeAllSheetTitle = "Islamic Stories & History Channels"
                                                seeAllSheetProfiles = storyHistoryProfiles
                                            }
                                        )
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(storyHistoryProfiles, key = { "story_idle_${it.id}" }) { prof ->
                                                OttScholarPosterCard(
                                                    channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                    onClick = { viewModel.openScholarProfile(prof) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Featured Ulma & RSS Channels Rail — Urdu
                            item(key = "idle_urdu_ulma_rail") {
                                val verifiedUrdu = remember(urduScholars) { urduScholars.filter { it.isAvailable } }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OttSectionHeader(
                                        title = "URDU ULMA & CHANNELS",
                                        countBadge = "${verifiedUrdu.size + urduExtraChannels.size}",
                                        onSeeAll = {
                                            seeAllSheetTitle = "Urdu Scholars & Channels"
                                            seeAllSheetProfiles = verifiedUrdu + urduExtraChannels
                                        }
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items((verifiedUrdu + urduExtraChannels).take(24), key = { "idle_ur_${it.id}" }) { prof ->
                                            OttScholarPosterCard(
                                                channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                onClick = { viewModel.openScholarProfile(prof) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Featured Ulma & Channels Rail — English
                            item(key = "idle_english_ulma_rail") {
                                val verifiedEn = remember(englishScholars) { englishScholars.filter { it.isAvailable } }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OttSectionHeader(
                                        title = "ENGLISH ULMA & CHANNELS",
                                        countBadge = "${verifiedEn.size + englishExtraChannels.size}",
                                        onSeeAll = {
                                            seeAllSheetTitle = "English Scholars & Channels"
                                            seeAllSheetProfiles = verifiedEn + englishExtraChannels
                                        }
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items((verifiedEn + englishExtraChannels).take(24), key = { "idle_en_${it.id}" }) { prof ->
                                            OttScholarPosterCard(
                                                channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                onClick = { viewModel.openScholarProfile(prof) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Featured Ulma & Channels Rail — Arabic
                            item(key = "idle_arabic_ulma_rail") {
                                val verifiedAr = remember(arabicScholars) { arabicScholars.filter { it.isAvailable } }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OttSectionHeader(
                                        title = "ARABIC ULMA & CHANNELS • العلماء العرب",
                                        countBadge = "${verifiedAr.size + arabicExtraChannels.size}",
                                        onSeeAll = {
                                            seeAllSheetTitle = "Arabic Scholars & Channels"
                                            seeAllSheetProfiles = verifiedAr + arabicExtraChannels
                                        }
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items((verifiedAr + arabicExtraChannels).take(24), key = { "idle_ar_${it.id}" }) { prof ->
                                            OttScholarPosterCard(
                                                channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                onClick = { viewModel.openScholarProfile(prof) }
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (state.selectedScholar != null) {
                            // SCHOLAR / CHANNEL PROFILE VIEW
                            val scholar = state.selectedScholar!!
                            val scholarRes = state.scholarResult
                            val nonEmptyCats = state.nonEmptyScholarCategories
                            val videos = state.paginatedScholarVideos

                            item(key = "scholar_profile_header_${scholar.id}") {
                                OttScholarProfileHeader(
                                    scholar = scholar,
                                    verifiedCount = scholarRes?.verifiedVideoCount ?: 0,
                                    onBackToDirectory = { viewModel.closeScholarProfile() },
                                    onRefresh = { viewModel.refreshActiveView() }
                                )
                            }

                            // Dynamic non-empty category pills (ONLY categories with >0 verified videos!)
                            if (nonEmptyCats.isNotEmpty()) {
                                item(key = "scholar_profile_categories") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("podcast_profile_categories_row")
                                    ) {
                                        items(nonEmptyCats, key = { it.first.id }) { (cat, count) ->
                                            OttPillTab(
                                                label = "${AppLocalization.get(cat.labelKey, language)} ($count)",
                                                selected = state.selectedCategory == cat,
                                                onClick = { viewModel.selectCategory(cat) },
                                                testTag = "pod_cat_${cat.id}"
                                            )
                                        }
                                    }
                                }
                            }

                            if (state.isLoading && videos.isEmpty()) {
                                item(key = "scholar_loading") {
                                    OttPodcastLoadingIndicator("Loading verified long-form videos for ${scholar.displayNameEn}...")
                                }
                            } else if (videos.isEmpty()) {
                                item(key = "scholar_empty") {
                                    OttPodcastEmptyCard(
                                        message = scholar.verificationNote.ifBlank {
                                            "No verified long-form videos matched this filter yet."
                                        },
                                        tag = "podcast_scholar_empty",
                                        onRefresh = { viewModel.refreshActiveView() }
                                    )
                                }
                            } else {
                                items(videos, key = { "sch_vid_${it.videoId}" }) { video ->
                                    OttVerifiedPodcastVideoCard(
                                        video = video,
                                        isActive = state.activePlayableVideoId == video.videoId,
                                        isFavorite = video.videoId in favoriteIds,
                                        onClick = { viewModel.playVideo(video) },
                                        onToggleFavorite = { viewModel.toggleFavorite(video) }
                                    )
                                }
                                if (state.canLoadMoreScholarVideos) {
                                    item(key = "scholar_load_more") {
                                        OttLoadMoreButton(
                                            isLoadingMore = state.isLoadingMore,
                                            label = AppLocalization.get("pod_load_more", language),
                                            onClick = { viewModel.loadMoreVideos() }
                                        )
                                    }
                                }
                            }
                        } else {
                            // LANGUAGE SELECTED: Sub-View Toggle (Suggestions vs Scholars & Channels)
                            val langScholars = when (selectedLang) {
                                PodcastLanguage.URDU -> urduScholars
                                PodcastLanguage.ENGLISH -> englishScholars
                                PodcastLanguage.ARABIC -> arabicScholars
                            }
                            val langExtraChannels = when (selectedLang) {
                                PodcastLanguage.URDU -> urduExtraChannels
                                PodcastLanguage.ENGLISH -> englishExtraChannels
                                PodcastLanguage.ARABIC -> arabicExtraChannels
                            }

                            item(key = "subview_switcher") {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {
                                    OttPillTab(
                                        label = "Suggestions (${state.languageSuggestionsResult?.verifiedVideoCount ?: 0})",
                                        selected = state.languageSubView == PodcastLanguageSubView.SUGGESTED_VIDEOS,
                                        onClick = { viewModel.selectLanguageSubView(PodcastLanguageSubView.SUGGESTED_VIDEOS) },
                                        testTag = "pod_subtab_suggestions",
                                        modifier = Modifier.weight(1f)
                                    )
                                    OttPillTab(
                                        label = "Ulma & Channels (${state.languageChannelCount})",
                                        selected = state.languageSubView == PodcastLanguageSubView.SCHOLARS_DIRECTORY,
                                        onClick = { viewModel.selectLanguageSubView(PodcastLanguageSubView.SCHOLARS_DIRECTORY) },
                                        testTag = "pod_subtab_scholars",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (state.languageSubView == PodcastLanguageSubView.SCHOLARS_DIRECTORY) {
                                // SCHOLARS & CHANNELS DIRECTORY (OTT Poster Cards!)
                                val filteredCurated = langScholars.filter { p ->
                                    state.searchQuery.isBlank() ||
                                        p.displayNameNative.contains(state.searchQuery, ignoreCase = true) ||
                                        p.displayNameEn.contains(state.searchQuery, ignoreCase = true)
                                }
                                val filteredExtras = langExtraChannels.filter { p ->
                                    state.searchQuery.isBlank() ||
                                        p.displayNameNative.contains(state.searchQuery, ignoreCase = true) ||
                                        p.displayNameEn.contains(state.searchQuery, ignoreCase = true)
                                }

                                // Dedicated Islamic History Channel first (e.g., Great History of Islam for Urdu)
                                val dedicatedChannels = filteredCurated.filter { it.profileType == PodcastProfileType.CHANNEL }
                                val curatedUlma = filteredCurated.filter { it.profileType == PodcastProfileType.SCHOLAR }

                                if (dedicatedChannels.isNotEmpty()) {
                                    item(key = "dir_dedicated_header") {
                                        OttSectionHeader(
                                            title = "ISLAMIC HISTORY & STORIES CHANNELS",
                                            countBadge = "${dedicatedChannels.size} verified"
                                        )
                                    }
                                    items(dedicatedChannels, key = { "dir_ch_${it.id}" }) { channel ->
                                        OttDirectoryFeaturedRowCard(
                                            profile = channel,
                                            cachedCount = state.cachedCountsByScholarId[channel.id],
                                            onClick = { viewModel.openScholarProfile(channel) }
                                        )
                                    }
                                }

                                if (curatedUlma.isNotEmpty()) {
                                    item(key = "dir_ulma_header") {
                                        OttSectionHeader(
                                            title = "FEATURED ULMA & SCHOLARS",
                                            countBadge = "${curatedUlma.size} scholars"
                                        )
                                    }
                                    val ulmaPairs = curatedUlma.chunked(2)
                                    items(ulmaPairs, key = { pair -> "ulma_pair_${pair.first().id}" }) { pair ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                        ) {
                                            pair.forEach { prof ->
                                                OttScholarPosterCard(
                                                    channel = prof.toOttPodcastSuggestion(includeTestTag = true),
                                                    onClick = { viewModel.openScholarProfile(prof) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                if (filteredExtras.isNotEmpty()) {
                                    item(key = "dir_extra_rss_header") {
                                        OttSectionHeader(
                                            title = "MORE CHANNELS",
                                            countBadge = "${filteredExtras.size}",
                                            onSeeAll = {
                                                seeAllSheetTitle = "${selectedLang.badgeEn} Channels"
                                                seeAllSheetProfiles = filteredExtras
                                            }
                                        )
                                    }
                                    val extraPairs = filteredExtras.take(40).chunked(2)
                                    items(extraPairs, key = { pair -> "extra_pair_${pair.first().id}" }) { pair ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                        ) {
                                            pair.forEach { prof ->
                                                OttScholarPosterCard(
                                                    channel = prof.toOttPodcastSuggestion(includeTestTag = true),
                                                    onClick = { viewModel.openScholarProfile(prof) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                // SUGGESTED LONG-FORM VIDEOS OTT FEED
                                val videos = state.paginatedLanguageVideos

                                // Hero Carousel only when >= 2 videos so single-video views never duplicate exact titles
                                if (videos.size >= 2 && state.activePlayableVideoId == null) {
                                    item(key = "lang_hero_carousel_${selectedLang.id}") {
                                        val heroList = remember(videos, favoriteIds) {
                                            videos.take(8).map { v ->
                                                OttHeroItem(
                                                    id = v.videoId,
                                                    title = v.title,
                                                    subtitle = v.scholarName.ifBlank { v.channelName },
                                                    badgeTopLeft = v.channelName.ifBlank { selectedLang.badgeEn },
                                                    badgeTopRight = v.formattedDuration() ?: "LONG-FORM",
                                                    imageUrl = v.thumbnailUrl,
                                                    fallbackDrawable = OttPosterArt.forPodcastLanguage(v.language),
                                                    isBookmarked = v.videoId in favoriteIds,
                                                    watchButtonLabel = "Watch Now"
                                                )
                                            }
                                        }
                                        OttHeroPosterCarousel(
                                            items = heroList,
                                            onWatchNow = { hero ->
                                                videos.firstOrNull { it.videoId == hero.id }?.let { viewModel.playVideo(it) }
                                            },
                                            onToggleSave = { hero ->
                                                videos.firstOrNull { it.videoId == hero.id }?.let { viewModel.toggleFavorite(it) }
                                            },
                                            carouselTag = "podcast_lang_hero_carousel"
                                        )
                                    }
                                }

                                if (state.isLoading && videos.isEmpty()) {
                                    item(key = "lang_loading") {
                                        OttPodcastLoadingIndicator("Loading ${selectedLang.badgeEn} podcasts...")
                                    }
                                } else if (videos.isEmpty()) {
                                    item(key = "lang_empty") {
                                        OttPodcastEmptyCard(
                                            message = "No podcasts matched this search or filter.",
                                            tag = "podcast_empty_suggestions",
                                            onRefresh = { viewModel.refreshActiveView() }
                                        )
                                    }
                                } else {
                                    // Latest Podcasts Header
                                    item(key = "latest_podcasts_header") {
                                        OttSectionHeader(
                                            title = "LATEST ${selectedLang.badgeEn.uppercase()} PODCASTS",
                                            countBadge = "${state.filteredLanguageVideos.size}"
                                        )
                                    }

                                    // Verified Video Cards
                                    items(videos, key = { "lang_vid_${it.videoId}" }) { video ->
                                        OttVerifiedPodcastVideoCard(
                                            video = video,
                                            isActive = state.activePlayableVideoId == video.videoId,
                                            isFavorite = video.videoId in favoriteIds,
                                            onClick = { viewModel.playVideo(video) },
                                            onToggleFavorite = { viewModel.toggleFavorite(video) }
                                        )
                                    }

                                    if (state.canLoadMoreLanguageVideos) {
                                        item(key = "lang_load_more") {
                                            OttLoadMoreButton(
                                                isLoadingMore = state.isLoadingMore,
                                                label = AppLocalization.get("pod_load_more", language),
                                                onClick = { viewModel.loadMoreVideos() }
                                            )
                                        }
                                    }
                                }

                                // Islamic Stories & History Channels Suggestion Rail for Active Language
                                if (storyHistoryProfiles.isNotEmpty()) {
                                    item(key = "lang_stories_rail_${selectedLang.id}") {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OttSectionHeader(
                                                title = "ISLAMIC STORIES & HISTORY SERIES",
                                                countBadge = "${storyHistoryProfiles.size}",
                                                onSeeAll = {
                                                    seeAllSheetTitle = "Islamic Stories & History Channels"
                                                    seeAllSheetProfiles = storyHistoryProfiles
                                                }
                                            )
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                items(storyHistoryProfiles, key = { "ls_${it.id}" }) { prof ->
                                                    OttScholarPosterCard(
                                                        channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                        onClick = { viewModel.openScholarProfile(prof) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Featured Ulma Portrait Suggestions Rail for Active Language
                                item(key = "lang_ulma_rail_${selectedLang.id}") {
                                    val verifiedUlma = remember(langScholars) {
                                        langScholars.filter { it.isAvailable }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OttSectionHeader(
                                            title = "FEATURED ULMA & SCHOLARS",
                                            countBadge = "${verifiedUlma.size}",
                                            onSeeAll = {
                                                seeAllSheetTitle = "${selectedLang.badgeEn} Ulma & Scholars"
                                                seeAllSheetProfiles = verifiedUlma
                                            }
                                        )
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(verifiedUlma, key = { "lu_${it.id}" }) { prof ->
                                                OttScholarPosterCard(
                                                    channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                    onClick = { viewModel.openScholarProfile(prof) }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Podcast Channels Suggestions Rail
                                if (langExtraChannels.isNotEmpty()) {
                                    item(key = "lang_rss_channels_rail_${selectedLang.id}") {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OttSectionHeader(
                                                title = "ISLAMIC PODCAST CHANNELS",
                                                countBadge = "${langExtraChannels.size}",
                                                onSeeAll = {
                                                    seeAllSheetTitle = "${selectedLang.badgeEn} Channels"
                                                    seeAllSheetProfiles = langExtraChannels
                                                }
                                            )
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                items(langExtraChannels.take(25), key = { "lrss_${it.id}" }) { prof ->
                                                    OttScholarPosterCard(
                                                        channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                                        onClick = { viewModel.openScholarProfile(prof) }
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
        }
    }

    // Top-Left "Keywords" Bottom Sheet (all podcast categories & multilingual search keywords hidden until tapped!)
    if (showKeywordsSheet) {
        val catsForSheet: List<OttKeywordChip> = remember(
            state.selectedScholar, state.nonEmptyScholarCategories, state.nonEmptyLanguageCategories,
            state.selectedCategory, language
        ) {
            val activePairs = when {
                state.selectedScholar != null -> state.nonEmptyScholarCategories
                state.nonEmptyLanguageCategories.isNotEmpty() -> state.nonEmptyLanguageCategories
                else -> PodcastProfileCategory.entries.map { it to 0 }
            }
            activePairs.map { (cat, count) ->
                OttKeywordChip(
                    id = cat.id,
                    label = AppLocalization.get(cat.labelKey, language),
                    subtitle = if (count > 0) "$count videos" else "Long-form podcasts",
                    isSelected = state.selectedCategory == cat,
                    testTag = "sheet_pod_kw_${cat.id}"
                )
            }
        }
        OttKeywordsBottomSheet(
            title = if (language == AppLanguage.URDU) "پوڈکاسٹ کی ورڈز اور موضوعات" else "Podcast Keywords & Topics",
            subtitle = "Browse podcast topics & keywords",
            topicKeywords = catsForSheet,
            quickSearchKeywords = PODCAST_QUICK_KEYWORDS,
            onSelectTopicKeyword = { kw ->
                val cat = PodcastProfileCategory.entries.firstOrNull { it.id == kw.id }
                if (cat != null) {
                    if (state.selectedLanguage == null) {
                        viewModel.selectLanguage(PodcastLanguage.URDU)
                    }
                    viewModel.selectCategory(cat)
                }
            },
            onSelectQuickKeyword = { term ->
                if (state.selectedLanguage == null) {
                    viewModel.selectLanguage(PodcastLanguage.URDU)
                }
                viewModel.updateSearchQuery(term)
            },
            onClearAll = {
                viewModel.updateSearchQuery("")
                viewModel.selectCategory(PodcastProfileCategory.ALL_ELIGIBLE)
            },
            onDismiss = { showKeywordsSheet = false }
        )
    }

    // See All Channels / Scholars Sheet
    if (seeAllSheetTitle != null) {
        val channelSuggestions = remember(seeAllSheetProfiles) {
            seeAllSheetProfiles.map { it.toOttPodcastSuggestion(includeTestTag = false) }
        }
        OttSeeAllChannelsSheet(
            title = seeAllSheetTitle!!,
            channels = channelSuggestions,
            onSelectChannel = { ch ->
                val prof = seeAllSheetProfiles.firstOrNull { it.id == ch.id }
                if (prof != null) {
                    viewModel.openScholarProfile(prof)
                }
            },
            onDismiss = { seeAllSheetTitle = null }
        )
    }

    // Directory Info Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = OttPalette.SheetBg,
            titleContentColor = OttPalette.TextPrimary,
            textContentColor = OttPalette.TextSecondary,
            title = {
                Text(
                    text = "Multilingual Podcast Library",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${state.totalCatalogChannels}+ Islamic Channels (Urdu • English • Arabic)",
                        color = OttPalette.AccentEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text("• Dedicated Urdu, English, and Arabic podcast feeds.")
                    Text("• Focused on full-length Islamic discussions and lectures.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text(
                        text = AppLocalization.get("close", language),
                        color = OttPalette.AccentGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

internal fun PodcastScholarProfile.toOttPodcastSuggestion(includeTestTag: Boolean): OttChannelSuggestion {
    val primaryCid = sources.firstOrNull()?.channelId
    val primaryHandle = sources.firstOrNull()?.handle.orEmpty()
    val cachedThumb = OttThumbnailMemoryCache.get(primaryCid, id)
    val langLabel = when (language) {
        PodcastLanguage.URDU -> "URDU"
        PodcastLanguage.ENGLISH -> "EN"
        PodcastLanguage.ARABIC -> "ARABIC"
    }
    return OttChannelSuggestion(
        id = id,
        titleNative = displayNameNative,
        titleEn = displayNameEn,
        handle = primaryHandle,
        languageLabel = langLabel,
        badgeLabel = if (profileType == PodcastProfileType.CHANNEL) "CHANNEL" else primaryHandle.ifBlank { langLabel },
        thumbnailUrl = cachedThumb,
        fallbackDrawable = if (profileType == PodcastProfileType.CHANNEL) {
            OttPosterArt.forKey(id)
        } else {
            OttPosterArt.forPodcastLanguage(language)
        },
        testTag = if (includeTestTag) "podcast_scholar_$id" else null,
        isVerified = isAvailable
    )
}

@Composable
private fun OttScholarProfileHeader(
    scholar: PodcastScholarProfile,
    verifiedCount: Int,
    onBackToDirectory: () -> Unit,
    onRefresh: () -> Unit
) {
    val cachedThumb = OttThumbnailMemoryCache.get(scholar.sources.firstOrNull()?.channelId, scholar.id)
    val initials = remember(scholar.displayNameEn) { OttPosterArt.initialsForName(scholar.displayNameEn) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OttPalette.CardSurfaceElevated,
        border = BorderStroke(1.dp, OttPalette.CardBorderAccent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("podcast_scholar_profile_header")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = onBackToDirectory,
                    shape = RoundedCornerShape(50),
                    color = Color(0x22FFFFFF),
                    modifier = Modifier
                        .sizeIn(minHeight = 40.dp)
                        .testTag("podcast_back_to_directory_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Scholars",
                            tint = OttPalette.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Scholars",
                            color = OttPalette.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onRefresh, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh scholar",
                        tint = OttPalette.AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF142720))
                        .border(2.dp, OttPalette.AccentGold, CircleShape)
                ) {
                    if (!cachedThumb.isNullOrBlank()) {
                        AsyncImage(
                            model = cachedThumb,
                            contentDescription = scholar.displayNameEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = initials,
                            color = OttPalette.AccentGold,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = scholar.displayNameNative,
                            color = OttPalette.TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (scholar.isAvailable) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = OttPalette.AccentEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (scholar.displayNameEn != scholar.displayNameNative) {
                        Text(
                            text = scholar.displayNameEn,
                            color = OttPalette.AccentGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "$verifiedCount videos • ${scholar.language.badgeEn}",
                        color = OttPalette.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OttDirectoryFeaturedRowCard(
    profile: PodcastScholarProfile,
    cachedCount: Int?,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = OttPalette.CardSurfaceElevated,
        border = BorderStroke(1.dp, OttPalette.CardBorderAccent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("podcast_scholar_${profile.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 56.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Image(
                    painter = painterResource(id = OttPosterArt.forKey(profile.id)),
                    contentDescription = profile.displayNameEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayNameNative,
                    color = OttPalette.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = profile.sources.firstOrNull()?.handle ?: profile.displayNameEn,
                    color = OttPalette.AccentGold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (cachedCount != null && cachedCount > 0) {
                    Text(
                        text = "$cachedCount videos",
                        color = OttPalette.AccentEmerald,
                        fontSize = 10.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified",
                tint = OttPalette.AccentEmerald,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun OttVerifiedPodcastVideoCard(
    video: VerifiedPodcastVideo,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OttPalette.CardSurface,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) OttPalette.AccentGold else OttPalette.CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
            .testTag("podcast_card_${video.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A110D))
            ) {
                Image(
                    painter = painterResource(id = OttPosterArt.forPodcastLanguage(video.language)),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (video.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = video.thumbnailUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                val dur = video.formattedDuration()
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xCC060B09),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                ) {
                    Text(
                        text = dur ?: "LONG",
                        color = OttPalette.AccentEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                val activeLang = com.example.ui.theme.LocalAppSettings.current.language
                Text(
                    text = video.title,
                    style = com.example.ui.theme.adaptiveUrduTextStyle(
                        text = video.title,
                        base = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        activeLanguage = activeLang,
                        fontSizeSp = 13f,
                        nonUrduLineHeightSp = 17f,
                        urduLineHeightMultiplier = 1.98f
                    ),
                    color = OttPalette.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = OttPalette.AccentEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    val scholarLabel = video.scholarName.ifBlank { video.channelName }
                    Text(
                        text = scholarLabel,
                        style = com.example.ui.theme.adaptiveUrduTextStyle(
                            text = scholarLabel,
                            base = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            activeLanguage = activeLang,
                            fontSizeSp = 11f,
                            urduLineHeightMultiplier = 1.9f
                        ),
                        color = OttPalette.AccentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (video.publishedDisplay.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = video.publishedDisplay,
                        color = OttPalette.TextMuted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save podcast",
                    tint = if (isFavorite) OttPalette.AccentGold else OttPalette.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun OttLegacyPodcastCard(
    video: YouTubeVideoItem,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OttPalette.CardSurface,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) OttPalette.AccentGold else OttPalette.CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
            .testTag("podcast_card_${video.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ott_podcast_studio),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (video.thumbnail.isNotBlank()) {
                    AsyncImage(
                        model = video.thumbnail,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    color = OttPalette.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = video.channel,
                    color = OttPalette.AccentGold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (isFavorite) OttPalette.AccentGold else OttPalette.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun OttPodcastPlayerPanel(
    videoId: String,
    title: String,
    channelName: String,
    videoUrl: String,
    language: AppLanguage,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit,
    onOpenExternal: () -> Unit,
    onDurationVerified: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OttPalette.CardSurface,
        border = BorderStroke(1.dp, OttPalette.CardBorderAccent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            InAppYouTubePlayer(
                videoId = videoId,
                language = language,
                autoplay = true,
                onFallbackRequested = onOpenExternal,
                onDurationDetected = onDurationVerified,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("in_app_podcast_player")
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = OttPalette.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (channelName.isNotBlank()) {
                        Text(
                            text = channelName,
                            color = OttPalette.AccentGold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isFavorite) OttPalette.AccentGold else OttPalette.TextPrimary
                    )
                }
                if (videoUrl.isNotBlank()) {
                    IconButton(onClick = onOpenExternal) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Open in YouTube",
                            tint = OttPalette.TextSecondary
                        )
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close player",
                        tint = OttPalette.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun OttPodcastLoadingIndicator(message: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = OttPalette.AccentGold, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                color = OttPalette.TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

@Composable
private fun OttPodcastEmptyCard(
    message: String,
    tag: String,
    onRefresh: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OttPalette.CardSurface,
        border = BorderStroke(1.dp, OttPalette.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = OttPalette.AccentGold,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                color = OttPalette.TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (onRefresh != null) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onRefresh,
                    border = BorderStroke(1.dp, OttPalette.AccentGold),
                    modifier = Modifier.sizeIn(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = OttPalette.AccentGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry", color = OttPalette.AccentGold)
                }
            }
        }
    }
}

@Composable
private fun OttLoadMoreButton(
    isLoadingMore: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedButton(
            onClick = onClick,
            enabled = !isLoadingMore,
            border = BorderStroke(1.dp, OttPalette.AccentGold.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .sizeIn(minHeight = 48.dp)
                .testTag("podcast_load_more_btn")
        ) {
            if (isLoadingMore) {
                CircularProgressIndicator(
                    color = OttPalette.AccentGold,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                color = OttPalette.AccentGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun VerifiedPodcastVideo.formattedDuration(): String? {
    val secs = durationSeconds ?: return null
    if (secs <= 0) return null
    val h = secs / 3600
    val m = (secs % 3600) / 60
    val s = secs % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}

private fun openPodcastExternal(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
