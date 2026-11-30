package com.example.ui.screens

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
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
import com.example.data.lectures.ChannelDirectoryCoverageReport
import com.example.data.lectures.DurationVerificationStatus
import com.example.data.lectures.LectureDurationConfig
import com.example.data.lectures.LectureLanguageGroup
import com.example.data.model.AppLanguage
import com.example.data.podcast.PodcastCatalogBridge
import com.example.data.podcast.PodcastLanguage
import com.example.data.podcast.PodcastScholarProfile
import com.example.data.podcast.PodcastScholarRegistry
import com.example.data.repository.FeedLoadStatus
import com.example.data.repository.LectureCategory
import com.example.data.repository.VerifiedIslamicChannel
import com.example.data.repository.YouTubeRepository
import com.example.data.repository.YouTubeVideoItem
import com.example.localization.AppLocalization
import com.example.ui.components.InAppYouTubePlayer
import com.example.ui.viewmodel.LectureLibraryTab
import com.example.ui.viewmodel.LecturesUiState
import com.example.ui.viewmodel.LecturesViewModel
import com.example.ui.viewmodel.PodcastLibraryTab
import java.util.Locale

private val OTT_SERIES_ORDERED_CATEGORIES: List<LectureCategory> = listOf(
    LectureCategory.STORIES_OF_PROPHETS,
    LectureCategory.QURAN_TAFSEER,
    LectureCategory.SAHABA_STORIES,
    LectureCategory.ISLAMIC_BATTLES,
    LectureCategory.ISLAMIC_CALIPHATES,
    LectureCategory.ISLAMIC_HISTORY,
    LectureCategory.SEERAH,
    LectureCategory.POPULAR_SCHOLARS,
    LectureCategory.LATEST_LECTURES,
    LectureCategory.QURAN_EXPLANATION,
    LectureCategory.HADITH,
    LectureCategory.SALAH_WORSHIP,
    LectureCategory.ISLAMIC_MANNERS,
    LectureCategory.FAMILY_SOCIETY,
    LectureCategory.NEW_MUSLIM_EDUCATION,
    LectureCategory.ISLAMIC_QA
)

private val LECTURE_QUICK_KEYWORDS: List<String> = listOf(
    "Tafseer", "Seerah", "Prophets",
    "Sahaba", "Ghazwat", "Khilafat",
    "تفسیر قرآن", "قصص الانبیاء", "سیرت النبی",
    "تفسير", "قصص الأنبياء", "التاريخ الإسلامي",
    "Hadith", "Salah", "Repentance",
    "Youth", "Family", "Aqeedah"
)

