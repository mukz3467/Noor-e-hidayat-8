package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
    val lhMult = if (isArabicUi) 1.22f else 1.0f
    val family = if (isArabicUi) {
        QuranUthmaniFontFamily
    } else {
        when (fontStyle) {
            UiFontStyleOption.SERIF -> FontFamily.Serif
            UiFontStyleOption.SANS_CLEAN -> FontFamily.SansSerif
            UiFontStyleOption.DEFAULT -> FontFamily.Default
        }
    }
    return Typography(
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (28f * s).sp,
            lineHeight = (36f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * s).sp,
            lineHeight = (32f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Bold,
            fontSize = (20f * s).sp,
            lineHeight = (28f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * s).sp,
            lineHeight = (24f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * s).sp,
            lineHeight = (24f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s * lhMult).sp,
            letterSpacing = 0.sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * s).sp,
            lineHeight = (16f * s * lhMult).sp,
            letterSpacing = 0.sp
        )
    )
}

// Default unscaled baseline typography for any direct legacy references
val Typography = buildAppTypography()
