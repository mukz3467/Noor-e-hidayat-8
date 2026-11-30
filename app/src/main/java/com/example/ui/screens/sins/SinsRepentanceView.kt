package com.example.ui.screens.sins

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.sins.RepentanceTopic
import com.example.data.sins.SinsEncyclopediaRepository
import com.example.localization.AppLocalization
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.resolveArabicFontFamily

@Composable
fun SinsRepentanceView(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val settings = LocalAppSettings.current
    val arabicFamily = resolveArabicFontFamily(settings.arabicFontOption)

    val topics = remember {
        SinsEncyclopediaRepository.getRepentanceTopics(context)
    }
    var expandedTopicId by remember { mutableStateOf(topics.firstOrNull()?.id) }

    val openUrlSafe: (String) -> Unit = { url ->
        runCatching { uriHandler.openUri(url) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("sins_repentance_list")
    ) {
        // Mercy & Hope Hero Banner (Surah Az-Zumar 39:53)
        item(key = "mercy_hero") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().testTag("sins_repentance_hero")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SelfImprovement,
                            contentDescription = AppLocalization.get("sins_repentance_banner_title", language),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = AppLocalization.get("sins_repentance_banner_title", language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = arabicFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 20.sp,
                            lineHeight = 36.sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Right
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppLocalization.get("sins_repentance_banner_sub", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(items = topics, key = { it.id }) { topic ->
            val isExpanded = expandedTopicId == topic.id
            RepentanceTopicCard(
                topic = topic,
                language = language,
                expanded = isExpanded,
                onToggle = {
                    expandedTopicId = if (isExpanded) null else topic.id
                },
                onOpenUrl = openUrlSafe
            )
        }

        item(key = "repentance_bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepentanceTopicCard(
    topic: RepentanceTopic,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 2.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("repentance_topic_card_${topic.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${topic.order}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title.get(language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = topic.summary.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) 4 else 2
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                // Lazy evidence resolution only when expanded (4GB RAM friendly)
                val quranCitations = remember(topic.id) {
                    SinsEncyclopediaRepository.getQuranCitations(context, topic.quranRefSpecs)
                }
                val hadithCitations = remember(topic.id) {
                    SinsEncyclopediaRepository.getHadithCitations(context, topic.hadithIds)
                }
                val steps = topic.actionSteps.get(language)

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text(
                        text = topic.detailedGuidance.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (steps.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                steps.forEachIndexed { idx, step ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text(
                                            text = "${idx + 1}. ",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    quranCitations.forEach { citation ->
                        SinQuranCitationCard(
                            citation = citation,
                            language = language,
                            onOpenUrl = onOpenUrl
                        )
                    }

                    hadithCitations.forEach { hadith ->
                        SinHadithCitationCard(
                            citation = hadith,
                            language = language,
                            onOpenUrl = onOpenUrl
                        )
                    }

                    if (topic.sourceLinks.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            topic.sourceLinks.forEachIndexed { idx, link ->
                                AssistChip(
                                    onClick = { onOpenUrl(link.url) },
                                    label = { Text(link.title, style = MaterialTheme.typography.labelMedium) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = link.title,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("repentance_source_${topic.id}_$idx")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
