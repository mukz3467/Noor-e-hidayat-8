package com.example

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.UiFontStyleOption
import com.example.ui.theme.NotoNastaliqUrduFontFamily
import com.example.ui.theme.QuranUthmaniFontFamily
import com.example.ui.theme.adaptiveUrduTextStyle
import com.example.ui.theme.buildAppTypography
import com.example.ui.theme.containsUrduScript
import com.example.ui.theme.preloadUrduFonts
import com.example.ui.theme.urduTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UrduTypographyTest {

    @Test
    fun bundledNotoNastaliqUrduFontResourcesLoadOffline() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        // Preload call must succeed cleanly without network access
        preloadUrduFonts(context)

        assertNotNull("Regular Noto Nastaliq Urdu font resource must load locally", ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu))
        assertNotNull("Medium Noto Nastaliq Urdu font resource must load locally", ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu_medium))
        assertNotNull("SemiBold Noto Nastaliq Urdu font resource must load locally", ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu_semibold))
        assertNotNull("Bold Noto Nastaliq Urdu font resource must load locally", ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu_bold))
    }

    @Test
    fun urduAppTypographyUsesNotoNastaliqWithSafeLineHeightsAndZeroLetterSpacing() {
        val typo = buildAppTypography(
            scale = 1.0f,
            fontStyle = UiFontStyleOption.DEFAULT,
            language = AppLanguage.URDU
        )
        val readingStyles = listOf(
            typo.displayLarge, typo.displayMedium, typo.displaySmall,
            typo.headlineLarge, typo.headlineMedium, typo.headlineSmall,
            typo.titleLarge, typo.titleMedium, typo.titleSmall,
            typo.bodyLarge, typo.bodyMedium, typo.bodySmall
        )
        val labelStyles = listOf(
            typo.labelLarge, typo.labelMedium, typo.labelSmall
        )

        (readingStyles + labelStyles).forEach { style ->
            assertEquals("Every M3 role in Urdu must use Noto Nastaliq Urdu", NotoNastaliqUrduFontFamily, style.fontFamily)
            assertTrue(
                "Urdu calligraphy must use Bold or heavier weight for easy reading",
                (style.fontWeight ?: androidx.compose.ui.text.font.FontWeight.Normal) >= androidx.compose.ui.text.font.FontWeight.Bold
            )
            assertEquals("Nastaliq ligatures require 0.sp letter spacing", 0.sp, style.letterSpacing)
            assertEquals("Urdu typography must default to RTL-aware direction", TextDirection.ContentOrRtl, style.textDirection)
            @Suppress("DEPRECATION")
            assertEquals("includeFontPadding must be false so Urdu boxes match English compactness", false, style.platformStyle?.paragraphStyle?.includeFontPadding)
            assertEquals("LineHeightStyle.Trim.Both trims excess Nastaliq vertical padding", LineHeightStyle.Trim.Both, style.lineHeightStyle?.trim)
            assertEquals("LineHeightStyle.Alignment.Proportional balances Nastaliq ascenders and descenders", LineHeightStyle.Alignment.Proportional, style.lineHeightStyle?.alignment)
        }
        readingStyles.forEach { style ->
            assertTrue(
                "Nastaliq reading lineHeight (${style.lineHeight}) must be >= 1.38x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.38f
            )
        }
        labelStyles.forEach { style ->
            assertTrue(
                "Nastaliq button label lineHeight (${style.lineHeight}) must be >= 1.55x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.55f
            )
        }
    }

    @Test
    fun englishAndArabicTypographyArePreserved() {
        val arabicTypo = buildAppTypography(language = AppLanguage.ARABIC)
        val englishTypo = buildAppTypography(language = AppLanguage.ENGLISH, fontStyle = UiFontStyleOption.DEFAULT)
        val englishSerifTypo = buildAppTypography(language = AppLanguage.ENGLISH, fontStyle = UiFontStyleOption.SERIF)

        assertEquals("Arabic UI must preserve QuranUthmaniFontFamily", QuranUthmaniFontFamily, arabicTypo.bodyLarge.fontFamily)
        assertEquals("English Default UI must preserve FontFamily.Default", FontFamily.Default, englishTypo.bodyLarge.fontFamily)
        assertEquals("English Serif UI must preserve FontFamily.Serif", FontFamily.Serif, englishSerifTypo.bodyLarge.fontFamily)
    }

    @Test
    fun containsUrduScriptAndAdaptiveStyleDetectUrduEvenInEnglishMode() {
        assertTrue(containsUrduScript("اردو"))
        assertTrue(containsUrduScript("Urdu / اردو"))
        assertTrue(containsUrduScript("اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے"))
        assertFalse("Pure English should not trigger Urdu font", containsUrduScript("Surah Al-Fatihah"))
        assertFalse("Pure Arabic Quran verse should not trigger Urdu font", containsUrduScript("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"))

        val baseEnglish = TextStyle(fontFamily = FontFamily.Default, fontSize = 14.sp, lineHeight = 20.sp)

        val urduInEnglishMode = adaptiveUrduTextStyle(
            text = "نورِ ہدایت — اسلامی لیکچرز",
            base = baseEnglish,
            activeLanguage = AppLanguage.ENGLISH
        )
        assertEquals(NotoNastaliqUrduFontFamily, urduInEnglishMode.fontFamily)
        assertEquals(0.sp, urduInEnglishMode.letterSpacing)
        assertTrue(urduInEnglishMode.lineHeight.value >= 26f)

        val englishInEnglishMode = adaptiveUrduTextStyle(
            text = "Islamic Lectures",
            base = baseEnglish,
            activeLanguage = AppLanguage.ENGLISH
        )
        assertEquals(FontFamily.Default, englishInEnglishMode.fontFamily)

        val explicitUrdu = urduTextStyle(base = baseEnglish, fontSizeSp = 15f, lineHeightMultiplier = 2.1f)
        assertEquals(NotoNastaliqUrduFontFamily, explicitUrdu.fontFamily)
        assertEquals(TextDirection.Rtl, explicitUrdu.textDirection)
        assertEquals(31.5f, explicitUrdu.lineHeight.value, 0.01f)
    }
}
