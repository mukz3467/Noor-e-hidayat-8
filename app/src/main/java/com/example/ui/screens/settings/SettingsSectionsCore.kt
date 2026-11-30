@file:OptIn(ExperimentalLayoutApi::class)
package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.TafseerSourceEntity
import com.example.data.db.TranslationCatalogEntity
import com.example.data.model.*
import com.example.data.repository.QuranData
import com.example.data.repository.QuranTranslationTafseerRepository
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.VerifiedTafseerCatalog
import com.example.data.zakat.ZakatCurrencyCatalog
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.theme.AppAccentPresets
import com.example.ui.theme.ThemeContrastUtils
import com.example.ui.theme.resolveArabicFontFamily
import kotlin.math.roundToInt

@Composable
internal fun LanguageRegionSectionContent(
    language: AppLanguage,
    settings: AppSettingsState,
    context: android.content.Context,
    prefsRepo: UserPreferencesRepository,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    val initialSelection = remember { ZakatCurrencyCatalog.loadPersistedSelection(context) }
    var savedCountryIso by remember { mutableStateOf(initialSelection.first.isoCode) }
    var savedCurrencyCode by remember { mutableStateOf(initialSelection.second.code) }
    var showCountryDialog by remember { mutableStateOf(false) }

    SettingsFieldLabel(AppLocalization.get("language_selector", language))

    AppLanguage.entries.forEach { lang ->
        val isSelected = language == lang
        val dirLabel = if (lang.isRtl) {
            loc(language, "RTL (Right-to-Left)", "دائیں سے بائیں (RTL)", "من اليمين إلى اليسار (RTL)", "दाएँ से बाएँ (RTL)")
        } else {
            loc(language, "LTR (Left-to-Right)", "بائیں سے دائیں (LTR)", "من اليسار إلى اليمين (LTR)", "बाएँ से दाएँ (LTR)")
        }
        Settings3DOptionRow(
            title = lang.nativeName,
            subtitle = "${lang.displayName} • $dirLabel",
            selected = isSelected,
            onClick = { onLanguageSelected(lang) },
            modifier = Modifier.testTag("lang_option_${lang.code}")
        )
    }

    Settings3DDivider()

    // Country & Currency 3D visual action row
    val activeCountry = ZakatCurrencyCatalog.findCountry(savedCountryIso)
    SettingsActionRow(
        title = loc(language, "Country & Currency", "ملک اور کرنسی", "البلد والعملة", "देश और मुद्रा"),
        subtitle = "${activeCountry.flagEmoji} ${activeCountry.displayName} • $savedCurrencyCode",
        icon = Icons.Default.Public,
        artworkRes = R.drawable.img_settings_language_3d,
        onClick = { showCountryDialog = true },
        testTag = "settings_country_currency_btn"
    )

    // Date Format
    SettingsFieldLabel(loc(language, "Date Display Format", "تاریخ کا انداز", "تنسيق التاريخ", "तिथि प्रारूप"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val options = listOf(
            DateFormatOption.DMY to "DD MMM YYYY",
            DateFormatOption.MDY to "MMM DD, YYYY",
            DateFormatOption.YMD to "YYYY-MM-DD",
            DateFormatOption.HIJRI_FIRST to loc(language, "Hijri First", "ہجری پہلے", "الهجري أولاً", "हिजरी पहले")
        )
        options.forEach { (opt, label) ->
            val selected = settings.dateFormat == opt
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setDateFormat(opt) },
                label = { Text(label) },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("date_format_${opt.id}")
            )
        }
    }

    // Number Format
    SettingsFieldLabel(loc(language, "Numerals Format", "اعداد کا انداز", "تنسيق الأرقام", "अंक प्रारूप"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val isWestern = settings.numberFormat == NumberFormatOption.WESTERN
        FilterChip(
            selected = isWestern,
            onClick = { prefsRepo.setNumberFormat(NumberFormatOption.WESTERN) },
            label = { Text(loc(language, "123 (Western)", "123 (انگریزی اعداد)", "123 (أرقام غربية)", "123 (अंग्रेज़ी अंक)")) },
            colors = settings3DChipColors(),
            border = settings3DChipBorder(isWestern),
            modifier = Modifier.testTag("number_format_western")
        )
        val isIndic = settings.numberFormat == NumberFormatOption.LOCALE_INDIC
        FilterChip(
            selected = isIndic,
            onClick = { prefsRepo.setNumberFormat(NumberFormatOption.LOCALE_INDIC) },
            label = { Text(loc(language, "١٢٣ (Arabic/Indic)", "۱۲۳ (مقامی اعداد)", "١٢٣ (أرقام عربية)", "१२३ (स्थानीय अंक)")) },
            colors = settings3DChipColors(),
            border = settings3DChipBorder(isIndic),
            modifier = Modifier.testTag("number_format_indic")
        )
    }

    Spacer(modifier = Modifier.height(6.dp))
    SettingsSwitchRow(
        title = loc(language, "Show Timezone Label", "ٹائم زون لیبل دکھائیں", "إظهار المنطقة الزمنية", "समयक्षेत्र लेबल दिखाएँ"),
        subtitle = loc(language, "Display active city timezone on Prayer & Calendar screens", "نماز اور تقویم پر ٹائم زون دکھائیں", "عرض اسم المنطقة الزمنية في المواقيت", "नमाज़ और कैलेंडर में समयक्षेत्र दिखाएँ"),
        checked = settings.showTimezoneLabel,
        onCheckedChange = { prefsRepo.setShowTimezoneLabel(it) },
        switchTestTag = "timezone_label_switch"
    )

    if (showCountryDialog) {
        var countrySearch by remember { mutableStateOf("") }
        val filtered = remember(countrySearch) {
            ZakatCurrencyCatalog.searchCountries(countrySearch)
        }
        AlertDialog(
            onDismissRequest = { showCountryDialog = false },
            containerColor = Settings3DSurfaceBody,
            titleContentColor = Feature3DGoldAccent,
            textContentColor = Settings3DTextPrimary,
            title = {
                Text(
                    text = loc(language, "Select Country & Currency", "ملک اور کرنسی منتخب کریں", "اختر البلد والعملة", "देश और मुद्रा चुनें"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.heightIn(max = 380.dp)) {
                    OutlinedTextField(
                        value = countrySearch,
                        onValueChange = { countrySearch = it },
                        singleLine = true,
                        label = {
                            Text(
                                loc(language, "Search country or currency", "تلاش کریں", "ابحث", "खोजें"),
                                color = Settings3DTextSecondary
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Settings3DSurfaceTile,
                            unfocusedContainerColor = Settings3DSurfaceDeep,
                            focusedBorderColor = Feature3DGoldBorder,
                            unfocusedBorderColor = Feature3DGoldBorder.copy(alpha = 0.35f),
                            cursorColor = Feature3DGoldAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.foundation.lazy.LazyColumn {
                        items(filtered.size) { idx ->
                            val c = filtered[idx]
                            val isSelectedCountry = c.isoCode == savedCountryIso
                            Settings3DOptionRow(
                                title = "${c.flagEmoji} ${c.displayName}",
                                subtitle = c.primaryCurrencyCode,
                                selected = isSelectedCountry,
                                onClick = {
                                    ZakatCurrencyCatalog.saveSelectedCountry(context, c.isoCode)
                                    ZakatCurrencyCatalog.saveSelectedCurrency(context, c.primaryCurrencyCode)
                                    savedCountryIso = c.isoCode
                                    savedCurrencyCode = c.primaryCurrencyCode
                                    showCountryDialog = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showCountryDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Feature3DGoldAccent)
                ) {
                    Text(loc(language, "Close", "بند کریں", "إغلاق", "बंद करें"))
                }
            }
        )
    }
}

@Composable
internal fun AppearanceSectionContent(
    language: AppLanguage,
    currentTheme: AppTheme,
    settings: AppSettingsState,
    prefsRepo: UserPreferencesRepository,
    onThemeSelected: (AppTheme) -> Unit
) {
    SettingsFieldLabel(AppLocalization.get("theme_selector", language))

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppTheme.entries.forEach { themeItem ->
            val isSelected = currentTheme == themeItem
            val bgColor = Color(themeItem.swatchBackgroundHex)
            val primColor = Color(themeItem.swatchPrimaryHex)
            val secColor = Color(themeItem.swatchSecondaryHex)
            val accColor = Color(themeItem.swatchAccentHex)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFF15533E) else Settings3DSurfaceTile.copy(alpha = 0.72f))
                    .border(
                        width = if (isSelected) 1.4.dp else 0.8.dp,
                        color = if (isSelected) Feature3DGoldBorder else Feature3DGoldBorder.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onThemeSelected(themeItem) }
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("theme_option_${themeItem.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-6).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(bgColor, primColor, secColor, accColor).forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = themeItem.localizedTitle(language),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) Feature3DGoldAccent else Settings3DTextPrimary
                        )
                        Text(
                            text = if (themeItem.isDarkDefault) {
                                loc(language, "Dark Palette", "تاریک تھیم", "مظهر داكن", "डार्क पैलेट")
                            } else {
                                loc(language, "Light Palette", "روشن تھیم", "مظهر نهاري", "लाइट पैलेट")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Settings3DTextSecondary
                        )
                    }
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected theme",
                        tint = Feature3DGoldAccent
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))
    SettingsFieldLabel(AppLocalization.get("settings_appearance_mode", language))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            AppearanceMode.SYSTEM to AppLocalization.get("settings_mode_system", language),
            AppearanceMode.LIGHT to AppLocalization.get("settings_mode_light", language),
            AppearanceMode.DARK to AppLocalization.get("settings_mode_dark", language)
        ).forEach { (mode, label) ->
            val selected = settings.appearanceMode == mode
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setAppearanceMode(mode) },
                label = { Text(label) },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("appearance_mode_${mode.id}")
            )
        }
    }

    SettingsFieldLabel(loc(language, "Custom Accent Color", "من پسند نمایاں رنگ", "لون التمييز المخصص", "कस्टम एक्सेंट रंग"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppAccentPresets.forEach { preset ->
            val selected = (settings.customAccentHex ?: 0L) == preset.colorHex
            val swatch = if (preset.colorHex == 0L) Color(currentTheme.swatchPrimaryHex) else Color(preset.colorHex)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { prefsRepo.setCustomAccentHex(if (preset.colorHex == 0L) null else preset.colorHex) }
                    )
                    .padding(4.dp)
                    .testTag("accent_preset_${preset.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Feature3DGoldAccent else Feature3DGoldBorder.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = preset.localizedLabel(language),
                            tint = ThemeContrastUtils.bestOnColor(swatch),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = preset.localizedLabel(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = Settings3DTextSecondary,
                    maxLines = 1
                )
            }
        }
    }

    SettingsFieldLabel(
        loc(
            language,
            "Interface Text Scale (${(settings.uiTextScale * 100).roundToInt()}%)",
            "اسکرین متن کا سائز (${(settings.uiTextScale * 100).roundToInt()}%)",
            "مقياس نص الواجهة (${(settings.uiTextScale * 100).roundToInt()}%)",
            "इंटरफ़ेस टेक्स्ट आकार (${(settings.uiTextScale * 100).roundToInt()}%)"
        )
    )
    Slider(
        value = settings.uiTextScale,
        onValueChange = { prefsRepo.setUiTextScale(it) },
        valueRange = 0.85f..1.35f,
        steps = 4,
        colors = settings3DSliderColors(),
        modifier = Modifier.testTag("ui_text_scale_slider")
    )

    SettingsFieldLabel(loc(language, "Card Surface Style", "کارڈ کا انداز", "نمط البطاقات", "कार्ड शैली"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            CardAppearanceStyle.ELEVATED to loc(language, "Elevated", "سایہ دار", "بارز", "उभरा हुआ"),
            CardAppearanceStyle.OUTLINED to loc(language, "Outlined", "بارڈر والا", "محدد", "बॉर्डर"),
            CardAppearanceStyle.FLAT to loc(language, "Flat", "سادہ", "مسطح", "सपाट")
        ).forEach { (style, label) ->
            val selected = settings.cardStyle == style
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setCardStyle(style) },
                label = { Text(label) },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("card_style_${style.id}")
            )
        }
    }

    SettingsFieldLabel(loc(language, "Interface Font Style", "فونٹ اسٹائل", "خط الواجهة", "फ़ॉन्ट शैली"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            UiFontStyleOption.DEFAULT to loc(language, "System Default", "سسٹم", "النظام", "सिस्टम"),
            UiFontStyleOption.SERIF to loc(language, "Classical Serif", "کلاسیکی سیرف", "كلاسيكي", "क्लासिक सेरिफ़"),
            UiFontStyleOption.SANS_CLEAN to loc(language, "Modern Sans", "ماڈرن سانس", "عصري", "आधुनिक सैंस")
        ).forEach { (style, label) ->
            val selected = settings.uiFontStyle == style
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setUiFontStyle(style) },
                label = { Text(label) },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected)
            )
        }
    }

    SettingsSwitchRow(
        title = loc(language, "Show Quick Prayer Card on Home", "ہوم اسکرین پر نماز کارڈ دکھائیں", "إظهار بطاقة الصلاة بالرئيسية", "होम पर नमाज़ कार्ड दिखाएँ"),
        checked = settings.showHomePrayerCard,
        onCheckedChange = { prefsRepo.setShowHomePrayerCard(it) },
        switchTestTag = "home_prayer_card_switch"
    )

    OutlinedButton(
        onClick = { prefsRepo.resetThemeToDefault() },
        colors = settings3DOutlinedButtonColors(),
        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .height(48.dp)
            .testTag("reset_theme_btn")
    ) {
        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(AppLocalization.get("settings_reset_theme", language))
    }
}

