package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.components.NoorTopBar

data class MoreHubItem(
    val id: String,
    val titleKey: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int,
    val category: String,
    val testTag: String
)

@Composable
fun MoreHubScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        MoreHubItem("hadith", "hadith", Icons.Default.CollectionsBookmark, R.drawable.img_btn_hadith_3d, "Authentic Collections", "hub_item_hadith"),
        MoreHubItem("duas", "duas", Icons.Default.VolunteerActivism, R.drawable.img_btn_duas_3d, "Supplications", "hub_item_duas"),
        MoreHubItem("tasbeeh", "tasbeeh", Icons.Default.Fingerprint, R.drawable.img_btn_tasbeeh_3d, "Daily Dhikr", "hub_item_tasbeeh"),
        MoreHubItem("prayer_times", "prayer_times", Icons.Default.AccessTime, R.drawable.img_btn_prayer_times_3d, "Daily Schedule", "hub_item_prayer"),
        MoreHubItem("zakat", "zakat", Icons.Default.Calculate, R.drawable.img_btn_zakat_3d, "Wealth & Nisab", "hub_item_zakat"),
        MoreHubItem("calendar", "calendar", Icons.Default.CalendarMonth, R.drawable.img_btn_calendar_3d, "Hijri & Events", "hub_item_calendar"),
        MoreHubItem("bookmarks", "bookmarks", Icons.Default.Bookmark, R.drawable.img_btn_bookmarks_3d, "Saved Verses & Hadith", "hub_item_bookmarks"),
        MoreHubItem("ramadan_companion", "ramadan_companion", Icons.Default.NightsStay, R.drawable.img_btn_ramadan_3d, "Fasting & Worship", "hub_item_ramadan"),
        MoreHubItem("asma_ul_husna", "asma_ul_husna", Icons.Default.AutoAwesome, R.drawable.img_btn_asma_3d, "99 Names of Allah", "hub_item_asma"),
        MoreHubItem("hajj_umrah", "hajj_umrah_guide", Icons.Default.Mosque, R.drawable.img_kaaba_header, "Pilgrimage Guide", "hub_item_hajj_umrah"),
        MoreHubItem("mosque_finder", "mosque_and_qibla_finder", Icons.Default.LocationSearching, R.drawable.img_btn_mosque_finder_3d, "Nearby Mosques & Qibla", "hub_item_mosque_finder"),
        MoreHubItem("seerah", "seerah", Icons.Default.HistoryEdu, R.drawable.img_ott_seerah_madinah, "Prophetic Biography", "hub_item_seerah"),
        MoreHubItem("missed_salah", "missed_salah_tracker", Icons.Default.EventAvailable, R.drawable.img_btn_missed_salah_3d, "Private Qada Tracker", "hub_item_missed_salah"),
        MoreHubItem("stories_prophets", "stories_of_prophets", Icons.Default.AutoStories, R.drawable.img_ott_stories_prophets, "25 Quranic Prophets", "hub_item_stories_prophets"),
        MoreHubItem("shifa_ruqyah", "shifa_ruqyah", Icons.Default.Healing, R.drawable.img_btn_shifa_3d, "Quranic Healing & Sunnah", "hub_item_shifa_ruqyah"),
        MoreHubItem("sins_encyclopedia", "sins_encyclopedia", Icons.Default.Gavel, R.drawable.img_quran_theme_hereafter_scales_3d, "Major & Minor Sins, Repentance", "hub_item_sins_encyclopedia")
    )

    val goldAccent = Color(0xFFD4AF37)
    val deepEmeraldSurface = Color(0xFF06231A)

    Scaffold(
        topBar = {
            NoorTopBar(
                title = AppLocalization.get("more_options", language),
                language = language,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("more_hub_grid")
        ) {
            items(items) { item ->
                val titleText = AppLocalization.get(item.titleKey, language)
                Card(
                    onClick = { onNavigate(item.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = deepEmeraldSurface,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = goldAccent.copy(alpha = 0.38f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .testTag(item.testTag)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Full-bleed 3D topic artwork
                        Image(
                            painter = painterResource(id = item.imageRes),
                            contentDescription = titleText,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Smooth bottom dark emerald gradient scrim for sharp text readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Black.copy(alpha = 0.08f),
                                        0.42f to Color(0xFF041A13).copy(alpha = 0.24f),
                                        0.72f to Color(0xFF041A13).copy(alpha = 0.80f),
                                        1.0f to Color(0xFF02110C).copy(alpha = 0.95f)
                                    )
                                )
                        )

                        // Subtle frosted mini category emblem in top-end corner
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF052017).copy(alpha = 0.68f))
                                .border(
                                    width = 0.8.dp,
                                    color = goldAccent.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(9.dp)
                                )
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Crisp localized title anchored at bottom
                        val isUrduTitle = language == AppLanguage.URDU ||
                            com.example.ui.theme.containsUrduScript(titleText)
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isUrduTitle) 12.5.sp else 13.5.sp,
                                lineHeight = if (isUrduTitle) 23.sp else 17.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.80f),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 4f
                                )
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
