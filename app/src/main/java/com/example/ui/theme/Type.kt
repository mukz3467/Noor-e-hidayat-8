package com.example.ui.theme

import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ArabicFontOption
import com.example.data.model.UiFontStyleOption

// Authentic King Fahd Complex (Mushaf al-Madinah) Rasm-e-Uthmani (رسمِ عثمانی) Calligraphy
// Registered across weights so Android never smears intricate Uthmani diacritics with faux-bold.
val QuranUthmaniFontFamily = FontFamily(
    Font(R.font.uthmanic_hafs, FontWeight.Normal),
    Font(R.font.uthmanic_hafs, FontWeight.Medium),
    Font(R.font.uthmanic_hafs, FontWeight.SemiBold),
    Font(R.font.uthmanic_hafs, FontWeight.Bold)
)

// Primary app-wide alias used across Quran, Duas, Hadith, Tasbeeh, Asma, Prophets, Shifa, Huqooq, Seerah, Hajj, Ramadan, Academy
val QuranNaskhFontFamily = QuranUthmaniFontFamily

val AmiriQuranFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal),
    Font(R.font.amiri_quran, FontWeight.Medium),
    Font(R.font.amiri_quran, FontWeight.SemiBold),
    Font(R.font.amiri_quran, FontWeight.Bold)
)

val NotoNaskhArabicFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.SemiBold),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

// Official Google Fonts Noto Nastaliq Urdu (bundled locally for 100% offline rendering & zero font flashing).
// Uses the authentic Bold (700) typeface across all weights so Nastaliq calligraphy is thick, crisp, and easy to read.
val NotoNastaliqUrduFontFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Thin),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.ExtraLight),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Light),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Bold),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.ExtraBold),
    Font(R.font.noto_nastaliq_urdu_bold, FontWeight.Black)
)

// Disable legacy font padding and trim excess top/bottom sky from Noto Nastaliq's tall 2.5x glyph box
// so buttons, chips, search bars, and cards keep the same sleek, compact height as English while preserving Bold Nastaliq legibility.
@Suppress("DEPRECATION")
val UrduPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

val UrduLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Proportional,
    trim = LineHeightStyle.Trim.Both
)

/**
 * Warms the local Noto Nastaliq Urdu font resources into Android's Typeface cache at startup
 * so Urdu text renders immediately without font flashing.
 */
fun preloadUrduFonts(context: Context) {
    val appCtx = context.applicationContext
    runCatching { ResourcesCompat.getFont(appCtx, R.font.noto_nastaliq_urdu) }
    runCatching { ResourcesCompat.getFont(appCtx, R.font.noto_nastaliq_urdu_medium) }
    runCatching { ResourcesCompat.getFont(appCtx, R.font.noto_nastaliq_urdu_semibold) }
    runCatching { ResourcesCompat.getFont(appCtx, R.font.noto_nastaliq_urdu_bold) }
}

/**
 * Returns true if the given string contains Urdu-specific Nastaliq characters
 * (e.g. ٹ پ چ ڈ ڑ ک گ ں ھ ہ ی ے ۔) or Perso-Arabic script in Urdu contexts.
 */
fun containsUrduScript(text: String): Boolean {
    if (text.isEmpty()) return false
    if (text.contains("اردو")) return true
    for (ch in text) {
        when (ch) {
            '\u0679', // ٹ
            '\u067E', // پ
            '\u0686', // چ
            '\u0688', // ڈ
            '\u0691', // ڑ
            '\u0698', // ژ
            '\u06A9', // ک
            '\u06AF', // گ
            '\u06BA', // ں
            '\u06BE', // ھ
            '\u06C1', // ہ
            '\u06C2', // ۂ
            '\u06C3', // ۃ
            '\u06CC', // ی
            '\u06D2', // ے
            '\u06D3', // ۓ
            '\u06D4'  // ۔
            -> return true
        }
    }
    return false
}