@Composable
internal fun QuranReadingSectionContent(
    language: AppLanguage,
    settings: AppSettingsState,
    prefsRepo: UserPreferencesRepository,
    onNavigateToBookmarks: () -> Unit
) {
    // Live Arabic Preview framed in 3D Quran artwork
    Feature3DScrimCard(
        artworkRes = R.drawable.img_btn_quran_3d,
        contentDescription = loc(language, "Quran Script Preview", "قرآنی خط کا نمونہ", "معاينة خط القرآن", "क़ुरआन लिपि पूर्वावलोकन"),
        shape = RoundedCornerShape(15.dp),
        borderAlpha = 0.55f,
        elevation = 3.dp,
        scrimStartAlpha = 0.86f,
        scrimMidAlpha = 0.78f,
        scrimEndAlpha = 0.58f,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                fontFamily = resolveArabicFontFamily(settings.arabicFontOption),
                fontSize = settings.arabicFontSize.sp,
                lineHeight = (settings.arabicFontSize * 1.95f).sp,
                textAlign = TextAlign.Center,
                color = Feature3DGoldAccent,
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl),
                modifier = Modifier.fillMaxWidth()
            )
            if (settings.showInlineTranslation) {
                Spacer(modifier = Modifier.height(6.dp))
                val previewTransText = when (language) {
                    AppLanguage.URDU -> "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے"
                    AppLanguage.ARABIC -> "سورة الفاتحة — الآية ١"
                    AppLanguage.HINDI -> "अल्लाह के नाम से जो अत्यन्त कृपाशील और दयावान है"
                    AppLanguage.ENGLISH -> "In the name of Allah, the Entirely Merciful, the Especially Merciful."
                }
                Text(
                    text = previewTransText,
                    style = if (language == AppLanguage.URDU) {
                        com.example.ui.theme.urduTextStyle(
                            base = MaterialTheme.typography.bodyMedium,
                            fontSizeSp = settings.translationFontSize,
                            lineHeightMultiplier = 2.1f,
                            forceRtl = true
                        )
                    } else {
                        MaterialTheme.typography.bodyMedium.copy(
                            fontSize = settings.translationFontSize.sp,
                            lineHeight = (settings.translationFontSize * 1.45f).sp
                        )
                    },
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    SettingsFieldLabel(loc(language, "Arabic Script Font", "عربی خط (فونٹ)", "الخط العربي", "अरबी फ़ॉन्ट"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            ArabicFontOption.AMIRI to loc(
                language,
                "Rasm-e-Uthmani (Mushaf Hafs)",
                "رسمِ عثمانی (مصحفِ مدینہ)",
                "الرسم العثماني (مصحف المدينة)",
                "रस्म-ए-उस्मानी (मुसहफ़ हफ़्स)"
            ),
            ArabicFontOption.NOTO_NASKH to "Noto Naskh Arabic",
            ArabicFontOption.SYSTEM to loc(language, "System", "سسٹم", "النظام", "सिस्टम")
        ).forEach { (opt, label) ->
            val selected = settings.arabicFontOption == opt
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setArabicFontOption(opt) },
                label = { Text(label) },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("arabic_font_${opt.id}")
            )
        }
    }

    SettingsFieldLabel("${AppLocalization.get("arabic_font_size", language)}: ${settings.arabicFontSize.roundToInt()} sp")
    Slider(
        value = settings.arabicFontSize,
        onValueChange = { prefsRepo.setArabicFontSize(it) },
        valueRange = 18f..36f,
        steps = 8,
        colors = settings3DSliderColors(),
        modifier = Modifier.testTag("arabic_font_size_slider")
    )

    SettingsFieldLabel(
        loc(
            language,
            "Translation Text Size: ${settings.translationFontSize.roundToInt()} sp",
            "ترجمہ کا سائز: ${settings.translationFontSize.roundToInt()} sp",
            "حجم خط الترجمة: ${settings.translationFontSize.roundToInt()} sp",
            "अनुवाद टेक्स्ट आकार: ${settings.translationFontSize.roundToInt()} sp"
        )
    )
    Slider(
        value = settings.translationFontSize,
        onValueChange = { prefsRepo.setTranslationFontSize(it) },
        valueRange = 12f..22f,
        steps = 4,
        colors = settings3DSliderColors(),
        modifier = Modifier.testTag("translation_font_size_slider")
    )

    SettingsFieldLabel(loc(language, "Ayah Card Spacing", "آیات کا درمیانی فاصلہ", "تباعد الآيات", "आयत अंतराल"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            AyahLayoutMode.COMPACT to loc(language, "Compact", "تنگ", "مضغوط", "सघन"),
            AyahLayoutMode.COMFORTABLE to loc(language, "Comfortable", "متوازن", "مريح", "संतुलित"),
            AyahLayoutMode.SPACIOUS to loc(language, "Spacious", "کشادہ", "واسع", "खुला")
        ).forEach { (mode, label) ->
            val selected = settings.ayahLayoutMode == mode
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setAyahLayoutMode(mode) },
                label = { Text(label) },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("ayah_layout_${mode.id}")
            )
        }
    }

    Spacer(modifier = Modifier.height(6.dp))
    SettingsSwitchRow(
        title = loc(language, "Show Inline Translation in Reader", "تلاوت کے ساتھ ترجمہ دکھائیں", "إظهار الترجمة أسفل الآية", "पढ़ते समय अनुवाद दिखाएँ"),
        checked = settings.showInlineTranslation,
        onCheckedChange = { prefsRepo.setShowInlineTranslation(it) },
        switchTestTag = "inline_translation_switch"
    )

    SettingsActionRow(
        title = AppLocalization.get("bookmarks", language),
        subtitle = loc(language, "View saved Quran, Hadith & Dua bookmarks", "محفوظ شدہ آیات، احادیث اور دعائیں دیکھیں", "عرض المفضلات المحفوظة", "सहेजे गए बुकमार्क देखें"),
        icon = Icons.Default.Bookmark,
        artworkRes = R.drawable.img_btn_bookmarks_3d,
        onClick = onNavigateToBookmarks,
        testTag = "settings_bookmarks_shortcut"
    )
}