@Composable
fun LecturesScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    initialQuery: String? = null,
    viewModel: LecturesViewModel? = null
) {
    val context = LocalContext.current
    val resolvedViewModel = remember(viewModel, context) {
        viewModel ?: LecturesViewModel(context.applicationContext as Application)
    }
    val uiState by resolvedViewModel.uiState.collectAsStateWithLifecycle()

    var showKeywordsSheet by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(!initialQuery.isNullOrBlank()) }
    var showDirectoryDialog by remember { mutableStateOf(false) }
    var seeAllSheetTitle by remember { mutableStateOf<String?>(null) }
    var seeAllSheetChannels by remember { mutableStateOf<List<OttChannelSuggestion>>(emptyList()) }

    // Merged Islamic Podcasts state inside Islamic Lectures
    var showPodcastsMode by remember { mutableStateOf(false) }
    var pendingPodcastLanguage by remember { mutableStateOf<PodcastLanguage?>(null) }
    var pendingPodcastScholar by remember { mutableStateOf<PodcastScholarProfile?>(null) }
    var pendingPodcastTab by remember { mutableStateOf<PodcastLibraryTab?>(null) }
    var seeAllPodcastSheetTitle by remember { mutableStateOf<String?>(null) }
    var seeAllPodcastProfiles by remember { mutableStateOf<List<PodcastScholarProfile>>(emptyList()) }

    val openPodcastsMode: (PodcastLanguage?, PodcastScholarProfile?, PodcastLibraryTab?) -> Unit =
        { podLang, scholar, tab ->
            resolvedViewModel.closeActiveVideo()
            pendingPodcastLanguage = podLang
            pendingPodcastScholar = scholar
            pendingPodcastTab = tab
            showPodcastsMode = true
        }

    if (showPodcastsMode) {
        BackHandler(enabled = true) {
            showPodcastsMode = false
            pendingPodcastLanguage = null
            pendingPodcastScholar = null
            pendingPodcastTab = null
        }
        PodcastsScreen(
            language = language,
            onBack = {
                showPodcastsMode = false
                pendingPodcastLanguage = null
                pendingPodcastScholar = null
                pendingPodcastTab = null
            },
            embeddedInLectures = true,
            initialPodcastLanguage = pendingPodcastLanguage,
            initialScholarProfile = pendingPodcastScholar,
            initialLibraryTab = pendingPodcastTab
        )
        return
    }

    LaunchedEffect(initialQuery) {
        resolvedViewModel.applyInitialQueryIfNeeded(initialQuery)
    }

    DisposableEffect(resolvedViewModel) {
        resolvedViewModel.startForegroundAutoRefreshTicker()
        onDispose { resolvedViewModel.stopForegroundAutoRefreshTicker() }
    }

    // Cache real verified thumbnails so scholar & RSS channel posters upgrade cleanly
    LaunchedEffect(uiState.feedResult.videos) {
        uiState.feedResult.videos.forEach { v ->
            OttThumbnailMemoryCache.record(v.channelId, v.thumbnail)
            OttThumbnailMemoryCache.record(v.channelKey, v.thumbnail)
        }
    }

    val hasActiveSelection = uiState.selectedCategory != null || uiState.selectedChannelKey != null

    BackHandler(enabled = uiState.activeVideo != null || hasActiveSelection) {
        when {
            uiState.activeVideo != null -> resolvedViewModel.closeActiveVideo()
            uiState.selectedChannelKey != null -> resolvedViewModel.selectChannel(uiState.selectedChannelKey!!)
            else -> resolvedViewModel.clearSelectionToIdle()
        }
    }

    val allVerifiedChannels = remember(context) { YouTubeRepository.getVerifiedChannels(context) }
    val filteredChannels = remember(uiState.selectedLanguageGroup, allVerifiedChannels) {
        if (uiState.selectedLanguageGroup == LectureLanguageGroup.ALL) allVerifiedChannels
        else allVerifiedChannels.filter { it.supportsLanguageGroup(uiState.selectedLanguageGroup) }
    }

    val urduChannels = remember(allVerifiedChannels) {
        allVerifiedChannels.filter { it.primaryLanguageGroup == LectureLanguageGroup.URDU_HINDI }
    }
    val englishChannels = remember(allVerifiedChannels) {
        allVerifiedChannels.filter { it.primaryLanguageGroup == LectureLanguageGroup.ENGLISH }
    }
    val arabicChannels = remember(allVerifiedChannels) {
        allVerifiedChannels.filter { it.primaryLanguageGroup == LectureLanguageGroup.ARABIC }
    }
    val historyStoryChannels = remember(allVerifiedChannels) {
        val storyKeys = setOf(
            "the_islamic_history", "islamic_history_podcast", "omar_of_the_orient",
            "al_muqaddimah", "history_of_islam_nm", "islamic_history_urdu",
            "jihad_alturbani_100_great", "early_history_of_islam_ar", "altareekh_alislami_ar",
            "tareekh_e_islam_ur", "waqiyat_e_islam_hi", "the_seerah_timeline",
            "ragheb_elsergany", "ali_alsallabi", "tareq_alsuwaidan", "nabil_alawadi",
            "muslim_heritage", "zamana_gawah_hai"
        )
        allVerifiedChannels.filter { it.key in storyKeys }
    }

    // Merged Podcast scholars & channels pools (Urdu, English, Arabic)
    val podcastUrduProfiles = remember(context) {
        val curated = PodcastScholarRegistry.profilesForLanguage(PodcastLanguage.URDU).filter { it.isAvailable }
        val extras = PodcastCatalogBridge.extraCatalogChannelsForLanguage(context, PodcastLanguage.URDU)
        (curated + extras).distinctBy { it.id }
    }
    val podcastEnglishProfiles = remember(context) {
        val curated = PodcastScholarRegistry.profilesForLanguage(PodcastLanguage.ENGLISH).filter { it.isAvailable }
        val extras = PodcastCatalogBridge.extraCatalogChannelsForLanguage(context, PodcastLanguage.ENGLISH)
        (curated + extras).distinctBy { it.id }
    }
    val podcastArabicProfiles = remember(context) {
        val curated = PodcastScholarRegistry.profilesForLanguage(PodcastLanguage.ARABIC).filter { it.isAvailable }
        val extras = PodcastCatalogBridge.extraCatalogChannelsForLanguage(context, PodcastLanguage.ARABIC)
        (curated + extras).distinctBy { it.id }
    }

    val activeVideos: List<YouTubeVideoItem> = remember(uiState, hasActiveSelection) {
        when (uiState.selectedTab) {
            LectureLibraryTab.ALL_FEEDS -> {
                if (!hasActiveSelection) emptyList()
                else YouTubeRepository.searchLocalVerifiedLectures(
                    uiState.feedResult.videos,
                    uiState.searchQuery
                )
            }
            LectureLibraryTab.FAVORITES -> YouTubeRepository.searchLocalVerifiedLectures(
                uiState.favoriteLectures,
                uiState.searchQuery
            )
            LectureLibraryTab.RECENTLY_WATCHED -> YouTubeRepository.searchLocalVerifiedLectures(
                uiState.recentLectures,
                uiState.searchQuery
            )
        }
    }

    val favoriteIds: Set<String> = remember(uiState.favoriteLectures) {
        uiState.favoriteLectures.map { it.id }.toSet()
    }

    val heroItems: List<OttHeroItem> = remember(hasActiveSelection, activeVideos, favoriteIds, language) {
        if (hasActiveSelection && activeVideos.isNotEmpty()) {
            activeVideos.take(8).map { v ->
                OttHeroItem(
                    id = v.id,
                    title = v.title,
                    subtitle = v.channel,
                    badgeTopLeft = v.channel.ifBlank { "VERIFIED" },
                    badgeTopRight = v.formattedDuration() ?: "LONG-FORM",
                    imageUrl = v.thumbnail,
                    fallbackDrawable = OttPosterArt.forKey(v.channelKey),
                    isBookmarked = v.id in favoriteIds,
                    watchButtonLabel = if (language == AppLanguage.URDU) "ابھی دیکھیں" else "Watch Now"
                )
            }
        } else {
            listOf(
                OttHeroItem(
                    id = "series_${LectureCategory.STORIES_OF_PROPHETS.id}",
                    title = "Stories of the Prophets • قصص الانبیاء",
                    subtitle = "Urdu • English • Arabic Long Series",
                    badgeTopLeft = "ISLAMIC STORIES",
                    badgeTopRight = "SERIES",
                    fallbackDrawable = R.drawable.img_ott_stories_prophets,
                    watchButtonLabel = "Watch Now"
                ),
                OttHeroItem(
                    id = "series_${LectureCategory.SAHABA_STORIES.id}",
                    title = "Stories of the Sahaba • قصص الصحابة",
                    subtitle = "Companions of the Prophet ﷺ",
                    badgeTopLeft = "ISLAMIC SERIES",
                    badgeTopRight = "LONG-FORM",
                    fallbackDrawable = R.drawable.img_ott_seerah_madinah,
                    watchButtonLabel = "Watch Now"
                ),
                OttHeroItem(
                    id = "series_${LectureCategory.ISLAMIC_HISTORY.id}",
                    title = "Islamic History & Caliphates • اسلامی تاریخ",
                    subtitle = "Great Battles, Golden Age & Heritage",
                    badgeTopLeft = "HISTORY SERIES",
                    badgeTopRight = "SERIES",
                    fallbackDrawable = R.drawable.img_ott_islamic_history,
                    watchButtonLabel = "Watch Now"
                ),
                OttHeroItem(
                    id = "series_${LectureCategory.QURAN_TAFSEER.id}",
                    title = "Quran & Bayan-ul-Quran • تفسیرِ قرآن",
                    subtitle = "Dr. Israr Ahmed • Nouman Ali Khan • Tafsir",
                    badgeTopLeft = "TAFSEER",
                    badgeTopRight = "LONG-FORM",
                    fallbackDrawable = R.drawable.img_ott_ulma_minbar,
                    watchButtonLabel = "Watch Now"
                ),
                OttHeroItem(
                    id = "series_${LectureCategory.SEERAH.id}",
                    title = "Seerah of Prophet Muhammad ﷺ",
                    subtitle = "Complete Biographical Long-Form Series",
                    badgeTopLeft = "SEERAH",
                    badgeTopRight = "FULL SERIES",
                    fallbackDrawable = R.drawable.img_makkah_madinah_hero,
                    watchButtonLabel = "Watch Now"
                ),
                OttHeroItem(
                    id = "podcast_hero_urdu",
                    title = "Urdu Islamic Podcasts • اردو پوڈکاسٹ",
                    subtitle = "Dr. Israr • Dr. Zakir Naik • Peer Ajmal • Tariq Jamil",
                    badgeTopLeft = "ISLAMIC PODCASTS",
                    badgeTopRight = "URDU",
                    fallbackDrawable = R.drawable.img_ott_podcast_studio,
                    watchButtonLabel = if (language == AppLanguage.URDU) "ابھی دیکھیں" else "Watch Now"
                ),
                OttHeroItem(
                    id = "podcast_hero_en_ar",
                    title = "English & Arabic Podcasts • بودكاست إسلامي",
                    subtitle = "Mufti Menk • Omar Suleiman • Nouman Ali Khan • عثمان الخميس",
                    badgeTopLeft = "ISLAMIC PODCASTS",
                    badgeTopRight = "EN • AR",
                    fallbackDrawable = R.drawable.img_ott_podcast_studio,
                    watchButtonLabel = if (language == AppLanguage.URDU) "ابھی دیکھیں" else "Watch Now"
                )
            )
        }
    }

    val activeFilterCount = remember(
        uiState.selectedCategory,
        uiState.selectedChannelKey,
        uiState.searchQuery,
        uiState.minDurationSeconds
    ) {
        var count = 0
        if (uiState.selectedCategory != null) count++
        if (uiState.selectedChannelKey != null) count++
        if (uiState.searchQuery.isNotBlank()) count++
        if (uiState.minDurationSeconds != LectureDurationConfig.MIN_LECTURE_DURATION_SECONDS) count++
        count
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to OttPalette.AmbientWarmGlow,
                    0.18f to OttPalette.AmbientGlowTop,
                    0.42f to OttPalette.CanvasBg,
                    1.0f to OttPalette.CanvasBg
                )
            )
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Top-Left Back + Keywords Button | Top-Right Search, Directory, Refresh
            OttTopBar(
                keywordsButtonLabel = if (language == AppLanguage.URDU) "کی ورڈز" else "Keywords",
                keywordsButtonTag = "lectures_keywords_btn",
                activeKeywordCount = activeFilterCount,
                onBack = onBack,
                onOpenKeywords = { showKeywordsSheet = true },
                onToggleSearch = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar && uiState.searchQuery.isNotEmpty()) {
                        resolvedViewModel.updateSearchQuery("")
                    }
                },
                searchActive = showSearchBar || uiState.searchQuery.isNotBlank(),
                onOpenDirectory = { showDirectoryDialog = true },
                directoryBadgeTag = "lectures_directory_badge",
                onRefresh = if (hasActiveSelection) {
                    { resolvedViewModel.refresh() }
                } else null,
                isRefreshing = uiState.isLoading
            )

            if (showSearchBar || uiState.searchQuery.isNotBlank()) {
                OttSearchBar(
                    query = uiState.searchQuery,
                    placeholder = AppLocalization.get("lectures_search_hint", language),
                    onQueryChange = { resolvedViewModel.updateSearchQuery(it) },
                    testTag = "search_lectures_input",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Pinned In-App YouTube Player (stays visible at top while browsing below!)
            if (uiState.activeVideo != null) {
                val activeVideo = uiState.activeVideo!!
                OttLecturePlayerPanel(
                    video = activeVideo,
                    language = language,
                    isFavorite = activeVideo.id in favoriteIds,
                    onToggleFavorite = { resolvedViewModel.toggleFavorite(activeVideo) },
                    onClose = { resolvedViewModel.closeActiveVideo() },
                    onOpenExternal = { openExternalYouTube(context, activeVideo.videoUrl) },
                    onDurationVerified = { secs ->
                        resolvedViewModel.onVideoDurationDetected(activeVideo.id, secs)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("lectures_lazy_column"),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Horizontal OTT Pill Tab Bar (All | Urdu/Hindi | English | Arabic | Saved | Recent)
                item(key = "ott_language_tabs") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lectures_language_row")
                    ) {
                        val langOptions = listOf(
                            LectureLanguageGroup.ALL to (if (language == AppLanguage.URDU) "سب" else "All"),
                            LectureLanguageGroup.URDU_HINDI to "Urdu / اردو",
                            LectureLanguageGroup.ENGLISH to "English",
                            LectureLanguageGroup.ARABIC to "العربية"
                        )
                        items(langOptions, key = { it.first.id }) { (group, label) ->
                            OttPillTab(
                                label = label,
                                selected = uiState.selectedTab == LectureLibraryTab.ALL_FEEDS &&
                                    uiState.selectedLanguageGroup == group,
                                onClick = {
                                    resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                    resolvedViewModel.selectLanguageGroup(group)
                                },
                                testTag = "lang_chip_${group.id}"
                            )
                        }
                        item(key = "tab_podcasts") {
                            OttPillTab(
                                label = when (language) {
                                    AppLanguage.URDU -> "پوڈکاسٹ • Podcasts"
                                    AppLanguage.ARABIC -> "بودكاست • Podcasts"
                                    AppLanguage.HINDI -> "पॉडकास्ट • Podcasts"
                                    AppLanguage.ENGLISH -> "Podcasts"
                                },
                                selected = false,
                                onClick = {
                                    val defaultLang = when (uiState.selectedLanguageGroup) {
                                        LectureLanguageGroup.URDU_HINDI -> PodcastLanguage.URDU
                                        LectureLanguageGroup.ENGLISH -> PodcastLanguage.ENGLISH
                                        LectureLanguageGroup.ARABIC -> PodcastLanguage.ARABIC
                                        else -> null
                                    }
                                    openPodcastsMode(defaultLang, null, null)
                                },
                                testTag = "tab_lectures_podcasts"
                            )
                        }
                        item(key = "tab_saved") {
                            OttPillTab(
                                label = "${AppLocalization.get("lectures_saved_favorites", language)} (${uiState.favoriteLectures.size})",
                                selected = uiState.selectedTab == LectureLibraryTab.FAVORITES,
                                onClick = { resolvedViewModel.selectTab(LectureLibraryTab.FAVORITES) },
                                testTag = "tab_lectures_favorites"
                            )
                        }
                        item(key = "tab_recent") {
                            OttPillTab(
                                label = "${AppLocalization.get("lectures_recently_watched", language)} (${uiState.recentLectures.size})",
                                selected = uiState.selectedTab == LectureLibraryTab.RECENTLY_WATCHED,
                                onClick = { resolvedViewModel.selectTab(LectureLibraryTab.RECENTLY_WATCHED) },
                                testTag = "tab_lectures_recent"
                            )
                        }
                    }
                }

                // 3. Hero Poster Carousel (centered rounded poster + peeking neighbors + Watch Now & +)
                if (uiState.selectedTab == LectureLibraryTab.ALL_FEEDS && uiState.activeVideo == null) {
                    item(key = "ott_hero_carousel") {
                        OttHeroPosterCarousel(
                            items = heroItems,
                            onWatchNow = { hero ->
                                when {
                                    hero.id == "podcast_hero_urdu" -> openPodcastsMode(PodcastLanguage.URDU, null, null)
                                    hero.id == "podcast_hero_en_ar" -> openPodcastsMode(PodcastLanguage.ENGLISH, null, null)
                                    hero.id.startsWith("series_") -> {
                                        val catId = hero.id.removePrefix("series_")
                                        val cat = LectureCategory.entries.firstOrNull { it.id == catId }
                                            ?: LectureCategory.STORIES_OF_PROPHETS
                                        resolvedViewModel.selectCategory(cat)
                                    }
                                    else -> {
                                        val vid = activeVideos.firstOrNull { it.id == hero.id }
                                        if (vid != null) resolvedViewModel.selectAndPlay(vid)
                                    }
                                }
                            },
                            onToggleSave = { hero ->
                                val vid = activeVideos.firstOrNull { it.id == hero.id }
                                if (vid != null) {
                                    resolvedViewModel.toggleFavorite(vid)
                                } else {
                                    showKeywordsSheet = true
                                }
                            },
                            carouselTag = "lectures_hero_carousel"
                        )
                    }
                }

                // 4. Active Selection Status Bar + Loaded Long-Form Videos
                if (uiState.selectedTab != LectureLibraryTab.ALL_FEEDS || hasActiveSelection) {
                    item(key = "active_feed_header") {
                        OttActiveFeedBanner(
                            uiState = uiState,
                            language = language,
                            videoCount = activeVideos.size,
                            onClearSelection = { resolvedViewModel.clearSelectionToIdle() },
                            onRefresh = { resolvedViewModel.refresh() }
                        )
                    }

                    if (uiState.isLoading && activeVideos.isEmpty()) {
                        item(key = "loading_indicator") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = OttPalette.AccentGold,
                                        strokeWidth = 3.dp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Loading verified long-form videos...",
                                        color = OttPalette.TextSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else if (activeVideos.isEmpty()) {
                        item(key = "lectures_empty_state") {
                            val emptyMsg = when {
                                uiState.searchQuery.isNotBlank() ->
                                    AppLocalization.get("lectures_empty_search_title", language)
                                uiState.selectedTab == LectureLibraryTab.FAVORITES ->
                                    "No saved lectures yet. Tap + or the bookmark icon on any long-form lecture."
                                uiState.selectedTab == LectureLibraryTab.RECENTLY_WATCHED ->
                                    "No recently watched lectures yet."
                                uiState.feedResult.status == FeedLoadStatus.ERROR_NO_CACHE ->
                                    AppLocalization.get("lectures_offline_empty", language)
                                else ->
                                    AppLocalization.get("lectures_no_topic_videos", language)
                            }
                            OttEmptyStateCard(
                                message = emptyMsg,
                                tag = "lectures_empty_state",
                                onRefresh = if (uiState.selectedTab == LectureLibraryTab.ALL_FEEDS) {
                                    { resolvedViewModel.refresh() }
                                } else null
                            )
                        }
                    } else {
                        // Horizontal OTT Poster Shelf for Latest Loaded Videos
                        item(key = "loaded_latest_rail") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OttSectionHeader(
                                    title = when (uiState.selectedTab) {
                                        LectureLibraryTab.FAVORITES -> "SAVED LECTURES"
                                        LectureLibraryTab.RECENTLY_WATCHED -> "CONTINUE WATCHING"
                                        LectureLibraryTab.ALL_FEEDS -> "LATEST LONG LECTURES"
                                    },
                                    countBadge = "${activeVideos.size} long videos"
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(activeVideos.take(16), key = { "rail_${it.id}" }) { video ->
                                        OttVideoPosterCard(
                                            title = video.title,
                                            scholarName = video.channel,
                                            thumbnailUrl = video.thumbnail,
                                            fallbackDrawable = OttPosterArt.forKey(video.channelKey),
                                            durationBadge = video.formattedDuration() ?: "LONG",
                                            isActive = uiState.activeVideo?.id == video.id,
                                            isFavorite = video.id in favoriteIds,
                                            onClick = { resolvedViewModel.selectAndPlay(video) },
                                            onToggleFavorite = { resolvedViewModel.toggleFavorite(video) },
                                            testTag = "rail_lecture_card_${video.id}"
                                        )
                                    }
                                }
                            }
                        }

                        // 2-Column Cinema Poster Grid (preserves grid_lecture_card_${video.id})
                        val pairs = activeVideos.chunked(2)
                        items(pairs, key = { pair -> "grid_row_${pair.first().id}" }) { pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                pair.forEach { video ->
                                    OttLectureGridPosterCard(
                                        video = video,
                                        isActive = uiState.activeVideo?.id == video.id,
                                        isFavorite = video.id in favoriteIds,
                                        onClick = { resolvedViewModel.selectAndPlay(video) },
                                        onToggleFavorite = { resolvedViewModel.toggleFavorite(video) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Load More Channel Batches Button
                        if (uiState.selectedTab == LectureLibraryTab.ALL_FEEDS && uiState.feedResult.hasMoreChannelBatches) {
                            item(key = "load_more_batches") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { resolvedViewModel.loadMoreChannelBatches() },
                                        enabled = !uiState.isLoadingMoreBatches,
                                        border = BorderStroke(1.dp, OttPalette.AccentGold.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .sizeIn(minHeight = 48.dp)
                                            .testTag("lectures_load_more_btn")
                                    ) {
                                        if (uiState.isLoadingMoreBatches) {
                                            CircularProgressIndicator(
                                                color = OttPalette.AccentGold,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text(
                                            text = "Load More Verified Channels (${uiState.feedResult.loadedChannelCount}/${uiState.feedResult.totalMatchingChannels})",
                                            color = OttPalette.AccentGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. ISLAMIC STORIES & SERIES Poster Carousel (Urdu, English, Arabic)
                item(key = "islamic_stories_series_rail") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OttSectionHeader(
                            title = "ISLAMIC STORIES & SERIES",
                            countBadge = "UR • EN • AR",
                            onSeeAll = { showKeywordsSheet = true },
                            seeAllTag = "lectures_stories_see_all"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lectures_categories_row")
                        ) {
                            items(OTT_SERIES_ORDERED_CATEGORIES, key = { it.id }) { cat ->
                                val isSelected = uiState.selectedCategory == cat
                                val isStorySeries = cat in setOf(
                                    LectureCategory.STORIES_OF_PROPHETS,
                                    LectureCategory.SAHABA_STORIES,
                                    LectureCategory.ISLAMIC_BATTLES,
                                    LectureCategory.ISLAMIC_CALIPHATES,
                                    LectureCategory.ISLAMIC_HISTORY,
                                    LectureCategory.SEERAH
                                )
                                OttSeriesPosterCard(
                                    title = AppLocalization.get(cat.labelKey, language),
                                    subtitle = if (isStorySeries) "Urdu • English • Arabic" else "Long-Form Lectures",
                                    badgeLabel = if (isStorySeries) "STORY SERIES" else "LECTURES",
                                    posterDrawable = OttPosterArt.forCategory(cat),
                                    isSelected = isSelected,
                                    onClick = {
                                        resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                        resolvedViewModel.selectCategory(cat)
                                    },
                                    testTag = "category_chip_${cat.id}"
                                )
                            }
                        }
                    }
                }

                // 6B. MERGED ISLAMIC PODCASTS RAIL (Urdu, English, Arabic & History Podcast Series)
                item(key = "merged_islamic_podcasts_rail") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OttSectionHeader(
                            title = if (language == AppLanguage.URDU) "اسلامی پوڈکاسٹ • ISLAMIC PODCASTS" else "ISLAMIC PODCASTS • اسلامی پوڈکاسٹ",
                            countBadge = "UR • EN • AR",
                            onSeeAll = { openPodcastsMode(null, null, null) },
                            seeAllTag = "lectures_podcasts_see_all"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lectures_merged_podcasts_row")
                        ) {
                            item(key = "merged_pod_urdu") {
                                OttSeriesPosterCard(
                                    title = if (language == AppLanguage.URDU) "اردو اسلامی پوڈکاسٹ" else "Urdu Podcasts • اردو",
                                    subtitle = "${podcastUrduProfiles.size} Scholars & Channels",
                                    badgeLabel = "PODCASTS",
                                    posterDrawable = R.drawable.img_ott_ulma_minbar,
                                    isSelected = false,
                                    onClick = { openPodcastsMode(PodcastLanguage.URDU, null, null) },
                                    testTag = "merged_podcast_card_urdu"
                                )
                            }
                            item(key = "merged_pod_english") {
                                OttSeriesPosterCard(
                                    title = if (language == AppLanguage.URDU) "انگلش اسلامی پوڈکاسٹ" else "English Podcasts",
                                    subtitle = "${podcastEnglishProfiles.size} Scholars & Channels",
                                    badgeLabel = "PODCASTS",
                                    posterDrawable = R.drawable.img_ott_podcast_studio,
                                    isSelected = false,
                                    onClick = { openPodcastsMode(PodcastLanguage.ENGLISH, null, null) },
                                    testTag = "merged_podcast_card_english"
                                )
                            }
                            item(key = "merged_pod_arabic") {
                                OttSeriesPosterCard(
                                    title = if (language == AppLanguage.URDU) "عربی اسلامی پوڈکاسٹ" else "Arabic Podcasts • بودكاست",
                                    subtitle = "${podcastArabicProfiles.size} Scholars & Channels",
                                    badgeLabel = "PODCASTS",
                                    posterDrawable = R.drawable.img_ott_seerah_madinah,
                                    isSelected = false,
                                    onClick = { openPodcastsMode(PodcastLanguage.ARABIC, null, null) },
                                    testTag = "merged_podcast_card_arabic"
                                )
                            }
                            item(key = "merged_pod_history") {
                                OttSeriesPosterCard(
                                    title = if (language == AppLanguage.URDU) "عظیم اسلامی تاریخ پوڈکاسٹ" else "Great History of Islam",
                                    subtitle = "Prophets • Sahaba • Battles",
                                    badgeLabel = "PODCAST SERIES",
                                    posterDrawable = R.drawable.img_ott_islamic_history,
                                    isSelected = false,
                                    onClick = {
                                        val greatHistory = PodcastScholarRegistry.findById("ch_great_history_of_islam")
                                        if (greatHistory != null) openPodcastsMode(greatHistory.language, greatHistory, null)
                                        else openPodcastsMode(PodcastLanguage.URDU, null, null)
                                    },
                                    testTag = "merged_podcast_card_history"
                                )
                            }
                            item(key = "merged_pod_saved") {
                                OttSeriesPosterCard(
                                    title = if (language == AppLanguage.URDU) "محفوظ پوڈکاسٹ" else "Saved Podcasts",
                                    subtitle = "Bookmarked Episodes",
                                    badgeLabel = "LIBRARY",
                                    posterDrawable = R.drawable.img_ott_podcast_studio,
                                    isSelected = false,
                                    onClick = { openPodcastsMode(null, null, PodcastLibraryTab.FAVORITES) },
                                    testTag = "merged_podcast_card_saved"
                                )
                            }
                        }
                    }
                }

                // 7. FEATURED ULMA & SCHOLARS Portrait Poster Suggestions Rail
                item(key = "featured_ulma_rail") {
                    val featuredUlma = remember(filteredChannels, language) {
                        filteredChannels.take(30).map { it.toOttSuggestion(language) }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OttSectionHeader(
                            title = "FEATURED ULMA & SCHOLARS",
                            countBadge = "${filteredChannels.size}",
                            onSeeAll = {
                                seeAllSheetTitle = "All Ulma & Scholars"
                                seeAllSheetChannels = filteredChannels.map { it.toOttSuggestion(language) }
                            },
                            seeAllTag = "lectures_ulma_see_all"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lectures_scholars_row")
                        ) {
                            items(featuredUlma, key = { "ulma_${it.id}" }) { ch ->
                                OttScholarPosterCard(
                                    channel = ch,
                                    isSelected = uiState.selectedChannelKey == ch.id,
                                    onClick = {
                                        resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                        resolvedViewModel.selectChannel(ch.id)
                                    }
                                )
                            }
                        }
                    }
                }

                // 8. ISLAMIC STORIES & HISTORY VERIFIED RSS CHANNELS (Urdu, English, Arabic)
                if (historyStoryChannels.isNotEmpty()) {
                    item(key = "history_story_channels_rail") {
                        val storySuggestions = remember(historyStoryChannels, language) {
                            historyStoryChannels.map { it.toOttSuggestion(language) }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "ISLAMIC STORIES & HISTORY CHANNELS",
                                countBadge = "${storySuggestions.size}",
                                onSeeAll = {
                                    seeAllSheetTitle = "Islamic Stories & History Channels"
                                    seeAllSheetChannels = storySuggestions
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(storySuggestions, key = { "hist_${it.id}" }) { ch ->
                                    OttScholarPosterCard(
                                        channel = ch,
                                        isSelected = uiState.selectedChannelKey == ch.id,
                                        onClick = {
                                            resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                            resolvedViewModel.selectChannel(ch.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 9. CHANNELS BY LANGUAGE
                if (uiState.selectedLanguageGroup == LectureLanguageGroup.ALL || uiState.selectedLanguageGroup == LectureLanguageGroup.URDU_HINDI) {
                    item(key = "urdu_rss_channels_rail") {
                        val urduItems = remember(urduChannels, language) {
                            urduChannels.take(24).map { it.toOttSuggestion(language) }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "URDU / HINDI CHANNELS",
                                countBadge = "${urduChannels.size}",
                                onSeeAll = {
                                    seeAllSheetTitle = "Urdu / Hindi Channels"
                                    seeAllSheetChannels = urduChannels.map { it.toOttSuggestion(language) }
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(urduItems, key = { "ur_ch_${it.id}" }) { ch ->
                                    OttScholarPosterCard(
                                        channel = ch,
                                        isSelected = uiState.selectedChannelKey == ch.id,
                                        onClick = {
                                            resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                            resolvedViewModel.selectChannel(ch.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.selectedLanguageGroup == LectureLanguageGroup.ALL || uiState.selectedLanguageGroup == LectureLanguageGroup.ENGLISH) {
                    item(key = "english_rss_channels_rail") {
                        val enItems = remember(englishChannels, language) {
                            englishChannels.take(24).map { it.toOttSuggestion(language) }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "ENGLISH CHANNELS",
                                countBadge = "${englishChannels.size}",
                                onSeeAll = {
                                    seeAllSheetTitle = "English Channels"
                                    seeAllSheetChannels = englishChannels.map { it.toOttSuggestion(language) }
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(enItems, key = { "en_ch_${it.id}" }) { ch ->
                                    OttScholarPosterCard(
                                        channel = ch,
                                        isSelected = uiState.selectedChannelKey == ch.id,
                                        onClick = {
                                            resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                            resolvedViewModel.selectChannel(ch.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.selectedLanguageGroup == LectureLanguageGroup.ALL || uiState.selectedLanguageGroup == LectureLanguageGroup.ARABIC) {
                    item(key = "arabic_rss_channels_rail") {
                        val arItems = remember(arabicChannels, language) {
                            arabicChannels.take(24).map { it.toOttSuggestion(language) }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "ARABIC CHANNELS • القنوات العربية",
                                countBadge = "${arabicChannels.size}",
                                onSeeAll = {
                                    seeAllSheetTitle = "Arabic Channels"
                                    seeAllSheetChannels = arabicChannels.map { it.toOttSuggestion(language) }
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(arItems, key = { "ar_ch_${it.id}" }) { ch ->
                                    OttScholarPosterCard(
                                        channel = ch,
                                        isSelected = uiState.selectedChannelKey == ch.id,
                                        onClick = {
                                            resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                                            resolvedViewModel.selectChannel(ch.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 10. MERGED PODCAST SCHOLARS & CHANNELS BY LANGUAGE (Full Podcast Directory Mixed In)
                if ((uiState.selectedLanguageGroup == LectureLanguageGroup.ALL || uiState.selectedLanguageGroup == LectureLanguageGroup.URDU_HINDI) && podcastUrduProfiles.isNotEmpty()) {
                    item(key = "merged_podcast_urdu_scholars_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "URDU PODCAST ULMA & CHANNELS • اردو پوڈکاسٹ",
                                countBadge = "${podcastUrduProfiles.size}",
                                onSeeAll = {
                                    seeAllPodcastSheetTitle = "Urdu Podcast Scholars & Channels"
                                    seeAllPodcastProfiles = podcastUrduProfiles
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(podcastUrduProfiles.take(24), key = { "pod_ur_${it.id}" }) { prof ->
                                    OttScholarPosterCard(
                                        channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                        onClick = { openPodcastsMode(prof.language, prof, null) }
                                    )
                                }
                            }
                        }
                    }
                }

                if ((uiState.selectedLanguageGroup == LectureLanguageGroup.ALL || uiState.selectedLanguageGroup == LectureLanguageGroup.ENGLISH) && podcastEnglishProfiles.isNotEmpty()) {
                    item(key = "merged_podcast_english_scholars_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "ENGLISH PODCAST ULMA & CHANNELS",
                                countBadge = "${podcastEnglishProfiles.size}",
                                onSeeAll = {
                                    seeAllPodcastSheetTitle = "English Podcast Scholars & Channels"
                                    seeAllPodcastProfiles = podcastEnglishProfiles
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(podcastEnglishProfiles.take(24), key = { "pod_en_${it.id}" }) { prof ->
                                    OttScholarPosterCard(
                                        channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                        onClick = { openPodcastsMode(prof.language, prof, null) }
                                    )
                                }
                            }
                        }
                    }
                }

                if ((uiState.selectedLanguageGroup == LectureLanguageGroup.ALL || uiState.selectedLanguageGroup == LectureLanguageGroup.ARABIC) && podcastArabicProfiles.isNotEmpty()) {
                    item(key = "merged_podcast_arabic_scholars_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OttSectionHeader(
                                title = "ARABIC PODCAST ULMA & CHANNELS • بودكاست عربي",
                                countBadge = "${podcastArabicProfiles.size}",
                                onSeeAll = {
                                    seeAllPodcastSheetTitle = "Arabic Podcast Scholars & Channels"
                                    seeAllPodcastProfiles = podcastArabicProfiles
                                }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(podcastArabicProfiles.take(24), key = { "pod_ar_${it.id}" }) { prof ->
                                    OttScholarPosterCard(
                                        channel = prof.toOttPodcastSuggestion(includeTestTag = false),
                                        onClick = { openPodcastsMode(prof.language, prof, null) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Top-Left "Keywords" Modal Sheet (all topic keywords + quick search keywords + long-form duration filter)
    if (showKeywordsSheet) {
        val topicKeywords = remember(uiState.selectedCategory, language) {
            OTT_SERIES_ORDERED_CATEGORIES.map { cat ->
                OttKeywordChip(
                    id = cat.id,
                    label = AppLocalization.get(cat.labelKey, language),
                    subtitle = "Long-form lectures",
                    isSelected = uiState.selectedCategory == cat,
                    testTag = "sheet_keyword_${cat.id}"
                )
            }
        }
        OttKeywordsBottomSheet(
            title = if (language == AppLanguage.URDU) "اسلامی کی ورڈز اور موضوعات" else "Islamic Keywords & Topics",
            subtitle = "Browse Islamic topics & lecture duration filters",
            topicKeywords = topicKeywords,
            quickSearchKeywords = LECTURE_QUICK_KEYWORDS,
            durationOptionsMinutes = listOf(8, 10, 15, 20),
            selectedMinMinutes = uiState.minDurationSeconds / 60,
            onSelectTopicKeyword = { kw ->
                val cat = LectureCategory.entries.firstOrNull { it.id == kw.id }
                if (cat != null) {
                    resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                    resolvedViewModel.selectCategory(cat)
                }
            },
            onSelectQuickKeyword = { term ->
                resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                if (!hasActiveSelection) {
                    resolvedViewModel.selectCategory(LectureCategory.POPULAR_SCHOLARS)
                }
                resolvedViewModel.updateSearchQuery(term)
                showSearchBar = true
            },
            onSelectDurationMinutes = { mins ->
                resolvedViewModel.selectMinDurationSeconds(mins * 60)
            },
            onClearAll = {
                resolvedViewModel.updateSearchQuery("")
                resolvedViewModel.clearSelectionToIdle()
                showSearchBar = false
            },
            onDismiss = { showKeywordsSheet = false }
        )
    }

    // See All Verified RSS Channels Modal Sheet
    if (seeAllSheetTitle != null) {
        OttSeeAllChannelsSheet(
            title = seeAllSheetTitle!!,
            channels = seeAllSheetChannels,
            onSelectChannel = { ch ->
                resolvedViewModel.selectTab(LectureLibraryTab.ALL_FEEDS)
                resolvedViewModel.selectChannel(ch.id)
            },
            onDismiss = { seeAllSheetTitle = null }
        )
    }

    // See All Merged Podcast Scholars & Channels Modal Sheet
    if (seeAllPodcastSheetTitle != null) {
        val podSuggestions = remember(seeAllPodcastProfiles) {
            seeAllPodcastProfiles.map { it.toOttPodcastSuggestion(includeTestTag = false) }
        }
        OttSeeAllChannelsSheet(
            title = seeAllPodcastSheetTitle!!,
            channels = podSuggestions,
            onSelectChannel = { ch ->
                val prof = seeAllPodcastProfiles.firstOrNull { it.id == ch.id }
                seeAllPodcastSheetTitle = null
                if (prof != null) {
                    openPodcastsMode(prof.language, prof, null)
                }
            },
            onDismiss = { seeAllPodcastSheetTitle = null }
        )
    }

    // Honest Verified Channel Directory Status Dialog (preserves lectures_directory_dialog_body)
    if (showDirectoryDialog) {
        OttDirectoryCoverageDialog(
            report = uiState.coverageReport,
            language = language,
            onDismiss = { showDirectoryDialog = false }
        )
    }
}

private fun VerifiedIslamicChannel.toOttSuggestion(appLanguage: AppLanguage): OttChannelSuggestion {
    val native = localizedName(appLanguage)
    val cachedThumb = OttThumbnailMemoryCache.get(channelId, key)
    return OttChannelSuggestion(
        id = key,
        titleNative = native,
        titleEn = nameEn,
        handle = handle,
        languageLabel = primaryLanguageGroup.shortBadge(),
        badgeLabel = handle.ifBlank { primaryLanguageGroup.shortBadge() },
        thumbnailUrl = cachedThumb,
        fallbackDrawable = OttPosterArt.forKey(key),
        testTag = "scholar_chip_$key",
        isVerified = true
    )
}

@Composable
private fun OttLectureGridPosterCard(
    video: YouTubeVideoItem,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = OttPalette.CardSurface,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) OttPalette.AccentGold else OttPalette.CardBorder
        ),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("grid_lecture_card_${video.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(Color(0xFF0B120E))
            ) {
                Image(
                    painter = painterResource(id = OttPosterArt.forKey(video.channelKey)),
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x28000000),
                                1.0f to Color(0xBB050807)
                            )
                        )
                )
                val dur = video.formattedDuration()
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xCC070D0A),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = dur ?: if (video.durationStatus == DurationVerificationStatus.CONFIRMED_LONG_FORM) "LONG" else "VIDEO",
                        color = OttPalette.AccentEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0x99060B09))
                        .clickable(onClick = onToggleFavorite)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isFavorite) OttPalette.AccentGold else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                val activeLang = com.example.ui.theme.LocalAppSettings.current.language
                Text(
                    text = video.title,
                    style = com.example.ui.theme.adaptiveUrduTextStyle(
                        text = video.title,
                        base = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        activeLanguage = activeLang,
                        fontSizeSp = 12f,
                        nonUrduLineHeightSp = 16f,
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
                    Text(
                        text = video.channel,
                        style = com.example.ui.theme.adaptiveUrduTextStyle(
                            text = video.channel,
                            base = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            activeLanguage = activeLang,
                            fontSizeSp = 10f,
                            urduLineHeightMultiplier = 1.9f
                        ),
                        color = OttPalette.AccentGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun OttLecturePlayerPanel(
    video: YouTubeVideoItem,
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
                videoId = video.id,
                language = language,
                autoplay = true,
                onFallbackRequested = onOpenExternal,
                onDurationDetected = onDurationVerified,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("in_app_lecture_player")
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OttPalette.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = video.channel,
                            style = MaterialTheme.typography.labelMedium,
                            color = OttPalette.AccentGold
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save lecture",
                            tint = if (isFavorite) OttPalette.AccentGold else OttPalette.TextPrimary
                        )
                    }
                    IconButton(onClick = onOpenExternal) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Open in YouTube",
                            tint = OttPalette.TextSecondary
                        )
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
}

@Composable
private fun OttActiveFeedBanner(
    uiState: LecturesUiState,
    language: AppLanguage,
    videoCount: Int,
    onClearSelection: () -> Unit,
    onRefresh: () -> Unit
) {
    val label = when {
        uiState.selectedTab == LectureLibraryTab.FAVORITES ->
            AppLocalization.get("lectures_saved_favorites", language)
        uiState.selectedTab == LectureLibraryTab.RECENTLY_WATCHED ->
            AppLocalization.get("lectures_recently_watched", language)
        uiState.selectedChannelKey != null -> {
            YouTubeRepository.VERIFIED_CHANNELS.firstOrNull { it.key == uiState.selectedChannelKey }
                ?.localizedName(language) ?: uiState.selectedChannelKey
        }
        uiState.selectedCategory != null -> AppLocalization.get(uiState.selectedCategory.labelKey, language)
        else -> "Islamic Lectures"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = OttPalette.CardSurfaceElevated,
        border = BorderStroke(1.dp, OttPalette.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = OttPalette.AccentEmerald,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = OttPalette.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$videoCount videos • ${uiState.minDurationSeconds / 60}+ min",
                    color = OttPalette.TextSecondary,
                    fontSize = 11.sp
                )
            }
            if (uiState.selectedTab == LectureLibraryTab.ALL_FEEDS) {
                IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = OttPalette.AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onClearSelection, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = OttPalette.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OttEmptyStateCard(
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
private fun OttDirectoryCoverageDialog(
    report: ChannelDirectoryCoverageReport,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OttPalette.SheetBg,
        titleContentColor = OttPalette.TextPrimary,
        textContentColor = OttPalette.TextSecondary,
        title = {
            Text(
                text = "Islamic Channels Directory",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("lectures_directory_dialog_body")
            ) {
                Text(
                    text = "Islamic channels available: ${report.totalVerified}",
                    color = OttPalette.AccentEmerald,
                    fontWeight = FontWeight.Bold
                )
                Text("• Urdu / Hindi channels: ${report.urduHindiVerified}")
                Text("• English channels: ${report.englishVerified}")
                Text("• Arabic channels: ${report.arabicVerified}")
                Text("• Focused on full-length Islamic lectures & series.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = AppLocalization.get("close", language),
                    color = OttPalette.AccentGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

private fun YouTubeVideoItem.formattedDuration(): String? {
    val secs = durationSeconds ?: return null
    if (secs <= 0) return null
    val h = secs / 3600
    val m = (secs % 3600) / 60
    val s = secs % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}

private fun openExternalYouTube(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
