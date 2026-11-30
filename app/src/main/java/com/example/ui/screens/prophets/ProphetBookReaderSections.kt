package com.example.ui.screens.prophets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.prophets.*
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
internal fun EvidenceCategoryBadgeCard(
    category: EvidenceCategory,
    note: String,
    language: AppLanguage,
    textScale: Float
) {
    val accent = when (category) {
        EvidenceCategory.CATEGORY_A_QURAN -> MaterialTheme.colorScheme.primary
        EvidenceCategory.CATEGORY_B_SAHIH_HADITH -> MaterialTheme.colorScheme.secondary
        EvidenceCategory.CATEGORY_C_SCHOLAR_REPORT -> MaterialTheme.colorScheme.tertiary
        EvidenceCategory.CATEGORY_D_ISRAILIYYAT -> Color(0xFFB45309)
        EvidenceCategory.CATEGORY_E_UNVERIFIED -> MaterialTheme.colorScheme.error
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_evidence_badge")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = category.badgeLabel(language),
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = category.badgeLabel(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            if (note.isNotBlank()) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (13f * textScale).sp,
                        lineHeight = (19f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun QuranPassagesSectionCard(
    prophetId: String,
    passages: List<ProphetBookQuranPassage>,
    language: AppLanguage,
    textScale: Float
) {
    if (passages.isEmpty()) return
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    ReaderSectionBox(title = ProphetAcademyStrings.quranTitle(language), testTag = "prophets_book_quran_section") {
        passages.forEach { passage ->
            val resolved = remember(prophetId, passage.surah, passage.startAyah, passage.endAyah, language) {
                ProphetRepository.resolveQuranVerses(
                    context = context,
                    surah = passage.surah,
                    startAyah = passage.startAyah,
                    endAyah = passage.endAyah,
                    language = language
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable {
                        runCatching { uriHandler.openUri("https://quran.com/${passage.surah}/${passage.startAyah}") }
                    }
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Quran ${passage.referenceLabel} • ${passage.tafsirBook}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Open on quran.com",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    resolved.take(4).forEach { ay ->
                        Text(
                            text = "${ay.arabicText} ﴿${ay.ayah}﴾",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = (20f * textScale).sp,
                                lineHeight = (36f * textScale).sp,
                                textDirection = TextDirection.Rtl
                            ),
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (ay.translationText.isNotBlank()) {
                            Text(
                                text = "[${ay.surah}:${ay.ayah}] ${ay.translationText}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = (13.5f * textScale).sp,
                                    lineHeight = (20f * textScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "${passage.tafsirAuthor} — ${passage.tafsirSection}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (passage.arabicExplanation.isNotBlank()) {
                        Text(
                            text = passage.arabicExplanation,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = (15f * textScale).sp,
                                lineHeight = (26f * textScale).sp,
                                textDirection = TextDirection.Rtl
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    val rel = passage.relevance.get(language)
                    if (rel.isNotBlank()) {
                        Text(
                            text = rel,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = (13.5f * textScale).sp,
                                lineHeight = (20f * textScale).sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun HadithEntriesSectionCard(
    entries: List<ProphetBookHadithEntry>,
    language: AppLanguage,
    textScale: Float
) {
    if (entries.isEmpty()) return
    val uriHandler = LocalUriHandler.current

    ReaderSectionBox(title = ProphetAcademyStrings.hadithTitle(language), testTag = "prophets_book_hadith_section") {
        entries.forEach { h ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(enabled = h.url.isNotBlank()) {
                        runCatching { uriHandler.openUri(h.url) }
                    }
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${h.collection} #${h.number} (${h.grading})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        if (h.url.isNotBlank()) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "Open Hadith Source", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (h.bookOrChapter.isNotBlank()) {
                        Text(text = h.bookOrChapter, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (h.arabicText.isNotBlank()) {
                        Text(
                            text = h.arabicText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontSize = (18f * textScale).sp,
                                lineHeight = (32f * textScale).sp,
                                textDirection = TextDirection.Rtl
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = h.translation.get(language),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (14f * textScale).sp,
                            lineHeight = (21f * textScale).sp
                        )
                    )
                    val rel = h.relevance.get(language)
                    if (rel.isNotBlank()) {
                        Text(
                            text = rel,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = (13f * textScale).sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DuasSectionCard(
    duas: List<ProphetBookDuaEntry>,
    language: AppLanguage,
    textScale: Float
) {
    if (duas.isEmpty()) return
    ReaderSectionBox(title = ProphetAcademyStrings.duaTitle(language), testTag = "prophets_book_duas_section") {
        duas.forEach { d ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "${d.title.get(language)} (${d.reference})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = d.arabic,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = (20f * textScale).sp,
                            lineHeight = (36f * textScale).sp,
                            textDirection = TextDirection.Rtl
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (d.transliteration.isNotBlank()) {
                        Text(text = d.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text(
                        text = d.translation.get(language),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = (14f * textScale).sp)
                    )
                    val exp = d.explanation.get(language)
                    if (exp.isNotBlank()) {
                        Text(text = exp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
internal fun HistoricalSourcesSectionCard(
    sources: List<ProphetHistoricalSourceRef>,
    language: AppLanguage
) {
    if (sources.isEmpty()) return
    val uriHandler = LocalUriHandler.current
    ReaderSectionBox(title = ProphetAcademyStrings.historicalTitle(language), testTag = "prophets_book_sources_section") {
        sources.forEach { s ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable(enabled = s.url.isNotBlank()) { runCatching { uriHandler.openUri(s.url) } }
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${s.book} — ${s.author}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Cat. ${s.evidenceCategory.code}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (s.section.isNotBlank()) {
                        Text(text = s.section, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = if (s.independentlyEstablished) {
                            ProphetAcademyStrings.t(
                                language,
                                "Status: Supported by primary revelation / authenticated report",
                                "حیثیت: مستند شرعی یا تحقیقی ماخذ سے مؤید",
                                "الحالة: مؤيد بنص شرعي أو سند معتبر",
                                "स्थिति: प्रामाणिक स्रोत से समर्थित"
                            )
                        } else {
                            ProphetAcademyStrings.t(
                                language,
                                "Status: Context only — not independently established by Quran/Sahih Sunnah",
                                "حیثیت: صرف تاریخی سیاق — قطعی شرعی دلیل سے ثابت نہیں",
                                "الحالة: سياق تاريخي فقط — غير ثابت بدليل شرعي قطعي",
                                "स्थिति: केवल ऐतिहासिक संदर्भ — क़ुरआन/सहीह सुन्नत से स्वतंत्र रूप से स्थापित नहीं"
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (s.independentlyEstablished) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
internal fun QaSectionCard(
    items: List<ProphetQaItem>,
    language: AppLanguage,
    textScale: Float
) {
    if (items.isEmpty()) return
    ReaderSectionBox(title = ProphetAcademyStrings.qaTitle(language), testTag = "prophets_book_qa_section") {
        items.forEachIndexed { idx, qa ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Q${idx + 1}: ${qa.question.get(language)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = qa.answer.get(language),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (14f * textScale).sp,
                            lineHeight = (21f * textScale).sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun AcademyAssessmentQuizCard(
    prophetId: String,
    quizItems: List<ProphetBookQuizItem>,
    language: AppLanguage,
    alreadyPassed: Boolean,
    onQuizPassed: () -> Unit
) {
    if (quizItems.isEmpty()) return
    val selections = remember(prophetId) { mutableStateMapOf<Int, Int>() }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("prophets_book_quiz_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = ProphetAcademyStrings.assessmentTitle(language) + if (alreadyPassed) " ✓" else "",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            quizItems.forEachIndexed { qIdx, item ->
                val chosen = selections[qIdx]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${qIdx + 1}. ${item.question.get(language)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    item.options.get(language).forEachIndexed { oIdx, opt ->
                        val isSel = chosen == oIdx
                        val isRight = oIdx == item.correctIndex
                        OutlinedButton(
                            onClick = {
                                selections[qIdx] = oIdx
                                val correctCount = quizItems.indices.count { i ->
                                    selections[i] == quizItems[i].correctIndex
                                }
                                if (correctCount >= (quizItems.size + 1) / 2) {
                                    onQuizPassed()
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = when {
                                    isSel && isRight -> MaterialTheme.colorScheme.primaryContainer
                                    isSel && !isRight -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("prophets_book_quiz_${qIdx}_opt_$oIdx")
                        ) {
                            Text(text = opt, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (chosen != null) {
                        Text(
                            text = item.explanation.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReaderSectionBox(
    title: String,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = if (testTag != null) Modifier.fillMaxWidth().testTag(testTag) else Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}
