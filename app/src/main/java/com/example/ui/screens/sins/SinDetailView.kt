package com.example.ui.screens.sins

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.sins.*
import com.example.localization.AppLocalization
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.resolveArabicFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SinDetailView(
    sinId: String,
    language: AppLanguage,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onSelectRelatedSin: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val settings = LocalAppSettings.current
    val arabicFamily = resolveArabicFontFamily(settings.arabicFontOption)

    BackHandler(onBack = onBack)

    LaunchedEffect(sinId) {
        SinsPreferencesStore.recordRecentlyViewed(context, sinId)
    }

    val entry = remember(sinId) {
        SinsEncyclopediaRepository.getEntryDetail(context, sinId)
    }

    if (entry == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.fillMaxSize().padding(24.dp)
        ) {
            Text(
                text = AppLocalization.get("sins_no_search_results", language),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val quranCitations = remember(entry.id) {
        SinsEncyclopediaRepository.getQuranCitations(context, entry.quranRefSpecs)
    }
    val hadithCitations = remember(entry.id) {
        SinsEncyclopediaRepository.getHadithCitations(context, entry.hadithIds)
    }
    val relatedSummaries = remember(entry.id) {
        SinsEncyclopediaRepository.getRelatedSummaries(context, entry)
    }

    val openUrlSafe: (String) -> Unit = { url ->
        runCatching { uriHandler.openUri(url) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("sin_detail_list_${entry.id}")
    ) {
        // 1. Identity Header Card (Arabic, Urdu, English, Hindi names + Category + Classification)
        item(key = "header") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth().testTag("sin_detail_header")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SinClassificationBadge(entry.classification, language)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = entry.category.title(language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sin_detail_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove bookmark" else "Save bookmark",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = entry.arabicName,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = arabicFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 24.sp,
                            lineHeight = 38.sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = entry.primaryName(language),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val altNames = buildList {
                        if (language != AppLanguage.URDU && entry.urduName.isNotBlank()) add(entry.urduName)
                        if (language != AppLanguage.ENGLISH && entry.englishName.isNotBlank()) add(entry.englishName)
                        if (language != AppLanguage.HINDI && entry.hindiName.isNotBlank()) add(entry.hindiName)
                    }.joinToString("  •  ")

                    if (altNames.isNotBlank()) {
                        Text(
                            text = altNames,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (entry.subcategoryLabel.hasTranslationFor(language)) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = entry.subcategoryLabel.get(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 2. Definition & Detailed Explanation
        item(key = "definition") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_definition", language),
                icon = Icons.AutoMirrored.Filled.MenuBook,
                initiallyExpanded = true,
                testTag = "sin_sec_definition"
            ) {
                Text(
                    text = entry.definition.get(language),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = entry.explanation.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 3. Realistic Everyday Examples
        item(key = "examples") {
            val exampleItems = entry.examples.get(language)
            if (exampleItems.isNotEmpty()) {
                SinExpandableSectionCard(
                    title = AppLocalization.get("sins_sec_examples", language),
                    icon = Icons.Default.Checklist,
                    initiallyExpanded = true,
                    testTag = "sin_sec_examples"
                ) {
                    exampleItems.forEachIndexed { idx, ex ->
                        BulletItemRow(index = idx + 1, text = ex)
                    }
                }
            }
        }

        // 4. Why Islam Prohibits It
        item(key = "why_prohibited") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_why_prohibited", language),
                icon = Icons.Default.Lightbulb,
                initiallyExpanded = true,
                testTag = "sin_sec_why_prohibited"
            ) {
                Text(
                    text = entry.whyProhibited.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 5. Classification & Scholarly Basis
        item(key = "classification") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_classification", language),
                icon = Icons.Default.Balance,
                initiallyExpanded = true,
                testTag = "sin_sec_classification"
            ) {
                SinClassificationBadge(entry.classification, language)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = entry.classificationEvidence.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 6. Quranic Evidence
        item(key = "quran") {
            SinExpandableSectionCard(
                title = "${AppLocalization.get("sins_sec_quran", language)} (${quranCitations.size})",
                icon = Icons.Default.Book,
                initiallyExpanded = true,
                testTag = "sin_sec_quran"
            ) {
                if (quranCitations.isEmpty()) {
                    Text(
                        text = AppLocalization.get("sins_no_direct_reference", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        quranCitations.forEach { citation ->
                            SinQuranCitationCard(
                                citation = citation,
                                language = language,
                                onOpenUrl = openUrlSafe
                            )
                        }
                    }
                }
            }
        }

        // 7. Authentic Hadith Evidence
        item(key = "hadith") {
            SinExpandableSectionCard(
                title = "${AppLocalization.get("sins_sec_hadith", language)} (${hadithCitations.size})",
                icon = Icons.Default.FormatQuote,
                initiallyExpanded = true,
                testTag = "sin_sec_hadith"
            ) {
                if (hadithCitations.isEmpty()) {
                    Text(
                        text = AppLocalization.get("sins_no_direct_reference", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        hadithCitations.forEach { hadith ->
                            SinHadithCitationCard(
                                citation = hadith,
                                language = language,
                                onOpenUrl = openUrlSafe
                            )
                        }
                    }
                }
            }
        }

        // 8. Worldly Consequences & Legal Disclaimer
        item(key = "worldly") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_worldly", language),
                icon = Icons.Default.Gavel,
                initiallyExpanded = false,
                testTag = "sin_sec_worldly"
            ) {
                Text(
                    text = entry.worldlyConsequences.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.30f))
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Judicial authority notice",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppLocalization.get("sins_judicial_notice", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // 9. Afterlife Warnings
        item(key = "afterlife") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_afterlife", language),
                icon = Icons.Default.ReportProblem,
                initiallyExpanded = false,
                accentColor = MaterialTheme.colorScheme.error,
                testTag = "sin_sec_afterlife"
            ) {
                Text(
                    text = entry.afterlifeWarnings.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 10. Impact on Individual, Family & Society
        item(key = "impact") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_impact", language),
                icon = Icons.Default.Groups,
                initiallyExpanded = false,
                testTag = "sin_sec_impact"
            ) {
                Text(
                    text = entry.impactOnIndividualFamilySociety.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 11. Practical Prevention Methods
        item(key = "prevention") {
            val steps = entry.preventionSteps.get(language)
            if (steps.isNotEmpty()) {
                SinExpandableSectionCard(
                    title = AppLocalization.get("sins_sec_prevention", language),
                    icon = Icons.Default.Shield,
                    initiallyExpanded = false,
                    testTag = "sin_sec_prevention"
                ) {
                    steps.forEachIndexed { idx, step ->
                        BulletItemRow(index = idx + 1, text = step)
                    }
                }
            }
        }

        // 12. Repentance (Tawbah) Procedure
        item(key = "repentance") {
            val steps = entry.repentanceSteps.get(language)
            if (steps.isNotEmpty()) {
                SinExpandableSectionCard(
                    title = AppLocalization.get("sins_sec_repentance", language),
                    icon = Icons.Default.SelfImprovement,
                    initiallyExpanded = true,
                    accentColor = MaterialTheme.colorScheme.primary,
                    testTag = "sin_sec_repentance"
                ) {
                    steps.forEachIndexed { idx, step ->
                        BulletItemRow(index = idx + 1, text = step)
                    }
                }
            }
        }

        // 13. Restoring People's Rights
        item(key = "restitution") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_restitution", language),
                icon = Icons.Default.Handshake,
                initiallyExpanded = false,
                testTag = "sin_sec_restitution"
            ) {
                Text(
                    text = entry.restitutionGuidance.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 14. Scholarly Explanations & Differences
        item(key = "scholarly") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_scholarly", language),
                icon = Icons.Default.School,
                initiallyExpanded = false,
                testTag = "sin_sec_scholarly"
            ) {
                Text(
                    text = entry.scholarlyNotes.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 15. Verification Status Checklist & Source Links
        item(key = "sources") {
            SinExpandableSectionCard(
                title = AppLocalization.get("sins_sec_sources", language),
                icon = Icons.Default.Verified,
                initiallyExpanded = false,
                testTag = "sin_sec_sources"
            ) {
                val v = entry.verificationStatus
                VerificationCheckRow(AppLocalization.get("sins_ver_quran", language), v.verifiedAgainstQuran)
                VerificationCheckRow(AppLocalization.get("sins_ver_hadith", language), v.verifiedAgainstHadith)
                VerificationCheckRow(AppLocalization.get("sins_ver_class", language), v.scholarlyClassificationChecked)
                VerificationCheckRow(AppLocalization.get("sins_ver_trans", language), v.translationChecked)
                VerificationCheckRow(AppLocalization.get("sins_ver_ready", language), v.readyForPublication)

                if (entry.sourceLinks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        entry.sourceLinks.forEachIndexed { idx, link ->
                            AssistChip(
                                onClick = { openUrlSafe(link.url) },
                                label = {
                                    Text(
                                        text = link.title,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = link.title,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sin_source_link_$idx")
                            )
                        }
                    }
                }
            }
        }

        // 16. Related Entries
        if (relatedSummaries.isNotEmpty()) {
            item(key = "related") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth().testTag("sin_sec_related")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = AppLocalization.get("sins_sec_related", language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            relatedSummaries.forEach { rel ->
                                SuggestionChip(
                                    onClick = { onSelectRelatedSin(rel.id) },
                                    label = {
                                        Text(
                                            text = rel.primaryName(language),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("sin_related_chip_${rel.id}")
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BulletItemRow(
    index: Int,
    text: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = "$index",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VerificationCheckRow(
    label: String,
    checked: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        Icon(
            imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = label,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
