package com.example.ui.screens.prophets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.prophets.ProphetAcademyLoader
import com.example.ui.components.AppDirectionProvider
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.NoorTopBar
import com.example.ui.components.noorSelectableChipColors

@Composable
fun ProphetAcademyReferenceScreen(
    language: AppLanguage,
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val meta = remember { ProphetAcademyLoader.loadMeta(context) }
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    BackHandler { onBack() }

    AppDirectionProvider(language = language) {
        Scaffold(
            topBar = {
                NoorTopBar(
                    title = ProphetAcademyStrings.referencesBtn(language),
                    language = language,
                    onBackClick = onBack
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("prophets_academy_reference_screen")
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    val tabs = listOf(
                        ProphetAcademyStrings.t(language, "7 Books", "7 کتب", "الكتب ٧", "7 पुस्तकें"),
                        ProphetAcademyStrings.t(language, "Evidence A–E", "درجات A–E", "الأدلة A–E", "प्रमाण A–E"),
                        ProphetAcademyStrings.t(language, "Source Map", "مآخذ کا نقشہ", "خريطة المصادر", "स्रोत मानचित्र")
                    )
                    tabs.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            colors = noorSelectableChipColors(),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("prophets_ref_tab_$idx")
                        )
                    }
                }

                if (meta == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(ProphetAcademyStrings.t(language, "Loading references...", "مراجع لوڈ ہو رہے ہیں...", "جارٍ تحميل المراجع...", "संदर्भ लोड हो रहे हैं..."))
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().testTag("prophets_ref_list")
                    ) {
                        when (selectedTab) {
                            0 -> {
                                items(meta.referenceBooks, key = { it.id }) { book ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.35f)),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth().testTag("prophets_ref_book_${book.id}")
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = book.title,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = book.author,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = book.role.get(language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = book.scholarlyCaution.get(language),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(8.dp)
                                                )
                                            }
                                            if (book.urls.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedButton(
                                                    onClick = { runCatching { uriHandler.openUri(book.urls.first()) } },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(ProphetAcademyStrings.t(language, "Open Reference Link", "حوالہ لنک کھولیں", "فتح رابط المرجع", "संदर्भ लिंक खोलें"))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                item(key = "disclaimer_card") {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                                        modifier = Modifier.fillMaxWidth().testTag("prophets_unverified_disclaimer_card")
                                    ) {
                                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Column {
                                                Text(
                                                    text = ProphetAcademyStrings.t(
                                                        language,
                                                        "Mandatory Evidence Policy",
                                                        "لازمی علمی و شرعی اصول",
                                                        "المنهج العلمي الصارم للتوثيق",
                                                        "अनिवार्य प्रमाण एवं सत्यापन नीति"
                                                    ),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = meta.unverifiedStandardDisclaimer.get(language),
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                                items(meta.evidenceGuides, key = { it.category.code }) { guide ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth().testTag("prophets_evidence_cat_${guide.category.code}")
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = guide.category.badgeLabel(language),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = guide.description.get(language), style = MaterialTheme.typography.bodySmall)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = guide.rule.get(language),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                items(meta.sourceMappings, key = { it.prophetId }) { row ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth().testTag("prophets_source_map_${row.prophetId}")
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = row.prophetName.get(language),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = row.primarySources, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                            Text(text = row.tafsirSources, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(text = row.historicalNote.get(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
