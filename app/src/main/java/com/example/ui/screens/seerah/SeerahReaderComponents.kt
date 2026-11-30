package com.example.ui.screens.seerah

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.seerah.SeerahDeepLesson
import com.example.data.seerah.SeerahDeepSection
import com.example.data.seerah.SeerahInlineReference
import com.example.data.seerah.SeerahLinkType
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
fun SeerahReaderToolbarCard(
    deepLesson: SeerahDeepLesson,
    language: AppLanguage,
    textScale: Float,
    onChangeTextScale: (Float) -> Unit,
    onOpenToc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagesLabel = seerahBooksLoc(
        language,
        "~${deepLesson.estimatedPages} Reading Pages • ${deepLesson.sections.size} Sections",
        "تقریباً ${deepLesson.estimatedPages} صفحات • ${deepLesson.sections.size} تفصیلی ابواب",
        "نحو ${deepLesson.estimatedPages} صفحة قراءة • ${deepLesson.sections.size} محوراً",
        "लगभग ${deepLesson.estimatedPages} पृष्ठ • ${deepLesson.sections.size} विस्तृत खंड"
    )
    val timeLabel = seerahBooksLoc(
        language,
        "~${deepLesson.readingTimeMinutes} min read",
        "تقریباً ${deepLesson.readingTimeMinutes} منٹ مطالعہ",
        "نحو ${deepLesson.readingTimeMinutes} دقيقة قراءة",
        "लगभग ${deepLesson.readingTimeMinutes} मिनट अध्ययन"
    )

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seerah_reader_toolbar")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = pagesLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = onOpenToc,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("seerah_toc_open_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatListBulleted,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = seerahBooksLoc(
                            language,
                            "Contents (${deepLesson.sections.size})",
                            "فہرستِ ابواب (${deepLesson.sections.size})",
                            "فهرس الفصل (${deepLesson.sections.size})",
                            "विषय-सूची (${deepLesson.sections.size})"
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { onChangeTextScale((textScale - 0.10f).coerceAtLeast(0.85f)) },
                        enabled = textScale > 0.86f,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seerah_text_smaller_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.TextDecrease,
                            contentDescription = seerahBooksLoc(
                                language,
                                "Decrease text size",
                                "حروف چھوٹے کریں",
                                "تصغير الخط",
                                "फ़ॉन्ट छोटा करें"
                            ),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "${(textScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalIconButton(
                        onClick = { onChangeTextScale((textScale + 0.10f).coerceAtMost(1.45f)) },
                        enabled = textScale < 1.44f,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seerah_text_larger_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.TextIncrease,
                            contentDescription = seerahBooksLoc(
                                language,
                                "Increase text size",
                                "حروف بڑے کریں",
                                "تكبير الخط",
                                "फ़ॉन्ट बड़ा करें"
                            ),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeerahTocBottomSheet(
    sections: List<SeerahDeepSection>,
    language: AppLanguage,
    onSelectSection: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("seerah_toc_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = seerahBooksLoc(
                    language,
                    "Chapter Table of Contents",
                    "اس باب کی تفصیلی فہرست",
                    "فهرس محاور هذا الفصل",
                    "अध्याय की विषय-सूची"
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                items(sections, key = { it.id }) { section ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onSelectSection(section.number - 1) }
                            .testTag("seerah_toc_item_${section.number}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Feature3DEmeraldBase,
                                border = BorderStroke(0.7.dp, Feature3DGoldBorder.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "${section.number}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Feature3DGoldAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = section.headingFor(language),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeerahDeepSectionCard(
    section: SeerahDeepSection,
    language: AppLanguage,
    textScale: Float,
    modifier: Modifier = Modifier
) {
    val isRtlScript = language == AppLanguage.URDU || language == AppLanguage.ARABIC
    val baseBodySp = when (language) {
        AppLanguage.URDU -> 17.5f
        AppLanguage.ARABIC -> 18.0f
        AppLanguage.HINDI -> 16.0f
        AppLanguage.ENGLISH -> 15.5f
    }
    val scaledBodySp = (baseBodySp * textScale).sp
    val scaledLineHeightSp = when (language) {
        AppLanguage.URDU -> (baseBodySp * 1.95f * textScale).sp
        AppLanguage.ARABIC -> (baseBodySp * 1.85f * textScale).sp
        AppLanguage.HINDI -> (baseBodySp * 1.70f * textScale).sp
        AppLanguage.ENGLISH -> (baseBodySp * 1.62f * textScale).sp
    }

    val highlightSection = section.id == "lessons_from_event" || section.id == "modern_application"

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlightSection) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (section.id == "quranic_evidence" || section.id == "hadith_evidence") {
            BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.50f))
        } else {
            null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlightSection) 0.dp else 1.5.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seerah_deep_section_${section.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Feature3DEmeraldBase,
                    border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.75f))
                ) {
                    Text(
                        text = "${section.number}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Feature3DGoldAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = section.headingFor(language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (16.5f * textScale.coerceAtMost(1.25f)).sp,
                        lineHeight = (if (isRtlScript) 28f else 23f).sp * textScale.coerceAtMost(1.25f)
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val paragraphs = section.paragraphsFor(language)
            paragraphs.forEachIndexed { idx, para ->
                Text(
                    text = para,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = scaledBodySp,
                        lineHeight = scaledLineHeightSp
                    ),
                    color = if (highlightSection) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (idx < paragraphs.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (!section.arabicQuote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = section.arabicQuote,
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = (20.5f * textScale).sp,
                            lineHeight = (35f * textScale).sp,
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val quoteTrans = section.quoteTranslationFor(language)
                        if (quoteTrans.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = quoteTrans,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = (14.5f * textScale).sp,
                                    lineHeight = (if (isRtlScript) 26f else 22f).sp * textScale,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (section.inlineReferences.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = seerahBooksLoc(
                        language,
                        "Verified References for This Section",
                        "اس حصے کے مستند حوالہ جات",
                        "المراجع الموثقة لهذا المحور",
                        "इस खंड के प्रामाणिक संदर्भ"
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                section.inlineReferences.forEach { ref ->
                    SeerahInlineReferenceRow(
                        reference = ref,
                        language = language
                    )
                }
            }
        }
    }
}

@Composable
fun SeerahInlineReferenceRow(
    reference: SeerahInlineReference,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasUrl = !reference.url.isNullOrBlank()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (hasUrl) {
                    Modifier.clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(reference.url)))
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = if (hasUrl) Icons.Default.OpenInNew else Icons.Default.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${reference.bookTitle} — ${reference.author}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (reference.referenceDetail.isNotBlank()) {
                    Text(
                        text = reference.referenceDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                SeerahLinkTypeBadge(linkType = reference.linkType, language = language)
            }
        }
    }
}

@Composable
fun SeerahLinkTypeBadge(
    linkType: SeerahLinkType,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val containerColor = when (linkType) {
        SeerahLinkType.FULL_TEXT_ONLINE -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        SeerahLinkType.DIGITAL_LIBRARY_RECORD -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
        SeerahLinkType.CATALOGUE_INFO -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
        SeerahLinkType.PUBLISHER_PURCHASE_PAGE -> Feature3DGoldBorder.copy(alpha = 0.22f)
        SeerahLinkType.BIBLIOGRAPHIC_PRINT_ONLY -> MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
    }
    val contentColor = when (linkType) {
        SeerahLinkType.FULL_TEXT_ONLINE -> MaterialTheme.colorScheme.primary
        SeerahLinkType.DIGITAL_LIBRARY_RECORD -> MaterialTheme.colorScheme.tertiary
        SeerahLinkType.CATALOGUE_INFO -> MaterialTheme.colorScheme.secondary
        SeerahLinkType.PUBLISHER_PURCHASE_PAGE -> MaterialTheme.colorScheme.onSurface
        SeerahLinkType.BIBLIOGRAPHIC_PRINT_ONLY -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Text(
            text = linkType.label(language),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}
