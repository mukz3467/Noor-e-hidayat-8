package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.R
import com.example.data.location.AppLocationManager
import com.example.data.model.AppLanguage
import com.example.data.model.AppTheme
import com.example.data.notification.PrayerNotificationManager
import com.example.data.repository.IslamicCalendarRepository
import com.example.data.repository.PrayerCalculator
import com.example.data.repository.QuranTranslationTafseerRepository
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.VerifiedTafseerCatalog
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.components.NoorTopBar
import com.example.ui.screens.settings.*
import com.example.ui.theme.LocalAppSettings

private data class SettingsSectionMeta(
    val id: String,
    val titleKey: String,
    val keywords: List<String>,
    val icon: ImageVector,
    @DrawableRes val artworkRes: Int
)

@Composable
fun SettingsScreen(
    currentLanguage: AppLanguage,
    currentTheme: AppTheme,
    onLanguageSelected: (AppLanguage) -> Unit,
    onThemeSelected: (AppTheme) -> Unit,
    onNavigateToBookmarks: () -> Unit = {},
    onNavigateToPrayerTimes: () -> Unit = {},
    onNavigateToQibla: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefsRepo = remember(context) { UserPreferencesRepository(context) }
    val appSettings by prefsRepo.appSettings.collectAsStateWithLifecycle()
    val localSettings = LocalAppSettings.current
    val effectiveSettings = remember(appSettings, localSettings, currentTheme, currentLanguage) {
        appSettings.copy(
            language = currentLanguage,
            theme = currentTheme
        )
    }

    val catalogRepo = remember(context) { QuranTranslationTafseerRepository.getInstance(context) }
    val tafseerSources by catalogRepo.observeTafseerSources().collectAsStateWithLifecycle(initialValue = emptyList())
    val translationCatalog by catalogRepo.observeTranslationCatalog().collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedTranslatorIds by catalogRepo.selectedTranslatorIds.collectAsStateWithLifecycle()
    val prayerCalcConfig by PrayerCalculator.calcConfig.collectAsStateWithLifecycle()

    LaunchedEffect(context) {
        AppLocationManager.init(context)
        PrayerCalculator.init(context)
        IslamicCalendarRepository.init(context)
        PrayerNotificationManager.init(context)
        catalogRepo.ensureSeeded()
    }

    var searchQuery by remember { mutableStateOf("") }
    var storageBreakdown by remember { mutableStateOf(prefsRepo.getStorageBreakdown()) }

    // Language and Internet/Storage start expanded so primary settings are immediately visible
    var expandedSections by remember {
        mutableStateOf(setOf("language", "storage"))
    }

    var showPinDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showResetPrefsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val sectionsMeta = remember {
        listOf(
            SettingsSectionMeta(
                id = "language",
                titleKey = "settings_sec_language",
                keywords = listOf("language", "urdu", "arabic", "hindi", "english", "rtl", "country", "currency", "date", "number", "timezone", "زبان", "ملک", "اللغة", "भाषा"),
                icon = Icons.Default.Translate,
                artworkRes = R.drawable.img_settings_language_3d
            ),
            SettingsSectionMeta(
                id = "quran",
                titleKey = "settings_sec_quran",
                keywords = listOf("quran", "arabic font", "uthmani", "rasm", "amiri", "noto", "naskh", "spacing", "ayah", "inline", "bookmark", "قرآن", "خط", "عثمانی", "رسم عثمانی", "القرآن", "العثماني", "क़ुरआन"),
                icon = Icons.Default.MenuBook,
                artworkRes = R.drawable.img_btn_quran_3d
            ),
            SettingsSectionMeta(
                id = "tafseer",
                titleKey = "settings_sec_tafseer",
                keywords = listOf("tafseer", "tafsir", "translator", "scholar", "ibn kathir", "jalalayn", "maarif", "تفسیر", "ترجمہ", "التفسير", "तफ़सीर"),
                icon = Icons.Default.AutoStories,
                artworkRes = R.drawable.img_quran_btn_tafseer_3d
            ),
            SettingsSectionMeta(
                id = "audio",
                titleKey = "settings_sec_audio",
                keywords = listOf("audio", "reciter", "qari", "speed", "repeat", "alafasy", "abdul basit", "sudais", "تلاوت", "قاری", "القارئ", "ऑडियो"),
                icon = Icons.Default.Headphones,
                artworkRes = R.drawable.img_ott_podcast_studio
            ),
            SettingsSectionMeta(
                id = "prayer",
                titleKey = "settings_sec_prayer",
                keywords = listOf("prayer", "qibla", "hijri", "calendar", "ruet", "umm al-qura", "asr", "hanafi", "method", "location", "compass", "نماز", "قبلہ", "ہجری", "القبلة", "नमाज़"),
                icon = Icons.Default.Explore,
                artworkRes = R.drawable.img_btn_prayer_times_3d
            ),
            SettingsSectionMeta(
                id = "notifications",
                titleKey = "settings_sec_notifications",
                keywords = listOf("notification", "alert", "azan", "adhan", "reminder", "adhkar", "hadith", "dua", "dnd", "quiet", "lead time", "vibration", "اذان", "اطلاع", "تنبيه", "सूचना"),
                icon = Icons.Default.Notifications,
                artworkRes = R.drawable.img_settings_notifications_3d
            ),
            SettingsSectionMeta(
                id = "learning",
                titleKey = "settings_sec_learning",
                keywords = listOf("learning", "academy", "hifz", "revision", "goal", "streak", "lesson", "quiz", "تعلیم", "حفظ", "التعلم", "लर्निंग"),
                icon = Icons.Default.School,
                artworkRes = R.drawable.img_btn_quran_learning_3d
            ),
            SettingsSectionMeta(
                id = "storage",
                titleKey = "settings_sec_storage",
                keywords = listOf("wifi", "wi-fi", "mobile data", "streaming", "storage", "cache", "clear cache", "offline", "download", "اسٹوریج", "کیش", "وائی فائی", "التخزين", "कैश"),
                icon = Icons.Default.Storage,
                artworkRes = R.drawable.img_settings_storage_3d
            ),
            SettingsSectionMeta(
                id = "privacy",
                titleKey = "settings_sec_privacy",
                keywords = listOf("privacy", "security", "pin", "lock", "permission", "exact alarm", "battery", "history", "reset preferences", "policy", "رازداری", "پن", "الخصوصية", "गोपनीयता"),
                icon = Icons.Default.Security,
                artworkRes = R.drawable.img_settings_privacy_3d
            ),
            SettingsSectionMeta(
                id = "accessibility",
                titleKey = "settings_sec_accessibility",
                keywords = listOf("accessibility", "contrast", "high contrast", "motion", "reduced motion", "large text", "تباين", "کنٹراسٹ", "सुगम्यता"),
                icon = Icons.Default.AccessibilityNew,
                artworkRes = R.drawable.img_settings_accessibility_3d
            ),
            SettingsSectionMeta(
                id = "about",
                titleKey = "settings_sec_about",
                keywords = listOf("about", "version", "provenance", "source", "diagnostic", "feedback", "tanzil", "help", "ذرائع", "تعارف", "حول", "स्रोत"),
                icon = Icons.Default.Info,
                artworkRes = R.drawable.img_btn_more_3d
            )
        )
    }

    val trimmedQuery = searchQuery.trim()
    val filteredSections = remember(trimmedQuery, currentLanguage) {
        if (trimmedQuery.isBlank()) {
            sectionsMeta
        } else {
            sectionsMeta.filter { meta ->
                val title = AppLocalization.get(meta.titleKey, currentLanguage)
                title.contains(trimmedQuery, ignoreCase = true) ||
                    meta.keywords.any { it.contains(trimmedQuery, ignoreCase = true) }
            }
        }
    }

    Scaffold(
        containerColor = Settings3DSurfaceDeep,
        topBar = {
            NoorTopBar(
                title = AppLocalization.get("settings", currentLanguage),
                language = currentLanguage,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Settings3DSurfaceDeep,
                            Feature3DEmeraldBase,
                            Color(0xFF03100B)
                        )
                    )
                )
        ) {
            val scrollState = rememberScrollState()
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("settings_list")
            ) {
                // Luxury 3D Settings Hero Card matching app-wide 3D aesthetic
                Feature3DScrimCard(
                    artworkRes = R.drawable.img_btn_settings_3d,
                    contentDescription = AppLocalization.get("settings", currentLanguage),
                    shape = RoundedCornerShape(18.dp),
                    borderAlpha = 0.55f,
                    elevation = 4.dp,
                    scrimStartAlpha = 0.90f,
                    scrimMidAlpha = 0.66f,
                    scrimEndAlpha = 0.14f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_hero_3d_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Feature3DThumbnail(
                            artworkRes = R.drawable.img_btn_settings_3d,
                            contentDescription = null,
                            size = 46.dp,
                            cornerRadius = 12.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppLocalization.get("settings", currentLanguage),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "${currentLanguage.nativeName} • ${prayerCalcConfig.method.defaultCountry} • v${com.example.BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Feature3DGoldAccent.copy(alpha = 0.92f),
                                maxLines = 1
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = Feature3DGoldAccent
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = AppLocalization.get("clear_search", currentLanguage),
                                    tint = Feature3DGoldAccent
                                )
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = AppLocalization.get("settings_search_hint", currentLanguage),
                            color = Settings3DTextSecondary.copy(alpha = 0.78f),
                            maxLines = 1
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Settings3DSurfaceTile,
                        unfocusedContainerColor = Settings3DSurfaceBody,
                        focusedBorderColor = Feature3DGoldBorder,
                        unfocusedBorderColor = Feature3DGoldBorder.copy(alpha = 0.35f),
                        cursorColor = Feature3DGoldAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )

                val showShareCard = remember(trimmedQuery) {
                    trimmedQuery.isBlank() || listOf(
                        "share", "link", "copy", "invite", "friend", "app",
                        "شیئر", "لنک", "کاپی", "مشاركة", "رابط", "نسخ", "शेयर", "लिंक", "कॉपी"
                    ).any { it.contains(trimmedQuery, ignoreCase = true) || trimmedQuery.contains(it, ignoreCase = true) }
                }

                if (showShareCard) {
                    ShareApp3DSettingsCard(
                        language = currentLanguage,
                        context = context
                    )
                }

                filteredSections.forEach { meta ->
                    key(meta.id) {
                        val isExpanded = if (trimmedQuery.isNotBlank()) true else expandedSections.contains(meta.id)
                        val summary = when (meta.id) {
                            "language" -> "${currentLanguage.nativeName} • ${effectiveSettings.dateFormat.id.uppercase()}"
                            "quran" -> "${effectiveSettings.arabicFontSize.toInt()}sp • ${effectiveSettings.arabicFontOption.name}"
                            "tafseer" -> {
                                val langSources = tafseerSources.filter {
                                    it.onlineAllowed && it.originalLanguage.equals(currentLanguage.code, ignoreCase = true)
                                }
                                langSources.firstOrNull { it.id == effectiveSettings.defaultTafseerScholarId }?.bookTitle
                                    ?: langSources.firstOrNull()?.bookTitle
                                    ?: VerifiedTafseerCatalog.onlineEditionsFor(currentLanguage).firstOrNull()?.bookTitle
                                    ?: ""
                            }
                            "audio" -> loc(
                                currentLanguage,
                                "${effectiveSettings.audioPlaybackSpeed}x • Repeat ${effectiveSettings.ayahRepeatCount}x",
                                "${effectiveSettings.audioPlaybackSpeed}x • تکرار ${effectiveSettings.ayahRepeatCount}x",
                                "${effectiveSettings.audioPlaybackSpeed}x • تكرار ${effectiveSettings.ayahRepeatCount}x",
                                "${effectiveSettings.audioPlaybackSpeed}x • दोहराव ${effectiveSettings.ayahRepeatCount}x"
                            )
                            "prayer" -> "${prayerCalcConfig.method.defaultCountry} • ${prayerCalcConfig.asrJuristic.name}"
                            "notifications" -> if (effectiveSettings.notificationsEnabled) {
                                loc(currentLanguage, "Active", "فعال", "مفعّل", "सक्रिय")
                            } else {
                                loc(currentLanguage, "Paused", "بند", "متوقف", "रुका हुआ")
                            }
                            "learning" -> loc(
                                currentLanguage,
                                "${effectiveSettings.dailyGoalLevel.minutesPerDay} min/day",
                                "${effectiveSettings.dailyGoalLevel.minutesPerDay} منٹ یومیہ",
                                "${effectiveSettings.dailyGoalLevel.minutesPerDay} دقيقة/يوم",
                                "${effectiveSettings.dailyGoalLevel.minutesPerDay} मिनट/दिन"
                            )
                            "storage" -> {
                                val netLabel = if (effectiveSettings.wifiOnlyDownloads) {
                                    loc(currentLanguage, "Wi-Fi Only", "صرف وائی فائی", "واي فاي فقط", "केवल वाई-फ़ाई")
                                } else {
                                    loc(currentLanguage, "Any Network", "تمام نیٹ ورکس", "أي شبكة", "कोई भी नेटवर्क")
                                }
                                val cacheLabel = loc(currentLanguage, "Cache", "کیش", "مؤقت", "कैश")
                                "$netLabel • $cacheLabel ${formatBytesReadable(storageBreakdown.cacheBytes)}"
                            }
                            "privacy" -> if (effectiveSettings.isPinLockEnabled) {
                                loc(currentLanguage, "PIN Lock Active", "پن لاک فعال", "القفل مفعّل", "पिन लॉक सक्रिय")
                            } else {
                                loc(currentLanguage, "No PIN Lock", "پن لاک بند", "بدون قفل", "पिन लॉक नहीं")
                            }
                            "accessibility" -> loc(
                                currentLanguage,
                                "${(effectiveSettings.uiTextScale * 100).toInt()}% text",
                                "${(effectiveSettings.uiTextScale * 100).toInt()}% متن",
                                "${(effectiveSettings.uiTextScale * 100).toInt()}% نص",
                                "${(effectiveSettings.uiTextScale * 100).toInt()}% टेक्स्ट"
                            )
                            "about" -> "v${com.example.BuildConfig.VERSION_NAME}"
                            else -> ""
                        }

                        SettingsSectionCard(
                            sectionId = meta.id,
                            title = AppLocalization.get(meta.titleKey, currentLanguage),
                            summary = summary,
                            icon = meta.icon,
                            artworkRes = meta.artworkRes,
                            expanded = isExpanded,
                            onToggleExpand = {
                                expandedSections = if (expandedSections.contains(meta.id)) {
                                    expandedSections - meta.id
                                } else {
                                    expandedSections + meta.id
                                }
                            }
                        ) {
                            when (meta.id) {
                                "language" -> LanguageRegionSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    context = context,
                                    prefsRepo = prefsRepo,
                                    onLanguageSelected = { newLang ->
                                        prefsRepo.setLanguage(newLang)
                                        onLanguageSelected(newLang)
                                    }
                                )
                                "quran" -> QuranReadingSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    prefsRepo = prefsRepo,
                                    onNavigateToBookmarks = onNavigateToBookmarks
                                )
                                "tafseer" -> TafseerTranslationSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    prefsRepo = prefsRepo,
                                    tafseerSources = tafseerSources,
                                    translationCatalog = translationCatalog,
                                    selectedTranslatorIds = selectedTranslatorIds,
                                    catalogRepo = catalogRepo
                                )
                                "audio" -> AudioPlaybackSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    prefsRepo = prefsRepo
                                )
                                "prayer" -> PrayerLocationSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    context = context,
                                    prefsRepo = prefsRepo,
                                    onNavigateToPrayerTimes = onNavigateToPrayerTimes,
                                    onNavigateToQibla = onNavigateToQibla
                                )
                                "notifications" -> NotificationsRemindersSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    context = context,
                                    prefsRepo = prefsRepo
                                )
                                "learning" -> LearningRoutineSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    context = context,
                                    prefsRepo = prefsRepo
                                )
                                "storage" -> InternetStorageSectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    context = context,
                                    prefsRepo = prefsRepo,
                                    storageBreakdown = storageBreakdown,
                                    onRefreshStorage = { storageBreakdown = prefsRepo.getStorageBreakdown() }
                                )
                                "privacy" -> PrivacySecuritySectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    context = context,
                                    onOpenPinDialog = { showPinDialog = true },
                                    onOpenClearHistoryDialog = { showClearHistoryDialog = true },
                                    onOpenResetPrefsDialog = { showResetPrefsDialog = true },
                                    onOpenPrivacyDialog = { showPrivacyDialog = true }
                                )
                                "accessibility" -> AccessibilitySectionContent(
                                    language = currentLanguage,
                                    settings = effectiveSettings,
                                    prefsRepo = prefsRepo
                                )
                                "about" -> AboutProvenanceSectionContent(
                                    language = currentLanguage,
                                    context = context
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = Settings3DSurfaceBody,
            titleContentColor = Feature3DGoldAccent,
            textContentColor = Settings3DTextPrimary,
            title = {
                Text(
                    text = if (effectiveSettings.isPinLockEnabled) {
                        loc(currentLanguage, "Update or Disable App PIN", "ایپ پن تبدیل یا بند کریں", "تحديث أو تعطيل رمز التطبيق", "ऐप पिन बदलें या हटाएं")
                    } else {
                        loc(currentLanguage, "Set 4-Digit App PIN", "4 ہندسوں کا پن سیٹ کریں", "تعيين رمز PIN من 4 أرقام", "4-अंकीय ऐप पिन सेट करें")
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) { pinInput = it; pinError = null } },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        label = {
                            Text(
                                loc(currentLanguage, "4-digit PIN", "4 ہندسوں کا پن", "رمز من 4 أرقام", "4 अंकों का पिन"),
                                color = Settings3DTextSecondary
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Settings3DSurfaceTile,
                            unfocusedContainerColor = Settings3DSurfaceDeep,
                            focusedBorderColor = Feature3DGoldBorder,
                            unfocusedBorderColor = Feature3DGoldBorder.copy(alpha = 0.4f),
                            cursorColor = Feature3DGoldAccent
                        ),
                        isError = pinError != null,
                        supportingText = pinError?.let { err -> { Text(err, color = Settings3DDangerTint) } },
                        modifier = Modifier.fillMaxWidth().testTag("pin_setup_input")
                    )
                    if (effectiveSettings.isPinLockEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                prefsRepo.setAppPin(null)
                                showPinDialog = false
                                Toast.makeText(
                                    context,
                                    loc(currentLanguage, "App PIN Lock disabled", "ایپ پن لاک ہٹا دیا گیا", "تم تعطيل رمز القفل", "ऐप पिन लॉक बंद हो गया"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.testTag("disable_pin_btn")
                        ) {
                            Text(
                                loc(currentLanguage, "Disable Existing PIN", "موجودہ پن ہٹائیں", "إلغاء الرمز الحالي", "मौजूदा पिन हटाएं"),
                                color = Settings3DDangerTint
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Feature3DGoldBorder,
                        contentColor = Feature3DEmeraldBase
                    ),
                    onClick = {
                        if (pinInput.length == 4) {
                            prefsRepo.setAppPin(pinInput)
                            showPinDialog = false
                            Toast.makeText(
                                context,
                                loc(currentLanguage, "App PIN saved", "ایپ پن محفوظ ہو گیا", "تم حفظ الرمز", "ऐप पिन सहेजा गया"),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            pinError = loc(currentLanguage, "Please enter 4 digits", "براہِ کرم 4 ہندسے درج کریں", "يرجى إدخال 4 أرقام", "कृपया 4 अंक दर्ज करें")
                        }
                    },
                    modifier = Modifier.testTag("save_pin_btn")
                ) {
                    Text(loc(currentLanguage, "Save PIN", "محفوظ کریں", "حفظ", "सहेजें"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPinDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Settings3DTextSecondary)
                ) {
                    Text(loc(currentLanguage, "Cancel", "منسوخ", "إلغاء", "रद्द करें"))
                }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = Settings3DSurfaceBody,
            titleContentColor = Feature3DGoldAccent,
            textContentColor = Settings3DTextPrimary,
            title = {
                Text(
                    loc(currentLanguage, "Clear Reading History?", "مطالعہ کا ریکارڈ صاف کریں؟", "مسح سجل القراءة؟", "पठन इतिहास साफ़ करें?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    loc(
                        currentLanguage,
                        "This clears recent Dua & Hadith history only. Saved Bookmarks, Favorites, and Learning progress remain safe.",
                        "صرف حالیہ دعا و حدیث کی تاریخ صاف ہوگی۔ بک مارکس، پسندیدہ اور تعلیمی پیشرفت محفوظ رہے گی۔",
                        "سيتم مسح سجل القراءة الأخير فقط مع بقاء المفضلة وتقدم التعلم.",
                        "केवल हालिया इतिहास साफ़ होगा। सहेजे गए बुकमार्क व प्रगति सुरक्षित रहेंगे।"
                    ),
                    color = Settings3DTextSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Feature3DGoldBorder,
                        contentColor = Feature3DEmeraldBase
                    ),
                    onClick = {
                        prefsRepo.clearReadingHistory()
                        showClearHistoryDialog = false
                        Toast.makeText(
                            context,
                            loc(currentLanguage, "Recent history cleared", "حالیہ تاریخ صاف ہو گئی", "تم مسح السجل الحديث", "हालिया इतिहास साफ़ हुआ"),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("confirm_clear_history_btn")
                ) {
                    Text(loc(currentLanguage, "Clear History", "صاف کریں", "مسح", "साफ़ करें"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearHistoryDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Settings3DTextSecondary)
                ) {
                    Text(loc(currentLanguage, "Cancel", "منسوخ", "إلغاء", "रद्द करें"))
                }
            }
        )
    }

    if (showResetPrefsDialog) {
        AlertDialog(
            onDismissRequest = { showResetPrefsDialog = false },
            containerColor = Settings3DSurfaceBody,
            titleContentColor = Feature3DGoldAccent,
            textContentColor = Settings3DTextPrimary,
            title = {
                Text(
                    AppLocalization.get("settings_reset_prefs", currentLanguage),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    loc(
                        currentLanguage,
                        "Themes, fonts, playback speed, and reminder toggles will return to defaults. Your Bookmarks, Offline Audio, Podcasts, Hadith Packs, Tasbeeh, and Academy progress will NOT be touched.",
                        "تھیم، فونٹ اور یاد دہانیاں اصل حالت پر آ جائیں گی۔ آپ کے بک مارکس، آف لائن آڈیو، پوڈکاسٹس، تسبیح اور اکیڈمی ریکارڈ ہرگز حذف نہیں ہوں گے۔",
                        "ستعود الإعدادات للافتراضي دون المساس بالمفضلة أو التنزيلات أو التقدم.",
                        "थीम, फ़ॉन्ट व रिमाइंडर डिफ़ॉल्ट हो जाएंगे। आपके बुकमार्क, डाउनलोड, तस्बीह और प्रगति पूरी तरह सुरक्षित रहेंगे।"
                    ),
                    color = Settings3DTextSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB91C1C),
                        contentColor = Color.White
                    ),
                    onClick = {
                        prefsRepo.resetPreferencesOnly()
                        onLanguageSelected(AppLanguage.ENGLISH)
                        onThemeSelected(AppTheme.EMERALD_GOLD)
                        showResetPrefsDialog = false
                        Toast.makeText(
                            context,
                            loc(currentLanguage, "Preferences reset to defaults", "ترتیبات اصل حالت پر بحال ہو گئیں", "تمت إعادة التفضيلات إلى الافتراضي", "प्राथमिकताएं डिफ़ॉल्ट पर रीसेट हुईं"),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("confirm_reset_prefs_btn")
                ) {
                    Text(loc(currentLanguage, "Reset", "ری سیٹ", "إعادة ضبط", "रीसेट"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetPrefsDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Settings3DTextSecondary)
                ) {
                    Text(loc(currentLanguage, "Cancel", "منسوخ", "إلغاء", "रद्द करें"))
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = Settings3DSurfaceBody,
            titleContentColor = Feature3DGoldAccent,
            textContentColor = Settings3DTextPrimary,
            title = {
                Text(
                    loc(currentLanguage, "Privacy & Transparency", "رازداری اور شفافیت", "الخصوصية والشفافية", "गोपनीयता और पारदर्शिता"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.URDU -> "• کوئی اکاؤنٹ لاگ ان یا اینالیٹکس ٹریکنگ شامل نہیں ہے۔\n" +
                            "• مقام کے کوآرڈینیٹس صرف آپ کے فون پر نماز اور قبلہ کے حساب کے لیے محفوظ رہتے ہیں۔\n" +
                            "• بک مارکس، تسبیح، اکیڈمی ریکارڈ اور ایپ پن صرف آپ کی ڈیوائس پر محفوظ رہتے ہیں۔\n" +
                            "• انٹرنیٹ صرف تلاوت، پوڈکاسٹس، لائیو حرمین، آن لائن تفسیر یا کرنسی ریٹ کے لیے استعمال ہوتا ہے۔"
                        AppLanguage.ARABIC -> "• لا يوجد تسجيل دخول ولا تتبع إحصائي للمستخدم.\n" +
                            "• تبقى إحداثيات الموقع محلياً على جهازك لحساب المواقيت واتجاه القبلة.\n" +
                            "• تبقى المفضلة والتسبيح وتقدم التعلم ورمز القفل محلياً على الجهاز.\n" +
                            "• يُستخدم الإنترنت فقط عند تشغيل التلاوات أو البث المباشر أو تنزيل التفاسير والبيانات."
                        AppLanguage.HINDI -> "• कोई अकाउंट लॉगिन या एनालिटिक्स ट्रैकिंग नहीं की जाती।\n" +
                            "• स्थान निर्देशांक केवल आपके डिवाइस पर नमाज़ और क़िबला गणना के लिए रहते हैं।\n" +
                            "• बुकमार्क, तस्बीह, लर्निंग प्रगति और ऐप पिन हैश पूरी तरह डिवाइस पर सुरक्षित रहते हैं।\n" +
                            "• इंटरनेट केवल तिलावत, पॉडकास्ट, लाइव हरमैन या तफ़सीर डाउनलोड के लिए उपयोग होता है।"
                        AppLanguage.ENGLISH -> "• No account login or analytics tracking is used.\n" +
                            "• Location coordinates stay local on your device for Prayer Times and Qibla calculations (system Geocoder is used only when resolving city names).\n" +
                            "• Bookmarks, Tasbeeh counts, Academy progress, and App PIN hash (salted SHA-256) remain strictly on device.\n" +
                            "• Network access is used solely when you choose to stream/download Quran audio, Podcasts, Live Haramain feeds, Tafseer online editions, or Zakat currency rates."
                    },
                    color = Settings3DTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Feature3DGoldAccent)
                ) {
                    Text(loc(currentLanguage, "Understood", "ٹھیک ہے", "موافق", "समझ गया"), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

internal const val APP_DOWNLOAD_PAGE_URL =
    "https://github.com/mukz3467/Noor-e-hidayat-7/releases/latest"

private fun prepareShareableApkFile(context: Context): File? {
    val sourcePath = context.applicationInfo?.sourceDir ?: return null
    val sourceFile = File(sourcePath)
    if (!sourceFile.exists() || !sourceFile.isFile || !sourceFile.canRead() || sourceFile.length() <= 0L) {
        return null
    }
    val sharedDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
    val targetFile = File(sharedDir, "Noor-e-Hidayat.apk")
    val isUpToDate = targetFile.exists() &&
        targetFile.length() == sourceFile.length() &&
        targetFile.lastModified() >= sourceFile.lastModified()
    if (!isUpToDate) {
        sourceFile.inputStream().use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
    return targetFile.takeIf { it.exists() && it.length() > 0L }
}

@Composable
private fun ShareApp3DSettingsCard(
    language: AppLanguage,
    context: Context
) {
    val appShareUrl = APP_DOWNLOAD_PAGE_URL
    var linkCopied by remember { mutableStateOf(false) }
    var isPreparingApk by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(linkCopied) {
        if (linkCopied) {
            delay(2500L)
            linkCopied = false
        }
    }

    val shareText = loc(
        language,
        "Download Noor-e-Hidayat — Quran, Prayer Times, Qibla, Live Makkah & Madinah, Mosque Finder and more:\n$appShareUrl",
        "نورِ ہدایت ایپ ڈاؤن لوڈ کریں — قرآن، اوقاتِ نماز، قبلہ، لائیو مکہ و مدینہ، مسجد فائنڈر اور مزید:\n$appShareUrl",
        "حمّل تطبيق نور الهداية — القرآن الكريم، مواقيت الصلاة، القبلة، البث المباشر لمكة والمدينة والمزيد:\n$appShareUrl",
        "नूर-ए-हिदायत ऐप डाउनलोड करें — क़ुरआन, नमाज़ के समय, क़िबला, लाइव मक्का व मदीना और बहुत कुछ:\n$appShareUrl"
    )

    val copyAppLink: () -> Unit = {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Noor-e-Hidayat", appShareUrl))
        linkCopied = true
        Toast.makeText(
            context,
            loc(
                language,
                "Download link copied to clipboard",
                "ڈاؤن لوڈ لنک کاپی ہو گیا",
                "تم نسخ رابط التحميل",
                "डाउनलोड लिंक कॉपी हो गया"
            ),
            Toast.LENGTH_SHORT
        ).show()
    }

    val shareAppLink: () -> Unit = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                loc(language, "Noor-e-Hidayat App", "نورِ ہدایت ایپ", "تطبيق نور الهداية", "नूर-ए-हिदायत ऐप")
            )
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            loc(language, "Share Noor-e-Hidayat", "نورِ ہدایت شیئر کریں", "مشاركة نور الهداية", "नूर-ए-हिदायत शेयर करें")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    val shareApkFileDirectly: () -> Unit = {
        if (!isPreparingApk) {
            isPreparingApk = true
            scope.launch {
                val apkFile = withContext(Dispatchers.IO) {
                    runCatching { prepareShareableApkFile(context) }.getOrNull()
                }
                isPreparingApk = false
                if (apkFile != null) {
                    val launched = runCatching {
                        val apkUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            apkFile
                        )
                        val apkIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/vnd.android.package-archive"
                            putExtra(Intent.EXTRA_STREAM, apkUri)
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                loc(
                                    language,
                                    "Noor-e-Hidayat APK",
                                    "نورِ ہدایت APK",
                                    "ملف نور الهداية APK",
                                    "नूर-ए-हिदायत APK"
                                )
                            )
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            clipData = ClipData.newUri(context.contentResolver, "Noor-e-Hidayat.apk", apkUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        val chooser = Intent.createChooser(
                            apkIntent,
                            loc(
                                language,
                                "Send Noor-e-Hidayat APK",
                                "نورِ ہدایت APK فائل بھیجیں",
                                "إرسال ملف نور الهداية APK",
                                "नूर-ए-हिदायत APK भेजें"
                            )
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(chooser)
                    }.isSuccess
                    if (!launched) {
                        shareAppLink()
                    }
                } else {
                    shareAppLink()
                }
            }
        }
    }

    Feature3DScrimCard(
        artworkRes = R.drawable.img_settings_share_3d,
        contentDescription = loc(language, "Share App", "ایپ شیئر کریں", "مشاركة التطبيق", "ऐप शेयर करें"),
        shape = RoundedCornerShape(18.dp),
        borderAlpha = 0.65f,
        elevation = 5.dp,
        scrimStartAlpha = 0.92f,
        scrimMidAlpha = 0.72f,
        scrimEndAlpha = 0.16f,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_share_app_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Feature3DThumbnail(
                    artworkRes = R.drawable.img_settings_share_3d,
                    contentDescription = null,
                    size = 54.dp,
                    cornerRadius = 14.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = loc(
                            language,
                            "Share Noor-e-Hidayat",
                            "نورِ ہدایت ایپ شیئر کریں",
                            "مشاركة تطبيق نور الهداية",
                            "नूर-ए-हिदायत ऐप शेयर करें"
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = loc(
                            language,
                            "Send direct APK file or share free download link",
                            "براہِ راست APK فائل بھیجیں یا مفت ڈاؤن لوڈ لنک شیئر کریں",
                            "أرسل ملف APK مباشرةً أو شارك رابط التحميل المجاني",
                            "सीधे APK फ़ाइल भेजें या मुफ़्त डाउनलोड लिंक शेयर करें"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Feature3DGoldAccent.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Settings3DSurfaceDeep.copy(alpha = 0.75f),
                border = BorderStroke(0.9.dp, Feature3DGoldBorder.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = copyAppLink)
                    .testTag("settings_share_link_preview")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = Feature3DGoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = appShareUrl,
                        style = MaterialTheme.typography.labelSmall,
                        color = Settings3DTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = copyAppLink,
                    colors = settings3DOutlinedButtonColors(),
                    border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.72f)),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_copy_link_btn")
                ) {
                    Icon(
                        imageVector = if (linkCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (linkCopied) {
                            loc(language, "Copied!", "کاپی ہو گیا!", "تم النسخ!", "कॉपी हो गया!")
                        } else {
                            loc(language, "Copy Link", "لنک کاپی کریں", "نسخ الرابط", "लिंक कॉपी करें")
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = shareAppLink,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Feature3DGoldBorder,
                        contentColor = Feature3DEmeraldBase
                    ),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_share_app_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = loc(language, "Share Link", "لنک شیئر کریں", "مشاركة الرابط", "लिंक शेयर करें"),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = shareApkFileDirectly,
                enabled = !isPreparingApk,
                colors = settings3DOutlinedButtonColors(),
                border = BorderStroke(1.dp, Feature3DGoldAccent.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("settings_share_apk_btn")
            ) {
                if (isPreparingApk) {
                    CircularProgressIndicator(
                        color = Feature3DGoldAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.InstallMobile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = loc(
                        language,
                        "Send APK Directly (WhatsApp / SHAREit)",
                        "براہِ راست APK بھیجیں (واٹس ایپ / شیئر اٹ)",
                        "إرسال ملف APK مباشرةً (واتساب / شير إت)",
                        "सीधे APK भेजें (व्हाट्सएप / शेयरइट)"
                    ),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