/**
 * Returns true if text contains any Arabic/Urdu script characters.
 */
fun containsPersoArabicScript(text: String): Boolean {
    if (text.isEmpty()) return false
    for (ch in text) {
        if (ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' ||
            ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
        ) {
            return true
        }
    }
    return false
}

/**
 * Builds an authentic Noto Nastaliq Urdu TextStyle with proper RTL shaping, zero letter-spacing
 * (to preserve connected Nastaliq ligatures), includeFontPadding = true, and generous line height.
 */
fun urduTextStyle(
    base: TextStyle,
    fontSizeSp: Float? = null,
    lineHeightMultiplier: Float = 1.90f,
    forceRtl: Boolean = true
): TextStyle {
    val resolvedFontSize = fontSizeSp?.sp ?: base.fontSize
    val resolvedLineHeight = if (resolvedFontSize.isSp) {
        (resolvedFontSize.value * lineHeightMultiplier).sp
    } else {
        base.lineHeight
    }
    return base.copy(
        fontFamily = NotoNastaliqUrduFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = resolvedFontSize,
        lineHeight = resolvedLineHeight,
        letterSpacing = 0.sp,
        textDirection = if (forceRtl) TextDirection.Rtl else TextDirection.ContentOrRtl,
        platformStyle = UrduPlatformTextStyle,
        lineHeightStyle = UrduLineHeightStyle
    )
}

/**
 * Applies Noto Nastaliq Urdu automatically whenever the active app language is Urdu OR
 * the dynamically loaded text itself contains Urdu script (e.g., Urdu lectures/podcasts,
 * Urdu Quran translations, or the "اردو" language label while the app UI is in English).
 * Preserves English and Arabic typography unchanged for non-Urdu text.
 */
fun adaptiveUrduTextStyle(
    text: String,
    base: TextStyle,
    activeLanguage: AppLanguage,
    fontSizeSp: Float? = null,
    nonUrduLineHeightSp: Float? = null,
    urduLineHeightMultiplier: Float = 1.85f,
    forceUrdu: Boolean = false
): TextStyle {
    val isUrdu = forceUrdu || activeLanguage == AppLanguage.URDU || containsUrduScript(text)
    if (isUrdu) {
        return urduTextStyle(
            base = base,
            fontSizeSp = fontSizeSp,
            lineHeightMultiplier = urduLineHeightMultiplier,
            forceRtl = false
        )
    }
    val resolvedSize = fontSizeSp?.sp ?: base.fontSize
    val resolvedLineHeight = nonUrduLineHeightSp?.sp ?: base.lineHeight
    return base.copy(
        fontSize = resolvedSize,
        lineHeight = resolvedLineHeight
    )
}

fun resolveArabicFontFamily(option: ArabicFontOption): FontFamily {
    return when (option) {
        ArabicFontOption.AMIRI -> QuranUthmaniFontFamily
        ArabicFontOption.NOTO_NASKH -> NotoNaskhArabicFamily
        ArabicFontOption.SYSTEM -> FontFamily.Default
    }
}

/**
 * Converts Western digits to classic Arabic-Indic numerals (٠١٢٣٤٥٦٧٨٩) so the
 * Rasm-e-Uthmani ayah rosette (۝) encloses the verse number authentically like Mushaf al-Madinah.
 */
fun toArabicIndicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

