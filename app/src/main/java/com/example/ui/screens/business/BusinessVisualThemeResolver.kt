package com.example.ui.screens.business

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.business.*

/**
 * Pure-Kotlin topic-to-3D-artwork resolver for Islami Business Academy.
 * Maps every Curriculum Lesson, Islamic Contract, Business Sector,
 * Specialized Topic, and Search Hit to a curated emerald-and-gold 3D visual
 * without altering any underlying academy data.
 */
object BusinessVisualThemeResolver {

    @DrawableRes
    fun forLesson(lesson: BusinessLesson): Int {
        val text = "${lesson.id} ${lesson.title.en} ${lesson.moduleTitle.en}".lowercase()
        return resolveByKeywords(text, fallback = when (lesson.level) {
            1 -> R.drawable.img_business_academy_hero
            2 -> R.drawable.img_biz_contracts_3d
            3 -> R.drawable.img_biz_trade_logistics_3d
            else -> R.drawable.img_biz_finance_banking_3d
        })
    }

    @DrawableRes
    fun forContract(contract: BusinessContractGuide): Int {
        val text = "${contract.id} ${contract.name.en} ${contract.arabicTerm}".lowercase()
        return when {
            containsAny(text, "salam", "istisna", "manufactur", "agri", "crop") ->
                R.drawable.img_biz_real_estate_agri_3d
            containsAny(text, "qard", "hawalah", "takaful", "sukuk", "bank", "fund", "riba") ->
                R.drawable.img_biz_finance_banking_3d
            containsAny(text, "ijarah", "lease", "rent", "real estate", "property") ->
                R.drawable.img_biz_real_estate_agri_3d
            containsAny(text, "murabaha", "trade", "import", "export", "commodity", "sale") ->
                R.drawable.img_biz_trade_logistics_3d
            else -> R.drawable.img_biz_contracts_3d
        }
    }

    @DrawableRes
    fun forSector(sector: BusinessSectorGuide): Int {
        val text = "${sector.id} ${sector.name.en} ${sector.introductionA.en}".lowercase()
        return resolveByKeywords(text, fallback = R.drawable.img_biz_trade_logistics_3d)
    }

    @DrawableRes
    fun forSpecialized(topic: SpecializedTopicGuide): Int {
        val text = "${topic.id} ${topic.title.en} ${topic.overview.en}".lowercase()
        return resolveByKeywords(text, fallback = R.drawable.img_quran_theme_hereafter_scales_3d)
    }

    @DrawableRes
    fun forSearchHit(hit: BusinessSearchHit): Int {
        val text = "${hit.id} ${hit.type} ${hit.title.en} ${hit.subtitle.en}".lowercase()
        return resolveByKeywords(text, fallback = when (hit.type) {
            "contract" -> R.drawable.img_biz_contracts_3d
            "sector" -> R.drawable.img_biz_trade_logistics_3d
            "specialized" -> R.drawable.img_quran_theme_hereafter_scales_3d
            else -> R.drawable.img_business_academy_hero
        })
    }

    @DrawableRes
    private fun resolveByKeywords(text: String, @DrawableRes fallback: Int): Int = when {
        containsAny(
            text,
            "zakat", "sadaqah", "charity", "waqf", "philanthrop", "ushr", "purification"
        ) -> R.drawable.img_btn_zakat_3d

        containsAny(
            text,
            "crypto", "bitcoin", "blockchain", "nft", "digital", "software", "saas", "app",
            "freelanc", "e-commerce", "ecommerce", "online", "affiliate", "dropship", "social media",
            "youtube", "content", "marketing", "advertis", "tech", "ai", "fintech", "it ", "telecom",
            "cyber", "gaming", "metaverse"
        ) -> R.drawable.img_biz_tech_digital_3d

        containsAny(
            text,
            "real estate", "property", "housing", "construct", "architect", "interior",
            "agricultur", "farm", "dairy", "livestock", "poultry", "food", "restaurant",
            "catering", "halal meat", "slaughter", "bakery", "textile", "garment", "fashion",
            "manufactur", "factory", "solar", "energy", "land"
        ) -> R.drawable.img_biz_real_estate_agri_3d

        containsAny(
            text,
            "bank", "riba", "interest", "usury", "sukuk", "stock", "share", "equity", "forex",
            "currency", "gold", "silver", "capital", "invest", "finance", "financing", "loan",
            "debt", "credit", "mortgage", "insurance", "takaful", "mutual fund", "venture",
            "treasury", "inflation", "tax", "accounting", "audit"
        ) -> R.drawable.img_biz_finance_banking_3d

        containsAny(
            text,
            "contract", "aqd", "murabaha", "mudarabah", "musharakah", "ijarah", "wakalah",
            "kafalah", "partnership", "agreement", "legal", "document", "shariah board",
            "aaoifi", "compliance", "audit", "licensing", "franchise", "agency", "broker"
        ) -> R.drawable.img_biz_contracts_3d

        containsAny(
            text,
            "health", "medical", "pharma", "clinic", "hospital", "medicine", "wellness", "cosmetic"
        ) -> R.drawable.img_btn_shifa_3d

        containsAny(
            text,
            "education", "school", "academy", "training", "coaching", "publish", "book", "consult"
        ) -> R.drawable.img_learn_tajweed_qaida_3d

        containsAny(
            text,
            "trade", "retail", "wholesale", "import", "export", "logistics", "shipping",
            "transport", "supply chain", "warehouse", "auto", "vehicle", "travel", "tourism",
            "hotel", "hospitality", "market", "bazaar", "merchant", "shop", "store"
        ) -> R.drawable.img_biz_trade_logistics_3d

        containsAny(
            text,
            "gharar", "maisir", "gambl", "speculat", "fraud", "cheat", "bribe", "monopoly",
            "hoard", "price", "justice", "fair", "scales", "disput", "haram", "prohibit", "halal"
        ) -> R.drawable.img_quran_theme_hereafter_scales_3d

        containsAny(
            text,
            "employee", "worker", "hr", "salary", "wage", "customer", "ethics", "akhlaq",
            "honesty", "trust", "amanah", "leadership", "management", "governance", "society", "team"
        ) -> R.drawable.img_huqooq_society_akhlaq_3d

        containsAny(
            text,
            "prophet", "seerah", "sunnah", "madinah", "makkah", "companion", "history", "barakah"
        ) -> R.drawable.img_ott_seerah_madinah

        else -> fallback
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
