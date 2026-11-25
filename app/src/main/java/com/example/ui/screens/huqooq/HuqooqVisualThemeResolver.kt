package com.example.ui.screens.huqooq

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.huqooq.HuqooqDepartment
import com.example.data.huqooq.HuqooqLesson
import com.example.data.huqooq.HuqooqSearchHit

/**
 * Pure-Kotlin topic-to-3D-artwork resolver for Huqooq-ul-Ibad Academy.
 * Maps all 4 departments and all 146 lessons to curated emerald-and-gold 3D visuals
 * without touching any underlying data or inheritance calculations.
 */
object HuqooqVisualThemeResolver {

    @DrawableRes
    fun forDepartment(department: HuqooqDepartment): Int = when (department) {
        HuqooqDepartment.RIGHTS_RESPONSIBILITIES -> R.drawable.img_huqooq_family_parents_3d
        HuqooqDepartment.ILM_UL_FARAID -> R.drawable.img_huqooq_inheritance_faraid_3d
        HuqooqDepartment.ISLAH_MUASHRA -> R.drawable.img_huqooq_society_akhlaq_3d
        HuqooqDepartment.AKHLAQ_ADAAB -> R.drawable.img_quran_theme_dawn_mercy_3d
    }

    @DrawableRes
    fun forLesson(lesson: HuqooqLesson): Int {
        val text = "${lesson.id} ${lesson.groupCode} ${lesson.groupLabel.en} ${lesson.title.en}".lowercase()
        return resolveByKeywords(text, fallback = forDepartment(lesson.department))
    }

    @DrawableRes
    fun forSearchHit(hit: HuqooqSearchHit): Int {
        val text = "${hit.id} ${hit.title.en} ${hit.subtitle.en}".lowercase()
        return resolveByKeywords(text, fallback = forDepartment(hit.department))
    }

    @DrawableRes
    private fun resolveByKeywords(text: String, @DrawableRes fallback: Int): Int = when {
        containsAny(
            text,
            "faraid", "inherit", "mirath", "wasiyyat", "will", "estate", "heir", "asabah",
            "awl", "radd", "bequest", "share", "widow's share", "grandfather", "kalalah"
        ) -> R.drawable.img_huqooq_inheritance_faraid_3d

        containsAny(
            text,
            "parent", "mother", "father", "husband", "wife", "spouse", "marriage", "nikah",
            "child", "daughter", "son", "sibling", "brother", "sister", "relative", "kinship",
            "silah", "in-law", "family", "home", "divorce", "talaq", "khula", "dowry", "mahr",
            "jahez", "elder"
        ) -> R.drawable.img_huqooq_family_parents_3d

        containsAny(
            text,
            "orphan", "yateem", "poor", "needy", "widow", "zakat", "sadaqah", "charity", "generos", "spending"
        ) -> R.drawable.img_btn_zakat_3d

        containsAny(
            text,
            "worker", "employ", "labor", "wage", "salary", "debt", "loan", "contract", "promise",
            "covenant", "trust", "amanah", "business", "trade", "merchant"
        ) -> R.drawable.img_biz_contracts_3d

        containsAny(
            text,
            "bribe", "corrupt", "riba", "interest", "fraud", "cheat", "hoard", "oppression",
            "zulm", "injustice", "justice", "adl", "witness", "court", "slander", "backbit",
            "gheebah", "gossip", "lie", "false", "accountab", "rights violated", "harassment", "abuse"
        ) -> R.drawable.img_quran_theme_hereafter_scales_3d

        containsAny(
            text,
            "sick", "illness", "patient", "health", "hospital", "addict", "drug", "mental", "depression", "healing"
        ) -> R.drawable.img_btn_shifa_3d

        containsAny(
            text,
            "teacher", "student", "scholar", "knowledge", "education", "study", "ilm"
        ) -> R.drawable.img_learn_tajweed_qaida_3d

        containsAny(
            text,
            "animal", "nature", "tree", "water", "environment", "earth", "plant", "garden"
        ) -> R.drawable.img_quran_theme_paradise_3d

        containsAny(
            text,
            "mosque", "masjid", "prayer", "jumuah"
        ) -> R.drawable.img_btn_mosque_finder_3d

        containsAny(
            text,
            "patience", "sabr", "anger", "forbearance", "steadfast", "resilien", "trial"
        ) -> R.drawable.img_quran_theme_mountains_3d

        containsAny(
            text,
            "mercy", "rahmah", "forgive", "afw", "humil", "tawadu", "gratitude", "shukr",
            "modesty", "haya", "soft", "gentle", "smile", "greeting", "salam", "hospitality", "guest"
        ) -> R.drawable.img_quran_theme_dawn_mercy_3d

        containsAny(
            text,
            "sincer", "ikhlas", "taqwa", "heart", "soul", "truth", "sidq", "clean", "purity"
        ) -> R.drawable.img_quran_theme_nur_light_3d

        containsAny(
            text,
            "neighbor", "society", "community", "muashra", "islah", "unity", "peace",
            "brotherhood", "social", "media", "digital", "phone", "racism", "tribal", "caste",
            "extravagance", "israf", "show-off", "wedding", "funeral", "road", "civic", "citizen"
        ) -> R.drawable.img_huqooq_society_akhlaq_3d

        else -> fallback
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
