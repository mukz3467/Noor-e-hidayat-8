package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.location.AppLocationManager
import com.example.data.model.AppLanguage
import com.example.data.repository.IslamicCalendarRepository
import com.example.data.repository.PrayerCalculator
import com.example.localization.AppLocalization
import com.example.ui.components.MutedLoopingHeaderVideo
import java.util.Calendar
import java.util.TimeZone

private data class HomeFeatureBoxItem(
    val title: String,
    val icon: ImageVector,
    @DrawableRes val imageRes: Int,
    val testTag: String,
    val isPrimaryAccent: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    language: AppLanguage,
    onNavigateToQuran: () -> Unit,
    onNavigateToLive: () -> Unit,
    onNavigateToLectures: (String?) -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToMoreHub: () -> Unit,
    onNavigateToPrayerTimes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHuqooqAcademy: () -> Unit = {},
    onNavigateToBusinessAcademy: () -> Unit = {},
    onLanguageChanged: (AppLanguage) -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AppLocationManager.initializeAndRefreshIfPermitted(context)
        PrayerCalculator.init(context)
        IslamicCalendarRepository.init(context)
    }

    val userLocation by AppLocationManager.currentLocation.collectAsState()
    val calcConfig by PrayerCalculator.calcConfig.collectAsState()
    val convention by IslamicCalendarRepository.calendarConvention.collectAsState()
    val manualOffset by IslamicCalendarRepository.manualAdjustmentDays.collectAsState()
    val appSettings = com.example.ui.theme.LocalAppSettings.current

    val schedule = remember(userLocation, calcConfig) {
        PrayerCalculator.calculatePrayerTimes(
            latitude = userLocation.latitude,
            longitude = userLocation.longitude,
            method = calcConfig.method,
            asrJuristic = calcConfig.asrJuristic,
            adjustments = calcConfig.adjustments,
            highLatitudeRule = calcConfig.highLatitudeRule,
            cityName = userLocation.cityName,
            timeZoneId = userLocation.timeZoneId,
            customParams = calcConfig.customParams
        )
    }

    val hijriDate = remember(userLocation.timeZoneId, convention, manualOffset) {
        val localCal = Calendar.getInstance(TimeZone.getTimeZone(userLocation.timeZoneId))
        IslamicCalendarRepository.getHijriDate(localCal, manualOffset, convention)
    }

    // Exact 8 feature boxes arranged in 4 rows x 2 columns
    val featureRows = listOf(
        // Row 1: Al-Quran | Live Makkah & Madinah
        HomeFeatureBoxItem(
            title = AppLocalization.get("quran", language),
            icon = Icons.Default.MenuBook,
            imageRes = R.drawable.img_btn_quran_3d,
            testTag = "main_option_quran",
            isPrimaryAccent = true,
            onClick = onNavigateToQuran
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("live_stream", language),
            icon = Icons.Default.LiveTv,
            imageRes = R.drawable.img_btn_live_harameyn_3d,
            testTag = "main_option_live",
            onClick = onNavigateToLive
        ),
        // Row 2: Islamic Lectures | Quran Learning
        HomeFeatureBoxItem(
            title = AppLocalization.get("lectures", language),
            icon = Icons.Default.PlayCircleOutline,
            imageRes = R.drawable.img_ott_ulma_minbar,
            testTag = "main_option_lectures",
            onClick = { onNavigateToLectures(null) }
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("learning", language),
            icon = Icons.Default.School,
            imageRes = R.drawable.img_btn_quran_learning_3d,
            testTag = "main_option_learning",
            onClick = onNavigateToLearning
        ),
        // Row 3: Islami Business Course | Huqooq-ul-Ibad Academy
        HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_business_course", language),
            icon = Icons.Default.Storefront,
            imageRes = R.drawable.img_business_academy_hero,
            testTag = "main_option_business_course",
            onClick = onNavigateToBusinessAcademy
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("huqooq_academy", language),
            icon = Icons.Default.Handshake,
            imageRes = R.drawable.img_huqooq_academy_hero,
            testTag = "main_option_huqooq_academy",
            onClick = onNavigateToHuqooqAcademy
        ),
        // Row 4: More | Settings
        HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_more", language),
            icon = Icons.Default.Widgets,
            imageRes = R.drawable.img_btn_more_3d,
            testTag = "more_options_card",
            onClick = onNavigateToMoreHub
        ) to HomeFeatureBoxItem(
            title = AppLocalization.get("home_box_settings", language),
            icon = Icons.Default.Settings,
            imageRes = R.drawable.img_btn_settings_3d,
            testTag = "main_option_settings",
            onClick = onNavigateToSettings
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Existing Header (Settings shortcut removed — now Box 8 in the grid)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clipToBounds()
                    .testTag("home_header")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_kaaba_header),
                    contentDescription = "Holy Kaaba, Makkah",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_header_image")
                )
                MutedLoopingHeaderVideo(
                    contentDescriptionText = "Makkah and Madinah ambient header video",
                    posterDrawableRes = R.drawable.img_kaaba_header,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.62f)
                                )
                            )
                        )
                )

                val cityDisplay = remember(userLocation, language) {
                    AppLocationManager.localizedCityDisplay(userLocation, language)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = AppLocalization.get("app_name", language),
                        style = if (language == AppLanguage.URDU) {
                            MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        } else {
                            MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 28.sp
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${hijriDate.formatted(language)} • $cityDisplay",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFFEF3C7)
                        )
                    )
                }
            }
        }

        // 2. Prayer Times 3D Card — unified dark-emerald & gold 3D style matching the Home grid
        if (appSettings.showHomePrayerCard) {
            item {
                val goldAccent = Color(0xFFD4AF37)
                Card(
                    onClick = onNavigateToPrayerTimes,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF06231A),
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.65f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("home_prayer_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clipToBounds()
                    ) {
                        // Full-bleed 3D Islamic dome clock & emerald prayer mat artwork
                        Image(
                            painter = painterResource(id = R.drawable.img_btn_prayer_times_3d),
                            contentDescription = AppLocalization.get("prayer_times", language),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )

                        // Layered emerald-obsidian scrim keeping text razor-sharp while showcasing the 3D clock & prayer rug
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to Color(0xFF031710).copy(alpha = 0.88f),
                                        0.55f to Color(0xFF041D15).copy(alpha = 0.72f),
                                        1.0f to Color(0xFF031710).copy(alpha = 0.42f)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Black.copy(alpha = 0.14f),
                                        1.0f to Color(0xFF02110C).copy(alpha = 0.56f)
                                    )
                                )
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF052218).copy(alpha = 0.76f))
                                        .border(
                                            width = 1.dp,
                                            color = goldAccent.copy(alpha = 0.72f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = AppLocalization.get("prayer_times", language),
                                        tint = Color(0xFFFDE68A),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${AppLocalization.get("dhuhr", language)}: ${schedule.dhuhr}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.80f),
                                                offset = Offset(0f, 1.5f),
                                                blurRadius = 4f
                                            )
                                        ),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${AppLocalization.get("fajr", language)} ${schedule.fajr} • ${AppLocalization.get("asr", language)} ${schedule.asr} • ${AppLocalization.get("maghrib", language)} ${schedule.maghrib}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.75f),
                                                offset = Offset(0f, 1f),
                                                blurRadius = 3f
                                            )
                                        ),
                                        color = Color(0xFFFEF3C7)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF052218).copy(alpha = 0.74f))
                                    .border(
                                        width = 0.9.dp,
                                        color = goldAccent.copy(alpha = 0.60f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = AppLocalization.get("prayer_times", language),
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Tagline above the 8-box grid
        item {
            Text(
                text = AppLocalization.get("app_tagline", language),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        // 3. Two-Column Grid with Four Evenly Spaced Rows (8 Boxes)
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("home_feature_grid")
            ) {
                featureRows.forEach { (leftBox, rightBox) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max)
                    ) {
                        HomeGridBox(
                            item = leftBox,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HomeGridBox(
                            item = rightBox,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGridBox(
    item: HomeFeatureBoxItem,
    modifier: Modifier = Modifier
) {
    val goldAccent = Color(0xFFD4AF37)
    val deepEmeraldSurface = Color(0xFF06231A)

    Card(
        onClick = item.onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = deepEmeraldSurface,
            contentColor = Color.White
        ),
        border = BorderStroke(
            width = if (item.isPrimaryAccent) 1.5.dp else 1.dp,
            color = if (item.isPrimaryAccent) {
                goldAccent.copy(alpha = 0.85f)
            } else {
                goldAccent.copy(alpha = 0.38f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .height(136.dp)
            .testTag(item.testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed 3D topic artwork
            Image(
                painter = painterResource(id = item.imageRes),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Smooth bottom emerald-obsidian gradient scrim for razor-sharp label legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.08f),
                            0.44f to Color(0xFF041A13).copy(alpha = 0.24f),
                            0.74f to Color(0xFF041A13).copy(alpha = 0.80f),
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

            // Crisp localized button title anchored at bottom
            val isUrduTile = com.example.ui.theme.LocalAppSettings.current.language == AppLanguage.URDU ||
                com.example.ui.theme.containsUrduScript(item.title)
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isUrduTile) 13.sp else 14.sp,
                    lineHeight = if (isUrduTile) 24.sp else 18.sp,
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
