package com.example.ui.screens.hajj

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.hajj.GuideSectionTab
import com.example.data.hajj.HajjAcademyDataLoader
import com.example.data.hajj.HajjAcademyStorage
import com.example.data.hajj.HajjGuideRepository
import com.example.data.model.AppLanguage
import com.example.data.repository.DuaAudioPlayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.example.localization.AppLocalization
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.Feature3DBannerStrip
import com.example.ui.components.NoorTopBar
import com.example.ui.components.noorSelectableChipColors
import com.example.ui.screens.MoreFeaturesVisualThemeResolver

@Composable
fun HajjUmrahScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        HajjGuideRepository.init(context)
        HajjAcademyStorage.init(context)
    }
    DisposableEffect(Unit) {
        onDispose { DuaAudioPlayer.stop() }
    }

    val state by HajjGuideRepository.state.collectAsStateWithLifecycle()
    val academyProgress by HajjAcademyStorage.state.collectAsStateWithLifecycle()
    val totalAcademyLessons = remember { HajjAcademyDataLoader.getAllLessons(context).size }
    var activeTab by rememberSaveable { mutableStateOf(GuideSectionTab.RITUALS) }
    var academyOverlayRoute by remember { mutableStateOf<HajjAcademyRoute?>(null) }

    AppDirectionProvider(language = language) {
    academyOverlayRoute?.let { currentRoute ->
        HajjAcademyCourseOverlay(
            language = language,
            selectedSchool = state.selectedSchool,
            initialRoute = currentRoute,
            onSelectSchool = { HajjGuideRepository.setSchool(context, it) },
            onClose = { academyOverlayRoute = null }
        )
        return@AppDirectionProvider
    }

    val tabs = listOf(
        GuideSectionTab.INTRO to Triple("hajj_tab_intro", Icons.Default.MenuBook, "hajj_tab_intro"),
        GuideSectionTab.IHRAM to Triple("hajj_tab_ihram", Icons.Default.Checkroom, "hajj_tab_ihram"),
        GuideSectionTab.RITUALS to Triple("hajj_tab_rituals", Icons.Default.Map, "hajj_tab_rituals"),
        GuideSectionTab.DUAS to Triple("hajj_tab_duas", Icons.Default.VolunteerActivism, "hajj_tab_duas"),
        GuideSectionTab.PRACTICAL to Triple("hajj_tab_practical", Icons.Default.Checklist, "hajj_tab_practical")
    )

    Scaffold(
        topBar = {
            NoorTopBar(
                title = AppLocalization.get("hajj_umrah_guide", language),
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
            ) {
                val goldAccent = Color(0xFFE5C158)
                val deepEmerald = Color(0xFF062C20)
                val richTeal = Color(0xFF0D4A35)
                Card(
                    onClick = { academyOverlayRoute = HajjAcademyRoute.Hub },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = deepEmerald),
                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.65f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("hajj_open_academy_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(deepEmerald, richTeal)))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = goldAccent.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.7f)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = HajjAcademyStrings.academyTitle(language),
                                    tint = goldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = HajjAcademyStrings.academyTitle(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "${HajjAcademyStrings.openAcademyBtn(language)} • ${academyProgress.studiedLessonIds.size}/$totalAcademyLessons",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = goldAccent,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(tabs) { (tab, meta) ->
                        val (titleKey, icon, tag) = meta
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = { Text(AppLocalization.get(titleKey, language)) },
                            colors = noorSelectableChipColors(),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(tag)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activeTab) {
                        GuideSectionTab.INTRO -> HajjIntroTab(
                            language = language,
                            state = state,
                            onSelectSchool = { HajjGuideRepository.setSchool(context, it) },
                            onOpenAcademyRoute = { academyOverlayRoute = it }
                        )
                        GuideSectionTab.IHRAM -> HajjIhramTab(
                            language = language,
                            state = state,
                            onOpenAcademyRoute = { academyOverlayRoute = it }
                        )
                        GuideSectionTab.RITUALS -> HajjRitualsTab(
                            language = language,
                            state = state,
                            onSelectMode = { HajjGuideRepository.setMode(context, it) },
                            onSelectSubType = { HajjGuideRepository.setSubType(context, it) },
                            onSelectSchool = { HajjGuideRepository.setSchool(context, it) },
                            onToggleStepComplete = { HajjGuideRepository.toggleStepCompleted(context, it) },
                            onOpenAcademyRoute = { academyOverlayRoute = it }
                        )
                        GuideSectionTab.DUAS -> HajjDuasTab(language = language)
                        GuideSectionTab.PRACTICAL -> HajjPracticalTab(
                            language = language,
                            state = state,
                            onToggleChecklist = { HajjGuideRepository.toggleChecklistItem(context, it) },
                            onAddCustomChecklist = { cat, title -> HajjGuideRepository.addCustomChecklistItem(context, cat, title) },
                            onDeleteCustomChecklist = { HajjGuideRepository.deleteCustomChecklistItem(context, it) },
                            onSaveNote = { title, content, noteId ->
                                HajjGuideRepository.savePersonalNote(context, title, content, null, noteId)
                            },
                            onDeleteNote = { HajjGuideRepository.deletePersonalNote(context, it) }
                        )
                    }
                }
            }
        }
    }
    }
}