@Composable
internal fun TafseerTranslationSectionContent(
    language: AppLanguage,
    settings: AppSettingsState,
    prefsRepo: UserPreferencesRepository,
    tafseerSources: List<TafseerSourceEntity>,
    translationCatalog: List<TranslationCatalogEntity>,
    selectedTranslatorIds: Map<String, String>,
    catalogRepo: QuranTranslationTafseerRepository
) {
    val langSources = tafseerSources.filter {
        it.onlineAllowed && it.originalLanguage.equals(language.code, ignoreCase = true)
    }.ifEmpty {
        VerifiedTafseerCatalog.toTafseerSourceEntities().filter {
            it.originalLanguage.equals(language.code, ignoreCase = true)
        }
    }
    SettingsFieldLabel(loc(language, "Default Tafseer Scholar (Online)", "بنیادی مفسر / آن لائن تفسیر", "المفسر الافتراضي (عبر الإنترنت)", "डिफ़ॉल्ट ऑनलाइन तफ़सीर विद्वान"))
    if (langSources.isEmpty()) {
        Text(
            text = VerifiedTafseerCatalog.onlineFetchErrorMessage(language, "Tafseer"),
            style = MaterialTheme.typography.bodySmall,
            color = Settings3DTextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    } else {
        langSources.forEach { source ->
            val selected = settings.defaultTafseerScholarId == source.id
            Settings3DOptionRow(
                title = source.bookTitle,
                subtitle = "${source.scholarName} • ${source.edition}",
                selected = selected,
                onClick = { prefsRepo.setDefaultTafseerScholarId(source.id) },
                modifier = Modifier.testTag("default_scholar_${source.id}")
            )
        }
    }

    val activeTransForLang = translationCatalog.filter { it.languageCode == language.code }
    if (activeTransForLang.isNotEmpty()) {
        Settings3DDivider()
        SettingsFieldLabel(
            loc(
                language,
                "Default Translation (${language.displayName})",
                "بنیادی ترجمۂ قرآن (${language.nativeName})",
                "الترجمة الافتراضية (${language.nativeName})",
                "डिफ़ॉल्ट अनुवाद (${language.nativeName})"
            )
        )
        val activeId = selectedTranslatorIds[language.code]
        activeTransForLang.forEach { item ->
            val selected = item.translationId == activeId
            Settings3DOptionRow(
                title = item.translator,
                subtitle = "${item.editionVersion} • ${item.sourceProvider}",
                selected = selected,
                onClick = { catalogRepo.selectTranslator(language, item.translationId) }
            )
        }
    }
}

@Composable
internal fun AudioPlaybackSectionContent(
    language: AppLanguage,
    settings: AppSettingsState,
    prefsRepo: UserPreferencesRepository
) {
    SettingsFieldLabel(loc(language, "Default Quran Reciter", "بنیادی قاری منتخب کریں", "القارئ الافتراضي", "डिफ़ॉल्ट क़ारी चुनें"))
    QuranData.reciters.forEach { reciter ->
        val selected = settings.selectedReciterId == reciter.id
        Settings3DOptionRow(
            title = if (language == AppLanguage.URDU || language == AppLanguage.ARABIC) {
                "${reciter.nameArabic} — ${reciter.nameEnglish}"
            } else {
                reciter.nameEnglish
            },
            subtitle = reciter.style,
            selected = selected,
            onClick = { prefsRepo.setReciter(reciter.id) },
            modifier = Modifier.testTag("reciter_option_${reciter.id}")
        )
    }

    Settings3DDivider()
    SettingsFieldLabel(loc(language, "Default Playback Speed", "تلاوت و پوڈکاسٹ کی رفتار", "سرعة التشغيل الافتراضية", "डिफ़ॉल्ट प्लेबैक गति"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
            val selected = kotlin.math.abs(settings.audioPlaybackSpeed - speed) < 0.05f
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setAudioPlaybackSpeed(speed) },
                label = { Text("${speed}x") },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("audio_speed_${speed}")
            )
        }
    }

    SettingsFieldLabel(loc(language, "Default Ayah Repeat Count", "آیت کی تکرار", "تكرار الآية", "आयत दोहराव संख्या"))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1, 2, 3, 5, 7, 10).forEach { count ->
            val selected = settings.ayahRepeatCount == count
            FilterChip(
                selected = selected,
                onClick = { prefsRepo.setAyahRepeatCount(count) },
                label = { Text("${count}x") },
                colors = settings3DChipColors(),
                border = settings3DChipBorder(selected),
                modifier = Modifier.testTag("ayah_repeat_${count}")
            )
        }
    }
}
