package com.example.ui.screens.seerah

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.seerah.SeerahBookChapter
import com.example.data.seerah.SeerahEra
import com.example.data.seerah.SeerahReferenceBook
import com.example.data.seerah.SourceCredibilityTier
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.QuranNaskhFontFamily

@Composable
fun SeerahBookReaderScreen(
    book: SeerahReferenceBook,
    language: AppLanguage,
    highlightEra: SeerahEra? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isTier1 = book.tier == SourceCredibilityTier.TIER_1_QURAN_HADITH

    // Expand all chapters by default so the user can read the detailed study immediately without friction
    val expandedMap = remember(book.id, highlightEra) {
        mutableStateMapOf<Int, Boolean>().apply {
            book.chapters.forEach { ch ->
                put(ch.number, true)
            }
        }
    }

    Scaffold(
        topBar = {
            NoorTopBar(
                title = seerahBooksLoc(
                    language,
                    "Authentic Seerah Book",
                    "مستند کتابِ سیرت",
                    "مرجع السيرة النبوية",
                    "प्रामाणिक सीरत पुस्तक"
                ),
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("seerah_book_reader_${book.id}")
        ) {
            // 3D Hero Book Banner
            Feature3DScrimCard(
                artworkRes = R.drawable.img_ott_seerah_madinah,
                contentDescription = book.textFor(book.title, language),
                shape = RoundedCornerShape(16.dp),
                scrimStartAlpha = 0.90f,
                scrimMidAlpha = 0.78f,
                scrimEndAlpha = 0.35f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isTier1) Feature3DGoldBorder.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.75f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Feature3DGoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = book.tier.label(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Feature3DGoldAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = book.textFor(book.title, language),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = book.originalTitle,
                        fontFamily = QuranNaskhFontFamily,
                        fontSize = 15.sp,
                        color = Feature3DGoldAccent
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = book.textFor(book.author, language),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.95f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = book.textFor(book.eraAndYear, language),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Feature3DEmeraldBase.copy(alpha = 0.85f),
                        border = BorderStroke(0.7.dp, Feature3DGoldBorder.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = book.textFor(book.volumesInfo, language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${seerahBooksLoc(language, "Languages", "زبانیں", "اللغات المتوفرة", "उपलब्ध भाषाएँ")}: ${book.textFor(book.languagesAvailable, language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${seerahBooksLoc(language, "Publisher / Library", "ناشر / کتب خانہ", "الناشر / المكتبة", "प्रकाशक / पुस्तकालय")}: ${book.textFor(book.publisherOrLibrary, language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Book Overview
            BookInfoSectionCard(
                title = seerahBooksLoc(
                    language,
                    "About This Authentic Book",
                    "اس مستند کتاب کا تعارف",
                    "التعريف بالكتاب",
                    "इस प्रामाणिक पुस्तक का परिचय"
                ),
                body = book.textFor(book.summary, language)
            )

            // Scholarly Verification & Methodology
            BookInfoSectionCard(
                title = seerahBooksLoc(
                    language,
                    "Authenticity & Scholarly Methodology",
                    "تحقیقی معیار اور استناد کی دلیل",
                    "منهج التوثيق والموثوقية العلمية",
                    "प्रामाणिकता और शोध पद्धति"
                ),
                body = book.textFor(book.methodologyAndAuthenticity, language),
                highlighted = true
            )

            // Detailed Chapters Heading
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.AutoStories,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = seerahBooksLoc(
                        language,
                        "Detailed Chapters & In-Depth Seerah Guide (${book.chapters.size})",
                        "کتاب کے مفصل ابواب اور سیرتِ نبوی ﷺ کا تفصیلی مطالعہ (${book.chapters.size})",
                        "الأبواب المفصلة ودراسة السيرة النبوية (${book.chapters.size})",
                        "पुस्तक के विस्तृत अध्याय (${book.chapters.size})"
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Detailed Book Chapters
            book.chapters.forEach { chapter ->
                val isExpanded = expandedMap[chapter.number] ?: true
                val isHighlightedEra = highlightEra != null && highlightEra in chapter.relatedEras
                SeerahBookChapterCard(
                    chapter = chapter,
                    language = language,
                    expanded = isExpanded,
                    highlightedForEra = isHighlightedEra,
                    onToggleExpand = { expandedMap[chapter.number] = !isExpanded }
                )
            }

            // Verified Reference, Digital Library & Publisher Links (clearly labeled by link type)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.50f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("seerah_book_external_links")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = seerahBooksLoc(
                                language,
                                "Verified Source Links, Digital Archives & Editions",
                                "مستند حوالہ لنکس، ڈیجیٹل لائبریری اور اشاعتیں",
                                "الروابط الموثقة والأرشيفات الرقمية والطبعات",
                                "सत्यापित स्रोत लिंक, डिजिटल लाइब्रेरी एवं संस्करण"
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    book.externalLinks.forEach { link ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                                    }
                                }
                                .testTag("seerah_book_link_${link.platform.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = link.labelFor(language),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = link.platform,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                        ) {
                                            Text(
                                                text = link.linkType.badgeLabel(language),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

@Composable
private fun BookInfoSectionCard(
    title: String,
    body: String,
    highlighted: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.58f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 0.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = if (highlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SeerahBookChapterCard(
    chapter: SeerahBookChapter,
    language: AppLanguage,
    expanded: Boolean,
    highlightedForEra: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (highlightedForEra) {
            BorderStroke(1.2.dp, Feature3DGoldBorder.copy(alpha = 0.85f))
        } else {
            null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seerah_book_chapter_${chapter.number}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onToggleExpand)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Feature3DEmeraldBase,
                    border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "${chapter.number}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Feature3DGoldAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.textFor(chapter.title, language),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = chapter.textFor(chapter.volumeOrRef, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text(
                    text = chapter.textFor(chapter.content, language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (chapter.keyReferences.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = seerahBooksLoc(
                                    language,
                                    "Primary References:",
                                    "مستند حوالہ جات:",
                                    "المصادر والمراجع:",
                                    "प्रमुख संदर्भ:"
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            chapter.keyReferences.forEach { ref ->
                                Text(
                                    text = "• $ref",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun seerahBooksLoc(
    lang: AppLanguage,
    en: String,
    ur: String,
    ar: String,
    hi: String
): String = when (lang) {
    AppLanguage.URDU -> ur
    AppLanguage.ARABIC -> ar
    AppLanguage.HINDI -> hi
    AppLanguage.ENGLISH -> en
}
