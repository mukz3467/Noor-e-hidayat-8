package com.example.ui.screens

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.AcademyLesson
import com.example.data.model.AcademyStage

/**
 * Pure-Kotlin topic-to-3D-artwork resolver for Quran Learning Academy.
 * Maps all 11 stages and every individual lesson to its topic-matched 3D picture
 * without modifying any curriculum or progress data.
 */
object LearningVisualThemeResolver {

    @DrawableRes
    fun forStage(stage: AcademyStage): Int = forStageNumber(stage.stageNumber)

    @DrawableRes
    fun forStageNumber(stageNumber: Int): Int = when (stageNumber) {
        1 -> R.drawable.img_quran_theme_nur_light_3d      // Foundations of Islam & Iman
        2 -> R.drawable.img_learn_wudu_taharah_3d         // Taharah, Wudu & Ghusl
        3 -> R.drawable.img_btn_prayer_times_3d           // Salah & Complete Prayer Guide
        4 -> R.drawable.img_btn_zakat_3d                  // Zakat & Charity
        5 -> R.drawable.img_btn_ramadan_3d                // Sawm & Ramadan
        6 -> R.drawable.img_makkah_madinah_hero           // Hajj & Umrah
        7 -> R.drawable.img_learn_tajweed_qaida_3d        // Arabic Qaida, Writing & Tajweed
        8 -> R.drawable.img_btn_quran_3d                  // Quran Understanding & Tadabbur
        9 -> R.drawable.img_btn_quran_learning_3d         // Hifz & Memorization
        10 -> R.drawable.img_btn_duas_3d                  // Daily Duas, Sunnah & Akhlaq
        11 -> R.drawable.img_quran_theme_dawn_mercy_3d    // Assessments & Mastery
        else -> R.drawable.img_btn_quran_learning_3d
    }

    @DrawableRes
    fun forLesson(lesson: AcademyLesson): Int {
        val text = "${lesson.id} ${lesson.titleEn} ${lesson.summaryEn}".lowercase()
        return when {
            containsAny(text, "tayammum", "earth", "sand", "dry ablution") ->
                R.drawable.img_quran_theme_mountains_3d
            containsAny(text, "wudu", "ablution", "ghusl", "taharah", "purif", "clean", "najas") ->
                R.drawable.img_learn_wudu_taharah_3d
            containsAny(text, "qibla", "direction") ->
                R.drawable.img_btn_qibla_3d
            containsAny(text, "mosque", "masjid", "jumuah", "friday", "congregation", "jama") ->
                R.drawable.img_btn_mosque_finder_3d
            containsAny(text, "missed", "qaza", "qada", "traveler", "qasr", "sick prayer") ->
                R.drawable.img_btn_missed_salah_3d
            containsAny(text, "salah", "prayer", "adhan", "iqamah", "ruku", "sujood", "tashahhud", "witr", "tahajjud") ->
                R.drawable.img_btn_prayer_times_3d
            containsAny(text, "zakat", "sadaqah", "charity", "nisab", "fitr") ->
                R.drawable.img_btn_zakat_3d
            containsAny(text, "ramadan", "fast", "sawm", "suhoor", "iftar", "qadr", "itikaf", "taraweeh", "eid") ->
                R.drawable.img_btn_ramadan_3d
            containsAny(text, "madinah", "nabawi", "hijrah", "seerah") ->
                R.drawable.img_ott_seerah_madinah
            containsAny(text, "kaaba", "tawaf", "ihram", "miqat") ->
                R.drawable.img_kaaba_header
            containsAny(text, "hajj", "umrah", "arafat", "mina", "muzdalifah", "makkah", "safa", "marwa") ->
                R.drawable.img_makkah_madinah_hero
            containsAny(text, "qaida", "alphabet", "letter", "makharij", "tajweed", "harakat", "madd", "ghunnah", "qalqalah", "writing") ->
                R.drawable.img_learn_tajweed_qaida_3d
            containsAny(text, "tafseer", "tafsir", "reflect", "tadabbur", "revelation", "asbab") ->
                R.drawable.img_quran_btn_tafseer_3d
            containsAny(text, "word-by-word", "translation", "vocabulary", "grammar", "meaning") ->
                R.drawable.img_quran_btn_translation_3d
            containsAny(text, "hifz", "memoriz", "revision", "muraja", "surah") ->
                R.drawable.img_btn_quran_learning_3d
            containsAny(text, "tasbeeh", "dhikr", "zikr", "remembrance", "istighfar") ->
                R.drawable.img_btn_tasbeeh_3d
            containsAny(text, "dua", "supplicat", "morning", "evening", "adhkar") ->
                R.drawable.img_btn_duas_3d
            containsAny(text, "parent", "family", "marriage", "home", "kinship") ->
                R.drawable.img_huqooq_family_parents_3d
            containsAny(text, "akhlaq", "character", "manner", "etiquette", "adab", "honesty", "kindness", "society") ->
                R.drawable.img_huqooq_society_akhlaq_3d
            containsAny(text, "hadith", "sunnah") ->
                R.drawable.img_btn_hadith_3d
            containsAny(text, "prophet", "messenger", "nabi", "rasul") ->
                R.drawable.img_ott_stories_prophets
            containsAny(text, "hereafter", "judgment", "akhirah", "qiyamah", "accountability") ->
                R.drawable.img_quran_theme_hereafter_scales_3d
            containsAny(text, "jannah", "paradise", "heaven") ->
                R.drawable.img_quran_theme_paradise_3d
            containsAny(text, "allah", "tawheed", "shahadah", "names", "attributes", "iman", "faith") ->
                R.drawable.img_btn_asma_3d
            containsAny(text, "quiz", "assessment", "exam", "test", "review", "certificate") ->
                R.drawable.img_quran_theme_dawn_mercy_3d
            else -> forStageNumber(lesson.stageNumber)
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
