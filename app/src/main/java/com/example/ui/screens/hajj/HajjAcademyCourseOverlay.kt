package com.example.ui.screens.hajj

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.hajj.*
import com.example.data.model.AppLanguage
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.Feature3DBannerStrip
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.NoorTopBar
import com.example.ui.screens.MoreFeaturesVisualThemeResolver

sealed interface HajjAcademyRoute {
    data object Hub : HajjAcademyRoute
    data class StageBrowser(val stageNumber: Int) : HajjAcademyRoute
    data class LessonReader(val lessonId: String, val returnStageNumber: Int) : HajjAcademyRoute
    data object ComparativeFiqh : HajjAcademyRoute
    data object DuaAcademy : HajjAcademyRoute
    data object ReferencesAndOfficial : HajjAcademyRoute
}

@Composable
fun HajjAcademyCourseOverlay(
    language: AppLanguage,
    selectedSchool: FiqhSchool,
    initialRoute: HajjAcademyRoute,
    onSelectSchool: (FiqhSchool) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        HajjAcademyStorage.init(context)
    }

    val progress by HajjAcademyStorage.state.collectAsStateWithLifecycle()
    val stages = remember { HajjAcademyDataLoader.loadAllStages(context) }
    val allLessons = remember(stages) { stages.flatMap { it.lessons } }
    val fiqhIssues = remember { HajjAcademyDataLoader.loadComparativeFiqhIssues(context) }
    val academyDuas = remember { HajjAcademyDataLoader.loadAcademyDuas(context) }
    val referenceBooks = remember { HajjAcademyDataLoader.loadReferenceBooks(context) }
    val officialNotices = remember { HajjAcademyDataLoader.loadOfficialNotices(context) }

    var route by remember(initialRoute) { mutableStateOf(initialRoute) }

    val navigateBack: () -> Unit = {
        when (val r = route) {
            is HajjAcademyRoute.Hub -> onClose()
            is HajjAcademyRoute.LessonReader -> route = HajjAcademyRoute.StageBrowser(r.returnStageNumber)
            is HajjAcademyRoute.StageBrowser,
            is HajjAcademyRoute.ComparativeFiqh,
            is HajjAcademyRoute.DuaAcademy,
            is HajjAcademyRoute.ReferencesAndOfficial -> {
                if (initialRoute == HajjAcademyRoute.Hub) route = HajjAcademyRoute.Hub else onClose()
            }
        }
    }

    BackHandler(onBack = navigateBack)

    val topTitle = when (val r = route) {
        is HajjAcademyRoute.Hub -> HajjAcademyStrings.academyTitle(language)
        is HajjAcademyRoute.StageBrowser -> stages.firstOrNull { it.stageNumber == r.stageNumber }
            ?.title?.get(language) ?: HajjAcademyStrings.academyTitle(language)
        is HajjAcademyRoute.LessonReader -> allLessons.firstOrNull { it.id == r.lessonId }
            ?.title?.get(language) ?: HajjAcademyStrings.academyTitle(language)
        is HajjAcademyRoute.ComparativeFiqh -> stages.firstOrNull { it.stageNumber == 5 }
            ?.title?.get(language) ?: HajjAcademyStrings.academyTitle(language)
        is HajjAcademyRoute.DuaAcademy -> stages.firstOrNull { it.stageNumber == 6 }
            ?.title?.get(language) ?: HajjAcademyStrings.academyTitle(language)
        is HajjAcademyRoute.ReferencesAndOfficial -> HajjAcademyStrings.referencesAndOfficialBtn(language)
    }

    AppDirectionProvider(language = language) {
    Scaffold(
        topBar = {
            NoorTopBar(
                title = topTitle,
                language = language,
                onBackClick = navigateBack
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("hajj_academy_overlay")
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
            ) {
                when (val r = route) {
                    is HajjAcademyRoute.Hub -> HajjAcademyHubView(
                        language = language,
                        stages = stages,
                        totalLessons = allLessons.size,
                        totalFiqh = fiqhIssues.size,
                        totalDuas = academyDuas.size,
                        progress = progress,
                        onOpenStage = { stageNum ->
                            route = when (stageNum) {
                                5 -> HajjAcademyRoute.ComparativeFiqh
                                6 -> HajjAcademyRoute.DuaAcademy
                                else -> HajjAcademyRoute.StageBrowser(stageNum)
                            }
                        },
                        onOpenLesson = { lessonId, stageNum ->
                            HajjAcademyStorage.recordLessonOpened(context, lessonId)
                            route = HajjAcademyRoute.LessonReader(lessonId, stageNum)
                        },
                        onOpenReferences = { route = HajjAcademyRoute.ReferencesAndOfficial }
                    )

                    is HajjAcademyRoute.StageBrowser -> {
                        val stage = stages.firstOrNull { it.stageNumber == r.stageNumber }
                        if (stage != null) {
                            HajjAcademyStageBrowserView(
                                language = language,
                                stage = stage,
                                progress = progress,
                                onOpenLesson = { lesson ->
                                    HajjAcademyStorage.recordLessonOpened(context, lesson.id)
                                    route = HajjAcademyRoute.LessonReader(lesson.id, stage.stageNumber)
                                }
                            )
                        }
                    }

                    is HajjAcademyRoute.LessonReader -> {
                        val lesson = allLessons.firstOrNull { it.id == r.lessonId }
                        if (lesson != null) {
                            val stageLessons = stages.firstOrNull { it.stageNumber == lesson.stageNumber }?.lessons.orEmpty()
                            val idx = stageLessons.indexOfFirst { it.id == lesson.id }
                            HajjAcademyLessonReaderView(
                                language = language,
                                lesson = lesson,
                                selectedSchool = selectedSchool,
                                progress = progress,
                                hasPrev = idx > 0,
                                hasNext = idx in 0 until stageLessons.lastIndex,
                                onSelectSchool = onSelectSchool,
                                onToggleStudied = { HajjAcademyStorage.toggleLessonStudied(context, lesson.id) },
                                onToggleBookmark = { HajjAcademyStorage.toggleLessonBookmark(context, lesson.id) },
                                onAdjustFont = { delta -> HajjAcademyStorage.adjustTextScale(context, delta) },
                                onPrev = {
                                    if (idx > 0) {
                                        val prev = stageLessons[idx - 1]
                                        HajjAcademyStorage.recordLessonOpened(context, prev.id)
                                        route = HajjAcademyRoute.LessonReader(prev.id, lesson.stageNumber)
                                    }
                                },
                                onNext = {
                                    if (idx in 0 until stageLessons.lastIndex) {
                                        val next = stageLessons[idx + 1]
                                        HajjAcademyStorage.recordLessonOpened(context, next.id)
                                        route = HajjAcademyRoute.LessonReader(next.id, lesson.stageNumber)
                                    }
                                }
                            )
                        }
                    }

                    is HajjAcademyRoute.ComparativeFiqh -> HajjComparativeFiqhView(
                        language = language,
                        issues = fiqhIssues,
                        selectedSchool = selectedSchool,
                        bookmarkedIds = progress.bookmarkedFiqhIds,
                        onSelectSchool = onSelectSchool,
                        onToggleBookmark = { HajjAcademyStorage.toggleFiqhBookmark(context, it) }
                    )

                    is HajjAcademyRoute.DuaAcademy -> HajjAcademyDuaListView(
                        language = language,
                        duas = academyDuas
                    )

                    is HajjAcademyRoute.ReferencesAndOfficial -> HajjReferencesAndOfficialView(
                        language = language,
                        books = referenceBooks,
                        notices = officialNotices
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun HajjAcademyHubView(
    language: AppLanguage,
    stages: List<HajjAcademyStageMeta>,
    totalLessons: Int,
    totalFiqh: Int,
    totalDuas: Int,
    progress: HajjAcademyProgressState,
    onOpenStage: (Int) -> Unit,
    onOpenLesson: (lessonId: String, stageNumber: Int) -> Unit,
    onOpenReferences: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val searchResults = remember(searchQuery, language) {
        if (searchQuery.isBlank()) emptyList()
        else HajjAcademyDataLoader.searchAcademy(context, searchQuery, language)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_academy_hub_list")
    ) {
        item(key = "hub_hero") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Feature3DBannerStrip(
                        artworkRes = R.drawable.img_kaaba_header,
                        badgeText = "8 Stages",
                        title = HajjAcademyStrings.academyTitle(language),
                        subtitle = HajjAcademyStrings.academyBannerSubtitle(language),
                        contentDescription = HajjAcademyStrings.academyTitle(language),
                        height = 68.dp
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = HajjAcademyStrings.progressLabel(language),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${progress.studiedLessonIds.size} / $totalLessons",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("hajj_academy_progress_count")
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = {
                                if (totalLessons <= 0) 0f
                                else (progress.studiedLessonIds.size.toFloat() / totalLessons.toFloat()).coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        progress.lastOpenedLessonId?.let { lastId ->
                            val lastLesson = remember(lastId) { HajjAcademyDataLoader.getLessonById(context, lastId) }
                            if (lastLesson != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                FilledTonalButton(
                                    onClick = { onOpenLesson(lastLesson.id, lastLesson.stageNumber) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("hajj_academy_resume_btn")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${HajjAcademyStrings.continueStudying(language)}: ${lastLesson.title.get(language)}",
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "hub_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                placeholder = { Text(HajjAcademyStrings.searchHint(language)) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hajj_academy_search_input")
            )
        }

        if (searchQuery.isNotBlank()) {
            if (searchResults.isEmpty()) {
                item(key = "search_empty") {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = HajjAcademyStrings.noSearchResults(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(searchResults, key = { "${it.kind}_${it.id}" }) { hit ->
                    Card(
                        onClick = {
                            when (hit.kind) {
                                "LESSON" -> onOpenLesson(hit.id, hit.stageNumber)
                                "FIQH" -> onOpenStage(5)
                                "DUA" -> onOpenStage(6)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hajj_search_hit_${hit.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AssistChip(
                                    onClick = {},
                                    label = { Text("${hit.kind} • S${hit.stageNumber}", style = MaterialTheme.typography.labelSmall) }
                                )
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = hit.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = hit.snippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        } else {
            items(stages, key = { it.id }) { stage ->
                val countBadge = when (stage.stageNumber) {
                    5 -> "$totalFiqh ${HajjAcademyStrings.issuesUnit(language)}"
                    6 -> "$totalDuas ${HajjAcademyStrings.duasUnit(language)}"
                    else -> {
                        val studiedInStage = stage.lessons.count { progress.studiedLessonIds.contains(it.id) }
                        "$studiedInStage/${stage.lessons.size} ${HajjAcademyStrings.lessonsUnit(language)}"
                    }
                }
                val stageArt = remember(stage.stageNumber) {
                    MoreFeaturesVisualThemeResolver.resolveHajjArtwork(stage.title.en)
                }
                Card(
                    onClick = { onOpenStage(stage.stageNumber) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.9.dp, Feature3DGoldBorder.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hajj_academy_stage_${stage.stageNumber}")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Feature3DBannerStrip(
                            artworkRes = stageArt,
                            badgeText = countBadge,
                            title = stage.title.get(language),
                            contentDescription = stage.title.get(language),
                            height = 52.dp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = stage.subtitle.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item(key = "hub_refs_official") {
                OutlinedCard(
                    onClick = onOpenReferences,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hajj_academy_refs_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryBooks,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = HajjAcademyStrings.referencesAndOfficialBtn(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = HajjAcademyStrings.officialSeparationSub(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item(key = "hub_non_fatwa") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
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
        }
    }
}

@Composable
private fun HajjAcademyStageBrowserView(
    language: AppLanguage,
    stage: HajjAcademyStageMeta,
    progress: HajjAcademyProgressState,
    onOpenLesson: (HajjAcademyLesson) -> Unit
) {
    val groupedModules = remember(stage) {
        val map = LinkedHashMap<String, MutableList<HajjAcademyLesson>>()
        stage.lessons.forEach { l ->
            map.getOrPut(l.moduleId) { mutableListOf() }.add(l)
        }
        map.values.toList()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("hajj_stage_browser_${stage.stageNumber}")
    ) {
        item(key = "stage_intro_hdr") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stage.title.get(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stage.subtitle.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        groupedModules.forEach { moduleLessons ->
            val first = moduleLessons.first()
            if (first.moduleTitle.get(language).isNotBlank()) {
                item(key = "mod_${first.moduleId}") {
                    Text(
                        text = first.moduleTitle.get(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            items(moduleLessons, key = { it.id }) { lesson ->
                val isStudied = progress.studiedLessonIds.contains(lesson.id)
                val isBookmarked = progress.bookmarkedLessonIds.contains(lesson.id)
                Card(
                    onClick = { onOpenLesson(lesson) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isStudied) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(0.7.dp, Feature3DGoldBorder.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hajj_lesson_card_${lesson.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isStudied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isStudied) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = HajjAcademyStrings.studiedDone(language),
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${lesson.lessonNumber}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title.get(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = lesson.summary.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = HajjAcademyStrings.bookmarkedLabel(language),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
