package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicReference
import com.example.data.research.ResearchChapter
import com.example.data.research.ResearchChapterLoader
import com.example.data.research.ResearchSourceLink
import com.example.ui.theme.containsUrduScript
import com.example.ui.theme.urduTextStyle

/**
 * Safely opens an external HTTPS URL using Compose UriHandler with an Intent.ACTION_VIEW fallback.
 */
fun openSafeExternalUrl(context: Context, uriHandler: UriHandler, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return
    val opened = runCatching {
        uriHandler.openUri(trimmed)
        true
    }.getOrDefault(false)
    if (!opened) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

fun resolveQuranComUrl(surahNumber: Int, startAyah: Int, endAyah: Int = startAyah): String {
    if (surahNumber !in 1..114 || startAyah < 1) return "https://quran.com/"
    return if (endAyah > startAyah) {
        "https://quran.com/$surahNumber/$startAyah-$endAyah"
    } else {
        "https://quran.com/$surahNumber/$startAyah"
    }
}

fun resolveSunnahComUrl(collection: String, hadithNumber: String): String {
    val lower = collection.lowercase()
    val num = Regex("\\d+").find(hadithNumber)?.value.orEmpty()
    val slug = when {
        "bukhari" in lower -> "bukhari"
        "muslim" in lower -> "muslim"
        "dawud" in lower || "dawood" in lower -> "abudawud"
        "tirmidhi" in lower || "tirmizi" in lower -> "tirmidhi"
        "nasai" in lower || "nasa'i" in lower -> "nasai"
        "majah" in lower -> "ibnmajah"
        "malik" in lower || "muwatta" in lower -> "malik"
        "riyad" in lower -> "riyadussalihin"
        else -> ""
    }
    return when {
        slug.isNotBlank() && num.isNotBlank() -> "https://sunnah.com/$slug:$num"
        slug.isNotBlank() -> "https://sunnah.com/$slug"
        else -> "https://sunnah.com/"
    }
}

fun resolveIslamicReferenceUrl(ref: IslamicReference): String {
    if (ref.url.startsWith("https://") || ref.url.startsWith("http://")) return ref.url
    val combined = "${ref.sourceName} ${ref.citation}"
    val lower = combined.lowercase()

    // Check Quran surah:ayah pattern e.g. 2:255 or 1:1-7
    if ("quran" in lower || "surah" in lower || "قرآن" in combined || "سورۃ" in combined) {
        val match = Regex("(\\d{1,3})\\s*:\\s*(\\d{1,3})(?:\\s*[-–]\\s*(\\d{1,3}))?").find(combined)
        if (match != null) {
            val surah = match.groupValues[1].toIntOrNull() ?: 1
            val start = match.groupValues[2].toIntOrNull() ?: 1
            val end = match.groupValues[3].toIntOrNull() ?: start
            return resolveQuranComUrl(surah, start, end)
        }
        return "https://quran.com/"
    }

    // Check Sunnah / Hadith collections
    if ("bukhari" in lower || "muslim" in lower || "tirmidhi" in lower || "dawud" in lower ||
        "dawood" in lower || "nasai" in lower || "nasa'i" in lower || "majah" in lower ||
        "muwatta" in lower || "riyad" in lower
    ) {
        return resolveSunnahComUrl(ref.sourceName, ref.citation)
    }

    if ("tanzil" in lower) return "https://tanzil.net/"
    if ("ibn kathir" in lower || "tafsir" in lower) return "https://quran.com/"
    if ("jazari" in lower || "tajweed" in lower) return "https://quran.com/"
    return "https://quran.com/"
}

@Composable
fun ClickableSourceLinkCard(
    title: String,
    subtitle: String,
    url: String,
    language: AppLanguage,
    badgeText: String = "",
    testTagId: String = "clickable_source_link",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val hasValidUrl = url.trim().startsWith("https://") || url.trim().startsWith("http://")
    val openLabel = when (language) {
        AppLanguage.URDU -> "اصل حوالہ کھولیں"
        AppLanguage.ARABIC -> "فتح المصدر الأصلي"
        AppLanguage.HINDI -> "मूल संदर्भ खोलें"
        AppLanguage.ENGLISH -> "Open Source"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasValidUrl) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (hasValidUrl) {
                    Modifier.clickable { openSafeExternalUrl(context, uriHandler, url) }
                } else {
                    Modifier
                }
            )
            .testTag(testTagId)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (badgeText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (hasValidUrl) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = url.trim(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (hasValidUrl) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = openLabel,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ResearchChapterSection(
    lessonId: String,
    language: AppLanguage,
    textScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chapter by produceState<ResearchChapter?>(initialValue = null, key1 = lessonId) {
        value = ResearchChapterLoader.getChapterForLesson(context, lessonId)
    }

    val loaded = chapter ?: return

    val headerBadge = when (language) {
        AppLanguage.URDU -> "تفصیلی تحقیقی باب (مستند مصادر)"
        AppLanguage.ARABIC -> "فصل تعليمي بحثي موثّق"
        AppLanguage.HINDI -> "विस्तृत शोध-आधारित अध्याय"
        AppLanguage.ENGLISH -> "In-Depth Researched Chapter"
    }
    val readMeta = when (language) {
        AppLanguage.URDU -> "مطالعہ: ~${loaded.readingTimeMinutes} منٹ • ${loaded.sections.size} ابواب • ${loaded.sources.size} مستند روابط"
        AppLanguage.ARABIC -> "القراءة: ~${loaded.readingTimeMinutes} دقيقة • ${loaded.sections.size} أقسام • ${loaded.sources.size} مصادر"
        AppLanguage.HINDI -> "अध्ययन: ~${loaded.readingTimeMinutes} मिनट • ${loaded.sections.size} खंड • ${loaded.sources.size} स्रोत"
        AppLanguage.ENGLISH -> "~${loaded.readingTimeMinutes} min read • ${loaded.sections.size} structured sections • ${loaded.sources.size} verified links"
    }
    val toggleExpandLabel = when (language) {
        AppLanguage.URDU -> "مکمل تحقیقی سبق"
        AppLanguage.ARABIC -> "عرض/إخفاء الفصل الكامل"
        AppLanguage.HINDI -> "संपूर्ण शोध अध्याय"
        AppLanguage.ENGLISH -> "Complete Researched Lesson"
    }
    val selfCheckTitle = when (language) {
        AppLanguage.URDU -> "خود احتسابی و تفہیم کے سوالات"
        AppLanguage.ARABIC -> "أسئلة الفهم والتقييم الذاتي"
        AppLanguage.HINDI -> "स्व-मूल्यांकन प्रश्न"
        AppLanguage.ENGLISH -> "Self-Assessment & Review Questions"
    }
    val showAnswerLabel = when (language) {
        AppLanguage.URDU -> "جواب دیکھیں / چھپائیں"
        AppLanguage.ARABIC -> "عرض / إخفاء الإجابة"
        AppLanguage.HINDI -> "उत्तर देखें / छिपाएँ"
        AppLanguage.ENGLISH -> "Tap to view / hide model answer"
    }
    val sourcesHeading = when (language) {
        AppLanguage.URDU -> "مصادر و حوالہ جات | Sources & References"
        AppLanguage.ARABIC -> "المصادر والمراجع | Sources & References"
        AppLanguage.HINDI -> "स्रोत एवं संदर्भ | Sources & References"
        AppLanguage.ENGLISH -> "Sources & References | مصادر و حوالہ جات"
    }

    var chapterExpanded by remember(lessonId) { mutableStateOf(true) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("research_chapter_$lessonId")
    ) {
        // Research Chapter Header Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
            ),
            border = BorderStroke(1.2.dp, Color(0xFFD4AF37).copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = headerBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = { chapterExpanded = !chapterExpanded },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("research_toggle_$lessonId")
                    ) {
                        Icon(
                            imageVector = if (chapterExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = toggleExpandLabel,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = loaded.title.get(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                val sub = loaded.subtitle.get(language)
                if (sub.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    ResearchBodyText(text = sub, language = language, textScale = textScale * 0.94f)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = readMeta,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )

                val methodNote = loaded.researchMethodologyNote.get(language)
                if (methodNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = methodNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = chapterExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Structured pedagogical sections
                loaded.sections.forEach { block ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(15.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "${block.number}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = block.heading.get(language),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            val bodyText = block.body.get(language)
                            if (bodyText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                ResearchBodyText(text = bodyText, language = language, textScale = textScale)
                            }

                            val bullets = block.bullets.get(language)
                            if (bullets.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    bullets.forEach { item ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Text(
                                                text = "•",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(end = 8.dp)
                                            )
                                            ResearchBodyText(
                                                text = item,
                                                language = language,
                                                textScale = textScale,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            val boxText = block.highlightBox.get(language)
                            if (boxText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(modifier = Modifier.padding(12.dp)) {
                                        ResearchBodyText(
                                            text = boxText,
                                            language = language,
                                            textScale = textScale * 0.96f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Self-Assessment Questions (expandable model answers)
                if (loaded.assessmentQuestions.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.32f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(15.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = selfCheckTitle,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selfCheckTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            loaded.assessmentQuestions.forEachIndexed { idx, qa ->
                                var revealed by remember(lessonId, idx) { mutableStateOf(false) }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable { revealed = !revealed }
                                        .testTag("research_qa_${lessonId}_$idx")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        ResearchBodyText(
                                            text = "${idx + 1}. ${qa.question.get(language)}",
                                            language = language,
                                            textScale = textScale,
                                            bold = true
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = showAnswerLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        AnimatedVisibility(visible = revealed) {
                                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                                HorizontalDivider()
                                                Spacer(modifier = Modifier.height(6.dp))
                                                ResearchBodyText(
                                                    text = qa.modelAnswer.get(language),
                                                    language = language,
                                                    textScale = textScale * 0.96f
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dedicated Clickable Sources & References Card
                if (loaded.sources.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("research_sources_$lessonId")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(15.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = sourcesHeading,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = sourcesHeading,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            loaded.sources.forEachIndexed { idx, src: ResearchSourceLink ->
                                val subtitle = buildString {
                                    append(src.publisher)
                                    if (src.note.isNotBlank()) {
                                        append(" • ")
                                        append(src.note)
                                    }
                                }
                                ClickableSourceLinkCard(
                                    title = src.title,
                                    subtitle = subtitle,
                                    url = src.url,
                                    language = language,
                                    badgeText = src.sourceType.uppercase(),
                                    testTagId = "research_src_${lessonId}_$idx"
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
private fun ResearchBodyText(
    text: String,
    language: AppLanguage,
    textScale: Float = 1f,
    bold: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isUrdu = language == AppLanguage.URDU || containsUrduScript(text)
    val style = if (isUrdu) {
        urduTextStyle(
            base = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            ),
            fontSizeSp = 14.5f * textScale,
            lineHeightMultiplier = 2.12f,
            forceRtl = true
        )
    } else {
        MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = (14.5f * textScale).sp,
            lineHeight = (22f * textScale).sp
        )
    }
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth()
    )
}