fun buildAppTypography(
    scale: Float = 1.0f,
    fontStyle: UiFontStyleOption = UiFontStyleOption.DEFAULT,
    language: AppLanguage = AppLanguage.ENGLISH
): Typography {
    val s = scale.coerceIn(0.85f, 1.35f)
    val isArabicUi = language == AppLanguage.ARABIC
    val isUrduUi = language == AppLanguage.URDU

    val family = when {
        isArabicUi -> QuranUthmaniFontFamily
        isUrduUi -> NotoNastaliqUrduFontFamily
        else -> when (fontStyle) {
            UiFontStyleOption.SERIF -> FontFamily.Serif
            UiFontStyleOption.SANS_CLEAN -> FontFamily.SansSerif
            UiFontStyleOption.DEFAULT -> FontFamily.Default
        }
    }

    fun style(
        baseFontSize: Float,
        baseLineHeight: Float,
        weight: FontWeight,
        urduSizeFactor: Float = 0.92f,
        urduLineHeightRatio: Float = 2.0f
    ): TextStyle {
        return if (isUrduUi) {
            val fs = baseFontSize * urduSizeFactor * s
            val urduBoldWeight = if (weight >= FontWeight.SemiBold) FontWeight.ExtraBold else FontWeight.Bold
            TextStyle(
                fontFamily = NotoNastaliqUrduFontFamily,
                fontWeight = urduBoldWeight,
                fontSize = fs.sp,
                lineHeight = (fs * urduLineHeightRatio).sp,
                letterSpacing = 0.sp,
                textDirection = TextDirection.ContentOrRtl,
                platformStyle = UrduPlatformTextStyle,
                lineHeightStyle = UrduLineHeightStyle
            )
        } else {
            val lhMult = if (isArabicUi) 1.22f else 1.0f
            TextStyle(
                fontFamily = family,
                fontWeight = weight,
                fontSize = (baseFontSize * s).sp,
                lineHeight = (baseLineHeight * s * lhMult).sp,
                letterSpacing = 0.sp
            )
        }
    }

    return Typography(
        displayLarge = style(57f, 64f, FontWeight.Bold, urduSizeFactor = 0.80f, urduLineHeightRatio = 1.40f),
        displayMedium = style(45f, 52f, FontWeight.Bold, urduSizeFactor = 0.80f, urduLineHeightRatio = 1.44f),
        displaySmall = style(36f, 44f, FontWeight.Bold, urduSizeFactor = 0.82f, urduLineHeightRatio = 1.48f),
        headlineLarge = style(32f, 40f, FontWeight.Bold, urduSizeFactor = 0.82f, urduLineHeightRatio = 1.52f),
        headlineMedium = style(28f, 36f, FontWeight.Bold, urduSizeFactor = 0.82f, urduLineHeightRatio = 1.56f),
        headlineSmall = style(24f, 32f, FontWeight.Bold, urduSizeFactor = 0.84f, urduLineHeightRatio = 1.58f),
        titleLarge = style(20f, 28f, FontWeight.Bold, urduSizeFactor = 0.88f, urduLineHeightRatio = 1.62f),
        titleMedium = style(16f, 24f, FontWeight.SemiBold, urduSizeFactor = 0.90f, urduLineHeightRatio = 1.66f),
        titleSmall = style(14f, 20f, FontWeight.SemiBold, urduSizeFactor = 0.92f, urduLineHeightRatio = 1.64f),
        bodyLarge = style(16f, 24f, FontWeight.Normal, urduSizeFactor = 0.91f, urduLineHeightRatio = 1.75f),
        bodyMedium = style(14f, 20f, FontWeight.Normal, urduSizeFactor = 0.92f, urduLineHeightRatio = 1.75f),
        bodySmall = style(12f, 16f, FontWeight.Normal, urduSizeFactor = 0.94f, urduLineHeightRatio = 1.72f),
        labelLarge = style(14f, 20f, FontWeight.Medium, urduSizeFactor = 0.89f, urduLineHeightRatio = 1.62f),
        labelMedium = style(12f, 16f, FontWeight.Medium, urduSizeFactor = 0.92f, urduLineHeightRatio = 1.60f),
        labelSmall = style(11f, 16f, FontWeight.Medium, urduSizeFactor = 0.93f, urduLineHeightRatio = 1.60f)
    )
}

// Default unscaled baseline typography for any direct legacy references
val Typography = buildAppTypography()
